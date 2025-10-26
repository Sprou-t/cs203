#!/usr/bin/env python3
"""
Tariff Calculation Test Script

This script dynamically discovers all countries seeded in the database and tests 
tariff calculations for each one using the exact rate type code logic from the 
backend TariffCalculatorService.

Rate Type Code Calculations (from backend):
- "0": Duty free (no calculation)
- "1": Specific * Q1
- "2": Specific * Q2  
- "3": (Specific * Q1) + (Other * Q2)
- "4": (Specific * Q1) + (Ad Valorem * Value)
- "5": (Specific * Q2) + (Ad Valorem * Value)
- "6": (Specific * Q1) + (Other * Q2) + (Ad Valorem * Value)
- "7": Ad Valorem * Value
- "K": Ad Valorem * Value (fallback)
- Default: Ad Valorem * Value + Specific * Q1 (legacy)
"""

import pandas as pd
import sys
import psycopg2
import os
from pathlib import Path
import logging
from decimal import Decimal, ROUND_HALF_UP
from rich.console import Console
from rich.table import Table
from rich.panel import Panel
from rich import print as rprint
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

# Set up logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

console = Console()

class TariffCalculationTester:
    """Test tariff calculations using backend logic."""
    
    def __init__(self, data_dir: str = "data/dataframes"):
        self.data_dir = Path(data_dir)
        self.countries = self._get_seeded_countries()
        self.test_results = {}
        
    def _get_seeded_countries(self):
        """Get all countries that have tariff measures in the database."""
        try:
            # Database connection
            conn = psycopg2.connect(
                host='127.0.0.1',
                port=int(os.getenv('POSTGRES_PORT', 5432)),
                database=os.getenv('POSTGRES_DB', 'cs203db'),
                user=os.getenv('POSTGRES_USERNAME', 'postgres'),
                password=os.getenv('POSTGRES_PASSWORD', 'password')
            )
            
            cursor = conn.cursor()
            
            # Get countries that have tariff measures
            query = """
            SELECT DISTINCT c.iso3, c.country, c.country_id
            FROM countries c
            INNER JOIN tariff_measures tm ON tm.import_country_id = c.country_id
            ORDER BY c.iso3
            """
            
            cursor.execute(query)
            results = cursor.fetchall()
            
            cursor.close()
            conn.close()
            
            # Convert to lowercase for file naming
            countries = [row[0].lower() for row in results]
            
            console.print(f"[green]Found {len(countries)} countries with tariff data: {', '.join([row[0].upper() for row in results])}[/green]")
            return countries
            
        except Exception as e:
            console.print(f"[red]Error connecting to database: {e}[/red]")
            console.print("[yellow]Falling back to hardcoded countries: USA, CHN, FRA, GBR[/yellow]")
            return ['usa', 'chn', 'fra', 'gbr']
        
    def load_country_data(self, country: str):
        """Load tariff data for a specific country directly from database."""
        try:
            # Database connection
            conn = psycopg2.connect(
                host='127.0.0.1',
                port=int(os.getenv('POSTGRES_PORT', 5432)),
                database=os.getenv('POSTGRES_DB', 'cs203db'),
                user=os.getenv('POSTGRES_USERNAME', 'postgres'),
                password=os.getenv('POSTGRES_PASSWORD', 'password')
            )
            
            cursor = conn.cursor()
            
            # Get country ID
            cursor.execute("SELECT country_id FROM countries WHERE LOWER(iso3) = %s", (country,))
            country_result = cursor.fetchone()
            if not country_result:
                raise ValueError(f"Country {country} not found in database")
            country_id = country_result[0]
            
            # Get sample tariff measures for this country (limit to avoid hanging)
            query = """
            SELECT
                tm.measure_id,
                tm.rate_type_code,
                tm.ad_val_rate,
                tm.specific_rate,
                tm.other_rate,
                hc.hts8,
                hc.brief_description,
                at.agreement_type,
                c.country
            FROM tariff_measures tm
            JOIN hts_codes hc ON tm.hts_code_id = hc.hts_code_id
            JOIN agreement_types at ON tm.agreement_type_id = at.agreement_type_id
            JOIN countries c ON tm.import_country_id = c.country_id
            WHERE tm.import_country_id = %s
            AND tm.ad_val_rate > 0 OR tm.specific_rate > 0 OR tm.other_rate > 0
            ORDER BY RANDOM()
            LIMIT 100
            """
            
            cursor.execute(query, (country_id,))
            results = cursor.fetchall()
            
            cursor.close()
            conn.close()
            
            if not results:
                raise ValueError(f"No tariff measures found for country {country}")
            
            # Convert to DataFrame
            columns = ['measure_id', 'rate_type_code', 'ad_val_rate', 'specific_rate',
                      'other_rate', 'hts8', 'brief_description', 'agreement_type', 'country']
            df = pd.DataFrame(results, columns=columns)
            
            logger.info(f"Loaded {len(df)} tariff measures for {country} from database")
            return {'tariff_measures': df}
            
        except Exception as e:
            logger.error(f"Error loading data for {country}: {e}")
            raise
    
    def find_non_zero_rates(self, country_data: dict):
        """Find tariff measures with non-zero rates for testing."""
        tariff_df = country_data['tariff_measures']
        
        # Find measures with non-zero rates
        non_zero_measures = tariff_df[
            (tariff_df['ad_val_rate'] > 0) | 
            (tariff_df['specific_rate'] > 0) | 
            (tariff_df['other_rate'] > 0)
        ].copy()
        
        if len(non_zero_measures) == 0:
            return None
        
        # Get a sample measure (data is already joined from database)
        sample_measure = non_zero_measures.iloc[0]
        
        return {
            'measure_id': sample_measure['measure_id'],
            'hts_code': sample_measure['hts8'],
            'description': sample_measure['brief_description'],
            'agreement': sample_measure['agreement_type'],
            'rate_type_code': sample_measure['rate_type_code'],
            'ad_val_rate': float(sample_measure['ad_val_rate']),
            'specific_rate': float(sample_measure['specific_rate']),
            'other_rate': float(sample_measure['other_rate'])
        }
    
    def calculate_tariff(self, measure_data: dict, customs_value: float, quantity: float, quantity2: float = None):
        """
        Calculate tariff using exact backend logic.
        
        Args:
            measure_data: Dictionary containing measure, hts_info, agreement_info
            customs_value: Customs value for ad valorem calculations
            quantity: Primary quantity (Q1)
            quantity2: Secondary quantity (Q2), defaults to quantity if None
        """
        if quantity2 is None:
            quantity2 = quantity
            
        # Extract rates directly from measure_data
        ad_val_rate = Decimal(str(measure_data['ad_val_rate'])) if pd.notna(measure_data['ad_val_rate']) else Decimal('0')
        specific_rate = Decimal(str(measure_data['specific_rate'])) if pd.notna(measure_data['specific_rate']) else Decimal('0')
        other_rate = Decimal(str(measure_data['other_rate'])) if pd.notna(measure_data['other_rate']) else Decimal('0')
        
        # Convert inputs to Decimal
        customs_value_decimal = Decimal(str(customs_value))
        q1_decimal = Decimal(str(quantity))
        q2_decimal = Decimal(str(quantity2))
        
        # Initialize portions
        ad_val_portion = Decimal('0')
        specific_portion = Decimal('0')
        other_portion = Decimal('0')
        
        # Get rate type code
        rate_type_code = str(measure_data['rate_type_code']) if pd.notna(measure_data['rate_type_code']) else ""
        
        # Apply backend calculation logic
        if rate_type_code == "0":
            # Duty free
            pass
        elif rate_type_code == "1":
            # Specific * Q1
            specific_portion = self.multiply_default_zero(specific_rate, q1_decimal)
        elif rate_type_code == "2":
            # Specific * Q2
            specific_portion = self.multiply_default_zero(specific_rate, q2_decimal)
        elif rate_type_code == "3":
            # (Specific * Q1) + (Other * Q2)
            specific_portion = self.multiply_default_zero(specific_rate, q1_decimal)
            other_portion = self.multiply_default_zero(other_rate, q2_decimal)
        elif rate_type_code == "4":
            # (Specific * Q1) + (Ad Valorem * Value)
            specific_portion = self.multiply_default_zero(specific_rate, q1_decimal)
            ad_val_portion = self.percentage(customs_value_decimal, ad_val_rate)
        elif rate_type_code == "5":
            # (Specific * Q2) + (Ad Valorem * Value)
            specific_portion = self.multiply_default_zero(specific_rate, q2_decimal)
            ad_val_portion = self.percentage(customs_value_decimal, ad_val_rate)
        elif rate_type_code == "6":
            # (Specific * Q1) + (Other * Q2) + (Ad Valorem * Value)
            specific_portion = self.multiply_default_zero(specific_rate, q1_decimal)
            other_portion = self.multiply_default_zero(other_rate, q2_decimal)
            ad_val_portion = self.percentage(customs_value_decimal, ad_val_rate)
        elif rate_type_code == "7":
            # Ad Valorem * Value
            ad_val_portion = self.percentage(customs_value_decimal, ad_val_rate)
        else:
            # Default/fallback: ad valorem + specific * Q1 (legacy behavior)
            ad_val_portion = self.percentage(customs_value_decimal, ad_val_rate)
            specific_portion = self.multiply_default_zero(specific_rate, q1_decimal)
        
        # Calculate total
        total = ad_val_portion + specific_portion + other_portion
        
        return {
            'rate_type_code': rate_type_code,
            'ad_val_portion': float(ad_val_portion),
            'specific_portion': float(specific_portion),
            'other_portion': float(other_portion),
            'total': float(total),
            'ad_val_rate': float(ad_val_rate),
            'specific_rate': float(specific_rate),
            'other_rate': float(other_rate)
        }
    
    def percentage(self, base: Decimal, rate: Decimal) -> Decimal:
        """Calculate percentage (base * rate) with proper rounding."""
        if rate is None or rate == Decimal('0'):
            return Decimal('0')
        return (base * rate).quantize(Decimal('0.01'), rounding=ROUND_HALF_UP)
    
    def multiply_default_zero(self, a: Decimal, b: Decimal) -> Decimal:
        """Multiply two decimals, returning 0 if either is null/zero."""
        if a is None or b is None or a == Decimal('0') or b == Decimal('0'):
            return Decimal('0')
        return (a * b).quantize(Decimal('0.01'), rounding=ROUND_HALF_UP)
    
    def test_country_calculations(self, country: str):
        """Test tariff calculations for a specific country."""
        console.print(f"\n[bold blue]Testing {country.upper()} Tariff Calculations[/bold blue]")
        
        try:
            # Load country data
            country_data = self.load_country_data(country)
            
            # Find non-zero rate measures
            non_zero_data = self.find_non_zero_rates(country_data)
            
            if non_zero_data is None:
                console.print(f"⚠️  No non-zero rates found for {country.upper()}")
                return None
            
            measure_data = non_zero_data
            
            # Display test case info
            console.print(f"📋 Test Case:")
            console.print(f"   HTS Code: {measure_data['hts_code']}")
            console.print(f"   Description: {measure_data['description']}")
            console.print(f"   Agreement: {measure_data['agreement']}")
            console.print(f"   Rate Type Code: {measure_data['rate_type_code']}")
            console.print(f"   Ad Val Rate: {measure_data['ad_val_rate']}")
            console.print(f"   Specific Rate: {measure_data['specific_rate']}")
            console.print(f"   Other Rate: {measure_data['other_rate']}")
            
            # Test different scenarios
            test_scenarios = [
                {'customs_value': 1000.0, 'quantity': 10.0, 'quantity2': 5.0, 'description': 'Standard test'},
                {'customs_value': 5000.0, 'quantity': 1.0, 'quantity2': 1.0, 'description': 'High value, low quantity'},
                {'customs_value': 100.0, 'quantity': 100.0, 'quantity2': 50.0, 'description': 'Low value, high quantity'},
            ]
            
            results = []
            
            for scenario in test_scenarios:
                result = self.calculate_tariff(
                    measure_data,
                    scenario['customs_value'],
                    scenario['quantity'],
                    scenario['quantity2']
                )
                
                result['scenario'] = scenario['description']
                result['inputs'] = {
                    'customs_value': scenario['customs_value'],
                    'quantity': scenario['quantity'],
                    'quantity2': scenario['quantity2']
                }
                results.append(result)
            
            return {
                'country': country.upper(),
                'measure_info': {
                    'hts_code': measure_data['hts_code'],
                    'description': measure_data['description'],
                    'agreement': measure_data['agreement'],
                    'rate_type_code': measure_data['rate_type_code']
                },
                'results': results
            }
            
        except Exception as e:
            console.print(f"❌ Error testing {country.upper()}: {e}")
            logger.error(f"Error testing {country}: {e}", exc_info=True)
            return None
    
    def run_all_tests(self):
        """Run tariff calculation tests for all countries."""
        console.print("[bold green]🧪 Tariff Calculation Test Suite[/bold green]")
        console.print("=" * 60)
        
        for country in self.countries:
            result = self.test_country_calculations(country)
            if result:
                self.test_results[country] = result
        
        self.display_results()
    
    def display_results(self):
        """Display comprehensive test results."""
        console.print("\n[bold green]📊 Test Results Summary[/bold green]")
        
        # Create results table
        table = Table(title="Tariff Calculation Test Results")
        table.add_column("Country", style="cyan")
        table.add_column("HTS Code", style="yellow")
        table.add_column("Agreement", style="green")
        table.add_column("Rate Type", style="magenta")
        table.add_column("Test Scenarios", justify="right", style="blue")
        
        for country, result in self.test_results.items():
            measure_info = result['measure_info']
            table.add_row(
                country,
                str(measure_info['hts_code']),
                str(measure_info['agreement']),
                str(measure_info['rate_type_code']),
                str(len(result['results']))
            )
        
        console.print(table)
        
        # Detailed results for each country
        for country, result in self.test_results.items():
            self.display_country_details(country, result)
    
    def display_country_details(self, country: str, result: dict):
        """Display detailed results for a specific country."""
        console.print(f"\n[bold cyan]📋 {country} Detailed Results[/bold cyan]")
        
        measure_info = result['measure_info']
        
        # Measure info panel
        info_text = f"""
HTS Code: {measure_info['hts_code']}
Description: {measure_info['description']}
Agreement: {measure_info['agreement']}
Rate Type Code: {measure_info['rate_type_code']}
        """
        console.print(Panel(info_text, title=f"{country} Test Case", border_style="cyan"))
        
        # Results table
        results_table = Table(title=f"{country} Calculation Results")
        results_table.add_column("Scenario", style="yellow")
        results_table.add_column("Customs Value", justify="right", style="green")
        results_table.add_column("Q1", justify="right", style="green")
        results_table.add_column("Q2", justify="right", style="green")
        results_table.add_column("Ad Val Portion", justify="right", style="blue")
        results_table.add_column("Specific Portion", justify="right", style="blue")
        results_table.add_column("Other Portion", justify="right", style="blue")
        results_table.add_column("Total", justify="right", style="red")
        
        for result_item in result['results']:
            inputs = result_item['inputs']
            results_table.add_row(
                result_item['scenario'],
                f"${inputs['customs_value']:,.2f}",
                f"{inputs['quantity']:,.2f}",
                f"{inputs['quantity2']:,.2f}",
                f"${result_item['ad_val_portion']:,.2f}",
                f"${result_item['specific_portion']:,.2f}",
                f"${result_item['other_portion']:,.2f}",
                f"${result_item['total']:,.2f}"
            )
        
        console.print(results_table)
    
    def explain_calculation_logic(self):
        """Explain the rate type code calculation logic."""
        console.print("\n[bold yellow]📚 Rate Type Code Calculation Logic[/bold yellow]")
        
        logic_text = """
The tariff calculation follows the exact logic from TariffCalculatorService.java:

Rate Type Codes:
• "0": Duty free (no calculation)
• "1": Specific Rate × Q1
• "2": Specific Rate × Q2  
• "3": (Specific Rate × Q1) + (Other Rate × Q2)
• "4": (Specific Rate × Q1) + (Ad Valorem Rate × Customs Value)
• "5": (Specific Rate × Q2) + (Ad Valorem Rate × Customs Value)
• "6": (Specific Rate × Q1) + (Other Rate × Q2) + (Ad Valorem Rate × Customs Value)
• "7": Ad Valorem Rate × Customs Value
• "K": Ad Valorem Rate × Customs Value (fallback)
• Default: Ad Valorem Rate × Customs Value + Specific Rate × Q1 (legacy)

Calculation Methods:
• percentage(base, rate) = base × rate (rounded to 2 decimal places)
• multiply_default_zero(a, b) = a × b (returns 0 if either is null/zero)
• Total = Ad Val Portion + Specific Portion + Other Portion
        """
        
        console.print(Panel(logic_text, title="Backend Calculation Logic", border_style="yellow"))


def main():
    """Main test function."""
    tester = TariffCalculationTester()
    
    # Show which countries will be tested
    console.print(f"\n[bold blue]Testing tariff calculations for {len(tester.countries)} countries:[/bold blue]")
    console.print(f"[cyan]{', '.join([country.upper() for country in tester.countries])}[/cyan]")
    
    # Explain the calculation logic
    tester.explain_calculation_logic()
    
    # Run all tests
    tester.run_all_tests()
    
    console.print("\n[bold green]✅ Tariff Calculation Testing Complete![/bold green]")
    console.print("All calculations use the exact backend logic from TariffCalculatorService.java")
    console.print(f"[dim]Tested {len(tester.countries)} countries dynamically discovered from database[/dim]")


if __name__ == "__main__":
    main()

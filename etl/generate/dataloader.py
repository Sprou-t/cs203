# -*- coding: utf-8 -*-
"""
Data Loader for Tariff Data ETL

This module loads processed tariff data for multiple countries and years
while preserving the rate_type_code and HTS structure.
"""

import pandas as pd
import numpy as np
import os
from typing import List, Dict, Optional, Tuple
from datetime import datetime
import logging

logger = logging.getLogger(__name__)


class DataLoader:
    """Loads tariff data for multiple countries and years."""
    
    def __init__(self, base_data_path: str = "data/raw/tariff_database_2025.txt"):
        """
        Initialize the data loader.
        
        Args:
            base_data_path (str): Path to the base tariff data file
        """
        self.base_data_path = base_data_path
        self.base_data = None
        self.countries = []
        self.years = list(range(2000, 2026))  # 2000-2025
        
        # Rate patterns based on real-world observations
        self.rate_patterns = {
            'ad_valorem': {
                'min': 0.0,
                'max': 0.50,  # 50% max
                'common_range': (0.02, 0.15)  # 2-15% most common
            },
            'specific': {
                'min': 0.0,
                'max': 5.0,   # $5 per unit max
                'common_range': (0.1, 1.0)    # $0.1-$1 most common
            },
            'other': {
                'min': 0.0,
                'max': 0.10,  # 10% max
                'common_range': (0.0, 0.05)   # 0-5% most common
            }
        }
    
    def load_base_data(self) -> pd.DataFrame:
        """Load the base tariff data."""
        try:
            # Try different encodings
            encodings = ['utf-8', 'latin-1', 'cp1252', 'iso-8859-1']
            
            for encoding in encodings:
                try:
                    self.base_data = pd.read_csv(self.base_data_path, low_memory=False, encoding=encoding)
                    logger.info(f"Loaded base data with {len(self.base_data)} rows using {encoding} encoding")
                    return self.base_data
                except UnicodeDecodeError:
                    continue
            
            # If all encodings fail, try with error handling
            self.base_data = pd.read_csv(self.base_data_path, low_memory=False, encoding='utf-8', errors='replace')
            logger.info(f"Loaded base data with {len(self.base_data)} rows using utf-8 with error replacement")
            return self.base_data
            
        except Exception as e:
            logger.error(f"Error loading base data: {e}")
            raise
    
    def set_countries(self, countries: List[str]):
        """
        Set the list of countries to load data for.
        
        Args:
            countries (List[str]): List of ISO3 country codes
        """
        self.countries = countries
        logger.info(f"Set countries: {countries}")
    
    def set_years(self, start_year: int = 2000, end_year: int = 2025):
        """
        Set the range of years to load data for.
        
        Args:
            start_year (int): Starting year
            end_year (int): Ending year (inclusive)
        """
        self.years = list(range(start_year, end_year + 1))
        logger.info(f"Set years: {self.years}")
    
    def generate_rate_values(self, rate_type_code: str, num_values: int, usa_rates: pd.Series = None) -> Tuple[np.ndarray, np.ndarray, np.ndarray]:
        """
        Generate realistic rate values based on rate type code and US baseline rates.
        
        Args:
            rate_type_code (str): The rate type code (0, 4, 7, K, etc.)
            num_values (int): Number of values to generate
            usa_rates (pd.Series): US baseline rates for this HTS code
            
        Returns:
            Tuple[np.ndarray, np.ndarray, np.ndarray]: (ad_val_rates, specific_rates, other_rates)
        """
        # Initialize arrays
        ad_val_rates = np.zeros(num_values)
        specific_rates = np.zeros(num_values)
        other_rates = np.zeros(num_values)
        
        # Special case: rate_type_code = 0 means duty-free (all rates must be 0)
        if rate_type_code == '0':
            return ad_val_rates, specific_rates, other_rates
        
        # Generate rates based on rate type and US baseline
        if usa_rates is not None:
            # Use US rates as baseline with ±70% variation
            usa_ad_val = usa_rates.get('mfn_ad_val_rate', 0.0) if pd.notna(usa_rates.get('mfn_ad_val_rate')) else 0.0
            usa_specific = usa_rates.get('mfn_specific_rate', 0.0) if pd.notna(usa_rates.get('mfn_specific_rate')) else 0.0
            usa_other = usa_rates.get('mfn_other_rate', 0.0) if pd.notna(usa_rates.get('mfn_other_rate')) else 0.0
            
            # Generate rates with ±70% variation from US rates, bounded between 0% and 100%
            if usa_ad_val > 0:
                variation = np.random.uniform(-0.7, 0.7, num_values)
                ad_val_rates = np.clip(usa_ad_val * (1 + variation), 0.0, 1.0)
            
            if usa_specific > 0:
                variation = np.random.uniform(-0.7, 0.7, num_values)
                specific_rates = np.clip(usa_specific * (1 + variation), 0.0, 1.0)
            
            if usa_other > 0:
                variation = np.random.uniform(-0.7, 0.7, num_values)
                other_rates = np.clip(usa_other * (1 + variation), 0.0, 1.0)
        else:
            # Fallback to original random generation if no US rates available
            if rate_type_code in ['7']:  # Ad valorem only
                ad_val_rates = np.random.uniform(0.01, 0.5, num_values)
                
            elif rate_type_code == 'K':  # Specific rate only
                specific_rates = np.random.uniform(0.01, 0.3, num_values)
                
            elif rate_type_code == '4':  # Compound (both ad valorem and specific)
                ad_val_rates = np.random.uniform(0.01, 0.3, num_values)
                specific_rates = np.random.uniform(0.01, 0.2, num_values)
            
            # Other rates (always can be present)
            other_rates = np.random.uniform(0.01, 0.1, num_values)
        
        # Truncate all rates to 4 decimal places
        ad_val_rates = np.round(ad_val_rates, 4)
        specific_rates = np.round(specific_rates, 4)
        other_rates = np.round(other_rates, 4)
        
        return ad_val_rates, specific_rates, other_rates
    
    def generate_rate_type_codes(self, num_values: int, country: str) -> List[str]:
        """
        Generate realistic rate type codes for a country.
        
        Args:
            num_values (int): Number of rate type codes to generate
            country (str): Country code
            
        Returns:
            List[str]: List of rate type codes
        """
        # Define realistic rate type distributions by country type
        if country == 'USA':
            # USA: More diverse rate types
            rate_weights = {
                '0': 0.15,  # 15% duty-free
                '7': 0.60,  # 60% ad valorem
                '4': 0.20,  # 20% compound
                'K': 0.05   # 5% specific
            }
        elif country in ['CHN', 'DEU', 'JPN', 'GBR', 'FRA', 'ITA']:  # Major economies
            rate_weights = {
                '0': 0.10,  # 10% duty-free
                '7': 0.70,  # 70% ad valorem
                '4': 0.15,  # 15% compound
                'K': 0.05   # 5% specific
            }
        else:  # Other countries
            rate_weights = {
                '0': 0.20,  # 20% duty-free
                '7': 0.65,  # 65% ad valorem
                '4': 0.10,  # 10% compound
                'K': 0.05   # 5% specific
            }
        
        # Generate rate type codes based on weights
        rate_types = list(rate_weights.keys())
        weights = list(rate_weights.values())
        
        return np.random.choice(rate_types, size=num_values, p=weights).tolist()
    
    def generate_synthetic_data(self, output_dir: str = "data/generated") -> Dict[str, str]:
        """
        Load tariff data for all countries and years.
        Creates separate files for each country.
        
        Args:
            output_dir (str): Directory to save the generated data files
            
        Returns:
            Dict[str, str]: Dictionary mapping country codes to file paths
        """
        if self.base_data is None:
            self.load_base_data()
        
        if not self.countries:
            raise ValueError("No countries set. Use set_countries() first.")
        
        logger.info(f"Loading data for {len(self.countries)} countries and {len(self.years)} years")
        
        # Ensure output directory exists
        os.makedirs(output_dir, exist_ok=True)
        
        generated_files = {}
        
        for country in self.countries:
            logger.info(f"Loading data for {country}...")
            
            country_data = []
            
            for year in self.years:
                logger.info(f"  Processing year {year} for {country}")
                
                # Create a copy of base data for this country/year
                country_year_data = self.base_data.copy()
                
                # Add country and year columns
                country_year_data['import_country'] = country
                country_year_data['year'] = year
                
                # Add import_country_id (using correct database mappings)
                country_to_id = {
                    'USA': 237, 'CHN': 46, 'DEU': 84, 'JPN': 113, 'GBR': 235,
                    'FRA': 77, 'ITA': 111, 'CAN': 41, 'MEX': 142, 'KOR': 119
                }
                country_year_data['import_country_id'] = country_to_id.get(country, 237)
                
                # Generate synthetic rates for each row
                num_rows = len(country_year_data)
                
                # Generate rate type codes (not just preserve US values)
                rate_type_codes = self.generate_rate_type_codes(len(country_year_data), country)
                
                # Generate rates for each row using US rates as baseline
                for i, rate_type in enumerate(rate_type_codes):
                    # Get US rates for this HTS code as baseline
                    usa_rates = None
                    if country != 'USA':  # Don't use US rates for USA itself
                        usa_row = country_year_data.iloc[i]  # This row contains the original US rates
                        usa_rates = pd.Series({
                            'mfn_ad_val_rate': usa_row.get('mfn_ad_val_rate', 0.0),
                            'mfn_specific_rate': usa_row.get('mfn_specific_rate', 0.0),
                            'mfn_other_rate': usa_row.get('mfn_other_rate', 0.0)
                        })
                    
                    ad_val, specific, other = self.generate_rate_values(rate_type, 1, usa_rates)
                    
                    # Update the rate type code and rate columns
                    country_year_data.iloc[i, country_year_data.columns.get_loc('mfn_rate_type_code')] = rate_type
                    country_year_data.iloc[i, country_year_data.columns.get_loc('mfn_ad_val_rate')] = ad_val[0]
                    country_year_data.iloc[i, country_year_data.columns.get_loc('mfn_specific_rate')] = specific[0]
                    country_year_data.iloc[i, country_year_data.columns.get_loc('mfn_other_rate')] = other[0]
                
                country_data.append(country_year_data)
            
            # Combine all years for this country
            final_country_data = pd.concat(country_data, ignore_index=True)
            
            # Reorder columns to put country and year first
            cols = final_country_data.columns.tolist()
            cols = ['import_country', 'year'] + [col for col in cols if col not in ['import_country', 'year']]
            final_country_data = final_country_data[cols]
            
            # Save the data for this country
            output_path = os.path.join(output_dir, f"tariff_data_{country}_{min(self.years)}_{max(self.years)}.csv")
            final_country_data.to_csv(output_path, index=False)
            
            generated_files[country] = output_path
            
            logger.info(f"Loaded data for {country}: {len(final_country_data)} rows saved to {output_path}")
        
        logger.info(f"Loaded data for {len(self.countries)} countries")
        return generated_files
    
    def generate_country_specific_data(self, country: str, years: List[int], 
                                     output_path: str = None) -> pd.DataFrame:
        """
        Load tariff data for a specific country and years.
        
        Args:
            country (str): ISO3 country code
            years (List[int]): List of years
            output_path (str): Path to save the data
            
        Returns:
            pd.DataFrame: Generated synthetic data
        """
        if output_path is None:
            output_path = f"data/processed/tariff_data_{country}_{min(years)}_{max(years)}.csv"
        
        # Set single country and specific years
        self.set_countries([country])
        self.set_years(min(years), max(years))
        
        return self.generate_synthetic_data(output_path)


def generate_synthetic_tariff_data(countries: List[str], 
                                 start_year: int = 2000, 
                                 end_year: int = 2025,
                                 output_dir: str = "data/generated") -> Dict[str, str]:
    """
    Convenience function to load tariff data.
    
    Args:
        countries (List[str]): List of ISO3 country codes
        start_year (int): Starting year
        end_year (int): Ending year
        output_dir (str): Directory to save the data files
        
    Returns:
        Dict[str, str]: Dictionary mapping country codes to file paths
    """
    generator = DataLoader()
    generator.set_countries(countries)
    generator.set_years(start_year, end_year)
    
    return generator.generate_synthetic_data(output_dir)


def main():
    """Main CLI function for loading processed data for new countries."""
    import argparse
    
    parser = argparse.ArgumentParser(
        description='Load processed data for new countries using data loading',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
    python dataloader.py --countries CAN,MEX,KOR --year 2025
    python dataloader.py --countries BRA --year 2025
    python dataloader.py --countries CAN,MEX,KOR,BRA --year 2025
        """
    )
    
    parser.add_argument(
        '--countries',
        required=True,
        help='Comma-separated list of ISO3 country codes (e.g., CAN,MEX,KOR)'
    )
    
    parser.add_argument(
        '--year',
        type=int,
        default=2025,
        help='Year for the generated data (default: 2025)'
    )
    
    parser.add_argument(
        '--base-data-path',
        default='data/processed/tariff_data_USA_2025_2025.csv',
        help='Path to base tariff data file (default: USA 2025 data)'
    )
    
    parser.add_argument(
        '--output-dir',
        default='data/processed',
        help='Output directory for generated files (default: data/processed)'
    )
    
    args = parser.parse_args()
    
    # Set up logging
    logging.basicConfig(
        level=logging.INFO,
        format='%(levelname)s:%(name)s:%(message)s'
    )
    logger = logging.getLogger(__name__)
    
    # Parse countries
    country_codes = [code.strip().upper() for code in args.countries.split(',')]
    
    logger.info("🚀 Data Loader for New Countries")
    logger.info("=" * 60)
    logger.info(f"Countries: {', '.join(country_codes)}")
    logger.info(f"Year: {args.year}")
    logger.info(f"Base data path: {args.base_data_path}")
    
    # Check if base data file exists
    if not os.path.exists(args.base_data_path):
        logger.error(f"Base data file not found: {args.base_data_path}")
        logger.error("Please ensure the base tariff data file exists.")
        return False
    
    try:
        # Initialize the data loader
        generator = DataLoader(base_data_path=args.base_data_path)
        
        # Set countries and year
        generator.set_countries(country_codes)
        generator.set_years(args.year, args.year)  # Single year
        
        # Load data
        logger.info("Starting data loading...")
        generated_files = generator.generate_synthetic_data(output_dir=args.output_dir)
        
        # Report results
        logger.info("✅ Data loading completed!")
        logger.info("Loaded files:")
        for country, file_path in generated_files.items():
            logger.info(f"  {country}: {file_path}")
        
        # Instructions for next steps
        logger.info("\n📋 Next Steps:")
        logger.info("1. Run ETL pipeline to process the loaded data:")
        logger.info(f"   python convert_to_dataframes_generic.py --countries {','.join(country_codes)}")
        logger.info("2. Seed the database with the processed data:")
        logger.info(f"   python seed_database.py --countries {','.join(country_codes)}")
        logger.info("3. Verify the data in the database:")
        logger.info("   python check_db_state.py")
        
        return True
        
    except Exception as e:
        logger.error(f"❌ Error loading data: {e}")
        import traceback
        traceback.print_exc()
        return False


if __name__ == "__main__":
    success = main()
    exit(0 if success else 1)

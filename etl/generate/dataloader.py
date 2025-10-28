# -*- coding: utf-8 -*-
"""
Data Loader for Tariff Data ETL

This module loads processed tariff data for multiple countries and years
while preserving the rate_type_code and HTS structure.
"""

import pandas as pd
import numpy as np
import os
import sys
from pathlib import Path
import hashlib
from typing import List, Dict, Optional, Tuple
from datetime import datetime
import logging

# Ensure src directory is importable for shared configs
current_dir = Path(__file__).parent
src_dir = current_dir.parent / 'src'
if str(src_dir) not in sys.path:
    sys.path.append(str(src_dir))

from config.importer_config import PRESEED_IMPORTERS, PRESEED_IMPORTER_ID_MAP

logger = logging.getLogger(__name__)


class DataLoader:
    """Loads tariff data for multiple countries and years."""

    VARIATION_MAX = 0.7  # +/- 70%
    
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
        
        # Rate patterns used when no baseline exists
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
    
    @staticmethod
    def _hash_to_unit_interval(key: str) -> float:
        """Convert a string key to a deterministic float in [0, 1]."""
        digest = hashlib.sha256(key.encode('utf-8')).digest()
        raw = int.from_bytes(digest[:8], 'big')
        return raw / float(2**64 - 1)

    def _deterministic_variation(self, country: str, hts_code: str, component: str) -> float:
        """Return deterministic variation in range [-VARIATION_MAX, VARIATION_MAX]."""
        value = self._hash_to_unit_interval(f"{country}|{hts_code}|{component}")
        return -self.VARIATION_MAX + value * (2 * self.VARIATION_MAX)

    def _scale_fallback_rate(self, component: str, country: str, hts_code: str) -> float:
        """Generate a fallback rate when no baseline exists."""
        pattern = self.rate_patterns[component]
        value = self._hash_to_unit_interval(f"{country}|{hts_code}|{component}|fallback")
        min_val, max_val = pattern['common_range']
        generated = min_val + value * (max_val - min_val)
        return np.clip(generated, pattern['min'], pattern['max'])

    def _select_rate_type(self, country: str, hts_code: str, rate_weights: Dict[str, float]) -> str:
        """Deterministically choose a rate type based on configured weights."""
        value = self._hash_to_unit_interval(f"{country}|{hts_code}|rate_type")
        cumulative = 0.0
        for rate_type, weight in rate_weights.items():
            cumulative += weight
            if value <= cumulative:
                return rate_type
        # Fallback to the last option if cumulative precision issues occur
        return list(rate_weights.keys())[-1]
    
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
    
    def set_years(self, start_year: int = 2000, end_year: int = 2025) -> None:
        """
        Set the range of years to load data for.
        
        Args:
            start_year (int): Starting year
            end_year (int): Ending year (inclusive)
        """
        self.years = list(range(start_year, end_year + 1))
        logger.info(f"Set years: {self.years}")
    
    def generate_rate_values(
        self,
        rate_type_code: str,
        import_country_code: str,
        hts_code: str,
        usa_rates: Optional[pd.Series] = None
    ) -> Tuple[float, float, float]:
        """
        Generate deterministic rate values based on rate type and baseline.
        
        Args:
            rate_type_code (str): The rate type code (0, 4, 7, K, etc.)
            import_country_code (str): ISO3 importer code
            hts_code (str): HTS code identifier
            usa_rates (pd.Series): US baseline rates for this HTS code
            
        Returns:
            Tuple[float, float, float]: (ad_val_rate, specific_rate, other_rate)
        """
        if rate_type_code == '0':
            return 0.0, 0.0, 0.0

        ad_val_rate = 0.0
        specific_rate = 0.0
        other_rate = 0.0

        if usa_rates is not None:
            usa_ad_val = usa_rates.get('mfn_ad_val_rate', 0.0) if pd.notna(usa_rates.get('mfn_ad_val_rate')) else 0.0
            usa_specific = usa_rates.get('mfn_specific_rate', 0.0) if pd.notna(usa_rates.get('mfn_specific_rate')) else 0.0
            usa_other = usa_rates.get('mfn_other_rate', 0.0) if pd.notna(usa_rates.get('mfn_other_rate')) else 0.0
            
            if usa_ad_val > 0:
                variation = self._deterministic_variation(import_country_code, hts_code, 'ad_val_rate')
                ad_val_rate = np.clip(usa_ad_val * (1 + variation), 0.0, 1.0)
            
            if usa_specific > 0:
                variation = self._deterministic_variation(import_country_code, hts_code, 'specific_rate')
                specific_rate = np.clip(usa_specific * (1 + variation), 0.0, 1.0)
            
            if usa_other > 0:
                variation = self._deterministic_variation(import_country_code, hts_code, 'other_rate')
                other_rate = np.clip(usa_other * (1 + variation), 0.0, 1.0)
        else:
            # Fallback: generate deterministic synthetic rates within realistic ranges
            ad_val_rate = self._scale_fallback_rate('ad_valorem', import_country_code, hts_code)
            specific_rate = self._scale_fallback_rate('specific', import_country_code, hts_code)
            other_rate = self._scale_fallback_rate('other', import_country_code, hts_code)

        return (round(ad_val_rate, 4), round(specific_rate, 4), round(other_rate, 4))

    def generate_rate_type_codes(self, country: str, hts_codes: pd.Series) -> List[str]:
        """
        Generate deterministic rate type codes for a country/HTS combination.
        
        Args:
            country (str): Country code
            hts_codes (pd.Series): Series of HTS codes corresponding to rows
            
        Returns:
            List[str]: List of rate type codes
        """
        if country == 'USA':
            return hts_codes.apply(lambda _: '7').tolist()  # MFN baseline already present

        if country in ['CHN', 'DEU', 'JPN', 'GBR', 'FRA', 'ITA', 'USA']:
            rate_weights = {
                '0': 0.10,
                '7': 0.70,
                '4': 0.15,
                'K': 0.05
            }
        else:
            rate_weights = {
                '0': 0.20,
                '7': 0.65,
                '4': 0.10,
                'K': 0.05
            }

        rate_types = []
        for hts_code in hts_codes.astype(str):
            rate_types.append(self._select_rate_type(country, hts_code, rate_weights))
        return rate_types
    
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
            importer_id = PRESEED_IMPORTER_ID_MAP.get(country, PRESEED_IMPORTER_ID_MAP.get('USA', 237))
            
            for year in self.years:
                logger.info(f"  Processing year {year} for {country}")
                
                # Create a copy of base data for this country/year
                country_year_data = self.base_data.copy()
                
                # Add country and year columns
                country_year_data['import_country'] = country
                country_year_data['year'] = year
                country_year_data['import_country_id'] = importer_id

                # Skip mutation for USA to preserve baseline data
                if country != 'USA':
                    hts_values = country_year_data['hts8'].astype(str)
                    rate_type_codes = self.generate_rate_type_codes(country, hts_values)

                    rate_type_col_idx = country_year_data.columns.get_loc('mfn_rate_type_code')
                    ad_val_col_idx = country_year_data.columns.get_loc('mfn_ad_val_rate')
                    specific_col_idx = country_year_data.columns.get_loc('mfn_specific_rate')
                    other_col_idx = country_year_data.columns.get_loc('mfn_other_rate')

                for i, rate_type in enumerate(rate_type_codes):
                        hts_code = hts_values.iloc[i]
                        usa_rates = self.base_data.iloc[i]
                        ad_val, specific, other = self.generate_rate_values(
                            rate_type,
                            country,
                            hts_code,
                            usa_rates=usa_rates if country != 'USA' else None
                        )

                        country_year_data.iat[i, rate_type_col_idx] = rate_type
                        country_year_data.iat[i, ad_val_col_idx] = ad_val
                        country_year_data.iat[i, specific_col_idx] = specific
                        country_year_data.iat[i, other_col_idx] = other
                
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

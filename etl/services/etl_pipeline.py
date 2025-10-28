#!/usr/bin/env python3
"""
Complete ETL Pipeline Wrapper

This script provides a single command to run the complete ETL pipeline:
1. Load/generate data for specified countries
2. Convert raw data to clean DataFrames
3. Seed the database with processed data

Usage:
    python etl_pipeline.py --countries USA,CHN,FRA
    python etl_pipeline.py --countries IND --year 2025
"""

import os
import sys
import argparse
import logging
from pathlib import Path
from typing import List

# Add src directory to path for imports
current_dir = Path(__file__).parent
etl_dir = current_dir.parent
src_dir = etl_dir / 'src'
sys.path.append(str(src_dir))
sys.path.append(str(etl_dir))

# Import ETL components
from generate.dataloader import DataLoader
from load.database_seeder import DatabaseSeeder
from config.importer_config import PRESEED_IMPORTERS, PRESEED_IMPORTER_ID_MAP

# Set up logging
logging.basicConfig(
    level=logging.INFO,
    format='%(levelname)s:%(name)s:%(message)s'
)
logger = logging.getLogger(__name__)


class CompleteETLPipeline:
    """Complete ETL pipeline wrapper that handles data loading, DataFrame conversion, and database seeding."""
    DEFAULT_PRESEED_IMPORTERS = PRESEED_IMPORTERS
    DEFAULT_PRESEED_IMPORTER_ID_MAP = PRESEED_IMPORTER_ID_MAP
    
    def __init__(self, base_data_path: str = "data/processed/tariff_data_USA_2025_2025.csv"):
        """
        Initialize the complete ETL pipeline.
        
        Args:
            base_data_path (str): Path to the base tariff data file
        """
        self.base_data_path = base_data_path
        self.data_loader = DataLoader(base_data_path)
        self.db_seeder = DatabaseSeeder()
        
    def run_complete_pipeline(self, countries: List[str], year: int = 2025, 
                            skip_data_loading: bool = False, 
                            skip_dataframe_conversion: bool = False,
                            skip_database_seeding: bool = False) -> bool:
        """
        Run the complete ETL pipeline for specified countries.
        
        Args:
            countries (List[str]): List of ISO3 country codes
            year (int): Year for the data
            skip_data_loading (bool): Skip data loading step
            skip_dataframe_conversion (bool): Skip DataFrame conversion step
            skip_database_seeding (bool): Skip database seeding step
            
        Returns:
            bool: True if pipeline completed successfully, False otherwise
        """
        try:
            logger.info("🚀 Complete ETL Pipeline")
            logger.info("=" * 60)
            logger.info(f"Countries: {', '.join(countries)}")
            logger.info(f"Year: {year}")
            logger.info(f"Base data path: {self.base_data_path}")
            
            # Step 1: Load/Generate Data
            if not skip_data_loading:
                logger.info("\n📥 Step 1: Loading Data")
                logger.info("-" * 30)
                self._load_data(countries, year)
            else:
                logger.info("\n⏭️  Step 1: Skipping Data Loading")
            
            # Step 2: Convert to DataFrames
            if not skip_dataframe_conversion:
                logger.info("\n🔄 Step 2: Converting to DataFrames")
                logger.info("-" * 30)
                self._convert_to_dataframes(countries)
            else:
                logger.info("\n⏭️  Step 2: Skipping DataFrame Conversion")
            
            # Step 3: Seed Database
            if not skip_database_seeding:
                logger.info("\n💾 Step 3: Seeding Database")
                logger.info("-" * 30)
                self._seed_database(countries)
            else:
                logger.info("\n⏭️  Step 3: Skipping Database Seeding")
            
            logger.info("\n✅ Complete ETL Pipeline Finished Successfully!")
            logger.info(f"Processed countries: {', '.join(countries)}")
            
            return True
            
        except Exception as e:
            logger.error(f"❌ Pipeline failed: {e}")
            import traceback
            traceback.print_exc()
            return False
    
    def _load_data(self, countries: List[str], year: int):
        """Load/generate data for specified countries."""
        try:
            # Check if base data file exists
            if not os.path.exists(self.base_data_path):
                logger.error(f"Base data file not found: {self.base_data_path}")
                logger.error("Please ensure the base tariff data file exists.")
                raise FileNotFoundError(f"Base data file not found: {self.base_data_path}")
            
            # Set countries and year
            self.data_loader.set_countries(countries)
            self.data_loader.set_years(year, year)  # Single year
            
            # Load data
            logger.info("Starting data loading...")
            generated_files = self.data_loader.generate_synthetic_data(output_dir="data/processed")
            
            # Report results
            logger.info("✅ Data loading completed!")
            logger.info("Loaded files:")
            for country, file_path in generated_files.items():
                logger.info(f"  {country}: {file_path}")
                
        except Exception as e:
            logger.error(f"Error in data loading step: {e}")
            raise
    
    def _convert_to_dataframes(self, countries: List[str]):
        """Convert raw data to clean DataFrames."""
        try:
            # Import convert_to_dataframes function
            from convert_to_dataframes import main as convert_main
            
            # Create a temporary sys.argv for the convert script
            original_argv = sys.argv.copy()
            
            try:
                # Set up arguments for convert_to_dataframes
                countries_str = ','.join(countries)
                sys.argv = ['convert_to_dataframes.py', '--countries', countries_str]
                
                # Run the conversion
                logger.info("Starting DataFrame conversion...")
                convert_main()
                logger.info("✅ DataFrame conversion completed!")
                
            finally:
                # Restore original sys.argv
                sys.argv = original_argv
                
        except Exception as e:
            logger.error(f"Error in DataFrame conversion step: {e}")
            raise
    
    def _seed_database(self, countries: List[str]):
        """Seed the database with processed data."""
        try:
            # Import seed_database function
            from seed_database import main as seed_main
            
            # Create a temporary sys.argv for the seed script
            original_argv = sys.argv.copy()
            
            try:
                # Set up arguments for seed_database
                countries_str = ','.join(countries)
                sys.argv = ['seed_database.py', '--countries', countries_str]
                
                # Run the seeding
                logger.info("Starting database seeding...")
                seed_main()
                logger.info("✅ Database seeding completed!")
                
            finally:
                # Restore original sys.argv
                sys.argv = original_argv
                
        except Exception as e:
            logger.error(f"Error in database seeding step: {e}")
            raise


def main():
    """Main CLI function for the complete ETL pipeline."""
    parser = argparse.ArgumentParser(
        description='Complete ETL Pipeline: Load data, convert to DataFrames, and seed database',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
    # Complete pipeline for multiple countries
    python etl_pipeline.py --countries USA,CHN,FRA
    
    # Complete pipeline for India with specific year
    python etl_pipeline.py --countries IND --year 2025
    
    # Skip data loading (if data already exists)
    python etl_pipeline.py --countries CAN --skip-data-loading
    
    # Only convert to DataFrames and seed (skip data loading)
    python etl_pipeline.py --countries MEX --skip-data-loading
    
    # Only seed database (skip data loading and conversion)
    python etl_pipeline.py --countries KOR --skip-data-loading --skip-dataframe-conversion
        """
    )
    
    parser.add_argument(
        '--countries',
        required=False,
        help='Comma-separated list of ISO3 country codes (e.g., USA,CHN,FRA). Defaults to preseed importers.'
    )
    
    parser.add_argument(
        '--year',
        type=int,
        default=2025,
        help='Year for the data (default: 2025)'
    )
    
    parser.add_argument(
        '--base-data-path',
        default='data/processed/tariff_data_USA_2025_2025.csv',
        help='Path to base tariff data file (default: USA 2025 data)'
    )
    
    parser.add_argument(
        '--skip-data-loading',
        action='store_true',
        help='Skip the data loading step'
    )
    
    parser.add_argument(
        '--skip-dataframe-conversion',
        action='store_true',
        help='Skip the DataFrame conversion step'
    )
    
    parser.add_argument(
        '--skip-database-seeding',
        action='store_true',
        help='Skip the database seeding step'
    )
    
    args = parser.parse_args()
    
    # Parse countries: use provided list or fall back to configured preseed importers
    if args.countries:
        country_codes = [code.strip().upper() for code in args.countries.split(',')]
    else:
        logger.info("No countries specified; using configured preseed importers")
        country_codes = PRESEED_IMPORTERS
    
    # Initialize and run pipeline
    pipeline = CompleteETLPipeline(base_data_path=args.base_data_path)
    
    success = pipeline.run_complete_pipeline(
        countries=country_codes,
        year=args.year,
        skip_data_loading=args.skip_data_loading,
        skip_dataframe_conversion=args.skip_dataframe_conversion,
        skip_database_seeding=args.skip_database_seeding
    )
    
    return success


if __name__ == "__main__":
    success = main()
    exit(0 if success else 1)

#!/usr/bin/env python3
"""
Database Seeding Script

This script seeds the database with ETL-generated data.
It loads countries, agreement types, country agreement pairs, HTS codes, and tariff measures.

Usage:
    python seed_database.py --countries USA,CHN,FRA,GBR
    python seed_database.py --countries USA  # Single country
    python seed_database.py --countries USA,CHN,FRA,GBR,DEU,ITA,JPN  # All available countries
"""

import os
import sys
import argparse
import logging
from pathlib import Path
from dotenv import load_dotenv

# Add the src directory to the path
current_dir = Path(__file__).parent
src_dir = current_dir.parent / 'src'
sys.path.append(str(src_dir))

from load.database_seeder import DatabaseSeeder
from config.importer_config import PRESEED_IMPORTERS

# Set up logging
logging.basicConfig(level=logging.INFO, format='%(levelname)s:%(name)s:%(message)s')
logger = logging.getLogger(__name__)

def main():
    """Main seeding function."""
    # Parse command line arguments
    parser = argparse.ArgumentParser(description='Seed database with ETL-generated data')
    parser.add_argument('--countries', 
                       help='Comma-separated list of country codes. Defaults to preseed importers.')
    
    args = parser.parse_args()
    
    # Parse countries: use provided list or fall back to configuration
    if args.countries:
        country_codes = [x.strip().upper() for x in args.countries.split(',')]
    else:
        logger.info("No countries specified; using configured preseed importers")
        country_codes = PRESEED_IMPORTERS
    
    # Load environment variables
    load_dotenv()
    
    # Database configuration from environment variables
    connection_config = {
        'host': os.getenv('POSTGRES_HOST', '127.0.0.1'),  # Use 127.0.0.1 instead of localhost
        'port': int(os.getenv('POSTGRES_PORT', 5432)),
        'database': os.getenv('POSTGRES_DB', 'cs203db_dev'),
        'user': os.getenv('POSTGRES_USER', 'postgres'),
        'password': os.getenv('POSTGRES_PASSWORD', '.kK3047c')
    }
    
    logger.info("Starting database seeding...")
    logger.info(f"Target database: {connection_config['database']} on {connection_config['host']}:{connection_config['port']}")
    logger.info(f"Countries to seed: {', '.join(country_codes)}")
    
    # Initialize database seeder
    seeder = DatabaseSeeder(connection_config)
    
    try:
        # Connect to database
        seeder.connect()  # This method doesn't return a boolean, it raises exception on failure
        logger.info("✅ Database connection successful!")

        # Normalize country codes and remove duplicates
        countries = sorted({code.lower() for code in country_codes})

        # Load all data
        if seeder.load_all_data(countries):
            logger.info("✅ Database seeding completed successfully!")
            logger.info(f"Seeded data for countries: {', '.join(code.upper() for code in countries)}")
        else:
            logger.error("❌ Database seeding failed")
            return False
            
    except Exception as e:
        logger.error(f"❌ Error during database seeding: {e}")
        return False
    finally:
        # Disconnect from database
        seeder.disconnect()
    
    return True

if __name__ == "__main__":
    success = main()
    sys.exit(0 if success else 1)

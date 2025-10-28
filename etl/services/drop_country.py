#!/usr/bin/env python3
"""
Drop Country from Database

This script removes all data for specific countries from the database.
It safely removes country-specific data while preserving shared data (countries table, HTS codes).

Usage:
    python drop_country.py --countries CAM --confirm
    python drop_country.py --countries CAM,CAN --confirm
    python drop_country.py --countries CAM --dry-run  # Preview what will be deleted
"""

import argparse
import logging
import os
import sys
from pathlib import Path
from dotenv import load_dotenv

# Add the src directory to the path
current_dir = Path(__file__).parent
src_dir = current_dir.parent / 'src'
sys.path.append(str(src_dir))

from database.db_manager import PostgreSQLManager

# Set up logging
logging.basicConfig(level=logging.INFO, format='%(levelname)s:%(name)s:%(message)s')
logger = logging.getLogger(__name__)

class CountryDropper:
    """Handles dropping countries from the database."""
    
    def __init__(self, connection_config: dict = None):
        """Initialize the country dropper."""
        if connection_config and connection_config.get('host') == 'localhost':
            connection_config['host'] = '127.0.0.1'
        
        self.db_manager = PostgreSQLManager(connection_config)
    
    def connect(self):
        """Connect to database."""
        return self.db_manager.connect()
    
    def disconnect(self):
        """Disconnect from database."""
        return self.db_manager.disconnect()
    
    def get_country_info(self, country_codes: list) -> dict:
        """
        Get country information from database.
        
        Args:
            country_codes (list): List of country codes (e.g., ['CAM', 'CAN'])
            
        Returns:
            dict: Country information mapping
        """
        try:
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            # Get country information
            placeholders = ','.join(['%s'] * len(country_codes))
            cursor.execute(f"""
                SELECT country_id, country, iso3 
                FROM countries 
                WHERE iso3 IN ({placeholders})
                ORDER BY country_id
            """, country_codes)
            
            countries = cursor.fetchall()
            cursor.close()
            
            return {row[2]: {'id': row[0], 'name': row[1], 'iso3': row[2]} for row in countries}
            
        except Exception as e:
            logger.error(f"Error getting country info: {e}")
            return {}
    
    def count_country_data(self, country_ids: list) -> dict:
        """
        Count data for specific countries.
        
        Args:
            country_ids (list): List of country IDs
            
        Returns:
            dict: Data counts by table
        """
        try:
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            counts = {}
            
            # Note: Agreement types are shared across countries, so we don't count them
            counts['agreement_types'] = 0
            
            # Count country agreements
            placeholders = ','.join(['%s'] * len(country_ids))
            cursor.execute(f"""
                SELECT COUNT(*) FROM country_agreements 
                WHERE import_country_id IN ({placeholders})
            """, country_ids)
            counts['country_agreements'] = cursor.fetchone()[0]
            
            # Count tariff measures
            cursor.execute(f"""
                SELECT COUNT(*) FROM tariff_measures 
                WHERE import_country_id IN ({placeholders})
            """, country_ids)
            counts['tariff_measures'] = cursor.fetchone()[0]
            
            cursor.close()
            return counts
            
        except Exception as e:
            logger.error(f"Error counting country data: {e}")
            return {}
    
    def dry_run(self, country_codes: list) -> bool:
        """
        Preview what will be deleted without actually deleting.
        
        Args:
            country_codes (list): List of country codes to preview
            
        Returns:
            bool: True if successful
        """
        try:
            logger.info("🔍 DRY RUN - Previewing deletions (no data will be deleted)")
            
            # Get country information
            country_info = self.get_country_info(country_codes)
            
            if not country_info:
                logger.error("❌ No countries found with the specified codes")
                return False
            
            logger.info("📋 Countries that will be affected:")
            for code, info in country_info.items():
                logger.info(f"  {code}: {info['name']} (ID: {info['id']})")
            
            # Count data
            country_ids = [info['id'] for info in country_info.values()]
            counts = self.count_country_data(country_ids)
            
            logger.info("📊 Data that will be deleted:")
            logger.info(f"  Agreement Types: {counts.get('agreement_types', 0):,}")
            logger.info(f"  Country Agreements: {counts.get('country_agreements', 0):,}")
            logger.info(f"  Tariff Measures: {counts.get('tariff_measures', 0):,}")
            
            logger.info("⚠️  Note: Countries and HTS codes will NOT be deleted (shared data)")
            logger.info("💡 To actually delete, run with --confirm flag")
            
            return True
            
        except Exception as e:
            logger.error(f"❌ Error in dry run: {e}")
            return False
    
    def drop_countries(self, country_codes: list) -> bool:
        """
        Drop countries from the database.
        
        Args:
            country_codes (list): List of country codes to drop
            
        Returns:
            bool: True if successful
        """
        try:
            logger.info(f"🗑️  Dropping countries: {', '.join(country_codes)}")
            
            # Get country information
            country_info = self.get_country_info(country_codes)
            
            if not country_info:
                logger.error("❌ No countries found with the specified codes")
                return False
            
            country_ids = [info['id'] for info in country_info.values()]
            
            # Connect to database
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            # Start transaction
            cursor.execute("BEGIN")
            
            try:
                # Delete tariff measures first (due to foreign key constraints)
                placeholders = ','.join(['%s'] * len(country_ids))
                cursor.execute(f"""
                    DELETE FROM tariff_measures 
                    WHERE import_country_id IN ({placeholders})
                """, country_ids)
                tariff_deleted = cursor.rowcount
                logger.info(f"🗑️  Deleted {tariff_deleted:,} tariff measures")
                
                # Delete country agreements
                cursor.execute(f"""
                    DELETE FROM country_agreements 
                    WHERE import_country_id IN ({placeholders})
                """, country_ids)
                agreements_deleted = cursor.rowcount
                logger.info(f"🗑️  Deleted {agreements_deleted:,} country agreements")
                
                # Note: Agreement types are shared across countries, so we don't delete them
                # They will remain in the database for other countries to use
                logger.info("ℹ️  Agreement types preserved (shared across countries)")
                agreement_types_deleted = 0
                
                # Commit transaction
                cursor.execute("COMMIT")
                self.db_manager.get_connection().commit()
                
                logger.info("✅ Successfully dropped countries from database")
                logger.info("📊 Summary:")
                logger.info(f"  Tariff Measures Deleted: {tariff_deleted:,}")
                logger.info(f"  Country Agreements Deleted: {agreements_deleted:,}")
                logger.info(f"  Agreement Types Deleted: {agreement_types_deleted:,}")
                logger.info("⚠️  Note: Countries and HTS codes preserved (shared data)")
                
                return True
                
            except Exception as e:
                # Rollback on error
                cursor.execute("ROLLBACK")
                self.db_manager.get_connection().rollback()
                logger.error(f"❌ Error during deletion, rolled back: {e}")
                return False
            finally:
                cursor.close()
                
        except Exception as e:
            logger.error(f"❌ Error dropping countries: {e}")
            return False

def main():
    """Main function to drop countries from database."""
    # Parse command line arguments
    parser = argparse.ArgumentParser(description='Drop countries from database')
    parser.add_argument('--countries', 
                       required=True,
                       help='Comma-separated list of country codes (e.g., CAM,CAN)')
    parser.add_argument('--confirm', 
                       action='store_true',
                       help='Confirm deletion (required for actual deletion)')
    parser.add_argument('--dry-run', 
                       action='store_true',
                       help='Preview what will be deleted without actually deleting')
    
    args = parser.parse_args()
    
    # Parse countries
    country_codes = [x.strip().upper() for x in args.countries.split(',')]
    
    # Load environment variables
    load_dotenv()
    
    # Database configuration
    connection_config = {
        'host': os.getenv('POSTGRES_HOST', '127.0.0.1'),
        'port': int(os.getenv('POSTGRES_PORT', 5432)),
        'database': os.getenv('POSTGRES_DB', 'cs203db_dev'),
        'user': os.getenv('POSTGRES_USER', 'postgres'),
        'password': os.getenv('POSTGRES_PASSWORD', '.kK3047c')
    }
    
    logger.info("🗑️  Country Dropper")
    logger.info(f"Target database: {connection_config['database']} on {connection_config['host']}:{connection_config['port']}")
    logger.info(f"Countries to drop: {', '.join(country_codes)}")
    
    # Initialize country dropper
    dropper = CountryDropper(connection_config)
    
    try:
        # Connect to database
        dropper.connect()
        logger.info("✅ Database connection successful!")
        
        if args.dry_run:
            # Dry run - preview only
            success = dropper.dry_run(country_codes)
        elif args.confirm:
            # Actual deletion
            success = dropper.drop_countries(country_codes)
        else:
            # Neither dry-run nor confirm specified
            logger.error("❌ Error: Must specify either --dry-run or --confirm")
            logger.info("💡 Use --dry-run to preview what will be deleted")
            logger.info("💡 Use --confirm to actually delete the data")
            return False
        
        if success:
            logger.info("✅ Operation completed successfully!")
        else:
            logger.error("❌ Operation failed!")
            return False
            
    except Exception as e:
        logger.error(f"❌ Error during operation: {e}")
        return False
    finally:
        dropper.disconnect()
    
    return True

if __name__ == "__main__":
    success = main()
    sys.exit(0 if success else 1)

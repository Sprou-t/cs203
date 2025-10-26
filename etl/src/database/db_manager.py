# -*- coding: utf-8 -*-
"""
PostgreSQL Database Manager

Handles PostgreSQL database operations for production deployment.
"""

import psycopg2
import pandas as pd
from pathlib import Path
from typing import Optional, Dict, Any
import logging
import os

logger = logging.getLogger(__name__)


class PostgreSQLManager:
    """Manages PostgreSQL database operations for tariff data."""
    
    def __init__(self, connection_config: Optional[Dict[str, str]] = None):
        """
        Initialize PostgreSQL manager.
        
        Args:
            connection_config (Dict): PostgreSQL connection configuration
        """
        if connection_config is None:
            connection_config = {
                'host': os.getenv('POSTGRES_HOST', 'localhost'),
                'port': os.getenv('POSTGRES_PORT', '5432'),
                'database': os.getenv('POSTGRES_DB', 'tariff_data'),
                'user': os.getenv('POSTGRES_USER', 'postgres'),
                'password': os.getenv('POSTGRES_PASSWORD', 'password')
            }
        
        self.connection_config = connection_config
        self.connection = None
    
    def connect(self):
        """Connect to PostgreSQL database."""
        try:
            self.connection = psycopg2.connect(**self.connection_config)
            self.connection.autocommit = False
            logger.info(f"Connected to PostgreSQL database: {self.connection_config['database']}")
        except Exception as e:
            logger.error(f"Error connecting to PostgreSQL: {e}")
            raise
    
    def disconnect(self):
        """Disconnect from PostgreSQL database."""
        if self.connection:
            self.connection.close()
            logger.info("Disconnected from PostgreSQL database")
    
    def get_connection(self):
        """Get database connection."""
        if self.connection is None or self.connection.closed:
            self.connect()
        return self.connection
    
    def seed_countries(self, countries_df: pd.DataFrame):
        """Seed countries table."""
        try:
            cursor = self.get_connection().cursor()
            
            # Insert data
            for _, row in countries_df.iterrows():
                cursor.execute(
                    "INSERT INTO countries (country_id, iso3, country) VALUES (%s, %s, %s)",
                    (row['country_id'], row['iso3'], row['country'])
                )
            
            self.get_connection().commit()
            logger.info(f"Seeded {len(countries_df)} countries")
            
        except Exception as e:
            self.get_connection().rollback()
            logger.error(f"Error seeding countries: {e}")
            raise
    
    def seed_hts_codes(self, hts_df: pd.DataFrame):
        """Seed HTS codes table using fast COPY command."""
        try:
            cursor = self.get_connection().cursor()
            
            # Remove duplicates based on hts8 and import_country_id
            hts_df_clean = hts_df.drop_duplicates(subset=['hts8', 'import_country_id'])
            logger.info(f"After deduplication: {len(hts_df_clean)} unique HTS codes")
            
            # Create temporary CSV file for COPY command using pandas
            import tempfile
            
            # Prepare data for CSV
            csv_data = hts_df_clean[['hts8', 'brief_description', 'import_country_id', 'quantity_1_code', 'quantity_2_code']].copy()
            
            # Handle NaN values
            csv_data['brief_description'] = csv_data['brief_description'].fillna('')
            csv_data['quantity_1_code'] = csv_data['quantity_1_code'].fillna('')
            csv_data['quantity_2_code'] = csv_data['quantity_2_code'].fillna('')
            
            # Create temporary file
            with tempfile.NamedTemporaryFile(mode='w', suffix='.csv', delete=False, encoding='utf-8') as temp_file:
                temp_file_path = temp_file.name
            
            # Write CSV using pandas
            csv_data.to_csv(temp_file_path, index=False, encoding='utf-8')
            
            # Use COPY command for ultra-fast bulk insert with conflict resolution
            with open(temp_file_path, 'r', encoding='utf-8') as f:
                cursor.copy_expert(
                    """COPY hts_codes (hts8, brief_description, import_country_id, quantity_1_code, quantity_2_code) 
                       FROM STDIN WITH CSV HEADER NULL ''""",
                    f
                )
            
            # Clean up temporary file
            import os
            os.unlink(temp_file_path)
            
            # Create mapping from hts8 to hts_code_id
            hts_mapping = {}
            cursor.execute("SELECT hts_code_id, hts8 FROM hts_codes")
            for hts_code_id, hts8 in cursor.fetchall():
                hts_mapping[hts8] = hts_code_id
            
            self.get_connection().commit()
            logger.info(f"Seeded {len(hts_df_clean)} HTS codes using COPY command")
            
            return hts_mapping
            
        except Exception as e:
            self.get_connection().rollback()
            logger.error(f"Error seeding HTS codes: {e}")
            raise
    
    def seed_agreements(self, agreements_df: pd.DataFrame):
        """Seed agreements table."""
        try:
            cursor = self.get_connection().cursor()
            
            # Create mapping from (import_country_id, export_country_id) to agreement_id
            agreement_mapping = {}
            
            # Insert data and get the generated IDs
            for _, row in agreements_df.iterrows():
                cursor.execute(
                    "INSERT INTO agreements (agreement, import_country_id, export_country_id) VALUES (%s, %s, %s) RETURNING agreement_id",
                    (row['agreement'], row['import_country_id'], row['export_country_id'])
                )
                agreement_id = cursor.fetchone()[0]
                agreement_mapping[(row['import_country_id'], row['export_country_id'])] = agreement_id
            
            self.get_connection().commit()
            logger.info(f"Seeded {len(agreements_df)} agreements")
            
            return agreement_mapping
            
        except Exception as e:
            self.get_connection().rollback()
            logger.error(f"Error seeding agreements: {e}")
            raise
    
    def seed_tariff_measures(self, tariff_measures_df: pd.DataFrame):
        """Seed tariff measures table using fast COPY command."""
        try:
            cursor = self.get_connection().cursor()
            
            # Prepare data for COPY command
            tariff_measures_df = tariff_measures_df.copy()
            tariff_measures_df['ad_val_rate'] = tariff_measures_df['ad_val_rate'].fillna(0.0)
            tariff_measures_df['specific_rate'] = tariff_measures_df['specific_rate'].fillna(0.0)
            tariff_measures_df['other_rate'] = tariff_measures_df['other_rate'].fillna(0.0)
            
            # Convert to numeric
            tariff_measures_df['ad_val_rate'] = pd.to_numeric(tariff_measures_df['ad_val_rate'], errors='coerce').fillna(0.0)
            tariff_measures_df['specific_rate'] = pd.to_numeric(tariff_measures_df['specific_rate'], errors='coerce').fillna(0.0)
            tariff_measures_df['other_rate'] = pd.to_numeric(tariff_measures_df['other_rate'], errors='coerce').fillna(0.0)
            
            # Create temporary CSV file for COPY command using pandas
            import tempfile
            
            # Prepare data for CSV
            csv_data = tariff_measures_df[['hts_code_id', 'agreement_id', 'import_country_id', 'year', 
                                         'rate_type_code', 'ad_val_rate', 'specific_rate', 'other_rate']].copy()
            
            # Create temporary file
            with tempfile.NamedTemporaryFile(mode='w', suffix='.csv', delete=False, encoding='utf-8') as temp_file:
                temp_file_path = temp_file.name
            
            # Write CSV using pandas
            csv_data.to_csv(temp_file_path, index=False, encoding='utf-8')
            
            # Use COPY command for ultra-fast bulk insert
            with open(temp_file_path, 'r', encoding='utf-8') as f:
                cursor.copy_expert(
                    """COPY tariff_measures (hts_code_id, agreement_id, import_country_id, year, 
                       rate_type_code, ad_val_rate, specific_rate, other_rate) 
                       FROM STDIN WITH CSV HEADER NULL ''""",
                    f
                )
            
            # Clean up temporary file
            import os
            os.unlink(temp_file_path)
            
            self.get_connection().commit()
            logger.info(f"Seeded {len(tariff_measures_df)} tariff measures using COPY command")
            
        except Exception as e:
            self.get_connection().rollback()
            logger.error(f"Error seeding tariff measures: {e}")
            raise
    
    def create_schema(self, drop_existing=False):
        """Create PostgreSQL database schema."""
        try:
            cursor = self.get_connection().cursor()
            
            if drop_existing:
                # Drop existing tables if they exist
                cursor.execute("DROP TABLE IF EXISTS tariff_measures CASCADE")
                cursor.execute("DROP TABLE IF EXISTS agreements CASCADE")
                cursor.execute("DROP TABLE IF EXISTS hts_codes CASCADE")
                cursor.execute("DROP TABLE IF EXISTS countries CASCADE")
                logger.info("Dropped existing tables")
            
            # Create countries table
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS countries (
                    country_id INTEGER PRIMARY KEY,
                    iso3 VARCHAR(3) UNIQUE NOT NULL,
                    country VARCHAR(255) NOT NULL
                )
            """)
            
            # Create hts_codes table
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS hts_codes (
                    hts_code_id SERIAL PRIMARY KEY,
                    hts8 VARCHAR(10) NOT NULL,
                    brief_description TEXT,
                    import_country_id INTEGER NOT NULL,
                    quantity_1_code VARCHAR(10),
                    quantity_2_code VARCHAR(10),
                    FOREIGN KEY (import_country_id) REFERENCES countries(country_id)
                )
            """)
            
            # Create agreements table
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS agreements (
                    agreement_id SERIAL PRIMARY KEY,
                    agreement VARCHAR(100) NOT NULL,
                    import_country_id INTEGER NOT NULL,
                    export_country_id INTEGER NOT NULL,
                    FOREIGN KEY (import_country_id) REFERENCES countries(country_id),
                    FOREIGN KEY (export_country_id) REFERENCES countries(country_id)
                )
            """)
            
            # Create tariff_measures table
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS tariff_measures (
                    measure_id SERIAL PRIMARY KEY,
                    hts_code_id INTEGER NOT NULL,
                    agreement_id INTEGER NOT NULL,
                    import_country_id INTEGER NOT NULL,
                    year INTEGER NOT NULL,
                    rate_type_code VARCHAR(10) NOT NULL,
                    ad_val_rate DECIMAL(10,6) DEFAULT 0.0,
                    specific_rate DECIMAL(10,6) DEFAULT 0.0,
                    other_rate DECIMAL(10,6) DEFAULT 0.0,
                    FOREIGN KEY (hts_code_id) REFERENCES hts_codes(hts_code_id),
                    FOREIGN KEY (agreement_id) REFERENCES agreements(agreement_id),
                    FOREIGN KEY (import_country_id) REFERENCES countries(country_id)
                )
            """)
            
            # Create indexes for better performance
            cursor.execute("CREATE INDEX IF NOT EXISTS idx_hts_codes_hts8 ON hts_codes(hts8)")
            cursor.execute("CREATE INDEX IF NOT EXISTS idx_hts_codes_country ON hts_codes(import_country_id)")
            cursor.execute("CREATE INDEX IF NOT EXISTS idx_agreements_countries ON agreements(import_country_id, export_country_id)")
            cursor.execute("CREATE INDEX IF NOT EXISTS idx_tariff_measures_lookup ON tariff_measures(hts_code_id, agreement_id, import_country_id, year)")
            
            self.get_connection().commit()
            logger.info("PostgreSQL schema created successfully")
            
        except Exception as e:
            self.get_connection().rollback()
            logger.error(f"Error creating PostgreSQL schema: {e}")
            raise
    
    def get_tariff_measure(self, hts_code: str, import_country_id: int, 
                          export_country_id: int, year: int) -> Optional[Dict[str, Any]]:
        """
        Get tariff measure for specific parameters.
        
        Args:
            hts_code (str): HTS code
            import_country_id (int): Importing country ID
            export_country_id (int): Exporting country ID
            year (int): Year
            
        Returns:
            Optional[Dict[str, Any]]: Tariff measure data or None
        """
        try:
            query = """
                SELECT tm.*, h.hts8, a.agreement
                FROM tariff_measures tm
                JOIN hts_codes h ON tm.hts_code_id = h.hts_code_id
                JOIN agreements a ON tm.agreement_id = a.agreement_id
                WHERE h.hts8 = %s 
                AND tm.import_country_id = %s 
                AND a.export_country_id = %s 
                AND tm.year = %s
                LIMIT 1
            """
            
            cursor = self.get_connection().cursor()
            cursor.execute(query, (hts_code, import_country_id, export_country_id, year))
            result = cursor.fetchone()
            
            if result:
                columns = [desc[0] for desc in cursor.description]
                return dict(zip(columns, result))
            else:
                # Try fallback to MFN
                return self._get_mfn_fallback(hts_code, import_country_id, year)
                
        except Exception as e:
            logger.error(f"Error getting tariff measure: {e}")
            return None
    
    def _get_mfn_fallback(self, hts_code: str, import_country_id: int, year: int) -> Optional[Dict[str, Any]]:
        """Get MFN fallback tariff measure."""
        try:
            query = """
                SELECT tm.*, h.hts8, a.agreement
                FROM tariff_measures tm
                JOIN hts_codes h ON tm.hts_code_id = h.hts_code_id
                JOIN agreements a ON tm.agreement_id = a.agreement_id
                WHERE h.hts8 = %s 
                AND tm.import_country_id = %s 
                AND a.agreement = 'MFN'
                AND tm.year = %s
                LIMIT 1
            """
            
            cursor = self.get_connection().cursor()
            cursor.execute(query, (hts_code, import_country_id, year))
            result = cursor.fetchone()
            
            if result:
                columns = [desc[0] for desc in cursor.description]
                return dict(zip(columns, result))
            
            return None
            
        except Exception as e:
            logger.error(f"Error getting MFN fallback: {e}")
            return None


def create_postgres_manager(connection_config: Optional[Dict[str, str]] = None) -> PostgreSQLManager:
    """Create PostgreSQL database manager."""
    return PostgreSQLManager(connection_config)

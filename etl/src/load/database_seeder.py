# -*- coding: utf-8 -*-
"""
Database Seeder Module for Tariff Data ETL

This module handles loading processed DataFrames into the database.
It's the bridge between the ETL pipeline and the database.
"""

import pandas as pd
from pathlib import Path
from typing import Dict, List, Optional
import logging
import time
import io
import numpy as np # Added for numpy type handling
import psycopg2.extensions # Added for type adapters
from psycopg2 import errors
from psycopg2.extras import execute_values
from tqdm import tqdm

from database.db_manager import PostgreSQLManager

# Register numpy type adapters to handle numpy types in psycopg2
psycopg2.extensions.register_adapter(np.int64, lambda val: int(val))
psycopg2.extensions.register_adapter(np.int32, lambda val: int(val))
psycopg2.extensions.register_adapter(np.float64, lambda val: float(val))
psycopg2.extensions.register_adapter(np.float32, lambda val: float(val))

logger = logging.getLogger(__name__)


def _safe_int(value):
    """Safely convert values to int, returning None when invalid."""
    if pd.isna(value):
        return None
    try:
        return int(float(value))
    except (TypeError, ValueError):
        return None


class DatabaseSeeder:
    """Handles loading processed DataFrames into the database."""
    
    def __init__(self, connection_config: Optional[Dict[str, str]] = None):
        """
        Initialize database seeder.
        
        Args:
            connection_config (Dict): Database connection configuration
        """
        # Ensure we use 127.0.0.1 instead of localhost to avoid IPv6 issues
        if connection_config and connection_config.get('host') == 'localhost':
            connection_config['host'] = '127.0.0.1'
        
        self.db_manager = PostgreSQLManager(connection_config)
        self.dataframes_dir = Path(__file__).resolve().parents[2] / "data" / "dataframes"
    
    def load_countries(self, force_reload: bool = False) -> bool:
        """
        Load countries DataFrame into database.
        
        Args:
            force_reload (bool): If True, clear all countries and reload. If False, only load if empty.
        
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            countries_file = self.dataframes_dir / "shared" / "countries.csv"
            if not countries_file.exists():
                logger.error(f"Countries file not found: {countries_file}")
                return False
            
            countries_df = pd.read_csv(countries_file)
            logger.info(f"Loading {len(countries_df)} countries into database")
            
            conn = self.db_manager.get_connection()
            cursor = conn.cursor()

            try:
                cursor.execute("SELECT COUNT(*) FROM countries")
                existing_count = cursor.fetchone()[0]
            except errors.UndefinedTable:
                logger.error("Countries table does not exist. Ensure migrations have been run.")
                cursor.close()
                return False

            if existing_count == 0 or force_reload:
                if force_reload and existing_count > 0:
                    logger.info("Force reload requested - refreshing countries without truncation")
                else:
                    logger.info("Countries table is empty, loading all countries")

                countries_data = [(row['country_id'], row['iso3'], row['country']) for _, row in countries_df.iterrows()]
                cursor.executemany(
                    """
                    INSERT INTO countries (country_id, iso3, country)
                    VALUES (%s, %s, %s)
                    ON CONFLICT (country_id) DO UPDATE SET iso3 = EXCLUDED.iso3, country = EXCLUDED.country
                    """,
                    countries_data
                )

                conn.commit()
                logger.info("Countries loaded successfully")

            cursor.close()
            
            return True
            
        except Exception as e:
            logger.error(f"Error loading countries: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False
    
    def load_agreement_types(self, country_code: str) -> bool:
        """
        Load agreement types DataFrame for a specific country.
        
        Args:
            country_code (str): Country code (e.g., 'usa', 'chn', 'fra', 'gbr')
            
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            agreement_types_file = self.dataframes_dir / "countries" / country_code.lower() / "agreement_types.csv"
            if not agreement_types_file.exists():
                logger.error(f"Agreement types file not found: {agreement_types_file}")
                return False
            
            agreement_types_df = pd.read_csv(agreement_types_file)
            logger.info(f"Loading {len(agreement_types_df)} agreement types for {country_code.upper()}")
            
            # Connect to database
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            # Insert agreement types using bulk batch insert
            agreement_types_data = []
            for _, row in agreement_types_df.iterrows():
                agreement_types_data.append((row['agreement_type_id'], row['agreement_type'], row['description']))
            
            # Use executemany for bulk insert
            cursor.executemany("""
                INSERT INTO agreement_types (agreement_type_id, agreement_type, description, created_at, updated_at)
                VALUES (%s, %s, %s, NOW(), NOW())
                ON CONFLICT (agreement_type_id) DO NOTHING
            """, agreement_types_data)
            
            self.db_manager.get_connection().commit()
            cursor.close()
            logger.info(f"Agreement types for {country_code.upper()} loaded successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error loading agreement types for {country_code}: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False
    
    def load_country_agreement_pairs(self, country_code: str) -> bool:
        """
        Load country agreement pairs DataFrame for a specific country.
        
        Args:
            country_code (str): Country code (e.g., 'usa', 'chn', 'fra', 'gbr')
            
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            pairs_file = self.dataframes_dir / "countries" / country_code.lower() / "country_agreement_pairs.csv"
            if not pairs_file.exists():
                logger.error(f"Country agreement pairs file not found: {pairs_file}")
                return False
            
            pairs_df = pd.read_csv(pairs_file)
            logger.info(f"Loading {len(pairs_df)} country agreement pairs for {country_code.upper()}")

            if pairs_df.empty:
                logger.warning(f"No country agreement pairs found for {country_code.upper()}")
                return True

            import_country_id = int(pairs_df.iloc[0]['import_country_id'])

            # Connect to database
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            # Remove existing pairs for this importer to avoid cross-country conflicts
            cursor.execute(
                "DELETE FROM country_agreements WHERE import_country_id = %s",
                (import_country_id,)
            )

            # Insert country agreement pairs using bulk batch insert
            pairs_data = []
            base_id = import_country_id * 100000
            for idx, row in pairs_df.iterrows():
                unique_id = int(base_id + row['country_agreement_id'])
                pairs_data.append((
                    unique_id,
                    row['import_country_id'],
                    row['export_country_id'],
                    row['agreement_type_id']
                ))
            
            # Use executemany for bulk insert
            cursor.executemany("""
                INSERT INTO country_agreements (country_agreement_id, import_country_id, export_country_id, agreement_type_id, created_at, updated_at)
                VALUES (%s, %s, %s, %s, NOW(), NOW())
            """, pairs_data)
            
            self.db_manager.get_connection().commit()
            cursor.close()
            logger.info(f"Country agreement pairs for {country_code.upper()} loaded successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error loading country agreement pairs for {country_code}: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False
    
    def load_hts_codes(self, country_code: str, force_reload: bool = False) -> bool:
        """
        Load HTS codes DataFrame for a specific country.
        
        Args:
            country_code (str): Country code (e.g., 'usa', 'chn', 'fra', 'gbr')
            force_reload (bool): If True, clear all HTS codes and reload. If False, only load if empty.
            
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            hts_codes_file = self.dataframes_dir / "shared" / "hts_codes.csv"
            if not hts_codes_file.exists():
                logger.error(f"HTS codes file not found: {hts_codes_file}")
                return False
            
            hts_codes_df = pd.read_csv(hts_codes_file)
            if 'import_country_id' not in hts_codes_df.columns:
                logger.error("HTS codes dataframe missing 'import_country_id' column. Ensure ETL generates importer-specific data.")
                return False
            logger.info(f"Loading {len(hts_codes_df)} HTS codes for {country_code.upper()}")
            
            # Connect to database
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            # Check if HTS codes table is empty or if force reload is requested
            cursor.execute("SELECT COUNT(*) FROM hts_codes")
            existing_count = cursor.fetchone()[0]

            if existing_count == 0 or force_reload:
                importer_ids_initial = (
                    hts_codes_df['import_country_id']
                    .dropna()
                    .astype(int)
                    .unique()
                )

                if force_reload and existing_count > 0 and len(importer_ids_initial) > 0:
                    cursor.execute(
                        "DELETE FROM hts_codes WHERE import_country_id = ANY(%s)",
                        (importer_ids_initial.tolist(),)
                    )
                    logger.info(
                        "Force reload requested - removed existing HTS codes for importers %s",
                        importer_ids_initial.tolist(),
                    )
                else:
                    logger.info("HTS codes table is empty, loading HTS codes")

                # Remove duplicates from HTS codes data (check both hts_code_id and hts8)
                original_count = len(hts_codes_df)
                hts_codes_df = hts_codes_df.drop_duplicates(subset=['hts_code_id'], keep='first')
                hts_codes_df = hts_codes_df.drop_duplicates(subset=['hts8', 'import_country_id'], keep='first')
                if len(hts_codes_df) < original_count:
                    logger.info(f"Removed {original_count - len(hts_codes_df)} duplicate HTS codes")

                # Check for any remaining duplicates in hts8 column
                duplicate_hts8 = hts_codes_df.duplicated(subset=['hts8', 'import_country_id']).sum()
                if duplicate_hts8 > 0:
                    logger.warning(
                        f"Found {duplicate_hts8} duplicate (hts8, importer) combinations, removing them"
                    )
                    hts_codes_df = hts_codes_df.drop_duplicates(subset=['hts8', 'import_country_id'], keep='first')

                importer_ids = (
                    hts_codes_df['import_country_id']
                    .dropna()
                    .astype(int)
                    .unique()
                )

                columns = (
                    "hts_code_id",
                    "hts_code",
                    "brief_description",
                    "country_code",
                    "hts8",
                    "import_country_id",
                    "quantity_1_code",
                    "quantity_2_code",
                    "created_by",
                    "updated_by",
                )

                insert_sql = f"""
                    INSERT INTO hts_codes ({', '.join(columns)})
                    VALUES %s
                    ON CONFLICT (hts_code_id) DO UPDATE SET
                        hts_code = EXCLUDED.hts_code,
                        brief_description = EXCLUDED.brief_description,
                        country_code = EXCLUDED.country_code,
                        hts8 = EXCLUDED.hts8,
                        import_country_id = EXCLUDED.import_country_id,
                        quantity_1_code = EXCLUDED.quantity_1_code,
                        quantity_2_code = EXCLUDED.quantity_2_code,
                        updated_at = NOW(),
                        updated_by = EXCLUDED.updated_by
                """

                logger.info(
                    "Upserting %s HTS codes across importers %s",
                    len(hts_codes_df),
                    importer_ids.tolist(),
                )

                with tqdm(total=len(importer_ids), desc="Upsert HTS codes", unit="importer", ncols=80) as pbar:
                    for importer_id in importer_ids:
                        importer_rows = hts_codes_df[hts_codes_df['import_country_id'] == importer_id]
                        if importer_rows.empty:
                            pbar.update(1)
                            continue

                        importer_records = []
                        for _, row in importer_rows.iterrows():
                            hts_code_id = _safe_int(row['hts_code_id'])
                            hts8_value = _safe_int(row['hts8'])
                            if hts_code_id is None:
                                logger.warning(
                                    "Skipping HTS row with missing hts_code_id for importer %s", importer_id
                                )
                                continue

                            brief_description = (
                                str(row['brief_description']).replace('\n', ' ').replace('\r', ' ')
                                if pd.notna(row['brief_description'])
                                else None
                            )
                            country_code_value = (
                                str(row.get('country_code', country_code.upper())).upper()
                                if pd.notna(row.get('country_code', country_code.upper()))
                                else country_code.upper()
                            )
                            quantity_1 = (
                                str(row['quantity_1_code']) if pd.notna(row['quantity_1_code']) else None
                            )
                            quantity_2 = (
                                str(row['quantity_2_code']) if pd.notna(row['quantity_2_code']) else None
                            )

                            importer_records.append(
                                (
                                    hts_code_id,
                                    str(hts8_value) if hts8_value is not None else str(hts_code_id),
                                    brief_description,
                                    country_code_value,
                                    hts8_value,
                                    int(importer_id),
                                    quantity_1,
                                    quantity_2,
                                    'ETL_PIPELINE',
                                    'ETL_PIPELINE',
                                )
                            )

                        if not importer_records:
                            pbar.update(1)
                            continue

                        execute_values(cursor, insert_sql, importer_records, page_size=1000)
                        pbar.update(1)
                        pbar.set_postfix({
                            'importer_id': int(importer_id),
                            'records': len(importer_records)
                        })

                self.db_manager.get_connection().commit()
                logger.info(f"HTS codes for {country_code.upper()} loaded successfully")
            else:
                logger.info(f"HTS codes table already has {existing_count} records, skipping reload")

            cursor.close()

            return True
            
        except Exception as e:
            logger.error(f"Error loading HTS codes for {country_code}: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False
    
    def load_agreements(self, country_code: str) -> bool:
        """Create agreements for a given importing country based on country_agreement_pairs."""
        try:
            pairs_file = self.dataframes_dir / "countries" / country_code.lower() / "country_agreement_pairs.csv"
            if not pairs_file.exists():
                logger.error(f"Country agreement pairs file not found: {pairs_file}")
                return False

            agreement_types_file = self.dataframes_dir / "countries" / country_code.lower() / "agreement_types.csv"
            if not agreement_types_file.exists():
                logger.error(f"Agreement types file not found: {agreement_types_file}")
                return False

            pairs_df = pd.read_csv(pairs_file)
            agreement_types_df = pd.read_csv(agreement_types_file)

            if pairs_df.empty:
                logger.warning(f"No country agreement pairs found for {country_code.upper()}")
                return True

            import_country_id = int(pairs_df.iloc[0]['import_country_id'])

            # Build mapping from agreement_type_id to label for readability
            agreement_type_map = dict(zip(agreement_types_df['agreement_type_id'], agreement_types_df['agreement_type']))

            self.db_manager.connect()
            conn = self.db_manager.get_connection()
            cursor = conn.cursor()

            # Clear dependent tariff measures first to satisfy FK constraints
            cursor.execute(
                "DELETE FROM tariff_measures WHERE import_country_id = %s",
                (import_country_id,)
            )

            # Remove existing agreements for this importer to avoid stale rows
            cursor.execute(
                "DELETE FROM agreements WHERE import_country_id = %s",
                (import_country_id,)
            )

            for _, row in pairs_df.iterrows():
                agreement_type_id = int(row['agreement_type_id'])
                export_country_id = int(row['export_country_id'])
                agreement_label = agreement_type_map.get(agreement_type_id, 'MFN')

                effective_from = row.get('effective_from') if 'effective_from' in row else None
                effective_to = row.get('effective_to') if 'effective_to' in row else None

                effective_from_value = None
                effective_to_value = None

                if effective_from not in (None, "", "nan"):
                    parsed_from = pd.to_datetime(effective_from, errors='coerce')
                    if pd.notna(parsed_from):
                        effective_from_value = parsed_from.to_pydatetime()

                if effective_to not in (None, "", "nan"):
                    parsed_to = pd.to_datetime(effective_to, errors='coerce')
                    if pd.notna(parsed_to):
                        effective_to_value = parsed_to.to_pydatetime()

                cursor.execute(
                    """
                    INSERT INTO agreements (agreement, import_country_id, export_country_id,
                                            status, created_at, updated_at, created_by, updated_by,
                                            effective_from, effective_to)
                    VALUES (%s, %s, %s, 'active', NOW(), NOW(), 'ETL_PIPELINE', 'ETL_PIPELINE', %s, %s)
                    ON CONFLICT (agreement, import_country_id, export_country_id)
                    DO UPDATE SET
                        status = 'active',
                        updated_at = NOW(),
                        updated_by = 'ETL_PIPELINE',
                        effective_from = COALESCE(EXCLUDED.effective_from, agreements.effective_from),
                        effective_to = COALESCE(EXCLUDED.effective_to, agreements.effective_to)
                    """,
                    (
                        agreement_label,
                        import_country_id,
                        export_country_id,
                        effective_from_value,
                        effective_to_value
                    )
                )

            conn.commit()
            cursor.close()
            logger.info(f"Agreements for {country_code.upper()} loaded successfully")
            return True

        except Exception as e:
            logger.error(f"Error loading agreements for {country_code}: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False

    def load_tariff_measures(self, country_code: str) -> bool:
        """
        Load tariff measures DataFrame for a specific country.
        
        Args:
            country_code (str): Country code (e.g., 'usa', 'chn', 'fra', 'gbr')
            
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            tariff_measures_file = self.dataframes_dir / "countries" / country_code.lower() / "tariff_measures.csv"
            if not tariff_measures_file.exists():
                logger.error(f"Tariff measures file not found: {tariff_measures_file}")
                return False
            
            tariff_measures_df = pd.read_csv(tariff_measures_file)
            logger.info(f"Loading {len(tariff_measures_df)} tariff measures for {country_code.upper()}")
            
            # Connect to database
            self.db_manager.connect()
            cursor = self.db_manager.get_connection().cursor()
            
            import_country_id = int(tariff_measures_df.iloc[0]['import_country_id'])

            # Ensure MFN agreement exists for this importer
            cursor.execute(
                """
                SELECT a.agreement_id
                FROM agreements a
                JOIN agreement_types at ON at.agreement_type = a.agreement
                WHERE a.import_country_id = %s AND at.agreement_type_id = 1
                LIMIT 1
                """,
                (import_country_id,)
            )
            mfn_row = cursor.fetchone()
            if not mfn_row:
                cursor.close()
                logger.error(f"MFN agreement missing for importer {import_country_id}; ensure agreements and agreement_types are loaded")
                return False
            mfn_agreement_id = int(mfn_row[0])

            # Clear existing tariff measures for this country to avoid conflicts
            cursor.execute("DELETE FROM tariff_measures WHERE import_country_id = %s", (import_country_id,))
            logger.info(f"Cleared existing tariff measures for country {import_country_id}")
            
            # Type adapters are now registered globally, so numpy types should work fine

            # Insert tariff measures using PostgreSQL COPY command (FASTEST METHOD)
            logger.info(f"Using PostgreSQL COPY command for {len(tariff_measures_df)} tariff measures")
            
            with tqdm(total=1, desc=f"COPY tariff measures for {country_code.upper()}", 
                     unit="operation", ncols=80) as pbar:
                
                # Prepare data for COPY command - ensure all values are strings
                copy_data = []
                # Get the maximum existing measure_id to avoid conflicts
                cursor.execute("SELECT COALESCE(MAX(measure_id), 0) FROM tariff_measures;")
                max_existing_id = cursor.fetchone()[0]
                
                # Create agreement lookup from country agreements to agreements table
                cursor.execute(
                    """
                    SELECT ca.agreement_type_id, ca.export_country_id, a.agreement_id
                    FROM country_agreements ca
                    JOIN agreement_types at ON at.agreement_type_id = ca.agreement_type_id
                    JOIN agreements a ON a.import_country_id = ca.import_country_id
                                     AND a.export_country_id = ca.export_country_id
                                     AND a.agreement = at.agreement_type
                    WHERE ca.import_country_id = %s
                    """,
                    (import_country_id,)
                )

                agreement_lookup = {(row[0], row[1]): row[2] for row in cursor.fetchall()}

                for idx, (_, row) in enumerate(tariff_measures_df.iterrows()):
                    agreement_type_id = int(row['agreement_type_id'])

                    # For MFN (agreement_type_id == 1) we use the MFN agreement_id directly
                    if agreement_type_id == 1:
                        agreement_id = mfn_agreement_id
                    else:
                        export_country_id = int(row.get('export_country_id', import_country_id))
                        agreement_id = agreement_lookup.get((agreement_type_id, export_country_id))

                        if agreement_id is None:
                            # If no specific exporter mapping exists, fall back to MFN
                            agreement_id = mfn_agreement_id

                    if agreement_id is None:
                        logger.warning(
                            f"No agreement mapping for importer {import_country_id}, agreement_type {agreement_type_id}. Skipping measure."
                        )
                        continue

                    # Create unique measure_id by offsetting with max existing ID
                    unique_measure_id = max_existing_id + idx + 1
                    
            # Format: measure_id, hts_code_id, agreement_type_id, import_country_id, year, 
            #         rate_type_code, ad_val_rate, specific_rate, other_rate, status, created_at, 
            #         updated_at, created_by, updated_by, effective_from, effective_to
                    copy_data.append([
                        str(unique_measure_id),
                        str(int(row['hts_code_id'])),
                        str(int(agreement_id)),
                        str(int(row['import_country_id'])),
                        str(int(row['year'])),
                        str(row['rate_type_code']) if pd.notna(row['rate_type_code']) else '',
                        str(float(row['ad_val_rate'])) if pd.notna(row['ad_val_rate']) else '0',
                        str(float(row['specific_rate'])) if pd.notna(row['specific_rate']) else '0',
                        str(float(row['other_rate'])) if pd.notna(row['other_rate']) else '0',
                'active',
                        'NOW()',
                        'NOW()',
                        'ETL_PIPELINE',
                        'ETL_PIPELINE',
                        'NOW()',
                        'NULL'
                    ])
                
                # Create CSV-like string for COPY command
                csv_buffer = io.StringIO()
                for row in copy_data:
                    csv_buffer.write('\t'.join(row) + '\n')
                csv_buffer.seek(0)
                
                # Use PostgreSQL COPY command (FASTEST)
                cursor.copy_from(
                    csv_buffer,
                    'tariff_measures',
                columns=['measure_id', 'hts_code_id', 'agreement_id', 'import_country_id', 'year',
                       'rate_type_code', 'ad_val_rate', 'specific_rate', 'other_rate', 'status',
                       'created_at', 'updated_at', 'created_by', 'updated_by', 'effective_from', 'effective_to'],
                    null='NULL'
                )
                
                pbar.update(1)
                pbar.set_postfix({'records': f"{len(tariff_measures_df)}"})
            
            # Commit the transaction
            self.db_manager.get_connection().commit()
            cursor.close()
            logger.info(f"Tariff measures for {country_code.upper()} loaded successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error loading tariff measures for {country_code}: {e}")
            if self.db_manager.get_connection():
                self.db_manager.get_connection().rollback()
            return False
    
    def load_all_data(self, countries: List[str], force_reload: bool = False) -> bool:
        """
        Load all data for specified countries.
        
        Args:
            countries (List[str]): List of country codes (e.g., ['usa', 'chn', 'fra', 'gbr'])
            force_reload (bool): If True, clear and reload all data. If False, only load if empty.
            
        Returns:
            bool: True if successful, False otherwise
        """
        try:
            logger.info(f"Loading all data for countries: {', '.join(countries).upper()}")
            
            # Load countries (shared across all) - only if empty or force reload
            if not self.load_countries(force_reload=force_reload):
                return False
            
            # Load HTS codes only once (shared across all countries) - only if empty or force reload
            if not self.load_hts_codes(countries[0], force_reload=force_reload):  # Use first country's HTS codes
                return False
            
            # Load data for each country (always load country-specific data)
            for country_code in countries:
                country_code = country_code.lower()
                if not self.load_agreement_types(country_code):
                    return False
                if not self.load_country_agreement_pairs(country_code):
                    return False
                if not self.load_agreements(country_code):
                    return False
                if not self.load_tariff_measures(country_code):
                    return False
            
            logger.info("All data loaded successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error loading all data: {e}")
            return False
    
    def connect(self):
        """Connect to database."""
        return self.db_manager.connect()
    
    def disconnect(self):
        """Disconnect from database."""
        return self.db_manager.disconnect()


def seed_database_from_etl(countries: List[str]) -> bool:
    """
    Seed database with ETL pipeline data.
    
    Args:
        countries (List[str]): List of country codes to seed
        
    Returns:
        bool: True if successful, False otherwise
    """
    seeder = DatabaseSeeder()
    
    try:
        seeder.connect()
        success = seeder.load_all_data(countries)
        return success
    finally:
        seeder.disconnect()

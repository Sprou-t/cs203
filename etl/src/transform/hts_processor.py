# -*- coding: utf-8 -*-
"""
HTS Code Processor Module for Tariff Data ETL

This module handles processing of HTS (Harmonized Tariff Schedule) codes.
Extracted from the original tariffdatacleaning.py file.
"""

import pandas as pd
from typing import Sequence, Optional
import logging

logger = logging.getLogger(__name__)


class HTSProcessor:
    """Handles processing of HTS codes data."""
    
    def __init__(self, import_country_ids: Sequence[int], import_country_codes: Sequence[str]):
        """
        Initialize HTS processor for multiple importers.

        Args:
            import_country_ids (Sequence[int]): Country IDs for importing countries
            import_country_codes (Sequence[str]): ISO3 codes corresponding to importing countries
        """
        if len(import_country_ids) != len(import_country_codes):
            raise ValueError("import_country_ids and import_country_codes must have same length")

        self.import_country_ids = [int(cid) for cid in import_country_ids]
        self.import_country_codes = [code.upper() for code in import_country_codes]
    
    def process_hts_codes(self, raw_tariff_df: pd.DataFrame) -> pd.DataFrame:
        try:
            base_hts = raw_tariff_df[['hts8', 'brief_description', 'quantity_1_code', 'quantity_2_code']].copy()
            base_hts['hts8'] = base_hts['hts8'].astype(str)
            base_hts.drop_duplicates(subset=['hts8'], keep='first', inplace=True)
            base_hts.reset_index(drop=True, inplace=True)

            replicated_frames = []
            for idx, (importer_id, iso3) in enumerate(zip(self.import_country_ids, self.import_country_codes)):
                df = base_hts.copy()
                df['import_country_id'] = importer_id
                df['country_code'] = iso3
                df['hts_code_id'] = df.index + 1 + (idx * len(base_hts))
                replicated_frames.append(df)

            combined = pd.concat(replicated_frames, ignore_index=True)
            column_order = ['hts_code_id', 'hts8', 'brief_description', 'country_code', 'import_country_id',
                            'quantity_1_code', 'quantity_2_code']
            combined = combined[column_order]
            logger.info(f"Processed {len(combined)} HTS codes across importers {self.import_country_codes}")
            return combined
        except Exception as e:
            logger.error(f"Error processing HTS codes: {e}")
            raise

    def create_unique_hts_dimension(self, raw_tariff_df: pd.DataFrame) -> pd.DataFrame:
        try:
            base_hts = raw_tariff_df[['hts8', 'brief_description']].copy()
            base_hts['hts8'] = base_hts['hts8'].astype(str)
            base_hts.drop_duplicates(subset=['hts8'], keep='first', inplace=True)
            base_hts.reset_index(drop=True, inplace=True)

            replicated_frames = []
            for idx, (importer_id, iso3) in enumerate(zip(self.import_country_ids, self.import_country_codes)):
                df = base_hts.copy()
                df['import_country_id'] = importer_id
                df['country_code'] = iso3
                df['hts_code_id'] = df.index + 1 + (idx * len(base_hts))
                replicated_frames.append(df)

            combined = pd.concat(replicated_frames, ignore_index=True)
            combined = combined[['hts_code_id', 'hts8', 'brief_description', 'country_code', 'import_country_id']]
            logger.info(f"Created unique HTS codes dimension with {len(combined)} codes across importers {self.import_country_codes}")
            return combined
        except Exception as e:
            logger.error(f"Error creating unique HTS codes dimension: {e}")
            raise

    def validate_hts_codes(self, hts_df: pd.DataFrame) -> pd.DataFrame:
        try:
            initial_count = len(hts_df)
            hts_df = hts_df.dropna(subset=['hts8'])
            hts_df['hts8'] = hts_df['hts8'].astype(str)
            hts_df = hts_df[hts_df['hts8'].str.strip() != '']
            hts_df = hts_df[hts_df['hts8'] != 'nan']
            final_count = len(hts_df)
            removed_count = initial_count - final_count
            if removed_count > 0:
                logger.warning(f"Removed {removed_count} invalid HTS codes during validation")
            logger.info(f"Validated {final_count} HTS codes across importers {self.import_country_codes}")
            return hts_df
        except Exception as e:
            logger.error(f"Error validating HTS codes: {e}")
            raise
    
    def get_hts_code_id(self, hts_df: pd.DataFrame, hts_code: str) -> Optional[int]:
        """
        Get HTS code ID for a given HTS code.
        
        Args:
            hts_df (pd.DataFrame): HTS codes DataFrame
            hts_code (str): HTS code to look up
            
        Returns:
            Optional[int]: HTS code ID if found, None otherwise
        """
        try:
            # Convert to string for comparison
            hts_code_str = str(hts_code)
            
            # Find matching HTS code
            matching_rows = hts_df[hts_df['hts8'] == hts_code_str]
            
            if matching_rows.empty:
                logger.warning(f"HTS code '{hts_code}' not found")
                return None
            
            hts_code_id = matching_rows['hts_code_id'].iloc[0]
            return hts_code_id
            
        except Exception as e:
            logger.error(f"Error getting HTS code ID for '{hts_code}': {e}")
            return None


def process_hts_codes(raw_tariff_df: pd.DataFrame,
                      importer_ids: Sequence[int],
                      importer_iso3: Sequence[str]) -> pd.DataFrame:
    """
    Convenience function to process HTS codes for multiple importers.
    """
    if len(importer_ids) != len(importer_iso3):
        raise ValueError("importer_ids and importer_iso3 must have the same length")

    processor = HTSProcessor(importer_ids, importer_iso3)
    hts_df = processor.process_hts_codes(raw_tariff_df)
    return processor.validate_hts_codes(hts_df)

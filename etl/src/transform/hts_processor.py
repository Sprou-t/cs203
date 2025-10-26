# -*- coding: utf-8 -*-
"""
HTS Code Processor Module for Tariff Data ETL

This module handles processing of HTS (Harmonized Tariff Schedule) codes.
Extracted from the original tariffdatacleaning.py file.
"""

import pandas as pd
from typing import Optional
import logging

logger = logging.getLogger(__name__)


class HTSProcessor:
    """Handles processing of HTS codes data."""
    
    def __init__(self, import_country_id: int = 237):
        """
        Initialize HTS processor.
        
        Args:
            import_country_id (int): Country ID for importing country (default: 237 for USA)
        """
        self.import_country_id = import_country_id
    
    def process_hts_codes(self, raw_tariff_df: pd.DataFrame) -> pd.DataFrame:
        """
        Process raw tariff data to create HTS codes dimension table.
        
        Args:
            raw_tariff_df (pd.DataFrame): Raw tariff data DataFrame
            
        Returns:
            pd.DataFrame: Processed HTS codes DataFrame
        """
        try:
            # Select relevant columns for HTS codes
            hts_df = raw_tariff_df[['hts8', 'brief_description', 'quantity_1_code', 'quantity_2_code']].copy()
            
            # Convert HTS codes to strings to ensure consistent data types
            hts_df['hts8'] = hts_df['hts8'].astype(str)
            
            # Add import country code
            hts_df["import_country_id"] = self.import_country_id
            
            # Create unique HTS code ID
            hts_df.insert(0, 'hts_code_id', range(1, 1 + len(hts_df)))
            
            # Define column order
            column_order = [
                'hts_code_id', 'hts8', 'brief_description', 'import_country_id', 
                'quantity_1_code', 'quantity_2_code'
            ]
            
            # Reorder columns
            hts_df = hts_df[column_order]
            
            logger.info(f"Processed {len(hts_df)} HTS codes")
            return hts_df
            
        except Exception as e:
            logger.error(f"Error processing HTS codes: {e}")
            raise
    
    def create_unique_hts_dimension(self, raw_tariff_df: pd.DataFrame) -> pd.DataFrame:
        """
        Create unique HTS codes dimension table (removes duplicates).
        
        Args:
            raw_tariff_df (pd.DataFrame): Raw tariff data DataFrame
            
        Returns:
            pd.DataFrame: Unique HTS codes dimension table
        """
        try:
            # Create unique HTS codes (remove duplicates)
            hts_codes_df = raw_tariff_df[['hts8', 'brief_description']].drop_duplicates().copy()
            hts_codes_df['hts_code_id'] = range(1, len(hts_codes_df) + 1)
            hts_codes_df = hts_codes_df[['hts_code_id', 'hts8', 'brief_description']]
            
            logger.info(f"Created unique HTS codes dimension with {len(hts_codes_df)} codes")
            return hts_codes_df
            
        except Exception as e:
            logger.error(f"Error creating unique HTS codes dimension: {e}")
            raise
    
    def validate_hts_codes(self, hts_df: pd.DataFrame) -> pd.DataFrame:
        """
        Validate HTS codes data.
        
        Args:
            hts_df (pd.DataFrame): HTS codes DataFrame
            
        Returns:
            pd.DataFrame: Validated HTS codes DataFrame
        """
        try:
            initial_count = len(hts_df)
            
            # Remove rows with missing HTS codes
            hts_df = hts_df.dropna(subset=['hts8'])
            
            # Convert HTS codes to strings first
            hts_df['hts8'] = hts_df['hts8'].astype(str)
            
            # Remove rows with empty HTS codes (after converting to string)
            hts_df = hts_df[hts_df['hts8'].str.strip() != '']
            
            # Remove rows with 'nan' strings (from NaN conversion)
            hts_df = hts_df[hts_df['hts8'] != 'nan']
            
            final_count = len(hts_df)
            removed_count = initial_count - final_count
            
            if removed_count > 0:
                logger.warning(f"Removed {removed_count} invalid HTS codes during validation")
            
            logger.info(f"Validated {final_count} HTS codes")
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


def process_hts_codes(raw_tariff_df: pd.DataFrame, import_country_id: int = 237) -> pd.DataFrame:
    """
    Convenience function to process HTS codes.
    
    Args:
        raw_tariff_df (pd.DataFrame): Raw tariff data DataFrame
        import_country_id (int): Country ID for importing country (default: 237 for USA)
        
    Returns:
        pd.DataFrame: Processed HTS codes DataFrame
    """
    processor = HTSProcessor(import_country_id)
    hts_df = processor.process_hts_codes(raw_tariff_df)
    return processor.validate_hts_codes(hts_df)

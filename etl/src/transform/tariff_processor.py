# -*- coding: utf-8 -*-
"""
Tariff Measure Processor Module for Tariff Data ETL

This module handles processing of tariff measures data.
Extracted from the original tariffdatacleaning.py file.
"""

import pandas as pd
from typing import Dict, List, Optional
import logging

logger = logging.getLogger(__name__)


class TariffProcessor:
    """Handles processing of tariff measures data."""
    
    def __init__(self):
        # Define column mapping for different trade agreements
        self.column_map = {
            'MFN': ('mfn_rate_type_code', 'mfn_ad_val_rate', 'mfn_specific_rate', 'mfn_other_rate'),
            'col2': ('col2_rate_type_code', 'col2_ad_val_rate', 'col2_specific_rate', 'col2_other_rate'),
            'Australia FTA': ('australia_rate_type_code', 'australia_ad_val_rate', 'australia_specific_rate', 'australia_other_rate'),
            'Bahrain FTA': ('bahrain_rate_type_code', 'bahrain_ad_val_rate', 'bahrain_specific_rate', 'bahrain_other_rate'),
            'Chile FTA': ('chile_rate_type_code', 'chile_ad_val_rate', 'chile_specific_rate', 'chile_other_rate'),
            'Colombia TPA': ('colombia_rate_type_code', 'colombia_ad_val_rate', 'colombia_specific_rate', 'colombia_other_rate'),
            'Israel FTA': ('israel_fta_indicator', None, None, None),
            'Japan Trade Agreement': ('japan_rate_type_code', 'japan_ad_val_rate', 'japan_specific_rate', 'japan_other_rate'),
            'Jordan FTA': ('jordan_rate_type_code', 'jordan_ad_val_rate', 'jordan_specific_rate', 'jordan_other_rate'),
            'Korea FTA': ('korea_rate_type_code', 'korea_ad_val_rate', 'korea_specific_rate', 'korea_other_rate'),
            'Morocco FTA': ('morocco_rate_type_code', 'morocco_ad_val_rate', 'morocco_specific_rate', 'morocco_other_rate'),
            'Oman FTA': ('oman_rate_type_code', 'oman_ad_val_rate', 'oman_specific_rate', 'oman_other_rate'),
            'Panama TPA': ('panama_rate_type_code', 'panama_ad_val_rate', 'panama_specific_rate', 'panama_other_rate'),
            'Peru TPA': ('peru_rate_type_code', 'peru_ad_val_rate', 'peru_specific_rate', 'peru_other_rate'),
            'Singapore FTA': ('singapore_rate_type_code', 'singapore_ad_val_rate', 'singapore_specific_rate', 'singapore_other_rate'),
        }
    
    def create_agreement_dimension(self) -> pd.DataFrame:
        """
        Create agreement dimension table.
        
        Returns:
            pd.DataFrame: Agreement dimension table
        """
        try:
            # Create MFN agreement
            mfn_df = pd.DataFrame({'Agreement': ['MFN']})
            
            # Create FTA agreements (unique values from column_map)
            fta_agreements = list(set(self.column_map.keys()))[1:]  # Exclude MFN
            fta_df = pd.DataFrame({'Agreement': fta_agreements})
            
            # Create Column 2 agreement
            col2_df = pd.DataFrame({'Agreement': ['col2']})
            
            # Combine all agreements
            agreement_df = pd.concat([mfn_df, fta_df, col2_df], ignore_index=True)
            agreement_df['agreement_id'] = range(1, len(agreement_df) + 1)
            
            logger.info(f"Created agreement dimension with {len(agreement_df)} agreements")
            return agreement_df
            
        except Exception as e:
            logger.error(f"Error creating agreement dimension: {e}")
            raise
    
    def process_tariff_measures(self, raw_tariff_df: pd.DataFrame,
                              hts_codes_df: pd.DataFrame,
                              agreement_types_df: pd.DataFrame,
                              country_agreements_df: pd.DataFrame,
                              import_country_id: int = 237,
                              year: int = 2025) -> pd.DataFrame:
        """
        Process tariff measures from wide format to long format.
        Creates tariff measures for agreement types (not individual country pairs).
        
        Args:
            raw_tariff_df (pd.DataFrame): Raw tariff data in wide format
            hts_codes_df (pd.DataFrame): HTS codes dimension table
            agreement_types_df (pd.DataFrame): Agreement types dimension table
            import_country_id (int): Importing country ID (default: 237 for USA)
            year (int): Year for the tariff measures (default: 2025)
            
        Returns:
            pd.DataFrame: Processed tariff measures in long format
        """
        try:
            all_measures = []
            
            # Process each agreement type (not individual country pairs)
            for _, agreement_type_row in agreement_types_df.iterrows():
                agreement_type = agreement_type_row['agreement_type']
                agreement_type_id = agreement_type_row['agreement_type_id']
                
                # Find corresponding columns in raw data
                if agreement_type in self.column_map:
                    rate_type, ad_val, specific, other = self.column_map[agreement_type]
                else:
                    # For agreement types not in column_map, use MFN as fallback
                    if 'MFN' in self.column_map:
                        rate_type, ad_val, specific, other = self.column_map['MFN']
                    else:
                        continue
                
                # Determine required columns
                required_cols = ['hts8']
                for col in [rate_type, ad_val, specific, other]:
                    if col and col in raw_tariff_df.columns:
                        required_cols.append(col)
                
                # Skip if no relevant columns found
                if len(required_cols) == 1:  # Only hts8
                    logger.warning(f"No relevant columns found for agreement type: {agreement_type}")
                    continue
                
                # Extract data for this agreement type
                temp_df = raw_tariff_df[required_cols].copy()
                
                # Remove rows where all rate columns are NaN
                rate_columns = [col for col in [rate_type, ad_val, specific] if col and col in temp_df.columns]
                if rate_columns:
                    temp_df.dropna(subset=rate_columns, how='all', inplace=True)
                
                if temp_df.empty:
                    logger.warning(f"No data found for agreement type: {agreement_type}")
                    continue
                
                # Add agreement type info
                temp_df['agreement_type'] = agreement_type
                temp_df['agreement_type_id'] = agreement_type_id
                
                # Rename columns to standard format
                rename_dict = {}
                if rate_type and rate_type in temp_df.columns:
                    rename_dict[rate_type] = 'rate_type_code'
                if ad_val and ad_val in temp_df.columns:
                    rename_dict[ad_val] = 'ad_val_rate'
                if specific and specific in temp_df.columns:
                    rename_dict[specific] = 'specific_rate'
                if other and other in temp_df.columns:
                    rename_dict[other] = 'other_rate'
                
                temp_df.rename(columns=rename_dict, inplace=True)
                
                # Ensure all target columns exist with default values
                for col_name in ['rate_type_code', 'ad_val_rate', 'specific_rate', 'other_rate']:
                    if col_name not in temp_df.columns:
                        temp_df[col_name] = 0.0
                
                matching_pairs = country_agreements_df[
                    country_agreements_df['agreement_type_id'] == agreement_type_id
                ] if country_agreements_df is not None else pd.DataFrame()

                if not matching_pairs.empty:
                    for _, pair_row in matching_pairs.iterrows():
                        export_country_id = int(pair_row['export_country_id'])
                        temp_copy = temp_df.copy()
                        temp_copy['export_country_id'] = export_country_id
                        all_measures.append(temp_copy)
                else:
                    temp_df['export_country_id'] = import_country_id
                    all_measures.append(temp_df)

                logger.info(f"Processed {len(temp_df)} measures for {agreement_type}")
            
            # Combine all measures
            if not all_measures:
                raise ValueError("No tariff measures were processed")
            
            tariff_measure_df = pd.concat(all_measures, ignore_index=True)
            
            # Ensure hts8 column is string type for consistent merging
            tariff_measure_df['hts8'] = tariff_measure_df['hts8'].astype(str)
            hts_codes_df['hts8'] = hts_codes_df['hts8'].astype(str)
            
            # Merge with HTS codes to get foreign keys
            tariff_measure_df = pd.merge(tariff_measure_df, hts_codes_df[['hts8', 'hts_code_id']], on='hts8')
            
            # Create final tariff measure table
            tariff_measure_df['measure_id'] = range(1, len(tariff_measure_df) + 1)
            
            # Add year and import_country_id columns
            tariff_measure_df['year'] = year
            tariff_measure_df['import_country_id'] = import_country_id
            
            final_tariff_measure_table = tariff_measure_df[[
                'measure_id', 'hts_code_id', 'agreement_type_id', 'export_country_id', 'import_country_id', 'year',
                'rate_type_code', 'ad_val_rate', 'specific_rate', 'other_rate'
            ]]
            
            logger.info(f"Created final tariff measures table with {len(final_tariff_measure_table)} measures")
            return final_tariff_measure_table
            
        except Exception as e:
            logger.error(f"Error processing tariff measures: {e}")
            raise
    
    def validate_tariff_measures(self, tariff_measure_df: pd.DataFrame) -> pd.DataFrame:
        """
        Validate tariff measures data.
        
        Args:
            tariff_measure_df (pd.DataFrame): Tariff measures DataFrame
            
        Returns:
            pd.DataFrame: Validated tariff measures DataFrame
        """
        try:
            initial_count = len(tariff_measure_df)
            
            # Convert rate_type_code to string
            tariff_measure_df['rate_type_code'] = tariff_measure_df['rate_type_code'].astype(str)
            
            # Ensure numeric columns are properly typed
            numeric_columns = ['ad_val_rate', 'specific_rate', 'other_rate']
            for col in numeric_columns:
                tariff_measure_df[col] = pd.to_numeric(tariff_measure_df[col], errors='coerce')
            
            # Remove rows with invalid foreign keys
            tariff_measure_df = tariff_measure_df.dropna(subset=['hts_code_id', 'agreement_id'])
            
            final_count = len(tariff_measure_df)
            removed_count = initial_count - final_count
            
            if removed_count > 0:
                logger.warning(f"Removed {removed_count} invalid tariff measures during validation")
            
            logger.info(f"Validated {final_count} tariff measures")
            return tariff_measure_df
            
        except Exception as e:
            logger.error(f"Error validating tariff measures: {e}")
            raise
    
    def find_duplicates(self, tariff_measure_df: pd.DataFrame) -> pd.DataFrame:
        """
        Find duplicate tariff measures (excluding measure_id).
        
        Args:
            tariff_measure_df (pd.DataFrame): Tariff measures DataFrame
            
        Returns:
            pd.DataFrame: Duplicate tariff measures
        """
        try:
            # Columns to check for duplicates (excluding measure_id)
            cols_to_check = tariff_measure_df.columns.drop('measure_id')
            
            # Find duplicates
            is_duplicate = tariff_measure_df.duplicated(subset=cols_to_check, keep=False)
            duplicate_rows = tariff_measure_df[is_duplicate]
            
            # Sort duplicates for easier analysis
            sorted_duplicates = duplicate_rows.sort_values(by=list(cols_to_check))
            
            logger.info(f"Found {len(duplicate_rows)} duplicate tariff measures")
            return sorted_duplicates
            
        except Exception as e:
            logger.error(f"Error finding duplicates: {e}")
            raise


def process_tariff_measures(raw_tariff_df: pd.DataFrame,
                          hts_codes_df: pd.DataFrame,
                          agreement_df: pd.DataFrame,
                          country_agreements_df: pd.DataFrame,
                          import_country_id: int = 237,
                          year: int = 2025) -> pd.DataFrame:
    """
    Convenience function to process tariff measures.
    
    Args:
        raw_tariff_df (pd.DataFrame): Raw tariff data
        hts_codes_df (pd.DataFrame): HTS codes dimension table
        agreement_df (pd.DataFrame): Agreement dimension table
        import_country_id (int): Importing country ID (default: 237 for USA)
        year (int): Year for the tariff measures (default: 2025)
        
    Returns:
        pd.DataFrame: Processed tariff measures
    """
    processor = TariffProcessor()
    
    # Create agreement dimension if not provided
    if agreement_df is None:
        agreement_df = processor.create_agreement_dimension()
    
    # Process tariff measures
    tariff_measure_df = processor.process_tariff_measures(
        raw_tariff_df, hts_codes_df, agreement_df, country_agreements_df, import_country_id, year)
    
    # Validate data
    return processor.validate_tariff_measures(tariff_measure_df)

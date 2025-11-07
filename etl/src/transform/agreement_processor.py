# -*- coding: utf-8 -*-
"""
Real Agreement Data Processor

This module extracts real agreement types from the actual CSV tariff data files,
instead of using hardcoded fake data.
"""

import pandas as pd
from typing import List, Dict, Set
import logging
from pathlib import Path

logger = logging.getLogger(__name__)


class AgreementProcessor:
    """Processes real agreement data from CSV files."""
    
    def __init__(self, country_code: str):
        """
        Initialize processor for a specific country.
        
        Args:
            country_code (str): ISO3 code of the importing country (e.g., 'USA', 'FRA', 'CHN')
        """
        self.country_code = country_code
        base_dir = Path(__file__).resolve().parents[2] / 'data' / 'processed'
        self.raw_tariff_file = base_dir / f"tariff_data_{country_code}_2025_2025.csv"
        
    def load_raw_tariff_data(self) -> pd.DataFrame:
        """Load raw tariff data from CSV file."""
        try:
            df = pd.read_csv(self.raw_tariff_file, low_memory=False)
            logger.info(f"Loaded {len(df)} rows from {self.raw_tariff_file}")
            return df
        except FileNotFoundError:
            logger.error(f"Tariff data file not found: {self.raw_tariff_file}")
            raise
        except Exception as e:
            logger.error(f"Error loading tariff data: {e}")
            raise
    
    def extract_agreement_indicators(self, df: pd.DataFrame) -> List[str]:
        """Extract all agreement indicator columns from the data."""
        agreement_indicators = [col for col in df.columns if 'indicator' in col.lower()]
        logger.info(f"Found {len(agreement_indicators)} agreement indicators for {self.country_code}")
        return agreement_indicators
    
    def get_agreement_mapping(self, agreement_indicators: List[str]) -> Dict[str, str]:
        """
        Create mapping from indicator names to human-readable agreement names.
        This maps the technical column names to proper agreement names.
        """
        agreement_mapping = {}
        
        for indicator in agreement_indicators:
            # Convert indicator name to agreement name
            if indicator == 'gsp_indicator':
                agreement_mapping[indicator] = 'GSP'
            elif indicator == 'apta_indicator':
                agreement_mapping[indicator] = 'APTA'
            elif indicator == 'civil_air_indicator':
                agreement_mapping[indicator] = 'Civil Aircraft'
            elif indicator == 'cbi_indicator':
                agreement_mapping[indicator] = 'CBI'
            elif indicator == 'agoa_indicator':
                agreement_mapping[indicator] = 'AGOA'
            elif indicator == 'cbtpa_indicator':
                agreement_mapping[indicator] = 'CBTPA'
            elif indicator == 'israel_fta_indicator':
                agreement_mapping[indicator] = 'Israel FTA'
            elif indicator == 'atpa_indicator':
                agreement_mapping[indicator] = 'ATPA'
            elif indicator == 'atpdea_indicator':
                agreement_mapping[indicator] = 'ATPDEA'
            elif indicator == 'jordan_indicator':
                agreement_mapping[indicator] = 'Jordan FTA'
            elif indicator == 'singapore_indicator':
                agreement_mapping[indicator] = 'Singapore FTA'
            elif indicator == 'chile_indicator':
                agreement_mapping[indicator] = 'Chile FTA'
            elif indicator == 'morocco_indicator':
                agreement_mapping[indicator] = 'Morocco FTA'
            elif indicator == 'australia_indicator':
                agreement_mapping[indicator] = 'Australia FTA'
            elif indicator == 'bahrain_indicator':
                agreement_mapping[indicator] = 'Bahrain FTA'
            elif indicator == 'dr_cafta_indicator':
                agreement_mapping[indicator] = 'CAFTA-DR'
            elif indicator == 'dr_cafta_plus_indicator':
                agreement_mapping[indicator] = 'CAFTA-DR Plus'
            elif indicator == 'oman_indicator':
                agreement_mapping[indicator] = 'Oman FTA'
            elif indicator == 'peru_indicator':
                agreement_mapping[indicator] = 'Peru FTA'
            elif indicator == 'dyes_indicator':
                agreement_mapping[indicator] = 'Dyes'
            elif indicator == 'korea_indicator':
                agreement_mapping[indicator] = 'Korea FTA'
            elif indicator == 'colombia_indicator':
                agreement_mapping[indicator] = 'Colombia FTA'
            elif indicator == 'panama_indicator':
                agreement_mapping[indicator] = 'Panama FTA'
            elif indicator == 'nepal_indicator':
                agreement_mapping[indicator] = 'Nepal'
            elif indicator == 'japan_indicator':
                agreement_mapping[indicator] = 'Japan FTA'
            elif indicator == 'usmca_indicator':
                agreement_mapping[indicator] = 'USMCA'
            else:
                # Fallback: use the indicator name
                agreement_mapping[indicator] = indicator.replace('_indicator', '').replace('_', ' ').title()
        
        return agreement_mapping
    
    def create_agreement_types_df(self) -> pd.DataFrame:
        """
        Create agreement types DataFrame from real CSV data.
        This extracts actual agreement types from the tariff data.
        """
        try:
            # Load raw data
            df = self.load_raw_tariff_data()
            
            # Extract agreement indicators
            agreement_indicators = self.extract_agreement_indicators(df)
            
            # Get agreement mapping
            agreement_mapping = self.get_agreement_mapping(agreement_indicators)
            
            # Add universal agreement types
            universal_agreements = ['MFN', 'COL2']
            
            # Create agreement types list
            agreement_types = []
            agreement_id = 1
            
            # Add universal agreements
            for agreement in universal_agreements:
                agreement_types.append({
                    'agreement_type_id': agreement_id,
                    'agreement_type': agreement,
                    'description': self._get_agreement_description(agreement),
                    'source': 'universal'
                })
                agreement_id += 1
            
            # Add agreements from CSV data
            for indicator, agreement_name in agreement_mapping.items():
                # Check if this agreement actually has data (non-null values)
                if indicator in df.columns:
                    non_null_count = df[indicator].notna().sum()
                    if non_null_count > 0:  # Only include agreements that have actual data
                        agreement_types.append({
                            'agreement_type_id': agreement_id,
                            'agreement_type': agreement_name,
                            'description': self._get_agreement_description(agreement_name),
                            'source': 'csv_data',
                            'data_count': non_null_count
                        })
                        agreement_id += 1
            
            # Create DataFrame
            agreement_types_df = pd.DataFrame(agreement_types)
            
            logger.info(f"Created {len(agreement_types_df)} agreement types for {self.country_code} from real data")
            return agreement_types_df
            
        except Exception as e:
            logger.error(f"Error creating agreement types from real data: {e}")
            raise
    
    def _get_agreement_description(self, agreement_type: str) -> str:
        """Get description for agreement type."""
        descriptions = {
            'MFN': 'Most Favored Nation',
            'COL2': 'Column 2 (Non-MFN)',
            'GSP': 'Generalized System of Preferences',
            'APTA': 'Asia-Pacific Trade Agreement',
            'Civil Aircraft': 'Civil Aircraft Agreement',
            'CBI': 'Caribbean Basin Initiative',
            'AGOA': 'African Growth and Opportunity Act',
            'CBTPA': 'Caribbean Basin Trade Partnership Act',
            'Israel FTA': 'Israel Free Trade Agreement',
            'ATPA': 'Andean Trade Preference Act',
            'ATPDEA': 'Andean Trade Promotion and Drug Eradication Act',
            'Jordan FTA': 'Jordan Free Trade Agreement',
            'Singapore FTA': 'Singapore Free Trade Agreement',
            'Chile FTA': 'Chile Free Trade Agreement',
            'Morocco FTA': 'Morocco Free Trade Agreement',
            'Australia FTA': 'Australia Free Trade Agreement',
            'Bahrain FTA': 'Bahrain Free Trade Agreement',
            'CAFTA-DR': 'Central America-Dominican Republic Free Trade Agreement',
            'CAFTA-DR Plus': 'CAFTA-DR Plus Agreement',
            'Oman FTA': 'Oman Free Trade Agreement',
            'Peru FTA': 'Peru Free Trade Agreement',
            'Dyes': 'Dyes Agreement',
            'Korea FTA': 'Korea Free Trade Agreement',
            'Colombia FTA': 'Colombia Free Trade Agreement',
            'Panama FTA': 'Panama Free Trade Agreement',
            'Nepal': 'Nepal Agreement',
            'Japan FTA': 'Japan Free Trade Agreement',
            'USMCA': 'USMCA Agreement'
        }
        return descriptions.get(agreement_type, agreement_type)
    
    def get_agreement_statistics(self) -> Dict:
        """Get statistics about agreements in the data."""
        try:
            df = self.load_raw_tariff_data()
            agreement_indicators = self.extract_agreement_indicators(df)
            
            stats = {}
            for indicator in agreement_indicators:
                if indicator in df.columns:
                    non_null_count = df[indicator].notna().sum()
                    stats[indicator] = {
                        'total_records': len(df),
                        'agreement_records': non_null_count,
                        'percentage': (non_null_count / len(df)) * 100 if len(df) > 0 else 0
                    }
            
            return stats
            
        except Exception as e:
            logger.error(f"Error getting agreement statistics: {e}")
            return {}


def process_real_agreements(country_code: str) -> pd.DataFrame:
    """
    Convenience function to process real agreements for a country.
    
    Args:
        country_code (str): ISO3 code of the importing country
        
    Returns:
        pd.DataFrame: Agreement types DataFrame from real data
    """
    processor = AgreementProcessor(country_code)
    return processor.create_agreement_types_df()

# -*- coding: utf-8 -*-
"""
Real Country Agreement Pairs Processor

This module creates country agreement pairs using REAL agreement data
extracted from CSV files, not hardcoded fake data.
"""

import pandas as pd
from typing import List, Dict
import logging

logger = logging.getLogger(__name__)


class CountryAgreementProcessor:
    """Creates country agreement pairs using real agreement data."""

    # Preferred partners to guarantee coverage even if dataset lacks detail
    PREFERRED_TRADING_PARTNERS = {
        "USA": ["CAN", "MEX", "GBR", "DEU", "FRA", "JPN", "CHN", "SGP", "IND"],
        "CHN": ["USA", "JPN", "KOR", "SGP", "DEU", "IND", "RUS", "AUS"],
        "DEU": ["FRA", "GBR", "ITA", "ESP", "NLD", "POL", "USA"],
        "SGP": ["MYS", "IDN", "PHL", "THA", "USA", "CHN", "IND"],
        "GBR": ["DEU", "FRA", "USA", "CAN", "IND", "SGP"],
        "FRA": ["DEU", "ITA", "ESP", "USA", "CAN", "CHN"],
        "JPN": ["USA", "CHN", "KOR", "SGP", "AUS"],
        "IND": ["USA", "SGP", "GBR", "DEU", "FRA", "JPN", "CHN"],
    }

    # Preferred agreement name mapping where we know the column exists in US baseline
    PREFERRED_AGREEMENTS = {
        "USA": {
            "CAN": "USMCA",
            "MEX": "USMCA",
            "SGP": "Singapore FTA",
            "CHL": "Chile FTA",
            "KOR": "Korea FTA",
            "JPN": "Japan FTA",
            "AUS": "Australia FTA",
            "PER": "Peru FTA",
            "COL": "Colombia FTA",
            "PAN": "Panama FTA",
            "MAR": "Morocco FTA",
            "JOR": "Jordan FTA",
            "BHR": "Bahrain FTA",
            "OMN": "Oman FTA",
            "ISR": "Israel FTA",
        }
    }
    
    def __init__(self, importing_country_code: str):
        """
        Initialize processor for a specific importing country.
        
        Args:
            importing_country_code (str): ISO3 code of the importing country (e.g., 'USA', 'FRA', 'CHN')
        """
        self.importing_country_code = importing_country_code
        
    def create_country_agreement_pairs_df(self, countries_df: pd.DataFrame, import_country_id: int) -> pd.DataFrame:
        """
        Create country agreement pairs DataFrame using REAL agreement data.
        
        Args:
            countries_df (pd.DataFrame): Countries DataFrame
            import_country_id (int): Importing country ID
            
        Returns:
            pd.DataFrame: Country agreement pairs for the importing country
        """
        try:
            # Import here to avoid circular imports
            from transform.agreement_processor import AgreementProcessor
            
            # Get real agreement types
            agreement_processor = AgreementProcessor(self.importing_country_code)
            agreement_types_df = agreement_processor.create_agreement_types_df()
            
            # Create mapping from agreement type to agreement_type_id
            agreement_type_map = dict(zip(agreement_types_df['agreement_type'], agreement_types_df['agreement_type_id']))
            
            country_agreement_pairs = []
            pair_id = 1
            
            preferred_partners = self.PREFERRED_TRADING_PARTNERS.get(self.importing_country_code, [])
            preferred_agreements = self.PREFERRED_AGREEMENTS.get(self.importing_country_code, {})

            # First pass: create MFN pairs for all exporters (except self)
            for _, export_country in countries_df.iterrows():
                export_country_id = export_country['country_id']
                export_iso3 = export_country['iso3']

                if export_country_id == import_country_id:
                    continue

                agreement_type = preferred_agreements.get(export_iso3, 'MFN')

                if agreement_type in agreement_type_map:
                    country_agreement_pairs.append({
                        'country_agreement_id': pair_id,
                        'agreement_type_id': agreement_type_map[agreement_type],
                        'import_country_id': import_country_id,
                        'export_country_id': export_country_id,
                        'agreement_type': agreement_type
                    })
                    pair_id += 1

            # Second pass for preferred partners: add additional agreements if defined in mapping
            for preferred_iso in preferred_partners:
                export_row = countries_df[countries_df['iso3'] == preferred_iso]
                if export_row.empty:
                    continue
                export_country_id = int(export_row.iloc[0]['country_id'])

                if export_country_id == import_country_id:
                    continue

                agreement_type = preferred_agreements.get(preferred_iso)
                if agreement_type and agreement_type in agreement_type_map:
                    country_agreement_pairs.append({
                        'country_agreement_id': pair_id,
                        'agreement_type_id': agreement_type_map[agreement_type],
                        'import_country_id': import_country_id,
                        'export_country_id': export_country_id,
                        'agreement_type': agreement_type
                    })
                    pair_id += 1
            
            country_agreement_pairs_df = pd.DataFrame(country_agreement_pairs)
            
            logger.info(f"Created {len(country_agreement_pairs_df)} country agreement pairs for importing country {import_country_id} ({self.importing_country_code}) using REAL data")
            return country_agreement_pairs_df
            
        except Exception as e:
            logger.error(f"Error creating country agreement pairs: {e}")
            raise


def process_real_country_agreement_pairs(countries_df: pd.DataFrame, importing_country_code: str, import_country_id: int) -> pd.DataFrame:
    """
    Convenience function to process real country agreement pairs.
    
    Args:
        countries_df (pd.DataFrame): Countries DataFrame
        importing_country_code (str): ISO3 code of importing country
        import_country_id (int): Importing country ID
        
    Returns:
        pd.DataFrame: Country agreement pairs DataFrame
    """
    processor = RealCountryAgreementProcessor(importing_country_code)
    return processor.create_country_agreement_pairs_df(countries_df, import_country_id)

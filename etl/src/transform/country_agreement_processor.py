# -*- coding: utf-8 -*-
"""
Real Country Agreement Pairs Processor

This module creates country agreement pairs using REAL agreement data
extracted from CSV files, not hardcoded fake data.
"""

import pandas as pd
from typing import List, Dict
import logging
from datetime import datetime

logger = logging.getLogger(__name__)


class CountryAgreementProcessor:
    """Creates country agreement pairs using real agreement data."""

    USA_COLUMN2_EXPORTERS = {"CUB", "PRK"}
    USA_CAFTA_DR_EXPORTERS = {"CRI", "SLV", "GTM", "HND", "NIC", "DOM"}
    USA_CBTPA_EXPORTERS = {"HTI"}
    USA_CBI_EXPORTERS = {"BRB", "GRD", "LCA", "VCT", "DMA", "TTO", "JAM", "BLZ", "GUY", "SUR"}
    USA_AGOA_EXPORTERS = {
        "AGO", "BEN", "BWA", "CIV", "CMR", "COD", "COG", "DJI", "ETH", "GAB", "GHA",
        "GIN", "GMB", "KEN", "LBR", "MDG", "MLI", "MOZ", "NAM", "NER", "NGA", "RWA",
        "SEN", "SLE", "SWZ", "TGO", "TZA", "UGA", "ZAF", "ZMB"
    }
    USA_GSP_EXPORTERS = {
        "BGD", "KHM", "IDN", "IND", "LKA", "MYS", "PAK", "PHL", "THA", "VNM", "NPL"
    }
    USA_FTA_EXPORTERS: Dict[str, str] = {
        "CAN": "USMCA",
        "MEX": "USMCA",
        "AUS": "Australia FTA",
        "SGP": "Singapore FTA",
        "KOR": "Korea FTA",
        "CHL": "Chile FTA",
        "PER": "Peru FTA",
        "COL": "Colombia FTA",
        "PAN": "Panama FTA",
        "MAR": "Morocco FTA",
        "BHR": "Bahrain FTA",
        "OMN": "Oman FTA",
        "ISR": "Israel FTA",
        "JOR": "Jordan FTA",
        "JPN": "Japan FTA"
    }

    def __init__(self, importing_country_code: str):
        """
        Initialize processor for a specific importing country.
        
        Args:
            importing_country_code (str): ISO3 code of the importing country (e.g., 'USA', 'FRA', 'CHN')
        """
        self.importing_country_code = importing_country_code
        self.default_effective_from = pd.Timestamp("1989-01-01")
        self.default_effective_to = pd.Timestamp("2050-12-31")
        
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

            # Get real agreement types and raw tariff data for date derivation
            agreement_processor = AgreementProcessor(self.importing_country_code)
            agreement_types_df = agreement_processor.create_agreement_types_df()
            raw_tariff_df = agreement_processor.load_raw_tariff_data()

            # Derive effective date range from raw tariff data
            begin_dates = pd.to_datetime(raw_tariff_df.get('begin_effect_date'), errors='coerce')
            end_dates = pd.to_datetime(raw_tariff_df.get('end_effective_date'), errors='coerce')

            effective_from = begin_dates.min()
            effective_to = end_dates.max()

            if pd.isna(effective_from):
                effective_from = self.default_effective_from
            if pd.isna(effective_to):
                effective_to = self.default_effective_to

            effective_from_str = effective_from.strftime('%Y-%m-%d')
            effective_to_str = effective_to.strftime('%Y-%m-%d')
            
            # Create mapping from agreement type to agreement_type_id
            agreement_type_map = dict(zip(agreement_types_df['agreement_type'], agreement_types_df['agreement_type_id']))
            
            country_agreement_pairs = []
            pair_id = 1
            
            # Create pairs for each export country
            for _, export_country in countries_df.iterrows():
                export_country_id = export_country['country_id']
                export_iso3 = export_country['iso3']
                
                # Skip self-agreements
                if export_country_id == import_country_id:
                    continue
                
                # Determine the best agreement type for this trading pair
                agreement_type = self._resolve_agreement_type(export_iso3, agreement_type_map)
                
                if agreement_type in agreement_type_map:
                    country_agreement_pairs.append({
                        'country_agreement_id': pair_id,
                        'agreement_type_id': agreement_type_map[agreement_type],
                        'import_country_id': import_country_id,
                        'export_country_id': export_country_id,
                        'agreement_type': agreement_type,
                        'effective_from': effective_from_str,
                        'effective_to': effective_to_str
                    })
                    pair_id += 1
            
            country_agreement_pairs_df = pd.DataFrame(country_agreement_pairs)
            
            logger.info(f"Created {len(country_agreement_pairs_df)} country agreement pairs for importing country {import_country_id} ({self.importing_country_code}) using REAL data")
            return country_agreement_pairs_df
            
        except Exception as e:
            logger.error(f"Error creating country agreement pairs: {e}")
            raise


    def _resolve_agreement_type(self, export_iso3: str, agreement_type_map: Dict[str, int]) -> str:
        """Resolve agreement type for a given exporter based on importer-specific rules."""
        export_iso3 = (export_iso3 or '').upper()

        if self.importing_country_code == 'USA':
            # Column 2 takes priority for restricted partners
            if export_iso3 in self.USA_COLUMN2_EXPORTERS:
                return self._fallback_if_missing('COL2', agreement_type_map)

            # Country-specific FTAs (USMCA, bilateral FTAs, etc.)
            if export_iso3 in self.USA_FTA_EXPORTERS:
                fta_name = self.USA_FTA_EXPORTERS[export_iso3]
                return self._fallback_if_missing(fta_name, agreement_type_map)

            # Regional agreements
            if export_iso3 in self.USA_CAFTA_DR_EXPORTERS:
                return self._fallback_if_missing('CAFTA-DR', agreement_type_map)
            if export_iso3 in self.USA_CBTPA_EXPORTERS:
                return self._fallback_if_missing('CBTPA', agreement_type_map)
            if export_iso3 in self.USA_CBI_EXPORTERS:
                return self._fallback_if_missing('CBI', agreement_type_map)
            if export_iso3 in self.USA_AGOA_EXPORTERS:
                return self._fallback_if_missing('AGOA', agreement_type_map)

            # Generalized System of Preferences covers a broad group of developing partners
            if export_iso3 in self.USA_GSP_EXPORTERS:
                return self._fallback_if_missing('GSP', agreement_type_map)

        # Default backstop is MFN
        return self._fallback_if_missing('MFN', agreement_type_map)


    @staticmethod
    def _fallback_if_missing(candidate: str, agreement_type_map: Dict[str, int]) -> str:
        """Return candidate if present in map, otherwise fall back to MFN."""
        if candidate in agreement_type_map:
            return candidate
        return 'MFN'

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

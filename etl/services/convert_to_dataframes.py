#!/usr/bin/env python3
"""
Generic ETL DataFrame Conversion Script

This script converts raw tariff data into clean pandas DataFrames for backend seeding.
It supports any importing countries, not just USA and China.

Usage:
    python convert_to_dataframes_generic.py --countries USA,CHN
    python convert_to_dataframes_generic.py --countries USA  # Single country
"""

import pandas as pd
import sys
import argparse
from pathlib import Path
import logging
from typing import Dict, List, Optional

# Add the src directory to the path
current_dir = Path(__file__).parent
src_dir = current_dir.parent / 'src'
sys.path.append(str(src_dir))

from transform.agreement_processor import AgreementProcessor
from transform.country_agreement_processor import CountryAgreementProcessor
from transform.tariff_processor import TariffProcessor
from transform.hts_processor import process_hts_codes
from extract.kaggle_extractor import KaggleExtractor
from config.importer_config import PRESEED_IMPORTERS, PRESEED_IMPORTER_ID_MAP, PRESEED_IMPORTER_CODE_MAP

# Set up logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Country ID mappings (you can expand this as needed)
COUNTRY_ID_MAPPING = {
    'AFG': 1,  # AFG
    'ALA': 2,  # ALA
    'ALB': 3,  # ALB
    'DZA': 4,  # DZA
    'ASM': 5,  # ASM
    'AND': 6,  # AND
    'AGO': 7,  # AGO
    'AIA': 8,  # AIA
    'ATA': 9,  # ATA
    'ATG': 10,  # ATG
    'ARG': 11,  # ARG
    'ARM': 12,  # ARM
    'ABW': 13,  # ABW
    'AUS': 14,  # AUS
    'AUT': 15,  # AUT
    'AZE': 16,  # AZE
    'BHS': 17,  # BHS
    'BHR': 18,  # BHR
    'BGD': 19,  # BGD
    'BRB': 20,  # BRB
    'BLR': 21,  # BLR
    'BEL': 22,  # BEL
    'BLZ': 23,  # BLZ
    'BEN': 24,  # BEN
    'BMU': 25,  # BMU
    'BTN': 26,  # BTN
    'BOL': 27,  # BOL
    'BES': 28,  # BES
    'BIH': 29,  # BIH
    'BWA': 30,  # BWA
    'BVT': 31,  # BVT
    'BRA': 32,  # BRA
    'IOT': 33,  # IOT
    'BRN': 34,  # BRN
    'BGR': 35,  # BGR
    'BFA': 36,  # BFA
    'BDI': 37,  # BDI
    'CPV': 38,  # CPV
    'KHM': 39,  # KHM
    'CMR': 40,  # CMR
    'CAN': 41,  # CAN
    'CYM': 42,  # CYM
    'CAF': 43,  # CAF
    'TCD': 44,  # TCD
    'CHL': 45,  # CHL
    'CHN': 46,  # CHN
    'CXR': 47,  # CXR
    'CCK': 48,  # CCK
    'COL': 49,  # COL
    'COM': 50,  # COM
    'COD': 51,  # COD
    'COG': 52,  # COG
    'COK': 53,  # COK
    'CRI': 54,  # CRI
    'HRV': 55,  # HRV
    'CUB': 56,  # CUB
    'CUW': 57,  # CUW
    'CYP': 58,  # CYP
    'CZE': 59,  # CZE
    'CIV': 60,  # CIV
    'DNK': 61,  # DNK
    'DJI': 62,  # DJI
    'DMA': 63,  # DMA
    'DOM': 64,  # DOM
    'ECU': 65,  # ECU
    'EGY': 66,  # EGY
    'SLV': 67,  # SLV
    'GNQ': 68,  # GNQ
    'ERI': 69,  # ERI
    'EST': 70,  # EST
    'SWZ': 71,  # SWZ
    'ETH': 72,  # ETH
    'FLK': 73,  # FLK
    'FRO': 74,  # FRO
    'FJI': 75,  # FJI
    'FIN': 76,  # FIN
    'FRA': 77,  # FRA
    'GUF': 78,  # GUF
    'PYF': 79,  # PYF
    'ATF': 80,  # ATF
    'GAB': 81,  # GAB
    'GMB': 82,  # GMB
    'GEO': 83,  # GEO
    'DEU': 84,  # DEU
    'GHA': 85,  # GHA
    'GIB': 86,  # GIB
    'GRC': 87,  # GRC
    'GRL': 88,  # GRL
    'GRD': 89,  # GRD
    'GLP': 90,  # GLP
    'GUM': 91,  # GUM
    'GTM': 92,  # GTM
    'GGY': 93,  # GGY
    'GIN': 94,  # GIN
    'GNB': 95,  # GNB
    'GUY': 96,  # GUY
    'HTI': 97,  # HTI
    'HMD': 98,  # HMD
    'VAT': 99,  # VAT
    'HND': 100,  # HND
    'HKG': 101,  # HKG
    'HUN': 102,  # HUN
    'ISL': 103,  # ISL
    'IND': 104,  # IND
    'IDN': 105,  # IDN
    'IRN': 106,  # IRN
    'IRQ': 107,  # IRQ
    'IRL': 108,  # IRL
    'IMN': 109,  # IMN
    'ISR': 110,  # ISR
    'ITA': 111,  # ITA
    'JAM': 112,  # JAM
    'JPN': 113,  # JPN
    'JEY': 114,  # JEY
    'JOR': 115,  # JOR
    'KAZ': 116,  # KAZ
    'KEN': 117,  # KEN
    'KIR': 118,  # KIR
    'PRK': 119,  # PRK
    'KOR': 120,  # KOR
    'KWT': 121,  # KWT
    'KGZ': 122,  # KGZ
    'LAO': 123,  # LAO
    'LVA': 124,  # LVA
    'LBN': 125,  # LBN
    'LSO': 126,  # LSO
    'LBR': 127,  # LBR
    'LBY': 128,  # LBY
    'LIE': 129,  # LIE
    'LTU': 130,  # LTU
    'LUX': 131,  # LUX
    'MAC': 132,  # MAC
    'MDG': 133,  # MDG
    'MWI': 134,  # MWI
    'MYS': 135,  # MYS
    'MDV': 136,  # MDV
    'MLI': 137,  # MLI
    'MLT': 138,  # MLT
    'MHL': 139,  # MHL
    'MTQ': 140,  # MTQ
    'MRT': 141,  # MRT
    'MUS': 142,  # MUS
    'MYT': 143,  # MYT
    'MEX': 144,  # MEX
    'FSM': 145,  # FSM
    'MDA': 146,  # MDA
    'MCO': 147,  # MCO
    'MNG': 148,  # MNG
    'MNE': 149,  # MNE
    'MSR': 150,  # MSR
    'MAR': 151,  # MAR
    'MOZ': 152,  # MOZ
    'MMR': 153,  # MMR
    'NAM': 154,  # NAM
    'NRU': 155,  # NRU
    'NPL': 156,  # NPL
    'NLD': 157,  # NLD
    'NCL': 158,  # NCL
    'NZL': 159,  # NZL
    'NIC': 160,  # NIC
    'NER': 161,  # NER
    'NGA': 162,  # NGA
    'NIU': 163,  # NIU
    'NFK': 164,  # NFK
    'MNP': 165,  # MNP
    'NOR': 166,  # NOR
    'OMN': 167,  # OMN
    'PAK': 168,  # PAK
    'PLW': 169,  # PLW
    'PSE': 170,  # PSE
    'PAN': 171,  # PAN
    'PNG': 172,  # PNG
    'PRY': 173,  # PRY
    'PER': 174,  # PER
    'PHL': 175,  # PHL
    'PCN': 176,  # PCN
    'POL': 177,  # POL
    'PRT': 178,  # PRT
    'PRI': 179,  # PRI
    'QAT': 180,  # QAT
    'MKD': 181,  # MKD
    'ROU': 182,  # ROU
    'RUS': 183,  # RUS
    'RWA': 184,  # RWA
    'REU': 185,  # REU
    'BLM': 186,  # BLM
    'SHN': 187,  # SHN
    'KNA': 188,  # KNA
    'LCA': 189,  # LCA
    'MAF': 190,  # MAF
    'SPM': 191,  # SPM
    'VCT': 192,  # VCT
    'WSM': 193,  # WSM
    'SMR': 194,  # SMR
    'STP': 195,  # STP
    'SAU': 196,  # SAU
    'SEN': 197,  # SEN
    'SRB': 198,  # SRB
    'SYC': 199,  # SYC
    'SLE': 200,  # SLE
    'SGP': 201,  # SGP
    'SXM': 202,  # SXM
    'SVK': 203,  # SVK
    'SVN': 204,  # SVN
    'SLB': 205,  # SLB
    'SOM': 206,  # SOM
    'ZAF': 207,  # ZAF
    'SGS': 208,  # SGS
    'SSD': 209,  # SSD
    'ESP': 210,  # ESP
    'LKA': 211,  # LKA
    'SDN': 212,  # SDN
    'SUR': 213,  # SUR
    'SJM': 214,  # SJM
    'SWE': 215,  # SWE
    'CHE': 216,  # CHE
    'SYR': 217,  # SYR
    'TWN': 218,  # TWN
    'TJK': 219,  # TJK
    'TZA': 220,  # TZA
    'THA': 221,  # THA
    'TLS': 222,  # TLS
    'TGO': 223,  # TGO
    'TKL': 224,  # TKL
    'TON': 225,  # TON
    'TTO': 226,  # TTO
    'TUN': 227,  # TUN
    'TUR': 228,  # TUR
    'TKM': 229,  # TKM
    'TCA': 230,  # TCA
    'TUV': 231,  # TUV
    'UGA': 232,  # UGA
    'UKR': 233,  # UKR
    'ARE': 234,  # ARE
    'GBR': 235,  # GBR
    'UMI': 236,  # UMI
    'USA': 237,  # USA
    'URY': 238,  # URY
    'UZB': 239,  # UZB
    'VUT': 240,  # VUT
    'VEN': 241,  # VEN
    'VNM': 242,  # VNM
    'VGB': 243,  # VGB
    'VIR': 244,  # VIR
    'WLF': 245,  # WLF
    'ESH': 246,  # ESH
    'YEM': 247,  # YEM
    'ZMB': 248,  # ZMB
    'ZWE': 249,  # ZWE
}

def get_country_id(country_code: str) -> int:
    """Get country ID from country code."""
    if country_code not in COUNTRY_ID_MAPPING:
        raise ValueError(f"Country code '{country_code}' not found in mapping. Available: {list(COUNTRY_ID_MAPPING.keys())}")
    return COUNTRY_ID_MAPPING[country_code]

def create_countries_dataframe() -> pd.DataFrame:
    """Create countries DataFrame from Kaggle dataset."""
    print("Creating countries DataFrame...")
    
    try:
        # Try to load from Kaggle first
        kaggle_extractor = KaggleExtractor()
        countries_df = kaggle_extractor.load_csv_from_dataset("wbdill/country-codes-iso-3166")
        
        # Process the Kaggle data to match our expected format
        if 'ISO3166-1-Alpha-3' in countries_df.columns:
            countries_df = countries_df.rename(columns={'ISO3166-1-Alpha-3': 'iso3'})
        if 'Country' in countries_df.columns:
            countries_df = countries_df.rename(columns={'Country': 'country'})
        
        # Add country_id column
        countries_df['country_id'] = range(1, len(countries_df) + 1)
        
        # Select only the columns we need
        required_columns = ['country_id', 'iso3', 'country']
        available_columns = [col for col in required_columns if col in countries_df.columns]
        countries_df = countries_df[available_columns]
        
        print(f"Loaded {len(countries_df)} countries from Kaggle dataset")
    except Exception as e:
        print(f"Failed to load from Kaggle: {e}")
        print("Using fallback countries list...")
        
        # Fallback to a basic list with more countries
        fallback_countries = [
            {'country_id': 1, 'iso3': 'AFG', 'country': 'Afghanistan'},
            {'country_id': 2, 'iso3': 'ALB', 'country': 'Albania'},
            {'country_id': 3, 'iso3': 'DZA', 'country': 'Algeria'},
            {'country_id': 4, 'iso3': 'AND', 'country': 'Andorra'},
            {'country_id': 5, 'iso3': 'AGO', 'country': 'Angola'},
            {'country_id': 6, 'iso3': 'ARG', 'country': 'Argentina'},
            {'country_id': 7, 'iso3': 'ARM', 'country': 'Armenia'},
            {'country_id': 8, 'iso3': 'AUS', 'country': 'Australia'},
            {'country_id': 9, 'iso3': 'AUT', 'country': 'Austria'},
            {'country_id': 10, 'iso3': 'AZE', 'country': 'Azerbaijan'},
            {'country_id': 11, 'iso3': 'BHS', 'country': 'Bahamas'},
            {'country_id': 12, 'iso3': 'BHR', 'country': 'Bahrain'},
            {'country_id': 13, 'iso3': 'BGD', 'country': 'Bangladesh'},
            {'country_id': 14, 'iso3': 'BRB', 'country': 'Barbados'},
            {'country_id': 15, 'iso3': 'BLR', 'country': 'Belarus'},
            {'country_id': 16, 'iso3': 'BEL', 'country': 'Belgium'},
            {'country_id': 17, 'iso3': 'BLZ', 'country': 'Belize'},
            {'country_id': 18, 'iso3': 'BEN', 'country': 'Benin'},
            {'country_id': 19, 'iso3': 'BTN', 'country': 'Bhutan'},
            {'country_id': 20, 'iso3': 'BOL', 'country': 'Bolivia'},
            {'country_id': 21, 'iso3': 'BIH', 'country': 'Bosnia and Herzegovina'},
            {'country_id': 22, 'iso3': 'BWA', 'country': 'Botswana'},
            {'country_id': 23, 'iso3': 'BRA', 'country': 'Brazil'},
            {'country_id': 24, 'iso3': 'BRN', 'country': 'Brunei'},
            {'country_id': 25, 'iso3': 'BGR', 'country': 'Bulgaria'},
            {'country_id': 26, 'iso3': 'BFA', 'country': 'Burkina Faso'},
            {'country_id': 27, 'iso3': 'BDI', 'country': 'Burundi'},
            {'country_id': 28, 'iso3': 'KHM', 'country': 'Cambodia'},
            {'country_id': 29, 'iso3': 'CMR', 'country': 'Cameroon'},
            {'country_id': 30, 'iso3': 'CAN', 'country': 'Canada'},
            {'country_id': 31, 'iso3': 'CPV', 'country': 'Cape Verde'},
            {'country_id': 32, 'iso3': 'CAF', 'country': 'Central African Republic'},
            {'country_id': 33, 'iso3': 'TCD', 'country': 'Chad'},
            {'country_id': 34, 'iso3': 'CHL', 'country': 'Chile'},
            {'country_id': 35, 'iso3': 'CHN', 'country': 'China'},
            {'country_id': 36, 'iso3': 'COL', 'country': 'Colombia'},
            {'country_id': 37, 'iso3': 'COM', 'country': 'Comoros'},
            {'country_id': 38, 'iso3': 'COG', 'country': 'Congo'},
            {'country_id': 39, 'iso3': 'COK', 'country': 'Cook Islands'},
            {'country_id': 40, 'iso3': 'CRI', 'country': 'Costa Rica'},
            {'country_id': 41, 'iso3': 'CIV', 'country': 'Côte d\'Ivoire'},
            {'country_id': 42, 'iso3': 'HRV', 'country': 'Croatia'},
            {'country_id': 43, 'iso3': 'CUB', 'country': 'Cuba'},
            {'country_id': 44, 'iso3': 'CYP', 'country': 'Cyprus'},
            {'country_id': 45, 'iso3': 'CZE', 'country': 'Czech Republic'},
            {'country_id': 46, 'iso3': 'COD', 'country': 'Democratic Republic of the Congo'},
            {'country_id': 47, 'iso3': 'DNK', 'country': 'Denmark'},
            {'country_id': 48, 'iso3': 'DJI', 'country': 'Djibouti'},
            {'country_id': 49, 'iso3': 'DMA', 'country': 'Dominica'},
            {'country_id': 50, 'iso3': 'DOM', 'country': 'Dominican Republic'},
            {'country_id': 51, 'iso3': 'ECU', 'country': 'Ecuador'},
            {'country_id': 52, 'iso3': 'EGY', 'country': 'Egypt'},
            {'country_id': 53, 'iso3': 'SLV', 'country': 'El Salvador'},
            {'country_id': 54, 'iso3': 'GNQ', 'country': 'Equatorial Guinea'},
            {'country_id': 55, 'iso3': 'ERI', 'country': 'Eritrea'},
            {'country_id': 56, 'iso3': 'EST', 'country': 'Estonia'},
            {'country_id': 57, 'iso3': 'ETH', 'country': 'Ethiopia'},
            {'country_id': 58, 'iso3': 'FLK', 'country': 'Falkland Islands'},
            {'country_id': 59, 'iso3': 'FRO', 'country': 'Faroe Islands'},
            {'country_id': 60, 'iso3': 'FJI', 'country': 'Fiji'},
            {'country_id': 61, 'iso3': 'FIN', 'country': 'Finland'},
            {'country_id': 62, 'iso3': 'FRA', 'country': 'France'},
            {'country_id': 63, 'iso3': 'GUF', 'country': 'French Guiana'},
            {'country_id': 64, 'iso3': 'PYF', 'country': 'French Polynesia'},
            {'country_id': 65, 'iso3': 'ATF', 'country': 'French Southern Territories'},
            {'country_id': 66, 'iso3': 'GAB', 'country': 'Gabon'},
            {'country_id': 67, 'iso3': 'GMB', 'country': 'Gambia'},
            {'country_id': 68, 'iso3': 'GEO', 'country': 'Georgia'},
            {'country_id': 69, 'iso3': 'DEU', 'country': 'Germany'},
            {'country_id': 70, 'iso3': 'GHA', 'country': 'Ghana'},
            {'country_id': 71, 'iso3': 'GIB', 'country': 'Gibraltar'},
            {'country_id': 72, 'iso3': 'GRC', 'country': 'Greece'},
            {'country_id': 73, 'iso3': 'GRL', 'country': 'Greenland'},
            {'country_id': 74, 'iso3': 'GRD', 'country': 'Grenada'},
            {'country_id': 75, 'iso3': 'GLP', 'country': 'Guadeloupe'},
            {'country_id': 76, 'iso3': 'GUM', 'country': 'Guam'},
            {'country_id': 77, 'iso3': 'GTM', 'country': 'Guatemala'},
            {'country_id': 78, 'iso3': 'GGY', 'country': 'Guernsey'},
            {'country_id': 79, 'iso3': 'GIN', 'country': 'Guinea'},
            {'country_id': 80, 'iso3': 'GNB', 'country': 'Guinea-Bissau'},
            {'country_id': 81, 'iso3': 'GUY', 'country': 'Guyana'},
            {'country_id': 82, 'iso3': 'HTI', 'country': 'Haiti'},
            {'country_id': 83, 'iso3': 'HMD', 'country': 'Heard Island and McDonald Islands'},
            {'country_id': 84, 'iso3': 'VAT', 'country': 'Holy See'},
            {'country_id': 85, 'iso3': 'HND', 'country': 'Honduras'},
            {'country_id': 86, 'iso3': 'HKG', 'country': 'Hong Kong'},
            {'country_id': 87, 'iso3': 'HUN', 'country': 'Hungary'},
            {'country_id': 88, 'iso3': 'ISL', 'country': 'Iceland'},
            {'country_id': 89, 'iso3': 'IND', 'country': 'India'},
            {'country_id': 90, 'iso3': 'IDN', 'country': 'Indonesia'},
            {'country_id': 91, 'iso3': 'IRN', 'country': 'Iran'},
            {'country_id': 92, 'iso3': 'IRQ', 'country': 'Iraq'},
            {'country_id': 93, 'iso3': 'IRL', 'country': 'Ireland'},
            {'country_id': 94, 'iso3': 'IMN', 'country': 'Isle of Man'},
            {'country_id': 95, 'iso3': 'ISR', 'country': 'Israel'},
            {'country_id': 96, 'iso3': 'ITA', 'country': 'Italy'},
            {'country_id': 97, 'iso3': 'JAM', 'country': 'Jamaica'},
            {'country_id': 98, 'iso3': 'JPN', 'country': 'Japan'},
            {'country_id': 99, 'iso3': 'JEY', 'country': 'Jersey'},
            {'country_id': 100, 'iso3': 'JOR', 'country': 'Jordan'},
            {'country_id': 101, 'iso3': 'KAZ', 'country': 'Kazakhstan'},
            {'country_id': 102, 'iso3': 'KEN', 'country': 'Kenya'},
            {'country_id': 103, 'iso3': 'KIR', 'country': 'Kiribati'},
            {'country_id': 104, 'iso3': 'PRK', 'country': 'North Korea'},
            {'country_id': 105, 'iso3': 'KOR', 'country': 'South Korea'},
            {'country_id': 106, 'iso3': 'KWT', 'country': 'Kuwait'},
            {'country_id': 107, 'iso3': 'KGZ', 'country': 'Kyrgyzstan'},
            {'country_id': 108, 'iso3': 'LAO', 'country': 'Laos'},
            {'country_id': 109, 'iso3': 'LVA', 'country': 'Latvia'},
            {'country_id': 110, 'iso3': 'LBN', 'country': 'Lebanon'},
            {'country_id': 111, 'iso3': 'LSO', 'country': 'Lesotho'},
            {'country_id': 112, 'iso3': 'LBR', 'country': 'Liberia'},
            {'country_id': 113, 'iso3': 'LBY', 'country': 'Libya'},
            {'country_id': 114, 'iso3': 'LIE', 'country': 'Liechtenstein'},
            {'country_id': 115, 'iso3': 'LTU', 'country': 'Lithuania'},
            {'country_id': 116, 'iso3': 'LUX', 'country': 'Luxembourg'},
            {'country_id': 117, 'iso3': 'MAC', 'country': 'Macao'},
            {'country_id': 118, 'iso3': 'MKD', 'country': 'Macedonia'},
            {'country_id': 119, 'iso3': 'MDG', 'country': 'Madagascar'},
            {'country_id': 120, 'iso3': 'MWI', 'country': 'Malawi'},
            {'country_id': 121, 'iso3': 'MYS', 'country': 'Malaysia'},
            {'country_id': 122, 'iso3': 'MDV', 'country': 'Maldives'},
            {'country_id': 123, 'iso3': 'MLI', 'country': 'Mali'},
            {'country_id': 124, 'iso3': 'MLT', 'country': 'Malta'},
            {'country_id': 125, 'iso3': 'MHL', 'country': 'Marshall Islands'},
            {'country_id': 126, 'iso3': 'MRT', 'country': 'Mauritania'},
            {'country_id': 127, 'iso3': 'MUS', 'country': 'Mauritius'},
            {'country_id': 128, 'iso3': 'MYT', 'country': 'Mayotte'},
            {'country_id': 129, 'iso3': 'MEX', 'country': 'Mexico'},
            {'country_id': 130, 'iso3': 'FSM', 'country': 'Micronesia'},
            {'country_id': 131, 'iso3': 'MDA', 'country': 'Moldova'},
            {'country_id': 132, 'iso3': 'MCO', 'country': 'Monaco'},
            {'country_id': 133, 'iso3': 'MNG', 'country': 'Mongolia'},
            {'country_id': 134, 'iso3': 'MNE', 'country': 'Montenegro'},
            {'country_id': 135, 'iso3': 'MSR', 'country': 'Montserrat'},
            {'country_id': 136, 'iso3': 'MAR', 'country': 'Morocco'},
            {'country_id': 137, 'iso3': 'MOZ', 'country': 'Mozambique'},
            {'country_id': 138, 'iso3': 'MMR', 'country': 'Myanmar'},
            {'country_id': 139, 'iso3': 'NAM', 'country': 'Namibia'},
            {'country_id': 140, 'iso3': 'NRU', 'country': 'Nauru'},
            {'country_id': 141, 'iso3': 'NPL', 'country': 'Nepal'},
            {'country_id': 142, 'iso3': 'NLD', 'country': 'Netherlands'},
            {'country_id': 143, 'iso3': 'NCL', 'country': 'New Caledonia'},
            {'country_id': 144, 'iso3': 'NZL', 'country': 'New Zealand'},
            {'country_id': 145, 'iso3': 'NIC', 'country': 'Nicaragua'},
            {'country_id': 146, 'iso3': 'NER', 'country': 'Niger'},
            {'country_id': 147, 'iso3': 'NGA', 'country': 'Nigeria'},
            {'country_id': 148, 'iso3': 'NIU', 'country': 'Niue'},
            {'country_id': 149, 'iso3': 'NFK', 'country': 'Norfolk Island'},
            {'country_id': 150, 'iso3': 'NOR', 'country': 'Norway'},
            {'country_id': 151, 'iso3': 'OMN', 'country': 'Oman'},
            {'country_id': 152, 'iso3': 'PAK', 'country': 'Pakistan'},
            {'country_id': 153, 'iso3': 'PLW', 'country': 'Palau'},
            {'country_id': 154, 'iso3': 'PAN', 'country': 'Panama'},
            {'country_id': 155, 'iso3': 'PNG', 'country': 'Papua New Guinea'},
            {'country_id': 156, 'iso3': 'PRY', 'country': 'Paraguay'},
            {'country_id': 157, 'iso3': 'PER', 'country': 'Peru'},
            {'country_id': 158, 'iso3': 'PHL', 'country': 'Philippines'},
            {'country_id': 159, 'iso3': 'PCN', 'country': 'Pitcairn Islands'},
            {'country_id': 160, 'iso3': 'POL', 'country': 'Poland'},
            {'country_id': 161, 'iso3': 'PRT', 'country': 'Portugal'},
            {'country_id': 162, 'iso3': 'PRI', 'country': 'Puerto Rico'},
            {'country_id': 163, 'iso3': 'QAT', 'country': 'Qatar'},
            {'country_id': 164, 'iso3': 'REU', 'country': 'Réunion'},
            {'country_id': 165, 'iso3': 'ROU', 'country': 'Romania'},
            {'country_id': 166, 'iso3': 'RUS', 'country': 'Russia'},
            {'country_id': 167, 'iso3': 'RWA', 'country': 'Rwanda'},
            {'country_id': 168, 'iso3': 'BLM', 'country': 'Saint Barthélemy'},
            {'country_id': 169, 'iso3': 'SHN', 'country': 'Saint Helena'},
            {'country_id': 170, 'iso3': 'KNA', 'country': 'Saint Kitts and Nevis'},
            {'country_id': 171, 'iso3': 'LCA', 'country': 'Saint Lucia'},
            {'country_id': 172, 'iso3': 'MAF', 'country': 'Saint Martin'},
            {'country_id': 173, 'iso3': 'SPM', 'country': 'Saint Pierre and Miquelon'},
            {'country_id': 174, 'iso3': 'VCT', 'country': 'Saint Vincent and the Grenadines'},
            {'country_id': 175, 'iso3': 'WSM', 'country': 'Samoa'},
            {'country_id': 176, 'iso3': 'SMR', 'country': 'San Marino'},
            {'country_id': 177, 'iso3': 'STP', 'country': 'São Tomé and Príncipe'},
            {'country_id': 178, 'iso3': 'SAU', 'country': 'Saudi Arabia'},
            {'country_id': 179, 'iso3': 'SEN', 'country': 'Senegal'},
            {'country_id': 180, 'iso3': 'SRB', 'country': 'Serbia'},
            {'country_id': 181, 'iso3': 'SYC', 'country': 'Seychelles'},
            {'country_id': 182, 'iso3': 'SLE', 'country': 'Sierra Leone'},
            {'country_id': 183, 'iso3': 'SGP', 'country': 'Singapore'},
            {'country_id': 184, 'iso3': 'SXM', 'country': 'Sint Maarten'},
            {'country_id': 185, 'iso3': 'SVK', 'country': 'Slovakia'},
            {'country_id': 186, 'iso3': 'SVN', 'country': 'Slovenia'},
            {'country_id': 187, 'iso3': 'SLB', 'country': 'Solomon Islands'},
            {'country_id': 188, 'iso3': 'SOM', 'country': 'Somalia'},
            {'country_id': 189, 'iso3': 'ZAF', 'country': 'South Africa'},
            {'country_id': 190, 'iso3': 'SSD', 'country': 'South Sudan'},
            {'country_id': 191, 'iso3': 'ESP', 'country': 'Spain'},
            {'country_id': 192, 'iso3': 'LKA', 'country': 'Sri Lanka'},
            {'country_id': 193, 'iso3': 'SDN', 'country': 'Sudan'},
            {'country_id': 194, 'iso3': 'SUR', 'country': 'Suriname'},
            {'country_id': 195, 'iso3': 'SJM', 'country': 'Svalbard and Jan Mayen'},
            {'country_id': 196, 'iso3': 'SWE', 'country': 'Sweden'},
            {'country_id': 197, 'iso3': 'CHE', 'country': 'Switzerland'},
            {'country_id': 198, 'iso3': 'SYR', 'country': 'Syria'},
            {'country_id': 199, 'iso3': 'TWN', 'country': 'Taiwan'},
            {'country_id': 200, 'iso3': 'TJK', 'country': 'Tajikistan'},
            {'country_id': 201, 'iso3': 'TZA', 'country': 'Tanzania'},
            {'country_id': 202, 'iso3': 'THA', 'country': 'Thailand'},
            {'country_id': 203, 'iso3': 'TLS', 'country': 'Timor-Leste'},
            {'country_id': 204, 'iso3': 'TGO', 'country': 'Togo'},
            {'country_id': 205, 'iso3': 'TKL', 'country': 'Tokelau'},
            {'country_id': 206, 'iso3': 'TON', 'country': 'Tonga'},
            {'country_id': 207, 'iso3': 'TTO', 'country': 'Trinidad and Tobago'},
            {'country_id': 208, 'iso3': 'TUN', 'country': 'Tunisia'},
            {'country_id': 209, 'iso3': 'TUR', 'country': 'Turkey'},
            {'country_id': 210, 'iso3': 'TKM', 'country': 'Turkmenistan'},
            {'country_id': 211, 'iso3': 'TCA', 'country': 'Turks and Caicos Islands'},
            {'country_id': 212, 'iso3': 'TUV', 'country': 'Tuvalu'},
            {'country_id': 213, 'iso3': 'UGA', 'country': 'Uganda'},
            {'country_id': 214, 'iso3': 'UKR', 'country': 'Ukraine'},
            {'country_id': 215, 'iso3': 'ARE', 'country': 'United Arab Emirates'},
            {'country_id': 216, 'iso3': 'GBR', 'country': 'United Kingdom'},
            {'country_id': 217, 'iso3': 'UMI', 'country': 'United States Minor Outlying Islands'},
            {'country_id': 218, 'iso3': 'URY', 'country': 'Uruguay'},
            {'country_id': 219, 'iso3': 'UZB', 'country': 'Uzbekistan'},
            {'country_id': 220, 'iso3': 'VUT', 'country': 'Vanuatu'},
            {'country_id': 221, 'iso3': 'VEN', 'country': 'Venezuela'},
            {'country_id': 222, 'iso3': 'VNM', 'country': 'Vietnam'},
            {'country_id': 223, 'iso3': 'VGB', 'country': 'Virgin Islands (British)'},
            {'country_id': 224, 'iso3': 'VIR', 'country': 'Virgin Islands (U.S.)'},
            {'country_id': 225, 'iso3': 'WLF', 'country': 'Wallis and Futuna'},
            {'country_id': 226, 'iso3': 'ESH', 'country': 'Western Sahara'},
            {'country_id': 227, 'iso3': 'YEM', 'country': 'Yemen'},
            {'country_id': 228, 'iso3': 'ZMB', 'country': 'Zambia'},
            {'country_id': 229, 'iso3': 'ZWE', 'country': 'Zimbabwe'}
        ]
        countries_df = pd.DataFrame(fallback_countries)
    
    return countries_df

def load_raw_tariff_data(country_code: str) -> pd.DataFrame:
    """Load raw tariff data for a specific country."""
    base_dir = Path(__file__).resolve().parents[1] / 'data' / 'processed'
    file_path = base_dir / f"tariff_data_{country_code}_2025_2025.csv"

    print(f"Loading {country_code} tariff data from {file_path}")
    
    try:
        df = pd.read_csv(file_path)
        print(f"Loaded {len(df)} rows for {country_code}")
        return df
    except FileNotFoundError:
        print(f"Warning: Tariff data file not found for {country_code}: {file_path}")
        print("Creating empty DataFrame with required columns...")
        
        # Create empty DataFrame with required columns
        required_columns = [
            'hts8', 'mfn_rate_type_code', 'mfn_ad_val_rate', 'mfn_specific_rate', 'mfn_other_rate',
            'australia_rate_type_code', 'australia_ad_val_rate', 'australia_specific_rate', 'australia_other_rate',
            'bahrain_rate_type_code', 'bahrain_ad_val_rate', 'bahrain_specific_rate', 'bahrain_other_rate',
            'chile_rate_type_code', 'chile_ad_val_rate', 'chile_specific_rate', 'chile_other_rate',
            'colombia_rate_type_code', 'colombia_ad_val_rate', 'colombia_specific_rate', 'colombia_other_rate',
            'israel_fta_indicator', 'japan_rate_type_code', 'japan_ad_val_rate', 'japan_specific_rate', 'japan_other_rate',
            'jordan_rate_type_code', 'jordan_ad_val_rate', 'jordan_specific_rate', 'jordan_other_rate',
            'korea_rate_type_code', 'korea_ad_val_rate', 'korea_specific_rate', 'korea_other_rate',
            'morocco_rate_type_code', 'morocco_ad_val_rate', 'morocco_specific_rate', 'morocco_other_rate',
            'oman_rate_type_code', 'oman_ad_val_rate', 'oman_specific_rate', 'oman_other_rate',
            'panama_rate_type_code', 'panama_ad_val_rate', 'panama_specific_rate', 'panama_other_rate',
            'peru_rate_type_code', 'peru_ad_val_rate', 'peru_specific_rate', 'peru_other_rate',
            'singapore_rate_type_code', 'singapore_ad_val_rate', 'singapore_specific_rate', 'singapore_other_rate'
        ]
        
        return pd.DataFrame(columns=required_columns)

def process_hts_codes_dataframe(raw_tariff_df: pd.DataFrame, country_id: int, iso3: str) -> pd.DataFrame:
    """Process HTS codes for a single importer."""
    return process_hts_codes(raw_tariff_df, importer_ids=[country_id], importer_iso3=[iso3])

def process_agreement_types_dataframe(importing_country_code: str) -> pd.DataFrame:
    """Process agreement types DataFrame using REAL data from CSV files."""
    print(f"Processing agreement types DataFrame for {importing_country_code} from REAL data...")
    
    processor = AgreementProcessor(importing_country_code)
    agreement_types_df = processor.create_agreement_types_df()
    
    print(f"Created agreement types DataFrame with {len(agreement_types_df)} REAL agreement types")
    return agreement_types_df

def process_country_agreement_pairs_dataframe(countries_df: pd.DataFrame, importing_country_code: str, import_country_id: int) -> pd.DataFrame:
    """Process country agreement pairs DataFrame using REAL data."""
    print(f"Processing country agreement pairs for {importing_country_code} (ID: {import_country_id}) using REAL data...")
    
    processor = CountryAgreementProcessor(importing_country_code)
    country_agreement_pairs_df = processor.create_country_agreement_pairs_df(countries_df, import_country_id)
    
    print(f"Created country agreement pairs DataFrame with {len(country_agreement_pairs_df)} REAL pairs")
    return country_agreement_pairs_df

def process_tariff_measures_dataframe(raw_tariff_df: pd.DataFrame,
                                    hts_codes_df: pd.DataFrame,
                                    agreement_types_df: pd.DataFrame,
                                    country_agreement_pairs_df: pd.DataFrame,
                                    import_country_id: int) -> pd.DataFrame:
    """Process tariff measures DataFrame using ETL transformer with HTS code mapping."""
    print(f"Processing tariff measures for country ID {import_country_id}...")
    
    processor = TariffProcessor()
    tariff_measures_df = processor.process_tariff_measures(
        raw_tariff_df, hts_codes_df, agreement_types_df, country_agreement_pairs_df, import_country_id, 2025
    )
    
    # Map tariff measures HTS code IDs to match the renumbered HTS codes
    print(f"Mapping tariff measures HTS code IDs to match renumbered HTS codes...")
    
    # Create mapping from old HTS code ID to new HTS code ID
    # The old IDs were 1-12941 with gaps, new IDs are 1-12917 sequential
    old_hts_ids = sorted(hts_codes_df['hts_code_id'].unique())
    new_hts_ids = range(1, len(old_hts_ids) + 1)
    
    # Create mapping dictionary
    hts_id_mapping = dict(zip(old_hts_ids, new_hts_ids))
    print(f"Created mapping for {len(hts_id_mapping)} HTS code IDs")
    
    # Update tariff measures HTS code IDs
    tariff_measures_df['hts_code_id'] = tariff_measures_df['hts_code_id'].map(hts_id_mapping)
    
    # Check for any unmapped HTS codes
    unmapped = tariff_measures_df[tariff_measures_df['hts_code_id'].isna()]
    if not unmapped.empty:
        print(f"Removing {len(unmapped)} tariff measures with unmapped HTS codes")
        # Remove unmapped tariff measures
        tariff_measures_df = tariff_measures_df.dropna(subset=['hts_code_id'])
    
    print(f"Created tariff measures DataFrame with {len(tariff_measures_df)} measures")
    print(f"Final HTS code IDs range: {tariff_measures_df['hts_code_id'].min()} to {tariff_measures_df['hts_code_id'].max()}")
    return tariff_measures_df

def save_dataframes_to_csv(countries_df: pd.DataFrame,
                            country_data: Dict[str, Dict[str, pd.DataFrame]],
                            shared_hts_frames: List[pd.DataFrame],
                            output_dir: Optional[Path] = None):
    """Save DataFrames to CSV files."""
    if output_dir is None:
        output_dir = Path(__file__).resolve().parents[1] / 'data' / 'dataframes'

    output_dir.mkdir(parents=True, exist_ok=True)

    countries_dir = output_dir / 'countries'
    countries_dir.mkdir(parents=True, exist_ok=True)
    
    shared_dir = output_dir / 'shared'
    shared_dir.mkdir(parents=True, exist_ok=True)
    countries_df.to_csv(shared_dir / 'countries.csv', index=False)
    print(f"📁 Saved shared countries to: {shared_dir / 'countries.csv'}")
    
    if shared_hts_frames:
        combined_hts = pd.concat(shared_hts_frames, ignore_index=True)
        combined_hts['hts_code_id'] = range(1, len(combined_hts) + 1)
        combined_hts.to_csv(shared_dir / 'hts_codes.csv', index=False)
        print(f"📁 Saved shared HTS codes (aggregated) to: {shared_dir / 'hts_codes.csv'}")

    for country_code, data in country_data.items():
        country_dir = countries_dir / country_code.lower()
        country_dir.mkdir(parents=True, exist_ok=True)
        
        if 'agreement_types_df' in data:
            data['agreement_types_df'].to_csv(country_dir / "agreement_types.csv", index=False)
        if 'country_agreement_pairs_df' in data:
            data['country_agreement_pairs_df'].to_csv(country_dir / "country_agreement_pairs.csv", index=False)
        if 'tariff_measures_df' in data:
            data['tariff_measures_df'].to_csv(country_dir / "tariff_measures.csv", index=False)
        if 'hts_codes_df' in data:
            data['hts_codes_df'].to_csv(country_dir / "hts_codes.csv", index=False)
        
        print(f"📁 Saved {country_code} data to: {country_dir}")
    
    print(f"✅ Saved all DataFrames to hierarchical structure in {output_dir}/")

def main():
    """Main conversion function."""
    parser = argparse.ArgumentParser(description='Convert raw tariff data into clean pandas DataFrames')
    parser.add_argument('--countries', 
                       default='USA,CHN', 
                       help='Comma-separated list of country codes (default: USA,CHN)')
    parser.add_argument('--country-ids',
                       help='Comma-separated list of country IDs (overrides country codes)')
    
    args = parser.parse_args()
    
    # Parse countries
    if args.country_ids:
        # Use provided country IDs
        country_ids = [int(x.strip()) for x in args.country_ids.split(',')]
        country_codes = [code for code, cid in COUNTRY_ID_MAPPING.items() if cid in country_ids]
        if len(country_codes) != len(country_ids):
            print(f"Warning: Some country IDs not found in mapping: {country_ids}")
    else:
        # Use country codes
        country_codes = [x.strip().upper() for x in args.countries.split(',')]
        country_ids = [get_country_id(code) for code in country_codes]
    
    print(f"ETL DataFrame Conversion - Countries: {', '.join(country_codes)}")
    print(f"Country IDs: {country_ids}")
    print("Converting raw tariff data into clean pandas DataFrames for backend seeding")
    
    try:
        # 1. Create countries DataFrame
        countries_df = create_countries_dataframe()
        
        # 2. Process each country (each country has its own agreement types)
        country_data = {}
        shared_hts_frames = []
        
        for country_code, country_id in zip(country_codes, country_ids):
            print(f"\n--- Processing {country_code} (ID: {country_id}) ---")
            
            # Load raw tariff data
            raw_tariff_df = load_raw_tariff_data(country_code)
            
            # Process HTS codes
            hts_codes_df = process_hts_codes_dataframe(raw_tariff_df, country_id, country_code)
            shared_hts_frames.append(hts_codes_df[['hts_code_id', 'hts8', 'brief_description', 'country_code', 'import_country_id', 'quantity_1_code', 'quantity_2_code']].copy())
            
            # Process agreement types (specific to this importing country)
            agreement_types_df = process_agreement_types_dataframe(country_code)
            
            # Process country agreement pairs
            country_agreement_pairs_df = process_country_agreement_pairs_dataframe(countries_df, country_code, country_id)
            
            # Process tariff measures
            tariff_measures_df = process_tariff_measures_dataframe(
                raw_tariff_df, hts_codes_df, agreement_types_df, country_agreement_pairs_df, country_id
            )
            
            # Store country data
            country_data[country_code] = {
                'agreement_types_df': agreement_types_df,
                'hts_codes_df': hts_codes_df,
                'country_agreement_pairs_df': country_agreement_pairs_df,
                'tariff_measures_df': tariff_measures_df
            }
        
        # 4. Save all DataFrames to CSV files
        save_dataframes_to_csv(countries_df, country_data, shared_hts_frames)
        
        print("\nDataFrame conversion completed successfully!")
        print("Clean DataFrames saved to data/dataframes/ directory")
        print("Ready for backend database seeding!")
        
    except Exception as e:
        print(f"Error during conversion: {e}")
        logger.error(f"Conversion failed: {e}", exc_info=True)
        raise

if __name__ == "__main__":
    main()

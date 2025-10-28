# Preseed importer configuration for the ETL pipeline
# These are the importer ISO3 codes that should be fully materialised
# by default during ETL runs. Update this list if storage limits change.

PRESEED_IMPORTERS = [
    "USA",  # United States
    "CHN",  # China
    "DEU",  # Germany
    "SGP",  # Singapore
    "GBR",  # United Kingdom
    "FRA",  # France
    "JPN",  # Japan
    "IND",  # India
]

# Mapping from importer ISO3 codes to country_id values in the database.
# When expanding PRESEED_IMPORTERS, add the corresponding country ID here.
PRESEED_IMPORTER_ID_MAP = {
    "USA": 237,
    "CHN": 46,
    "DEU": 84,
    "SGP": 201,
    "GBR": 235,
    "FRA": 77,
    "JPN": 113,
    "IND": 104,
}

PRESEED_IMPORTER_CODE_MAP = {
    code: code for code in PRESEED_IMPORTERS
}

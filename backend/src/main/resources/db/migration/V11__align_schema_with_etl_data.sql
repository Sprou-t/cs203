-- V11: Align backend schema with ETL data structure
-- This migration updates the database schema to match the ETL pipeline output

-- Update countries table to match ETL structure
ALTER TABLE countries 
ADD COLUMN IF NOT EXISTS iso3 VARCHAR(3),
ADD COLUMN IF NOT EXISTS country VARCHAR(255);

-- Update hts_codes table to match ETL structure  
ALTER TABLE hts_codes
ADD COLUMN IF NOT EXISTS hts8 BIGINT,
ADD COLUMN IF NOT EXISTS import_country_id BIGINT;

-- Update tariff_measures table to match ETL structure
ALTER TABLE tariff_measures
ADD COLUMN IF NOT EXISTS import_country_id BIGINT,
ADD COLUMN IF NOT EXISTS year INTEGER;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_countries_iso3 ON countries(iso3);
CREATE INDEX IF NOT EXISTS idx_hts_codes_hts8 ON hts_codes(hts8);
CREATE INDEX IF NOT EXISTS idx_hts_codes_import_country ON hts_codes(import_country_id);
CREATE INDEX IF NOT EXISTS idx_tariff_measures_import_country ON tariff_measures(import_country_id);
CREATE INDEX IF NOT EXISTS idx_tariff_measures_year ON tariff_measures(year);

-- Add foreign key constraints
ALTER TABLE hts_codes 
ADD CONSTRAINT IF NOT EXISTS fk_hts_codes_import_country 
FOREIGN KEY (import_country_id) REFERENCES countries(country_id);

ALTER TABLE tariff_measures 
ADD CONSTRAINT IF NOT EXISTS fk_tariff_measures_import_country 
FOREIGN KEY (import_country_id) REFERENCES countries(country_id);

-- Update existing data to set default values
UPDATE countries SET iso3 = 'USA' WHERE country_code = 'USA';
UPDATE countries SET iso3 = 'CHN' WHERE country_code = 'CHN';

-- Set default values for new columns
UPDATE hts_codes SET import_country_id = 237 WHERE country_code = 'USA';
UPDATE hts_codes SET import_country_id = 45 WHERE country_code = 'CHN';

UPDATE tariff_measures SET import_country_id = 237 WHERE EXISTS (
    SELECT 1 FROM hts_codes hc WHERE hc.hts_code_id = tariff_measures.hts_code_id AND hc.country_code = 'USA'
);
UPDATE tariff_measures SET import_country_id = 45 WHERE EXISTS (
    SELECT 1 FROM hts_codes hc WHERE hc.hts_code_id = tariff_measures.hts_code_id AND hc.country_code = 'CHN'
);

-- Set default year to 2025
UPDATE tariff_measures SET year = 2025 WHERE year IS NULL;

-- Make new columns NOT NULL where appropriate
ALTER TABLE countries ALTER COLUMN iso3 SET NOT NULL;
ALTER TABLE hts_codes ALTER COLUMN import_country_id SET NOT NULL;
ALTER TABLE tariff_measures ALTER COLUMN import_country_id SET NOT NULL;
ALTER TABLE tariff_measures ALTER COLUMN year SET NOT NULL;


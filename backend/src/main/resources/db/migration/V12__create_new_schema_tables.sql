-- V12: Create new schema tables for ETL pipeline
-- This migration creates the new agreement_types and country_agreements tables

-- Create agreement_types table
CREATE TABLE IF NOT EXISTS agreement_types (
    agreement_type_id BIGINT PRIMARY KEY,
    agreement_type VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Create country_agreements table (renamed from country_agreement_pairs)
CREATE TABLE IF NOT EXISTS country_agreements (
    country_agreement_id BIGINT PRIMARY KEY,
    import_country_id BIGINT NOT NULL,
    export_country_id BIGINT NOT NULL,
    agreement_type_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    FOREIGN KEY (import_country_id) REFERENCES countries(country_id),
    FOREIGN KEY (export_country_id) REFERENCES countries(country_id),
    FOREIGN KEY (agreement_type_id) REFERENCES agreement_types(agreement_type_id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_agreement_types_type ON agreement_types(agreement_type);
CREATE INDEX IF NOT EXISTS idx_country_agreements_import ON country_agreements(import_country_id);
CREATE INDEX IF NOT EXISTS idx_country_agreements_export ON country_agreements(export_country_id);
CREATE INDEX IF NOT EXISTS idx_country_agreements_agreement_type ON country_agreements(agreement_type_id);

-- Update tariff_measures table to use agreement_type_id instead of agreement_id
ALTER TABLE tariff_measures 
ADD COLUMN IF NOT EXISTS agreement_type_id BIGINT;

-- Add foreign key constraint for tariff_measures
ALTER TABLE tariff_measures 
ADD CONSTRAINT IF NOT EXISTS fk_tariff_measures_agreement_type 
FOREIGN KEY (agreement_type_id) REFERENCES agreement_types(agreement_type_id);

-- Create index for tariff_measures agreement_type_id
CREATE INDEX IF NOT EXISTS idx_tariff_measures_agreement_type ON tariff_measures(agreement_type_id);

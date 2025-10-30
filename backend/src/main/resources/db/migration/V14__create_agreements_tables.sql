-- V14: Create new schema tables for ETL pipeline
-- This migration creates agreement_types, country_agreements tables
-- and restores agreement_id to tariff_measures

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

-- Restore agreement_id column to tariff_measures table
-- Add agreement_id column as nullable first (backward compatible)
ALTER TABLE tariff_measures
ADD COLUMN IF NOT EXISTS agreement_id BIGINT;

-- Add foreign key constraint
ALTER TABLE tariff_measures
ADD CONSTRAINT fk_tariff_measures_agreement
FOREIGN KEY (agreement_id) REFERENCES agreements(agreement_id) ON DELETE RESTRICT;

-- Recreate the index (in case it was dropped)
CREATE INDEX IF NOT EXISTS idx_tm_agreement ON tariff_measures(agreement_id);

-- Consolidated migration combining coordinates table, temporal columns, audit columns, and status
-- This replaces the original V5, V6, V7 migrations

-- Create coordinates table for storing country coordinates (from V4)
CREATE TABLE coordinates (
    id BIGSERIAL PRIMARY KEY,
    country_id BIGINT NOT NULL REFERENCES countries(country_id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    CONSTRAINT uq_country_id UNIQUE (country_id)
);

-- Create an index on the country_id column for faster lookups
CREATE INDEX idx_coordinates_country_id ON coordinates (country_id);

-- Add temporal, audit, and status columns to all tariff entities
-- Add audit, temporal, and status columns to agreements table
ALTER TABLE agreements
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'active',
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN created_by VARCHAR(100),
ADD COLUMN updated_by VARCHAR(100),
ADD COLUMN effective_from TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN effective_to TIMESTAMP;

-- Add audit and temporal columns to tariff_measures table
-- Remove status column as it's redundant (Agreement provides status)
ALTER TABLE tariff_measures
DROP COLUMN IF EXISTS status,
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN created_by VARCHAR(100),
ADD COLUMN updated_by VARCHAR(100),
ADD COLUMN effective_from TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN effective_to TIMESTAMP;

-- Add audit and temporal columns to hts_codes table
ALTER TABLE hts_codes
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN created_by VARCHAR(100),
ADD COLUMN updated_by VARCHAR(100),
ADD COLUMN effective_from TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN effective_to TIMESTAMP;

-- Add audit and temporal columns to hs_codes table
ALTER TABLE hs_codes
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN created_by VARCHAR(100),
ADD COLUMN updated_by VARCHAR(100),
ADD COLUMN effective_from TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN effective_to TIMESTAMP;

-- Create indexes for temporal queries (performance optimization)
CREATE INDEX idx_agreements_temporal ON agreements(effective_from, effective_to);
CREATE INDEX idx_tariff_measures_temporal ON tariff_measures(effective_from, effective_to);
CREATE INDEX idx_hts_codes_temporal ON hts_codes(effective_from, effective_to);
CREATE INDEX idx_hs_codes_temporal ON hs_codes(effective_from, effective_to);

-- Create indexes for audit queries
CREATE INDEX idx_agreements_audit ON agreements(created_at, created_by);
CREATE INDEX idx_tariff_measures_audit ON tariff_measures(created_at, created_by);
CREATE INDEX idx_hts_codes_audit ON hts_codes(created_at, created_by);
CREATE INDEX idx_hs_codes_audit ON hs_codes(created_at, created_by);
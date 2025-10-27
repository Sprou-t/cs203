-- V11: Add special tariff columns to tariff_measures

ALTER TABLE tariff_measures
    ADD COLUMN IF NOT EXISTS section_301_rate    NUMERIC(12,6),
    ADD COLUMN IF NOT EXISTS section_232_rate    NUMERIC(12,6),
    ADD COLUMN IF NOT EXISTS safeguard_rate      NUMERIC(12,6),
    ADD COLUMN IF NOT EXISTS antidumping_rate    NUMERIC(12,6),
    ADD COLUMN IF NOT EXISTS countervailing_rate NUMERIC(12,6);



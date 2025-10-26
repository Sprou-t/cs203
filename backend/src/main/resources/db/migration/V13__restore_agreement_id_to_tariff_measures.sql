-- Restore agreement_id column to tariff_measures table
-- This is a compensating migration to fix schema mismatch

-- Add agreement_id column as nullable first (backward compatible)
ALTER TABLE tariff_measures 
ADD COLUMN IF NOT EXISTS agreement_id BIGINT;

-- Add foreign key constraint
ALTER TABLE tariff_measures
ADD CONSTRAINT fk_tariff_measures_agreement 
FOREIGN KEY (agreement_id) REFERENCES agreements(agreement_id) ON DELETE RESTRICT;

-- Recreate the index (in case it was dropped)
CREATE INDEX IF NOT EXISTS idx_tm_agreement ON tariff_measures(agreement_id);

-- If you have existing tariff_measures data without agreement_id,
-- you'll need to populate it. For now, we leave it nullable.
-- Later, you can add a migration to make it NOT NULL after data is populated.

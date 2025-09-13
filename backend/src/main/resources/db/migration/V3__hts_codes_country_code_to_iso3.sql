-- V3: Change hts_codes.country_code from BIGINT(country_id) -> VARCHAR(3)(iso3)

-- Drop dependent constraints/indexes if present
DO $$
BEGIN
    -- Drop unique constraint on (hts_code, country_code) if it exists
    IF EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_name = 'hts_codes'
          AND constraint_name = 'uq_hts_country'
    ) THEN
        ALTER TABLE hts_codes DROP CONSTRAINT uq_hts_country;
    END IF;
END $$;

-- Drop index on country_code if it exists
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_indexes 
        WHERE schemaname = 'public' AND indexname = 'idx_hts_country'
    ) THEN
        DROP INDEX idx_hts_country;
    END IF;
END $$;

-- Drop FK on country_code if present (name may be auto-generated)
DO $$
DECLARE
    fk_name text;
BEGIN
    SELECT tc.constraint_name INTO fk_name
    FROM information_schema.table_constraints tc
    JOIN information_schema.key_column_usage kcu
      ON tc.constraint_name = kcu.constraint_name
     AND tc.table_schema = kcu.table_schema
    WHERE tc.table_name = 'hts_codes'
      AND tc.constraint_type = 'FOREIGN KEY'
      AND kcu.column_name = 'country_code'
    LIMIT 1;

    IF fk_name IS NOT NULL THEN
        EXECUTE 'ALTER TABLE hts_codes DROP CONSTRAINT ' || quote_ident(fk_name);
    END IF;
END $$;

-- Add a new varchar(3) column, backfill from countries using old bigint values
ALTER TABLE hts_codes ADD COLUMN IF NOT EXISTS country_code_varchar VARCHAR(3);

UPDATE hts_codes h
SET country_code_varchar = c.iso3
FROM countries c
WHERE c.country_id = h.country_code
  AND (h.country_code_varchar IS NULL OR h.country_code_varchar <> c.iso3);

-- Ensure no nulls
UPDATE hts_codes SET country_code_varchar = 'UNK' WHERE country_code_varchar IS NULL;

-- Drop old bigint column and rename
ALTER TABLE hts_codes DROP COLUMN IF EXISTS country_code;
ALTER TABLE hts_codes RENAME COLUMN country_code_varchar TO country_code;
ALTER TABLE hts_codes ALTER COLUMN country_code SET NOT NULL;

-- Recreate index and unique constraint
CREATE INDEX IF NOT EXISTS idx_hts_country ON hts_codes(country_code);
ALTER TABLE hts_codes ADD CONSTRAINT uq_hts_country UNIQUE (hts_code, country_code);

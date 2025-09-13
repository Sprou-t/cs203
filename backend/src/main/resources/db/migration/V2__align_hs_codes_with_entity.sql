-- V2: Align hs_codes table with JPA entity app.features.tariffs.entities.HsCode

-- Rename primary key column from hs_code_id -> id (keeps PK and sequence)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'hs_codes' AND column_name = 'hs_code_id'
    ) THEN
        ALTER TABLE hs_codes RENAME COLUMN hs_code_id TO id;
    END IF;
END $$;

-- Rename code_value -> hs_code
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'hs_codes' AND column_name = 'code_value'
    ) THEN
        ALTER TABLE hs_codes RENAME COLUMN code_value TO hs_code;
    END IF;
END $$;

-- Enforce NOT NULLs expected by the entity
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'hs_codes' AND column_name = 'hs_code'
    ) THEN
        ALTER TABLE hs_codes ALTER COLUMN hs_code SET NOT NULL;
    END IF;
    -- Backfill null descriptions to empty string before enforcing NOT NULL
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'hs_codes' AND column_name = 'description'
    ) THEN
        UPDATE hs_codes SET description = '' WHERE description IS NULL;
        ALTER TABLE hs_codes ALTER COLUMN description SET NOT NULL;
    END IF;
END $$;

-- Ensure a unique constraint on hs_code
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints tc
        WHERE tc.table_name = 'hs_codes'
          AND tc.constraint_type = 'UNIQUE'
    ) THEN
        ALTER TABLE hs_codes ADD CONSTRAINT uq_hs_code UNIQUE (hs_code);
    END IF;
END $$;

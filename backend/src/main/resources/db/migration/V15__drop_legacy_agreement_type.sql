TRUNCATE TABLE tariff_measures;

ALTER TABLE tariff_measures
    DROP CONSTRAINT IF EXISTS fk_tariff_measures_agreement_type;

DROP INDEX IF EXISTS idx_tm_agreement_type;

ALTER TABLE tariff_measures
    DROP COLUMN IF EXISTS agreement_type_id;

ALTER TABLE tariff_measures
    ALTER COLUMN agreement_id SET NOT NULL;

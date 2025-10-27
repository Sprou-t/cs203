-- V5: Introduce customs fee reference tables

CREATE TABLE IF NOT EXISTS customs_fee_types (
    fee_type_id BIGSERIAL PRIMARY KEY,
    fee_code    VARCHAR(20)  NOT NULL UNIQUE,
    fee_name    VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS customs_fee_rates (
    fee_rate_id    BIGSERIAL PRIMARY KEY,
    fee_type_id    BIGINT      NOT NULL REFERENCES customs_fee_types(fee_type_id) ON DELETE RESTRICT,
    effective_from DATE        NOT NULL,
    effective_to   DATE,
    rate_value     NUMERIC(12,6) NOT NULL,
    min_amount     NUMERIC(12,2),
    max_amount     NUMERIC(12,2),
    flat_amount    NUMERIC(12,2),
    is_percentage  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP
);

-- Ensure uniqueness of rate windows per fee type
ALTER TABLE customs_fee_rates
    ADD CONSTRAINT IF NOT EXISTS uq_fee_type_date_range
        UNIQUE (fee_type_id, effective_from);

CREATE INDEX IF NOT EXISTS idx_fee_rates_type_dates
    ON customs_fee_rates(fee_type_id, effective_from, effective_to);



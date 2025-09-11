-- V1: Initial schema (fresh database)

-- =====================
-- Core reference tables
-- =====================

-- Countries
CREATE TABLE IF NOT EXISTS countries (
    country_id       BIGSERIAL PRIMARY KEY,
    iso3             VARCHAR(3)  NOT NULL UNIQUE,
    country          VARCHAR(120) NOT NULL
);

-- HS Codes (generic)
CREATE TABLE IF NOT EXISTS hs_codes (
    hs_code_id   BIGSERIAL PRIMARY KEY,
    code_value   VARCHAR(20) NOT NULL UNIQUE,
    description  TEXT
);

-- HTS Codes (country-specific)
CREATE TABLE IF NOT EXISTS hts_codes (
    hts_code_id        BIGSERIAL PRIMARY KEY,
    hts_code           VARCHAR(20) NOT NULL,
    brief_description  TEXT,
    country_code       BIGINT      NOT NULL REFERENCES countries(country_id) ON DELETE RESTRICT,
    quantity_1_code    VARCHAR(10),
    quantity_2_code    VARCHAR(10),
    CONSTRAINT uq_hts_country UNIQUE (hts_code, country_code)
);

CREATE INDEX IF NOT EXISTS idx_hts_country ON hts_codes(country_code);

-- Trade Agreements
CREATE TABLE IF NOT EXISTS agreements (
    agreement_id       BIGSERIAL PRIMARY KEY,
    agreement          VARCHAR(255) NOT NULL,
    import_country_id  BIGINT       NOT NULL REFERENCES countries(country_id) ON DELETE RESTRICT,
    export_country_id  BIGINT       NOT NULL REFERENCES countries(country_id) ON DELETE RESTRICT,
    CONSTRAINT uq_agreement_countries UNIQUE (agreement, import_country_id, export_country_id)
);

-- Tariff Measures
CREATE TABLE IF NOT EXISTS tariff_measures (
    measure_id     BIGSERIAL PRIMARY KEY,
    hts_code_id    BIGINT NOT NULL REFERENCES hts_codes(hts_code_id) ON DELETE RESTRICT,
    agreement_id   BIGINT NOT NULL REFERENCES agreements(agreement_id) ON DELETE RESTRICT,
    rate_type_code VARCHAR(10) NOT NULL,
    ad_val_rate    NUMERIC(12,6),
    specific_rate  NUMERIC(18,6),
    other_rate     NUMERIC(18,6)
);

CREATE INDEX IF NOT EXISTS idx_tm_hts       ON tariff_measures(hts_code_id);
CREATE INDEX IF NOT EXISTS idx_tm_agreement ON tariff_measures(agreement_id);

-- =====================
-- Application tables
-- =====================

-- Users
CREATE TABLE IF NOT EXISTS users (
    id        BIGSERIAL PRIMARY KEY,
    username  VARCHAR(255) NOT NULL UNIQUE,
    email     VARCHAR(255) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(50)  NOT NULL DEFAULT 'USER'
);

-- Todos
CREATE TABLE IF NOT EXISTS todos (
    id             BIGSERIAL PRIMARY KEY,
    title          VARCHAR(255) NOT NULL,
    description    TEXT,
    completed      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP NOT NULL,
    updated_at     TIMESTAMP,
    clerk_user_id  VARCHAR(255) NOT NULL
);

-- Exchange Rates (currency feature)
CREATE TABLE IF NOT EXISTS exchange_rates (
    id               BIGSERIAL PRIMARY KEY,
    base_currency    VARCHAR(3)  NOT NULL,
    counter_currency VARCHAR(3)  NOT NULL,
    rate             NUMERIC(19,6) NOT NULL,
    date_effective   DATE NOT NULL,
    source           VARCHAR(50) NOT NULL,
    created_at       TIMESTAMP NOT NULL,
    updated_at       TIMESTAMP
);

-- Add unique constraint for exchange rates
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'uq_rate_base_counter_date' 
        AND table_name = 'exchange_rates'
    ) THEN
        ALTER TABLE exchange_rates 
        ADD CONSTRAINT uq_rate_base_counter_date 
        UNIQUE (base_currency, counter_currency, date_effective);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_currencies_date
  ON exchange_rates(base_currency, counter_currency, date_effective);
CREATE INDEX IF NOT EXISTS idx_date_effective
  ON exchange_rates(date_effective);

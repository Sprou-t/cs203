-- V4: Create coordinates table for country latitude/longitude data

CREATE TABLE IF NOT EXISTS coordinates (
    id BIGSERIAL PRIMARY KEY,
    country_id BIGINT NOT NULL REFERENCES countries(country_id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    CONSTRAINT uq_country_id UNIQUE (country_id)
);

CREATE INDEX IF NOT EXISTS idx_coordinates_country_id
    ON coordinates(country_id);



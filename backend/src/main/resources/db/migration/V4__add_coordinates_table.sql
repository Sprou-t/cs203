-- Create coordinates table for storing country coordinates
CREATE TABLE coordinates (
    id BIGSERIAL PRIMARY KEY,
    country_id BIGINT NOT NULL REFERENCES countries(country_id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    CONSTRAINT uq_country_id UNIQUE (country_id)
);

-- Create an index on the country_id column for faster lookups
CREATE INDEX idx_coordinates_country_id ON coordinates (country_id);
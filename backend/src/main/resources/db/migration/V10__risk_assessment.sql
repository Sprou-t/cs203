-- Create Table for Country Risk Profile
CREATE TABLE IF NOT EXISTS country_risk_profiles (
    id BIGSERIAL PRIMARY KEY,
    country_id BIGINT NOT NULL REFERENCES countries(country_id) ON DELETE CASCADE,
    risk_class VARCHAR(50) NOT NULL,
    lack_coping_capacity INT NOT NULL,
    hazard_exposure INT NOT NULL,
    vulnerability_index INT NOT NULL,
    risk_index INT NOT NULL,
    assessment_year INT NOT NULL,
    notes VARCHAR(500)
);

-- Create indexes for faster lookups on risk assessment year and risk level
CREATE INDEX IF NOT EXISTS idx_country_risk_profiles_year ON country_risk_profiles (country_id, assessment_year);
CREATE INDEX IF NOT EXISTS idx_country_risk_profiles_risk_class ON country_risk_profiles (country_id, risk_class);
CREATE INDEX IF NOT EXISTS idx_country_risk_profiles_risk_index ON country_risk_profiles (country_id, risk_index);

-- Create Table for HTS Code Risk Profiles
CREATE TABLE IF NOT EXISTS hts_code_risk_profiles (
    classification_level VARCHAR(100),
    classification_value VARCHAR(20),
    risk_class VARCHAR(50) NOT NULL,
    risk_index INT NOT NULL,
    description TEXT,
    CONSTRAINT pk_hts_code_risk_profiles PRIMARY KEY (classification_level, classification_value)
);

-- Create indexes for faster lookups on risk assessment year and risk class
CREATE INDEX IF NOT EXISTS idx_hts_code_risk_profiles_year ON hts_code_risk_profiles (classification_level, classification_value);
CREATE INDEX IF NOT EXISTS idx_hts_code_risk_profiles_risk_class ON hts_code_risk_profiles (classification_level, risk_class);
CREATE INDEX IF NOT EXISTS idx_hts_code_risk_profiles_risk_index ON hts_code_risk_profiles (classification_level, risk_index);

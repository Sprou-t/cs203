-- Migration: Create saved calculations history tables
-- Author: System
-- Date: 2025-11-08
-- Description: Stores user calculation history with scenarios and breakdowns
--              Allows users to review, compare, and re-edit past calculations


-- ============================================================================
-- TABLE 1: saved_calculations
-- Main table storing the calculation session
-- ============================================================================
CREATE TABLE IF NOT EXISTS saved_calculations (
    calculation_id BIGSERIAL PRIMARY KEY,
    clerk_user_id VARCHAR(100) NOT NULL,
    
    -- User-editable metadata 
    calculation_name VARCHAR(255),
    notes TEXT,
    
    product_name VARCHAR(255),

    -- Core calculation info (REQUIRED - part of calculation flow)
    hts_code VARCHAR(50) NOT NULL,
    import_country_id BIGINT NOT NULL,
    
    -- Best scenario reference
    best_scenario_id BIGINT,
    
    -- Foreign key constraints
    CONSTRAINT fk_saved_calculations_import_country
        FOREIGN KEY (import_country_id)
        REFERENCES countries(country_id)
        ON DELETE RESTRICT,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- TABLE 2: calculation_scenarios
-- Stores each scenario alternative (e.g., China via Sea, Vietnam via Air)
-- ============================================================================
CREATE TABLE IF NOT EXISTS calculation_scenarios (
    scenario_id BIGSERIAL PRIMARY KEY,
    saved_calculation_id BIGINT NOT NULL,
    
    -- Scenario identification
    scenario_name VARCHAR(255) NOT NULL,
    is_best_scenario BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Trade route details
    export_country_id BIGINT NOT NULL,
    shipping_method VARCHAR(50) NOT NULL,
    
    -- Grand total (the main number users care about)
    grand_total DECIMAL(19, 4) NOT NULL,
    
    -- Foreign key constraints
    CONSTRAINT fk_calculation_scenarios_saved_calculation
        FOREIGN KEY (saved_calculation_id) 
        REFERENCES saved_calculations(calculation_id) 
        ON DELETE CASCADE,
    
    CONSTRAINT fk_calculation_scenarios_export_country
        FOREIGN KEY (export_country_id)
        REFERENCES countries(country_id)
        ON DELETE RESTRICT
);

-- ============================================================================
-- TABLE 3: calculation_breakdowns
-- Detailed cost breakdown for EACH scenario
-- ============================================================================
CREATE TABLE IF NOT EXISTS calculation_breakdowns (
    breakdown_id BIGSERIAL PRIMARY KEY,
    scenario_id BIGINT NOT NULL,
    
    -- Core values (what users actually see in the UI)
    goods_value DECIMAL(19, 4) NOT NULL,
    
    -- Duties & Taxes
    ad_valorem DECIMAL(19, 4) NOT NULL DEFAULT 0,
    specific_duty DECIMAL(19, 4) NOT NULL DEFAULT 0,
    other_duties DECIMAL(19, 4) NOT NULL DEFAULT 0,
    
    -- Customs Fees
    mpf DECIMAL(19, 4) NOT NULL DEFAULT 0,
    hmf DECIMAL(19, 4) NOT NULL DEFAULT 0,
    
    -- Logistics Costs
    freight_cost DECIMAL(19, 4) NOT NULL DEFAULT 0,
    insurance_cost DECIMAL(19, 4) NOT NULL DEFAULT 0,
    
    -- Foreign key constraint
    CONSTRAINT fk_calculation_breakdowns_scenario
        FOREIGN KEY (scenario_id) 
        REFERENCES calculation_scenarios(scenario_id) 
        ON DELETE CASCADE
);

-- ============================================================================
-- TABLE 4: calculation_input_params
-- Stores original input values - allows users to re-edit and recalculate
-- All fields are REQUIRED as they're part of the calculation flow
-- ============================================================================
CREATE TABLE IF NOT EXISTS calculation_input_params (
    param_id BIGSERIAL PRIMARY KEY,
    saved_calculation_id BIGINT NOT NULL,
    
    -- Step 3: Quantity and Value (REQUIRED for tariff calculation)
    quantity DECIMAL(19, 4) NOT NULL,
    goods_value DECIMAL(19, 4) NOT NULL,
    
    -- Step 4: Physical dimensions (REQUIRED for freight/shipping)
    weight_kg INTEGER NOT NULL,
    volume_cubic_meters INTEGER NOT NULL,
    
    -- Step 5: Special handling flags (affect freight cost)
    is_hazardous BOOLEAN NOT NULL DEFAULT FALSE,
    is_refrigerated BOOLEAN NOT NULL DEFAULT FALSE,
    is_fragile BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Foreign key constraint
    CONSTRAINT fk_calculation_input_params_saved_calculation
        FOREIGN KEY (saved_calculation_id) 
        REFERENCES saved_calculations(calculation_id) 
        ON DELETE CASCADE
);

-- ============================================================================
-- INDEXES for performance optimization
-- ============================================================================

-- saved_calculations indexes
CREATE INDEX idx_saved_calculations_user_created ON saved_calculations(clerk_user_id, created_at DESC);
CREATE INDEX idx_saved_calculations_hts ON saved_calculations(hts_code);
CREATE INDEX idx_saved_calculations_created_at ON saved_calculations(created_at DESC);

-- calculation_scenarios indexes
CREATE INDEX idx_calculation_scenarios_saved_calc ON calculation_scenarios(saved_calculation_id);
CREATE INDEX idx_calculation_scenarios_best ON calculation_scenarios(saved_calculation_id, is_best_scenario);
CREATE INDEX idx_calculation_scenarios_export_country ON calculation_scenarios(export_country_id);
CREATE INDEX idx_calculation_scenarios_shipping_method ON calculation_scenarios(shipping_method);

-- calculation_breakdowns indexes
CREATE INDEX idx_calculation_breakdowns_scenario ON calculation_breakdowns(scenario_id);

-- calculation_input_params indexes
CREATE INDEX idx_calculation_input_params_saved_calc ON calculation_input_params(saved_calculation_id);

-- ============================================================================
-- FOREIGN KEY CONSTRAINTS
-- ============================================================================

-- Add foreign key constraint for best_scenario_id (circular reference)
ALTER TABLE saved_calculations
    ADD CONSTRAINT fk_saved_calculations_best_scenario
    FOREIGN KEY (best_scenario_id) 
    REFERENCES calculation_scenarios(scenario_id)
    ON DELETE SET NULL;
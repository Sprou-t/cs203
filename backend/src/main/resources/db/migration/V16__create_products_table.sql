-- Migration: Create products table for saved user products
-- Author: System
-- Date: 2025-10-30
-- Description: Allows users to save product details (HTS code, countries, specifications)
--              for quick reuse in calculations without re-entering data

CREATE TABLE products (
    product_id BIGSERIAL PRIMARY KEY,
    clerk_user_id VARCHAR(100) NOT NULL,
    name VARCHAR(255),
    notes TEXT,
    hts_code_id BIGINT NOT NULL,
    import_country_id BIGINT,
    export_country_id BIGINT,
    weight_kg INTEGER,
    volume_cubic_meters INTEGER,
    goods_value DECIMAL(19, 4),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraints
    CONSTRAINT fk_products_hts_code 
        FOREIGN KEY (hts_code_id) 
        REFERENCES hts_codes(hts_code_id) 
        ON DELETE CASCADE,
    
    CONSTRAINT fk_products_import_country 
        FOREIGN KEY (import_country_id) 
        REFERENCES countries(country_id) 
        ON DELETE SET NULL,
    
    CONSTRAINT fk_products_export_country 
        FOREIGN KEY (export_country_id) 
        REFERENCES countries(country_id) 
        ON DELETE SET NULL
);

-- Indexes for performance
CREATE INDEX idx_products_clerk_user_id ON products(clerk_user_id);
CREATE INDEX idx_products_hts_code_id ON products(hts_code_id);
CREATE INDEX idx_products_import_country_id ON products(import_country_id);
CREATE INDEX idx_products_export_country_id ON products(export_country_id);
CREATE INDEX idx_products_created_at ON products(created_at DESC);

-- Comments for documentation
COMMENT ON TABLE products IS 'Stores saved product configurations for users to reuse in calculations';
COMMENT ON COLUMN products.clerk_user_id IS 'Clerk authentication user ID - owner of this product';
COMMENT ON COLUMN products.name IS 'User-defined name for easy product identification';
COMMENT ON COLUMN products.notes IS 'Optional user notes about the product';
COMMENT ON COLUMN products.hts_code_id IS 'Required HTS code for tariff calculations';
COMMENT ON COLUMN products.import_country_id IS 'Optional destination/import country';
COMMENT ON COLUMN products.export_country_id IS 'Optional origin/export country';
COMMENT ON COLUMN products.weight_kg IS 'Product weight in kilograms for freight calculations';
COMMENT ON COLUMN products.volume_cubic_meters IS 'Product volume in cubic meters for freight calculations';
COMMENT ON COLUMN products.goods_value IS 'Monetary value for customs and insurance calculations';

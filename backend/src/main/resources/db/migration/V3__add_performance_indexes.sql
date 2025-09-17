-- V3: Add performance indexes for HTS search optimization
-- These indexes dramatically improve search performance and reduce AWS RDS costs

-- 1. Full-text search index for HTS brief descriptions (PostgreSQL GIN index)
-- Enables fast LIKE '%keyword%' searches instead of full table scans
CREATE INDEX IF NOT EXISTS idx_hts_brief_description_gin 
ON hts_codes USING gin(to_tsvector('english', brief_description));

-- 2. Composite index for exact HTS lookups (used in calculations)
-- Optimizes findByHtsCodeAndCountryCode queries
CREATE INDEX IF NOT EXISTS idx_hts_code_country_lookup 
ON hts_codes(hts_code, country_code);

-- 3. Regular B-tree index for text searches and sorting
-- Speeds up LIKE queries and ORDER BY clauses
CREATE INDEX IF NOT EXISTS idx_hts_description_text 
ON hts_codes(brief_description);

-- 4. Index for country-specific queries with limits
-- Optimizes findByCountryCodeWithLimit queries
CREATE INDEX IF NOT EXISTS idx_hts_country_code_optimized 
ON hts_codes(country_code, hts_code);

-- 5. Index for prefix searches (used in HS code fallback)
-- Optimizes findByHtsCodeStartingWith queries  
CREATE INDEX IF NOT EXISTS idx_hts_code_prefix 
ON hts_codes(hts_code varchar_pattern_ops, country_code);

-- 6. Optimize tariff measure lookups (already exists but ensure it's there)
-- This should already exist from V1__init.sql but adding for completeness
CREATE INDEX IF NOT EXISTS idx_tm_hts_agreement 
ON tariff_measures(hts_code_id, agreement_id);

-- Add statistics update to help query planner
-- This helps PostgreSQL choose the most efficient query plans
ANALYZE hts_codes;
ANALYZE tariff_measures;
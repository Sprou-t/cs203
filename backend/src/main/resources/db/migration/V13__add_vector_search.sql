-- V11: Add vector search capability for HTS code classification

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Add embedding column to hts_codes table
-- Using 1024 dimensions for Cohere Embed English V3
-- (Available in AWS Singapore region - ap-southeast-1)
ALTER TABLE hts_codes 
ADD COLUMN IF NOT EXISTS description_embedding vector(1536);

-- Create index for vector similarity search (IVFFlat for ~13K records)
-- Using cosine distance (most common for semantic search)
CREATE INDEX IF NOT EXISTS idx_hts_embedding_cosine 
ON hts_codes 
USING ivfflat (description_embedding vector_cosine_ops)
WITH (lists = 100);

-- Optional: Create index for L2 distance as alternative
-- CREATE INDEX IF NOT EXISTS idx_hts_embedding_l2 
-- ON hts_codes 
-- USING ivfflat (description_embedding vector_l2_ops)
-- WITH (lists = 100);


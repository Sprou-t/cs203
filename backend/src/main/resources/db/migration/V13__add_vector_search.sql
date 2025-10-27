-- V13: Add pgvector support for HTS description embeddings

CREATE EXTENSION IF NOT EXISTS vector;

ALTER TABLE hts_codes
    ADD COLUMN IF NOT EXISTS description_embedding vector(1536);

CREATE INDEX IF NOT EXISTS idx_hts_embedding_cosine
    ON hts_codes USING ivfflat (description_embedding vector_cosine_ops)
    WITH (lists = 100);



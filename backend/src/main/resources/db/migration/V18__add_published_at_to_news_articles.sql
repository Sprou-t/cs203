ALTER TABLE news_articles
    ADD COLUMN IF NOT EXISTS published_at TIMESTAMP;

UPDATE news_articles
SET published_at = COALESCE(published_at, created_at);

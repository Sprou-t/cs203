-- V11: Create newsroom tables for trade news aggregation feature
-- Supports daily.dev-style news feed with articles, comments, likes, and announcements

-- =====================
-- News Articles Table
-- =====================
CREATE TABLE news_articles (
    news_id BIGSERIAL PRIMARY KEY,
    headline VARCHAR(500) NOT NULL,
    summary TEXT NOT NULL,
    admin_impact TEXT,
    user_impact TEXT,
    original_url TEXT,
    
    -- JSON fields stored as TEXT
    tags TEXT,
    hts_codes TEXT,
    citations TEXT,
    
    -- Impact metrics
    affected_percentage INTEGER,
    affected_direction VARCHAR(20) CHECK (affected_direction IN ('POSITIVE', 'NEGATIVE')),
    
    -- Foreign keys to countries table
    import_country_id BIGINT REFERENCES countries(country_id) ON DELETE SET NULL,
    export_country_id BIGINT REFERENCES countries(country_id) ON DELETE SET NULL,
    
    -- Metadata
    effective_date DATE,
    urgency_level VARCHAR(20),
    perplexity_id VARCHAR(255) NOT NULL UNIQUE,
    
    -- Engagement metrics
    view_count INTEGER NOT NULL DEFAULT 0,
    like_count INTEGER NOT NULL DEFAULT 0,
    comment_count INTEGER NOT NULL DEFAULT 0,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for news_articles
CREATE INDEX idx_news_created_at ON news_articles(created_at DESC);
CREATE INDEX idx_news_countries ON news_articles(import_country_id, export_country_id);
CREATE INDEX idx_news_perplexity_id ON news_articles(perplexity_id);

-- =====================
-- News Comments Table
-- =====================
CREATE TABLE news_comments (
    comment_id BIGSERIAL PRIMARY KEY,
    news_id BIGINT NOT NULL REFERENCES news_articles(news_id) ON DELETE CASCADE,
    clerk_user_id VARCHAR(255) NOT NULL,
    parent_comment_id BIGINT REFERENCES news_comments(comment_id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    
    -- Engagement metrics
    like_count INTEGER NOT NULL DEFAULT 0,
    dislike_count INTEGER NOT NULL DEFAULT 0,
    is_edited BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for news_comments
CREATE INDEX idx_comments_news_id ON news_comments(news_id);
CREATE INDEX idx_comments_clerk_user_id ON news_comments(clerk_user_id);
CREATE INDEX idx_comments_parent_id ON news_comments(parent_comment_id);
CREATE INDEX idx_comments_created_at ON news_comments(created_at DESC);

-- =====================
-- News Likes Table
-- =====================
CREATE TABLE news_likes (
    like_id BIGSERIAL PRIMARY KEY,
    clerk_user_id VARCHAR(255) NOT NULL,
    news_id BIGINT REFERENCES news_articles(news_id) ON DELETE CASCADE,
    comment_id BIGINT REFERENCES news_comments(comment_id) ON DELETE CASCADE,
    like_type VARCHAR(10) NOT NULL CHECK (like_type IN ('LIKE', 'DISLIKE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Unique constraint: one user can only like/dislike once per target
    CONSTRAINT unique_user_like UNIQUE (clerk_user_id, news_id, comment_id),
    
    -- Check constraint: must have exactly one target (article OR comment, not both)
    CONSTRAINT check_like_target CHECK (
        (news_id IS NOT NULL AND comment_id IS NULL) OR
        (news_id IS NULL AND comment_id IS NOT NULL)
    )
);

-- Indexes for news_likes
CREATE INDEX idx_likes_clerk_user_id ON news_likes(clerk_user_id);
CREATE INDEX idx_likes_news_id ON news_likes(news_id);
CREATE INDEX idx_likes_comment_id ON news_likes(comment_id);

-- =====================
-- Announcements Table
-- =====================
CREATE TABLE announcements (
    announcement_id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(50) NOT NULL CHECK (type IN ('TARIFF_UPDATE', 'SYSTEM_MAINTENANCE', 'NEW_FEATURE', 'POLICY_CHANGE', 'GENERAL')),
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    created_by_clerk_id VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP,
    view_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for announcements
CREATE INDEX idx_announcements_active ON announcements(is_active, expires_at);
CREATE INDEX idx_announcements_priority ON announcements(priority DESC);
CREATE INDEX idx_announcements_created_at ON announcements(created_at DESC);

-- =====================
-- Comments
-- =====================
COMMENT ON TABLE news_articles IS 'Trade news articles fetched from Perplexity API with impact analysis';
COMMENT ON TABLE news_comments IS 'User comments on news articles with threaded discussion support';
COMMENT ON TABLE news_likes IS 'User likes/dislikes on articles or comments';
COMMENT ON TABLE announcements IS 'System-wide announcements from administrators';

COMMENT ON COLUMN news_articles.perplexity_id IS 'Unique identifier from Perplexity API for deduplication';
COMMENT ON COLUMN news_articles.tags IS 'JSON array of tags, e.g. ["semiconductor", "tariff", "china"]';
COMMENT ON COLUMN news_articles.hts_codes IS 'JSON array of affected HTS codes';
COMMENT ON COLUMN news_articles.citations IS 'JSON array of source citations with URLs';
COMMENT ON COLUMN news_comments.parent_comment_id IS 'NULL for top-level comments, references parent for replies';
COMMENT ON COLUMN news_likes.like_type IS 'LIKE or DISLIKE';

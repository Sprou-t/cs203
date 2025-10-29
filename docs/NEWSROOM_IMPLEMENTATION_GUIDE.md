# Newsroom Feature Implementation Guide

## Overview

This guide documents the implementation of the newsroom feature for TariffEase, including trade news aggregation, AI analysis, email notifications, and discussion threads.

## Tech Stack

- **Backend**: Spring Boot 3.2.5, Java 21
- **Database**: PostgreSQL on AWS RDS
- **News API**: Perplexity Sonar ($0.005/request)
- **Email**: AWS SES (62k emails/month free)
- **Frontend**: Next.js with Tailwind CSS

## Cost Analysis

- **Per Request**: $0.005
- **Frequency**: Every 4 hours (6 requests/day)
- **Monthly Cost**: $0.90/month
- **$5 Credit Duration**: 5.5 months

---

## COMPLETED STEPS ✅

### 1. Perplexity API Integration

**Location**: `backend/src/main/java/app/features/newsroom/services/PerplexityService.java`

**Status**: ✅ Fully implemented and tested

**Key Methods**:

- `fetchTradeNews()`: Fetches 2 trade news articles with enhanced prompt
- `testConnection()`: Simple API validation

**API Response Structure**:

```json
{
  "id": "...",
  "model": "sonar",
  "usage": {
    "prompt_tokens": 163,
    "completion_tokens": 320,
    "total_tokens": 483
  },
  "choices": [{
    "message": {
      "content": "{\"news\": [{
        \"headline\": \"...\",
        \"summary\": \"...\",
        \"admin_impact\": \"Specific database updates needed\",
        \"user_impact\": \"Cost implications for users\",
        \"url\": \"https://...\",
        \"tags\": [\"trade\", \"tariffs\"],
        \"affected_percentage\": 25,
        \"affected_direction\": \"POSITIVE\",
        \"import_countries\": [\"USA\", \"CHN\"],
        \"export_countries\": [\"CHN\", \"USA\"],
        \"hts_codes\": [\"8542.31\", \"8542.32\"],
        \"effective_date\": \"2025-01-15\",
        \"urgency\": \"high\"
      }]}"
    }
  }]
}
```

**Configuration**: API key in `application.yml` under `perplexity.api.key`

### 2. Test Controller

**Location**: `backend/src/main/java/app/features/newsroom/controllers/NewsTestController.java`

**Endpoints**:

- `GET /api/test/news/perplexity` - Full trade news fetch
- `GET /api/test/news/perplexity/simple` - Connection test

**Status**: ✅ Working, returns 200 OK with real-time news data

### 3. Database Entities Created

#### NewsArticle.java ✅

**Location**: `backend/src/main/java/app/features/newsroom/entities/NewsArticle.java`

**Key Fields**:

- `newsId` (PK, Auto-generated)
- `headline`, `summary`, `originalUrl`
- `tags` (JSON string array)
- `affectedPercentage`, `affectedDirection` (enum)
- `importCountry`, `exportCountry` (FK to Country)
- `perplexityId` (unique constraint for deduplication)
- `citations` (JSON string)
- `viewCount`, `likeCount`, `commentCount`
- `createdAt`, `updatedAt` (audit timestamps)

**Relationships**:

- `@ManyToOne` with Country (import and export)

#### Enum Classes ✅

All located in `backend/src/main/java/app/features/newsroom/entities/`

1. **ImpactDirection.java**: `POSITIVE`, `NEGATIVE`
2. **AnnouncementType.java**: `TARIFF_UPDATE`, `SYSTEM_MAINTENANCE`, `NEW_FEATURE`, `POLICY_CHANGE`, `GENERAL`
3. **AnnouncementPriority.java**: `LOW`, `MEDIUM`, `HIGH`, `URGENT`
4. **LikeType.java**: `LIKE`, `DISLIKE`

### 4. Security Configuration

**Location**: `backend/src/main/java/app/config/SecurityConfig.java`

**Change**: Updated to permit `/api/test/**` endpoints for testing

### 5. Bug Fixes

- Fixed CustomsController Swagger annotation from `@Description` to `@Operation`
- Removed duplicate springdoc-openapi dependency from pom.xml

---

## NEXT STEPS (Prioritized)

### Step 3: Complete Database Entities (HIGH PRIORITY)

#### 3A. NewsComment Entity

**Location**: `backend/src/main/java/app/features/newsroom/entities/NewsComment.java`

```java
package app.features.newsroom.entities;

import app.features.auth.entities.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "news_comments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long commentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id", nullable = false)
    private NewsArticle article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private NewsComment parentComment;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    @Builder.Default
    private List<NewsComment> replies = new ArrayList<>();

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Builder.Default
    private Integer likeCount = 0;

    @Builder.Default
    private Integer dislikeCount = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isEdited = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        isEdited = true;
    }
}
```

#### 3B. NewsLike Entity

**Location**: `backend/src/main/java/app/features/newsroom/entities/NewsLike.java`

```java
package app.features.newsroom.entities;

import app.features.auth.entities.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "news_likes",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "news_id", "comment_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long likeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private NewsArticle article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private NewsComment comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LikeType likeType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Add check constraint: either news_id OR comment_id must be non-null (enforced in DB migration)
}
```

#### 3C. Announcement Entity

**Location**: `backend/src/main/java/app/features/newsroom/entities/Announcement.java`

```java
package app.features.newsroom.entities;

import app.features.auth.entities.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "announcements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long announcementId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnnouncementType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnnouncementPriority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime expiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Builder.Default
    private Integer viewCount = 0;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Step 4: Create Flyway Migration (HIGH PRIORITY)

**Location**: `backend/src/main/resources/db/migration/V[next_version]__create_newsroom_tables.sql`

```sql
-- News Articles Table
CREATE TABLE news_articles (
    news_id BIGSERIAL PRIMARY KEY,
    headline VARCHAR(500) NOT NULL,
    summary TEXT NOT NULL,
    admin_impact TEXT,
    user_impact TEXT,
    original_url TEXT,
    tags TEXT, -- JSON array stored as text
    affected_percentage INTEGER,
    affected_direction VARCHAR(20) CHECK (affected_direction IN ('POSITIVE', 'NEGATIVE')),
    import_country_id BIGINT REFERENCES countries(country_id),
    export_country_id BIGINT REFERENCES countries(country_id),
    hts_codes TEXT, -- JSON array stored as text
    effective_date DATE,
    urgency_level VARCHAR(20),
    perplexity_id VARCHAR(255) UNIQUE NOT NULL,
    citations TEXT, -- JSON array stored as text
    view_count INTEGER DEFAULT 0,
    like_count INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_news_created_at ON news_articles(created_at DESC);
CREATE INDEX idx_news_countries ON news_articles(import_country_id, export_country_id);
CREATE INDEX idx_news_perplexity_id ON news_articles(perplexity_id);

-- News Comments Table
CREATE TABLE news_comments (
    comment_id BIGSERIAL PRIMARY KEY,
    news_id BIGINT NOT NULL REFERENCES news_articles(news_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    parent_comment_id BIGINT REFERENCES news_comments(comment_id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    like_count INTEGER DEFAULT 0,
    dislike_count INTEGER DEFAULT 0,
    is_edited BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_comments_news_id ON news_comments(news_id);
CREATE INDEX idx_comments_user_id ON news_comments(user_id);
CREATE INDEX idx_comments_parent_id ON news_comments(parent_comment_id);
CREATE INDEX idx_comments_created_at ON news_comments(created_at DESC);

-- News Likes Table
CREATE TABLE news_likes (
    like_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    news_id BIGINT REFERENCES news_articles(news_id) ON DELETE CASCADE,
    comment_id BIGINT REFERENCES news_comments(comment_id) ON DELETE CASCADE,
    like_type VARCHAR(10) NOT NULL CHECK (like_type IN ('LIKE', 'DISLIKE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_user_like UNIQUE (user_id, news_id, comment_id),
    CONSTRAINT check_like_target CHECK (
        (news_id IS NOT NULL AND comment_id IS NULL) OR
        (news_id IS NULL AND comment_id IS NOT NULL)
    )
);

CREATE INDEX idx_likes_user_id ON news_likes(user_id);
CREATE INDEX idx_likes_news_id ON news_likes(news_id);
CREATE INDEX idx_likes_comment_id ON news_likes(comment_id);

-- Announcements Table
CREATE TABLE announcements (
    announcement_id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(50) NOT NULL CHECK (type IN ('TARIFF_UPDATE', 'SYSTEM_MAINTENANCE', 'NEW_FEATURE', 'POLICY_CHANGE', 'GENERAL')),
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    created_by BIGINT NOT NULL REFERENCES users(user_id),
    is_active BOOLEAN DEFAULT TRUE,
    expires_at TIMESTAMP,
    view_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_announcements_active ON announcements(is_active, expires_at);
CREATE INDEX idx_announcements_priority ON announcements(priority DESC);
CREATE INDEX idx_announcements_created_at ON announcements(created_at DESC);
```

### Step 5: Implement Repository Layer (HIGH PRIORITY)

#### 5A. NewsArticleRepository

**Location**: `backend/src/main/java/app/features/newsroom/repositories/NewsArticleRepository.java`

```java
package app.features.newsroom.repositories;

import app.features.newsroom.entities.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    Optional<NewsArticle> findByPerplexityId(String perplexityId);

    @Query("SELECT n FROM NewsArticle n WHERE " +
           "(:importCountryId IS NULL OR n.importCountry.countryId = :importCountryId) AND " +
           "(:exportCountryId IS NULL OR n.exportCountry.countryId = :exportCountryId) " +
           "ORDER BY n.createdAt DESC")
    Page<NewsArticle> findByCountries(
        @Param("importCountryId") Long importCountryId,
        @Param("exportCountryId") Long exportCountryId,
        Pageable pageable
    );

    @Query("SELECT n FROM NewsArticle n ORDER BY n.createdAt DESC")
    Page<NewsArticle> findAllByCreatedAtDesc(Pageable pageable);
}
```

#### 5B. NewsCommentRepository

**Location**: `backend/src/main/java/app/features/newsroom/repositories/NewsCommentRepository.java`

```java
package app.features.newsroom.repositories;

import app.features.newsroom.entities.NewsComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NewsCommentRepository extends JpaRepository<NewsComment, Long> {

    // Get top-level comments for an article
    List<NewsComment> findByArticle_NewsIdAndParentCommentIsNullOrderByCreatedAtDesc(Long newsId);

    // Get replies to a comment
    List<NewsComment> findByParentComment_CommentIdOrderByCreatedAtAsc(Long parentCommentId);

    // Count comments for an article
    long countByArticle_NewsId(Long newsId);
}
```

#### 5C. AnnouncementRepository

**Location**: `backend/src/main/java/app/features/newsroom/repositories/AnnouncementRepository.java`

```java
package app.features.newsroom.repositories;

import app.features.newsroom.entities.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.isActive = true AND " +
           "(a.expiresAt IS NULL OR a.expiresAt > :now) " +
           "ORDER BY a.priority DESC, a.createdAt DESC")
    Page<Announcement> findActiveAnnouncements(LocalDateTime now, Pageable pageable);

    Page<Announcement> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
```

### Step 6: Build NewsProcessingService (MEDIUM PRIORITY)

**Location**: `backend/src/main/java/app/features/newsroom/services/NewsProcessingService.java`

```java
package app.features.newsroom.services;

import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.customs.repositories.CountryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsProcessingService {

    private final PerplexityService perplexityService;
    private final NewsArticleRepository newsArticleRepository;
    private final CountryRepository countryRepository;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedRate = 14400000) // 4 hours in milliseconds
    @Transactional
    public void processTradeNews() {
        try {
            log.info("Starting scheduled trade news processing...");

            String response = perplexityService.fetchTradeNews();
            JsonNode root = objectMapper.readTree(response);

            // Extract content from choices[0].message.content
            String content = root.path("choices").get(0).path("message").path("content").asText();
            JsonNode newsData = objectMapper.readTree(content);
            JsonNode newsArray = newsData.path("news");

            int newArticles = 0;
            for (JsonNode newsItem : newsArray) {
                String perplexityId = newsItem.path("headline").asText() + "_" +
                                     newsItem.path("effective_date").asText();

                // Check for duplicates
                if (newsArticleRepository.findByPerplexityId(perplexityId).isPresent()) {
                    log.info("Article already exists: {}", perplexityId);
                    continue;
                }

                // Build NewsArticle entity
                NewsArticle article = NewsArticle.builder()
                    .headline(newsItem.path("headline").asText())
                    .summary(newsItem.path("summary").asText())
                    .adminImpact(newsItem.path("admin_impact").asText())
                    .userImpact(newsItem.path("user_impact").asText())
                    .originalUrl(newsItem.path("url").asText())
                    .tags(newsItem.path("tags").toString())
                    .affectedPercentage(newsItem.path("affected_percentage").asInt())
                    .perplexityId(perplexityId)
                    .urgencyLevel(newsItem.path("urgency").asText())
                    .build();

                // Map countries (simplified - enhance as needed)
                // TODO: Implement country mapping logic

                newsArticleRepository.save(article);
                newArticles++;
            }

            log.info("Trade news processing completed. New articles: {}", newArticles);

            // TODO: Trigger email notifications

        } catch (Exception e) {
            log.error("Error processing trade news", e);
        }
    }
}
```

### Step 7: AWS SES Email Service (MEDIUM PRIORITY)

**Dependencies** (add to `pom.xml`):

```xml
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-java-sdk-ses</artifactId>
    <version>1.12.529</version>
</dependency>
```

**Configuration** (`application.yml`):

```yaml
aws:
  ses:
    region: us-east-1
    from-email: noreply@tariffease.com
    access-key: ${AWS_ACCESS_KEY}
    secret-key: ${AWS_SECRET_KEY}
```

### Step 8: Email Templates (MEDIUM PRIORITY)

Create HTML email templates for:

1. **Admin Notification**: Highlight `admin_impact` field with specific actions needed
2. **User Notification**: Emphasize `user_impact` field with cost implications
3. Both templates include: headline, summary, link to full article, affected countries

### Step 9: Frontend Implementation (LOW PRIORITY)

**Daily.dev-style News Page**:

- Card-based layout with article headline, summary, tags
- Engagement metrics (views, likes, comments)
- Filter by countries, tags, date range
- Click to expand full article with comments section

**Comment System**:

- Threaded comments with reply functionality
- Like/dislike buttons
- Real-time comment count updates

**Admin Announcement Dashboard**:

- Create/edit/delete announcements
- Set priority and expiration
- Preview how announcement appears to users

---

## CURRENT PRIORITIES

1. **HIGH**: Complete the 3 remaining entities (NewsComment, NewsLike, Announcement)
2. **HIGH**: Create Flyway migration script
3. **HIGH**: Implement repository interfaces
4. **MEDIUM**: Build NewsProcessingService with scheduling
5. **MEDIUM**: Set up AWS SES for email notifications
6. **LOW**: Frontend components

---

## COST TRACKING

| Metric          | Value             |
| --------------- | ----------------- |
| Per API Call    | $0.005            |
| Calls per Day   | 6 (every 4 hours) |
| Daily Cost      | $0.03             |
| Monthly Cost    | $0.90             |
| Initial Credit  | $5.00             |
| Credit Duration | ~5.5 months       |

**Optimization Strategies**:

- ✅ Every 4 hours is optimal for cost vs freshness
- Could reduce to 2x/day (morning, evening) for $0.30/month
- Monitor token usage to stay under 500 tokens/request

---

## KEY INTEGRATION POINTS

### Existing Entities to Reuse

1. **Country** (`app/features/customs/entities/Country.java`)

   - Use for import/export country relationships
   - Already has country_id, iso3_code, country_name

2. **User** (`app/features/auth/entities/User.java`)
   - Use for comment authors, announcement creators
   - Has userId, email, role (ADMIN role for permissions)

### Security Integration

- Leverage existing JWT authentication
- Use `@PreAuthorize("hasRole('ADMIN')")` for admin-only endpoints
- News reading is public, commenting requires authentication

### Frontend Integration

- Reuse existing API client setup
- Follow current authentication flow
- Match design system (Tailwind classes)

---

## NOTES & CONSIDERATIONS

1. **Deduplication**: Use `perplexityId` (unique constraint) to prevent duplicate articles
2. **Country Mapping**: Map ISO3 codes from Perplexity response to Country entities
3. **HTS Code Storage**: Store as JSON array string for flexibility
4. **Email Frequency**: Only send emails for NEW articles, not existing ones
5. **Comment Threading**: Use `parent_comment_id` self-reference for nested replies
6. **Like Logic**: Enforce constraint that each like is for either article OR comment, not both
7. **Announcement Expiration**: Scheduled job to auto-deactivate expired announcements
8. **Performance**: Indexes on created_at, country_id pairs, user_id for fast queries

---

## DATA FLOW ARCHITECTURE

```
Perplexity API
    ↓ (every 4 hours)
NewsProcessingService
    ↓ (parse & validate)
    ├→ Check duplicates (perplexityId)
    ├→ Map countries (ISO3 → Country entities)
    └→ Save NewsArticle
        ↓
    ├→ Email Service
    │   └→ AWS SES
    │       ├→ Admin Email (admin_impact focus)
    │       └→ User Email (user_impact focus)
    │
    └→ REST API
        ├→ GET /api/news (pagination, filters)
        ├→ POST /api/news/{id}/comments
        ├→ POST /api/news/{id}/like
        └→ GET /api/announcements
            ↓
        Frontend (Next.js)
        ├→ News Feed (daily.dev style)
        ├→ Comment Threads
        └→ Admin Dashboard
```

---

## QUICK START FOR NEXT SESSION

1. Create the 3 entity files (NewsComment, NewsLike, Announcement)
2. Generate Flyway migration with next version number
3. Run application to apply migration
4. Create repository interfaces
5. Test repositories with sample data
6. Implement NewsProcessingService
7. Set up AWS SES credentials
8. Build email service
9. Create frontend components

**First Command**: Check existing migration versions:

```bash
ls -la backend/src/main/resources/db/migration/
```

**Then**: Create entities following the code snippets in Step 3A, 3B, 3C above.

---

## SUCCESS METRICS

- ✅ Perplexity API integration working
- ✅ Test endpoints returning data
- ✅ Entities compiled successfully
- ⏳ Migration applied successfully
- ⏳ Scheduled job running every 4 hours
- ⏳ Emails sent for new articles
- ⏳ Frontend displaying news cards
- ⏳ Comments and likes functional
- ⏳ Admin announcements visible

---

**Last Updated**: October 23, 2025
**Status**: Foundation complete, ready for Step 3 (complete entities)

package app.features.newsroom.entities;

import app.features.newsroom.utilities.ImpactDirection;
import app.features.tariffs.entities.Country;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing a trade news article fetched from Perplexity API.
 * Each article contains headline, summary, impact analysis, and metadata.
 * Displayed as cards in the newsroom feed (like daily.dev).
 */
@Entity
@Table(name = "news_articles", indexes = {
    @Index(name = "idx_news_created_at", columnList = "created_at"),
    @Index(name = "idx_news_countries", columnList = "import_country_id, export_country_id"),
    @Index(name = "idx_news_perplexity_id", columnList = "perplexity_id", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "news_id")
    private Long newsId;

    @Column(nullable = false, length = 500)
    private String headline;

    /**
     * Long-form summary of the trade news article.
     * Displayed in full on the article detail page.
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String summary;

    /**
     * Specific impact analysis for administrators.
     * Example: "Update tariff rates in database for HTS codes 8542.31, 8542.32"
     */
    @Column(name = "admin_impact", columnDefinition = "TEXT")
    private String adminImpact;

    /**
     * Specific impact analysis for end users/importers.
     * Example: "Cost increases of 25% for semiconductor imports from China"
     */
    @Column(name = "user_impact", columnDefinition = "TEXT")
    private String userImpact;

    /**
     * Primary source URL (canonical link).
     * Used for "Read post" button on detail page.
     */
    @Column(name = "original_url", columnDefinition = "TEXT")
    private String originalUrl;

    /**
     * JSON array of tags stored as text.
     * Example: '["semiconductor", "tariff", "china", "usa"]'
     * Parse with Jackson ObjectMapper on frontend.
     */
    @Column(columnDefinition = "TEXT")
    private String tags;

    /**
     * Percentage of cost/trade volume affected by this news.
     * Example: 25 (meaning 25% tariff increase)
     */
    @Column(name = "affected_percentage")
    private Integer affectedPercentage;

    /**
     * Direction of impact: POSITIVE (cost reduction) or NEGATIVE (cost increase)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "affected_direction", length = 20)
    private ImpactDirection affectedDirection;

    /**
     * Country importing goods (destination country).
     * Foreign key to countries table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_country_id", referencedColumnName = "country_id")
    private Country importCountry;

    /**
     * Country exporting goods (origin country).
     * Foreign key to countries table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "export_country_id", referencedColumnName = "country_id")
    private Country exportCountry;

    /**
     * JSON array of affected HTS codes stored as text.
     * Example: '["8542.31", "8542.32", "8542.39"]'
     */
    @Column(name = "hts_codes", columnDefinition = "TEXT")
    private String htsCodes;

    /**
     * Date when the tariff/policy change becomes effective.
     */
    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    /**
     * Urgency level: "low", "medium", "high", "urgent"
     * Used for badge color in UI (🔴 URGENT, ⚠️ HIGH)
     */
    @Column(name = "urgency_level", length = 20)
    private String urgencyLevel;

    /**
     * Timestamp when the source article was published (UTC).
     */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /**
     * Unique identifier from Perplexity API response.
     * Used for deduplication (prevent storing same article twice).
     * Format: headline + effective_date hash
     */
    @Column(name = "perplexity_id", nullable = false, unique = true)
    private String perplexityId;

    /**
     * JSON array of citation objects with multiple sources.
     * Example: '[{"source":"Reuters","url":"https://...","publishedAt":"2025-01-15"}]'
     * Displayed in "Sources & Citations" section on detail page.
     */
    @Column(columnDefinition = "TEXT")
    private String citations;

    /**
     * Number of times this article has been viewed.
     * Incremented each time user opens the detail page.
     */
    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    /**
     * Number of likes on this article.
     * Updated when users like/unlike the article.
     */
    @Column(name = "like_count")
    @Builder.Default
    private Integer likeCount = 0;

    /**
     * Number of comments on this article.
     * Updated when comments are added/deleted.
     */
    @Column(name = "comment_count")
    @Builder.Default
    private Integer commentCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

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

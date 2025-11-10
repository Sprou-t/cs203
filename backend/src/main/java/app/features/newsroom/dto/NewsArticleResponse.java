package app.features.newsroom.dto;

import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.utilities.ImpactDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for NewsArticle API responses.
 * Prevents lazy loading issues and circular references when serializing entities.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsArticleResponse {
    private Long newsId;
    private String headline;
    private String summary;
    private String adminImpact;
    private String userImpact;
    private String originalUrl;
    private String tags;
    private Integer affectedPercentage;
    private ImpactDirection affectedDirection;
    private String htsCodes;
    private LocalDate effectiveDate;
    private String urgencyLevel;
    private LocalDateTime publishedAt;
    private String perplexityId;
    private String citations;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Country info as simple fields instead of entities
    private Long importCountryId;
    private String importCountryName;
    private String importCountryIso3;
    private Long exportCountryId;
    private String exportCountryName;
    private String exportCountryIso3;
    
    /**
     * Converts NewsArticle entity to DTO.
     */
    public static NewsArticleResponse fromEntity(NewsArticle article) {
        NewsArticleResponseBuilder builder = NewsArticleResponse.builder()
            .newsId(article.getNewsId())
            .headline(article.getHeadline())
            .summary(article.getSummary())
            .adminImpact(article.getAdminImpact())
            .userImpact(article.getUserImpact())
            .originalUrl(article.getOriginalUrl())
            .tags(article.getTags())
            .affectedPercentage(article.getAffectedPercentage())
            .affectedDirection(article.getAffectedDirection())
            .htsCodes(article.getHtsCodes())
            .effectiveDate(article.getEffectiveDate())
            .urgencyLevel(article.getUrgencyLevel())
            .publishedAt(article.getPublishedAt())
            .perplexityId(article.getPerplexityId())
            .citations(article.getCitations())
            .viewCount(article.getViewCount())
            .likeCount(article.getLikeCount())
            .commentCount(article.getCommentCount())
            .createdAt(article.getCreatedAt())
            .updatedAt(article.getUpdatedAt());
        
        // Safely handle lazy-loaded Country entities
        if (article.getImportCountry() != null) {
            builder.importCountryId(article.getImportCountry().getId())
                   .importCountryName(article.getImportCountry().getCountry())
                   .importCountryIso3(article.getImportCountry().getIso3());
        }
        
        if (article.getExportCountry() != null) {
            builder.exportCountryId(article.getExportCountry().getId())
                   .exportCountryName(article.getExportCountry().getCountry())
                   .exportCountryIso3(article.getExportCountry().getIso3());
        }
        
        return builder.build();
    }
}

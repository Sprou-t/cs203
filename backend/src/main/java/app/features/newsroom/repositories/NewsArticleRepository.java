package app.features.newsroom.repositories;

import app.features.newsroom.entities.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for NewsArticle entity.
 * Provides database access methods for trade news articles.
 */
@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    /**
     * Find article by Perplexity ID (unique identifier).
     * Used for deduplication to prevent storing the same article twice.
     * 
     * @param perplexityId Unique identifier from Perplexity API
     * @return Optional containing the article if found
     */
    Optional<NewsArticle> findByPerplexityId(String perplexityId);

    /**
     * Find articles filtered by import and/or export country.
     * Used for country-specific news filtering in the UI.
     * 
     * @param importCountryId Country ID for imports (null to ignore)
     * @param exportCountryId Country ID for exports (null to ignore)
     * @param pageable Pagination parameters
     * @return Page of filtered articles
     */
    @Query("SELECT n FROM NewsArticle n WHERE " +
           "(:importCountryId IS NULL OR n.importCountry.id = :importCountryId) AND " +
           "(:exportCountryId IS NULL OR n.exportCountry.id = :exportCountryId) " +
           "ORDER BY n.publishedAt DESC NULLS LAST, n.createdAt DESC")
    Page<NewsArticle> findByCountries(
        @Param("importCountryId") Long importCountryId,
        @Param("exportCountryId") Long exportCountryId,
        Pageable pageable
    );

    /**
     * Find all articles ordered by published date (newest first), falling back to creation date.
     * Used for the main news feed display.
     * 
     * @param pageable Pagination parameters
     * @return Page of articles sorted by date
     */
    @Query("SELECT n FROM NewsArticle n ORDER BY n.publishedAt DESC NULLS LAST, n.createdAt DESC")
    Page<NewsArticle> findAllByCreatedAtDesc(Pageable pageable);

    /**
     * Find articles created within a date range.
     * Used for filtering news by date in the UI.
     * 
     * @param start Start date/time
     * @param end End date/time
     * @param pageable Pagination parameters
     * @return Page of articles in the date range
     */
    Page<NewsArticle> findByCreatedAtBetween(
        LocalDateTime start, 
        LocalDateTime end, 
        Pageable pageable
    );

    /**
     * Find articles by urgency level.
     * Used to filter urgent/high-priority news.
     *
     * @param urgencyLevel Urgency level ("low", "medium", "high", "urgent")
     * @param pageable Pagination parameters
     * @return Page of articles with the specified urgency
     */
    Page<NewsArticle> findByUrgencyLevel(String urgencyLevel, Pageable pageable);

    /**
     * Find all articles filtered by import and/or export country (non-paginated).
     * Used for impact analysis on calculator results.
     * Returns all matching articles sorted by urgency and creation date.
     *
     * Note: News articles with NULL country fields are treated as "applies to all countries"
     *
     * @param importCountryId Country ID for imports (null to ignore)
     * @param exportCountryId Country ID for exports (null to ignore)
     * @return List of filtered articles
     */
    @Query("SELECT n FROM NewsArticle n WHERE " +
           "(:importCountryId IS NULL OR n.importCountry.id IS NULL OR n.importCountry.id = :importCountryId) AND " +
           "(:exportCountryId IS NULL OR n.exportCountry.id IS NULL OR n.exportCountry.id = :exportCountryId) AND " +
           "n.htsCodes IS NOT NULL " +
           "ORDER BY " +
           "CASE n.urgencyLevel " +
           "  WHEN 'urgent' THEN 1 " +
           "  WHEN 'high' THEN 2 " +
           "  WHEN 'medium' THEN 3 " +
           "  WHEN 'low' THEN 4 " +
           "  ELSE 5 " +
           "END, " +
           "n.publishedAt DESC NULLS LAST, " +
           "n.createdAt DESC")
    List<NewsArticle> findAllByCountriesForImpactAnalysis(
        @Param("importCountryId") Long importCountryId,
        @Param("exportCountryId") Long exportCountryId
    );
}

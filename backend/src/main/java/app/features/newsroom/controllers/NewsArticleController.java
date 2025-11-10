package app.features.newsroom.controllers;

import app.features.newsroom.dto.NewsArticleResponse;
import app.features.newsroom.dto.NewsImpactDTO;
import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.services.NewsImpactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Public controller for news articles.
 * Provides endpoints for fetching trade news articles.
 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "News Articles", description = "Public endpoints for trade news articles")
public class NewsArticleController {

    private final NewsArticleRepository newsArticleRepository;
    private final NewsImpactService newsImpactService;

    /**
     * Get all news articles with pagination.
     * Returns articles sorted by published date (newest first), falling back to creation date.
     * 
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @return Paginated list of news articles
     */
    @GetMapping
    @Operation(summary = "Get all news articles", 
               description = "Returns paginated list of trade news articles sorted by published date")
    public ResponseEntity<Page<NewsArticleResponse>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, 
            Sort.by(Sort.Order.desc("publishedAt").nullsLast(), 
                    Sort.Order.desc("createdAt")));
        Page<NewsArticle> articles = newsArticleRepository.findAll(pageable);
        Page<NewsArticleResponse> response = articles.map(NewsArticleResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get a single news article by ID.
     * Increments view count when accessed.
     * 
     * @param newsId Article ID
     * @return News article details
     */
    @GetMapping("/{newsId}")
    @Operation(summary = "Get news article by ID", 
               description = "Returns full details of a specific news article and increments view count")
    public ResponseEntity<NewsArticleResponse> getArticleById(@PathVariable Long newsId) {
        return newsArticleRepository.findById(newsId)
            .map(article -> {
                // Increment view count
                article.setViewCount(article.getViewCount() + 1);
                newsArticleRepository.save(article);
                return ResponseEntity.ok(NewsArticleResponse.fromEntity(article));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get news articles created within a date range.
     * 
     * @param startDate Start date (ISO format: 2025-10-01T00:00:00)
     * @param endDate End date (ISO format: 2025-10-23T23:59:59)
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @return Paginated list of articles within date range
     */
    @GetMapping("/date-range")
    @Operation(summary = "Get articles by date range", 
               description = "Returns articles created between start and end dates")
    public ResponseEntity<Page<NewsArticleResponse>> getArticlesByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        Pageable pageable = PageRequest.of(page, size);
        
        Page<NewsArticle> articles = newsArticleRepository.findByCreatedAtBetween(start, end, pageable);
        Page<NewsArticleResponse> response = articles.map(NewsArticleResponse::fromEntity);
        return ResponseEntity.ok(response);
    }

    /**
     * Get articles by country (import or export).
     *
     * @param importCountryId Import country ID (optional)
     * @param exportCountryId Export country ID (optional)
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @return Paginated list of articles mentioning the countries
     */
    @GetMapping("/by-country")
    @Operation(summary = "Get articles by country",
               description = "Returns articles where the country is mentioned as importer or exporter")
    public ResponseEntity<Page<NewsArticleResponse>> getArticlesByCountry(
            @RequestParam(required = false) Long importCountryId,
            @RequestParam(required = false) Long exportCountryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<NewsArticle> articles = newsArticleRepository.findByCountries(
            importCountryId, exportCountryId, pageable);
        Page<NewsArticleResponse> response = articles.map(NewsArticleResponse::fromEntity);
        return ResponseEntity.ok(response);
    }

    /**
     * Get news impact predictions for calculator results.
     * Matches HTS codes and countries to find relevant news affecting the calculation.
     *
     * @param htsCode User's product HTS code (normalized, no dots)
     * @param importIso3 Import country ISO3 code (e.g., "USA", "CHN")
     * @param exportIso3 Export country ISO3 code
     * @param currentTotalDuty Current total duty amount from calculation
     * @return List of news impacts with predicted cost changes
     */
    @GetMapping("/impact")
    @Operation(summary = "Get news impact predictions",
               description = "Returns news articles that may affect the tariff calculation with predicted cost changes")
    public ResponseEntity<List<NewsImpactDTO>> getNewsImpact(
            @RequestParam String htsCode,
            @RequestParam String importIso3,
            @RequestParam String exportIso3,
            @RequestParam BigDecimal currentTotalDuty) {

        log.info("Getting news impact for HTS: {}, import: {}, export: {}, duty: {}",
                htsCode, importIso3, exportIso3, currentTotalDuty);

        List<NewsImpactDTO> impacts = newsImpactService.getImpactPredictions(
                htsCode,
                importIso3,
                exportIso3,
                currentTotalDuty
        );

        return ResponseEntity.ok(impacts);
    }
}

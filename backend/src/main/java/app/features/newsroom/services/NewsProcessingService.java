package app.features.newsroom.services;

import app.features.newsroom.dto.NewsProcessingResponse;
import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.utilities.ImpactDirection;
import app.features.notifications.services.NotificationService;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.ArrayList;

/**
 * Service for processing trade news articles from Perplexity API.
 * Runs scheduled job every 12 hours to fetch and store new articles.
 * Implements deduplication to prevent storing duplicate news.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NewsProcessingService {

    private final PerplexityService perplexityService;
    private final NewsArticleRepository newsArticleRepository;
    private final CountryRepository countryRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    // Track the last time we successfully queried for news
    private LocalDateTime lastQueryTime = null;

    /**
     * Scheduled job that runs every 12 hours (9 AM and 9 PM).
     * Fetches trade news from Perplexity API and saves new articles to database.
     * 
     * PRODUCTION: Runs at 9 AM and 9 PM daily
     * Cron expression: "0 0 9,21 * * *"
     * - Second: 0
     * - Minute: 0
     * - Hour: 9 and 21 (9 AM and 9 PM)
     * - Day: * (every day)
     * - Month: * (every month)
     * - Day of week: * (every day of week)
     * 
     * DEVELOPMENT (commented out): Runs every 2 minutes for testing
     * Cron expression: "0 0/2 * * * *"
     */
    @Scheduled(cron = "0 0 9,21 * * *")  // Production: 9 AM and 9 PM
    // @Scheduled(cron = "0 0/2 * * * *")  // Development: Every 2 minutes
    
    @Transactional
    public void processTradeNews() {
        NewsProcessingResponse response = processTradeNewsInternal();
        log.info("Scheduled news processing completed: {}", response);
    }

    /**
     * Internal method for processing trade news.
     * Can be called by scheduled job or manually via admin endpoint.
     * Only fetches news published since the last query time.
     * 
     * @return Processing statistics
     */
    @Transactional
    public NewsProcessingResponse processTradeNewsInternal() {
        try {
            LocalDateTime queryStartTime = LocalDateTime.now();
            log.info("🚀 Starting scheduled trade news processing... Last query was at: {}", lastQueryTime);
            long startTime = System.currentTimeMillis();

            // Fetch news from Perplexity API - only get news published since last query
            String response = perplexityService.fetchTradeNews(lastQueryTime);
            log.info("🔍 Raw Perplexity API response length: {} chars", response.length());
            
            JsonNode root = objectMapper.readTree(response);
            log.info("🔍 Parsed root JSON node");

            // Extract content from API response
            String content = root.path("choices").get(0)
                                 .path("message").path("content").asText();
            log.info("🔍 Extracted content length: {} chars", content.length());
            
            // Strip markdown code blocks if present (```json ... ```)
            content = stripMarkdownCodeBlocks(content);
            log.info("🔍 After stripping markdown, content length: {} chars", content.length());
            
            JsonNode newsData = objectMapper.readTree(content);
            log.info("🔍 Parsed news data JSON");
            
            JsonNode newsArray = newsData.path("news");
            
            // 🐛 DEBUG: Log how many articles Perplexity returned
            log.info("📊 Perplexity returned {} articles", newsArray.size());
            log.info("🔍 News array isArray: {}, isMissingNode: {}", newsArray.isArray(), newsArray.isMissingNode());

            int newArticles = 0;
            int duplicates = 0;
            int errors = 0;
            List<NewsArticle> savedArticles = new ArrayList<>();

            // Process each news article
            for (JsonNode newsItem : newsArray) {
                try {
                    // Generate unique perplexityId for deduplication (URL-based)
                    String perplexityId = generatePerplexityId(newsItem);
                    String headline = newsItem.path("headline").asText();

                    // ✅ DEDUPLICATION CHECK
                    if (newsArticleRepository.findByPerplexityId(perplexityId).isPresent()) {
                        log.debug("Article already exists (duplicate): {}", headline);
                        duplicates++;
                        continue;
                    }

                    // Build and save new article
                    NewsArticle article = buildArticleFromJson(newsItem, perplexityId);
                    NewsArticle savedArticle = newsArticleRepository.save(article);
                    savedArticles.add(savedArticle);
                    newArticles++;
                    
                    log.info("✅ Saved new article: {}", headline);

                } catch (Exception e) {
                    log.error("❌ Error processing individual article", e);
                    errors++;
                }
            }

            // 📧 Send notifications and emails for new articles
            if (!savedArticles.isEmpty()) {
                try {
                    notificationService.createNotificationsForNewArticles(savedArticles);
                    log.info("📧 Sent notifications and emails for {} new articles", savedArticles.size());
                } catch (Exception e) {
                    log.error("❌ Error sending notifications/emails", e);
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            log.info("✅ Trade news processing completed in {}ms. New: {}, Duplicates: {}, Errors: {}", 
                     duration, newArticles, duplicates, errors);

            // Update last query time to current time after successful processing
            lastQueryTime = queryStartTime;
            log.info("📅 Updated last query time to: {}", lastQueryTime);

            return NewsProcessingResponse.builder()
                .status("success")
                .message("Trade news processing completed")
                .newArticles(newArticles)
                .duplicates(duplicates)
                .errors(errors)
                .durationMs(duration)
                .build();

        } catch (Exception e) {
            log.error("❌ Error during trade news processing", e);
            return NewsProcessingResponse.builder()
                .status("error")
                .message("Failed to process news: " + e.getMessage())
                .newArticles(0)
                .duplicates(0)
                .errors(1)
                .durationMs(0L)
                .build();
        }
    }

    /**
     * Generate a unique perplexity ID for deduplication.
     * Uses ALL URLs (sorted) from citations to create a stable hash.
     * This prevents duplicate articles even when citation order changes between API calls.
     * 
     * @param newsItem JSON node containing article data
     * @return Unique perplexity ID
     */
    private String generatePerplexityId(JsonNode newsItem) throws Exception {
        Set<String> urls = new HashSet<>();
        
        // Collect all URLs from citations array
        if (newsItem.has("citations") && newsItem.path("citations").isArray()) {
            for (JsonNode citation : newsItem.path("citations")) {
                String url = citation.path("url").asText();
                if (!url.isEmpty()) {
                    urls.add(url);
                }
            }
        }
        
        // Also add direct URL field if available
        if (newsItem.has("url")) {
            String url = newsItem.path("url").asText();
            if (!url.isEmpty()) {
                urls.add(url);
            }
        }
        
        // Sort URLs alphabetically for consistent hashing
        if (!urls.isEmpty()) {
            String combinedUrls = String.join("|", new TreeSet<>(urls));
            return hashString(combinedUrls);
        }
        
        // No URL found - throw exception to skip this article
        throw new IllegalArgumentException("No URL found in article for deduplication. Article must have either 'citations' or 'url' field.");
    }
    
    /**
     * Creates MD5 hash of a string for unique ID generation.
     */
    private String hashString(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Builds NewsArticle entity from JSON data.
     * Maps countries by ISO3 code and parses all fields.
     * 
     * @param newsItem JSON node containing article data
     * @param perplexityId Generated unique ID
     * @return NewsArticle entity ready to save
     */
    private NewsArticle buildArticleFromJson(JsonNode newsItem, String perplexityId) {
        NewsArticle.NewsArticleBuilder builder = NewsArticle.builder()
            .headline(newsItem.path("headline").asText())
            .summary(newsItem.path("summary").asText())
            .adminImpact(newsItem.path("admin_impact").asText())
            .userImpact(newsItem.path("user_impact").asText())
            .originalUrl(newsItem.path("url").asText())
            .tags(newsItem.path("tags").toString())
            .perplexityId(perplexityId)
            .urgencyLevel(newsItem.path("urgency").asText("medium").toLowerCase())
            .htsCodes(newsItem.path("hts_codes").toString())
            .citations(newsItem.path("citations").toString());

        // Parse affected percentage
        if (newsItem.has("affected_percentage")) {
            builder.affectedPercentage(newsItem.path("affected_percentage").asInt());
        }

        // Parse impact direction
        if (newsItem.has("affected_direction")) {
            String direction = newsItem.path("affected_direction").asText().toUpperCase();
            try {
                builder.affectedDirection(ImpactDirection.valueOf(direction));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid impact direction: {}, defaulting to null", direction);
            }
        }

        // Parse effective date
        if (newsItem.has("effective_date")) {
            try {
                String dateStr = newsItem.path("effective_date").asText();
                LocalDate effectiveDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_DATE);
                builder.effectiveDate(effectiveDate);
            } catch (Exception e) {
                log.warn("Failed to parse effective date, skipping", e);
            }
        }

        // Map import country
        if (newsItem.has("import_countries") && newsItem.path("import_countries").isArray() 
            && newsItem.path("import_countries").size() > 0) {
            String iso3 = newsItem.path("import_countries").get(0).asText();
            findCountryByIso3(iso3).ifPresent(builder::importCountry);
        }

        // Map export country
        if (newsItem.has("export_countries") && newsItem.path("export_countries").isArray() 
            && newsItem.path("export_countries").size() > 0) {
            String iso3 = newsItem.path("export_countries").get(0).asText();
            findCountryByIso3(iso3).ifPresent(builder::exportCountry);
        }

        return builder.build();
    }

    /**
     * Finds country by ISO3 code.
     * 
     * @param iso3 Three-letter country code (e.g., "USA", "CHN")
     * @return Optional containing country if found
     */
    private Optional<Country> findCountryByIso3(String iso3) {
        if (iso3 == null || iso3.isBlank()) {
            return Optional.empty();
        }
        return countryRepository.findByIso3(iso3);
    }

    /**
     * Strips markdown code block markers from JSON content.
     * Perplexity API sometimes wraps JSON in ```json ... ```
     * 
     * @param content Raw content from API
     * @return Clean JSON string
     */
    private String stripMarkdownCodeBlocks(String content) {
        if (content == null) {
            return null;
        }
        
        // Remove ```json and ``` markers
        content = content.trim();
        if (content.startsWith("```json")) {
            content = content.substring(7); // Remove ```json
        } else if (content.startsWith("```")) {
            content = content.substring(3); // Remove ```
        }
        
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3); // Remove trailing ```
        }
        
        return content.trim();
    }
}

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
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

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

    private static final Pattern HTS_CODE_PATTERN = Pattern.compile("^[0-9]{2,10}(?:\\.[0-9]{2}){0,3}$");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");

    private static final int DUPLICATE_LOOKBACK_PAGE_SIZE = 50;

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
    @Scheduled(cron = "0 0 9,21 * * *") // Production: 9 AM and 9 PM
    // @Scheduled(cron = "0 0/2 * * * *") // Development: Every 2 minutes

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

            log.info("🔍 Response: {}", response);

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
            Set<String> batchStructureSignatures = new HashSet<>();

            // Process each news article
            for (JsonNode newsItem : newsArray) {
                try {
                    String perplexityId = generatePerplexityId(newsItem);
                    String headline = newsItem.path("headline").asText();

                    if (newsArticleRepository.findByPerplexityId(perplexityId).isPresent()) {
                        log.debug("Article already exists (duplicate): {}", headline);
                        duplicates++;
                        continue;
                    }

                    NewsArticle article = buildArticleFromJson(newsItem, perplexityId);

                    String batchSignature = buildStructuredSignature(article);
                    if (batchStructureSignatures.contains(batchSignature)) {
                        log.debug("Article identified as duplicate within batch: {}", headline);
                        duplicates++;
                        continue;
                    }

                    if (isExistingDuplicate(article)) {
                        log.debug("Article identified as existing duplicate: {}", headline);
                        duplicates++;
                        continue;
                    }

                    NewsArticle savedArticle = newsArticleRepository.save(article);
                    savedArticles.add(savedArticle);
                    batchStructureSignatures.add(batchSignature);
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
     * Generate a unique perplexity ID for deduplication based on core article
     * attributes.
     * This uses structured data (countries, percentages, dates) and normalized text
     * to
     * produce a stable hash even when citations differ across API calls.
     *
     * @param newsItem JSON node containing article data
     * @return Unique perplexity ID
     */
    private String generatePerplexityId(JsonNode newsItem) throws Exception {
        String citationsKey = canonicalizeCitations(newsItem);
        String publishedAt = normalizeForHash(newsItem.path("published_at").asText());
        String effectiveDate = newsItem.path("effective_date").asText("");

        if (!citationsKey.isEmpty()) {
            return hashString(String.join("|", citationsKey, publishedAt, effectiveDate));
        }

        String normalizedHeadline = normalizeForHash(newsItem.path("headline").asText());
        String normalizedSummary = normalizeForHash(newsItem.path("summary").asText());
        String affectedDirection = normalizeForHash(newsItem.path("affected_direction").asText());
        String affectedPercentage = newsItem.has("affected_percentage")
                ? newsItem.path("affected_percentage").asText()
                : "";
        String importCountriesKey = canonicalizeCountryArray(newsItem.path("import_countries"));
        String exportCountriesKey = canonicalizeCountryArray(newsItem.path("export_countries"));
        String urgency = normalizeForHash(newsItem.path("urgency").asText());
        String htsCodesKey = String.join("|", getValidHtsCodeList(newsItem));

        if (normalizedHeadline.isEmpty() && normalizedSummary.isEmpty()) {
            throw new IllegalArgumentException("Cannot generate deduplication ID without headline or summary content.");
        }

        String baseKey = String.join("|",
                normalizedHeadline,
                normalizedSummary,
                effectiveDate,
                affectedDirection,
                affectedPercentage,
                importCountriesKey,
                exportCountriesKey,
                htsCodesKey,
                publishedAt,
                urgency);

        if (baseKey.replace("|", "").isEmpty()) {
            throw new IllegalArgumentException("Insufficient data to generate deduplication ID.");
        }

        return hashString(baseKey);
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
     * @param newsItem     JSON node containing article data
     * @param perplexityId Generated unique ID
     * @return NewsArticle entity ready to save
     */
    private NewsArticle buildArticleFromJson(JsonNode newsItem, String perplexityId) {
        String sanitizedHtsCodes = extractValidHtsCodes(newsItem);

        LocalDateTime publishedAt = parsePublishedAt(newsItem);
        if (publishedAt == null) {
            throw new IllegalArgumentException("Article missing valid published_at timestamp");
        }

        JsonNode citationsNode = newsItem.path("citations");
        String citationsValue = (citationsNode == null || citationsNode.isMissingNode() || citationsNode.isNull())
                ? "[]"
                : citationsNode.toString();

        NewsArticle.NewsArticleBuilder builder = NewsArticle.builder()
                .headline(newsItem.path("headline").asText())
                .summary(newsItem.path("summary").asText())
                .adminImpact(newsItem.path("admin_impact").asText())
                .userImpact(newsItem.path("user_impact").asText())
                .originalUrl(newsItem.path("url").asText())
                .tags(newsItem.path("tags").toString())
                .perplexityId(perplexityId)
                .urgencyLevel(newsItem.path("urgency").asText("medium").toLowerCase())
                .htsCodes(sanitizedHtsCodes)
                .citations(citationsValue)
                .publishedAt(publishedAt);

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

    private String extractValidHtsCodes(JsonNode newsItem) {
        JsonNode htsNode = newsItem != null ? newsItem.path("hts_codes") : null;
        int sourceCount = (htsNode != null && htsNode.isArray()) ? htsNode.size() : 0;
        List<String> codes = getValidHtsCodeList(newsItem);

        if (sourceCount > 0 && codes.isEmpty()) {
            log.warn("Discarded invalid HTS codes for article '{}': {}", newsItem.path("headline").asText(), htsNode);
        }

        ArrayNode sanitized = objectMapper.createArrayNode();
        for (String code : codes) {
            sanitized.add(code);
        }
        return sanitized.toString();
    }

    private List<String> getValidHtsCodeList(JsonNode newsItem) {
        Set<String> codes = new TreeSet<>();
        if (newsItem == null) {
            return new ArrayList<>();
        }

        JsonNode htsNode = newsItem.path("hts_codes");
        if (htsNode != null && htsNode.isArray()) {
            for (JsonNode codeNode : htsNode) {
                String code = codeNode.asText("").trim();
                if (code.isEmpty()) {
                    continue;
                }
                code = code.replaceAll("\\s+", "");
                if (HTS_CODE_PATTERN.matcher(code).matches()) {
                    codes.add(code);
                }
            }
        }

        return new ArrayList<>(codes);
    }

    private String canonicalizeHtsCodes(String htsCodesJson) {
        if (htsCodesJson == null || htsCodesJson.isBlank()) {
            return "";
        }

        try {
            JsonNode node = objectMapper.readTree(htsCodesJson);
            if (!node.isArray()) {
                return "";
            }
            Set<String> codes = new TreeSet<>();
            for (JsonNode codeNode : node) {
                String value = codeNode.asText("").trim();
                if (!value.isEmpty()) {
                    codes.add(value);
                }
            }
            return String.join(";", codes);
        } catch (Exception e) {
            log.warn("Failed to canonicalize HTS codes for signature", e);
            return htsCodesJson;
        }
    }

    private String normalizeForHash(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim().toLowerCase();
        if (trimmed.isEmpty()) {
            return "";
        }
        return WHITESPACE_PATTERN.matcher(trimmed).replaceAll(" ");
    }

    private String getFirstArrayValue(JsonNode node, String fieldName) {
        if (node == null || fieldName == null) {
            return "";
        }
        JsonNode arrayNode = node.path(fieldName);
        if (arrayNode != null && arrayNode.isArray() && arrayNode.size() > 0) {
            return arrayNode.get(0).asText("");
        }
        return "";
    }

    private String canonicalizeCountryArray(JsonNode arrayNode) {
        if (arrayNode == null || !arrayNode.isArray()) {
            return "";
        }
        Set<String> isoCodes = new TreeSet<>();
        for (JsonNode node : arrayNode) {
            String value = node.asText("").trim().toUpperCase();
            if (!value.isEmpty()) {
                isoCodes.add(value);
            }
        }
        return String.join("|", isoCodes);
    }

    private String canonicalizeCitations(JsonNode newsItem) {
        if (newsItem == null) {
            return "";
        }
        Set<String> urls = new TreeSet<>();

        String primaryUrl = newsItem.path("url").asText("").trim();
        if (!primaryUrl.isEmpty()) {
            urls.add(primaryUrl);
        }

        JsonNode citationsNode = newsItem.path("citations");
        if (citationsNode != null && citationsNode.isArray()) {
            for (JsonNode node : citationsNode) {
                if (node.isTextual()) {
                    String url = node.asText("").trim();
                    if (!url.isEmpty()) {
                        urls.add(url);
                    }
                } else if (node.isObject()) {
                    String url = node.path("url").asText("").trim();
                    if (!url.isEmpty()) {
                        urls.add(url);
                    }
                }
            }
        }

        return String.join("|", urls);
    }

    private String canonicalizeCitations(String citationsJson, String originalUrl) {
        Set<String> urls = new TreeSet<>();

        if (originalUrl != null && !originalUrl.isBlank()) {
            urls.add(originalUrl.trim());
        }

        if (citationsJson != null && !citationsJson.isBlank()) {
            try {
                JsonNode node = objectMapper.readTree(citationsJson);
                if (node.isArray()) {
                    for (JsonNode citation : node) {
                        if (citation.isTextual()) {
                            String url = citation.asText("").trim();
                            if (!url.isEmpty()) {
                                urls.add(url);
                            }
                        } else if (citation.isObject()) {
                            String url = citation.path("url").asText("").trim();
                            if (!url.isEmpty()) {
                                urls.add(url);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to parse citations JSON for canonicalization", e);
            }
        }

        return String.join("|", urls);
    }

    private LocalDateTime parsePublishedAt(JsonNode newsItem) {
        if (newsItem == null) {
            return null;
        }

        String value = newsItem.path("published_at").asText(null);
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            OffsetDateTime odt = OffsetDateTime.parse(value);
            return odt.toInstant().atOffset(ZoneOffset.UTC).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME);
            } catch (DateTimeParseException retryEx) {
                log.warn("Failed to parse published_at '{}' for article '{}'", value,
                        newsItem.path("headline").asText(), retryEx);
                return null;
            }
        }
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

    /**
     * Builds a structured signature for an article based on its structural
     * attributes.
     * Used for batch deduplication within the same API call.
     * Articles with the same signature are potential duplicates even if summaries
     * differ.
     * 
     * @param article News article to build signature for
     * @return Signature string combining structural attributes
     */
    private String buildStructuredSignature(NewsArticle article) {
        String citationsKey = canonicalizeCitations(article.getCitations(), article.getOriginalUrl());
        String publishedAt = article.getPublishedAt() != null ? article.getPublishedAt().toString() : "";
        String effectiveDate = article.getEffectiveDate() != null ? article.getEffectiveDate().toString() : "";

        if (!citationsKey.isEmpty()) {
            return String.join("|", citationsKey, publishedAt, effectiveDate);
        }

        String direction = article.getAffectedDirection() != null ? article.getAffectedDirection().name() : "";
        String percentage = article.getAffectedPercentage() != null ? article.getAffectedPercentage().toString() : "";
        String importIso = article.getImportCountry() != null ? article.getImportCountry().getIso3() : "";
        String exportIso = article.getExportCountry() != null ? article.getExportCountry().getIso3() : "";
        String htsCodesKey = canonicalizeHtsCodes(article.getHtsCodes());

        return String.join("|", effectiveDate, direction, percentage, importIso, exportIso, htsCodesKey, publishedAt);
    }

    /**
     * Checks if an article already exists in the database by scanning a window of
     * recently stored
     * articles and matching their structural signatures (date, countries,
     * percentage, HTS codes,
     * impact direction, urgency).
     *
     * @param article Article to check for duplicates
     * @return true if a duplicate article exists in the database
     */
    private boolean isExistingDuplicate(NewsArticle article) {
        List<NewsArticle> recentArticles = newsArticleRepository
                .findAllByCreatedAtDesc(PageRequest.of(0, DUPLICATE_LOOKBACK_PAGE_SIZE))
                .getContent();

        String candidateSignature = buildStructuredSignature(article);

        for (NewsArticle existing : recentArticles) {
            if (existing.getPerplexityId() != null && existing.getPerplexityId().equals(article.getPerplexityId())) {
                continue;
            }

            String existingSignature = buildStructuredSignature(existing);
            if (existingSignature.equals(candidateSignature)) {
                return true;
            }
        }

        return false;
    }
}

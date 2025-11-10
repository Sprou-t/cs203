# News Retrieval and Summarization Using Perplexity Sonar

## Overview

The newsroom feature uses **Perplexity Sonar API** to automatically fetch, analyze, and summarize international trade and tariff news. The system runs on a scheduled basis and processes news articles with AI-powered analysis to extract structured information.

## Architecture Flow

```
Scheduled Job (Every 12 hours)
    ↓
NewsProcessingService.processTradeNews()
    ↓
PerplexityService.fetchTradeNews()
    ↓
Perplexity Sonar API (AI-powered search & summarization)
    ↓
Structured JSON Response (with summaries, impacts, metadata)
    ↓
NewsProcessingService (parse, deduplicate, save)
    ↓
Database (NewsArticle entities)
    ↓
Email Notifications (to users)
```

## Key Components

### 1. PerplexityService

**Location**: `backend/src/main/java/app/features/newsroom/services/PerplexityService.java`

**Purpose**: Handles all interactions with the Perplexity Sonar API.

#### Configuration

```yaml
perplexity:
  api:
    key: ${PERPLEXITY_API_KEY}
    url: https://api.perplexity.ai/chat/completions
    model: sonar
```

#### Main Method: `fetchTradeNews()`

```42:89:backend/src/main/java/app/features/newsroom/services/PerplexityService.java
    public String fetchTradeNews(LocalDateTime lastQueryTime) {
        try {
            log.info("📡 Fetching trade news from Perplexity API since {}", lastQueryTime);

            // Build request headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            // Build request body
            Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                    Map.of(
                        "role", "system",
                        "content", "You are a trade and tariff news analyst. Return ONLY valid JSON."
                    ),
                    Map.of(
                        "role", "user",
                        "content", buildNewsPrompt(lastQueryTime)
                    )
                ),
                "temperature", 0.1,
                "max_tokens", 4000
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Make API call
            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                request,
                String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("✅ Successfully fetched trade news from Perplexity");
                return response.getBody();
            } else {
                throw new RuntimeException("Perplexity API returned: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("❌ Error fetching trade news from Perplexity API", e);
            throw new RuntimeException("Failed to fetch trade news", e);
        }
    }
```

**Key Features**:
- Uses Bearer token authentication with API key
- Sets temperature to 0.1 for consistent, deterministic responses
- Max tokens set to 4000 to accommodate multiple news articles
- Includes time-based filtering to only fetch news since last query

#### Prompt Building: `buildNewsPrompt()`

```98:142:backend/src/main/java/app/features/newsroom/services/PerplexityService.java
    private String buildNewsPrompt(LocalDateTime lastQueryTime) {
        String timeFilter;
        if (lastQueryTime == null) {
            timeFilter = "from the past 24 hours";
        } else {
            String formattedTime = lastQueryTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            timeFilter = "published AFTER " + formattedTime + " (since the last query)";
        }
        
        return """
            Find the latest international trade tariff changes and trade policy news %s.
            Focus on:
            - New tariff implementations or changes
            - Trade agreements or disputes
            - Import/export policy changes
            - Customs regulation updates
            
            IMPORTANT: Only include news articles that were published %s. Do not include older articles.
            
            Return ONLY a valid JSON object in this EXACT format:
            {
              "news": [
                {
                  "headline": "Brief headline of the tariff/trade change",
                  "summary": "2-3 sentence summary of what changed",
                  "admin_impact": "How this affects admin users (logistics companies, brokers)",
                  "user_impact": "How this affects regular users (importers, businesses)",
                  "url": "Source URL",
                  "tags": ["tag1", "tag2"],
                  "urgency": "low|medium|high",
                  "hts_codes": ["1234.56", "7890.12"],
                  "import_countries": ["USA", "CHN"],
                  "export_countries": ["CHN", "USA"],
                  "affected_percentage": 25,
                  "affected_direction": "POSITIVE|NEGATIVE",
                  "effective_date": "2025-10-24",
                  "citations": ["https://source1.com", "https://source2.com"]
                }
              ]
            }
            
            Return 5-10 of the most important news items that meet the time criteria.
            If no new articles match the time filter, return an empty news array: {"news": []}
            """.formatted(timeFilter, timeFilter);
    }
```

**What Perplexity Sonar Does**:
1. **Searches the web** for recent trade/tariff news using AI-powered search
2. **Analyzes multiple sources** and citations
3. **Summarizes** each article into structured fields:
   - `headline`: Brief title
   - `summary`: 2-3 sentence summary (AI-generated)
   - `admin_impact`: How it affects logistics companies/brokers
   - `user_impact`: How it affects importers/businesses
   - `url`: Primary source URL
   - `citations`: Array of source URLs
   - `tags`: Relevant categories
   - `urgency`: Priority level
   - `hts_codes`: Affected tariff codes
   - `import_countries` / `export_countries`: Affected countries
   - `affected_percentage`: Estimated impact percentage
   - `affected_direction`: POSITIVE or NEGATIVE impact
   - `effective_date`: When the change takes effect

**Time-Based Filtering**:
- First query: Fetches news from past 24 hours
- Subsequent queries: Only fetches news published AFTER the last query timestamp
- Prevents duplicate processing and reduces API costs

### 2. NewsProcessingService

**Location**: `backend/src/main/java/app/features/newsroom/services/NewsProcessingService.java`

**Purpose**: Processes the Perplexity API response, deduplicates articles, and saves them to the database.

#### Scheduled Job

```65:72:backend/src/main/java/app/features/newsroom/services/NewsProcessingService.java
    // @Scheduled(cron = "0 0 9,21 * * *")  // Production: 9 AM and 9 PM
    @Scheduled(cron = "0 0/2 * * * *")  // Development: Every 2 minutes
    
    @Transactional
    public void processTradeNews() {
        NewsProcessingResponse response = processTradeNewsInternal();
        log.info("Scheduled news processing completed: {}", response);
    }
```

**Schedule**:
- **Production**: Runs at 9 AM and 9 PM daily (`0 0 9,21 * * *`)
- **Development**: Runs every 2 minutes for testing (`0 0/2 * * * *`)

#### Processing Flow

```82:184:backend/src/main/java/app/features/newsroom/services/NewsProcessingService.java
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
```

**Deduplication & Data Hygiene**:
- **Citation-first matching**: Every article is canonicalised by its primary URL plus any citation URLs. When we see the same citation set again (even with different wording) the item is skipped both within the in-flight batch and against the last 50 stored records.
- **Fallback structural checks**: If Perplexity omits citations, we fall back to a structural signature composed of effective date, impact direction, percentage, import/export ISO3 codes, normalized HTS codes, and publication timestamp. This keeps near-duplicates out even when prose differs slightly.
- **Strict `published_at` requirement**: Articles without a valid ISO-8601 publication timestamp are rejected before persisting. The timestamp is stored on the entity and returned to the frontend so cards show the real source time instead of the ingest time.
- **HTS code sanitization**: Incoming `hts_codes` arrays are filtered to digits with optional periods (e.g. `9903.01.24`). Placeholders such as "various" or ranges are logged and discarded so downstream consumers only receive valid tariff codes.

#### Deduplication Strategy

1. **Generated `perplexityId`**: We hash the canonical citation key (plus `published_at`/`effective_date`) whenever URLs are available; otherwise we fall back to a secondary structural fingerprint. This keeps the existing unique index effective while tolerating prompt tweaks.
2. **In-batch signature set**: Each response maintains a `HashSet` of the same canonical keys so that duplicate rows in a single Perplexity payload are ignored immediately.
3. **Recent-history scan**: The last 50 persisted articles are re-signatured and compared before any new insert; matching keys short-circuit the save even if historic rows were created prior to the latest hashing scheme.
4. **Database uniqueness**: The `news_articles.perplexity_id` column remains unique to prevent race conditions or manual inserts from creating duplicate rows.


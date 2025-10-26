package app.features.newsroom.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Service for interacting with Perplexity Sonar API.
 * Fetches trade news using AI-powered search.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PerplexityService {

    private final RestTemplate restTemplate;

    @Value("${perplexity.api.key}")
    private String apiKey;

    @Value("${perplexity.api.url:https://api.perplexity.ai/chat/completions}")
    private String apiUrl;

    @Value("${perplexity.api.model:sonar}")
    private String model;

    /**
     * Fetches latest trade news from Perplexity API since a specific timestamp.
     * Returns structured JSON with tariff changes and news.
     * 
     * @param lastQueryTime The timestamp of the last query (null for first query)
     * @return JSON string response from Perplexity API
     */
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

    /**
     * Builds the prompt for Perplexity API with time-based filtering.
     * Requests structured JSON with tariff changes and news published since last query.
     * 
     * @param lastQueryTime The timestamp of the last query (null for first query)
     * @return Formatted prompt string
     */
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
    
    /**
     * Tests connection to Perplexity API.
     * Useful for debugging and health checks.
     * 
     * @return API response string
     */
    public String testConnection() {
        String simplePrompt = "What is the current date? Just respond with today's date.";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = Map.of(
            "model", model,
            "messages", List.of(Map.of(
                "role", "user",
                "content", simplePrompt
            )),
            "max_tokens", 100,
            "temperature", 0.1
        );
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            log.info("✅ Perplexity connection test successful");
            return response.getBody();
        } catch (Exception e) {
            log.error("❌ Perplexity connection test failed", e);
            throw new RuntimeException("Failed to test Perplexity connection: " + e.getMessage(), e);
        }
    }
}
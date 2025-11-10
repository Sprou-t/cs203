package app.features.admin.services;

import app.features.admin.dto.HealthCheckResponse;
import app.features.newsroom.services.PerplexityService;
import app.features.notifications.services.EmailService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for testing production APIs (Perplexity Sonar and Resend).
 * Provides health check endpoints to verify external services are working.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HealthCheckService {

    private final PerplexityService perplexityService;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    /**
     * Tests Perplexity API by fetching recent trade news.
     * Returns article count and response time.
     * 
     * @return Health check response with success/failure details
     */
    public HealthCheckResponse testPerplexityApi() {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("🧪 Testing Perplexity API...");
            
            // Fetch news from last 7 DAYS (not 24 hours) to ensure we get articles
            LocalDateTime since = LocalDateTime.now().minusDays(7);
            String response = perplexityService.fetchTradeNews(since);
            
            // Parse response to count articles
            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").get(0)
                                 .path("message").path("content").asText();
            
            // Strip markdown if present
            content = stripMarkdownCodeBlocks(content);
            
            JsonNode newsData = objectMapper.readTree(content);
            JsonNode newsArray = newsData.path("news");
            int articleCount = newsArray.size();
            
            long duration = System.currentTimeMillis() - startTime;
            
            Map<String, Object> details = new HashMap<>();
            details.put("responseTimeMs", duration);
            details.put("articleCount", articleCount);
            details.put("querySince", since.toString());
            
            log.info("✅ Perplexity API test successful: {} articles in {}ms", articleCount, duration);
            
            return HealthCheckResponse.builder()
                .service("perplexity")
                .status("success")
                .message(String.format("Fetched %d articles in %dms", articleCount, duration))
                .details(details)
                .build();
                
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("❌ Perplexity API test failed", e);
            
            Map<String, Object> details = new HashMap<>();
            details.put("responseTimeMs", duration);
            details.put("error", e.getMessage());
            
            return HealthCheckResponse.builder()
                .service("perplexity")
                .status("error")
                .message("Failed to fetch news: " + e.getMessage())
                .details(details)
                .build();
        }
    }

    /**
     * Tests Resend email API by sending a test email.
     * Email is sent to hardcoded test recipient.
     * 
     * @return Health check response with success/failure details
     */
    public HealthCheckResponse testResendEmail() {
        long startTime = System.currentTimeMillis();
        
        // Hardcoded test email
        String testEmail = "lauweibin77@gmail.com";
        String testSubject = "🧪 TariffEase Production Health Check";
        String testBody = """
            <h2>Production Email Service Test</h2>
            <p>This is an automated test email from your TariffEase production environment.</p>
            <p><strong>Time:</strong> %s</p>
            <p><strong>Purpose:</strong> Verify Resend API is working correctly in production</p>
            <p>If you received this email, your email notification system is working! ✅</p>
            """.formatted(LocalDateTime.now().toString());
        
        try {
            log.info("🧪 Testing Resend API by sending email to {}...", testEmail);
            
            emailService.sendTestEmail(testEmail, testSubject, testBody);
            
            long duration = System.currentTimeMillis() - startTime;
            
            Map<String, Object> details = new HashMap<>();
            details.put("responseTimeMs", duration);
            details.put("recipient", testEmail);
            details.put("subject", testSubject);
            
            log.info("✅ Resend API test successful: email sent to {} in {}ms", testEmail, duration);
            
            return HealthCheckResponse.builder()
                .service("resend")
                .status("success")
                .message(String.format("Test email sent to %s in %dms", testEmail, duration))
                .details(details)
                .build();
                
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("❌ Resend API test failed", e);
            
            Map<String, Object> details = new HashMap<>();
            details.put("responseTimeMs", duration);
            details.put("recipient", testEmail);
            details.put("error", e.getMessage());
            
            return HealthCheckResponse.builder()
                .service("resend")
                .status("error")
                .message("Failed to send email: " + e.getMessage())
                .details(details)
                .build();
        }
    }

    /**
     * Strips markdown code block markers from JSON content.
     * Reused from NewsProcessingService logic.
     */
    private String stripMarkdownCodeBlocks(String content) {
        if (content == null) {
            return null;
        }
        
        content = content.trim();
        if (content.startsWith("```json")) {
            content = content.substring(7);
        } else if (content.startsWith("```")) {
            content = content.substring(3);
        }
        
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3);
        }
        
        return content.trim();
    }
}

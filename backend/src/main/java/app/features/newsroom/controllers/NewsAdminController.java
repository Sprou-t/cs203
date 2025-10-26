package app.features.newsroom.controllers;

import app.features.newsroom.dto.NewsProcessingResponse;
import app.features.newsroom.services.NewsProcessingService;
import app.features.newsroom.services.PerplexityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin controller for managing newsroom operations.
 * Provides endpoints to manually trigger news processing and test API connections.
 */
@RestController
@RequestMapping("/api/admin/newsroom")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Newsroom Admin", description = "Admin endpoints for newsroom management")
public class NewsAdminController {

    private final NewsProcessingService newsProcessingService;
    private final PerplexityService perplexityService;

    /**
     * Manually trigger news processing (bypasses scheduled job).
     * Useful for testing and immediate news updates.
     * 
     * @return Success message with processing stats
     */
    @PostMapping("/process-news")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Manually trigger news processing", 
               description = "Fetches latest trade news from Perplexity API and stores in database")
    public ResponseEntity<NewsProcessingResponse> processNews() {
        log.info("Admin manually triggered news processing");
        
        try {
            NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error during manual news processing", e);
            return ResponseEntity.status(500).body(
                NewsProcessingResponse.builder()
                    .status("error")
                    .message("Failed to process news: " + e.getMessage())
                    .newArticles(0)
                    .duplicates(0)
                    .errors(1)
                    .durationMs(0L)
                    .build()
            );
        }
    }

    /**
     * Test connection to Perplexity API.
     * Verifies API key and connectivity.
     * 
     * @return API response
     */
    @GetMapping("/test-perplexity")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Test Perplexity API connection", 
               description = "Sends a simple request to verify API key and connectivity")
    public ResponseEntity<Map<String, Object>> testPerplexity() {
        log.info("Admin testing Perplexity API connection");
        
        try {
            String response = perplexityService.testConnection();
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Perplexity API connection successful",
                "response", response
            ));
        } catch (Exception e) {
            log.error("Perplexity API test failed", e);
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", "Perplexity API test failed: " + e.getMessage()
            ));
        }
    }
}

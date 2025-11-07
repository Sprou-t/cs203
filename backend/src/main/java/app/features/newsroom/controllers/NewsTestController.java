package app.features.newsroom.controllers;

import app.features.newsroom.services.PerplexityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/news")
@Tag(name = "News Test", description = "Test endpoints for news functionality")
public class NewsTestController {
    
    @Autowired
    private PerplexityService perplexityService;
    
    @GetMapping("/perplexity")
    @Operation(description = "Test Perplexity API connection and fetch sample trade news")
    public ResponseEntity<String> testPerplexityConnection() {
        try {
            // Pass null to fetch news from past 24 hours
            String result = perplexityService.fetchTradeNews(null);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("❌ Perplexity API Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/perplexity/simple")
    @Operation(description = "Simple test to check if Perplexity API key is valid")
    public ResponseEntity<String> testSimpleQuery() {
        try {
            String result = perplexityService.testConnection();
            return ResponseEntity.ok("✅ Perplexity API connection successful!\n\n" + result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("❌ Perplexity API connection failed: " + e.getMessage());
        }
    }
}
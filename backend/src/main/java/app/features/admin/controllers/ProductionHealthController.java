package app.features.admin.controllers;

import app.features.admin.dto.HealthCheckResponse;
import app.features.admin.services.HealthCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for production health checks.
 * Provides endpoints to test Perplexity and Resend APIs.
 * 
 * Endpoints:
 * - GET /api/health/perplexity - Test Perplexity Sonar API
 * - GET /api/health/resend - Test Resend email API
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
public class ProductionHealthController {

    private final HealthCheckService healthCheckService;

    /**
     * Test Perplexity API by fetching recent trade news.
     * Returns article count and response time.
     * 
     * @return Health check response with success/failure details
     */
    @GetMapping("/perplexity")
    public ResponseEntity<HealthCheckResponse> testPerplexity() {
        log.info("📡 Health check endpoint called: /api/health/perplexity");
        HealthCheckResponse response = healthCheckService.testPerplexityApi();
        
        if ("success".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Test Resend email API by sending a test email.
     * Email is sent to hardcoded test recipient (lauweibin77@gmail.com).
     * 
     * @return Health check response with success/failure details
     */
    @GetMapping("/resend")
    public ResponseEntity<HealthCheckResponse> testResend() {
        log.info("📧 Health check endpoint called: /api/health/resend");
        HealthCheckResponse response = healthCheckService.testResendEmail();
        
        if ("success".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(500).body(response);
        }
    }
}

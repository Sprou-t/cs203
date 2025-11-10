package app.features.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO for health check endpoints.
 * Used to test Perplexity and Resend APIs in production.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthCheckResponse {
    
    /**
     * Service being tested: "perplexity" or "resend"
     */
    private String service;
    
    /**
     * Status: "success" or "error"
     */
    private String status;
    
    /**
     * Human-readable message describing the result
     */
    private String message;
    
    /**
     * Additional details (e.g., response time, article count, email recipient)
     */
    private Map<String, Object> details;
}

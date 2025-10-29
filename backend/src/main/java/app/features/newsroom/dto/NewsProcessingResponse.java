package app.features.newsroom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for news processing operations.
 * Contains statistics about articles processed.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsProcessingResponse {
    
    private String status;
    private String message;
    private Integer newArticles;
    private Integer duplicates;
    private Integer errors;
    private Long durationMs;
}

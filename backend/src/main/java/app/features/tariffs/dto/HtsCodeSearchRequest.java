package app.features.tariffs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for searching HTS codes by product description.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to search for HTS codes matching a product description")
public class HtsCodeSearchRequest {

    @NotBlank(message = "Product description is required")
    @Schema(description = "Description of the product to classify", example = "wireless bluetooth headphones with active noise cancellation", required = true)
    private String productDescription;

    @Schema(description = "Optional country code to filter results (ISO3)", example = "USA")
    private String countryCode;

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 50, message = "Limit cannot exceed 50")
    @Schema(description = "Maximum number of results to return", example = "10", defaultValue = "10")
    @Builder.Default
    private Integer limit = 10;

    @Schema(description = "Search method to use", example = "HYBRID", defaultValue = "HYBRID", allowableValues = {
            "VECTOR", "HYBRID", "FULLTEXT" })
    @Builder.Default
    private SearchMethod searchMethod = SearchMethod.HYBRID;

    public enum SearchMethod {
        VECTOR, // Pure vector similarity search
        HYBRID, // Vector search with keyword boosting
        FULLTEXT // PostgreSQL full-text search fallback
    }
}

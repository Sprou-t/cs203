package app.features.tariffs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for HTS code search results with similarity scoring.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "HTS code search result with similarity score")
public class HtsCodeSearchResult {

    @Schema(description = "Internal ID of the HTS code", example = "12345")
    private Long htsCodeId;

    @Schema(description = "HTS code value", example = "8518302000")
    private String htsCode;

    @Schema(description = "Brief description of the product", example = "Headphones and earphones, whether or not combined with a microphone")
    private String briefDescription;

    @Schema(description = "Country code (ISO3)", example = "USA")
    private String countryCode;

    @Schema(description = "Primary quantity unit code", example = "NO")
    private String quantity1Code;

    @Schema(description = "Secondary quantity unit code")
    private String quantity2Code;

    @Schema(description = "Similarity score between 0 and 1, where 1 is perfect match", example = "0.87")
    private Double similarityScore;

    @Schema(description = "Confidence level based on similarity score", example = "HIGH")
    public String getConfidenceLevel() {
        if (similarityScore == null)
            return "UNKNOWN";
        if (similarityScore >= 0.85)
            return "HIGH";
        if (similarityScore >= 0.70)
            return "MEDIUM";
        if (similarityScore >= 0.50)
            return "LOW";
        return "VERY_LOW";
    }

    @Schema(description = "Human-readable match quality explanation")
    public String getMatchExplanation() {
        String confidence = getConfidenceLevel();
        return switch (confidence) {
            case "HIGH" -> "Strong semantic match - recommended classification";
            case "MEDIUM" -> "Good match - verify product details match description";
            case "LOW" -> "Weak match - consider reviewing other results";
            case "VERY_LOW" -> "Poor match - manual classification recommended";
            default -> "Unable to determine match quality";
        };
    }
}

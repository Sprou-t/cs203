package app.features.newsroom.dto;

import app.features.newsroom.utilities.ImpactDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for news impact predictions on calculator results.
 * Contains news article information plus calculated cost impact predictions.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsImpactDTO {
    private Long newsId;
    private String headline;
    private String summary;
    private String userImpact;

    // Impact metrics
    private Integer affectedPercentage;
    private ImpactDirection affectedDirection; // POSITIVE or NEGATIVE
    private String urgencyLevel; // "low", "medium", "high", "urgent"
    private LocalDate effectiveDate;

    // HTS code matching
    private List<String> matchedHtsCodes; // Which HTS codes from news matched the user's product

    // Calculated predictions
    private BigDecimal predictedCostChange; // Dollar amount of predicted change
    private BigDecimal predictedNewCost; // Current cost + predicted change

    // Country info
    private Long importCountryId;
    private String importCountryName;
    private String importCountryIso3;
    private Long exportCountryId;
    private String exportCountryName;
    private String exportCountryIso3;

    // Metadata
    private LocalDateTime createdAt;
}

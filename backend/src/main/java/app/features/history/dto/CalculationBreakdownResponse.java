package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for cost breakdown details.
 * Contains all individual cost components.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Detailed cost breakdown")
public class CalculationBreakdownResponse {

    @Schema(description = "Breakdown ID", example = "1")
    private Long id;

    @Schema(description = "Customs value", example = "50000.00")
    private BigDecimal goodsValue;

    @Schema(description = "Ad valorem duty", example = "3500.00")
    private BigDecimal adValorem;

    @Schema(description = "Specific duty", example = "0.00")
    private BigDecimal specificDuty;

    @Schema(description = "Other duties", example = "0.00")
    private BigDecimal otherDuties;

    @Schema(description = "Merchandise Processing Fee (MPF)", example = "173.20")
    private BigDecimal mpf;

    @Schema(description = "Harbor Maintenance Fee (HMF)", example = "62.50")
    private BigDecimal hmf;

    @Schema(description = "Freight cost", example = "1200.00")
    private BigDecimal freightCost;

    @Schema(description = "Insurance cost", example = "294.75")
    private BigDecimal insuranceCost;

    @Schema(description = "Total duties (sum of ad valorem, specific, and other)", example = "3500.00")
    private BigDecimal totalDuties;

    @Schema(description = "Total customs fees (MPF + HMF)", example = "235.70")
    private BigDecimal totalCustomsFees;

    @Schema(description = "Total logistics costs (freight + insurance)", example = "1494.75")
    private BigDecimal totalLogisticsCosts;
}

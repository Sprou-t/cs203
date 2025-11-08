package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for calculation scenario.
 * Contains scenario details with nested breakdown.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Calculation scenario with cost breakdown")
public class CalculationScenarioResponse {

    @Schema(description = "Scenario ID", example = "1")
    private Long id;

    @Schema(description = "Scenario display name", example = "China → USA (Sea)")
    private String scenarioName;

    @Schema(description = "Is this the best/selected scenario", example = "true")
    private Boolean isBestScenario;

    @Schema(description = "Export country ISO3 code", example = "CHN")
    private String exportCountryIso3;

    @Schema(description = "Export country name", example = "China")
    private String exportCountryName;

    @Schema(description = "Shipping method", example = "sea")
    private String shippingMethod;

    @Schema(description = "Grand total landing cost", example = "55230.45")
    private BigDecimal grandTotal;

    @Schema(description = "Detailed cost breakdown")
    private CalculationBreakdownResponse breakdown;
}

package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for input parameters.
 * Contains all original inputs used for the calculation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Input parameters used for calculation")
public class CalculationInputParamsResponse {

    @Schema(description = "Input params ID", example = "1")
    private Long id;

    @Schema(description = "Quantity of goods", example = "100")
    private BigDecimal quantity;

    @Schema(description = "Goods value/customs value", example = "50000.00")
    private BigDecimal goodsValue;

    @Schema(description = "Weight in kilograms", example = "500")
    private Integer weightKg;

    @Schema(description = "Volume in cubic meters", example = "10")
    private Integer volumeCubicMeters;

    @Schema(description = "Hazardous materials flag", example = "false")
    private Boolean isHazardous;

    @Schema(description = "Refrigeration required flag", example = "false")
    private Boolean isRefrigerated;

    @Schema(description = "Fragile handling required flag", example = "false")
    private Boolean isFragile;

    @Schema(description = "Has any special handling requirements", example = "false")
    private Boolean hasSpecialHandling;

    @Schema(description = "Count of special handling requirements", example = "0")
    private Integer specialHandlingCount;
}

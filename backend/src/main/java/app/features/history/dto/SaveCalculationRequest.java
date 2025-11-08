package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request DTO for saving a new calculation.
 * Contains all data from the calculator including scenarios, breakdowns, and
 * input parameters.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to save a calculation with all scenarios and breakdowns")
public class SaveCalculationRequest {

    @Schema(description = "Optional user-given name for the calculation", example = "Electronics Import Q4 2024")
    @Size(max = 255, message = "Calculation name cannot exceed 255 characters")
    private String calculationName;

    @Schema(description = "Optional notes about the calculation", example = "Comparing sea vs air for urgent delivery")
    private String notes;

    @Schema(description = "Product name", example = "iPhone 15 Pro Max")
    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    private String productName;

    @Schema(description = "HTS code used in calculation", example = "8517.12.00", required = true)
    @NotBlank(message = "HTS code is required")
    @Size(max = 50, message = "HTS code cannot exceed 50 characters")
    private String htsCode;

    @Schema(description = "Import country ISO3 code", example = "USA", required = true)
    @NotBlank(message = "Import country is required")
    @Size(min = 3, max = 3, message = "Import country must be exactly 3 characters")
    private String importCountryIso3;

    @Schema(description = "Input parameters used for calculation", required = true)
    @NotNull(message = "Input parameters are required")
    @Valid
    private InputParamsDto inputParams;

    @Schema(description = "List of scenario alternatives", required = true)
    @NotEmpty(message = "At least one scenario is required")
    @Valid
    private List<ScenarioDto> scenarios;

    @Schema(description = "ID of the best/selected scenario from the list", example = "scenario-1")
    private String bestScenarioExternalId;

    /**
     * Nested DTO for input parameters.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Input parameters for calculation")
    public static class InputParamsDto {

        @Schema(description = "Quantity of goods", example = "100", required = true)
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01", message = "Quantity must be greater than 0")
        private BigDecimal quantity;

        @Schema(description = "Goods value/customs value", example = "50000.00", required = true)
        @NotNull(message = "Goods value is required")
        @DecimalMin(value = "0.01", message = "Goods value must be greater than 0")
        private BigDecimal goodsValue;

        @Schema(description = "Weight in kilograms", example = "500", required = true)
        @NotNull(message = "Weight is required")
        @Min(value = 1, message = "Weight must be at least 1 kg")
        private Integer weightKg;

        @Schema(description = "Volume in cubic meters", example = "10", required = true)
        @NotNull(message = "Volume is required")
        @Min(value = 1, message = "Volume must be at least 1 cubic meter")
        private Integer volumeCubicMeters;

        @Schema(description = "Hazardous materials flag", example = "false")
        @NotNull(message = "Hazardous flag is required")
        private Boolean isHazardous;

        @Schema(description = "Refrigeration required flag", example = "false")
        @NotNull(message = "Refrigerated flag is required")
        private Boolean isRefrigerated;

        @Schema(description = "Fragile handling required flag", example = "false")
        @NotNull(message = "Fragile flag is required")
        private Boolean isFragile;
    }

    /**
     * Nested DTO for scenario.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Scenario alternative (export country + shipping method)")
    public static class ScenarioDto {

        @Schema(description = "External scenario ID from frontend", example = "scenario-1", required = true)
        @NotBlank(message = "Scenario ID is required")
        private String externalId;

        @Schema(description = "Scenario display name", example = "China → USA (Sea)", required = true)
        @NotBlank(message = "Scenario name is required")
        @Size(max = 255, message = "Scenario name cannot exceed 255 characters")
        private String scenarioName;

        @Schema(description = "Export country ISO3 code", example = "CHN", required = true)
        @NotBlank(message = "Export country is required")
        @Size(min = 3, max = 3, message = "Export country must be exactly 3 characters")
        private String exportCountryIso3;

        @Schema(description = "Shipping method", example = "sea", required = true, allowableValues = { "sea", "air",
                "land" })
        @NotBlank(message = "Shipping method is required")
        @Pattern(regexp = "^(sea|air|land)$", message = "Shipping method must be 'sea', 'air', or 'land'")
        private String shippingMethod;

        @Schema(description = "Grand total landing cost", example = "55230.45", required = true)
        @NotNull(message = "Grand total is required")
        @DecimalMin(value = "0.00", message = "Grand total cannot be negative")
        private BigDecimal grandTotal;

        @Schema(description = "Cost breakdown for this scenario", required = true)
        @NotNull(message = "Breakdown is required")
        @Valid
        private BreakdownDto breakdown;
    }

    /**
     * Nested DTO for cost breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Detailed cost breakdown")
    public static class BreakdownDto {

        @Schema(description = "Customs value", example = "50000.00", required = true)
        @NotNull(message = "Goods value is required")
        @DecimalMin(value = "0.00", message = "Goods value cannot be negative")
        private BigDecimal goodsValue;

        @Schema(description = "Ad valorem duty", example = "3500.00")
        @DecimalMin(value = "0.00", message = "Ad valorem cannot be negative")
        private BigDecimal adValorem;

        @Schema(description = "Specific duty", example = "0.00")
        @DecimalMin(value = "0.00", message = "Specific duty cannot be negative")
        private BigDecimal specificDuty;

        @Schema(description = "Other duties", example = "0.00")
        @DecimalMin(value = "0.00", message = "Other duties cannot be negative")
        private BigDecimal otherDuties;

        @Schema(description = "Merchandise Processing Fee (MPF)", example = "173.20")
        @DecimalMin(value = "0.00", message = "MPF cannot be negative")
        private BigDecimal mpf;

        @Schema(description = "Harbor Maintenance Fee (HMF)", example = "62.50")
        @DecimalMin(value = "0.00", message = "HMF cannot be negative")
        private BigDecimal hmf;

        @Schema(description = "Freight cost", example = "1200.00")
        @DecimalMin(value = "0.00", message = "Freight cost cannot be negative")
        private BigDecimal freightCost;

        @Schema(description = "Insurance cost", example = "294.75")
        @DecimalMin(value = "0.00", message = "Insurance cost cannot be negative")
        private BigDecimal insuranceCost;
    }
}

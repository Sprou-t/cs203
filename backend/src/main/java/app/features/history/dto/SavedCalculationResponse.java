package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for complete saved calculation.
 * Contains all details including scenarios, breakdowns, and input parameters.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Complete saved calculation with all details")
public class SavedCalculationResponse {

    @Schema(description = "Calculation ID", example = "1")
    private Long id;

    @Schema(description = "Calculation name", example = "Electronics Import Q4 2024")
    private String calculationName;

    @Schema(description = "Notes", example = "Comparing sea vs air for urgent delivery")
    private String notes;

    @Schema(description = "Product name", example = "iPhone 15 Pro Max")
    private String productName;

    @Schema(description = "HTS code", example = "8517.12.00")
    private String htsCode;

    @Schema(description = "Import country ISO3 code", example = "USA")
    private String importCountryIso3;

    @Schema(description = "Import country name", example = "United States")
    private String importCountryName;

    @Schema(description = "Best scenario ID", example = "1")
    private Long bestScenarioId;

    @Schema(description = "List of all scenario alternatives")
    private List<CalculationScenarioResponse> scenarios;

    @Schema(description = "Input parameters used for calculation")
    private CalculationInputParamsResponse inputParams;

    @Schema(description = "Creation timestamp", example = "2024-11-08T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-11-08T14:22:00")
    private LocalDateTime updatedAt;
}

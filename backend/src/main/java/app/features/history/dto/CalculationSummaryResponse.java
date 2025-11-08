package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for calculation summary (lightweight version for lists).
 * Contains essential information without nested details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Calculation summary for list views")
public class CalculationSummaryResponse {

    @Schema(description = "Calculation ID", example = "1")
    private Long id;

    @Schema(description = "Calculation name", example = "Electronics Import Q4 2024")
    private String calculationName;

    @Schema(description = "Product name", example = "iPhone 15 Pro Max")
    private String productName;

    @Schema(description = "HTS code", example = "8517.12.00")
    private String htsCode;

    @Schema(description = "Import country ISO3 code", example = "USA")
    private String importCountryIso3;

    @Schema(description = "Import country name", example = "United States")
    private String importCountryName;

    @Schema(description = "Best scenario name", example = "China → USA (Sea)")
    private String bestScenarioName;

    @Schema(description = "Best scenario grand total", example = "55230.45")
    private BigDecimal bestScenarioTotal;

    @Schema(description = "Number of scenarios compared", example = "3")
    private Integer scenarioCount;

    @Schema(description = "Creation timestamp", example = "2024-11-08T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-11-08T14:22:00")
    private LocalDateTime updatedAt;
}

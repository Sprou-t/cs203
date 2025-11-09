package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for dashboard statistics.
 * Contains aggregated metrics for user's calculation history.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dashboard statistics for calculation history")
public class CalculationStatsResponse {

    @Schema(description = "Total number of saved calculations", example = "24")
    private Long totalCalculations;

    @Schema(description = "Percentage change in calculations compared to previous period", example = "+12.5")
    private BigDecimal calculationsChangePercent;

    @Schema(description = "Total duties calculated (sum of all best scenarios)", example = "145230.50")
    private BigDecimal totalDutiesCalculated;

    @Schema(description = "Percentage change in duties calculated compared to previous period", example = "+8.3")
    private BigDecimal dutiesChangePercent;

    @Schema(description = "Number of unique export countries used", example = "12")
    private Long uniqueCountriesCount;

    @Schema(description = "Percentage change in unique countries compared to previous period", example = "+25.0")
    private BigDecimal countriesChangePercent;

    @Schema(description = "Recent activity (latest calculations)")
    private List<RecentActivityItem> recentActivity;

    @Schema(description = "Shipping method usage statistics")
    private Map<String, Long> shippingMethodStats;

    @Schema(description = "Top export countries by usage")
    private List<CountryUsageStat> topExportCountries;

    /**
     * Nested DTO for recent activity item.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Recent activity item")
    public static class RecentActivityItem {

        @Schema(description = "Calculation ID", example = "1")
        private Long id;

        @Schema(description = "Action description", example = "Calculated tariff for iPhone 15 Pro Max")
        private String action;

        @Schema(description = "Product name", example = "iPhone 15 Pro Max")
        private String productName;

        @Schema(description = "Best scenario route", example = "China → USA (Sea)")
        private String route;

        @Schema(description = "Total amount", example = "55230.45")
        private BigDecimal amount;

        @Schema(description = "Time ago", example = "2 hours ago")
        private String timeAgo;

        @Schema(description = "Status", example = "completed")
        private String status;
    }

    /**
     * Nested DTO for country usage statistics.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Country usage statistics")
    public static class CountryUsageStat {

        @Schema(description = "Country name", example = "China")
        private String countryName;

        @Schema(description = "Country ISO3 code", example = "CHN")
        private String countryIso3;

        @Schema(description = "Usage count", example = "15")
        private Long usageCount;

        @Schema(description = "Average cost", example = "48500.00")
        private BigDecimal avgCost;
    }
}

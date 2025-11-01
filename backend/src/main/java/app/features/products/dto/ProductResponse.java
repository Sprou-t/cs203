package app.features.products.dto;

import app.features.products.Product;
import app.features.tariffs.entities.HtsCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for saved product information.
 * Includes embedded HTS code details for frontend convenience.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response containing saved product details")
public class ProductResponse {

    @Schema(description = "Product ID", example = "1")
    private Long id;

    @Schema(description = "User-defined product name", example = "iPhone 15 Pro Max")
    private String name;

    @Schema(description = "Optional notes about the product", example = "512GB model, Space Black")
    private String notes;

    @Schema(description = "HTS code details")
    private HtsCodeInfo htsCode;

    @Schema(description = "Import country ID", example = "840")
    private Long importCountryId;

    @Schema(description = "Import country ISO3 code", example = "USA")
    private String importCountryIso3;

    @Schema(description = "Export country ID", example = "156")
    private Long exportCountryId;

    @Schema(description = "Export country ISO3 code", example = "CHN")
    private String exportCountryIso3;

    @Schema(description = "Weight in kilograms", example = "100")
    private Integer weightKg;

    @Schema(description = "Volume in cubic meters", example = "5")
    private Integer volumeCubicMeters;

    @Schema(description = "Monetary value of the goods", example = "15000.50")
    private BigDecimal goodsValue;

    @Schema(description = "Creation timestamp", example = "2024-10-30T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-10-30T14:22:00")
    private LocalDateTime updatedAt;

    /**
     * Nested DTO for HTS code information.
     * Provides essential HTS code details without full entity complexity.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "HTS code information")
    public static class HtsCodeInfo {
        @Schema(description = "HTS code ID", example = "12345")
        private Long id;

        @Schema(description = "HTS code value", example = "8517.12.00")
        private String htsCode;

        @Schema(description = "Brief description of the HTS code", example = "Telephones for cellular networks")
        private String briefDescription;

        @Schema(description = "Country code", example = "USA")
        private String countryCode;

        /**
         * Create HtsCodeInfo from HtsCode entity.
         */
        public static HtsCodeInfo fromEntity(HtsCode htsCode) {
            if (htsCode == null) {
                return null;
            }
            return HtsCodeInfo.builder()
                    .id(htsCode.getId())
                    .htsCode(htsCode.getHtsCode())
                    .briefDescription(htsCode.getBriefDescription())
                    .countryCode(htsCode.getCountryCode())
                    .build();
        }
    }

    /**
     * Convert Product entity to ProductResponse DTO.
     *
     * @param product The product entity
     * @return ProductResponse DTO
     */
    public static ProductResponse fromEntity(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .notes(product.getNotes())
                .htsCode(HtsCodeInfo.fromEntity(product.getHtsCode()))
                .importCountryId(product.getImportCountryId())
                .exportCountryId(product.getExportCountryId())
                .weightKg(product.getWeightKg())
                .volumeCubicMeters(product.getVolumeCubicMeters())
                .goodsValue(product.getGoodsValue())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}

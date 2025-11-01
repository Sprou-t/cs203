package app.features.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating a new saved product.
 * Only HTS code ID is required; all other fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new saved product")
public class CreateProductRequest {

    @Schema(description = "User-defined name for the product", example = "iPhone 15 Pro Max")
    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    private String name;

    @Schema(description = "Optional notes about the product", example = "512GB model, Space Black")
    private String notes;

    @Schema(description = "HTS code ID (required)", example = "12345", required = true)
    @NotNull(message = "HTS code ID is required")
    @Positive(message = "HTS code ID must be positive")
    private Long htsCodeId;

    @Schema(description = "Import/destination country ID", example = "840")
    @Positive(message = "Import country ID must be positive")
    private Long importCountryId;

    @Schema(description = "Export/origin country ID", example = "156")
    @Positive(message = "Export country ID must be positive")
    private Long exportCountryId;

    @Schema(description = "Weight in kilograms", example = "100")
    @Positive(message = "Weight must be positive")
    private Integer weightKg;

    @Schema(description = "Volume in cubic meters", example = "5")
    @Positive(message = "Volume must be positive")
    private Integer volumeCubicMeters;

    @Schema(description = "Monetary value of the goods", example = "15000.50")
    @DecimalMin(value = "0.0", inclusive = false, message = "Goods value must be greater than 0")
    private BigDecimal goodsValue;
}

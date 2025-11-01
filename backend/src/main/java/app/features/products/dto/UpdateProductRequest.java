package app.features.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for updating an existing saved product.
 * All fields are optional - only provided fields will be updated.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update an existing saved product")
public class UpdateProductRequest {

    @Schema(description = "User-defined name for the product", example = "iPhone 15 Pro Max")
    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    private String name;

    @Schema(description = "Optional notes about the product", example = "Updated to 1TB model")
    private String notes;

    @Schema(description = "HTS code ID", example = "12345")
    @Positive(message = "HTS code ID must be positive")
    private Long htsCodeId;

    @Schema(description = "Import/destination country ISO3 code", example = "USA")
    @Size(min = 3, max = 3, message = "Country code must be exactly 3 characters")
    private String importCountryIso3;

    @Schema(description = "Export/origin country ISO3 code", example = "CHN")
    @Size(min = 3, max = 3, message = "Country code must be exactly 3 characters")
    private String exportCountryIso3;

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

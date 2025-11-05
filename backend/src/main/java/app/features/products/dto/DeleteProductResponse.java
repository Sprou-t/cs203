package app.features.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for product deletion confirmation.
 * Provides feedback to the frontend about the deletion operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response confirming product deletion")
public class DeleteProductResponse {

    @Schema(description = "Success message", example = "Product deleted successfully")
    private String message;

    @Schema(description = "ID of the deleted product", example = "123")
    private Long productId;

    @Schema(description = "Name of the deleted product (if available)", example = "iPhone 15 Pro Max")
    private String productName;

    /**
     * Create a simple success response.
     */
    public static DeleteProductResponse success(Long productId) {
        return DeleteProductResponse.builder()
                .message("Product deleted successfully")
                .productId(productId)
                .build();
    }

    /**
     * Create a detailed success response with product name.
     */
    public static DeleteProductResponse success(Long productId, String productName) {
        return DeleteProductResponse.builder()
                .message("Product deleted successfully")
                .productId(productId)
                .productName(productName)
                .build();
    }
}

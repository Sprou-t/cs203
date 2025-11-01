package app.features.products.controllers;

import app.features.products.dto.CreateProductRequest;
import app.features.products.dto.DeleteProductResponse;
import app.features.products.dto.ProductResponse;
import app.features.products.dto.UpdateProductRequest;
import app.features.products.services.ProductService;
import app.utilities.constants.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing saved products.
 * Provides CRUD operations for users to save and reuse product configurations.
 */
@RestController
@RequestMapping(ApiConstants.BASE_PATH + "/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing saved product configurations")
public class ProductController {

    private final ProductService productService;

    /**
     * Create a new saved product.
     */
    @PostMapping
    @Operation(summary = "Create a new saved product", description = "Save a product configuration (HTS code, countries, specifications) for reuse in calculations. Only HTS code ID is required.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product created successfully", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or validation error"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "HTS code not found")
    })
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        log.info("POST /products - Creating new product");
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all saved products for the current user.
     */
    @GetMapping
    @Operation(summary = "Get all saved products", description = "Retrieve all saved products for the authenticated user, ordered by creation date (newest first)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        log.info("GET /products - Fetching all products for current user");
        List<ProductResponse> products = productService.getAllUserProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get a specific saved product by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve a specific saved product by its ID. User must own the product.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product retrieved successfully", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Product not found or access denied")
    })
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id) {
        log.info("GET /products/{} - Fetching product by ID", id);
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Update an existing saved product.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a saved product", description = "Update an existing saved product. Only provided fields will be updated. User must own the product.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or validation error"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Product or HTS code not found, or access denied")
    })
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        log.info("PUT /products/{} - Updating product", id);
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a saved product.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a saved product", description = "Permanently delete a saved product. User must own the product.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product deleted successfully", content = @Content(schema = @Schema(implementation = DeleteProductResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Product not found or access denied")
    })
    public ResponseEntity<DeleteProductResponse> deleteProduct(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id) {
        log.info("DELETE /products/{} - Deleting product", id);
        DeleteProductResponse response = productService.deleteProduct(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get count of saved products for the current user.
     */
    @GetMapping("/count")
    @Operation(summary = "Get product count", description = "Get the total number of saved products for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Count retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<Long> getProductCount() {
        log.info("GET /products/count - Fetching product count");
        long count = productService.getUserProductCount();
        return ResponseEntity.ok(count);
    }

    /**
     * Get products by HTS code.
     */
    @GetMapping("/by-hts-code/{htsCodeId}")
    @Operation(summary = "Get products by HTS code", description = "Retrieve all saved products using a specific HTS code for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<List<ProductResponse>> getProductsByHtsCode(
            @Parameter(description = "HTS Code ID", required = true) @PathVariable Long htsCodeId) {
        log.info("GET /products/by-hts-code/{} - Fetching products by HTS code", htsCodeId);
        List<ProductResponse> products = productService.getProductsByHtsCode(htsCodeId);
        return ResponseEntity.ok(products);
    }
}

package app.features.products.services;

import app.exceptions.ResourceNotFoundException;
import app.features.products.Product;
import app.features.products.dto.CreateProductRequest;
import app.features.products.dto.DeleteProductResponse;
import app.features.products.dto.ProductResponse;
import app.features.products.dto.UpdateProductRequest;
import app.features.products.repositories.ProductRepository;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.utilities.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing saved products.
 * Handles business logic and ensures user ownership validation.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final HtsCodeRepository htsCodeRepository;
    private final CountryRepository countryRepository;

    /**
     * Helper method to convert Product entity to ProductResponse with ISO3 codes.
     */
    private ProductResponse toProductResponse(Product product) {
        ProductResponse response = ProductResponse.fromEntity(product);
        
        // Populate ISO3 codes for import and export countries
        if (product.getImportCountryId() != null) {
            countryRepository.findById(product.getImportCountryId())
                    .ifPresent(country -> response.setImportCountryIso3(country.getIso3()));
        }
        if (product.getExportCountryId() != null) {
            countryRepository.findById(product.getExportCountryId())
                    .ifPresent(country -> response.setExportCountryIso3(country.getIso3()));
        }
        
        return response;
    }

    /**
     * Helper method to convert ISO3 country code to country ID.
     * Returns null if ISO3 is null or empty, or if country not found.
     */
    private Long convertIso3ToCountryId(String iso3) {
        if (iso3 == null || iso3.trim().isEmpty()) {
            return null;
        }
        return countryRepository.findByIso3(iso3)
                .map(country -> country.getId())
                .orElse(null);
    }

    /**
     * Create a new saved product for the current user.
     *
     * @param request The product creation request
     * @return The created product response
     * @throws ResourceNotFoundException if HTS code not found
     */
    public ProductResponse createProduct(CreateProductRequest request) {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.info("Creating product for user: {}", currentUserId);

        // Validate HTS code exists
        HtsCode htsCode = htsCodeRepository.findById(request.getHtsCodeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "HTS code not found with ID: " + request.getHtsCodeId()));

        // Convert ISO3 codes to country IDs
        Long importCountryId = convertIso3ToCountryId(request.getImportCountryIso3());
        Long exportCountryId = convertIso3ToCountryId(request.getExportCountryIso3());

        log.debug("Converted ISO3 codes - import: {} -> {}, export: {} -> {}", 
                request.getImportCountryIso3(), importCountryId, 
                request.getExportCountryIso3(), exportCountryId);

        // Create product entity
        Product product = Product.builder()
                .clerkUserId(currentUserId)
                .name(request.getName())
                .notes(request.getNotes())
                .htsCode(htsCode)
                .importCountryId(importCountryId)
                .exportCountryId(exportCountryId)
                .weightKg(request.getWeightKg())
                .volumeCubicMeters(request.getVolumeCubicMeters())
                .goodsValue(request.getGoodsValue())
                .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {} for user: {}", savedProduct.getId(), currentUserId);

        return toProductResponse(savedProduct);
    }

    /**
     * Get all products for the current user.
     *
     * @return List of user's products (newest first)
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllUserProducts() {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.debug("Fetching all products for user: {}", currentUserId);

        List<Product> products = productRepository.findByClerkUserIdOrderByCreatedAtDesc(currentUserId);
        log.info("Found {} products for user: {}", products.size(), currentUserId);

        return products.stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific product by ID.
     * Verifies user ownership.
     *
     * @param productId The product ID
     * @return The product response
     * @throws ResourceNotFoundException if product not found or user doesn't own it
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.debug("Fetching product ID: {} for user: {}", productId, currentUserId);

        Product product = productRepository.findByIdAndClerkUserId(productId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId + " or access denied"));

        return toProductResponse(product);
    }

    /**
     * Update an existing product.
     * Only updates fields that are provided (non-null).
     * Verifies user ownership.
     *
     * @param productId The product ID
     * @param request   The update request
     * @return The updated product response
     * @throws ResourceNotFoundException if product or HTS code not found
     */
    public ProductResponse updateProduct(Long productId, UpdateProductRequest request) {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.info("Updating product ID: {} for user: {}", productId, currentUserId);
        log.info("Update request - importCountryIso3: {}, exportCountryIso3: {}, name: {}", 
                request.getImportCountryIso3(), request.getExportCountryIso3(), request.getName());

        // Find product and verify ownership
        Product product = productRepository.findByIdAndClerkUserId(productId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId + " or access denied"));

        // Update fields if provided
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getNotes() != null) {
            product.setNotes(request.getNotes());
        }
        if (request.getHtsCodeId() != null) {
            HtsCode htsCode = htsCodeRepository.findById(request.getHtsCodeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "HTS code not found with ID: " + request.getHtsCodeId()));
            product.setHtsCode(htsCode);
        }
        
        // Convert ISO3 codes to country IDs and update
        // Frontend always sends these fields (null or ISO3), so we always update them
        Long importCountryId = convertIso3ToCountryId(request.getImportCountryIso3());
        Long exportCountryId = convertIso3ToCountryId(request.getExportCountryIso3());
        
        log.debug("Converted ISO3 codes - import: {} -> {}, export: {} -> {}", 
                request.getImportCountryIso3(), importCountryId, 
                request.getExportCountryIso3(), exportCountryId);
        
        product.setImportCountryId(importCountryId);
        product.setExportCountryId(exportCountryId);
        
        if (request.getWeightKg() != null) {
            product.setWeightKg(request.getWeightKg());
        }
        if (request.getVolumeCubicMeters() != null) {
            product.setVolumeCubicMeters(request.getVolumeCubicMeters());
        }
        if (request.getGoodsValue() != null) {
            product.setGoodsValue(request.getGoodsValue());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Product ID: {} updated successfully for user: {}", productId, currentUserId);

        return toProductResponse(updatedProduct);
    }

    /**
     * Delete a product.
     * Verifies user ownership before deletion.
     *
     * @param productId The product ID
     * @return DeleteProductResponse with confirmation details
     * @throws ResourceNotFoundException if product not found or user doesn't own it
     */
    public DeleteProductResponse deleteProduct(Long productId) {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.info("Deleting product ID: {} for user: {}", productId, currentUserId);

        // Verify product exists and user owns it
        Product product = productRepository.findByIdAndClerkUserId(productId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId + " or access denied"));

        String productName = product.getName();
        productRepository.delete(product);
        log.info("Product ID: {} deleted successfully for user: {}", productId, currentUserId);

        return DeleteProductResponse.success(productId, productName);
    }

    /**
     * Get count of products for the current user.
     *
     * @return Number of products owned by user
     */
    @Transactional(readOnly = true)
    public long getUserProductCount() {
        String currentUserId = AuthUtils.getCurrentUserId();
        long count = productRepository.countByClerkUserId(currentUserId);
        log.debug("User {} has {} saved products", currentUserId, count);
        return count;
    }

    /**
     * Get products by HTS code for the current user.
     * Useful for finding all saved products using the same HTS code.
     *
     * @param htsCodeId The HTS code ID
     * @return List of products with the specified HTS code
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByHtsCode(Long htsCodeId) {
        String currentUserId = AuthUtils.getCurrentUserId();
        log.debug("Fetching products with HTS code ID: {} for user: {}", htsCodeId, currentUserId);

        List<Product> products = productRepository.findByHtsCodeIdAndClerkUserId(htsCodeId, currentUserId);

        return products.stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }
}

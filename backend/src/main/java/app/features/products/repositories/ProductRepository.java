package app.features.products.repositories;

import app.features.products.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Product entity.
 * Provides data access methods with user ownership filtering.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find all products belonging to a specific user.
     * Results are ordered by creation date (newest first).
     *
     * @param clerkUserId The Clerk user ID
     * @return List of products owned by the user
     */
    List<Product> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Find a specific product by ID and verify ownership.
     * This ensures users can only access their own products.
     *
     * @param id          The product ID
     * @param clerkUserId The Clerk user ID
     * @return Optional containing the product if found and owned by user
     */
    Optional<Product> findByIdAndClerkUserId(Long id, String clerkUserId);

    /**
     * Count total products for a specific user.
     *
     * @param clerkUserId The Clerk user ID
     * @return Number of products owned by the user
     */
    long countByClerkUserId(String clerkUserId);

    /**
     * Check if a product exists and is owned by the specified user.
     *
     * @param id          The product ID
     * @param clerkUserId The Clerk user ID
     * @return true if product exists and is owned by user
     */
    boolean existsByIdAndClerkUserId(Long id, String clerkUserId);

    /**
     * Find products by HTS code ID for a specific user.
     * Useful for showing all saved products using the same HTS code.
     *
     * @param htsCodeId   The HTS code ID
     * @param clerkUserId The Clerk user ID
     * @return List of products with the specified HTS code
     */
    @Query("SELECT p FROM Product p WHERE p.htsCode.id = :htsCodeId AND p.clerkUserId = :clerkUserId")
    List<Product> findByHtsCodeIdAndClerkUserId(@Param("htsCodeId") Long htsCodeId,
            @Param("clerkUserId") String clerkUserId);
}

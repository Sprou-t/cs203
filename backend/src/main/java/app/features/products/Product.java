package app.features.products;

import app.features.tariffs.entities.HtsCode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a saved product for a user.
 * Users can save product details (including HTS code, country, and
 * specifications)
 * for quick reuse in calculations without re-entering data.
 */
@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_clerk_user_id", columnList = "clerk_user_id"),
        @Index(name = "idx_products_hts_code_id", columnList = "hts_code_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long id;

    /**
     * Clerk user ID who owns this product.
     * Required field - every product must belong to a user.
     */
    @Column(name = "clerk_user_id", nullable = false, length = 100)
    private String clerkUserId;

    /**
     * User's custom name for the product.
     * Optional - user can name their saved products for easy identification.
     */
    @Column(name = "name", length = 255)
    private String name;

    /**
     * Optional notes about the product.
     * Can contain any additional information the user wants to remember.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * The HTS code associated with this product.
     * Required field - HTS code is mandatory for tariff calculations.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hts_code_id", nullable = false)
    private HtsCode htsCode;

    /**
     * The import country ID for this product.
     * Optional - represents the destination/import country.
     */
    @Column(name = "import_country_id")
    private Long importCountryId;

    /**
     * The export country ID for this product.
     * Optional - represents the origin/export country.
     */
    @Column(name = "export_country_id")
    private Long exportCountryId;

    /**
     * Weight of the product in kilograms.
     * Optional - used in freight and shipping calculations.
     */
    @Column(name = "weight_kg")
    private Integer weightKg;

    /**
     * Volume of the product in cubic meters.
     * Optional - used in freight and shipping calculations.
     */
    @Column(name = "volume_cubic_meters")
    private Integer volumeCubicMeters;

    /**
     * Monetary value of the goods.
     * Optional - used in customs, insurance, and tariff calculations.
     * Uses BigDecimal for precise monetary calculations.
     */
    @Column(name = "goods_value", precision = 19, scale = 4)
    private BigDecimal goodsValue;

    /**
     * Timestamp when the product was created.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the product was last updated.
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

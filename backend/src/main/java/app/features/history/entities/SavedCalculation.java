package app.features.history.entities;

import app.features.tariffs.entities.Country;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a saved tariff calculation session.
 * Users can save their complete calculation results including multiple
 * scenarios,
 * cost breakdowns, and input parameters for future reference and comparison.
 */
@Entity
@Table(name = "saved_calculations", indexes = {
        @Index(name = "idx_saved_calculations_user_created", columnList = "clerk_user_id, created_at"),
        @Index(name = "idx_saved_calculations_hts", columnList = "hts_code"),
        @Index(name = "idx_saved_calculations_created_at", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "calculation_id")
    private Long id;

    /**
     * Clerk user ID who owns this calculation.
     * Required field - every calculation must belong to a user.
     */
    @Column(name = "clerk_user_id", nullable = false, length = 100)
    private String clerkUserId;

    /**
     * User-defined name for the calculation.
     * Optional - helps users identify and organize their saved calculations.
     */
    @Column(name = "calculation_name", length = 255)
    private String calculationName;

    /**
     * Optional notes about the calculation.
     * Can contain context, decisions made, or any relevant information.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Product name for display purposes.
     * Optional - provides human-readable context.
     */
    @Column(name = "product_name", length = 255)
    private String productName;

    /**
     * HTS code used in the calculation.
     * Required - fundamental to tariff calculations.
     * Stored as string for flexibility (not FK to avoid tight coupling).
     */
    @Column(name = "hts_code", nullable = false, length = 50)
    private String htsCode;

    /**
     * Import/destination country for the calculation.
     * Required - defines the destination market.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_country_id", nullable = false)
    private Country importCountry;

    /**
     * Reference to the best/selected scenario from the comparison.
     * Optional - may be null if user hasn't selected a preferred scenario.
     * Uses lazy loading to avoid circular fetch issues.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "best_scenario_id")
    private CalculationScenario bestScenario;

    /**
     * List of scenario alternatives that were compared.
     * Each scenario represents a different trade route (export country + shipping
     * method).
     * Cascade ALL ensures scenarios are saved/deleted with the calculation.
     * orphanRemoval ensures deleted scenarios are removed from database.
     */
    @OneToMany(mappedBy = "savedCalculation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CalculationScenario> scenarios = new ArrayList<>();

    /**
     * Original input parameters used for the calculation.
     * Allows users to re-edit and recalculate with modified values.
     * Cascade ALL ensures input params are saved/deleted with the calculation.
     */
    @OneToOne(mappedBy = "savedCalculation", cascade = CascadeType.ALL, orphanRemoval = true)
    private CalculationInputParams inputParams;

    /**
     * Timestamp when the calculation was created.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the calculation was last updated.
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Helper method to add a scenario to this calculation.
     * Maintains bidirectional relationship consistency.
     *
     * @param scenario The scenario to add
     */
    public void addScenario(CalculationScenario scenario) {
        scenarios.add(scenario);
        scenario.setSavedCalculation(this);
    }

    /**
     * Helper method to remove a scenario from this calculation.
     * Maintains bidirectional relationship consistency.
     *
     * @param scenario The scenario to remove
     */
    public void removeScenario(CalculationScenario scenario) {
        scenarios.remove(scenario);
        scenario.setSavedCalculation(null);
    }

    /**
     * Helper method to set input parameters for this calculation.
     * Maintains bidirectional relationship consistency.
     *
     * @param params The input parameters to set
     */
    public void setInputParams(CalculationInputParams params) {
        this.inputParams = params;
        if (params != null) {
            params.setSavedCalculation(this);
        }
    }
}

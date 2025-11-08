package app.features.history.entities;

import app.features.tariffs.entities.Country;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity representing a single scenario alternative within a saved calculation.
 * Each scenario represents a unique combination of export country and shipping
 * method
 * with its own cost calculation and breakdown.
 */
@Entity
@Table(name = "calculation_scenarios", indexes = {
        @Index(name = "idx_calculation_scenarios_saved_calc", columnList = "saved_calculation_id"),
        @Index(name = "idx_calculation_scenarios_best", columnList = "saved_calculation_id, is_best_scenario"),
        @Index(name = "idx_calculation_scenarios_export_country", columnList = "export_country_id"),
        @Index(name = "idx_calculation_scenarios_shipping_method", columnList = "shipping_method")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculationScenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scenario_id")
    private Long id;

    /**
     * Reference to the parent saved calculation.
     * Required - every scenario belongs to a calculation.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saved_calculation_id", nullable = false)
    private SavedCalculation savedCalculation;

    /**
     * Display name for the scenario.
     * Example: "China → USA (Sea)" or "Vietnam → USA (Air)"
     * Required for user-friendly identification.
     */
    @Column(name = "scenario_name", nullable = false, length = 255)
    private String scenarioName;

    /**
     * Flag indicating if this is the best/selected scenario.
     * Only one scenario per calculation should have this as true.
     * Used for quick identification of the recommended route.
     */
    @Column(name = "is_best_scenario", nullable = false)
    @Builder.Default
    private Boolean isBestScenario = false;

    /**
     * Export/origin country for this scenario.
     * Required - defines the source of goods.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "export_country_id", nullable = false)
    private Country exportCountry;

    /**
     * Shipping method for this scenario.
     * Values: "sea", "air", "land"
     * Required - affects freight costs and transit times.
     */
    @Column(name = "shipping_method", nullable = false, length = 50)
    private String shippingMethod;

    /**
     * Grand total landing cost for this scenario.
     * Includes all duties, fees, freight, insurance, etc.
     * This is the primary comparison metric between scenarios.
     */
    @Column(name = "grand_total", nullable = false, precision = 19, scale = 4)
    private BigDecimal grandTotal;

    /**
     * Detailed cost breakdown for this scenario.
     * One-to-one relationship with CalculationBreakdown.
     * Cascade ALL ensures breakdown is saved/deleted with scenario.
     */
    @OneToOne(mappedBy = "scenario", cascade = CascadeType.ALL, orphanRemoval = true)
    private CalculationBreakdown breakdown;

    /**
     * Helper method to set the breakdown for this scenario.
     * Maintains bidirectional relationship consistency.
     *
     * @param breakdown The breakdown to set
     */
    public void setBreakdown(CalculationBreakdown breakdown) {
        this.breakdown = breakdown;
        if (breakdown != null) {
            breakdown.setScenario(this);
        }
    }

    /**
     * Get the export country ISO3 code for convenience.
     *
     * @return ISO3 code or null if export country is not loaded
     */
    public String getExportCountryIso3() {
        return exportCountry != null ? exportCountry.getIso3() : null;
    }

    /**
     * Get the export country name for convenience.
     *
     * @return Country name or null if export country is not loaded
     */
    public String getExportCountryName() {
        return exportCountry != null ? exportCountry.getCountry() : null;
    }
}

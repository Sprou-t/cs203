package app.features.history.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity representing the original input parameters used for a calculation.
 * Stores all user inputs to enable re-editing and recalculation with modified
 * values.
 * Allows users to adjust parameters and see how results change.
 */
@Entity
@Table(name = "calculation_input_params", indexes = {
        @Index(name = "idx_calculation_input_params_saved_calc", columnList = "saved_calculation_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculationInputParams {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "param_id")
    private Long id;

    /**
     * Reference to the parent saved calculation.
     * Required - every set of input params belongs to a calculation.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saved_calculation_id", nullable = false)
    private SavedCalculation savedCalculation;

    /**
     * Quantity of goods.
     * Required - Step 3 of calculation flow.
     * Used for specific duty calculations and overall cost scaling.
     */
    @Column(name = "quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    /**
     * Monetary value of goods (customs value).
     * Required - Step 3 of calculation flow.
     * Used for ad valorem duty and insurance calculations.
     */
    @Column(name = "goods_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal goodsValue;

    /**
     * Weight in kilograms.
     * Required - Step 4 of calculation flow.
     * Critical for freight cost calculations.
     */
    @Column(name = "weight_kg", nullable = false)
    private Integer weightKg;

    /**
     * Volume in cubic meters.
     * Required - Step 4 of calculation flow.
     * Critical for freight cost calculations (volumetric weight).
     */
    @Column(name = "volume_cubic_meters", nullable = false)
    private Integer volumeCubicMeters;

    /**
     * Flag indicating if goods are hazardous materials.
     * Affects freight surcharges and handling requirements.
     * Default false.
     */
    @Column(name = "is_hazardous", nullable = false)
    @Builder.Default
    private Boolean isHazardous = false;

    /**
     * Flag indicating if goods require refrigeration.
     * Affects freight surcharges and shipping options.
     * Default false.
     */
    @Column(name = "is_refrigerated", nullable = false)
    @Builder.Default
    private Boolean isRefrigerated = false;

    /**
     * Flag indicating if goods are fragile.
     * Affects freight surcharges and handling requirements.
     * Default false.
     */
    @Column(name = "is_fragile", nullable = false)
    @Builder.Default
    private Boolean isFragile = false;

    /**
     * Check if any special handling flags are set.
     *
     * @return true if any special handling is required
     */
    public boolean hasSpecialHandling() {
        return isHazardous || isRefrigerated || isFragile;
    }

    /**
     * Get count of special handling requirements.
     *
     * @return Number of special handling flags set
     */
    public int getSpecialHandlingCount() {
        int count = 0;
        if (isHazardous)
            count++;
        if (isRefrigerated)
            count++;
        if (isFragile)
            count++;
        return count;
    }
}

package app.features.history.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity representing the detailed cost breakdown for a calculation scenario.
 * Contains all individual cost components that sum up to the grand total,
 * allowing users to see exactly where costs come from.
 */
@Entity
@Table(name = "calculation_breakdowns", indexes = {
        @Index(name = "idx_calculation_breakdowns_scenario", columnList = "scenario_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculationBreakdown {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "breakdown_id")
    private Long id;

    /**
     * Reference to the parent scenario.
     * Required - every breakdown belongs to a scenario.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id", nullable = false)
    private CalculationScenario scenario;

    /**
     * Customs value of the goods.
     * Base value used for calculating ad valorem duties.
     */
    @Column(name = "goods_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal goodsValue;

    /**
     * Ad valorem duty amount.
     * Calculated as percentage of customs value.
     * Default 0 for duty-free items.
     */
    @Column(name = "ad_valorem", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal adValorem = BigDecimal.ZERO;

    /**
     * Specific duty amount.
     * Based on quantity/weight (e.g., $X per kg).
     * Default 0 if not applicable.
     */
    @Column(name = "specific_duty", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal specificDuty = BigDecimal.ZERO;

    /**
     * Other duties total.
     * Includes anti-dumping, countervailing, etc.
     * Default 0 if not applicable.
     */
    @Column(name = "other_duties", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal otherDuties = BigDecimal.ZERO;

    /**
     * Merchandise Processing Fee (MPF).
     * US customs processing fee (typically 0.3464% with min/max).
     * Default 0 for non-US imports.
     */
    @Column(name = "mpf", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal mpf = BigDecimal.ZERO;

    /**
     * Harbor Maintenance Fee (HMF).
     * US port fee (typically 0.125% for sea shipments).
     * Default 0 for non-sea or non-US imports.
     */
    @Column(name = "hmf", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal hmf = BigDecimal.ZERO;

    /**
     * Freight/shipping cost.
     * Cost to transport goods from origin to destination.
     * Varies by shipping method, distance, weight, volume.
     */
    @Column(name = "freight_cost", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal freightCost = BigDecimal.ZERO;

    /**
     * Insurance cost.
     * Cost to insure goods during transit.
     * Typically calculated as percentage of goods value.
     */
    @Column(name = "insurance_cost", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal insuranceCost = BigDecimal.ZERO;

    /**
     * Calculate total duties (ad valorem + specific + other).
     *
     * @return Total duty amount
     */
    public BigDecimal getTotalDuties() {
        return adValorem
                .add(specificDuty)
                .add(otherDuties);
    }

    /**
     * Calculate total customs fees (MPF + HMF).
     *
     * @return Total customs fees
     */
    public BigDecimal getTotalCustomsFees() {
        return mpf.add(hmf);
    }

    /**
     * Calculate total logistics costs (freight + insurance).
     *
     * @return Total logistics costs
     */
    public BigDecimal getTotalLogisticsCosts() {
        return freightCost.add(insuranceCost);
    }

    /**
     * Calculate grand total of all costs.
     * Should match the grandTotal in the parent scenario.
     *
     * @return Grand total of all costs
     */
    public BigDecimal calculateGrandTotal() {
        return getTotalDuties()
                .add(getTotalCustomsFees())
                .add(getTotalLogisticsCosts());
    }
}

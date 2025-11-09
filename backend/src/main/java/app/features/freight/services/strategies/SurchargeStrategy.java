package app.features.freight.services.strategies;

import app.features.freight.models.CargoSpecifications;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating freight surcharges.
 * Each surcharge type (fuel, special handling, etc.) has its own
 * implementation.
 * 
 * Follows:
 * - Open/Closed Principle: New surcharge types can be added without modifying
 * existing code
 * - Single Responsibility: Each strategy handles ONE surcharge type
 * - Strategy Pattern: Encapsulates different surcharge calculation algorithms
 */
public interface SurchargeStrategy {

    /**
     * Get the name/type of this surcharge.
     * 
     * @return Surcharge type identifier (e.g., "FUEL", "SPECIAL_HANDLING")
     */
    String getSurchargeType();

    /**
     * Calculate the surcharge amount.
     * 
     * @param baseRate The base freight rate (used for percentage-based surcharges)
     * @param cargo    The cargo specifications (for special handling requirements)
     * @return Surcharge amount
     */
    BigDecimal calculateSurcharge(BigDecimal baseRate, CargoSpecifications cargo);

    /**
     * Check if this surcharge applies to the given cargo.
     * 
     * @param cargo The cargo specifications
     * @return true if surcharge should be applied
     */
    boolean appliesTo(CargoSpecifications cargo);
}

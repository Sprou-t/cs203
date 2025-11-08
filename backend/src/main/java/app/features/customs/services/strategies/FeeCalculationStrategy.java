package app.features.customs.services.strategies;

import app.features.customs.models.CustomsValue;
import app.features.customs.models.FeeAmount;
import app.features.customs.models.TransportMode;

/**
 * Strategy interface for calculating customs fees.
 * Follows Open/Closed Principle - new fee types can be added without modifying existing code.
 */
public interface FeeCalculationStrategy {
    
    /**
     * Calculate the fee based on customs value.
     *
     * @param customsValue The customs value to base the calculation on
     * @return The calculated fee amount
     */
    FeeAmount calculate(CustomsValue customsValue);

    /**
     * Get the type of fee this strategy calculates.
     *
     * @return The fee type identifier (e.g., "MPF", "HMF")
     */
    String getFeeType();

    /**
     * Check if this fee applies to the given transport mode.
     *
     * @param transportMode The transport mode to check
     * @return true if the fee applies, false otherwise
     */
    boolean appliesTo(TransportMode transportMode);
}

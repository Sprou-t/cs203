package app.features.freight.services.strategies;

import app.features.freight.models.CargoSpecifications;
import app.features.freight.models.FreightDistance;
import app.features.freight.models.TransportMode;

import java.math.BigDecimal;

/**
 * Strategy interface for transport-mode-specific freight calculations.
 * Each transport mode (SEA, AIR, LAND, RAIL) has its own implementation.
 * 
 * Follows:
 * - Open/Closed Principle: New transport modes can be added without modifying
 * existing code
 * - Single Responsibility: Each strategy handles ONE transport mode
 * - Strategy Pattern: Encapsulates algorithms for different transport modes
 */
public interface TransportRateStrategy {

    /**
     * Get the transport mode this strategy handles.
     */
    TransportMode getTransportMode();

    /**
     * Calculate the distance component of freight cost.
     * Based on distance and per-km rate.
     * 
     * @param distance The freight distance
     * @return Distance component cost
     */
    BigDecimal calculateDistanceComponent(FreightDistance distance);

    /**
     * Calculate the volume component of freight cost.
     * Based on cargo volume and per-m³ rate.
     * 
     * @param cargo The cargo specifications
     * @return Volume component cost
     */
    BigDecimal calculateVolumeComponent(CargoSpecifications cargo);

    /**
     * Calculate the weight component of freight cost.
     * Uses chargeable weight (max of actual weight or dimensional weight).
     * 
     * @param cargo The cargo specifications
     * @return Weight component cost
     */
    BigDecimal calculateWeightComponent(CargoSpecifications cargo);

    /**
     * Get the maximum base freight cap for this transport mode.
     * Prevents unrealistic costs for extreme distances/volumes.
     * 
     * @return Maximum base freight cost
     */
    BigDecimal getMaxBaseFreightCap();

    /**
     * Calculate estimated transit time in days.
     * 
     * @param distance The freight distance
     * @return Transit days
     */
    int calculateTransitDays(FreightDistance distance);

    /**
     * Calculate CO2 emissions for the shipment.
     * 
     * @param distance The freight distance
     * @param cargo    The cargo specifications
     * @return CO2 emissions in kg
     */
    BigDecimal calculateCO2Emissions(FreightDistance distance, CargoSpecifications cargo);

    /**
     * Check if this strategy applies to the given transport mode.
     * 
     * @param mode The transport mode
     * @return true if this strategy handles the mode
     */
    default boolean appliesTo(TransportMode mode) {
        return getTransportMode() == mode;
    }
}

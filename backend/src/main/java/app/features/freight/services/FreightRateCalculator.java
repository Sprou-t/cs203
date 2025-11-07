package app.features.freight.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import app.features.freight.config.FreightConstants;

/**
 * Helper class for component-based freight cost calculations.
 * Base Rate = Distance Component + Volume Component + Weight Component
 * Final base rate is capped at reasonable maximum per transport mode.
 */
public class FreightRateCalculator {

    /**
     * Calculate the base rate for freight using component-based pricing
     * Base Rate = Distance Component + Volume Component (weight is separate)
     * Then apply a cap to the total base freight cost.
     * 
     * @param transportMode     The mode of transport
     * @param distanceKm        The distance in kilometers
     * @param volumeCubicMeters The volume in cubic meters
     * @param weightKg          The weight in kilograms
     * @return The base rate in USD (distance + volume only)
     */
    public static BigDecimal calculateBaseRate(String transportMode, double distanceKm, BigDecimal volumeCubicMeters,
            BigDecimal weightKg) {

        // Calculate distance component (no cap)
        BigDecimal distanceComponent = calculateDistanceComponent(transportMode, distanceKm);

        // Calculate volume component (no cap)
        BigDecimal volumeComponent = calculateVolumeComponent(transportMode, volumeCubicMeters.doubleValue());

        // Base rate is distance + volume (weight is calculated separately)
        BigDecimal baseRate = distanceComponent.add(volumeComponent);

        // Apply minimum
        baseRate = baseRate.max(BigDecimal.valueOf(FreightConstants.MINIMUM_TOTAL_FREIGHT_COST));

        return baseRate.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate the weight surcharge based on chargeable weight
     * This is shown separately for transparency
     * 
     * @param transportMode     The mode of transport
     * @param weightKg          The weight in kilograms
     * @param volumeCubicMeters The volume in cubic meters
     * @return The weight surcharge in USD
     */
    public static BigDecimal calculateWeightSurcharge(String transportMode, BigDecimal weightKg,
            BigDecimal volumeCubicMeters) {
        return calculateWeightComponent(transportMode, weightKg.doubleValue(), volumeCubicMeters.doubleValue());
    }

    /**
     * Get maximum base freight cap for transport mode
     */
    private static double getMaxBaseFreight(String transportMode) {
        switch (transportMode.toLowerCase()) {
            case "sea":
                return FreightConstants.SEA_MAX_BASE_FREIGHT;
            case "air":
                return FreightConstants.AIR_MAX_BASE_FREIGHT;
            case "land":
                return FreightConstants.LAND_MAX_BASE_FREIGHT;
            case "rail":
                return FreightConstants.RAIL_MAX_BASE_FREIGHT;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }
    }

    /**
     * Calculate distance component (no individual cap - will be capped in total)
     */
    private static BigDecimal calculateDistanceComponent(String transportMode, double distanceKm) {
        double ratePerKm;

        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerKm = FreightConstants.SEA_RATE_PER_KM;
                break;
            case "air":
                ratePerKm = FreightConstants.AIR_RATE_PER_KM;
                break;
            case "land":
                ratePerKm = FreightConstants.LAND_RATE_PER_KM;
                break;
            case "rail":
                ratePerKm = FreightConstants.RAIL_RATE_PER_KM;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        double cost = distanceKm * ratePerKm;
        return BigDecimal.valueOf(cost);
    }

    /**
     * Calculate volume component (no individual cap - will be capped in total)
     */
    private static BigDecimal calculateVolumeComponent(String transportMode, double volumeCubicMeters) {
        double ratePerM3;

        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerM3 = FreightConstants.SEA_RATE_PER_M3;
                break;
            case "air":
                ratePerM3 = FreightConstants.AIR_RATE_PER_M3;
                break;
            case "land":
                ratePerM3 = FreightConstants.LAND_RATE_PER_M3;
                break;
            case "rail":
                ratePerM3 = FreightConstants.RAIL_RATE_PER_M3;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        double cost = volumeCubicMeters * ratePerM3;
        return BigDecimal.valueOf(cost);
    }

    /**
     * Calculate weight component using chargeable weight (no individual cap - will
     * be capped in total)
     */
    private static BigDecimal calculateWeightComponent(String transportMode, double weightKg,
            double volumeCubicMeters) {
        double ratePerKg, dimensionalFactor;

        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerKg = FreightConstants.SEA_RATE_PER_KG;
                dimensionalFactor = FreightConstants.SEA_DIMENSIONAL_FACTOR;
                break;
            case "air":
                ratePerKg = FreightConstants.AIR_RATE_PER_KG;
                dimensionalFactor = FreightConstants.AIR_DIMENSIONAL_FACTOR;
                break;
            case "land":
                ratePerKg = FreightConstants.LAND_RATE_PER_KG;
                dimensionalFactor = FreightConstants.LAND_DIMENSIONAL_FACTOR;
                break;
            case "rail":
                ratePerKg = FreightConstants.RAIL_RATE_PER_KG;
                dimensionalFactor = FreightConstants.RAIL_DIMENSIONAL_FACTOR;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        // Calculate dimensional weight
        double dimensionalWeight = volumeCubicMeters * dimensionalFactor;

        // Use greater of actual weight or dimensional weight
        double chargeableWeight = Math.max(weightKg, dimensionalWeight);

        double cost = chargeableWeight * ratePerKg;
        return BigDecimal.valueOf(cost);
    }

    /**
     * Calculate surcharge for special handling requirements with cap
     * 
     * @param baseRate       The base freight rate
     * @param isHazardous    Whether the cargo contains hazardous materials
     * @param isRefrigerated Whether the cargo requires refrigeration
     * @param isFragile      Whether the cargo is fragile
     * @return Special handling surcharge in USD
     */
    public static BigDecimal calculateSpecialHandlingSurcharge(BigDecimal baseRate, Boolean isHazardous,
            Boolean isRefrigerated, Boolean isFragile) {
        double surchargeMultiplier = 0.0;

        if (isHazardous != null && isHazardous) {
            surchargeMultiplier += FreightConstants.HAZARDOUS_MATERIAL_SURCHARGE;
        }

        if (isRefrigerated != null && isRefrigerated) {
            surchargeMultiplier += FreightConstants.REFRIGERATED_SURCHARGE;
        }

        if (isFragile != null && isFragile) {
            surchargeMultiplier += FreightConstants.FRAGILE_SURCHARGE;
        }

        BigDecimal surcharge = baseRate.multiply(BigDecimal.valueOf(surchargeMultiplier))
                .setScale(2, RoundingMode.HALF_UP);

        // Apply cap
        surcharge = surcharge.min(BigDecimal.valueOf(FreightConstants.MAX_SPECIAL_HANDLING_SURCHARGE));

        return surcharge;
    }

    /**
     * Calculate fuel surcharge with cap
     * 
     * @param baseRate The base freight rate
     * @return Fuel surcharge in USD
     */
    public static BigDecimal calculateFuelSurcharge(BigDecimal baseRate) {
        BigDecimal surcharge = baseRate.multiply(BigDecimal.valueOf(FreightConstants.FUEL_SURCHARGE))
                .setScale(2, RoundingMode.HALF_UP);

        // Apply cap
        surcharge = surcharge.min(BigDecimal.valueOf(FreightConstants.MAX_FUEL_SURCHARGE));

        return surcharge;
    }
}
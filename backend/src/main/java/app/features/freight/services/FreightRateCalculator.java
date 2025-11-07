package app.features.freight.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import app.features.freight.config.FreightConstants;

/**
 * Helper class for rate and cost calculations in freight services.
 */
public class FreightRateCalculator {

    /**
     * Calculate the base rate for freight based on transport mode and distance
     * 
     * @param transportMode     The mode of transport
     * @param distanceKm        The distance in kilometers
     * @param volumeCubicMeters The volume in cubic meters
     * @param weightKg          The weight in kilograms
     * @return The base rate in USD
     */
    public static BigDecimal calculateBaseRate(String transportMode, double distanceKm, BigDecimal volumeCubicMeters,
            BigDecimal weightKg) {
        double ratePerKmPerM3;

        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerKmPerM3 = FreightConstants.SEA_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG;
                break;
            case "air":
                ratePerKmPerM3 = FreightConstants.AIR_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG;
                break;
            case "land":
                ratePerKmPerM3 = FreightConstants.LAND_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG;
                break;
            case "rail":
                ratePerKmPerM3 = FreightConstants.RAIL_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        BigDecimal baseRate = BigDecimal.valueOf(distanceKm).multiply(volumeCubicMeters)
                .multiply(BigDecimal.valueOf(ratePerKmPerM3).multiply(weightKg));

        // Minimum charge
        baseRate = baseRate.max(BigDecimal.valueOf(FreightConstants.MINIMUM_BASE_RATE));

        return baseRate.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate surcharge based on weight and volume
     * 
     * @param transportMode     The mode of transport
     * @param weightKg          Weight in kilograms
     * @param volumeCubicMeters Volume in cubic meters
     * @return Weight-based surcharge in USD
     */
    public static BigDecimal calculateWeightSurcharge(String transportMode, BigDecimal weightKg,
            BigDecimal volumeCubicMeters) {
        double surchargeRate;

        switch (transportMode.toLowerCase()) {
            case "sea":
                surchargeRate = FreightConstants.SEA_WEIGHT_SURCHARGE_RATE;
                break;
            case "air":
                surchargeRate = FreightConstants.AIR_WEIGHT_SURCHARGE_RATE;
                break;
            case "land":
                surchargeRate = FreightConstants.LAND_WEIGHT_SURCHARGE_RATE;
                break;
            case "rail":
                surchargeRate = FreightConstants.RAIL_WEIGHT_SURCHARGE_RATE;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        // Calculate dimensional weight
        double dimensionalFactor = transportMode.equalsIgnoreCase("air")
                ? FreightConstants.AIR_DIMENSIONAL_FACTOR
                : FreightConstants.OTHER_DIMENSIONAL_FACTOR;
        double dimensionalWeight = volumeCubicMeters.doubleValue() * dimensionalFactor;

        // Use greater of actual weight or dimensional weight
        double chargeableWeight = Math.max(weightKg.doubleValue(), dimensionalWeight);

        // Apply surcharge
        double surcharge = chargeableWeight * surchargeRate;

        return BigDecimal.valueOf(surcharge).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate surcharge for special handling requirements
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

        return baseRate.multiply(BigDecimal.valueOf(surchargeMultiplier))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate fuel surcharge
     * 
     * @param baseRate The base freight rate
     * @return Fuel surcharge in USD
     */
    public static BigDecimal calculateFuelSurcharge(BigDecimal baseRate) {
        return baseRate.multiply(BigDecimal.valueOf(FreightConstants.FUEL_SURCHARGE))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
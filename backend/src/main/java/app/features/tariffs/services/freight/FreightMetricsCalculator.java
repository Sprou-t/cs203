package app.features.tariffs.services.freight;

import java.math.BigDecimal;
import java.math.RoundingMode;

import app.features.tariffs.config.FreightConstants;

/**
 * Helper class for transit time and emissions calculations in freight services.
 */
public class FreightMetricsCalculator {

    /**
     * Calculate estimated transit time in days
     * 
     * @param transportMode The mode of transport
     * @param distanceKm    The distance in kilometers
     * @return Estimated transit time in days
     */
    public static int calculateTransitDays(String transportMode, double distanceKm) {
        double speedKmPerDay;
        int additionalDays;

        switch (transportMode.toLowerCase()) {
            case "sea":
                speedKmPerDay = FreightConstants.SEA_TRANSPORT_SPEED;
                additionalDays = FreightConstants.SEA_ADDITIONAL_DAYS;
                break;
            case "air":
                speedKmPerDay = FreightConstants.AIR_TRANSPORT_SPEED;
                additionalDays = FreightConstants.AIR_ADDITIONAL_DAYS;
                break;
            case "land":
                speedKmPerDay = FreightConstants.LAND_TRANSPORT_SPEED;
                additionalDays = FreightConstants.LAND_ADDITIONAL_DAYS;
                break;
            case "rail":
                speedKmPerDay = FreightConstants.RAIL_TRANSPORT_SPEED;
                additionalDays = FreightConstants.RAIL_ADDITIONAL_DAYS;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        int transitDays = (int) Math.ceil(distanceKm / speedKmPerDay) + additionalDays;

        // Minimum transit time is 1 day
        return Math.max(transitDays, 1);
    }

    /**
     * Calculate CO2 emissions for the shipment
     * 
     * @param transportMode The mode of transport
     * @param distanceKm    The distance in kilometers
     * @param weightKg      Weight in kilograms
     * @return CO2 emissions in kilograms
     */
    public static BigDecimal calculateCO2Emissions(String transportMode, double distanceKm, BigDecimal weightKg) {
        double emissionFactor;

        switch (transportMode.toLowerCase()) {
            case "sea":
                emissionFactor = FreightConstants.SEA_CO2_EMISSIONS;
                break;
            case "air":
                emissionFactor = FreightConstants.AIR_CO2_EMISSIONS;
                break;
            case "land":
                emissionFactor = FreightConstants.LAND_CO2_EMISSIONS;
                break;
            case "rail":
                emissionFactor = FreightConstants.RAIL_CO2_EMISSIONS;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }

        // Convert weight to tons
        double weightTons = weightKg.doubleValue() / 1000.0;

        // Calculate ton-kilometers
        double tonKm = weightTons * distanceKm;

        // Calculate emissions
        double emissions = tonKm * emissionFactor;

        return BigDecimal.valueOf(emissions).setScale(2, RoundingMode.HALF_UP);
    }
}
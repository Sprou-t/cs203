package app.features.tariffs.services.freight;

import app.features.tariffs.config.FreightConstants;

/**
 * Helper class for distance calculations in freight services.
 */
public class DistanceCalculator {

    /**
     * Calculate the distance between two points using the Haversine formula
     * 
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in kilometers
     */
    public static double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        // Convert latitude and longitude from degrees to radians
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        // Haversine formula
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Calculate distance
        double distance = FreightConstants.EARTH_RADIUS * c;

        // Round to two decimal places
        return Math.round(distance * 100.0) / 100.0;
    }
}
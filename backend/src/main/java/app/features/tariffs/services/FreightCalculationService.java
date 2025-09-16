package app.features.tariffs.services;

import org.springframework.stereotype.Service;

import app.features.tariffs.dto.FreightCalculationRequest;
import app.features.tariffs.dto.FreightCalculationResponse;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class FreightCalculationService {
    
    private final CountryRepository countryRepository;
    private final GeocodingService geocodingService;
    
    // Default transport rates per kilometer (in USD)
    private static final double SEA_TRANSPORT_RATE_PER_KM = 0.20;
    private static final double AIR_TRANSPORT_RATE_PER_KM = 1.50;
    private static final double LAND_TRANSPORT_RATE_PER_KM = 0.50;
    private static final double RAIL_TRANSPORT_RATE_PER_KM = 0.35;
    
    // Default transport speeds (km per day)
    private static final double SEA_TRANSPORT_SPEED = 800.0;  // ~33 km/h
    private static final double AIR_TRANSPORT_SPEED = 9600.0; // ~400 km/h
    private static final double LAND_TRANSPORT_SPEED = 600.0; // ~25 km/h
    private static final double RAIL_TRANSPORT_SPEED = 1200.0; // ~50 km/h
    
    // CO2 emissions per ton-km (in kg)
    private static final double SEA_CO2_EMISSIONS = 0.015;
    private static final double AIR_CO2_EMISSIONS = 0.5;
    private static final double LAND_CO2_EMISSIONS = 0.06;
    private static final double RAIL_CO2_EMISSIONS = 0.03;
    
    // Surcharge rates
    private static final double HAZARDOUS_MATERIAL_SURCHARGE = 0.5; // 50% increase
    private static final double REFRIGERATED_SURCHARGE = 0.3; // 30% increase
    private static final double FRAGILE_SURCHARGE = 0.2; // 20% increase
    private static final double FUEL_SURCHARGE = 0.15; // 15% of base rate

    public FreightCalculationService(
            CountryRepository countryRepository,
            GeocodingService geocodingService) {
        this.countryRepository = countryRepository;
        this.geocodingService = geocodingService;
    }
    
    /**
     * Calculate freight costs and transit time based on distance and transport mode
     * 
     * @param request The freight calculation request
     * @return FreightCalculationResponse with cost and transit time
     */
    public FreightCalculationResponse calculateFreight(FreightCalculationRequest request) {
        // Get countries from repository
        Optional<Country> exportCountry = countryRepository.findByIso3(request.getExportIso3());
        Optional<Country> importCountry = countryRepository.findByIso3(request.getImportIso3());
        
        if (exportCountry.isEmpty() || importCountry.isEmpty()) {
            throw new IllegalArgumentException("One or both countries not found");
        }
        
        // Get coordinates from Google Maps API
        Optional<double[]> exportCoordinates = geocodingService.getCountryCoordinates(request.getExportIso3());
        Optional<double[]> importCoordinates = geocodingService.getCountryCoordinates(request.getImportIso3());
        
        if (exportCoordinates.isEmpty() || importCoordinates.isEmpty()) {
            throw new IllegalStateException("Could not retrieve coordinates for one or both countries");
        }
        
        // Calculate distance in kilometers
        double distanceKm = calculateDistance(
            exportCoordinates.get()[0], exportCoordinates.get()[1],
            importCoordinates.get()[0], importCoordinates.get()[1]
        );
        
        // Calculate base rate based on transport mode and distance
        BigDecimal baseRate = calculateBaseRate(request.getTransportMode(), distanceKm);
        
        // Calculate weight surcharge
        BigDecimal weightSurcharge = calculateWeightSurcharge(request.getTransportMode(), 
                                                             request.getWeightKg(), 
                                                             request.getVolumeCubicMeters());
        
        // Calculate special handling surcharge
        BigDecimal specialHandlingSurcharge = calculateSpecialHandlingSurcharge(baseRate, 
                                                                              request.getIsHazardous(), 
                                                                              request.getIsRefrigerated(), 
                                                                              request.getIsFragile());
        
        // Calculate fuel surcharge
        BigDecimal fuelSurcharge = baseRate.multiply(BigDecimal.valueOf(FUEL_SURCHARGE))
                                          .setScale(2, RoundingMode.HALF_UP);
        
        // Calculate total freight cost
        BigDecimal totalFreightCost = baseRate.add(weightSurcharge)
                                             .add(specialHandlingSurcharge)
                                             .add(fuelSurcharge)
                                             .setScale(2, RoundingMode.HALF_UP);
        
        // Calculate estimated transit time
        int transitDays = calculateTransitDays(request.getTransportMode(), distanceKm);
        
        // Calculate CO2 emissions
        BigDecimal co2Emissions = calculateCO2Emissions(request.getTransportMode(), 
                                                       distanceKm, 
                                                       request.getWeightKg());
        
        // Create response
        FreightCalculationResponse response = new FreightCalculationResponse();
        response.setTransportMode(request.getTransportMode());
        response.setFreightCost(totalFreightCost);
        response.setCurrency("USD");
        response.setEstimatedTransitDays(transitDays);
        response.setDistanceKm(distanceKm);
        response.setCo2EmissionsKg(co2Emissions);
        response.setExportCountry(request.getExportIso3());
        response.setImportCountry(request.getImportIso3());
        response.setBaseRate(baseRate);
        response.setWeightSurcharge(weightSurcharge);
        response.setSpecialHandlingSurcharge(specialHandlingSurcharge);
        response.setFuelSurcharge(fuelSurcharge);
        
        return response;
    }
    
    /**
     * Calculate the distance between two points using the Haversine formula
     * 
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in kilometers
     */
    private double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int EARTH_RADIUS = 6371; // Earth radius in kilometers
        
        // Convert latitude and longitude from degrees to radians
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        // Haversine formula
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
                  Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                  Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
                  
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        // Calculate distance
        double distance = EARTH_RADIUS * c;
        
        // Round to two decimal places
        return Math.round(distance * 100.0) / 100.0;
    }
    
    /**
     * Calculate the base rate for freight based on transport mode and distance
     * 
     * @param transportMode The mode of transport
     * @param distanceKm The distance in kilometers
     * @return The base rate in USD
     */
    private BigDecimal calculateBaseRate(String transportMode, double distanceKm) {
        double ratePerKm;
        
        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerKm = SEA_TRANSPORT_RATE_PER_KM;
                break;
            case "air":
                ratePerKm = AIR_TRANSPORT_RATE_PER_KM;
                break;
            case "land":
                ratePerKm = LAND_TRANSPORT_RATE_PER_KM;
                break;
            case "rail":
                ratePerKm = RAIL_TRANSPORT_RATE_PER_KM;
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }
        
        double baseRate = distanceKm * ratePerKm;
        
        // Minimum charge of $50
        baseRate = Math.max(baseRate, 50.0);
        
        return BigDecimal.valueOf(baseRate).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate surcharge based on weight and volume
     * 
     * @param transportMode The mode of transport
     * @param weightKg Weight in kilograms
     * @param volumeCubicMeters Volume in cubic meters
     * @return Weight-based surcharge in USD
     */
    private BigDecimal calculateWeightSurcharge(String transportMode, BigDecimal weightKg, BigDecimal volumeCubicMeters) {
        double surchargeRate;
        
        switch (transportMode.toLowerCase()) {
            case "sea":
                surchargeRate = 0.1; // $0.10 per kg for sea
                break;
            case "air":
                surchargeRate = 1.0; // $1.00 per kg for air
                break;
            case "land":
                surchargeRate = 0.2; // $0.20 per kg for land
                break;
            case "rail":
                surchargeRate = 0.15; // $0.15 per kg for rail
                break;
            default:
                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
        }
        
        // Calculate dimensional weight (1 cubic meter = 167 kg for air, 333 kg for others)
        double dimensionalFactor = transportMode.equalsIgnoreCase("air") ? 167.0 : 333.0;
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
     * @param baseRate The base freight rate
     * @param isHazardous Whether the cargo contains hazardous materials
     * @param isRefrigerated Whether the cargo requires refrigeration
     * @param isFragile Whether the cargo is fragile
     * @return Special handling surcharge in USD
     */
    private BigDecimal calculateSpecialHandlingSurcharge(BigDecimal baseRate, Boolean isHazardous, 
                                                       Boolean isRefrigerated, Boolean isFragile) {
        double surchargeMultiplier = 0.0;
        
        if (isHazardous != null && isHazardous) {
            surchargeMultiplier += HAZARDOUS_MATERIAL_SURCHARGE;
        }
        
        if (isRefrigerated != null && isRefrigerated) {
            surchargeMultiplier += REFRIGERATED_SURCHARGE;
        }
        
        if (isFragile != null && isFragile) {
            surchargeMultiplier += FRAGILE_SURCHARGE;
        }
        
        return baseRate.multiply(BigDecimal.valueOf(surchargeMultiplier))
                      .setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate estimated transit time in days
     * 
     * @param transportMode The mode of transport
     * @param distanceKm The distance in kilometers
     * @return Estimated transit time in days
     */
    private int calculateTransitDays(String transportMode, double distanceKm) {
        double speedKmPerDay;
        int additionalDays; // For handling, customs, etc.
        
        switch (transportMode.toLowerCase()) {
            case "sea":
                speedKmPerDay = SEA_TRANSPORT_SPEED;
                additionalDays = 2; // Additional days for port handling
                break;
            case "air":
                speedKmPerDay = AIR_TRANSPORT_SPEED;
                additionalDays = 1; // Additional day for airport handling
                break;
            case "land":
                speedKmPerDay = LAND_TRANSPORT_SPEED;
                additionalDays = 1; // Additional day for border crossings
                break;
            case "rail":
                speedKmPerDay = RAIL_TRANSPORT_SPEED;
                additionalDays = 1; // Additional day for terminal operations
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
     * @param distanceKm The distance in kilometers
     * @param weightKg Weight in kilograms
     * @return CO2 emissions in kilograms
     */
    private BigDecimal calculateCO2Emissions(String transportMode, double distanceKm, BigDecimal weightKg) {
        double emissionFactor;
        
        switch (transportMode.toLowerCase()) {
            case "sea":
                emissionFactor = SEA_CO2_EMISSIONS;
                break;
            case "air":
                emissionFactor = AIR_CO2_EMISSIONS;
                break;
            case "land":
                emissionFactor = LAND_CO2_EMISSIONS;
                break;
            case "rail":
                emissionFactor = RAIL_CO2_EMISSIONS;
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

package app.features.tariffs.services;

import org.springframework.stereotype.Service;

import app.features.tariffs.config.FreightConstants;
import app.features.tariffs.dto.FreightCalculationRequest;
import app.features.tariffs.dto.FreightCalculationResponse;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.services.freight.DistanceCalculator;
import app.features.tariffs.services.freight.FreightMetricsCalculator;
import app.features.tariffs.services.freight.FreightRateCalculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class FreightCalculationService {
    
    private final CountryRepository countryRepository;
    private final GeocodingService geocodingService;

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
        double distanceKm = DistanceCalculator.calculateDistance(
            exportCoordinates.get()[0], exportCoordinates.get()[1],
            importCoordinates.get()[0], importCoordinates.get()[1]
        );
        
        // Calculate base rate based on transport mode and distance
        BigDecimal baseRate = FreightRateCalculator.calculateBaseRate(request.getTransportMode(), distanceKm);
        
        // Calculate weight surcharge
        BigDecimal weightSurcharge = FreightRateCalculator.calculateWeightSurcharge(request.getTransportMode(), 
                                                             request.getWeightKg(), 
                                                             request.getVolumeCubicMeters());
        
        // Calculate special handling surcharge
        BigDecimal specialHandlingSurcharge = FreightRateCalculator.calculateSpecialHandlingSurcharge(baseRate, 
                                                                              request.getIsHazardous(), 
                                                                              request.getIsRefrigerated(), 
                                                                              request.getIsFragile());
        
        // Calculate fuel surcharge
        BigDecimal fuelSurcharge = baseRate.multiply(BigDecimal.valueOf(FreightConstants.FUEL_SURCHARGE))
                                          .setScale(2, RoundingMode.HALF_UP);
        
        // Calculate total freight cost
        BigDecimal totalFreightCost = baseRate.add(weightSurcharge)
                                             .add(specialHandlingSurcharge)
                                             .add(fuelSurcharge)
                                             .setScale(2, RoundingMode.HALF_UP);
        
        // Calculate estimated transit time
        int transitDays = FreightMetricsCalculator.calculateTransitDays(request.getTransportMode(), distanceKm);
        
        // Calculate CO2 emissions
        BigDecimal co2Emissions = FreightMetricsCalculator.calculateCO2Emissions(request.getTransportMode(), 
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
}

package app.features.freight.services;

import org.springframework.stereotype.Service;

import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.services.CoordinateService;
import app.features.freight.config.FreightConstants;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.tariffs.repositories.CountryRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class FreightCalculationService {

        private final CountryRepository countryRepository;
        private final CoordinateService coordinateService;

        public FreightCalculationService(
                        CountryRepository countryRepository,
                        CoordinateService coordinateService) {
                this.countryRepository = countryRepository;
                this.coordinateService = coordinateService;
        }

        /**
         * Calculate freight costs and transit time based on distance and transport mode
         * 
         * @param request The freight calculation request
         * @return FreightCalculationResponse with cost and transit time
         */
        public FreightCalculationResponse calculateFreight(FreightCalculationRequest request) {
                // Validate countries exist without fully loading them
                if (!countryRepository.existsByIso3(request.getExportIso3()) ||
                                !countryRepository.existsByIso3(request.getImportIso3())) {
                        throw new IllegalArgumentException("One or both countries not found");
                }

                // Get coordinates directly by ISO3 code to avoid loading the full Country
                // entity
                Optional<CoordinateDTO> exportCoordinates = coordinateService
                                .getCoordinateByCountryIso3(request.getExportIso3());
                Optional<CoordinateDTO> importCoordinates = coordinateService
                                .getCoordinateByCountryIso3(request.getImportIso3());

                if (exportCoordinates.isEmpty() || importCoordinates.isEmpty()) {
                        throw new IllegalStateException("Could not retrieve coordinates for one or both countries");
                }

                // Calculate distance in kilometers
                double distanceKm = DistanceCalculator.calculateDistance(
                                exportCoordinates.get().getLatitude(), exportCoordinates.get().getLongitude(),
                                importCoordinates.get().getLatitude(), importCoordinates.get().getLongitude());

                return buildResponse(request, distanceKm);
        }

        /**
         * Calculate freight using a pre-computed distance. Useful when caller already
         * has coordinates but wants the same surcharge logic.
         */
        public FreightCalculationResponse calculateFreightForDistance(
                        FreightCalculationRequest request,
                        double distanceKm) {
                return buildResponse(request, distanceKm);
        }

        private FreightCalculationResponse buildResponse(
                        FreightCalculationRequest request,
                        double distanceKm) {
                // Calculate base rate (distance + volume components only)
                BigDecimal baseRate = FreightRateCalculator.calculateBaseRate(request.getTransportMode(), distanceKm,
                                request.getVolumeCubicMeters(), request.getWeightKg());

                // Calculate weight surcharge separately (shown as separate line item for transparency)
                BigDecimal weightSurcharge = FreightRateCalculator.calculateWeightSurcharge(
                                request.getTransportMode(),
                                request.getWeightKg(),
                                request.getVolumeCubicMeters());
                
                // Apply cap to total base freight (base + weight) before surcharges
                BigDecimal totalBaseFreight = baseRate.add(weightSurcharge);
                BigDecimal maxCap = getMaxBaseFreightCap(request.getTransportMode());
                
                if (totalBaseFreight.compareTo(maxCap) > 0) {
                        // If total exceeds cap, scale both base and weight proportionally
                        BigDecimal scaleFactor = maxCap.divide(totalBaseFreight, 4, RoundingMode.HALF_UP);
                        baseRate = baseRate.multiply(scaleFactor).setScale(2, RoundingMode.HALF_UP);
                        weightSurcharge = weightSurcharge.multiply(scaleFactor).setScale(2, RoundingMode.HALF_UP);
                }

                // Calculate special handling surcharge - consider risk level if provided
                BigDecimal specialHandlingSurcharge;
                if (request.getRiskClass() != null) {
                        // Factor in risk level for special handling surcharge
                        double riskFactor = 1.0;
                        switch (request.getRiskClass()) {
                                case "Very Low Risk":
                                        riskFactor = 0.8;
                                        break;
                                case "Low Risk":
                                        riskFactor = 0.9;
                                        break;
                                case "Medium Risk":
                                        riskFactor = 1.0;
                                        break;
                                case "High Risk":
                                        riskFactor = 1.2;
                                        break;
                                case "Very High Risk":
                                        riskFactor = 1.5;
                                        break;
                                default:
                                        riskFactor = 1.0;
                        }

                        specialHandlingSurcharge = FreightRateCalculator.calculateSpecialHandlingSurcharge(baseRate,
                                        request.getIsHazardous(),
                                        request.getIsRefrigerated(),
                                        request.getIsFragile())
                                        .multiply(BigDecimal.valueOf(riskFactor))
                                        .setScale(2, RoundingMode.HALF_UP);
                } else {
                        // Use standard calculation
                        specialHandlingSurcharge = FreightRateCalculator.calculateSpecialHandlingSurcharge(baseRate,
                                        request.getIsHazardous(),
                                        request.getIsRefrigerated(),
                                        request.getIsFragile());
                }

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

                if (request.getWeightKg() != null) {
                        response.setWeightKg(request.getWeightKg().setScale(2, RoundingMode.HALF_UP));
                }
                if (request.getVolumeCubicMeters() != null) {
                        response.setVolumeCubicMeters(request.getVolumeCubicMeters().setScale(3, RoundingMode.HALF_UP));
                }
                response.setIsHazardous(Boolean.TRUE.equals(request.getIsHazardous()));
                response.setIsRefrigerated(Boolean.TRUE.equals(request.getIsRefrigerated()));
                response.setIsFragile(Boolean.TRUE.equals(request.getIsFragile()));

                return response;
        }
        
        /**
         * Get maximum base freight cap for transport mode
         */
        private BigDecimal getMaxBaseFreightCap(String transportMode) {
                double maxCap;
                switch (transportMode.toLowerCase()) {
                        case "sea":
                                maxCap = FreightConstants.SEA_MAX_BASE_FREIGHT;
                                break;
                        case "air":
                                maxCap = FreightConstants.AIR_MAX_BASE_FREIGHT;
                                break;
                        case "land":
                                maxCap = FreightConstants.LAND_MAX_BASE_FREIGHT;
                                break;
                        case "rail":
                                maxCap = FreightConstants.RAIL_MAX_BASE_FREIGHT;
                                break;
                        default:
                                throw new IllegalArgumentException("Invalid transport mode: " + transportMode);
                }
                return BigDecimal.valueOf(maxCap);
        }
}

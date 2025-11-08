package app.features.freight.services;

import org.springframework.stereotype.Service;

import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.services.CoordinateService;
import app.features.freight.config.FreightConstants;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.models.CargoSpecifications;
import app.features.freight.models.FreightCost;
import app.features.freight.models.FreightDistance;
import app.features.freight.models.TransitMetrics;
import app.features.freight.models.TransportMode;
import app.features.freight.services.strategies.SurchargeStrategy;
import app.features.freight.services.strategies.TransportRateStrategy;
import app.features.risk.entities.RiskClass;
import app.features.tariffs.repositories.CountryRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Service for calculating freight costs and transit time.
 * 
 * REFACTORED: Now uses Strategy Pattern for transport modes and surcharges.
 * - Follows Open/Closed Principle: Can add new transport modes/surcharges
 * without modifying this class
 * - Follows Single Responsibility: Only orchestrates calculation, delegates to
 * strategies
 * - Spring auto-injects all strategy implementations
 * 
 * Previous implementation had switch statements and static method calls (God
 * class anti-pattern).
 * New implementation delegates to strategies for each transport mode and
 * surcharge type.
 */
@Service
public class FreightCalculationService {

        private final CountryRepository countryRepository;
        private final CoordinateService coordinateService;
        private final List<TransportRateStrategy> transportRateStrategies;
        private final List<SurchargeStrategy> surchargeStrategies;

        /**
         * Constructor injection - Spring auto-discovers all @Component implementations
         * of strategies and injects them here.
         */
        public FreightCalculationService(
                        CountryRepository countryRepository,
                        CoordinateService coordinateService,
                        List<TransportRateStrategy> transportRateStrategies,
                        List<SurchargeStrategy> surchargeStrategies) {
                this.countryRepository = countryRepository;
                this.coordinateService = coordinateService;
                this.transportRateStrategies = transportRateStrategies;
                this.surchargeStrategies = surchargeStrategies;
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

        /**
         * Build freight calculation response using strategy pattern.
         * Delegates all calculations to appropriate strategies based on transport mode.
         */
        private FreightCalculationResponse buildResponse(
                        FreightCalculationRequest request,
                        double distanceKm) {

                // Convert DTO to domain models
                TransportMode transportMode = TransportMode.fromString(request.getTransportMode());
                FreightDistance distance = FreightDistance.ofKilometers(distanceKm);
                RiskClass riskClass = RiskClass.fromRiskString(request.getRiskClass());
                CargoSpecifications cargo = CargoSpecifications.of(
                                request.getWeightKg(),
                                request.getVolumeCubicMeters(),
                                Boolean.TRUE.equals(request.getIsHazardous()),
                                Boolean.TRUE.equals(request.getIsRefrigerated()),
                                Boolean.TRUE.equals(request.getIsFragile()),
                                riskClass);

                // Find the appropriate transport strategy
                TransportRateStrategy transportStrategy = transportRateStrategies.stream()
                                .filter(strategy -> strategy.appliesTo(transportMode))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "No strategy found for transport mode: " + transportMode));

                // Calculate base rate components using strategy
                BigDecimal distanceComponent = transportStrategy.calculateDistanceComponent(distance);
                BigDecimal volumeComponent = transportStrategy.calculateVolumeComponent(cargo);
                BigDecimal baseRate = distanceComponent.add(volumeComponent);

                // Apply minimum
                baseRate = baseRate.max(BigDecimal.valueOf(FreightConstants.MINIMUM_TOTAL_FREIGHT_COST));

                // Calculate weight surcharge (shown separately for transparency)
                BigDecimal weightSurcharge = transportStrategy.calculateWeightComponent(cargo);

                // Apply cap to total base freight (base + weight) before surcharges
                BigDecimal totalBaseFreight = baseRate.add(weightSurcharge);
                BigDecimal maxCap = transportStrategy.getMaxBaseFreightCap();

                if (totalBaseFreight.compareTo(maxCap) > 0) {
                        // If total exceeds cap, scale both base and weight proportionally
                        BigDecimal scaleFactor = maxCap.divide(totalBaseFreight, 4, RoundingMode.HALF_UP);
                        baseRate = baseRate.multiply(scaleFactor).setScale(2, RoundingMode.HALF_UP);
                        weightSurcharge = weightSurcharge.multiply(scaleFactor).setScale(2, RoundingMode.HALF_UP);
                }

                // Calculate all applicable surcharges using strategies
                BigDecimal totalSurcharges = BigDecimal.ZERO;
                BigDecimal specialHandlingSurcharge = BigDecimal.ZERO;
                BigDecimal fuelSurcharge = BigDecimal.ZERO;

                for (SurchargeStrategy surchargeStrategy : surchargeStrategies) {
                        if (surchargeStrategy.appliesTo(cargo)) {
                                BigDecimal surcharge = surchargeStrategy.calculateSurcharge(baseRate, cargo);

                                // Track specific surcharges for response
                                if ("SPECIAL_HANDLING".equals(surchargeStrategy.getSurchargeType())) {
                                        specialHandlingSurcharge = surcharge;
                                } else if ("FUEL".equals(surchargeStrategy.getSurchargeType())) {
                                        fuelSurcharge = surcharge;
                                }

                                totalSurcharges = totalSurcharges.add(surcharge);
                        }
                }

                // Calculate total freight cost
                BigDecimal totalFreightCost = baseRate
                                .add(weightSurcharge)
                                .add(totalSurcharges)
                                .setScale(2, RoundingMode.HALF_UP);

                // Calculate transit metrics using strategy
                int transitDays = transportStrategy.calculateTransitDays(distance);
                BigDecimal co2Emissions = transportStrategy.calculateCO2Emissions(distance, cargo);

                // Build response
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
}

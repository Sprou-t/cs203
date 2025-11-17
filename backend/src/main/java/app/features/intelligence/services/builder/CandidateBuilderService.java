package app.features.intelligence.services.builder;

import app.features.coordinate.CoordinateDTO;
import app.features.intelligence.services.models.CandidateCombination;
import app.features.intelligence.services.models.DiscoveryContext;
import app.features.intelligence.services.models.ExportCandidate;
import app.features.tariffs.entities.Country;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.services.TariffRateCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import app.features.customs.configs.CustomsConfig;
import app.features.freight.services.DistanceCalculator;
import app.features.insurance.services.InsuranceRateCalculator;
import app.features.risk.entities.RiskClass;
import app.features.risk.services.RiskClassificationService;

/**
 * Service for building export candidates and combinations for route discovery.
 * Extracted from CheapestRouteDiscoveryService to follow Single Responsibility Principle.
 */
@Service
public class CandidateBuilderService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(CandidateBuilderService.class);
    private static final List<String> DEFAULT_SHIPPING_MODES = List.of("sea", "air", "land");
    
    private final RiskClassificationService riskClassificationService;
    private final TariffRateCalculationService tariffRateCalculationService;
    
    public CandidateBuilderService(
            RiskClassificationService riskClassificationService,
            TariffRateCalculationService tariffRateCalculationService) {
        this.riskClassificationService = riskClassificationService;
        this.tariffRateCalculationService = tariffRateCalculationService;
    }
    
    /**
     * Build export candidates from tariff measures and countries.
     * 
     * @param importIso3 Import country ISO3 code
     * @param measures List of tariff measures
     * @param context Discovery context
     * @param allCountries List of all countries
     * @return Map of export ISO3 codes to ExportCandidate objects
     */
    public Map<String, ExportCandidate> buildExportCandidates(
            String importIso3,
            List<TariffMeasure> measures,
            DiscoveryContext context,
            List<Country> allCountries) {
        
        Map<String, List<TariffMeasure>> measuresByCountry = new HashMap<>();
        for (TariffMeasure measure : measures) {
            String exportIso = measure.getAgreement().getExportCountry().getIso3();
            measuresByCountry.computeIfAbsent(exportIso, k -> new ArrayList<>()).add(measure);
        }
        
        // Build candidates for ALL countries (except import country itself)
        Map<String, ExportCandidate> exportCandidates = new HashMap<>();
        for (Country country : allCountries) {
            String exportIso = country.getIso3();
            
            // Skip if this is the import country itself
            if (exportIso.equalsIgnoreCase(importIso3)) {
                continue;
            }
            
            ExportCandidate candidate = new ExportCandidate(exportIso);
            
            // If tariff measures exist for this country, consider them
            List<TariffMeasure> countryMeasures = measuresByCountry.get(exportIso);
            if (countryMeasures != null && !countryMeasures.isEmpty()) {
                for (TariffMeasure measure : countryMeasures) {
                    candidate.considerMeasure(measure, context, tariffRateCalculationService);
                }
            } else {
                // No tariff measures = 0% duty (free trade)
                candidate.setDutyFree();
            }
            
            exportCandidates.put(exportIso, candidate);
        }
        
        return exportCandidates;
    }
    
    /**
     * Normalize shipping modes list, defaulting to standard modes if empty.
     * 
     * @param shippingModes List of shipping modes (can be null or empty)
     * @return Normalized list of shipping modes
     */
    public List<String> normalizeShippingModes(List<String> shippingModes) {
        if (shippingModes == null || shippingModes.isEmpty()) {
            return DEFAULT_SHIPPING_MODES;
        }
        return shippingModes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * Convert list of strings to uppercase set.
     * 
     * @param values List of values (can be null or empty)
     * @return Set of uppercase values
     */
    public Set<String> toUpperCaseSet(List<String> values) {
        if (values == null || values.isEmpty()) {
            return Set.of();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toCollection(HashSet::new));
    }
    
    /**
     * Build candidate combinations from export candidates, shipping modes, and coordinates.
     * 
     * @param exportCandidates Collection of export candidates
     * @param shippingModes List of shipping modes
     * @param importCoordinate Import country coordinates
     * @param context Discovery context
     * @param preferredExports List of preferred export country ISO3 codes
     * @param excludedExports Set of excluded export country ISO3 codes
     * @param coordinateGetter Function to get coordinates for export countries
     * @return List of candidate combinations sorted by preference and heuristic score
     */
    public List<CandidateCombination> buildCombinations(
            Collection<ExportCandidate> exportCandidates,
            List<String> shippingModes,
            CoordinateDTO importCoordinate,
            DiscoveryContext context,
            List<String> preferredExports,
            Set<String> excludedExports,
            java.util.function.Function<String, Optional<CoordinateDTO>> coordinateGetter) {
        
        List<CandidateCombination> combinations = exportCandidates.parallelStream()
                .filter(candidate -> !excludedExports.contains(candidate.getExportIso3()))
                .flatMap(candidate -> {
                    Optional<CoordinateDTO> exportCoordinateOpt = coordinateGetter.apply(candidate.getExportIso3());
                    if (exportCoordinateOpt.isEmpty()) {
                        LOGGER.warn("Skipping export {} due to missing coordinates (geocoding failed)",
                                candidate.getExportIso3());
                        return Stream.empty();
                    }
                    
                    CoordinateDTO exportCoordinate = exportCoordinateOpt.get();
                    double distanceKm = DistanceCalculator.calculateDistance(
                            exportCoordinate.getLatitude(), exportCoordinate.getLongitude(),
                            importCoordinate.getLatitude(), importCoordinate.getLongitude());
                    
                    return shippingModes.stream().map(mode -> {
                        BigDecimal freightEstimate = estimateFreightCost(mode, context, distanceKm);
                        BigDecimal customsEstimate = estimateCustomsFees(mode, context.getCustomsValue());
                        BigDecimal insuranceEstimate = estimateInsuranceCost(mode, context);
                        BigDecimal totalEstimate = candidate.getDutyEstimate()
                                .add(freightEstimate)
                                .add(customsEstimate)
                                .add(insuranceEstimate);
                        
                        int preferenceRank = preferenceRank(preferredExports, candidate.getExportIso3());
                        
                        return new CandidateCombination(
                                candidate.getExportIso3(),
                                mode,
                                candidate.getRepresentativeMeasure(),
                                distanceKm,
                                freightEstimate,
                                customsEstimate,
                                insuranceEstimate,
                                totalEstimate,
                                preferenceRank);
                    });
                })
                .collect(Collectors.toCollection(ArrayList::new));
        
        combinations.sort(Comparator
                .comparingInt(CandidateCombination::preferenceRank)
                .thenComparing(CandidateCombination::heuristicScore));
        return combinations;
    }
    
    /**
     * Calculate preference rank for an export country.
     * Lower rank = higher preference.
     * 
     * @param preferredExports List of preferred export ISO3 codes
     * @param exportIso3 Export country ISO3 code
     * @return Preference rank (index in list, or Integer.MAX_VALUE if not preferred)
     */
    private int preferenceRank(List<String> preferredExports, String exportIso3) {
        if (preferredExports == null || preferredExports.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        int index = preferredExports.indexOf(exportIso3);
        return index >= 0 ? index : Integer.MAX_VALUE;
    }
    
    /**
     * Estimate freight cost for a transport mode and distance.
     * 
     * @param transportMode Transport mode
     * @param context Discovery context
     * @param distanceKm Distance in kilometers
     * @return Estimated freight cost
     */
    private BigDecimal estimateFreightCost(String transportMode, DiscoveryContext context, double distanceKm) {
        // Simplified estimation - in real implementation, this would use FreightCalculationService
        // For now, use a simple per-km rate based on mode
        BigDecimal ratePerKm;
        switch (transportMode.toLowerCase()) {
            case "sea":
                ratePerKm = BigDecimal.valueOf(0.50);
                break;
            case "air":
                ratePerKm = BigDecimal.valueOf(2.00);
                break;
            case "land":
                ratePerKm = BigDecimal.valueOf(1.00);
                break;
            default:
                ratePerKm = BigDecimal.valueOf(1.00);
        }
        
        BigDecimal weight = context.getWeightKg() != null ? context.getWeightKg() : BigDecimal.ONE;
        return ratePerKm.multiply(BigDecimal.valueOf(distanceKm)).multiply(weight)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    /**
     * Estimate customs fees for a transport mode.
     * 
     * @param transportMode Transport mode
     * @param customsValue Customs value
     * @return Estimated customs fees (MPF + HMF)
     */
    private BigDecimal estimateCustomsFees(String transportMode, BigDecimal customsValue) {
        BigDecimal mpf = customsValue.multiply(CustomsConfig.MPF_RATE).setScale(2, java.math.RoundingMode.HALF_UP);
        if (mpf.compareTo(CustomsConfig.MPF_MINIMUM) < 0) {
            mpf = CustomsConfig.MPF_MINIMUM;
        } else if (mpf.compareTo(CustomsConfig.MPF_MAXIMUM) > 0) {
            mpf = CustomsConfig.MPF_MAXIMUM;
        }
        BigDecimal hmf = "sea".equalsIgnoreCase(transportMode)
                ? customsValue.multiply(CustomsConfig.HMF_RATE).setScale(2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);
        return mpf.add(hmf);
    }
    
    /**
     * Estimate insurance cost for a transport mode.
     * 
     * @param transportMode Transport mode
     * @param context Discovery context
     * @return Estimated insurance cost
     */
    private BigDecimal estimateInsuranceCost(String transportMode, DiscoveryContext context) {
        int riskIndex = riskClassificationService.classifyProductRisk(context.getHtsCode());
        riskIndex += riskClassificationService.classifyCountryRisk("", context.getImportIso3());
        riskIndex /= 2;
        RiskClass riskClass = RiskClass.fromRiskIndex(riskIndex);
        
        return InsuranceRateCalculator.calculateInsuranceCost(context.getCustomsValue(), transportMode,
                riskClass.toString());
    }
}


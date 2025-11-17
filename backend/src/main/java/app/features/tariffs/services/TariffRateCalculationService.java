package app.features.tariffs.services;

import app.features.tariffs.models.RateTypeCode;
import app.features.tariffs.services.strategies.LegacyFallbackRateStrategy;
import app.features.tariffs.services.strategies.RateCalculationStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for calculating tariff duty amounts based on rate type.
 * Uses Strategy pattern to eliminate switch statements and follow Open/Closed Principle.
 * 
 * This service extracts the shared rate calculation logic that was duplicated
 * between TariffCalculatorService and CheapestRouteDiscoveryService.
 */
@Service
public class TariffRateCalculationService {
    
    private final List<RateCalculationStrategy> strategies;
    private final LegacyFallbackRateStrategy fallbackStrategy;
    
    public TariffRateCalculationService(
            List<RateCalculationStrategy> strategies,
            LegacyFallbackRateStrategy fallbackStrategy) {
        this.strategies = strategies;
        this.fallbackStrategy = fallbackStrategy;
    }
    
    /**
     * Calculate duty portions based on rate type code and rates.
     * 
     * @param rateTypeCode The rate type code (can be string or enum)
     * @param adValRate Ad valorem rate (can be null)
     * @param specificRate Specific rate (can be null)
     * @param otherRate Other rate (can be null)
     * @param customsValue Customs value for ad valorem calculations
     * @param quantity1 First quantity (Q1)
     * @param quantity2 Second quantity (Q2, can be null)
     * @return DutyCalculationResult containing calculated portions
     */
    public RateCalculationStrategy.DutyCalculationResult calculateDuty(
            String rateTypeCode,
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        
        RateTypeCode rateType = RateTypeCode.fromCode(rateTypeCode);
        return calculateDuty(rateType, adValRate, specificRate, otherRate, customsValue, quantity1, quantity2);
    }
    
    /**
     * Calculate duty portions based on rate type enum and rates.
     * 
     * @param rateTypeCode The rate type code enum
     * @param adValRate Ad valorem rate (can be null)
     * @param specificRate Specific rate (can be null)
     * @param otherRate Other rate (can be null)
     * @param customsValue Customs value for ad valorem calculations
     * @param quantity1 First quantity (Q1)
     * @param quantity2 Second quantity (Q2, can be null)
     * @return DutyCalculationResult containing calculated portions
     */
    public RateCalculationStrategy.DutyCalculationResult calculateDuty(
            RateTypeCode rateTypeCode,
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        
        // Find the appropriate strategy
        RateCalculationStrategy strategy = strategies.stream()
                .filter(s -> s.appliesTo(rateTypeCode))
                .findFirst()
                .orElse(null);
        
        // If no strategy found, use fallback
        if (strategy == null) {
            return fallbackStrategy.calculateFallback(
                    adValRate, specificRate, otherRate, customsValue, quantity1, quantity2);
        }
        
        return strategy.calculate(
                adValRate, specificRate, otherRate, customsValue, quantity1, quantity2);
    }
}


package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Fallback strategy for unknown rate type codes.
 * Uses legacy behavior: ad valorem + specific * Q1
 * This should only be used when rate type code doesn't match any known type.
 */
@Component
public class LegacyFallbackRateStrategy implements RateCalculationStrategy {
    
    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        // This is a fallback - it applies when no other strategy matches
        // We'll handle this in the service by checking if no strategy was found
        return false; // Never matches, used as fallback explicitly
    }
    
    /**
     * Calculate using legacy fallback behavior: ad valorem + specific * Q1
     */
    public DutyCalculationResult calculateFallback(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        BigDecimal adValoremPortion = percentage(customsValue, adValRate);
        BigDecimal specificPortion = multiplyDefaultZero(specificRate, quantity1);
        
        return new DutyCalculationResult(
                adValoremPortion,
                specificPortion,
                BigDecimal.ZERO
        );
    }
    
    @Override
    public DutyCalculationResult calculate(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        // This method should not be called directly
        return calculateFallback(adValRate, specificRate, otherRate, customsValue, quantity1, quantity2);
    }
    
    private BigDecimal percentage(BigDecimal base, BigDecimal rate) {
        if (rate == null || base == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal multiplyDefaultZero(BigDecimal rate, BigDecimal quantity) {
        if (rate == null || quantity == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return rate.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }
}


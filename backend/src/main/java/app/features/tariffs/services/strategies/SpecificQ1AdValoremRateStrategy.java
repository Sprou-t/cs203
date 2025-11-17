package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for (Specific * Q1) + (Ad Valorem * Value) (code "4").
 */
@Component
public class SpecificQ1AdValoremRateStrategy implements RateCalculationStrategy {
    
    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        return rateTypeCode == RateTypeCode.SPECIFIC_Q1_AD_VALOREM;
    }
    
    @Override
    public DutyCalculationResult calculate(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        BigDecimal specificPortion = multiplyDefaultZero(specificRate, quantity1);
        BigDecimal adValoremPortion = percentage(customsValue, adValRate);
        
        return new DutyCalculationResult(
                adValoremPortion,
                specificPortion,
                BigDecimal.ZERO
        );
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


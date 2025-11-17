package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for (Specific * Q1) + (Other * Q2) (code "3").
 */
@Component
public class SpecificQ1OtherQ2RateStrategy implements RateCalculationStrategy {
    
    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        return rateTypeCode == RateTypeCode.SPECIFIC_Q1_OTHER_Q2;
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
        BigDecimal otherPortion = multiplyDefaultZero(otherRate, quantity2);
        
        return new DutyCalculationResult(
                BigDecimal.ZERO,
                specificPortion,
                otherPortion
        );
    }
    
    private BigDecimal multiplyDefaultZero(BigDecimal rate, BigDecimal quantity) {
        if (rate == null || quantity == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return rate.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }
}


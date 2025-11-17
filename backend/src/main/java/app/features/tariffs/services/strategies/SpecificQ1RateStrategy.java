package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for specific rate multiplied by quantity 1 (code "1").
 * Formula: Specific * Q1
 */
@Component
public class SpecificQ1RateStrategy implements RateCalculationStrategy {

    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        return rateTypeCode == RateTypeCode.SPECIFIC_Q1;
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

        return new DutyCalculationResult(
                BigDecimal.ZERO,
                specificPortion,
                BigDecimal.ZERO);
    }

    private BigDecimal multiplyDefaultZero(BigDecimal rate, BigDecimal quantity) {
        if (rate == null || quantity == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return rate.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }
}

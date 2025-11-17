package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Strategy for duty-free rate type (code "0").
 * No duty applies.
 */
@Component
public class DutyFreeRateStrategy implements RateCalculationStrategy {
    
    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        return rateTypeCode == RateTypeCode.DUTY_FREE;
    }
    
    @Override
    public DutyCalculationResult calculate(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        // Duty free - all portions are zero
        return new DutyCalculationResult(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}


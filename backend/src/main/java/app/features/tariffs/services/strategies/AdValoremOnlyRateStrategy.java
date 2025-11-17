package app.features.tariffs.services.strategies;

import app.features.tariffs.models.RateTypeCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for Ad Valorem rate multiplied by customs value only (code "7").
 * Formula: Ad Valorem * Value
 */
@Component
public class AdValoremOnlyRateStrategy implements RateCalculationStrategy {

    @Override
    public boolean appliesTo(RateTypeCode rateTypeCode) {
        return rateTypeCode == RateTypeCode.AD_VALOREM_ONLY;
    }

    @Override
    public DutyCalculationResult calculate(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2) {
        BigDecimal adValoremPortion = percentage(customsValue, adValRate);

        return new DutyCalculationResult(
                adValoremPortion,
                BigDecimal.ZERO,
                BigDecimal.ZERO);
    }

    private BigDecimal percentage(BigDecimal base, BigDecimal rate) {
        if (rate == null || base == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}

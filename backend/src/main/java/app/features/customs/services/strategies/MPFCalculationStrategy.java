package app.features.customs.services.strategies;

import app.features.customs.models.CustomsValue;
import app.features.customs.models.FeeAmount;
import app.features.customs.models.TransportMode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for calculating Merchandise Processing Fee (MPF).
 * 
 * Business Rules:
 * - MPF is 0.3464% of customs value
 * - Minimum: $32.71
 * - Maximum: $634.62
 * - Applies to all transport modes
 * 
 * Note: Manual surcharge ($3.93) for physical paper submission is not included.
 */
@Component
public class MPFCalculationStrategy implements FeeCalculationStrategy {

    private static final BigDecimal MPF_RATE = new BigDecimal("0.003464"); // 0.3464%
    private static final BigDecimal MPF_MINIMUM = new BigDecimal("32.71");
    private static final BigDecimal MPF_MAXIMUM = new BigDecimal("634.62");
    private static final String FEE_TYPE = "MPF";

    @Override
    public FeeAmount calculate(CustomsValue customsValue) {
        // Calculate MPF as percentage of customs value
        BigDecimal calculatedAmount = customsValue.getAmount()
            .multiply(MPF_RATE)
            .setScale(2, RoundingMode.HALF_UP);

        // Apply minimum cap
        if (calculatedAmount.compareTo(MPF_MINIMUM) < 0) {
            calculatedAmount = MPF_MINIMUM;
        }

        // Apply maximum cap
        if (calculatedAmount.compareTo(MPF_MAXIMUM) > 0) {
            calculatedAmount = MPF_MAXIMUM;
        }

        return FeeAmount.of(calculatedAmount, customsValue.getCurrency(), FEE_TYPE);
    }

    @Override
    public String getFeeType() {
        return FEE_TYPE;
    }

    @Override
    public boolean appliesTo(TransportMode transportMode) {
        // MPF applies to all transport modes
        return true;
    }
}

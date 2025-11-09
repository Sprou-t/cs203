package app.features.customs.services.strategies;

import app.features.customs.models.CustomsValue;
import app.features.customs.models.FeeAmount;
import app.features.customs.models.TransportMode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for calculating Harbor Maintenance Fee (HMF).
 * 
 * Business Rules:
 * - HMF is 0.125% of customs value
 * - Only applies to sea transport
 * - No minimum or maximum caps
 */
@Component
public class HMFCalculationStrategy implements FeeCalculationStrategy {

    private static final BigDecimal HMF_RATE = new BigDecimal("0.00125"); // 0.125%
    private static final String FEE_TYPE = "HMF";

    @Override
    public FeeAmount calculate(CustomsValue customsValue) {
        // Calculate HMF as percentage of customs value
        BigDecimal calculatedAmount = customsValue.getAmount()
            .multiply(HMF_RATE)
            .setScale(2, RoundingMode.HALF_UP);

        return FeeAmount.of(calculatedAmount, customsValue.getCurrency(), FEE_TYPE);
    }

    @Override
    public String getFeeType() {
        return FEE_TYPE;
    }

    @Override
    public boolean appliesTo(TransportMode transportMode) {
        // HMF only applies to sea transport
        return transportMode.qualifiesForHMF();
    }
}

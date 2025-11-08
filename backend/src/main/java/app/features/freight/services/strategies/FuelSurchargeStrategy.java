package app.features.freight.services.strategies;

import app.features.freight.config.FreightConstants;
import app.features.freight.models.CargoSpecifications;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for calculating fuel surcharge.
 * Fuel surcharge is a percentage of the base rate with a maximum cap.
 * Applies to all shipments.
 */
@Component
public class FuelSurchargeStrategy implements SurchargeStrategy {

    @Override
    public BigDecimal calculateSurcharge(BigDecimal baseRate, CargoSpecifications cargo) {
        // Calculate fuel surcharge as percentage of base rate
        BigDecimal surcharge = baseRate
                .multiply(BigDecimal.valueOf(FreightConstants.FUEL_SURCHARGE))
                .setScale(2, RoundingMode.HALF_UP);

        // Apply maximum cap
        BigDecimal maxCap = BigDecimal.valueOf(FreightConstants.MAX_FUEL_SURCHARGE);
        surcharge = surcharge.min(maxCap);

        return surcharge;
    }

    @Override
    public boolean appliesTo(CargoSpecifications cargo) {
        // Fuel surcharge always applies
        return true;
    }

    @Override
    public String getSurchargeType() {
        return "FUEL";
    }
}

package app.features.freight.services.strategies;

import app.features.freight.config.FreightConstants;
import app.features.freight.models.CargoSpecifications;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for calculating special handling surcharge.
 * Applies when cargo is hazardous, refrigerated, or fragile.
 * Includes risk factor multiplier based on cargo risk classification.
 */
@Component
public class SpecialHandlingSurchargeStrategy implements SurchargeStrategy {

    @Override
    public BigDecimal calculateSurcharge(BigDecimal baseRate, CargoSpecifications cargo) {
        if (!appliesTo(cargo)) {
            return BigDecimal.ZERO;
        }

        // Calculate base surcharge percentage
        double surchargeMultiplier = 0.0;

        if (cargo.isHazardous()) {
            surchargeMultiplier += FreightConstants.HAZARDOUS_MATERIAL_SURCHARGE;
        }

        if (cargo.isRefrigerated()) {
            surchargeMultiplier += FreightConstants.REFRIGERATED_SURCHARGE;
        }

        if (cargo.isFragile()) {
            surchargeMultiplier += FreightConstants.FRAGILE_SURCHARGE;
        }

        // Calculate base surcharge
        BigDecimal baseSurcharge = baseRate
                .multiply(BigDecimal.valueOf(surchargeMultiplier))
                .setScale(2, RoundingMode.HALF_UP);

        // Apply risk factor from cargo risk classification
        double riskFactor = cargo.getRiskClass().getFreightRiskFactor();
        BigDecimal surcharge = baseSurcharge
                .multiply(BigDecimal.valueOf(riskFactor))
                .setScale(2, RoundingMode.HALF_UP);

        // Apply maximum cap
        BigDecimal maxCap = BigDecimal.valueOf(FreightConstants.MAX_SPECIAL_HANDLING_SURCHARGE);
        surcharge = surcharge.min(maxCap);

        return surcharge;
    }

    @Override
    public boolean appliesTo(CargoSpecifications cargo) {
        // Applies if any special handling flag is set
        return cargo.isHazardous() || cargo.isRefrigerated() || cargo.isFragile();
    }

    @Override
    public String getSurchargeType() {
        return "SPECIAL_HANDLING";
    }
}

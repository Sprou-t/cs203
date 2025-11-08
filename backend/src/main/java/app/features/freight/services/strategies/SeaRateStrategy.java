package app.features.freight.services.strategies;

import app.features.freight.config.FreightConstants;
import app.features.freight.models.CargoSpecifications;
import app.features.freight.models.FreightDistance;
import app.features.freight.models.TransportMode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for SEA freight rate calculations.
 * Sea freight is typically cheapest but slowest.
 */
@Component
public class SeaRateStrategy implements TransportRateStrategy {

    @Override
    public TransportMode getTransportMode() {
        return TransportMode.SEA;
    }

    @Override
    public BigDecimal calculateDistanceComponent(FreightDistance distance) {
        double cost = distance.getKilometers() * FreightConstants.SEA_RATE_PER_KM;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateVolumeComponent(CargoSpecifications cargo) {
        double cost = cargo.getVolumeCubicMeters().doubleValue() * FreightConstants.SEA_RATE_PER_M3;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateWeightComponent(CargoSpecifications cargo) {
        double actualWeight = cargo.getWeightKg().doubleValue();
        double volume = cargo.getVolumeCubicMeters().doubleValue();

        // Calculate dimensional weight
        double dimensionalWeight = volume * FreightConstants.SEA_DIMENSIONAL_FACTOR;

        // Use chargeable weight (max of actual or dimensional)
        double chargeableWeight = Math.max(actualWeight, dimensionalWeight);

        double cost = chargeableWeight * FreightConstants.SEA_RATE_PER_KG;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMaxBaseFreightCap() {
        return BigDecimal.valueOf(FreightConstants.SEA_MAX_BASE_FREIGHT);
    }

    @Override
    public int calculateTransitDays(FreightDistance distance) {
        int days = (int) Math.ceil(distance.getKilometers() / FreightConstants.SEA_TRANSPORT_SPEED)
                + FreightConstants.SEA_ADDITIONAL_DAYS;
        return Math.max(days, 1); // Minimum 1 day
    }

    @Override
    public BigDecimal calculateCO2Emissions(FreightDistance distance, CargoSpecifications cargo) {
        // Convert weight to tons
        double weightTons = cargo.getWeightKg().doubleValue() / 1000.0;

        // Calculate ton-kilometers
        double tonKm = weightTons * distance.getKilometers();

        // Calculate emissions
        double emissions = tonKm * FreightConstants.SEA_CO2_EMISSIONS;

        return BigDecimal.valueOf(emissions).setScale(2, RoundingMode.HALF_UP);
    }
}

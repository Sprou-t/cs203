package app.features.freight.services.strategies;

import app.features.freight.config.FreightConstants;
import app.features.freight.models.CargoSpecifications;
import app.features.freight.models.FreightDistance;
import app.features.freight.models.TransportMode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy for LAND (truck) freight rate calculations.
 * Land freight offers good balance of speed and cost for short distances.
 */
@Component
public class LandRateStrategy implements TransportRateStrategy {

    @Override
    public TransportMode getTransportMode() {
        return TransportMode.LAND;
    }

    @Override
    public BigDecimal calculateDistanceComponent(FreightDistance distance) {
        double cost = distance.getKilometers() * FreightConstants.LAND_RATE_PER_KM;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateVolumeComponent(CargoSpecifications cargo) {
        double cost = cargo.getVolumeCubicMeters().doubleValue() * FreightConstants.LAND_RATE_PER_M3;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateWeightComponent(CargoSpecifications cargo) {
        double actualWeight = cargo.getWeightKg().doubleValue();
        double volume = cargo.getVolumeCubicMeters().doubleValue();

        // Calculate dimensional weight
        double dimensionalWeight = volume * FreightConstants.LAND_DIMENSIONAL_FACTOR;

        // Use chargeable weight (max of actual or dimensional)
        double chargeableWeight = Math.max(actualWeight, dimensionalWeight);

        double cost = chargeableWeight * FreightConstants.LAND_RATE_PER_KG;
        return BigDecimal.valueOf(cost).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMaxBaseFreightCap() {
        return BigDecimal.valueOf(FreightConstants.LAND_MAX_BASE_FREIGHT);
    }

    @Override
    public int calculateTransitDays(FreightDistance distance) {
        int days = (int) Math.ceil(distance.getKilometers() / FreightConstants.LAND_TRANSPORT_SPEED)
                + FreightConstants.LAND_ADDITIONAL_DAYS;
        return Math.max(days, 1); // Minimum 1 day
    }

    @Override
    public BigDecimal calculateCO2Emissions(FreightDistance distance, CargoSpecifications cargo) {
        // Convert weight to tons
        double weightTons = cargo.getWeightKg().doubleValue() / 1000.0;

        // Calculate ton-kilometers
        double tonKm = weightTons * distance.getKilometers();

        // Calculate emissions
        double emissions = tonKm * FreightConstants.LAND_CO2_EMISSIONS;

        return BigDecimal.valueOf(emissions).setScale(2, RoundingMode.HALF_UP);
    }
}

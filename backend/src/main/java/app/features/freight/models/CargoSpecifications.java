package app.features.freight.models;

import app.features.risk.entities.RiskClass;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing cargo specifications.
 * Encapsulates weight, volume, and special handling requirements.
 * Immutable and self-validating.
 */
public final class CargoSpecifications {
    private final BigDecimal weightKg;
    private final BigDecimal volumeCubicMeters;
    private final boolean isHazardous;
    private final boolean isRefrigerated;
    private final boolean isFragile;
    private final RiskClass riskClass;

    private CargoSpecifications(
            BigDecimal weightKg,
            BigDecimal volumeCubicMeters,
            boolean isHazardous,
            boolean isRefrigerated,
            boolean isFragile,
            RiskClass riskClass) {

        // Validate weight (allow zero or positive)
        if (weightKg == null || weightKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Weight must be non-negative: " + weightKg);
        }

        // Validate volume (allow zero or positive)
        if (volumeCubicMeters == null || volumeCubicMeters.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Volume must be non-negative: " + volumeCubicMeters);
        }

        this.weightKg = weightKg;
        this.volumeCubicMeters = volumeCubicMeters;
        this.isHazardous = isHazardous;
        this.isRefrigerated = isRefrigerated;
        this.isFragile = isFragile;
        this.riskClass = riskClass != null ? riskClass : RiskClass.MEDIUM;
    }

    /**
     * Factory method to create cargo specifications.
     */
    public static CargoSpecifications of(
            BigDecimal weightKg,
            BigDecimal volumeCubicMeters,
            boolean isHazardous,
            boolean isRefrigerated,
            boolean isFragile,
            RiskClass riskClass) {
        return new CargoSpecifications(
                weightKg,
                volumeCubicMeters,
                isHazardous,
                isRefrigerated,
                isFragile,
                riskClass);
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public BigDecimal getVolumeCubicMeters() {
        return volumeCubicMeters;
    }

    public boolean isHazardous() {
        return isHazardous;
    }

    public boolean isRefrigerated() {
        return isRefrigerated;
    }

    public boolean isFragile() {
        return isFragile;
    }

    public RiskClass getRiskClass() {
        return riskClass;
    }

    /**
     * Check if cargo requires any special handling.
     */
    public boolean requiresSpecialHandling() {
        return isHazardous || isRefrigerated || isFragile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        CargoSpecifications that = (CargoSpecifications) o;
        return isHazardous == that.isHazardous &&
                isRefrigerated == that.isRefrigerated &&
                isFragile == that.isFragile &&
                Objects.equals(weightKg, that.weightKg) &&
                Objects.equals(volumeCubicMeters, that.volumeCubicMeters) &&
                riskClass == that.riskClass;
    }

    @Override
    public int hashCode() {
        return Objects.hash(weightKg, volumeCubicMeters, isHazardous, isRefrigerated, isFragile, riskClass);
    }

    @Override
    public String toString() {
        return String.format(
                "CargoSpecifications{weight=%.2f kg, volume=%.3f m³, hazardous=%s, refrigerated=%s, fragile=%s, risk=%s}",
                weightKg, volumeCubicMeters, isHazardous, isRefrigerated, isFragile, riskClass);
    }
}

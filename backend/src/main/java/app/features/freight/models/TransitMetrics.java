package app.features.freight.models;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing transit metrics for a freight shipment.
 * Includes transit time and environmental impact.
 * Immutable and self-validating.
 */
public final class TransitMetrics {
    private final int transitDays;
    private final BigDecimal co2EmissionsKg;

    private TransitMetrics(int transitDays, BigDecimal co2EmissionsKg) {
        if (transitDays < 1) {
            throw new IllegalArgumentException("Transit days must be at least 1: " + transitDays);
        }
        if (co2EmissionsKg == null || co2EmissionsKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("CO2 emissions cannot be negative: " + co2EmissionsKg);
        }

        this.transitDays = transitDays;
        this.co2EmissionsKg = co2EmissionsKg;
    }

    /**
     * Factory method to create transit metrics.
     */
    public static TransitMetrics of(int transitDays, BigDecimal co2EmissionsKg) {
        return new TransitMetrics(transitDays, co2EmissionsKg);
    }

    public int getTransitDays() {
        return transitDays;
    }

    public BigDecimal getCo2EmissionsKg() {
        return co2EmissionsKg;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        TransitMetrics that = (TransitMetrics) o;
        return transitDays == that.transitDays &&
                Objects.equals(co2EmissionsKg, that.co2EmissionsKg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transitDays, co2EmissionsKg);
    }

    @Override
    public String toString() {
        return String.format("TransitMetrics{transitDays=%d, co2Emissions=%.2f kg}",
                transitDays, co2EmissionsKg);
    }
}

package app.features.freight.models;

import java.util.Objects;

/**
 * Value object representing freight distance in kilometers.
 * Immutable and self-validating.
 */
public final class FreightDistance {
    private final double kilometers;

    private FreightDistance(double kilometers) {
        if (kilometers < 0) {
            throw new IllegalArgumentException("Distance cannot be negative: " + kilometers);
        }
        if (Double.isNaN(kilometers) || Double.isInfinite(kilometers)) {
            throw new IllegalArgumentException("Distance must be a valid number");
        }
        // Round to 2 decimal places
        this.kilometers = Math.round(kilometers * 100.0) / 100.0;
    }

    /**
     * Factory method to create FreightDistance from kilometers.
     */
    public static FreightDistance ofKilometers(double kilometers) {
        return new FreightDistance(kilometers);
    }

    public double getKilometers() {
        return kilometers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        FreightDistance that = (FreightDistance) o;
        return Double.compare(that.kilometers, kilometers) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(kilometers);
    }

    @Override
    public String toString() {
        return kilometers + " km";
    }
}

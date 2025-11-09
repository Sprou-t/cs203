package app.features.freight.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value object representing freight cost breakdown.
 * Encapsulates all cost components with proper calculations.
 * Immutable and self-validating.
 */
public final class FreightCost {
    private final BigDecimal baseRate;
    private final BigDecimal weightSurcharge;
    private final BigDecimal specialHandlingSurcharge;
    private final BigDecimal fuelSurcharge;
    private final BigDecimal totalCost;
    private final String currency;

    private FreightCost(
            BigDecimal baseRate,
            BigDecimal weightSurcharge,
            BigDecimal specialHandlingSurcharge,
            BigDecimal fuelSurcharge,
            String currency) {

        // Validate components
        if (baseRate == null || baseRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Base rate cannot be negative: " + baseRate);
        }
        if (weightSurcharge == null || weightSurcharge.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Weight surcharge cannot be negative: " + weightSurcharge);
        }
        if (specialHandlingSurcharge == null || specialHandlingSurcharge.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Special handling surcharge cannot be negative: " + specialHandlingSurcharge);
        }
        if (fuelSurcharge == null || fuelSurcharge.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fuel surcharge cannot be negative: " + fuelSurcharge);
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        this.baseRate = baseRate.setScale(2, RoundingMode.HALF_UP);
        this.weightSurcharge = weightSurcharge.setScale(2, RoundingMode.HALF_UP);
        this.specialHandlingSurcharge = specialHandlingSurcharge.setScale(2, RoundingMode.HALF_UP);
        this.fuelSurcharge = fuelSurcharge.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;

        // Calculate total
        this.totalCost = this.baseRate
                .add(this.weightSurcharge)
                .add(this.specialHandlingSurcharge)
                .add(this.fuelSurcharge)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Factory method to create freight cost with all components.
     */
    public static FreightCost of(
            BigDecimal baseRate,
            BigDecimal weightSurcharge,
            BigDecimal specialHandlingSurcharge,
            BigDecimal fuelSurcharge,
            String currency) {
        return new FreightCost(
                baseRate,
                weightSurcharge,
                specialHandlingSurcharge,
                fuelSurcharge,
                currency);
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public BigDecimal getWeightSurcharge() {
        return weightSurcharge;
    }

    public BigDecimal getSpecialHandlingSurcharge() {
        return specialHandlingSurcharge;
    }

    public BigDecimal getFuelSurcharge() {
        return fuelSurcharge;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public String getCurrency() {
        return currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        FreightCost that = (FreightCost) o;
        return Objects.equals(baseRate, that.baseRate) &&
                Objects.equals(weightSurcharge, that.weightSurcharge) &&
                Objects.equals(specialHandlingSurcharge, that.specialHandlingSurcharge) &&
                Objects.equals(fuelSurcharge, that.fuelSurcharge) &&
                Objects.equals(currency, that.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(baseRate, weightSurcharge, specialHandlingSurcharge, fuelSurcharge, currency);
    }

    @Override
    public String toString() {
        return String.format("FreightCost{total=%s %s (base=%s, weight=%s, handling=%s, fuel=%s)}",
                totalCost, currency, baseRate, weightSurcharge, specialHandlingSurcharge, fuelSurcharge);
    }
}

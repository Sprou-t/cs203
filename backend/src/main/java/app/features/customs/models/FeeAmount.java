package app.features.customs.models;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing a customs fee amount.
 * Encapsulates the amount, currency, and type of fee.
 */
public final class FeeAmount {
    private final BigDecimal amount;
    private final String currency;
    private final String feeType;

    private FeeAmount(BigDecimal amount, String currency, String feeType) {
        this.amount = amount;
        this.currency = currency;
        this.feeType = feeType;
    }

    /**
     * Factory method to create a FeeAmount instance.
     *
     * @param amount The fee amount (must be non-negative)
     * @param currency The currency code
     * @param feeType The type of fee (e.g., "MPF", "HMF")
     * @return A validated FeeAmount instance
     * @throws IllegalArgumentException if validation fails
     */
    public static FeeAmount of(BigDecimal amount, String currency, String feeType) {
        validateAmount(amount);
        validateCurrency(currency);
        validateFeeType(feeType);
        return new FeeAmount(amount, currency, feeType);
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Fee amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fee amount cannot be negative");
        }
    }

    private static void validateCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }
    }

    private static void validateFeeType(String feeType) {
        if (feeType == null || feeType.isBlank()) {
            throw new IllegalArgumentException("Fee type is required");
        }
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getFeeType() {
        return feeType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FeeAmount)) return false;
        FeeAmount feeAmount = (FeeAmount) o;
        return amount.compareTo(feeAmount.amount) == 0 &&
               currency.equals(feeAmount.currency) &&
               feeType.equals(feeAmount.feeType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency, feeType);
    }

    @Override
    public String toString() {
        return feeType + ": " + amount + " " + currency;
    }
}

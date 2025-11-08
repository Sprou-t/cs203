package app.features.customs.models;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing customs value with validation.
 * Immutable and self-validating following Domain-Driven Design principles.
 */
public final class CustomsValue {
    private final BigDecimal amount;
    private final String currency;

    private CustomsValue(BigDecimal amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    /**
     * Factory method to create a CustomsValue instance.
     * Validates inputs before creating the object.
     *
     * @param amount The customs value amount (must be positive)
     * @param currency The currency code (e.g., "USD")
     * @return A validated CustomsValue instance
     * @throws IllegalArgumentException if validation fails
     */
    public static CustomsValue of(BigDecimal amount, String currency) {
        validateAmount(amount);
        validateCurrency(currency);
        return new CustomsValue(amount, currency);
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Customs value amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Customs value amount must be positive");
        }
    }

    private static void validateCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    /**
     * Multiply the customs value by a rate.
     *
     * @param rate The rate to multiply by
     * @return A new CustomsValue with the multiplied amount
     */
    public CustomsValue multiply(BigDecimal rate) {
        return new CustomsValue(amount.multiply(rate), currency);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomsValue)) return false;
        CustomsValue that = (CustomsValue) o;
        return amount.compareTo(that.amount) == 0 && 
               currency.equals(that.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}

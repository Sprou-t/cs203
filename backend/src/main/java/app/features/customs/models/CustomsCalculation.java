package app.features.customs.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Domain aggregate representing a complete customs calculation.
 * Encapsulates all fees and provides business methods to manipulate them.
 */
public class CustomsCalculation {
    private final CustomsValue customsValue;
    private final List<FeeAmount> fees;

    public CustomsCalculation(CustomsValue customsValue) {
        if (customsValue == null) {
            throw new IllegalArgumentException("Customs value cannot be null");
        }
        this.customsValue = customsValue;
        this.fees = new ArrayList<>();
    }

    /**
     * Add a fee to this calculation.
     *
     * @param fee The fee to add
     * @throws IllegalArgumentException if fee is null or currency doesn't match
     */
    public void addFee(FeeAmount fee) {
        if (fee == null) {
            throw new IllegalArgumentException("Fee cannot be null");
        }
        if (!fee.getCurrency().equals(customsValue.getCurrency())) {
            throw new IllegalArgumentException(
                "Fee currency (" + fee.getCurrency() + 
                ") must match customs value currency (" + customsValue.getCurrency() + ")"
            );
        }
        fees.add(fee);
    }

    /**
     * Get the total amount of all fees.
     *
     * @return The sum of all fees
     */
    public BigDecimal getTotalAmount() {
        return fees.stream()
            .map(FeeAmount::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get a fee by its type.
     *
     * @param feeType The type of fee to retrieve
     * @return The fee amount, or BigDecimal.ZERO if not found
     */
    public BigDecimal getFeeByType(String feeType) {
        return fees.stream()
            .filter(fee -> fee.getFeeType().equals(feeType))
            .findFirst()
            .map(FeeAmount::getAmount)
            .orElse(BigDecimal.ZERO);
    }

    public CustomsValue getCustomsValue() {
        return customsValue;
    }

    public String getCurrency() {
        return customsValue.getCurrency();
    }

    /**
     * Get an unmodifiable list of all fees.
     *
     * @return Immutable list of fees
     */
    public List<FeeAmount> getFees() {
        return Collections.unmodifiableList(fees);
    }

    /**
     * Check if this calculation has any fees.
     *
     * @return true if at least one fee exists
     */
    public boolean hasFees() {
        return !fees.isEmpty();
    }
}

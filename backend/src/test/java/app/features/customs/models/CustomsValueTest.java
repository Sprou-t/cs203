package app.features.customs.models;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for CustomsValue value object.
 * Tests validation, immutability, and equality.
 */
class CustomsValueTest {

    @Test
    @DisplayName("Should create CustomsValue with valid amount and currency")
    void shouldCreateWithValidInputs() {
        // Given
        BigDecimal amount = new BigDecimal("10000.00");
        String currency = "USD";

        // When
        CustomsValue value = CustomsValue.of(amount, currency);

        // Then
        assertThat(value.getAmount()).isEqualByComparingTo(amount);
        assertThat(value.getCurrency()).isEqualTo(currency);
    }

    @Test
    @DisplayName("Should throw exception when amount is null")
    void shouldThrowWhenAmountIsNull() {
        assertThatThrownBy(() -> CustomsValue.of(null, "USD"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("amount cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when amount is zero")
    void shouldThrowWhenAmountIsZero() {
        assertThatThrownBy(() -> CustomsValue.of(BigDecimal.ZERO, "USD"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("must be positive");
    }

    @Test
    @DisplayName("Should throw exception when amount is negative")
    void shouldThrowWhenAmountIsNegative() {
        assertThatThrownBy(() -> CustomsValue.of(new BigDecimal("-100"), "USD"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("must be positive");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Should throw exception when currency is null or blank")
    void shouldThrowWhenCurrencyIsInvalid(String currency) {
        assertThatThrownBy(() -> CustomsValue.of(new BigDecimal("100"), currency))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Currency is required");
    }

    @Test
    @DisplayName("Should multiply customs value by rate")
    void shouldMultiplyByRate() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("10000"), "USD");
        BigDecimal rate = new BigDecimal("0.003464");

        // When
        CustomsValue result = value.multiply(rate);

        // Then
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("34.64"));
        assertThat(result.getCurrency()).isEqualTo("USD");
    }

    @Test
    @DisplayName("Should be equal when amount and currency match")
    void shouldBeEqualWhenValuesMatch() {
        // Given
        CustomsValue value1 = CustomsValue.of(new BigDecimal("100.00"), "USD");
        CustomsValue value2 = CustomsValue.of(new BigDecimal("100.00"), "USD");

        // Then
        assertThat(value1).isEqualTo(value2);
        assertThat(value1.hashCode()).isEqualTo(value2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal when amounts differ")
    void shouldNotBeEqualWhenAmountsDiffer() {
        // Given
        CustomsValue value1 = CustomsValue.of(new BigDecimal("100.00"), "USD");
        CustomsValue value2 = CustomsValue.of(new BigDecimal("200.00"), "USD");

        // Then
        assertThat(value1).isNotEqualTo(value2);
    }

    @Test
    @DisplayName("Should not be equal when currencies differ")
    void shouldNotBeEqualWhenCurrenciesDiffer() {
        // Given
        CustomsValue value1 = CustomsValue.of(new BigDecimal("100.00"), "USD");
        CustomsValue value2 = CustomsValue.of(new BigDecimal("100.00"), "EUR");

        // Then
        assertThat(value1).isNotEqualTo(value2);
    }

    @Test
    @DisplayName("Should format toString correctly")
    void shouldFormatToString() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("10000.50"), "USD");

        // When
        String result = value.toString();

        // Then
        assertThat(result).isEqualTo("10000.50 USD");
    }
}

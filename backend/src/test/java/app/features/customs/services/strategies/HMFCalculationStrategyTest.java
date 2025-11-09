package app.features.customs.services.strategies;

import app.features.customs.models.CustomsValue;
import app.features.customs.models.FeeAmount;
import app.features.customs.models.TransportMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for HMFCalculationStrategy.
 * Tests business rules for Harbor Maintenance Fee calculation.
 */
class HMFCalculationStrategyTest {

    private HMFCalculationStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new HMFCalculationStrategy();
    }

    @Test
    @DisplayName("Should return HMF as fee type")
    void shouldReturnHMFFeeType() {
        assertThat(strategy.getFeeType()).isEqualTo("HMF");
    }

    @Test
    @DisplayName("Should only apply to sea transport")
    void shouldOnlyApplyToSeaTransport() {
        assertThat(strategy.appliesTo(TransportMode.SEA)).isTrue();
        assertThat(strategy.appliesTo(TransportMode.AIR)).isFalse();
        assertThat(strategy.appliesTo(TransportMode.LAND)).isFalse();
        assertThat(strategy.appliesTo(TransportMode.RAIL)).isFalse();
    }

    @Test
    @DisplayName("Should calculate HMF as 0.125% of customs value")
    void shouldCalculateHMFCorrectly() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("10000"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then - 10000 * 0.00125 = 12.50
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("12.50"));
        assertThat(fee.getCurrency()).isEqualTo("USD");
        assertThat(fee.getFeeType()).isEqualTo("HMF");
    }

    @Test
    @DisplayName("Should calculate HMF for large customs value")
    void shouldCalculateForLargeValue() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("1000000"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then - 1000000 * 0.00125 = 1250.00
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("1250.00"));
    }

    @Test
    @DisplayName("Should calculate HMF for small customs value")
    void shouldCalculateForSmallValue() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("100"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then - 100 * 0.00125 = 0.13 (rounded)
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("0.13"));
    }

    @Test
    @DisplayName("Should round to 2 decimal places")
    void shouldRoundToTwoDecimalPlaces() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("33333.33"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then - 33333.33 * 0.00125 = 41.67 (rounded)
        assertThat(fee.getAmount().scale()).isEqualTo(2);
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("41.67"));
    }
}

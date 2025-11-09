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
 * Unit tests for MPFCalculationStrategy.
 * Tests business rules for Merchandise Processing Fee calculation.
 */
class MPFCalculationStrategyTest {

    private MPFCalculationStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new MPFCalculationStrategy();
    }

    @Test
    @DisplayName("Should return MPF as fee type")
    void shouldReturnMPFFeeType() {
        assertThat(strategy.getFeeType()).isEqualTo("MPF");
    }

    @Test
    @DisplayName("Should apply to all transport modes")
    void shouldApplyToAllTransportModes() {
        assertThat(strategy.appliesTo(TransportMode.SEA)).isTrue();
        assertThat(strategy.appliesTo(TransportMode.AIR)).isTrue();
        assertThat(strategy.appliesTo(TransportMode.LAND)).isTrue();
        assertThat(strategy.appliesTo(TransportMode.RAIL)).isTrue();
    }

    @Test
    @DisplayName("Should apply minimum MPF when calculated is below minimum")
    void shouldApplyMinimumWhenBelowThreshold() {
        // Given - small customs value that would calculate to less than minimum
        CustomsValue value = CustomsValue.of(new BigDecimal("100"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("32.71")); // Minimum
        assertThat(fee.getCurrency()).isEqualTo("USD");
        assertThat(fee.getFeeType()).isEqualTo("MPF");
    }

    @Test
    @DisplayName("Should apply maximum MPF when calculated exceeds maximum")
    void shouldApplyMaximumWhenAboveThreshold() {
        // Given - large customs value that would calculate to more than maximum
        CustomsValue value = CustomsValue.of(new BigDecimal("1000000"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("634.62")); // Maximum
        assertThat(fee.getCurrency()).isEqualTo("USD");
        assertThat(fee.getFeeType()).isEqualTo("MPF");
    }

    @Test
    @DisplayName("Should calculate MPF correctly when within min-max range")
    void shouldCalculateCorrectlyWhenInRange() {
        // Given - customs value that results in MPF between min and max
        CustomsValue value = CustomsValue.of(new BigDecimal("50000"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then
        // 50000 * 0.003464 = 173.20
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("173.20"));
        assertThat(fee.getCurrency()).isEqualTo("USD");
        assertThat(fee.getFeeType()).isEqualTo("MPF");
    }

    @Test
    @DisplayName("Should calculate MPF at minimum boundary")
    void shouldCalculateAtMinimumBoundary() {
        // Given - value that calculates to exactly minimum
        // 32.71 / 0.003464 = ~9443.64
        CustomsValue value = CustomsValue.of(new BigDecimal("9443.64"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("32.71"));
    }

    @Test
    @DisplayName("Should calculate MPF at maximum boundary")
    void shouldCalculateAtMaximumBoundary() {
        // Given - value that calculates to exactly maximum
        // 634.62 / 0.003464 = ~183,249.42
        CustomsValue value = CustomsValue.of(new BigDecimal("183249.42"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("634.62"));
    }

    @Test
    @DisplayName("Should round to 2 decimal places")
    void shouldRoundToTwoDecimalPlaces() {
        // Given
        CustomsValue value = CustomsValue.of(new BigDecimal("33333.33"), "USD");

        // When
        FeeAmount fee = strategy.calculate(value);

        // Then - 33333.33 * 0.003464 = 115.466... rounds to 115.47 (HALF_UP)
        assertThat(fee.getAmount().scale()).isEqualTo(2);
        assertThat(fee.getAmount()).isEqualByComparingTo(new BigDecimal("115.47"));
    }
}

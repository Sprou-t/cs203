package app.features.customs.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import app.features.customs.configs.CustomsConfig;
import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.services.strategies.HMFCalculationStrategy;
import app.features.customs.services.strategies.MPFCalculationStrategy;

public class CustomsCalculationServiceTest {

    private CustomsCalculationService service;

    @BeforeEach
    void setUp() {
        // Initialize service with strategies
        service = new CustomsCalculationService(List.of(
                new MPFCalculationStrategy(),
                new HMFCalculationStrategy()));
    }

    private CustomsCalculationRequest createBaseRequest() {
        CustomsCalculationRequest request = new CustomsCalculationRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setHtsCode("8471.30.0100");
        request.setCustomsValue(new BigDecimal("10000.00"));
        request.setTransportMode("sea");
        return request;
    }

    @Test
    @DisplayName("Basic customs calculation test")
    void testBasicCustomsCalculation() {
        CustomsCalculationRequest request = createBaseRequest();
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertNotNull(response);

        // MPF is 0.3464% of customs value
        BigDecimal expectedMpf = request.getCustomsValue().multiply(CustomsConfig.MPF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedMpf, response.getMpfPortion());

        // HMF is 0.125% of customs value for sea transport
        BigDecimal expectedHmf = request.getCustomsValue().multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());

        // Total should be sum of MPF and HMF
        BigDecimal expectedTotal = expectedMpf.add(expectedHmf);
        assertEquals(expectedTotal, response.getTotal());
    }

    @Test
    @DisplayName("Minimum MPF applied when value is small")
    void testMinimumMpfApplied() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("1000.00")); // Small value to trigger minimum MPF
        CustomsCalculationResponse response = service.calculateCustoms(request);

        // MPF should be minimum ($32.71)
        assertEquals(CustomsConfig.MPF_MINIMUM, response.getMpfPortion());

        // HMF still calculated normally
        BigDecimal expectedHmf = request.getCustomsValue().multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());

        // Total should be minimum MPF + HMF
        BigDecimal expectedTotal = CustomsConfig.MPF_MINIMUM.add(expectedHmf);
        assertEquals(expectedTotal, response.getTotal());
    }

    @Test
    @DisplayName("Maximum MPF applied when value is large")
    void testMaximumMpfApplied() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("1000000.00")); // Large value to trigger maximum MPF
        CustomsCalculationResponse response = service.calculateCustoms(request);

        // MPF should be maximum ($634.62)
        assertEquals(CustomsConfig.MPF_MAXIMUM, response.getMpfPortion());

        // HMF still calculated normally
        BigDecimal expectedHmf = request.getCustomsValue().multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());

        // Total should be maximum MPF + HMF
        BigDecimal expectedTotal = CustomsConfig.MPF_MAXIMUM.add(expectedHmf);
        assertEquals(expectedTotal, response.getTotal());
    }

    @Test
    @DisplayName("HMF not applied for non-sea transport")
    void testHmfNotAppliedForNonSeaTransport() {
        // Test with air transport
        CustomsCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        CustomsCalculationResponse airResponse = service.calculateCustoms(airRequest);

        assertNotNull(airResponse);

        // MPF should be calculated normally
        BigDecimal expectedMpf = airRequest.getCustomsValue().multiply(CustomsConfig.MPF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedMpf, airResponse.getMpfPortion());

        // HMF should be zero for air transport
        assertEquals(BigDecimal.ZERO, airResponse.getHmfPortion());

        // Total should equal MPF only
        assertEquals(expectedMpf, airResponse.getTotal());

        // Test with land transport
        CustomsCalculationRequest landRequest = createBaseRequest();
        landRequest.setTransportMode("land");
        CustomsCalculationResponse landResponse = service.calculateCustoms(landRequest);

        // HMF should be zero for land transport
        assertEquals(BigDecimal.ZERO, landResponse.getHmfPortion());
    }

    @Test
    @DisplayName("HMF is case-insensitive for sea transport")
    void testHmfCaseInsensitiveForSeaTransport() {
        // Test with uppercase "SEA"
        CustomsCalculationRequest upperCaseRequest = createBaseRequest();
        upperCaseRequest.setTransportMode("SEA");
        CustomsCalculationResponse upperCaseResponse = service.calculateCustoms(upperCaseRequest);

        // HMF should be applied despite case
        BigDecimal expectedHmf = upperCaseRequest.getCustomsValue().multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, upperCaseResponse.getHmfPortion());
    }

    @Test
    @DisplayName("Null transport mode doesn't apply HMF")
    void testNullTransportModeNoHmf() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setTransportMode(null);
        CustomsCalculationResponse response = service.calculateCustoms(request);

        // HMF should be zero when transport mode is null
        assertEquals(BigDecimal.ZERO, response.getHmfPortion());

        // MPF should still be calculated
        BigDecimal expectedMpf = request.getCustomsValue().multiply(CustomsConfig.MPF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedMpf, response.getMpfPortion());

        // Total should equal MPF only
        assertEquals(expectedMpf, response.getTotal());
    }

    @Test
    @DisplayName("Exact MPF calculation at boundaries")
    void testExactMpfCalculationAtBoundaries() {
        // Test at lower boundary (MPF just above minimum)
        BigDecimal lowerBoundValue = CustomsConfig.MPF_MINIMUM.divide(CustomsConfig.MPF_RATE, 2, RoundingMode.CEILING);
        CustomsCalculationRequest lowerRequest = createBaseRequest();
        lowerRequest.setCustomsValue(lowerBoundValue);
        CustomsCalculationResponse lowerResponse = service.calculateCustoms(lowerRequest);

        // MPF should be just above minimum
        assertThat(lowerResponse.getMpfPortion()).isGreaterThanOrEqualTo(CustomsConfig.MPF_MINIMUM);

        // Test at upper boundary (MPF just below maximum)
        BigDecimal upperBoundValue = CustomsConfig.MPF_MAXIMUM.divide(CustomsConfig.MPF_RATE, 2, RoundingMode.FLOOR);
        CustomsCalculationRequest upperRequest = createBaseRequest();
        upperRequest.setCustomsValue(upperBoundValue);
        CustomsCalculationResponse upperResponse = service.calculateCustoms(upperRequest);

        // MPF should be just below maximum
        assertThat(upperResponse.getMpfPortion()).isLessThanOrEqualTo(CustomsConfig.MPF_MAXIMUM);
    }

    @Test
    @DisplayName("HMF calculation precision")
    void testHmfCalculationPrecision() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("12345.67"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        // HMF should be precisely calculated (0.125% of customs value)
        BigDecimal expectedHmf = new BigDecimal("12345.67").multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());

        // Verify the exact calculated value
        assertEquals(new BigDecimal("15.43"), response.getHmfPortion());
    }

    @Test
    @DisplayName("MPF calculation precision")
    void testMpfCalculationPrecision() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("12345.67"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        // MPF should be precisely calculated (0.3464% of customs value)
        BigDecimal expectedMpf = new BigDecimal("12345.67").multiply(CustomsConfig.MPF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedMpf, response.getMpfPortion());

        // Verify the exact calculated value
        assertEquals(new BigDecimal("42.77"), response.getMpfPortion());
    }

    @Test
    @DisplayName("MPF exactly at minimum threshold")
    void testMpfExactlyAtMinimumThreshold() {
        BigDecimal thresholdValue = CustomsConfig.MPF_MINIMUM.divide(CustomsConfig.MPF_RATE, 2, RoundingMode.HALF_UP);
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(thresholdValue);
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertThat(response.getMpfPortion()).isGreaterThanOrEqualTo(CustomsConfig.MPF_MINIMUM);
    }

    @Test
    @DisplayName("MPF exactly at maximum threshold")
    void testMpfExactlyAtMaximumThreshold() {
        BigDecimal thresholdValue = CustomsConfig.MPF_MAXIMUM.divide(CustomsConfig.MPF_RATE, 2, RoundingMode.HALF_UP);
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(thresholdValue);
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertThat(response.getMpfPortion()).isLessThanOrEqualTo(CustomsConfig.MPF_MAXIMUM);
    }

    @Test
    @DisplayName("MPF just below minimum threshold")
    void testMpfJustBelowMinimumThreshold() {
        BigDecimal lowValue = new BigDecimal("100.00");
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(lowValue);
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(CustomsConfig.MPF_MINIMUM, response.getMpfPortion());
        assertThat(response.getMpfPortion()).isEqualTo(new BigDecimal("32.71"));
    }

    @Test
    @DisplayName("MPF just above maximum threshold")
    void testMpfJustAboveMaximumThreshold() {
        BigDecimal highValue = new BigDecimal("500000.00");
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(highValue);
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(CustomsConfig.MPF_MAXIMUM, response.getMpfPortion());
        assertThat(response.getMpfPortion()).isEqualTo(new BigDecimal("634.62"));
    }

    @Test
    @DisplayName("Very small customs value")
    void testVerySmallCustomsValue() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("1.00"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(CustomsConfig.MPF_MINIMUM, response.getMpfPortion());
        assertThat(response.getHmfPortion()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertNotNull(response.getTotal());
    }

    @Test
    @DisplayName("Very large customs value")
    void testVeryLargeCustomsValue() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("10000000.00"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(CustomsConfig.MPF_MAXIMUM, response.getMpfPortion());
        BigDecimal expectedHmf = new BigDecimal("10000000.00").multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());
        assertEquals(new BigDecimal("12500.00"), response.getHmfPortion());
    }

    @Test
    @DisplayName("HMF calculation for different customs values")
    void testHmfCalculationForDifferentValues() {
        CustomsCalculationRequest request1 = createBaseRequest();
        request1.setCustomsValue(new BigDecimal("1000.00"));
        CustomsCalculationResponse response1 = service.calculateCustoms(request1);

        CustomsCalculationRequest request2 = createBaseRequest();
        request2.setCustomsValue(new BigDecimal("10000.00"));
        CustomsCalculationResponse response2 = service.calculateCustoms(request2);

        assertThat(response2.getHmfPortion()).isGreaterThan(response1.getHmfPortion());
        assertThat(response2.getHmfPortion()).isEqualTo(response1.getHmfPortion().multiply(new BigDecimal("10")));
    }

    @Test
    @DisplayName("HMF with decimal precision")
    void testHmfWithDecimalPrecision() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("54321.98"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        BigDecimal expectedHmf = new BigDecimal("54321.98").multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());
        assertEquals(new BigDecimal("67.90"), response.getHmfPortion());
    }

    @Test
    @DisplayName("Rail transport no HMF")
    void testRailTransportNoHmf() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setTransportMode("rail");
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(BigDecimal.ZERO, response.getHmfPortion());
        assertThat(response.getMpfPortion()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Multiple transport modes comparison")
    void testMultipleTransportModesComparison() {
        BigDecimal testValue = new BigDecimal("50000.00");

        CustomsCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setCustomsValue(testValue);
        seaRequest.setTransportMode("sea");
        CustomsCalculationResponse seaResponse = service.calculateCustoms(seaRequest);

        CustomsCalculationRequest airRequest = createBaseRequest();
        airRequest.setCustomsValue(testValue);
        airRequest.setTransportMode("air");
        CustomsCalculationResponse airResponse = service.calculateCustoms(airRequest);

        CustomsCalculationRequest landRequest = createBaseRequest();
        landRequest.setCustomsValue(testValue);
        landRequest.setTransportMode("land");
        CustomsCalculationResponse landResponse = service.calculateCustoms(landRequest);

        assertEquals(seaResponse.getMpfPortion(), airResponse.getMpfPortion());
        assertEquals(seaResponse.getMpfPortion(), landResponse.getMpfPortion());

        assertThat(seaResponse.getHmfPortion()).isGreaterThan(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, airResponse.getHmfPortion());
        assertEquals(BigDecimal.ZERO, landResponse.getHmfPortion());

        assertThat(seaResponse.getTotal()).isGreaterThan(airResponse.getTotal());
        assertEquals(airResponse.getTotal(), landResponse.getTotal());
    }

    @Test
    @DisplayName("Total calculation verification")
    void testTotalCalculationVerification() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("25000.00"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        BigDecimal calculatedTotal = response.getMpfPortion().add(response.getHmfPortion());
        assertEquals(calculatedTotal, response.getTotal());
        assertThat(response.getTotal()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Mixed case transport mode sea")
    void testMixedCaseTransportModeSea() {
        CustomsCalculationRequest request1 = createBaseRequest();
        request1.setTransportMode("Sea");
        CustomsCalculationResponse response1 = service.calculateCustoms(request1);

        CustomsCalculationRequest request2 = createBaseRequest();
        request2.setTransportMode("sEa");
        CustomsCalculationResponse response2 = service.calculateCustoms(request2);

        assertThat(response1.getHmfPortion()).isGreaterThan(BigDecimal.ZERO);
        assertThat(response2.getHmfPortion()).isGreaterThan(BigDecimal.ZERO);
        assertEquals(response1.getHmfPortion(), response2.getHmfPortion());
    }

    @Test
    @DisplayName("Response object completeness")
    void testResponseObjectCompleteness() {
        CustomsCalculationRequest request = createBaseRequest();
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertNotNull(response);
        assertNotNull(response.getMpfPortion());
        assertNotNull(response.getHmfPortion());
        assertNotNull(response.getTotal());
        assertThat(response.getMpfPortion()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertThat(response.getHmfPortion()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertThat(response.getTotal()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("MPF rounding verification")
    void testMpfRoundingVerification() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("12345.678"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        BigDecimal expectedMpf = new BigDecimal("12345.678").multiply(CustomsConfig.MPF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedMpf, response.getMpfPortion());
        assertEquals(2, response.getMpfPortion().scale());
    }

    @Test
    @DisplayName("HMF rounding verification")
    void testHmfRoundingVerification() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("12345.678"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        BigDecimal expectedHmf = new BigDecimal("12345.678").multiply(CustomsConfig.HMF_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedHmf, response.getHmfPortion());
        assertEquals(2, response.getHmfPortion().scale());
    }

    @Test
    @DisplayName("Total rounding verification")
    void testTotalRoundingVerification() {
        CustomsCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("12345.678"));
        CustomsCalculationResponse response = service.calculateCustoms(request);

        assertEquals(2, response.getTotal().scale());
        BigDecimal manualTotal = response.getMpfPortion().add(response.getHmfPortion());
        assertEquals(manualTotal, response.getTotal());
    }
}
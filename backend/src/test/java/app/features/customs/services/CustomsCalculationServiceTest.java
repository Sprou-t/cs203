package app.features.customs.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import app.features.customs.configs.CustomsConfig;
import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;

public class CustomsCalculationServiceTest {

    private CustomsCalculationService service;

    @BeforeEach
    void setUp() {
        service = new CustomsCalculationService();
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
}
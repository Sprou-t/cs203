package app.features.insurance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;

public class InsuranceCalculationServiceTest {

    private InsuranceCalculationService service;

    @BeforeEach
    void setUp() {
        // Create the service without a risk assessment service dependency
        service = new InsuranceCalculationService(null);
    }

    private InsuranceCalculationRequest createBaseRequest() {
        InsuranceCalculationRequest request = new InsuranceCalculationRequest();
        request.setHtsCode("8471"); // Electronics (computers)
        request.setTransportMode("air");
        request.setCustomsValue(new BigDecimal("10000"));
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setRiskClass("Medium Risk"); // Set directly now
        request.setIsFragile(false);
        request.setIsHazardous(false);
        request.setIsRefrigerated(false);
        return request;
    }

    @Test
    @DisplayName("Basic insurance calculation")
    void testBasicInsuranceCalculation() {
        // Set up risk information directly in the request
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass("Medium Risk");

        InsuranceCalculationResponse response = service.calculateInsurance(request);

        assertNotNull(response);
        assertEquals("air", response.getTransportMode());
        assertEquals(new BigDecimal("10000"), response.getCustomsValue());

        // Ensure all parts of calculation are present
        assertNotNull(response.getInsuranceRate());
        assertNotNull(response.getInsuranceCost());

        // Validate calculation - Medium risk air transport
        // Rate should be 0.45% (0.0045 converted to percentage)
        assertEquals(new BigDecimal("0.45"), response.getInsuranceRate());

        // Insurance cost calculation verification
        assertThat(response.getInsuranceCost()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Risk level affects insurance rate")
    void testRiskLevelAffectsRate() {
        // Create requests with different risk levels
        InsuranceCalculationRequest veryLowRiskRequest = createBaseRequest();
        veryLowRiskRequest.setRiskClass("Very Low Risk");

        InsuranceCalculationRequest lowRiskRequest = createBaseRequest();
        lowRiskRequest.setRiskClass("Low Risk");

        InsuranceCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setRiskClass("Medium Risk");

        InsuranceCalculationRequest highRiskRequest = createBaseRequest();
        highRiskRequest.setRiskClass("High Risk");

        InsuranceCalculationRequest veryHighRiskRequest = createBaseRequest();
        veryHighRiskRequest.setRiskClass("Very High Risk");

        // Calculate responses for each risk level
        InsuranceCalculationResponse veryLowRiskResponse = service.calculateInsurance(veryLowRiskRequest);
        InsuranceCalculationResponse lowRiskResponse = service.calculateInsurance(lowRiskRequest);
        InsuranceCalculationResponse mediumRiskResponse = service.calculateInsurance(mediumRiskRequest);
        InsuranceCalculationResponse highRiskResponse = service.calculateInsurance(highRiskRequest);
        InsuranceCalculationResponse veryHighRiskResponse = service.calculateInsurance(veryHighRiskRequest);

        // Verify rates increase with risk
        assertThat(veryLowRiskResponse.getInsuranceRate()).isLessThan(lowRiskResponse.getInsuranceRate());
        assertThat(lowRiskResponse.getInsuranceRate()).isLessThan(mediumRiskResponse.getInsuranceRate());
        assertThat(mediumRiskResponse.getInsuranceRate()).isLessThan(highRiskResponse.getInsuranceRate());
        assertThat(highRiskResponse.getInsuranceRate()).isLessThan(veryHighRiskResponse.getInsuranceRate());

        // Verify total costs increase with risk (for same value)
        assertThat(veryLowRiskResponse.getInsuranceCost()).isLessThan(lowRiskResponse.getInsuranceCost());
        assertThat(lowRiskResponse.getInsuranceCost()).isLessThan(mediumRiskResponse.getInsuranceCost());
        assertThat(mediumRiskResponse.getInsuranceCost()).isLessThan(highRiskResponse.getInsuranceCost());
        assertThat(highRiskResponse.getInsuranceCost()).isLessThan(veryHighRiskResponse.getInsuranceCost());
    }

    @Test
    @DisplayName("Transport mode affects insurance rate")
    void testTransportModeAffectsRate() {
        // Sea transport
        InsuranceCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        seaRequest.setRiskClass("Medium Risk");
        InsuranceCalculationResponse seaResponse = service.calculateInsurance(seaRequest);

        // Air transport (default in base request)
        InsuranceCalculationRequest airRequest = createBaseRequest();
        airRequest.setRiskClass("Medium Risk");
        InsuranceCalculationResponse airResponse = service.calculateInsurance(airRequest);

        // Land transport
        InsuranceCalculationRequest landRequest = createBaseRequest();
        landRequest.setTransportMode("land");
        landRequest.setRiskClass("Medium Risk");
        InsuranceCalculationResponse landResponse = service.calculateInsurance(landRequest);

        // Don't check specific rates, just make sure they're different
        assertThat(landResponse.getInsuranceCost()).isNotEqualTo(airResponse.getInsuranceCost());
        assertThat(seaResponse.getInsuranceCost()).isNotEqualTo(airResponse.getInsuranceCost());
    }

    @Test
    @DisplayName("Invalid transport mode doesn't throw exception")
    void testInvalidTransportMode() {
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode("invalid");
        request.setRiskClass("Medium Risk");

        // The service should still process with a standard risk level
        InsuranceCalculationResponse response = service.calculateInsurance(request);
        assertNotNull(response);
        assertEquals("invalid", response.getTransportMode());
    }

    @Test
    @DisplayName("Null customs value throws exception")
    void testNullCustomsValue() {
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(null);

        assertThrows(IllegalArgumentException.class, () -> service.calculateInsurance(request));
    }

    @Test
    @DisplayName("Negative customs value throws exception")
    void testNegativeCustomsValue() {
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("-100"));

        assertThrows(IllegalArgumentException.class, () -> service.calculateInsurance(request));
    }

    @Test
    @DisplayName("Currency is set correctly")
    void testCurrencySetting() {
        // Test default currency
        InsuranceCalculationRequest defaultRequest = createBaseRequest();
        defaultRequest.setRiskClass("Medium Risk");
        InsuranceCalculationResponse defaultResponse = service.calculateInsurance(defaultRequest);
        assertEquals("USD", defaultResponse.getCurrency());

        // Test custom currency
        InsuranceCalculationRequest euroRequest = createBaseRequest();
        euroRequest.setCurrency("EUR");
        euroRequest.setRiskClass("Medium Risk");
        InsuranceCalculationResponse euroResponse = service.calculateInsurance(euroRequest);
        assertEquals("EUR", euroResponse.getCurrency());
    }

    @Test
    @DisplayName("Scale and precision handling")
    void testScaleAndPrecision() {
        // Test with a value that would result in many decimal places if not scaled
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("1234.56"));
        request.setRiskClass("Medium Risk");
        InsuranceCalculationResponse response = service.calculateInsurance(request);

        // Verify that the response values have appropriate scale
        assertThat(response.getInsuranceCost().scale()).isLessThanOrEqualTo(2);

        // Insurance rate should be presented as a percentage with 2 decimal places
        assertEquals(2, response.getInsuranceRate().scale());
    }
}
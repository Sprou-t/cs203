package app.features.insurance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.services.RiskAsessService;

public class InsuranceCalculationServiceTest {

    private InsuranceCalculationService service;
    private RiskAsessService riskAsessService;

    @BeforeEach
    void setUp() {
        // Mock the RiskAssessService
        riskAsessService = Mockito.mock(RiskAsessService.class);

        // Create the service with mocked dependencies
        service = new InsuranceCalculationService(riskAsessService);

        // Set up default mock behavior for risk assessment
        setupDefaultRiskAssessmentMock();
    }

    private void setupDefaultRiskAssessmentMock() {
        // Default to medium risk
        RiskAssessResponse mediumRiskResponse = new RiskAssessResponse();
        mediumRiskResponse.setRiskClass("Medium Risk");
        mediumRiskResponse.setRiskIndex(50);
        mediumRiskResponse.setRiskFactors(new String[] { "TRANS_AIR", "VAL_MEDIUM_VALUE" });
        mediumRiskResponse.setRecommendation("Standard insurance recommended.");

        // When any risk assessment is requested, return medium risk by default
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                .thenReturn(mediumRiskResponse);
    }

    private InsuranceCalculationRequest createBaseRequest() {
        InsuranceCalculationRequest request = new InsuranceCalculationRequest();
        request.setHtsCode("8471"); // Electronics (computers)
        request.setTransportMode("air");
        request.setCustomsValue(new BigDecimal("10000"));
        request.setIsFragile(false);
        request.setIsHazardous(false);
        request.setIsRefrigerated(false);
        return request;
    }

    @Test
    @DisplayName("Basic insurance calculation")
    void testBasicInsuranceCalculation() {
        // Set up a specific risk response for this test
        RiskAssessResponse mediumRiskResponse = new RiskAssessResponse();
        mediumRiskResponse.setRiskClass("Medium Risk");
        mediumRiskResponse.setRiskIndex(50);
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class))).thenReturn(mediumRiskResponse);

        InsuranceCalculationRequest request = createBaseRequest();
        InsuranceCalculationResponse response = service.calculateInsurance(request);

        assertNotNull(response);
        assertEquals("air", response.getTransportMode());
        assertEquals("Medium Risk", response.getRiskLevel());
        assertEquals(50, response.getRiskIndex()); // Check the risk index is passed through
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
        // Very low risk assessment response
        RiskAssessResponse veryLowRiskResponse = new RiskAssessResponse();
        veryLowRiskResponse.setRiskClass("Very Low Risk");
        veryLowRiskResponse.setRiskIndex(10);

        // Low risk assessment response
        RiskAssessResponse lowRiskResponse = new RiskAssessResponse();
        lowRiskResponse.setRiskClass("Low Risk");
        lowRiskResponse.setRiskIndex(30);

        // Medium risk assessment response
        RiskAssessResponse mediumRiskResponse = new RiskAssessResponse();
        mediumRiskResponse.setRiskClass("Medium Risk");
        mediumRiskResponse.setRiskIndex(50);

        // High risk assessment response
        RiskAssessResponse highRiskResponse = new RiskAssessResponse();
        highRiskResponse.setRiskClass("High Risk");
        highRiskResponse.setRiskIndex(70);

        // Very high risk assessment response
        RiskAssessResponse veryHighRiskResponse = new RiskAssessResponse();
        veryHighRiskResponse.setRiskClass("Very High Risk");
        veryHighRiskResponse.setRiskIndex(90);

        // Set up mock for textiles (low risk)
        InsuranceCalculationRequest veryLowRiskRequest = createBaseRequest();
        veryLowRiskRequest.setHtsCode("6001"); // Very low risk item
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                .thenReturn(mediumRiskResponse); // default

        // Override with specific responses for different HTS codes
        when(riskAsessService.assessRisk(Mockito.argThat(req -> req != null && "6001".equals(req.getHtsCode()))))
                .thenReturn(veryLowRiskResponse);

        // Set up mock for textiles (low risk)
        InsuranceCalculationRequest lowRiskRequest = createBaseRequest();
        lowRiskRequest.setHtsCode("6302"); // Textiles - bed linen
        when(riskAsessService.assessRisk(Mockito.argThat(req -> req != null && "6302".equals(req.getHtsCode()))))
                .thenReturn(lowRiskResponse);

        // Medium risk already set up in default mock
        InsuranceCalculationRequest mediumRiskRequest = createBaseRequest();
        when(riskAsessService.assessRisk(Mockito.argThat(req -> req != null && "8471".equals(req.getHtsCode())
                && !req.getIsFragile() && !req.getIsHazardous())))
                .thenReturn(mediumRiskResponse);

        // Set up mock for high risk items
        InsuranceCalculationRequest highRiskRequest = createBaseRequest();
        highRiskRequest.setHtsCode("7013"); // Glassware
        highRiskRequest.setIsFragile(true);
        when(riskAsessService
                .assessRisk(
                        Mockito.argThat(req -> req != null && "7013".equals(req.getHtsCode()) && req.getIsFragile())))
                .thenReturn(highRiskResponse);

        // Set up mock for very high risk items
        InsuranceCalculationRequest veryHighRiskRequest = createBaseRequest();
        veryHighRiskRequest.setHtsCode("8514"); // Industrial equipment
        veryHighRiskRequest.setIsFragile(true);
        veryHighRiskRequest.setIsHazardous(true);
        when(riskAsessService.assessRisk(Mockito.argThat(
                req -> req != null && "8514".equals(req.getHtsCode()) && req.getIsFragile() && req.getIsHazardous())))
                .thenReturn(veryHighRiskResponse);

        // Calculate responses for each risk level
        InsuranceCalculationResponse veryLowRiskResponse2 = service.calculateInsurance(veryLowRiskRequest);
        InsuranceCalculationResponse lowRiskResponse2 = service.calculateInsurance(lowRiskRequest);
        InsuranceCalculationResponse mediumRiskResponse2 = service.calculateInsurance(mediumRiskRequest);
        InsuranceCalculationResponse highRiskResponse2 = service.calculateInsurance(highRiskRequest);
        InsuranceCalculationResponse veryHighRiskResponse2 = service.calculateInsurance(veryHighRiskRequest);

        // Verify risk levels
        assertEquals("Very Low Risk", veryLowRiskResponse2.getRiskLevel());
        assertEquals("Low Risk", lowRiskResponse2.getRiskLevel());
        assertEquals("Medium Risk", mediumRiskResponse2.getRiskLevel());
        assertEquals("High Risk", highRiskResponse2.getRiskLevel());
        assertEquals("Very High Risk", veryHighRiskResponse2.getRiskLevel());

        // Verify risk indices
        assertEquals(10, veryLowRiskResponse2.getRiskIndex());
        assertEquals(30, lowRiskResponse2.getRiskIndex());
        assertEquals(50, mediumRiskResponse2.getRiskIndex());
        assertEquals(70, highRiskResponse2.getRiskIndex());
        assertEquals(90, veryHighRiskResponse2.getRiskIndex());

        // Verify rates increase with risk
        assertThat(veryLowRiskResponse2.getInsuranceRate()).isLessThan(lowRiskResponse2.getInsuranceRate());
        assertThat(lowRiskResponse2.getInsuranceRate()).isLessThan(mediumRiskResponse2.getInsuranceRate());
        assertThat(mediumRiskResponse2.getInsuranceRate()).isLessThan(highRiskResponse2.getInsuranceRate());
        assertThat(highRiskResponse2.getInsuranceRate()).isLessThan(veryHighRiskResponse2.getInsuranceRate());

        // Verify total costs increase with risk (for same value)
        assertThat(veryLowRiskResponse2.getInsuranceCost()).isLessThan(lowRiskResponse2.getInsuranceCost());
        assertThat(lowRiskResponse2.getInsuranceCost()).isLessThan(mediumRiskResponse2.getInsuranceCost());
        assertThat(mediumRiskResponse2.getInsuranceCost()).isLessThan(highRiskResponse2.getInsuranceCost());
        assertThat(highRiskResponse2.getInsuranceCost()).isLessThan(veryHighRiskResponse2.getInsuranceCost());
    }

    @Test
    @DisplayName("Transport mode affects insurance rate")
    void testTransportModeAffectsRate() {
        // Create a standard risk assessment response
        RiskAssessResponse riskResponse = new RiskAssessResponse();
        riskResponse.setRiskClass("Medium Risk");
        riskResponse.setRiskIndex(50);

        // Set up the mock to return this response for any request
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class))).thenReturn(riskResponse);

        // Sea transport
        InsuranceCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        InsuranceCalculationResponse seaResponse = service.calculateInsurance(seaRequest);

        // Air transport (default in base request)
        InsuranceCalculationRequest airRequest = createBaseRequest();
        InsuranceCalculationResponse airResponse = service.calculateInsurance(airRequest);

        // Land transport
        InsuranceCalculationRequest landRequest = createBaseRequest();
        landRequest.setTransportMode("land");
        InsuranceCalculationResponse landResponse = service.calculateInsurance(landRequest);

        // Don't check specific rates, just make sure they're different
        assertThat(landResponse.getInsuranceCost()).isNotEqualTo(airResponse.getInsuranceCost());
        assertThat(seaResponse.getInsuranceCost()).isNotEqualTo(airResponse.getInsuranceCost());

        // Check that risk level is the same for all
        assertEquals("Medium Risk", seaResponse.getRiskLevel());
        assertEquals("Medium Risk", airResponse.getRiskLevel());
        assertEquals("Medium Risk", landResponse.getRiskLevel());

        // Check that risk index is the same for all
        assertEquals(50, seaResponse.getRiskIndex());
        assertEquals(50, airResponse.getRiskIndex());
        assertEquals(50, landResponse.getRiskIndex());
    }

    @Test
    @DisplayName("Product attributes affect risk assessment")
    void testProductAttributesAffectRisk() {
        // Base response (medium risk)
        RiskAssessResponse baseRiskResponse = new RiskAssessResponse();
        baseRiskResponse.setRiskClass("Medium Risk");
        baseRiskResponse.setRiskIndex(50);

        // Hazardous response (high risk)
        RiskAssessResponse hazardousRiskResponse = new RiskAssessResponse();
        hazardousRiskResponse.setRiskClass("High Risk");
        hazardousRiskResponse.setRiskIndex(70);

        // Fragile response (high risk)
        RiskAssessResponse fragileRiskResponse = new RiskAssessResponse();
        fragileRiskResponse.setRiskClass("High Risk");
        fragileRiskResponse.setRiskIndex(65);

        // Refrigerated response (medium-high risk)
        RiskAssessResponse refrigeratedRiskResponse = new RiskAssessResponse();
        refrigeratedRiskResponse.setRiskClass("High Risk");
        refrigeratedRiskResponse.setRiskIndex(60);

        // Set up the mocks for different product attributes
        when(riskAsessService.assessRisk(Mockito.argThat(
                req -> req != null && !req.getIsHazardous() && !req.getIsFragile() && !req.getIsRefrigerated())))
                .thenReturn(baseRiskResponse);

        when(riskAsessService.assessRisk(Mockito.argThat(
                req -> req != null && req.getIsHazardous() && !req.getIsFragile() && !req.getIsRefrigerated())))
                .thenReturn(hazardousRiskResponse);

        when(riskAsessService.assessRisk(Mockito.argThat(
                req -> req != null && !req.getIsHazardous() && req.getIsFragile() && !req.getIsRefrigerated())))
                .thenReturn(fragileRiskResponse);

        when(riskAsessService.assessRisk(Mockito.argThat(
                req -> req != null && !req.getIsHazardous() && !req.getIsFragile() && req.getIsRefrigerated())))
                .thenReturn(refrigeratedRiskResponse);

        // Base request (electronics - medium risk)
        InsuranceCalculationRequest baseRequest = createBaseRequest();
        InsuranceCalculationResponse baseResponse = service.calculateInsurance(baseRequest);
        assertEquals("Medium Risk", baseResponse.getRiskLevel());
        assertEquals(50, baseResponse.getRiskIndex());

        // Same product but marked as hazardous
        InsuranceCalculationRequest hazardousRequest = createBaseRequest();
        hazardousRequest.setIsHazardous(true);
        InsuranceCalculationResponse hazardousResponse = service.calculateInsurance(hazardousRequest);
        assertEquals("High Risk", hazardousResponse.getRiskLevel());
        assertEquals(70, hazardousResponse.getRiskIndex());

        // Same product but marked as fragile
        InsuranceCalculationRequest fragileRequest = createBaseRequest();
        fragileRequest.setIsFragile(true);
        InsuranceCalculationResponse fragileResponse = service.calculateInsurance(fragileRequest);
        assertEquals("High Risk", fragileResponse.getRiskLevel());
        assertEquals(65, fragileResponse.getRiskIndex());

        // Same product but marked as refrigerated
        InsuranceCalculationRequest refrigeratedRequest = createBaseRequest();
        refrigeratedRequest.setIsRefrigerated(true);
        InsuranceCalculationResponse refrigeratedResponse = service.calculateInsurance(refrigeratedRequest);
        assertEquals("High Risk", refrigeratedResponse.getRiskLevel());
        assertEquals(60, refrigeratedResponse.getRiskIndex());

        // Verify hazardous costs more than base
        assertThat(hazardousResponse.getInsuranceCost()).isGreaterThan(baseResponse.getInsuranceCost());
    }

    @Test
    @DisplayName("Invalid transport mode doesn't throw exception")
    void testInvalidTransportMode() {
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode("invalid");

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
        InsuranceCalculationResponse defaultResponse = service.calculateInsurance(defaultRequest);
        assertEquals("USD", defaultResponse.getCurrency());

        // Test custom currency
        InsuranceCalculationRequest euroRequest = createBaseRequest();
        euroRequest.setCurrency("EUR");
        InsuranceCalculationResponse euroResponse = service.calculateInsurance(euroRequest);
        assertEquals("EUR", euroResponse.getCurrency());
    }

    @Test
    @DisplayName("Scale and precision handling")
    void testScaleAndPrecision() {
        // Test with a value that would result in many decimal places if not scaled
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("1234.56"));
        InsuranceCalculationResponse response = service.calculateInsurance(request);

        // Verify that the response values have appropriate scale
        assertThat(response.getInsuranceCost().scale()).isLessThanOrEqualTo(2);

        // Insurance rate should be presented as a percentage with 2 decimal places
        assertEquals(2, response.getInsuranceRate().scale());
    }

    @Test
    @DisplayName("Risk assessment service integration")
    void testRiskAssessmentServiceIntegration() {
        // Create a custom risk response
        RiskAssessResponse customRiskResponse = new RiskAssessResponse();
        customRiskResponse.setRiskClass("High Risk");
        customRiskResponse.setRiskIndex(75);
        customRiskResponse.setRiskFactors(new String[] { "PROD_HAZARDOUS", "GEO_HIGH_RISK_REGION" });
        customRiskResponse.setRecommendation("Enhanced insurance recommended.");

        // Set up the mock
        InsuranceCalculationRequest customRequest = createBaseRequest();
        customRequest.setHtsCode("2844"); // Radioactive materials
        customRequest.setIsHazardous(true);
        customRequest.setImportIso3("IRN"); // High-risk country

        when(riskAsessService.assessRisk(Mockito.argThat(request -> "2844".equals(request.getHtsCode()) &&
                request.getIsHazardous() &&
                "IRN".equals(request.getImportIso3()))))
                .thenReturn(customRiskResponse);

        // Call the service
        InsuranceCalculationResponse response = service.calculateInsurance(customRequest);

        // Verify the risk information is passed through
        assertNotNull(response);
        assertEquals("High Risk", response.getRiskLevel());
        assertEquals(75, response.getRiskIndex());

        // Verify that the insurance rate is appropriate for high risk
        assertThat(response.getInsuranceRate()).isGreaterThan(new BigDecimal("0.70")); // High risk is > 0.7%
    }
}
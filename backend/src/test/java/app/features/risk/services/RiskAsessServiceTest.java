package app.features.risk.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;

public class RiskAsessServiceTest {

    @Mock
    private HtsCodeRepository htsCodeRepository;

    @Mock
    private RiskClassificationService riskClassificationService;

    @InjectMocks
    private RiskAssessService riskAsessService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Risk assessment with valid request")
    void testAssessRisk_ValidRequest() {
        // Create test HtsCode
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        // Setup request
        RiskAssessRequest request = createBaseRequest();

        // Setup mock responses
        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        // Call the service method
        RiskAssessResponse response = riskAsessService.assessRisk(request);

        // Verify response
        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
        assertNotNull(response.getRiskClass());
        assertNotNull(response.getRecommendation());
    }

    @Test
    @DisplayName("Risk assessment with no specific country HTS code")
    void testAssessRisk_NoSpecificCountryHtsCode() {
        // Create test HtsCode
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("GEN"); // Generic country code

        // Setup request
        RiskAssessRequest request = createBaseRequest();

        // Setup mock responses
        // First return empty for specific country
        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.empty());
        // Then return a generic HTS code
        when(htsCodeRepository.findByHtsCode(anyString()))
                .thenReturn(java.util.Collections.singletonList(mockHtsCode));

        // Call the service method
        RiskAssessResponse response = riskAsessService.assessRisk(request);

        // Verify response
        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
        assertNotNull(response.getRiskClass());
        assertNotNull(response.getRecommendation());
    }

    @Test
    @DisplayName("Risk assessment with invalid HTS code")
    void testAssessRisk_InvalidHtsCode() {
        // Setup request
        RiskAssessRequest request = createBaseRequest();

        // Setup mock responses to return empty for both queries
        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(htsCodeRepository.findByHtsCode(anyString()))
                .thenReturn(java.util.Collections.emptyList());

        // Verify exception is thrown
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> riskAsessService.assessRisk(request),
                "Expected assessRisk to throw IllegalArgumentException for invalid HTS code");

        assertEquals("Invalid HTS code provided", exception.getMessage());
    }

    @Test
    @DisplayName("Risk assessment with missing HTS code")
    void testAssessRisk_MissingHtsCode() {
        // Setup request with missing HTS code
        RiskAssessRequest request = createBaseRequest();
        request.setHtsCode(null);

        // Verify exception is thrown
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> riskAsessService.assessRisk(request),
                "Expected assessRisk to throw IllegalArgumentException for missing HTS code");

        assertEquals("HTS code must be provided", exception.getMessage());
    }

    @Test
    @DisplayName("Risk assessment with empty HTS code")
    void testAssessRisk_EmptyHtsCode() {
        // Setup request with empty HTS code
        RiskAssessRequest request = createBaseRequest();
        request.setHtsCode("");

        // Verify exception is thrown
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> riskAsessService.assessRisk(request),
                "Expected assessRisk to throw IllegalArgumentException for empty HTS code");

        assertEquals("HTS code must be provided", exception.getMessage());
    }

    @Test
    @DisplayName("Risk assessment response format")
    void testRiskAssessmentResponseFormat() {
        // Create test HtsCode
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        // Setup request
        RiskAssessRequest request = createBaseRequest();
        request.setIsFragile(true); // Add a risk factor

        // Setup mock responses
        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        // Call the service method
        RiskAssessResponse response = riskAsessService.assessRisk(request);

        // Verify response format
        assertNotNull(response);
        assertNotNull(response.getRiskClass());
        assertNotNull(response.getRiskFactors());
        assertNotNull(response.getRecommendation());
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with multiple risk factors")
    void testAssessRisk_MultipleRiskFactors() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setIsFragile(true);
        request.setIsRefrigerated(true);
        request.setCustomsValue(new BigDecimal("50000.00"));

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
        assertNotNull(response.getRiskFactors());
    }

    @Test
    @DisplayName("Risk assessment with hazardous material only")
    void testAssessRisk_HazardousMaterialOnly() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setIsHazardous(true);

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with refrigerated cargo only")
    void testAssessRisk_RefrigeratedCargoOnly() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setIsRefrigerated(true);

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with air transport")
    void testAssessRisk_AirTransport() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setTransportMode("air");

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with land transport")
    void testAssessRisk_LandTransport() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setTransportMode("land");

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with multimodal transport")
    void testAssessRisk_MultimodalTransport() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setTransportMode("multimodal");

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with high value cargo")
    void testAssessRisk_HighValueCargo() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("100000.00"));

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with low value cargo")
    void testAssessRisk_LowValueCargo() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("100.00"));

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment with different currencies")
    void testAssessRisk_DifferentCurrencies() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();
        request.setCurrency("EUR");

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertThat(response.getRiskIndex()).isBetween(0, 100);
    }

    @Test
    @DisplayName("Risk assessment verifies risk class based on index")
    void testAssessRisk_RiskClassFromIndex() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertNotNull(response.getRiskClass());
        int index = response.getRiskIndex();

        if (index <= 20) {
            assertEquals("Very Low Risk", response.getRiskClass());
        } else if (index <= 40) {
            assertEquals("Low Risk", response.getRiskClass());
        } else if (index <= 60) {
            assertEquals("Medium Risk", response.getRiskClass());
        } else if (index <= 80) {
            assertEquals("High Risk", response.getRiskClass());
        } else {
            assertEquals("Very High Risk", response.getRiskClass());
        }
    }

    @Test
    @DisplayName("Risk assessment includes recommendation based on risk level")
    void testAssessRisk_RecommendationBasedOnRiskLevel() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response);
        assertNotNull(response.getRecommendation());
        assertThat(response.getRecommendation().length()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Risk assessment with whitespace HTS code")
    void testAssessRisk_WhitespaceHtsCode() {
        RiskAssessRequest request = createBaseRequest();
        request.setHtsCode("   ");

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(htsCodeRepository.findByHtsCode(anyString()))
                .thenReturn(java.util.Collections.emptyList());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> riskAsessService.assessRisk(request));

        assertEquals("Invalid HTS code provided", exception.getMessage());
    }

    @Test
    @DisplayName("Risk assessment response contains all required fields")
    void testAssessRisk_ResponseContainsAllFields() {
        HtsCode mockHtsCode = new HtsCode();
        mockHtsCode.setHtsCode("8471300100");
        mockHtsCode.setBriefDescription("Laptop computers");
        mockHtsCode.setCountryCode("USA");

        RiskAssessRequest request = createBaseRequest();

        when(htsCodeRepository.findByHtsCodeAndCountryCode(anyString(), anyString()))
                .thenReturn(Optional.of(mockHtsCode));

        RiskAssessResponse response = riskAsessService.assessRisk(request);

        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getRiskIndex(), "Risk index should not be null");
        assertNotNull(response.getRiskClass(), "Risk class should not be null");
        assertNotNull(response.getRiskFactors(), "Risk factors should not be null");
        assertNotNull(response.getRecommendation(), "Recommendation should not be null");
    }

    private RiskAssessRequest createBaseRequest() {
        RiskAssessRequest request = new RiskAssessRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setHtsCode("8471300100");
        request.setCustomsValue(new BigDecimal("10000.00"));
        request.setTransportMode("sea");
        request.setIsHazardous(false);
        request.setIsFragile(false);
        request.setIsRefrigerated(false);
        request.setCurrency("USD");
        return request;
    }
}
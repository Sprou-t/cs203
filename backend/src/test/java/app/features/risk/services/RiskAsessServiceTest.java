package app.features.risk.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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
    private RiskAsessService riskAsessService;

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
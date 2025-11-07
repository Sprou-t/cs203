package app.features.insurance.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.exceptions.GlobalExceptionHandler;
import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.insurance.services.InsuranceCalculationService;
import app.utilities.constants.ApiConstants;

/**
 * Test class for InsuranceController.
 * Tests all controller endpoints with various scenarios including success
 * cases,
 * validation errors, and edge cases.
 */
public class InsuranceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private InsuranceCalculationService insuranceCalculationService;

    @InjectMocks
    private InsuranceController insuranceController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(insuranceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private InsuranceCalculationRequest createBaseRequest() {
        InsuranceCalculationRequest request = new InsuranceCalculationRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setHtsCode("8471300100");
        request.setTransportMode("sea");
        request.setCustomsValue(new BigDecimal("10000.00"));
        request.setRiskClass("Medium Risk");
        request.setCurrency("USD");
        return request;
    }

    private InsuranceCalculationResponse createMockResponse(String transportMode, String riskClass,
            BigDecimal insuranceRate, BigDecimal insuranceCost) {
        InsuranceCalculationResponse response = new InsuranceCalculationResponse();
        response.setTransportMode(transportMode);
        response.setHtsCode("8471300100");
        response.setCustomsValue(new BigDecimal("10000.00"));
        response.setRiskClass(riskClass);
        response.setInsuranceRate(insuranceRate);
        response.setInsuranceCost(insuranceCost);
        response.setInsuredValue(insuranceCost.add(new BigDecimal("1000.00"))); // 10% buffer
        response.setCurrency("USD");
        return response;
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Medium Risk")
    void testCalculateInsurance_Success_MediumRisk() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Medium Risk", new BigDecimal("0.50"), new BigDecimal("50.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportMode").value("sea"))
                .andExpect(jsonPath("$.htsCode").value("8471300100"))
                .andExpect(jsonPath("$.customsValue").value(10000.00))
                .andExpect(jsonPath("$.riskClass").value("Medium Risk"))
                .andExpect(jsonPath("$.insuranceRate").value(0.50))
                .andExpect(jsonPath("$.insuranceCost").value(50.00))
                .andExpect(jsonPath("$.insuredValue").value(1050.00))
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Very Low Risk")
    void testCalculateInsurance_Success_VeryLowRisk() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass("Very Low Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Very Low Risk", new BigDecimal("0.15"), new BigDecimal("15.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("Very Low Risk"))
                .andExpect(jsonPath("$.insuranceRate").value(0.15))
                .andExpect(jsonPath("$.insuranceCost").value(15.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Low Risk")
    void testCalculateInsurance_Success_LowRisk() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass("Low Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Low Risk", new BigDecimal("0.30"), new BigDecimal("30.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("Low Risk"))
                .andExpect(jsonPath("$.insuranceRate").value(0.30))
                .andExpect(jsonPath("$.insuranceCost").value(30.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with High Risk")
    void testCalculateInsurance_Success_HighRisk() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass("High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "High Risk", new BigDecimal("0.90"), new BigDecimal("90.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                .andExpect(jsonPath("$.insuranceRate").value(0.90))
                .andExpect(jsonPath("$.insuranceCost").value(90.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Very High Risk")
    void testCalculateInsurance_Success_VeryHighRisk() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass("Very High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Very High Risk", new BigDecimal("1.75"), new BigDecimal("175.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("Very High Risk"))
                .andExpect(jsonPath("$.insuranceRate").value(1.75))
                .andExpect(jsonPath("$.insuranceCost").value(175.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Air Transport")
    void testCalculateInsurance_Success_AirTransport() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode("air");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "air", "Medium Risk", new BigDecimal("0.45"), new BigDecimal("45.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportMode").value("air"))
                .andExpect(jsonPath("$.insuranceRate").value(0.45))
                .andExpect(jsonPath("$.insuranceCost").value(45.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Land Transport")
    void testCalculateInsurance_Success_LandTransport() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode("land");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "land", "Medium Risk", new BigDecimal("0.40"), new BigDecimal("40.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportMode").value("land"))
                .andExpect(jsonPath("$.insuranceRate").value(0.40))
                .andExpect(jsonPath("$.insuranceCost").value(40.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with High Value Cargo")
    void testCalculateInsurance_Success_HighValueCargo() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("100000.00"));

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Medium Risk", new BigDecimal("0.50"), new BigDecimal("500.00"));
        mockResponse.setCustomsValue(new BigDecimal("100000.00"));
        mockResponse.setInsuredValue(new BigDecimal("10500.00")); // 10% buffer

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customsValue").value(100000.00))
                .andExpect(jsonPath("$.insuranceCost").value(500.00))
                .andExpect(jsonPath("$.insuredValue").value(10500.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with EUR Currency")
    void testCalculateInsurance_Success_EurCurrency() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCurrency("EUR");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Medium Risk", new BigDecimal("0.50"), new BigDecimal("50.00"));
        mockResponse.setCurrency("EUR");

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Hazardous Cargo")
    void testCalculateInsurance_Success_HazardousCargo() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setRiskClass("High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "High Risk", new BigDecimal("0.90"), new BigDecimal("90.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                .andExpect(jsonPath("$.insuranceCost").value(90.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Fragile Cargo")
    void testCalculateInsurance_Success_FragileCargo() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setIsFragile(true);
        request.setRiskClass("High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "High Risk", new BigDecimal("0.90"), new BigDecimal("90.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                .andExpect(jsonPath("$.insuranceCost").value(90.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Refrigerated Cargo")
    void testCalculateInsurance_Success_RefrigeratedCargo() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setIsRefrigerated(true);
        request.setRiskClass("High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "High Risk", new BigDecimal("0.90"), new BigDecimal("90.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                .andExpect(jsonPath("$.insuranceCost").value(90.00));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Required Fields")
    void testCalculateInsurance_ValidationError_MissingFields() throws Exception {
        // Arrange - Create invalid request with missing required fields
        InsuranceCalculationRequest request = new InsuranceCalculationRequest();
        // Don't set any required fields

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Import ISO3")
    void testCalculateInsurance_ValidationError_MissingImportIso3() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setImportIso3(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Export ISO3")
    void testCalculateInsurance_ValidationError_MissingExportIso3() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setExportIso3(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing HTS Code")
    void testCalculateInsurance_ValidationError_MissingHtsCode() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setHtsCode(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Transport Mode")
    void testCalculateInsurance_ValidationError_MissingTransportMode() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Customs Value")
    void testCalculateInsurance_ValidationError_MissingCustomsValue() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Missing Risk Class")
    void testCalculateInsurance_ValidationError_MissingRiskClass() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setRiskClass(null);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Negative Customs Value")
    void testCalculateInsurance_ValidationError_NegativeCustomsValue() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(new BigDecimal("-1000.00"));

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Zero Customs Value")
    void testCalculateInsurance_ValidationError_ZeroCustomsValue() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setCustomsValue(BigDecimal.ZERO);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Empty Import ISO3")
    void testCalculateInsurance_ValidationError_EmptyImportIso3() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setImportIso3("");

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Empty Export ISO3")
    void testCalculateInsurance_ValidationError_EmptyExportIso3() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setExportIso3("");

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Empty HTS Code")
    void testCalculateInsurance_ValidationError_EmptyHtsCode() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setHtsCode("");

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Validation Error - Empty Transport Mode")
    void testCalculateInsurance_ValidationError_EmptyTransportMode() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setTransportMode("");

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with Minimal Valid Request")
    void testCalculateInsurance_Success_MinimalValidRequest() throws Exception {
        // Arrange - Request with only required fields
        InsuranceCalculationRequest request = createBaseRequest();
        // Currency is optional, will default to USD

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Medium Risk", new BigDecimal("0.50"), new BigDecimal("50.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    @DisplayName("POST /api/v1/insurance/calculate - Success with All Optional Flags Set")
    void testCalculateInsurance_Success_AllOptionalFlags() throws Exception {
        // Arrange
        InsuranceCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setIsFragile(true);
        request.setIsRefrigerated(true);
        request.setRiskClass("Very High Risk");

        InsuranceCalculationResponse mockResponse = createMockResponse(
                "sea", "Very High Risk", new BigDecimal("1.75"), new BigDecimal("175.00"));

        when(insuranceCalculationService.calculateInsurance(any(InsuranceCalculationRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH + "/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskClass").value("Very High Risk"))
                .andExpect(jsonPath("$.insuranceCost").value(175.00));
    }
}

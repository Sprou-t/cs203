package app.features.risk.controllers;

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
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.services.RiskAssessService;
import app.utilities.constants.ApiConstants;

public class RiskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RiskAssessService riskAsessService;

    @InjectMocks
    private RiskController riskController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(riskController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/risk/assess - Success")
    void testAssessRisk_Success() throws Exception {
        // Create a request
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

        // Create a mock response
        RiskAssessResponse mockResponse = new RiskAssessResponse();
        mockResponse.setRiskIndex(45);
        mockResponse.setRiskClass("Medium Risk");
        mockResponse.setRiskFactors(new String[] { "TRANS_SEA", "VAL_HIGH_VALUE" });
        mockResponse.setRecommendation("Enhanced insurance coverage with additional protection recommended.");

        // Mock the service method
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                .thenReturn(mockResponse);

        // Perform the POST request
        mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskIndex").value(45))
                .andExpect(jsonPath("$.riskClass").value("Medium Risk"))
                .andExpect(jsonPath("$.riskFactors[0]").value("TRANS_SEA"))
                .andExpect(jsonPath("$.riskFactors[1]").value("VAL_HIGH_VALUE"))
                .andExpect(jsonPath("$.recommendation")
                        .value("Enhanced insurance coverage with additional protection recommended."));
    }

    @Test
    @DisplayName("POST /api/v1/risk/assess - High Risk")
    void testAssessRisk_HighRisk() throws Exception {
        // Create a request for high risk
        RiskAssessRequest request = new RiskAssessRequest();
        request.setImportIso3("AFG"); // Afghanistan
        request.setExportIso3("SOM"); // Somalia
        request.setHtsCode("8471300100");
        request.setCustomsValue(new BigDecimal("50000.00")); // High value
        request.setTransportMode("sea");
        request.setIsHazardous(true); // Hazardous
        request.setIsFragile(true); // Fragile
        request.setIsRefrigerated(false);
        request.setCurrency("USD");

        // Create a mock response for high risk
        RiskAssessResponse mockResponse = new RiskAssessResponse();
        mockResponse.setRiskIndex(75);
        mockResponse.setRiskClass("High Risk");
        mockResponse.setRiskFactors(new String[] { "PROD_HAZARDOUS", "PROD_FRAGILE", "TRANS_SEA", "VAL_HIGH_VALUE",
                "GEO_HIGH_RISK_REGION" });
        mockResponse.setRecommendation("Comprehensive insurance coverage with maximum protection recommended.");

        // Mock the service method
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                .thenReturn(mockResponse);

        // Perform the POST request
        mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskIndex").value(75))
                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                .andExpect(jsonPath("$.riskFactors").isArray())
                .andExpect(jsonPath("$.riskFactors.length()").value(5))
                .andExpect(jsonPath("$.recommendation")
                        .value("Comprehensive insurance coverage with maximum protection recommended."));
    }

    @Test
    @DisplayName("POST /api/v1/risk/assess - Low Risk")
    void testAssessRisk_LowRisk() throws Exception {
        // Create a request for low risk
        RiskAssessRequest request = new RiskAssessRequest();
        request.setImportIso3("CAN"); // Canada
        request.setExportIso3("USA"); // USA
        request.setHtsCode("8471300100");
        request.setCustomsValue(new BigDecimal("1000.00")); // Low value
        request.setTransportMode("air"); // Air transport
        request.setIsHazardous(false);
        request.setIsFragile(false);
        request.setIsRefrigerated(false);
        request.setCurrency("USD");

        // Create a mock response for low risk
        RiskAssessResponse mockResponse = new RiskAssessResponse();
        mockResponse.setRiskIndex(20);
        mockResponse.setRiskClass("Low Risk");
        mockResponse.setRiskFactors(new String[] { "TRANS_AIR" });
        mockResponse.setRecommendation("Standard insurance coverage recommended.");

        // Mock the service method
        when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                .thenReturn(mockResponse);

        // Perform the POST request
        mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskIndex").value(20))
                .andExpect(jsonPath("$.riskClass").value("Low Risk"))
                .andExpect(jsonPath("$.riskFactors").isArray())
                .andExpect(jsonPath("$.riskFactors.length()").value(1))
                .andExpect(jsonPath("$.recommendation").value("Standard insurance coverage recommended."));
    }

    @Test
    @DisplayName("POST /api/v1/risk/assess - Validation Error - Missing Fields")
    void testAssessRisk_ValidationError_MissingFields() throws Exception {
        // Create an invalid request (missing required fields)
        RiskAssessRequest request = new RiskAssessRequest();
        // Don't set required fields

        // Perform the POST request with invalid data
        mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/risk/assess - Validation Error - Negative Value")
    void testAssessRisk_ValidationError_NegativeValue() throws Exception {
        // Create a request with negative customs value
        RiskAssessRequest request = new RiskAssessRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setHtsCode("8471300100");
        request.setCustomsValue(new BigDecimal("-1000.00")); // Negative value
        request.setTransportMode("sea");

        // Perform the POST request with invalid data
        mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
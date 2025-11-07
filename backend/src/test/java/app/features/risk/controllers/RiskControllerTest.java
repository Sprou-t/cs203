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
                mockResponse.setRiskFactors(
                                new String[] { "PROD_HAZARDOUS", "PROD_FRAGILE", "TRANS_SEA", "VAL_HIGH_VALUE",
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
                                .andExpect(jsonPath("$.recommendation")
                                                .value("Standard insurance coverage recommended."));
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

        @Test
        @DisplayName("POST /api/v1/risk/assess - Very High Risk Scenario")
        void testAssessRisk_VeryHighRisk() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("SYR");
                request.setExportIso3("YEM");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("100000.00"));
                request.setTransportMode("multimodal");
                request.setIsHazardous(true);
                request.setIsFragile(true);
                request.setIsRefrigerated(true);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(95);
                mockResponse.setRiskClass("Very High Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_HAZARDOUS", "PROD_FRAGILE", "HAND_REFRIGERATION",
                                "TRANS_MULTIMODAL", "VAL_HIGH_VALUE", "GEO_HIGH_RISK_REGION" });
                mockResponse.setRecommendation(
                                "Maximum insurance coverage essential with additional security measures; consider alternative routes");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(95))
                                .andExpect(jsonPath("$.riskClass").value("Very High Risk"))
                                .andExpect(jsonPath("$.riskFactors.length()").value(6));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Very Low Risk Scenario")
        void testAssessRisk_VeryLowRisk() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("CHE");
                request.setExportIso3("DEU");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("500.00"));
                request.setTransportMode("air");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("EUR");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(10);
                mockResponse.setRiskClass("Very Low Risk");
                mockResponse.setRiskFactors(new String[] { "TRANS_AIR" });
                mockResponse.setRecommendation("Basic insurance coverage may be sufficient");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(10))
                                .andExpect(jsonPath("$.riskClass").value("Very Low Risk"))
                                .andExpect(jsonPath("$.riskFactors.length()").value(1));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Air Transport with Fragile Cargo")
        void testAssessRisk_AirTransportFragile() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("JPN");
                request.setExportIso3("USA");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("5000.00"));
                request.setTransportMode("air");
                request.setIsHazardous(false);
                request.setIsFragile(true);
                request.setIsRefrigerated(false);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(35);
                mockResponse.setRiskClass("Low Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_FRAGILE", "TRANS_AIR" });
                mockResponse.setRecommendation(
                                "Standard insurance coverage recommended with extra packaging protection");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(35))
                                .andExpect(jsonPath("$.riskClass").value("Low Risk"))
                                .andExpect(jsonPath("$.riskFactors").isArray())
                                .andExpect(jsonPath("$.riskFactors[0]").value("PROD_FRAGILE"))
                                .andExpect(jsonPath("$.riskFactors[1]").value("TRANS_AIR"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Land Transport")
        void testAssessRisk_LandTransport() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("CAN");
                request.setExportIso3("USA");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("3000.00"));
                request.setTransportMode("land");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(25);
                mockResponse.setRiskClass("Low Risk");
                mockResponse.setRiskFactors(new String[] { "TRANS_LAND" });
                mockResponse.setRecommendation("Standard insurance coverage recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(25))
                                .andExpect(jsonPath("$.riskClass").value("Low Risk"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Multimodal Transport")
        void testAssessRisk_MultimodalTransport() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("AUS");
                request.setExportIso3("SGP");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("15000.00"));
                request.setTransportMode("multimodal");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(55);
                mockResponse.setRiskClass("Medium Risk");
                mockResponse.setRiskFactors(new String[] { "TRANS_MULTIMODAL", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation("Enhanced insurance coverage with additional protection recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(55))
                                .andExpect(jsonPath("$.riskClass").value("Medium Risk"))
                                .andExpect(jsonPath("$.riskFactors.length()").value(2));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Hazardous Material")
        void testAssessRisk_HazardousMaterial() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("MEX");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("8000.00"));
                request.setTransportMode("land");
                request.setIsHazardous(true);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(65);
                mockResponse.setRiskClass("High Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_HAZARDOUS", "TRANS_LAND", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation(
                                "Comprehensive insurance coverage with maximum protection recommended; ensure proper documentation and handling");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(65))
                                .andExpect(jsonPath("$.riskClass").value("High Risk"))
                                .andExpect(jsonPath("$.riskFactors").isArray())
                                .andExpect(jsonPath("$.recommendation").exists());
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Refrigerated Cargo")
        void testAssessRisk_RefrigeratedCargo() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("BRA");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("12000.00"));
                request.setTransportMode("sea");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(true);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(58);
                mockResponse.setRiskClass("Medium Risk");
                mockResponse.setRiskFactors(new String[] { "HAND_REFRIGERATION", "TRANS_SEA", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation(
                                "Enhanced insurance coverage recommended; use temperature-controlled transport with breach coverage");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(58))
                                .andExpect(jsonPath("$.riskClass").value("Medium Risk"))
                                .andExpect(jsonPath("$.riskFactors.length()").value(3));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Multiple Risk Factors Combined")
        void testAssessRisk_MultipleRiskFactorsCombined() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("IND");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("75000.00"));
                request.setTransportMode("sea");
                request.setIsHazardous(true);
                request.setIsFragile(true);
                request.setIsRefrigerated(true);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(82);
                mockResponse.setRiskClass("Very High Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_HAZARDOUS", "PROD_FRAGILE", "HAND_REFRIGERATION",
                                "TRANS_SEA", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation(
                                "Maximum insurance coverage essential with additional security measures");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(82))
                                .andExpect(jsonPath("$.riskClass").value("Very High Risk"))
                                .andExpect(jsonPath("$.riskFactors.length()").value(5))
                                .andExpect(jsonPath("$.recommendation").value(
                                                "Maximum insurance coverage essential with additional security measures"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Invalid Transport Mode Handled")
        void testAssessRisk_InvalidTransportMode() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("invalid");
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(40);
                mockResponse.setRiskClass("Medium Risk");
                mockResponse.setRiskFactors(new String[] { "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation("Enhanced insurance coverage with additional protection recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Validation Error - Zero Value")
        void testAssessRisk_ValidationError_ZeroValue() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471300100");
                request.setCustomsValue(BigDecimal.ZERO);
                request.setTransportMode("sea");
                request.setCurrency("USD");

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Boundary Value Low Risk")
        void testAssessRisk_BoundaryLowRisk() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("NOR");
                request.setExportIso3("SWE");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("2000.00"));
                request.setTransportMode("land");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("EUR");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(21);
                mockResponse.setRiskClass("Low Risk");
                mockResponse.setRiskFactors(new String[] { "TRANS_LAND" });
                mockResponse.setRecommendation("Standard insurance coverage recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(21))
                                .andExpect(jsonPath("$.riskClass").value("Low Risk"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Boundary Value Medium Risk")
        void testAssessRisk_BoundaryMediumRisk() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("FRA");
                request.setExportIso3("ITA");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("8000.00"));
                request.setTransportMode("sea");
                request.setIsHazardous(false);
                request.setIsFragile(true);
                request.setIsRefrigerated(false);
                request.setCurrency("EUR");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(41);
                mockResponse.setRiskClass("Medium Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_FRAGILE", "TRANS_SEA", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation("Enhanced insurance coverage with additional protection recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(41))
                                .andExpect(jsonPath("$.riskClass").value("Medium Risk"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Boundary Value High Risk")
        void testAssessRisk_BoundaryHighRisk() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("USA");
                request.setExportIso3("IRQ");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("30000.00"));
                request.setTransportMode("multimodal");
                request.setIsHazardous(false);
                request.setIsFragile(true);
                request.setIsRefrigerated(false);
                request.setCurrency("USD");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(61);
                mockResponse.setRiskClass("High Risk");
                mockResponse.setRiskFactors(new String[] { "PROD_FRAGILE", "TRANS_MULTIMODAL", "VAL_HIGH_VALUE",
                                "GEO_HIGH_RISK_REGION" });
                mockResponse.setRecommendation(
                                "Comprehensive insurance coverage with maximum protection recommended; consider specialized carriers");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(61))
                                .andExpect(jsonPath("$.riskClass").value("High Risk"));
        }

        @Test
        @DisplayName("POST /api/v1/risk/assess - Different Currency")
        void testAssessRisk_DifferentCurrency() throws Exception {
                RiskAssessRequest request = new RiskAssessRequest();
                request.setImportIso3("GBR");
                request.setExportIso3("FRA");
                request.setHtsCode("8471300100");
                request.setCustomsValue(new BigDecimal("8000.00"));
                request.setTransportMode("air");
                request.setIsHazardous(false);
                request.setIsFragile(false);
                request.setIsRefrigerated(false);
                request.setCurrency("GBP");

                RiskAssessResponse mockResponse = new RiskAssessResponse();
                mockResponse.setRiskIndex(28);
                mockResponse.setRiskClass("Low Risk");
                mockResponse.setRiskFactors(new String[] { "TRANS_AIR", "VAL_HIGH_VALUE" });
                mockResponse.setRecommendation("Standard insurance coverage recommended");

                when(riskAsessService.assessRisk(any(RiskAssessRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.RISK_CONTROLLER_BASE_PATH + "/assess")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.riskIndex").value(28))
                                .andExpect(jsonPath("$.riskClass").value("Low Risk"));
        }
}
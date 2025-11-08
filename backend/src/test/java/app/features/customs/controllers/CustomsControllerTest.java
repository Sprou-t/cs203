package app.features.customs.controllers;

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
import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.services.CustomsCalculationService;

public class CustomsControllerTest {

        private MockMvc mockMvc;

        @Mock
        private CustomsCalculationService customsCalculationService;

        @InjectMocks
        private CustomsController customsController;

        private ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        void setUp() {
                MockitoAnnotations.openMocks(this);
                mockMvc = MockMvcBuilders.standaloneSetup(customsController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Success")
        void testCalculateCustoms_Success() throws Exception {
                // Create a request
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                // Create a mock response
                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = new BigDecimal("12.50");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                // Mock the service method
                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Perform the POST request
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(34.64))
                                .andExpect(jsonPath("$.hmfPortion").value(12.50))
                                .andExpect(jsonPath("$.total").value(47.14));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Minimum MPF")
        void testCalculateCustoms_MinimumMpf() throws Exception {
                // Create a request with low customs value to trigger minimum MPF
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("1000.00"));
                request.setTransportMode("sea");

                // Create a mock response with minimum MPF
                BigDecimal mpfAmount = new BigDecimal("32.71"); // Minimum MPF
                BigDecimal hmfAmount = new BigDecimal("1.25"); // 0.125% of $1000
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                // Mock the service method
                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Perform the POST request
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(32.71))
                                .andExpect(jsonPath("$.hmfPortion").value(1.25))
                                .andExpect(jsonPath("$.total").value(33.96));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Maximum MPF")
        void testCalculateCustoms_MaximumMpf() throws Exception {
                // Create a request with high customs value to trigger maximum MPF
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("1000000.00"));
                request.setTransportMode("sea");

                // Create a mock response with maximum MPF
                BigDecimal mpfAmount = new BigDecimal("634.62"); // Maximum MPF
                BigDecimal hmfAmount = new BigDecimal("1250.00"); // 0.125% of $1,000,000
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                // Mock the service method
                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Perform the POST request
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(634.62))
                                .andExpect(jsonPath("$.hmfPortion").value(1250.00))
                                .andExpect(jsonPath("$.total").value(1884.62));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - No HMF for Air Transport")
        void testCalculateCustoms_NoHmfForAirTransport() throws Exception {
                // Create a request with air transport
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("air");

                // Create a mock response with no HMF
                BigDecimal mpfAmount = new BigDecimal("34.64"); // 0.3464% of $10,000
                BigDecimal hmfAmount = BigDecimal.ZERO; // No HMF for air transport
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                // Mock the service method
                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Perform the POST request
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(34.64))
                                .andExpect(jsonPath("$.hmfPortion").value(0))
                                .andExpect(jsonPath("$.total").value(34.64));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing Fields")
        void testCalculateCustoms_ValidationError_MissingFields() throws Exception {
                // Create an invalid request (missing required fields)
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                // Don't set required fields

                // Perform the POST request with invalid data
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Negative Value")
        void testCalculateCustoms_ValidationError_NegativeValue() throws Exception {
                // Create a request with negative customs value
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("-1000.00")); // Negative value
                request.setTransportMode("sea");

                // Perform the POST request with invalid data
                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Success with Land Transport")
        void testCalculateCustoms_LandTransport() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("MEX");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("land");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = BigDecimal.ZERO;
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(34.64))
                                .andExpect(jsonPath("$.hmfPortion").value(0))
                                .andExpect(jsonPath("$.total").value(34.64));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Success with Rail Transport")
        void testCalculateCustoms_RailTransport() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CAN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("rail");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = BigDecimal.ZERO;
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(34.64))
                                .andExpect(jsonPath("$.hmfPortion").value(0))
                                .andExpect(jsonPath("$.total").value(34.64));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Success with Multimodal Transport")
        void testCalculateCustoms_MultimodalTransport() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("multimodal");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = BigDecimal.ZERO;
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(34.64))
                                .andExpect(jsonPath("$.hmfPortion").value(0))
                                .andExpect(jsonPath("$.total").value(34.64));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Very Low Customs Value")
        void testCalculateCustoms_VeryLowValue() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("100.00"));
                request.setTransportMode("sea");

                BigDecimal mpfAmount = new BigDecimal("32.71");
                BigDecimal hmfAmount = new BigDecimal("0.13");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(32.71))
                                .andExpect(jsonPath("$.hmfPortion").value(0.13));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Very High Customs Value")
        void testCalculateCustoms_VeryHighValue() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("5000000.00"));
                request.setTransportMode("sea");

                BigDecimal mpfAmount = new BigDecimal("634.62");
                BigDecimal hmfAmount = new BigDecimal("6250.00");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").value(634.62))
                                .andExpect(jsonPath("$.hmfPortion").value(6250.00));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing ImportIso3")
        void testCalculateCustoms_ValidationError_MissingImportIso3() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing ExportIso3")
        void testCalculateCustoms_ValidationError_MissingExportIso3() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing HtsCode")
        void testCalculateCustoms_ValidationError_MissingHtsCode() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing CustomsValue")
        void testCalculateCustoms_ValidationError_MissingCustomsValue() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setTransportMode("sea");

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Missing TransportMode")
        void testCalculateCustoms_ValidationError_MissingTransportMode() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Validation Error - Zero CustomsValue")
        void testCalculateCustoms_ValidationError_ZeroCustomsValue() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(BigDecimal.ZERO);
                request.setTransportMode("sea");

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Response Completeness - All Fields Present")
        void testCalculateCustoms_ResponseCompleteness() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = new BigDecimal("12.50");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mpfPortion").exists())
                                .andExpect(jsonPath("$.hmfPortion").exists())
                                .andExpect(jsonPath("$.total").exists())
                                .andExpect(jsonPath("$.mpfPortion").isNumber())
                                .andExpect(jsonPath("$.hmfPortion").isNumber())
                                .andExpect(jsonPath("$.total").isNumber());
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Case Insensitive Transport Mode - SEA")
        void testCalculateCustoms_CaseInsensitiveTransportMode_SEA() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("SEA");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = new BigDecimal("12.50");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.hmfPortion").value(12.50));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Case Insensitive Transport Mode - AIR")
        void testCalculateCustoms_CaseInsensitiveTransportMode_AIR() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8471.30.0100");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("AIR");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = BigDecimal.ZERO;
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.hmfPortion").value(0));
        }

        @Test
        @DisplayName("POST /api/v1/customs/calculate - Different HTS Code Format")
        void testCalculateCustoms_DifferentHtsCodeFormat() throws Exception {
                CustomsCalculationRequest request = new CustomsCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setHtsCode("8517.12.00.00");
                request.setCustomsValue(new BigDecimal("10000.00"));
                request.setTransportMode("sea");

                BigDecimal mpfAmount = new BigDecimal("34.64");
                BigDecimal hmfAmount = new BigDecimal("12.50");
                CustomsCalculationResponse mockResponse = new CustomsCalculationResponse(mpfAmount, hmfAmount);
                mockResponse.setTotal(mpfAmount.add(hmfAmount));

                when(customsCalculationService.calculateCustoms(any(CustomsCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/v1/customs/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.total").value(47.14));
        }
}
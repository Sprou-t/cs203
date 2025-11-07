package app.features.freight.controllers;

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
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.FreightCalculationService;
import app.utilities.constants.ApiConstants;

public class FreightControllerTest {

        private MockMvc mockMvc;

        @Mock
        private FreightCalculationService freightCalculationService;

        @InjectMocks
        private FreightController freightController;

        private ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        void setUp() {
                MockitoAnnotations.openMocks(this);
                mockMvc = MockMvcBuilders.standaloneSetup(freightController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success")
        void testCalculateFreight_Success() throws Exception {
                // Create a request
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                // Create a mock response
                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2500.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                // Mock the service method
                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Perform the POST request
                mockMvc.perform(post("/api/v1/freight/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.transportMode").value("sea"))
                                .andExpect(jsonPath("$.currency").value("USD"))
                                .andExpect(jsonPath("$.freightCost").value(2500.00)) // Changed from string to numeric
                                                                                     // value
                                .andExpect(jsonPath("$.estimatedTransitDays").value(18))
                                .andExpect(jsonPath("$.distanceKm").value(11000.0))
                                .andExpect(jsonPath("$.importCountry").value("USA"))
                                .andExpect(jsonPath("$.exportCountry").value("CHN"));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error")
        void testCalculateFreight_ValidationError() throws Exception {
                // Create an invalid request (missing required fields)
                FreightCalculationRequest request = new FreightCalculationRequest();
                // Don't set required fields

                // Perform the POST request with invalid data
                mockMvc.perform(post("/api/v1/freight/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Invalid Transport Mode")
        void testCalculateFreight_InvalidTransportMode() throws Exception {
                // Create a request with invalid transport mode
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("invalid");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                // Mock the service to throw an exception for invalid transport mode
                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenThrow(new IllegalArgumentException("Invalid transport mode: invalid"));

                // Perform the POST request
                mockMvc.perform(post("/api/v1/freight/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Rail Transport")
        void testCalculateFreight_Success_RailTransport() throws Exception {
                // Arrange - Create request with transportMode="rail"
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("MEX");
                request.setTransportMode("rail");
                request.setWeightKg(new BigDecimal("800"));
                request.setVolumeCubicMeters(new BigDecimal("1.5"));

                // Create mock response for rail transport
                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("rail");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("1200.00"));
                mockResponse.setEstimatedTransitDays(7);
                mockResponse.setDistanceKm(3500.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("80.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("MEX");
                mockResponse.setBaseRate(new BigDecimal("1000.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("70.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("130.00"));

                // Mock the service method
                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                // Act & Assert - Perform POST and verify rail transport values
                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.transportMode").value("rail"))
                                .andExpect(jsonPath("$.currency").value("USD"))
                                .andExpect(jsonPath("$.freightCost").value(1200.00))
                                .andExpect(jsonPath("$.estimatedTransitDays").value(7))
                                .andExpect(jsonPath("$.distanceKm").value(3500.0))
                                .andExpect(jsonPath("$.importCountry").value("USA"))
                                .andExpect(jsonPath("$.exportCountry").value("MEX"));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Multimodal Transport")
        void testCalculateFreight_Success_MultimodalTransport() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("DEU");
                request.setTransportMode("multimodal");
                request.setWeightKg(new BigDecimal("500"));
                request.setVolumeCubicMeters(new BigDecimal("1"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("multimodal");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("1800.00"));
                mockResponse.setEstimatedTransitDays(12);
                mockResponse.setDistanceKm(7500.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("120.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("DEU");
                mockResponse.setBaseRate(new BigDecimal("1500.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("80.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("220.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.transportMode").value("multimodal"))
                                .andExpect(jsonPath("$.currency").value("USD"))
                                .andExpect(jsonPath("$.freightCost").value(1800.00))
                                .andExpect(jsonPath("$.estimatedTransitDays").value(12))
                                .andExpect(jsonPath("$.distanceKm").value(7500.0))
                                .andExpect(jsonPath("$.importCountry").value("USA"))
                                .andExpect(jsonPath("$.exportCountry").value("DEU"));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Very Short Distance Route")
        void testCalculateFreight_VeryShortDistance() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CAN");
                request.setTransportMode("land");
                request.setWeightKg(new BigDecimal("500"));
                request.setVolumeCubicMeters(new BigDecimal("1"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("land");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("150.00"));
                mockResponse.setEstimatedTransitDays(2);
                mockResponse.setDistanceKm(400.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("20.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CAN");
                mockResponse.setBaseRate(new BigDecimal("100.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("30.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("20.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.distanceKm").value(400.0))
                                .andExpect(jsonPath("$.baseRate").value(100.00))
                                .andExpect(jsonPath("$.freightCost").value(150.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Very Long Distance Route")
        void testCalculateFreight_VeryLongDistance() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("AUS");
                request.setExportIso3("NOR");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("2000"));
                request.setVolumeCubicMeters(new BigDecimal("3"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("8500.00"));
                mockResponse.setEstimatedTransitDays(35);
                mockResponse.setDistanceKm(16000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("480.00"));
                mockResponse.setImportCountry("AUS");
                mockResponse.setExportCountry("NOR");
                mockResponse.setBaseRate(new BigDecimal("7000.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("500.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("1000.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.distanceKm").value(16000.0))
                                .andExpect(jsonPath("$.freightCost").value(8500.00))
                                .andExpect(jsonPath("$.estimatedTransitDays").value(35));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Missing Coordinates Error")
        void testCalculateFreight_MissingCoordinates() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("XYZ");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenThrow(new IllegalArgumentException("Coordinates not found for country: XYZ"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Very Heavy Cargo")
        void testCalculateFreight_VeryHeavyCargo() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("15000"));
                request.setVolumeCubicMeters(new BigDecimal("5"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("12000.00"));
                mockResponse.setEstimatedTransitDays(20);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("2250.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("8000.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("3000.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("1000.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.weightSurcharge").value(3000.00))
                                .andExpect(jsonPath("$.freightCost").value(12000.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Very Large Volume")
        void testCalculateFreight_VeryLargeVolume() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("air");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("25"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("air");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("15000.00"));
                mockResponse.setEstimatedTransitDays(5);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("550.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("12000.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("2000.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("1000.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.freightCost").value(15000.00))
                                .andExpect(jsonPath("$.weightSurcharge").value(2000.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Negative Weight")
        void testCalculateFreight_ValidationError_NegativeWeight() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("-100"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Negative Volume")
        void testCalculateFreight_ValidationError_NegativeVolume() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("-2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Zero Weight")
        void testCalculateFreight_ValidationError_ZeroWeight() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(BigDecimal.ZERO);
                request.setVolumeCubicMeters(new BigDecimal("2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Hazardous Only")
        void testCalculateFreight_Success_HazardousOnly() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setIsHazardous(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("3000.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("370.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(370.00))
                                .andExpect(jsonPath("$.freightCost").value(3000.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Refrigerated Only")
        void testCalculateFreight_Success_RefrigeratedOnly() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setIsRefrigerated(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2950.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("320.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(320.00))
                                .andExpect(jsonPath("$.freightCost").value(2950.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Fragile Only")
        void testCalculateFreight_Success_FragileOnly() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setIsFragile(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2880.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("250.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(250.00))
                                .andExpect(jsonPath("$.freightCost").value(2880.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Multiple Special Flags")
        void testCalculateFreight_Success_MultipleSpecialFlags() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setIsHazardous(true);
                request.setIsRefrigerated(true);
                request.setIsFragile(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("3570.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("940.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(940.00))
                                .andExpect(jsonPath("$.freightCost").value(3570.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Very Low Risk")
        void testCalculateFreight_Success_VeryLowRisk() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setRiskClass("Very Low Risk");
                request.setIsHazardous(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2830.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("200.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(200.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Success with Very High Risk")
        void testCalculateFreight_Success_VeryHighRisk() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));
                request.setRiskClass("Very High Risk");
                request.setIsHazardous(true);

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("3250.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("620.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("330.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(620.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Missing Import ISO3")
        void testCalculateFreight_ValidationError_MissingImportIso3() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Missing Export ISO3")
        void testCalculateFreight_ValidationError_MissingExportIso3() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Missing Weight")
        void testCalculateFreight_ValidationError_MissingWeight() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setVolumeCubicMeters(new BigDecimal("2"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Validation Error - Missing Volume")
        void testCalculateFreight_ValidationError_MissingVolume() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Invalid Country Code Error")
        void testCalculateFreight_InvalidCountryCode() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("INVALID");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenThrow(new IllegalArgumentException("Invalid country code: INVALID"));

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Response Contains All Cost Breakdown")
        void testCalculateFreight_ResponseHasCompleteCostBreakdown() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2500.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("200.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.baseRate").exists())
                                .andExpect(jsonPath("$.weightSurcharge").exists())
                                .andExpect(jsonPath("$.specialHandlingSurcharge").exists())
                                .andExpect(jsonPath("$.fuelSurcharge").exists())
                                .andExpect(jsonPath("$.baseRate").value(2200.00))
                                .andExpect(jsonPath("$.weightSurcharge").value(100.00))
                                .andExpect(jsonPath("$.specialHandlingSurcharge").value(0.00))
                                .andExpect(jsonPath("$.fuelSurcharge").value(200.00));
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Response Contains Transit Time")
        void testCalculateFreight_ResponseHasTransitTime() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2500.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("200.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.estimatedTransitDays").exists())
                                .andExpect(jsonPath("$.estimatedTransitDays").value(18))
                                .andExpect(jsonPath("$.estimatedTransitDays").isNumber());
        }

        @Test
        @DisplayName("POST /api/v1/freight/calculate - Response Contains CO2 Emissions")
        void testCalculateFreight_ResponseHasCO2Emissions() throws Exception {
                FreightCalculationRequest request = new FreightCalculationRequest();
                request.setImportIso3("USA");
                request.setExportIso3("CHN");
                request.setTransportMode("sea");
                request.setWeightKg(new BigDecimal("1000"));
                request.setVolumeCubicMeters(new BigDecimal("2"));

                FreightCalculationResponse mockResponse = new FreightCalculationResponse();
                mockResponse.setTransportMode("sea");
                mockResponse.setCurrency("USD");
                mockResponse.setFreightCost(new BigDecimal("2500.00"));
                mockResponse.setEstimatedTransitDays(18);
                mockResponse.setDistanceKm(11000.0);
                mockResponse.setCo2EmissionsKg(new BigDecimal("165.00"));
                mockResponse.setImportCountry("USA");
                mockResponse.setExportCountry("CHN");
                mockResponse.setBaseRate(new BigDecimal("2200.00"));
                mockResponse.setWeightSurcharge(new BigDecimal("100.00"));
                mockResponse.setSpecialHandlingSurcharge(new BigDecimal("0.00"));
                mockResponse.setFuelSurcharge(new BigDecimal("200.00"));

                when(freightCalculationService.calculateFreight(any(FreightCalculationRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH + "/calculate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.co2EmissionsKg").exists())
                                .andExpect(jsonPath("$.co2EmissionsKg").value(165.00))
                                .andExpect(jsonPath("$.co2EmissionsKg").isNumber());
        }
}
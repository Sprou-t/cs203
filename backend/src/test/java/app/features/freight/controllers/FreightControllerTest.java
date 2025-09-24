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
import app.features.freight.controllers.FreightController;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.FreightCalculationService;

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
                .andExpect(jsonPath("$.freightCost").value(2500.00)) // Changed from string to numeric value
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
}
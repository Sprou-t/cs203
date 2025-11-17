package app.features.intelligence.controllers;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Arrays;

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
import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse;
import app.features.intelligence.services.CheapestRouteDiscoveryService;

public class TradeDiscoveryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CheapestRouteDiscoveryService discoveryService;

    @InjectMocks
    private TradeDiscoveryController tradeDiscoveryController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(tradeDiscoveryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private CheapestRouteDiscoveryRequest createMockRequest() {
        CheapestRouteDiscoveryRequest request = new CheapestRouteDiscoveryRequest();
        request.setImportIso3("USA");
        request.setHtsCode("8517.12.00");
        request.setCustomsValue(new BigDecimal("50000.00"));
        request.setQuantity(new BigDecimal("100"));
        request.setWeightKg(new BigDecimal("500"));
        request.setVolumeCubicMeters(new BigDecimal("10"));
        request.setIsHazardous(false);
        request.setIsRefrigerated(false);
        request.setIsFragile(false);
        request.setShippingModes(Arrays.asList("sea", "air"));
        request.setMaxEvaluations(10);
        return request;
    }

    private CheapestRouteDiscoveryResponse createMockResponse() {
        CheapestRouteDiscoveryResponse response = new CheapestRouteDiscoveryResponse();
        response.setImportIso3("USA");
        response.setHtsCode("8517.12.00");
        response.setCustomsValue(new BigDecimal("50000.00"));
        response.setQuantity(new BigDecimal("100"));
        response.setScenarios(Arrays.asList());
        response.setEvaluatedScenarios(5);
        response.setTruncated(false);
        return response;
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Success")
    void testDiscoverCheapestRoute_Success() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        CheapestRouteDiscoveryResponse mockResponse = createMockResponse();

        when(discoveryService.discover(any(CheapestRouteDiscoveryRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importIso3").value("USA"))
                .andExpect(jsonPath("$.htsCode").value("8517.12.00"))
                .andExpect(jsonPath("$.customsValue").value(50000.00))
                .andExpect(jsonPath("$.evaluatedScenarios").value(5));

        verify(discoveryService).discover(any(CheapestRouteDiscoveryRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Missing Import Country")
    void testDiscoverCheapestRoute_MissingImportCountry() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setImportIso3(null);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(discoveryService, never()).discover(any());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Missing HTS Code")
    void testDiscoverCheapestRoute_MissingHtsCode() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setHtsCode(null);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(discoveryService, never()).discover(any());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Missing Customs Value")
    void testDiscoverCheapestRoute_MissingCustomsValue() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setCustomsValue(null);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(discoveryService, never()).discover(any());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Negative Customs Value")
    void testDiscoverCheapestRoute_NegativeCustomsValue() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setCustomsValue(new BigDecimal("-100"));

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(discoveryService, never()).discover(any());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Zero Customs Value")
    void testDiscoverCheapestRoute_ZeroCustomsValue() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setCustomsValue(BigDecimal.ZERO);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(discoveryService, never()).discover(any());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - With Optional Fields")
    void testDiscoverCheapestRoute_WithOptionalFields() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setQuantity2(new BigDecimal("50"));
        request.setExcludedExportCountries(Arrays.asList("RUS", "IRN"));

        CheapestRouteDiscoveryResponse mockResponse = createMockResponse();
        when(discoveryService.discover(any(CheapestRouteDiscoveryRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(discoveryService).discover(any(CheapestRouteDiscoveryRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - Minimum Required Fields")
    void testDiscoverCheapestRoute_MinimumFields() throws Exception {
        CheapestRouteDiscoveryRequest request = new CheapestRouteDiscoveryRequest();
        request.setImportIso3("USA");
        request.setHtsCode("8517.12.00");
        request.setCustomsValue(new BigDecimal("50000.00"));

        CheapestRouteDiscoveryResponse mockResponse = createMockResponse();
        when(discoveryService.discover(any(CheapestRouteDiscoveryRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importIso3").value("USA"));

        verify(discoveryService).discover(any(CheapestRouteDiscoveryRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route/stream - SSE Endpoint")
    void testStreamCheapestRoute_Success() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();

        doNothing().when(discoveryService).discoverStream(any(CheapestRouteDiscoveryRequest.class), any());

        mockMvc.perform(post("/api/v1/discovery/cheapest-route/stream")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/v1/discovery/cheapest-route - With All Cargo Flags")
    void testDiscoverCheapestRoute_WithCargoFlags() throws Exception {
        CheapestRouteDiscoveryRequest request = createMockRequest();
        request.setIsHazardous(true);
        request.setIsRefrigerated(true);
        request.setIsFragile(true);

        CheapestRouteDiscoveryResponse mockResponse = createMockResponse();
        when(discoveryService.discover(any(CheapestRouteDiscoveryRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/discovery/cheapest-route")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(discoveryService).discover(any(CheapestRouteDiscoveryRequest.class));
    }
}

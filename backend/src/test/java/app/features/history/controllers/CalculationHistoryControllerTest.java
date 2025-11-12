package app.features.history.controllers;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.exceptions.GlobalExceptionHandler;
import app.exceptions.ResourceNotFoundException;
import app.features.history.dto.*;
import app.features.history.services.CalculationHistoryService;
import app.utilities.AuthUtils;

public class CalculationHistoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CalculationHistoryService calculationHistoryService;

    @InjectMocks
    private CalculationHistoryController calculationHistoryController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private static final String TEST_USER_ID = "user_123abc";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(calculationHistoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new org.springframework.data.web.PageableHandlerMethodArgumentResolver())
                .build();
    }

    private SaveCalculationRequest createMockSaveRequest() {
        SaveCalculationRequest.InputParamsDto inputParams = SaveCalculationRequest.InputParamsDto.builder()
                .quantity(new BigDecimal("100"))
                .goodsValue(new BigDecimal("50000.00"))
                .weightKg(500)
                .volumeCubicMeters(10)
                .isHazardous(false)
                .isRefrigerated(false)
                .isFragile(false)
                .build();

        SaveCalculationRequest.BreakdownDto breakdown = SaveCalculationRequest.BreakdownDto.builder()
                .goodsValue(new BigDecimal("50000.00"))
                .adValorem(new BigDecimal("3500.00"))
                .specificDuty(BigDecimal.ZERO)
                .otherDuties(BigDecimal.ZERO)
                .mpf(new BigDecimal("173.20"))
                .hmf(new BigDecimal("62.50"))
                .freightCost(new BigDecimal("1200.00"))
                .insuranceCost(new BigDecimal("294.75"))
                .build();

        SaveCalculationRequest.ScenarioDto scenario = SaveCalculationRequest.ScenarioDto.builder()
                .externalId("scenario-1")
                .scenarioName("China → USA (Sea)")
                .exportCountryIso3("CHN")
                .shippingMethod("sea")
                .grandTotal(new BigDecimal("55230.45"))
                .breakdown(breakdown)
                .build();

        return SaveCalculationRequest.builder()
                .calculationName("Test Calculation")
                .notes("Test notes")
                .productName("iPhone 15")
                .htsCode("8517.12.00")
                .importCountryIso3("USA")
                .inputParams(inputParams)
                .scenarios(Arrays.asList(scenario))
                .bestScenarioExternalId("scenario-1")
                .build();
    }

    private SavedCalculationResponse createMockSavedResponse() {
        CalculationInputParamsResponse inputParams = CalculationInputParamsResponse.builder()
                .quantity(new BigDecimal("100"))
                .goodsValue(new BigDecimal("50000.00"))
                .weightKg(500)
                .volumeCubicMeters(10)
                .isHazardous(false)
                .isRefrigerated(false)
                .isFragile(false)
                .build();

        CalculationBreakdownResponse breakdown = CalculationBreakdownResponse.builder()
                .goodsValue(new BigDecimal("50000.00"))
                .adValorem(new BigDecimal("3500.00"))
                .specificDuty(BigDecimal.ZERO)
                .otherDuties(BigDecimal.ZERO)
                .mpf(new BigDecimal("173.20"))
                .hmf(new BigDecimal("62.50"))
                .freightCost(new BigDecimal("1200.00"))
                .insuranceCost(new BigDecimal("294.75"))
                .totalDuties(new BigDecimal("3500.00"))
                .totalCustomsFees(new BigDecimal("235.70"))
                .build();

        CalculationScenarioResponse scenario = CalculationScenarioResponse.builder()
                .id(1L)
                .scenarioName("China → USA (Sea)")
                .exportCountryIso3("CHN")
                .shippingMethod("sea")
                .grandTotal(new BigDecimal("55230.45"))
                .isBestScenario(true)
                .breakdown(breakdown)
                .build();

        return SavedCalculationResponse.builder()
                .id(1L)
                .calculationName("Test Calculation")
                .notes("Test notes")
                .productName("iPhone 15")
                .htsCode("8517.12.00")
                .importCountryIso3("USA")
                .inputParams(inputParams)
                .scenarios(Arrays.asList(scenario))
                .bestScenarioId(1L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private CalculationSummaryResponse createMockSummary() {
        return CalculationSummaryResponse.builder()
                .id(1L)
                .calculationName("Test Calculation")
                .productName("iPhone 15")
                .htsCode("8517.12.00")
                .importCountryIso3("USA")
                .bestScenarioName("China → USA (Sea)")
                .bestScenarioTotal(new BigDecimal("55230.45"))
                .scenarioCount(1)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation Success")
    void testSaveCalculation_Success() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        SavedCalculationResponse mockResponse = createMockSavedResponse();

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.saveCalculation(any(SaveCalculationRequest.class), eq(TEST_USER_ID)))
                    .thenReturn(mockResponse);

            mockMvc.perform(post("/api/v1/calculations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("Calculation saved successfully"))
                    .andExpect(jsonPath("$.calculation.id").value(1))
                    .andExpect(jsonPath("$.calculation.calculationName").value("Test Calculation"))
                    .andExpect(jsonPath("$.calculation.htsCode").value("8517.12.00"))
                    .andExpect(jsonPath("$.calculation.importCountryIso3").value("USA"));
        }
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation Missing HTS Code")
    void testSaveCalculation_MissingHtsCode() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        request.setHtsCode(null);

        mockMvc.perform(post("/api/v1/calculations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation Missing Scenarios")
    void testSaveCalculation_MissingScenarios() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        request.setScenarios(null);

        mockMvc.perform(post("/api/v1/calculations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation Invalid Import Country")
    void testSaveCalculation_InvalidImportCountry() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        request.setImportCountryIso3("XX");

        mockMvc.perform(post("/api/v1/calculations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/calculations - Get User Calculations Success")
    void testGetUserCalculations_Success() throws Exception {
        List<CalculationSummaryResponse> mockList = Arrays.asList(
                createMockSummary(),
                createMockSummary());
        Pageable pageable = PageRequest.of(0, 20);
        Page<CalculationSummaryResponse> mockPage = new PageImpl<>(mockList, pageable, 2);

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getUserCalculations(eq(TEST_USER_ID), any(Pageable.class)))
                    .thenReturn(mockPage);

            mockMvc.perform(get("/api/v1/calculations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.totalElements").value(2));
        }
    }

    @Test
    @DisplayName("GET /api/v1/calculations - Get User Calculations Empty")
    void testGetUserCalculations_Empty() throws Exception {
        Pageable pageable = PageRequest.of(0, 20);
        Page<CalculationSummaryResponse> emptyPage = new PageImpl<>(Arrays.asList(), pageable, 0);

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getUserCalculations(eq(TEST_USER_ID), any(Pageable.class)))
                    .thenReturn(emptyPage);

            mockMvc.perform(get("/api/v1/calculations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0));
        }
    }

    @Test
    @DisplayName("GET /api/v1/calculations/{id} - Get Calculation By ID Success")
    void testGetCalculationById_Success() throws Exception {
        SavedCalculationResponse mockResponse = createMockSavedResponse();

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getCalculationById(1L, TEST_USER_ID))
                    .thenReturn(mockResponse);

            mockMvc.perform(get("/api/v1/calculations/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.calculationName").value("Test Calculation"))
                    .andExpect(jsonPath("$.scenarios").isArray())
                    .andExpect(jsonPath("$.bestScenarioId").value(1));
        }
    }

    @Test
    @DisplayName("GET /api/v1/calculations/{id} - Calculation Not Found")
    void testGetCalculationById_NotFound() throws Exception {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getCalculationById(999L, TEST_USER_ID))
                    .thenThrow(new ResourceNotFoundException("Calculation not found with ID: 999"));

            mockMvc.perform(get("/api/v1/calculations/999"))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    @DisplayName("PUT /api/v1/calculations/{id} - Update Calculation Success")
    void testUpdateCalculation_Success() throws Exception {
        UpdateCalculationRequest request = new UpdateCalculationRequest();
        request.setCalculationName("Updated Name");
        request.setNotes("Updated notes");

        SavedCalculationResponse mockResponse = createMockSavedResponse();
        mockResponse.setCalculationName("Updated Name");
        mockResponse.setNotes("Updated notes");

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.updateCalculation(eq(1L), any(UpdateCalculationRequest.class),
                    eq(TEST_USER_ID)))
                    .thenReturn(mockResponse);

            mockMvc.perform(put("/api/v1/calculations/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Calculation updated successfully"))
                    .andExpect(jsonPath("$.calculation.calculationName").value("Updated Name"))
                    .andExpect(jsonPath("$.calculation.notes").value("Updated notes"));
        }
    }

    @Test
    @DisplayName("PUT /api/v1/calculations/{id} - Update Calculation Not Found")
    void testUpdateCalculation_NotFound() throws Exception {
        UpdateCalculationRequest request = new UpdateCalculationRequest();
        request.setCalculationName("Updated Name");

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.updateCalculation(eq(999L), any(UpdateCalculationRequest.class),
                    eq(TEST_USER_ID)))
                    .thenThrow(new ResourceNotFoundException("Calculation not found with ID: 999"));

            mockMvc.perform(put("/api/v1/calculations/999")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    @DisplayName("DELETE /api/v1/calculations/{id} - Delete Calculation Success")
    void testDeleteCalculation_Success() throws Exception {
        DeleteCalculationResponse mockResponse = DeleteCalculationResponse.builder()
                .message("Calculation deleted successfully")
                .calculationId(1L)
                .deletedAt(LocalDateTime.now().toString())
                .build();

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.deleteCalculation(1L, TEST_USER_ID))
                    .thenReturn(mockResponse);

            mockMvc.perform(delete("/api/v1/calculations/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Calculation deleted successfully"))
                    .andExpect(jsonPath("$.calculationId").value(1));
        }
    }

    @Test
    @DisplayName("DELETE /api/v1/calculations/{id} - Delete Calculation Not Found")
    void testDeleteCalculation_NotFound() throws Exception {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.deleteCalculation(999L, TEST_USER_ID))
                    .thenThrow(new ResourceNotFoundException("Calculation not found with ID: 999"));

            mockMvc.perform(delete("/api/v1/calculations/999"))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    @DisplayName("GET /api/v1/calculations/stats - Get Statistics Success")
    void testGetUserStats_Success() throws Exception {
        CalculationStatsResponse mockStats = CalculationStatsResponse.builder()
                .totalCalculations(10L)
                .calculationsChangePercent(new BigDecimal("15.5"))
                .totalDutiesCalculated(new BigDecimal("125000.50"))
                .dutiesChangePercent(new BigDecimal("8.2"))
                .uniqueCountriesCount(5L)
                .countriesChangePercent(new BigDecimal("20.0"))
                .recentActivity(Arrays.asList())
                .topExportCountries(Arrays.asList())
                .shippingMethodStats(null)
                .build();

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getUserStats(TEST_USER_ID))
                    .thenReturn(mockStats);

            mockMvc.perform(get("/api/v1/calculations/stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalCalculations").value(10))
                    .andExpect(jsonPath("$.totalDutiesCalculated").value(125000.50))
                    .andExpect(jsonPath("$.uniqueCountriesCount").value(5));
        }
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation With Negative Quantity")
    void testSaveCalculation_NegativeQuantity() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        request.getInputParams().setQuantity(new BigDecimal("-1"));

        mockMvc.perform(post("/api/v1/calculations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/calculations - Save Calculation With Invalid Shipping Method")
    void testSaveCalculation_InvalidShippingMethod() throws Exception {
        SaveCalculationRequest request = createMockSaveRequest();
        request.getScenarios().get(0).setShippingMethod("rocket");

        mockMvc.perform(post("/api/v1/calculations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/calculations - Get User Calculations With Custom Pagination")
    void testGetUserCalculations_CustomPagination() throws Exception {
        // Create 5 mock items for page 1 (with size=10, total=15, this is the second page)
        List<CalculationSummaryResponse> mockList = Arrays.asList(
                createMockSummary(), createMockSummary(), createMockSummary(),
                createMockSummary(), createMockSummary());
        Pageable pageable = PageRequest.of(1, 10);
        Page<CalculationSummaryResponse> mockPage = new PageImpl<>(mockList, pageable, 15);

        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);
            when(calculationHistoryService.getUserCalculations(eq(TEST_USER_ID), any(Pageable.class)))
                    .thenReturn(mockPage);

            mockMvc.perform(get("/api/v1/calculations?page=1&size=10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").value(15))
                    .andExpect(jsonPath("$.number").value(1))
                    .andExpect(jsonPath("$.size").value(10));
        }
    }
}

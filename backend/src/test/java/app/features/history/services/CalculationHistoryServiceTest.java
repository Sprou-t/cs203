package app.features.history.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import app.exceptions.ResourceNotFoundException;
import app.features.history.dto.*;
import app.features.history.entities.*;
import app.features.history.mappers.CalculationHistoryMapper;
import app.features.history.repositories.*;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

public class CalculationHistoryServiceTest {

    @Mock
    private SavedCalculationRepository savedCalculationRepository;

    @Mock
    private CalculationScenarioRepository calculationScenarioRepository;

    @Mock
    private CalculationBreakdownRepository calculationBreakdownRepository;

    @Mock
    private CalculationInputParamsRepository calculationInputParamsRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CalculationHistoryMapper mapper;

    @InjectMocks
    private CalculationHistoryService calculationHistoryService;

    private static final String TEST_USER_ID = "user_123abc";

    private Country usaCountry;
    private Country chinaCountry;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        usaCountry = new Country();
        usaCountry.setIso3("USA");
        usaCountry.setCountry("United States");

        chinaCountry = new Country();
        chinaCountry.setIso3("CHN");
        chinaCountry.setCountry("China");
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

    private SavedCalculation createMockSavedCalculation() {
        SavedCalculation calculation = new SavedCalculation();
        calculation.setId(1L);
        calculation.setClerkUserId(TEST_USER_ID);
        calculation.setCalculationName("Test Calculation");
        calculation.setNotes("Test notes");
        calculation.setProductName("iPhone 15");
        calculation.setHtsCode("8517.12.00");
        calculation.setImportCountry(usaCountry);
        calculation.setCreatedAt(LocalDateTime.now());
        calculation.setUpdatedAt(LocalDateTime.now());

        CalculationInputParams inputParams = new CalculationInputParams();
        inputParams.setSavedCalculation(calculation);
        inputParams.setQuantity(new BigDecimal("100"));
        inputParams.setGoodsValue(new BigDecimal("50000.00"));
        inputParams.setWeightKg(500);
        inputParams.setVolumeCubicMeters(10);
        inputParams.setIsHazardous(false);
        inputParams.setIsRefrigerated(false);
        inputParams.setIsFragile(false);
        calculation.setInputParams(inputParams);

        CalculationBreakdown breakdown = new CalculationBreakdown();
        breakdown.setGoodsValue(new BigDecimal("50000.00"));
        breakdown.setAdValorem(new BigDecimal("3500.00"));
        breakdown.setSpecificDuty(BigDecimal.ZERO);
        breakdown.setOtherDuties(BigDecimal.ZERO);
        breakdown.setMpf(new BigDecimal("173.20"));
        breakdown.setHmf(new BigDecimal("62.50"));
        breakdown.setFreightCost(new BigDecimal("1200.00"));
        breakdown.setInsuranceCost(new BigDecimal("294.75"));

        CalculationScenario scenario = new CalculationScenario();
        scenario.setId(1L);
        scenario.setSavedCalculation(calculation);
        scenario.setScenarioName("China → USA (Sea)");
        scenario.setExportCountry(chinaCountry);
        scenario.setShippingMethod("sea");
        scenario.setGrandTotal(new BigDecimal("55230.45"));
        scenario.setIsBestScenario(true);
        scenario.setBreakdown(breakdown);

        calculation.setScenarios(Arrays.asList(scenario));
        calculation.setBestScenario(scenario);

        return calculation;
    }

    private SavedCalculationResponse createMockSavedCalculationResponse() {
        CalculationBreakdownResponse breakdownResponse = CalculationBreakdownResponse.builder()
                .id(1L)
                .goodsValue(new BigDecimal("50000.00"))
                .adValorem(new BigDecimal("3500.00"))
                .specificDuty(BigDecimal.ZERO)
                .otherDuties(BigDecimal.ZERO)
                .mpf(new BigDecimal("173.20"))
                .hmf(new BigDecimal("62.50"))
                .freightCost(new BigDecimal("1200.00"))
                .insuranceCost(new BigDecimal("294.75"))
                .build();

        CalculationScenarioResponse scenarioResponse = CalculationScenarioResponse.builder()
                .id(1L)
                .scenarioName("China → USA (Sea)")
                .exportCountryIso3("CHN")
                .exportCountryName("China")
                .shippingMethod("sea")
                .grandTotal(new BigDecimal("55230.45"))
                .breakdown(breakdownResponse)
                .build();

        CalculationInputParamsResponse inputParamsResponse = CalculationInputParamsResponse.builder()
                .id(1L)
                .quantity(new BigDecimal("100"))
                .goodsValue(new BigDecimal("50000.00"))
                .weightKg(500)
                .volumeCubicMeters(10)
                .isHazardous(false)
                .isRefrigerated(false)
                .isFragile(false)
                .build();

        return SavedCalculationResponse.builder()
                .id(1L)
                .calculationName("Test Calculation")
                .notes("Test notes")
                .productName("iPhone 15")
                .htsCode("8517.12.00")
                .importCountryIso3("USA")
                .importCountryName("United States")
                .scenarios(Arrays.asList(scenarioResponse))
                .bestScenarioId(1L)
                .inputParams(inputParamsResponse)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private CalculationSummaryResponse createMockCalculationSummaryResponse() {
        return CalculationSummaryResponse.builder()
                .id(1L)
                .calculationName("Test Calculation")
                .productName("iPhone 15")
                .htsCode("8517.12.00")
                .importCountryName("United States")
                .importCountryIso3("USA")
                .bestScenarioName("China → USA (Sea)")
                .bestScenarioTotal(new BigDecimal("55230.45"))
                .scenarioCount(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("saveCalculation - Success")
    void testSaveCalculation_Success() {
        SaveCalculationRequest request = createMockSaveRequest();
        SavedCalculation mockCalculation = createMockSavedCalculation();
        SavedCalculationResponse mockResponse = createMockSavedCalculationResponse();

        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usaCountry));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(chinaCountry));
        when(savedCalculationRepository.save(any(SavedCalculation.class))).thenReturn(mockCalculation);
        when(calculationInputParamsRepository.save(any(CalculationInputParams.class)))
                .thenReturn(mockCalculation.getInputParams());
        when(calculationScenarioRepository.save(any(CalculationScenario.class)))
                .thenReturn(mockCalculation.getScenarios().get(0));
        when(calculationBreakdownRepository.save(any(CalculationBreakdown.class)))
                .thenReturn(mockCalculation.getScenarios().get(0).getBreakdown());
        when(mapper.mapToInputParamsEntity(any(), any())).thenReturn(mockCalculation.getInputParams());
        when(mapper.mapToBreakdownEntity(any(), any())).thenReturn(mockCalculation.getScenarios().get(0).getBreakdown());
        when(mapper.mapToSavedCalculationResponse(any(SavedCalculation.class))).thenReturn(mockResponse);

        SavedCalculationResponse response = calculationHistoryService.saveCalculation(request, TEST_USER_ID);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Calculation", response.getCalculationName());
        assertEquals("8517.12.00", response.getHtsCode());
        assertEquals("USA", response.getImportCountryIso3());
        assertNotNull(response.getScenarios());
        assertEquals(1, response.getScenarios().size());

        verify(savedCalculationRepository, atLeastOnce()).save(any(SavedCalculation.class));
        verify(countryRepository).findByIso3("USA");
        verify(countryRepository).findByIso3("CHN");
    }

    @Test
    @DisplayName("saveCalculation - Import Country Not Found")
    void testSaveCalculation_ImportCountryNotFound() {
        SaveCalculationRequest request = createMockSaveRequest();

        when(countryRepository.findByIso3("USA")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            calculationHistoryService.saveCalculation(request, TEST_USER_ID);
        });

        verify(savedCalculationRepository, never()).save(any());
    }

    @Test
    @DisplayName("saveCalculation - Export Country Not Found")
    void testSaveCalculation_ExportCountryNotFound() {
        SaveCalculationRequest request = createMockSaveRequest();
        SavedCalculation mockCalculation = createMockSavedCalculation();

        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usaCountry));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.empty());
        when(savedCalculationRepository.save(any(SavedCalculation.class))).thenReturn(mockCalculation);
        when(calculationInputParamsRepository.save(any())).thenReturn(mockCalculation.getInputParams());
        when(mapper.mapToInputParamsEntity(any(), any())).thenReturn(mockCalculation.getInputParams());

        assertThrows(ResourceNotFoundException.class, () -> {
            calculationHistoryService.saveCalculation(request, TEST_USER_ID);
        });
    }

    @Test
    @DisplayName("getUserCalculations - Success")
    void testGetUserCalculations_Success() {
        SavedCalculation mockCalculation = createMockSavedCalculation();
        CalculationSummaryResponse mockSummary = createMockCalculationSummaryResponse();
        Page<SavedCalculation> mockPage = new PageImpl<>(Arrays.asList(mockCalculation));
        Pageable pageable = PageRequest.of(0, 20);

        when(savedCalculationRepository.findByClerkUserId(TEST_USER_ID, pageable)).thenReturn(mockPage);
        when(mapper.mapToCalculationSummaryResponse(any(SavedCalculation.class))).thenReturn(mockSummary);

        Page<CalculationSummaryResponse> result = calculationHistoryService.getUserCalculations(TEST_USER_ID,
                pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Calculation", result.getContent().get(0).getCalculationName());

        verify(savedCalculationRepository).findByClerkUserId(TEST_USER_ID, pageable);
    }

    @Test
    @DisplayName("getUserCalculations - Empty Result")
    void testGetUserCalculations_Empty() {
        Page<SavedCalculation> emptyPage = new PageImpl<>(Arrays.asList());
        Pageable pageable = PageRequest.of(0, 20);

        when(savedCalculationRepository.findByClerkUserId(TEST_USER_ID, pageable)).thenReturn(emptyPage);
        // No mapper calls needed for empty page

        Page<CalculationSummaryResponse> result = calculationHistoryService.getUserCalculations(TEST_USER_ID,
                pageable);

        assertNotNull(result);
        assertEquals(0, result.getContent().size());

        verify(savedCalculationRepository).findByClerkUserId(TEST_USER_ID, pageable);
    }

    @Test
    @DisplayName("getCalculationById - Success")
    void testGetCalculationById_Success() {
        SavedCalculation mockCalculation = createMockSavedCalculation();
        SavedCalculationResponse mockResponse = createMockSavedCalculationResponse();

        when(savedCalculationRepository.findByIdAndClerkUserId(1L, TEST_USER_ID))
                .thenReturn(Optional.of(mockCalculation));
        when(mapper.mapToSavedCalculationResponse(any(SavedCalculation.class))).thenReturn(mockResponse);

        SavedCalculationResponse response = calculationHistoryService.getCalculationById(1L, TEST_USER_ID);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Calculation", response.getCalculationName());

        verify(savedCalculationRepository).findByIdAndClerkUserId(1L, TEST_USER_ID);
    }

    @Test
    @DisplayName("getCalculationById - Not Found")
    void testGetCalculationById_NotFound() {
        when(savedCalculationRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            calculationHistoryService.getCalculationById(999L, TEST_USER_ID);
        });

        verify(savedCalculationRepository).findByIdAndClerkUserId(999L, TEST_USER_ID);
    }

    @Test
    @DisplayName("updateCalculation - Success")
    void testUpdateCalculation_Success() {
        UpdateCalculationRequest request = new UpdateCalculationRequest();
        request.setCalculationName("Updated Name");
        request.setNotes("Updated notes");

        SavedCalculation mockCalculation = createMockSavedCalculation();
        SavedCalculationResponse mockResponse = createMockSavedCalculationResponse();

        when(savedCalculationRepository.findByIdAndClerkUserId(1L, TEST_USER_ID))
                .thenReturn(Optional.of(mockCalculation));
        when(savedCalculationRepository.save(any(SavedCalculation.class))).thenReturn(mockCalculation);
        when(mapper.mapToSavedCalculationResponse(any(SavedCalculation.class))).thenReturn(mockResponse);

        SavedCalculationResponse response = calculationHistoryService.updateCalculation(1L, request, TEST_USER_ID);

        assertNotNull(response);
        verify(savedCalculationRepository).findByIdAndClerkUserId(1L, TEST_USER_ID);
        verify(savedCalculationRepository).save(any(SavedCalculation.class));
    }

    @Test
    @DisplayName("updateCalculation - Not Found")
    void testUpdateCalculation_NotFound() {
        UpdateCalculationRequest request = new UpdateCalculationRequest();
        request.setCalculationName("Updated Name");

        when(savedCalculationRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            calculationHistoryService.updateCalculation(999L, request, TEST_USER_ID);
        });

        verify(savedCalculationRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteCalculation - Success")
    void testDeleteCalculation_Success() {
        SavedCalculation mockCalculation = createMockSavedCalculation();

        when(savedCalculationRepository.findByIdAndClerkUserId(1L, TEST_USER_ID))
                .thenReturn(Optional.of(mockCalculation));
        doNothing().when(savedCalculationRepository).delete(mockCalculation);

        DeleteCalculationResponse response = calculationHistoryService.deleteCalculation(1L, TEST_USER_ID);

        assertNotNull(response);
        assertEquals(1L, response.getCalculationId());
        assertTrue(response.getMessage().contains("deleted successfully"));

        verify(savedCalculationRepository).findByIdAndClerkUserId(1L, TEST_USER_ID);
        verify(savedCalculationRepository).delete(mockCalculation);
    }

    @Test
    @DisplayName("deleteCalculation - Not Found")
    void testDeleteCalculation_NotFound() {
        when(savedCalculationRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            calculationHistoryService.deleteCalculation(999L, TEST_USER_ID);
        });

        verify(savedCalculationRepository, never()).delete(any());
    }

    @Test
    @DisplayName("getUserStats - Basic Counts")
    void testGetUserStats_BasicCounts() {
        when(savedCalculationRepository.countByClerkUserId(TEST_USER_ID)).thenReturn(10L);
        when(savedCalculationRepository.sumTotalDutiesByClerkUserId(TEST_USER_ID))
                .thenReturn(new BigDecimal("125000.50"));
        when(savedCalculationRepository.countDistinctExportCountriesByClerkUserId(TEST_USER_ID)).thenReturn(5L);
        when(savedCalculationRepository.findRecentByClerkUserId(eq(TEST_USER_ID), any()))
                .thenReturn(Arrays.asList());
        // Note: Mocking shipping method stats - actual repository method name may vary
        // when(calculationScenarioRepository.countByShippingMethod(anyString(), eq(TEST_USER_ID)))
        //         .thenReturn(0L);
        when(savedCalculationRepository.countByClerkUserIdAndCreatedAtAfter(eq(TEST_USER_ID), any()))
                .thenReturn(8L);
        when(savedCalculationRepository.sumTotalDutiesByClerkUserIdAndCreatedAtAfter(eq(TEST_USER_ID), any()))
                .thenReturn(new BigDecimal("100000"));
        when(savedCalculationRepository.countDistinctExportCountriesByClerkUserIdAndCreatedAtAfter(eq(TEST_USER_ID),
                any())).thenReturn(4L);
        when(calculationScenarioRepository.findTopExportCountriesByClerkUserId(eq(TEST_USER_ID)))
                .thenReturn(Arrays.asList());

        CalculationStatsResponse stats = calculationHistoryService.getUserStats(TEST_USER_ID);

        assertNotNull(stats);
        assertEquals(10L, stats.getTotalCalculations());
        assertEquals(new BigDecimal("125000.50"), stats.getTotalDutiesCalculated());
        assertEquals(5L, stats.getUniqueCountriesCount());

        verify(savedCalculationRepository).countByClerkUserId(TEST_USER_ID);
        verify(savedCalculationRepository).sumTotalDutiesByClerkUserId(TEST_USER_ID);
    }
}

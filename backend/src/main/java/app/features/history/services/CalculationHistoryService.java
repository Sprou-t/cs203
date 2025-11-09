package app.features.history.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.features.history.dto.*;
import app.features.history.entities.*;
import app.features.history.repositories.*;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import app.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * Service layer for managing calculation history.
 * Handles business logic for saving, retrieving, updating, and deleting
 * calculations.
 * Provides entity-to-DTO mapping and aggregation for analytics.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalculationHistoryService {

    private final SavedCalculationRepository savedCalculationRepository;
    private final CalculationScenarioRepository calculationScenarioRepository;
    private final CalculationBreakdownRepository calculationBreakdownRepository;
    private final CalculationInputParamsRepository calculationInputParamsRepository;
    private final CountryRepository countryRepository;

    /**
     * Save a new calculation to the database.
     * Creates SavedCalculation, CalculationScenarios, CalculationBreakdowns, and
     * CalculationInputParams.
     * Establishes relationships and sets the best scenario.
     *
     * @param request     The calculation data from the frontend
     * @param clerkUserId The authenticated user's Clerk ID
     * @return The saved calculation with all nested data
     * @throws ResourceNotFoundException if referenced countries are not found
     */
    @Transactional
    public SavedCalculationResponse saveCalculation(SaveCalculationRequest request, String clerkUserId) {
        // Validate and fetch import country by ISO3
        Country importCountry = countryRepository.findByIso3(request.getImportCountryIso3())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Country not found with ISO3: " + request.getImportCountryIso3()));

        // Create SavedCalculation entity
        SavedCalculation savedCalculation = SavedCalculation.builder()
                .clerkUserId(clerkUserId)
                .calculationName(request.getCalculationName())
                .notes(request.getNotes())
                .productName(request.getProductName())
                .htsCode(request.getHtsCode())
                .importCountry(importCountry)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Save the calculation first to get an ID
        savedCalculation = savedCalculationRepository.save(savedCalculation);

        // Create input parameters
        CalculationInputParams inputParams = mapToInputParamsEntity(request.getInputParams(), savedCalculation);
        inputParams = calculationInputParamsRepository.save(inputParams);
        savedCalculation.setInputParams(inputParams);

        // Create scenarios with breakdowns
        List<CalculationScenario> scenarios = new ArrayList<>();
        CalculationScenario bestScenario = null;

        for (SaveCalculationRequest.ScenarioDto scenarioDto : request.getScenarios()) {
            // Validate and fetch export country by ISO3
            Country exportCountry = countryRepository.findByIso3(scenarioDto.getExportCountryIso3())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Country not found with ISO3: " + scenarioDto.getExportCountryIso3()));

            // Create scenario
            CalculationScenario scenario = CalculationScenario.builder()
                    .savedCalculation(savedCalculation)
                    .scenarioName(scenarioDto.getScenarioName())
                    .exportCountry(exportCountry)
                    .shippingMethod(scenarioDto.getShippingMethod())
                    .grandTotal(scenarioDto.getGrandTotal())
                    .isBestScenario(scenarioDto.getExternalId().equals(request.getBestScenarioExternalId()))
                    .build();
            scenario = calculationScenarioRepository.save(scenario);

            // Create breakdown
            CalculationBreakdown breakdown = mapToBreakdownEntity(scenarioDto.getBreakdown(), scenario);
            breakdown = calculationBreakdownRepository.save(breakdown);
            scenario.setBreakdown(breakdown);

            scenarios.add(scenario);

            // Track best scenario
            if (scenario.getIsBestScenario()) {
                bestScenario = scenario;
            }
        }

        // Set relationships
        savedCalculation.setScenarios(scenarios);
        savedCalculation.setBestScenario(bestScenario);
        savedCalculation = savedCalculationRepository.save(savedCalculation);

        return mapToSavedCalculationResponse(savedCalculation);
    }

    /**
     * Get all calculations for a user with pagination.
     * Returns lightweight summaries without full breakdown details.
     *
     * @param clerkUserId The user's Clerk ID
     * @param pageable    Pagination parameters
     * @return Page of calculation summaries
     */
    public Page<CalculationSummaryResponse> getUserCalculations(String clerkUserId, Pageable pageable) {
        Page<SavedCalculation> calculations = savedCalculationRepository
                .findByClerkUserId(clerkUserId, pageable);

        List<CalculationSummaryResponse> summaries = calculations.getContent().stream()
                .map(this::mapToCalculationSummaryResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(summaries, pageable, calculations.getTotalElements());
    }

    /**
     * Get a specific calculation by ID with ownership verification.
     * Returns full details including all scenarios and breakdowns.
     *
     * @param id          The calculation ID
     * @param clerkUserId The user's Clerk ID
     * @return Full calculation details
     * @throws ResourceNotFoundException if calculation not found or access denied
     */
    public SavedCalculationResponse getCalculationById(Long id, String clerkUserId) {
        SavedCalculation calculation = savedCalculationRepository
                .findByIdAndClerkUserId(id, clerkUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Calculation not found with ID: " + id));

        return mapToSavedCalculationResponse(calculation);
    }

    /**
     * Update calculation metadata (name and notes).
     * Only updates the name and notes fields, all other data remains unchanged.
     *
     * @param id          The calculation ID
     * @param request     The updated name and notes
     * @param clerkUserId The user's Clerk ID
     * @return Updated calculation details
     * @throws ResourceNotFoundException if calculation not found or access denied
     */
    @Transactional
    public SavedCalculationResponse updateCalculation(Long id, UpdateCalculationRequest request, String clerkUserId) {
        SavedCalculation calculation = savedCalculationRepository
                .findByIdAndClerkUserId(id, clerkUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Calculation not found with ID: " + id));

        if (request.getCalculationName() != null) {
            calculation.setCalculationName(request.getCalculationName());
        }
        if (request.getNotes() != null) {
            calculation.setNotes(request.getNotes());
        }
        calculation.setUpdatedAt(LocalDateTime.now());

        calculation = savedCalculationRepository.save(calculation);
        return mapToSavedCalculationResponse(calculation);
    }

    /**
     * Delete a calculation and all associated data.
     * Cascades to scenarios, breakdowns, and input params.
     *
     * @param id          The calculation ID
     * @param clerkUserId The user's Clerk ID
     * @return Deletion confirmation message
     * @throws ResourceNotFoundException if calculation not found or access denied
     */
    @Transactional
    public DeleteCalculationResponse deleteCalculation(Long id, String clerkUserId) {
        SavedCalculation calculation = savedCalculationRepository
                .findByIdAndClerkUserId(id, clerkUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Calculation not found with ID: " + id));

        String calculationName = calculation.getCalculationName();
        Long calculationId = calculation.getId();
        savedCalculationRepository.delete(calculation);

        return DeleteCalculationResponse.builder()
                .message("Calculation '" + calculationName + "' deleted successfully")
                .calculationId(calculationId)
                .deletedAt(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Get calculation statistics and analytics for a user.
     * Aggregates data for dashboard metrics including:
     * - Total calculations count
     * - Total duties paid across all calculations
     * - Number of unique export countries used
     * - Recent calculation activity
     * - Shipping method usage breakdown
     * - Most used export countries
     * - Percentage changes compared to previous 7-day period (week-over-week)
     *
     * @param clerkUserId The user's Clerk ID
     * @return User's calculation statistics with percentage changes
     */
    public CalculationStatsResponse getUserStats(String clerkUserId) {
        // Define time periods for comparison (current = last 7 days, previous = 7 days before that)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentPeriodStart = now.minusDays(7);
        LocalDateTime previousPeriodStart = now.minusDays(14);
        LocalDateTime previousPeriodEnd = currentPeriodStart;

        long totalCalculations = savedCalculationRepository.countByClerkUserId(clerkUserId);
        BigDecimal totalDutiesPaid = savedCalculationRepository.sumTotalDutiesByClerkUserId(clerkUserId);
        if (totalDutiesPaid == null) {
            totalDutiesPaid = BigDecimal.ZERO;
        }
        long uniqueCountries = savedCalculationRepository.countDistinctExportCountriesByClerkUserId(clerkUserId);

        // ===== CURRENT PERIOD STATS (LAST 7 DAYS) =====
        long currentPeriodCalculations = savedCalculationRepository
                .countByClerkUserIdAndCreatedAtAfter(clerkUserId, currentPeriodStart);
        BigDecimal currentPeriodDuties = savedCalculationRepository
                .sumTotalDutiesByClerkUserIdAndCreatedAtAfter(clerkUserId, currentPeriodStart);
        if (currentPeriodDuties == null) {
            currentPeriodDuties = BigDecimal.ZERO;
        }
        long currentPeriodCountries = savedCalculationRepository
                .countDistinctExportCountriesByClerkUserIdAndCreatedAtAfter(clerkUserId, currentPeriodStart);

        // ===== PREVIOUS PERIOD STATS (7-14 DAYS AGO) =====
        long previousPeriodCalculations = savedCalculationRepository
                .countByClerkUserIdAndCreatedAtBetween(clerkUserId, previousPeriodStart, previousPeriodEnd);
        BigDecimal previousPeriodDuties = savedCalculationRepository
                .sumTotalDutiesByClerkUserIdAndCreatedAtBetween(clerkUserId, previousPeriodStart, previousPeriodEnd);
        if (previousPeriodDuties == null) {
            previousPeriodDuties = BigDecimal.ZERO;
        }
        long previousPeriodCountries = savedCalculationRepository
                .countDistinctExportCountriesByClerkUserIdAndCreatedAtBetween(clerkUserId, previousPeriodStart,
                        previousPeriodEnd);

        // ===== CALCULATE PERCENTAGE CHANGES =====
        BigDecimal calculationsChangePercent = calculatePercentageChange(previousPeriodCalculations,
                currentPeriodCalculations);
        BigDecimal dutiesChangePercent = calculatePercentageChange(previousPeriodDuties, currentPeriodDuties);
        BigDecimal countriesChangePercent = calculatePercentageChange(previousPeriodCountries,
                currentPeriodCountries);

        // Recent activity (last 5 calculations)
        Pageable limit5 = PageRequest.of(0, 5);
        List<SavedCalculation> recentCalculations = savedCalculationRepository
                .findRecentByClerkUserId(clerkUserId, limit5);

        // Build recent activity items from response DTO fields
        List<CalculationStatsResponse.RecentActivityItem> recentActivity = recentCalculations.stream()
                .map(calc -> {
                    String route = "";
                    BigDecimal amount = BigDecimal.ZERO;
                    if (calc.getBestScenario() != null) {
                        CalculationScenario best = calc.getBestScenario();
                        route = best.getScenarioName();
                        amount = best.getGrandTotal();
                    }

                    return CalculationStatsResponse.RecentActivityItem.builder()
                            .id(calc.getId())
                            .action("Calculated tariff for "
                                    + (calc.getProductName() != null ? calc.getProductName() : "product"))
                            .productName(calc.getProductName())
                            .route(route)
                            .amount(amount)
                            .timeAgo(formatTimeAgo(calc.getCreatedAt()))
                            .status("completed")
                            .build();
                })
                .collect(Collectors.toList());

        // Shipping method breakdown
        List<Object[]> shippingStats = calculationScenarioRepository
                .findShippingMethodStatsByClerkUserId(clerkUserId);
        Map<String, Long> shippingMethodBreakdown = new HashMap<>();
        for (Object[] row : shippingStats) {
            String method = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            shippingMethodBreakdown.put(method, count);
        }

        // Top export countries (top 5)
        List<Object[]> countryStats = calculationScenarioRepository
                .findTopExportCountriesByClerkUserId(clerkUserId);
        List<CalculationStatsResponse.CountryUsageStat> topCountries = countryStats.stream()
                .limit(5)
                .map(row -> CalculationStatsResponse.CountryUsageStat.builder()
                        .countryName((String) row[0]) // country name
                        .countryIso3((String) row[1]) // iso3
                        .usageCount(((Number) row[2]).longValue()) // count
                        .avgCost(BigDecimal.ZERO) // We don't have avg cost in the query
                        .build())
                .collect(Collectors.toList());

        return CalculationStatsResponse.builder()
                .totalCalculations(totalCalculations)
                .calculationsChangePercent(calculationsChangePercent)
                .totalDutiesCalculated(totalDutiesPaid)
                .dutiesChangePercent(dutiesChangePercent)
                .uniqueCountriesCount(uniqueCountries)
                .countriesChangePercent(countriesChangePercent)
                .recentActivity(recentActivity)
                .shippingMethodStats(shippingMethodBreakdown)
                .topExportCountries(topCountries)
                .build();
    }

    /**
     * Calculate percentage change between two periods (for long values).
     * Returns positive percentage for growth, negative for decline.
     * Returns null if previous period has no data (avoid division by zero).
     *
     * @param previousValue Value from previous period
     * @param currentValue  Value from current period
     * @return Percentage change rounded to 1 decimal place, or null if no previous
     *         data
     */
    private BigDecimal calculatePercentageChange(long previousValue, long currentValue) {
        if (previousValue == 0) {
            // If no previous data, return null (frontend can show "N/A" or hide the
            // change)
            return null;
        }

        BigDecimal previous = BigDecimal.valueOf(previousValue);
        BigDecimal current = BigDecimal.valueOf(currentValue);
        BigDecimal difference = current.subtract(previous);

        // Formula: ((current - previous) / previous) * 100
        return difference
                .divide(previous, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Calculate percentage change between two periods (for BigDecimal values).
     * Returns positive percentage for growth, negative for decline.
     * Returns null if previous period has no data (avoid division by zero).
     *
     * @param previousValue Value from previous period
     * @param currentValue  Value from current period
     * @return Percentage change rounded to 1 decimal place, or null if no previous
     *         data
     */
    private BigDecimal calculatePercentageChange(BigDecimal previousValue, BigDecimal currentValue) {
        if (previousValue == null || previousValue.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        BigDecimal difference = currentValue.subtract(previousValue);

        // Formula: ((current - previous) / previous) * 100
        return difference
                .divide(previousValue, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Helper method to format time difference in human-readable format.
     */
    private String formatTimeAgo(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(dateTime, now).toMinutes();

        if (minutes < 1)
            return "Just now";
        if (minutes < 60)
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";

        long hours = minutes / 60;
        if (hours < 24)
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";

        long days = hours / 24;
        if (days < 30)
            return days + " day" + (days > 1 ? "s" : "") + " ago";

        long months = days / 30;
        if (months < 12)
            return months + " month" + (months > 1 ? "s" : "") + " ago";

        long years = months / 12;
        return years + " year" + (years > 1 ? "s" : "") + " ago";
    }

    // ============================================
    // Mapping Helper Methods
    // ============================================

    /**
     * Map DTO to CalculationInputParams entity.
     */
    private CalculationInputParams mapToInputParamsEntity(
            SaveCalculationRequest.InputParamsDto dto,
            SavedCalculation savedCalculation) {
        return CalculationInputParams.builder()
                .savedCalculation(savedCalculation)
                .quantity(dto.getQuantity())
                .goodsValue(dto.getGoodsValue())
                .weightKg(dto.getWeightKg())
                .volumeCubicMeters(dto.getVolumeCubicMeters())
                .isHazardous(dto.getIsHazardous())
                .isRefrigerated(dto.getIsRefrigerated())
                .isFragile(dto.getIsFragile())
                .build();
    }

    /**
     * Map DTO to CalculationBreakdown entity.
     */
    private CalculationBreakdown mapToBreakdownEntity(
            SaveCalculationRequest.BreakdownDto dto,
            CalculationScenario scenario) {
        return CalculationBreakdown.builder()
                .scenario(scenario)
                .goodsValue(dto.getGoodsValue())
                .adValorem(dto.getAdValorem())
                .specificDuty(dto.getSpecificDuty())
                .otherDuties(dto.getOtherDuties())
                .mpf(dto.getMpf())
                .hmf(dto.getHmf())
                .freightCost(dto.getFreightCost())
                .insuranceCost(dto.getInsuranceCost())
                .build();
    }

    /**
     * Map SavedCalculation entity to full response DTO.
     */
    private SavedCalculationResponse mapToSavedCalculationResponse(SavedCalculation entity) {
        return SavedCalculationResponse.builder()
                .id(entity.getId())
                .calculationName(entity.getCalculationName())
                .notes(entity.getNotes())
                .productName(entity.getProductName())
                .htsCode(entity.getHtsCode())
                .importCountryIso3(entity.getImportCountry().getIso3())
                .importCountryName(entity.getImportCountry().getCountry())
                .scenarios(entity.getScenarios().stream()
                        .map(this::mapToScenarioResponse)
                        .collect(Collectors.toList()))
                .bestScenarioId(entity.getBestScenario() != null ? entity.getBestScenario().getId() : null)
                .inputParams(entity.getInputParams() != null
                        ? mapToInputParamsResponse(entity.getInputParams())
                        : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Map SavedCalculation entity to lightweight summary DTO.
     */
    private CalculationSummaryResponse mapToCalculationSummaryResponse(SavedCalculation entity) {
        String bestScenarioName = "";
        BigDecimal bestScenarioTotal = BigDecimal.ZERO;

        if (entity.getBestScenario() != null) {
            bestScenarioName = entity.getBestScenario().getScenarioName();
            bestScenarioTotal = entity.getBestScenario().getGrandTotal();
        }

        return CalculationSummaryResponse.builder()
                .id(entity.getId())
                .calculationName(entity.getCalculationName())
                .productName(entity.getProductName())
                .htsCode(entity.getHtsCode())
                .importCountryName(entity.getImportCountry().getCountry())
                .importCountryIso3(entity.getImportCountry().getIso3())
                .bestScenarioName(bestScenarioName)
                .bestScenarioTotal(bestScenarioTotal)
                .scenarioCount(entity.getScenarios() != null ? entity.getScenarios().size() : 0)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Map CalculationScenario entity to response DTO.
     */
    private CalculationScenarioResponse mapToScenarioResponse(CalculationScenario entity) {
        return CalculationScenarioResponse.builder()
                .id(entity.getId())
                .scenarioName(entity.getScenarioName())
                .exportCountryIso3(entity.getExportCountry().getIso3())
                .exportCountryName(entity.getExportCountry().getCountry())
                .shippingMethod(entity.getShippingMethod())
                .grandTotal(entity.getGrandTotal())
                .breakdown(entity.getBreakdown() != null
                        ? mapToBreakdownResponse(entity.getBreakdown())
                        : null)
                .build();
    }

    /**
     * Map CalculationBreakdown entity to response DTO.
     */
    private CalculationBreakdownResponse mapToBreakdownResponse(CalculationBreakdown entity) {
        return CalculationBreakdownResponse.builder()
                .id(entity.getId())
                .goodsValue(entity.getGoodsValue())
                .adValorem(entity.getAdValorem())
                .specificDuty(entity.getSpecificDuty())
                .otherDuties(entity.getOtherDuties())
                .mpf(entity.getMpf())
                .hmf(entity.getHmf())
                .freightCost(entity.getFreightCost())
                .insuranceCost(entity.getInsuranceCost())
                .totalDuties(entity.getTotalDuties())
                .totalCustomsFees(entity.getTotalCustomsFees())
                .build();
    }

    /**
     * Map CalculationInputParams entity to response DTO.
     */
    private CalculationInputParamsResponse mapToInputParamsResponse(CalculationInputParams entity) {
        return CalculationInputParamsResponse.builder()
                .id(entity.getId())
                .quantity(entity.getQuantity())
                .goodsValue(entity.getGoodsValue())
                .weightKg(entity.getWeightKg())
                .volumeCubicMeters(entity.getVolumeCubicMeters())
                .isHazardous(entity.getIsHazardous())
                .isRefrigerated(entity.getIsRefrigerated())
                .isFragile(entity.getIsFragile())
                .hasSpecialHandling(entity.hasSpecialHandling())
                .specialHandlingCount(entity.getSpecialHandlingCount())
                .build();
    }
}

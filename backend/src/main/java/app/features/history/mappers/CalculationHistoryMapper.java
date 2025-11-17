package app.features.history.mappers;

import app.features.history.dto.*;
import app.features.history.entities.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for converting between CalculationHistory entities and DTOs.
 * Extracted from CalculationHistoryService to follow Single Responsibility Principle.
 */
@Component
public class CalculationHistoryMapper {

    /**
     * Map DTO to CalculationInputParams entity.
     */
    public CalculationInputParams mapToInputParamsEntity(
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
    public CalculationBreakdown mapToBreakdownEntity(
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
    public SavedCalculationResponse mapToSavedCalculationResponse(SavedCalculation entity) {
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
    public CalculationSummaryResponse mapToCalculationSummaryResponse(SavedCalculation entity) {
        String bestScenarioName = "";
        java.math.BigDecimal bestScenarioTotal = java.math.BigDecimal.ZERO;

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
    public CalculationScenarioResponse mapToScenarioResponse(CalculationScenario entity) {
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
    public CalculationBreakdownResponse mapToBreakdownResponse(CalculationBreakdown entity) {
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
    public CalculationInputParamsResponse mapToInputParamsResponse(CalculationInputParams entity) {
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


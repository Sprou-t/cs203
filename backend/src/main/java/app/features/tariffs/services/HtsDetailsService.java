package app.features.tariffs.services;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import app.features.tariffs.dto.HtsDetailsRequest;
import app.features.tariffs.dto.HtsDetailsResponse;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;

@Service
public class HtsDetailsService {

    private final HtsCodeRepository htsCodeRepository;
    private final TariffMeasureRepository tariffMeasureRepository;

    private static final String USA_ISO3 = "USA";

    public HtsDetailsService(HtsCodeRepository htsCodeRepository, TariffMeasureRepository tariffMeasureRepository) {
        this.htsCodeRepository = htsCodeRepository;
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    public HtsDetailsResponse getHtsDetails(HtsDetailsRequest request) {
        // 1. Find HTS code details
        String importCountry = request.getImportCountryCode();
        Optional<HtsCode> htsCodeOpt = htsCodeRepository.findByHtsCodeAndCountryCode(
            request.getHtsCode(),
            importCountry
        );

        boolean usedFallback = false;
        if (htsCodeOpt.isEmpty() && !USA_ISO3.equalsIgnoreCase(importCountry)) {
            htsCodeOpt = htsCodeRepository.findByHtsCodeAndCountryCode(request.getHtsCode(), USA_ISO3);
            usedFallback = htsCodeOpt.isPresent();
        }

        if (htsCodeOpt.isEmpty()) {
            throw new RuntimeException("HTS code not found: " + request.getHtsCode());
        }

        HtsCode htsCode = htsCodeOpt.get();
        final boolean shouldApplyVariation = DeterministicRateAdjuster.shouldAdjust(importCountry, usedFallback);

        // 2. Find all current active tariff measures for this HTS code
        List<TariffMeasure> tariffMeasures = tariffMeasureRepository.findCurrentActiveMeasuresByHtsCodeId(
            htsCode.getId()
        );

        if (!tariffMeasures.isEmpty() && request.getExportCountryCode() != null) {
            String exportIso = request.getExportCountryCode();
            List<TariffMeasure> exporterMatches = tariffMeasures.stream()
                .filter(tm -> tm.getAgreement() != null
                        && tm.getAgreement().getExportCountry() != null
                        && exportIso.equalsIgnoreCase(tm.getAgreement().getExportCountry().getIso3()))
                .toList();
            if (!exporterMatches.isEmpty()) {
                tariffMeasures = exporterMatches;
            }
        }

        List<Integer> availableYears = tariffMeasures.stream()
            .map(TariffMeasure::getYear)
            .filter(Objects::nonNull)
            .distinct()
            .sorted(Comparator.reverseOrder())
            .collect(Collectors.toList());

        Integer selectedYear = request.getYear();
        if (selectedYear != null && !availableYears.contains(selectedYear)) {
            selectedYear = null;
        }

        if (selectedYear == null && !availableYears.isEmpty()) {
            selectedYear = availableYears.get(0);
        }

        final Integer filterYear = selectedYear;

        if (filterYear != null) {
            List<TariffMeasure> yearFiltered = tariffMeasures.stream()
                .filter(tm -> Objects.equals(tm.getYear(), filterYear))
                .collect(Collectors.toList());
            if (!yearFiltered.isEmpty()) {
                tariffMeasures = yearFiltered;
            }
        }

        // 3. Convert to rate type info and sort by creation date (latest first)
        List<HtsDetailsResponse.RateTypeInfo> rateTypeInfos = tariffMeasures.stream()
            .sorted((tm1, tm2) -> tm2.getCreatedAt().compareTo(tm1.getCreatedAt())) // Latest first
            .map(tm -> {
                var info = new HtsDetailsResponse.RateTypeInfo(
                    tm.getId(),
                    tm.getRateTypeCode(),
                    tm.getAgreement() != null ? tm.getAgreement().getAgreement() : null,
                    determineNeedsQuantity1(tm.getRateTypeCode(), htsCode.getQuantity1Code()),
                    determineNeedsQuantity2(tm.getRateTypeCode(), htsCode.getQuantity2Code()),
                    determineNeedsCustomsValue(tm.getRateTypeCode()),
                    toDouble(tm.getAdValRate()),
                    toDouble(tm.getSpecificRate()),
                    toDouble(tm.getOtherRate()),
                    tm.getCreatedAt().toString(),
                    tm.getCreatedBy(),
                    tm.getYear()
                );

                if (shouldApplyVariation) {
                    return applyDeterministicVariation(info, importCountry, request.getExportCountryCode(), request.getHtsCode());
                }
                return info;
            })
            .collect(Collectors.toList());

        return new HtsDetailsResponse(
            htsCode.getHtsCode(),
            htsCode.getBriefDescription(),
            htsCode.getQuantity1Code(),
            htsCode.getQuantity2Code(),
            rateTypeInfos,
            availableYears,
            selectedYear
        );
    }

    private boolean determineNeedsQuantity1(String rateTypeCode, String quantity1Code) {
        // Rate types that use quantity1: 1, 3, 4, 6
        boolean rateTypeRequiresQuantity1 = "1".equals(rateTypeCode) || "3".equals(rateTypeCode) ||
                                            "4".equals(rateTypeCode) || "6".equals(rateTypeCode);

        // If rate type requires quantity1, show the field even if HTS doesn't have quantity1Code defined
        // This allows users to input quantity for duty calculation
        return rateTypeRequiresQuantity1;
    }

    private boolean determineNeedsQuantity2(String rateTypeCode, String quantity2Code) {
        // Rate types that use quantity2: 2, 3, 5, 6
        boolean rateTypeRequiresQuantity2 = "2".equals(rateTypeCode) || "3".equals(rateTypeCode) ||
                                            "5".equals(rateTypeCode) || "6".equals(rateTypeCode);

        // If rate type requires quantity2, show the field even if HTS doesn't have quantity2Code defined
        // This allows users to input quantity for duty calculation
        return rateTypeRequiresQuantity2;
    }

    private boolean determineNeedsCustomsValue(String rateTypeCode) {
        // All rate types need customs value (either for duty calculation or MPF)
        // Rate types 4, 5, 6, 7 need it for duty calculation
        // Rate types 0, 1, 2, 3 need it for MPF calculation
        return true;
    }

    private HtsDetailsResponse.RateTypeInfo applyDeterministicVariation(HtsDetailsResponse.RateTypeInfo info,
                                                                        String importIso3,
                                                                        String exportIso3,
                                                                        String htsCode) {
        double multiplier = DeterministicRateAdjuster.computeMultiplier(importIso3, exportIso3, htsCode, info.getRateTypeCode());

        Double adVal = adjust(info.getAdValRate(), multiplier);
        Double specific = adjust(info.getSpecificRate(), multiplier);
        Double other = adjust(info.getOtherRate(), multiplier);

        return new HtsDetailsResponse.RateTypeInfo(
            info.getTariffMeasureId(),
            info.getRateTypeCode(),
            info.getAgreementName(),
            info.isNeedsQuantity1(),
            info.isNeedsQuantity2(),
            info.isNeedsCustomsValue(),
            adVal,
            specific,
            other,
            info.getCreatedAt(),
            info.getCreatedBy(),
            info.getYear()
        );
    }

    private Double toDouble(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.doubleValue();
    }

    private Double adjust(Double value, double multiplier) {
        if (value == null) {
            return null;
        }
        BigDecimal result = DeterministicRateAdjuster.apply(BigDecimal.valueOf(value), multiplier);
        return result.doubleValue();
    }
}

package app.features.tariffs.services;

import app.features.tariffs.dto.HtsDetailsRequest;
import app.features.tariffs.dto.HtsDetailsResponse;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HtsDetailsService {

    private final HtsCodeRepository htsCodeRepository;
    private final TariffMeasureRepository tariffMeasureRepository;

    public HtsDetailsService(HtsCodeRepository htsCodeRepository, TariffMeasureRepository tariffMeasureRepository) {
        this.htsCodeRepository = htsCodeRepository;
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    public HtsDetailsResponse getHtsDetails(HtsDetailsRequest request) {
        // 1. Find HTS code details
        Optional<HtsCode> htsCodeOpt = htsCodeRepository.findByHtsCodeAndCountryCode(
            request.getHtsCode(), 
            request.getImportCountryCode()
        );

        if (htsCodeOpt.isEmpty()) {
            throw new RuntimeException("HTS code not found: " + request.getHtsCode());
        }

        HtsCode htsCode = htsCodeOpt.get();

        // 2. Find all current active tariff measures for this HTS code and country combination
        List<TariffMeasure> tariffMeasures = tariffMeasureRepository.findCurrentActiveMeasuresByHtsCodeId(
            htsCode.getId(),
            request.getImportCountryCode(),
            request.getExportCountryCode()
        );

        // 3. Convert to rate type info and sort by creation date (latest first)
        List<HtsDetailsResponse.RateTypeInfo> rateTypeInfos = tariffMeasures.stream()
            .sorted((tm1, tm2) -> tm2.getCreatedAt().compareTo(tm1.getCreatedAt())) // Latest first
            .map(tm -> new HtsDetailsResponse.RateTypeInfo(
                tm.getId(),
                tm.getRateTypeCode(),
                tm.getAgreementType().getAgreement(),
                determineNeedsQuantity1(tm.getRateTypeCode(), htsCode.getQuantity1Code()),
                determineNeedsQuantity2(tm.getRateTypeCode(), htsCode.getQuantity2Code()),
                determineNeedsCustomsValue(tm.getRateTypeCode()),
                tm.getAdValRate() != null ? tm.getAdValRate().doubleValue() : null,
                tm.getSpecificRate() != null ? tm.getSpecificRate().doubleValue() : null,
                tm.getOtherRate() != null ? tm.getOtherRate().doubleValue() : null,
                tm.getCreatedAt().toString(),
                tm.getCreatedBy()
            ))
            .collect(Collectors.toList());

        return new HtsDetailsResponse(
            htsCode.getHtsCode(),
            htsCode.getBriefDescription(),
            htsCode.getQuantity1Code(),
            htsCode.getQuantity2Code(),
            rateTypeInfos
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
}
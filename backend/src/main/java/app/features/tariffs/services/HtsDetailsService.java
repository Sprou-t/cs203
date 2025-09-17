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

        // 2. Find all tariff measures for this HTS code and country combination
        List<TariffMeasure> tariffMeasures = tariffMeasureRepository.findByHtsCode_IdAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
            htsCode.getId(),
            request.getImportCountryCode(),
            request.getExportCountryCode()
        );

        // 3. Convert to rate type info
        List<HtsDetailsResponse.RateTypeInfo> rateTypeInfos = tariffMeasures.stream()
            .map(tm -> new HtsDetailsResponse.RateTypeInfo(
                tm.getRateTypeCode(),
                tm.getAgreement().getAgreement(),
                determineNeedsQuantity1(tm.getRateTypeCode(), htsCode.getQuantity1Code()),
                determineNeedsQuantity2(tm.getRateTypeCode(), htsCode.getQuantity2Code()),
                determineNeedsCustomsValue(tm.getRateTypeCode())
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
        if (quantity1Code == null || quantity1Code.isEmpty()) {
            return false;
        }
        
        // Rate types that use quantity1: 1, 3, 4, 6
        return "1".equals(rateTypeCode) || "3".equals(rateTypeCode) || 
               "4".equals(rateTypeCode) || "6".equals(rateTypeCode);
    }

    private boolean determineNeedsQuantity2(String rateTypeCode, String quantity2Code) {
        if (quantity2Code == null || quantity2Code.isEmpty()) {
            return false;
        }
        
        // Rate types that use quantity2: 2, 3, 5, 6
        return "2".equals(rateTypeCode) || "3".equals(rateTypeCode) || 
               "5".equals(rateTypeCode) || "6".equals(rateTypeCode);
    }

    private boolean determineNeedsCustomsValue(String rateTypeCode) {
        // All rate types need customs value (either for duty calculation or MPF)
        // Rate types 4, 5, 6, 7 need it for duty calculation
        // Rate types 0, 1, 2, 3 need it for MPF calculation
        return true;
    }
}
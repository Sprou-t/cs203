package app.features.tariffs.services;

import app.features.tariffs.entities.*;
import app.features.tariffs.repositories.*;
import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Transactional(readOnly = true)
public class TariffCalculatorService {

    // Merchandise Processing Fee (MPF) constants
    private static final BigDecimal MPF_RATE = new BigDecimal("0.003464"); // 0.3464%
    private static final BigDecimal MPF_MINIMUM = new BigDecimal("32.71");
    private static final BigDecimal MPF_MAXIMUM = new BigDecimal("634.62");
    // Manual Surcharge and Informal Entries are to be implemented later
    // private static final BigDecimal MPF_MANUAL_SURCHARGE = new BigDecimal("3.93");

    private final CountryRepository countryRepository;
    private final HtsCodeRepository htsCodeRepository;
    private final AgreementRepository agreementRepository;
    private final TariffMeasureRepository tariffMeasureRepository;

    public TariffCalculatorService(CountryRepository countryRepository,
            HtsCodeRepository htsCodeRepository,
            AgreementRepository agreementRepository,
            TariffMeasureRepository tariffMeasureRepository) {
        this.countryRepository = countryRepository;
        this.htsCodeRepository = htsCodeRepository;
        this.agreementRepository = agreementRepository;
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    public CalculateTariffResponse calculate(CalculateTariffRequest req) {
        Country importCountry = countryRepository.findByIso3(req.getImportIso3())
                .orElseThrow(() -> new IllegalArgumentException("Import country not found: " + req.getImportIso3()));
        Country exportCountry = countryRepository.findByIso3(req.getExportIso3())
                .orElseThrow(() -> new IllegalArgumentException("Export country not found: " + req.getExportIso3()));

        // Try exact match by import country's HTS. If not present, fall back to any HTS
        // with this code
        // and use the provided import country for calculation (many datasets are
        // country-agnostic for demo).
        HtsCode hts = htsCodeRepository.findByHtsCodeAndCountryCode(req.getHtsCode(), importCountry.getIso3())
                .orElseGet(() -> htsCodeRepository.findByHtsCode(req.getHtsCode()).stream().findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("HTS not found for " + req.getHtsCode()
                                + " in import country " + importCountry.getIso3())));

        Agreement agreement = null;
        if (req.getAgreementName() != null && !req.getAgreementName().isBlank()) {
            agreement = agreementRepository
                    .findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(req.getAgreementName(),
                            importCountry.getIso3(), exportCountry.getIso3())
                    .orElse(null);
        }
        if (agreement == null) {
            var candidates = agreementRepository
                    .findByImportCountry_Iso3AndExportCountry_Iso3(importCountry.getIso3(), exportCountry.getIso3());
            if (candidates.isEmpty()) {
                throw new IllegalArgumentException("No agreement found between " + req.getExportIso3() + " and "
                        + req.getImportIso3());
            }
            agreement = candidates.getFirst();
        }

        var measures = tariffMeasureRepository
                .findByHtsCode_HtsCodeAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
                        req.getHtsCode(), importCountry.getIso3(), exportCountry.getIso3());
        if (measures.isEmpty()) {
            // fallback: any measure by code
            measures = tariffMeasureRepository.findByHtsCode_HtsCode(req.getHtsCode());
        }

        if (measures.isEmpty()) {
            throw new IllegalArgumentException("No tariff measure found for HTS=" + req.getHtsCode()
                    + " between " + req.getExportIso3() + " -> " + req.getImportIso3());
        }

        TariffMeasure measure = measures.stream()
                .filter(m -> req.getRateTypeCode() == null || req.getRateTypeCode().equals(m.getRateTypeCode()))
                .findFirst()
                .orElse(measures.getFirst());

        BigDecimal adValPortion = BigDecimal.ZERO.setScale(2);
        BigDecimal specificPortion = BigDecimal.ZERO.setScale(2);
        BigDecimal otherPortion = BigDecimal.ZERO.setScale(2);

        String rtc = measure.getRateTypeCode() != null ? measure.getRateTypeCode().trim() : "";

        // Q1 comes from request.quantity (backward compatible). Q2 is optional.
        BigDecimal q1 = req.getQuantity();
        BigDecimal q2 = req.getQuantity2();

        switch (rtc) {
            case "0":
                // Duty free
                break;
            case "1":
                // Specific * Q1
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q1);
                break;
            case "2":
                // Specific * Q2
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q2);
                break;
            case "3":
                // (Specific * Q1) + (Other * Q2)
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q1);
                otherPortion = multiplyDefaultZero(measure.getOtherRate(), q2);
                break;
            case "4":
                // (Specific * Q1) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q1);
                adValPortion = percentage(req.getCustomsValue(), measure.getAdValRate());
                break;
            case "5":
                // (Specific * Q2) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q2);
                adValPortion = percentage(req.getCustomsValue(), measure.getAdValRate());
                break;
            case "6":
                // (Specific * Q1) + (Other * Q2) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q1);
                otherPortion = multiplyDefaultZero(measure.getOtherRate(), q2);
                adValPortion = percentage(req.getCustomsValue(), measure.getAdValRate());
                break;
            case "7":
                // Ad Valorem * Value
                adValPortion = percentage(req.getCustomsValue(), measure.getAdValRate());
                break;
            default:
                // Fallback to legacy behavior: ad valorem + specific * Q1
                adValPortion = percentage(req.getCustomsValue(), measure.getAdValRate());
                specificPortion = multiplyDefaultZero(measure.getSpecificRate(), q1);
                break;
        }

        BigDecimal total = adValPortion.add(specificPortion).add(otherPortion).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mpfPortion = calculateMPF(req.getCustomsValue());
        total = total.add(mpfPortion).setScale(2, RoundingMode.HALF_UP);

        return new CalculateTariffResponse(
                hts.getHtsCode(), agreement.getAgreement(), measure.getRateTypeCode(),
                req.getCustomsValue(), req.getQuantity(), adValPortion, specificPortion, otherPortion, mpfPortion, total);
    }

    /**
     * Calculate Merchandise Processing Fee (MPF) based on customs value.
     * MPF is 0.3464% of customs value, with minimum of $32.71 and maximum of $634.62.
     * 
     * Note: Manual surcharge ($3.93) for manual processing and special handling for
     * informal entries to be implemented later.
     */
    protected BigDecimal calculateMPF(BigDecimal customsValue) {
        BigDecimal mpf = customsValue.multiply(MPF_RATE).setScale(2, RoundingMode.HALF_UP);
        
        if (mpf.compareTo(MPF_MINIMUM) < 0) {
            return MPF_MINIMUM;
        } else if (mpf.compareTo(MPF_MAXIMUM) > 0) {
            return MPF_MAXIMUM;
        } 
        
        return mpf;
    }

    private static BigDecimal percentage(BigDecimal base, BigDecimal rate) {
        if (rate == null)
            return BigDecimal.ZERO;
        return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal multiplyDefaultZero(BigDecimal a, BigDecimal b) {
        if (a == null || b == null)
            return BigDecimal.ZERO;
        return a.multiply(b).setScale(2, RoundingMode.HALF_UP);
    }
}

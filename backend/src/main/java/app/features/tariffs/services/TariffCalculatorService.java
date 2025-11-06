package app.features.tariffs.services;

import app.features.tariffs.entities.*;
import app.features.tariffs.repositories.*;
import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class TariffCalculatorService {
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
        String requestedImportIso = importCountry.getIso3();
        String effectiveImportIso = hts.getCountryCode();
        boolean usedFallback = !requestedImportIso.equalsIgnoreCase(effectiveImportIso);
        if (!usedFallback && requestedImportIso.equalsIgnoreCase(exportCountry.getIso3())) {
            throw new IllegalArgumentException("Import and export country cannot be the same");
        }

        Integer requestedYear = req.getYear();

        // TODO: Update queries to work with new schema - for now use simplified approach
        var measures = tariffMeasureRepository.findByHtsCode_HtsCode(req.getHtsCode()).stream()
                .filter(m -> m.getAgreement() != null
                        && m.getAgreement().getImportCountry() != null
                        && effectiveImportIso.equalsIgnoreCase(m.getAgreement().getImportCountry().getIso3()))
                .filter(m -> req.getAgreementName() == null || req.getAgreementName().isBlank()
                        || req.getAgreementName().trim().equalsIgnoreCase(m.getAgreement().getAgreement()))
                .toList();

        if (!measures.isEmpty()) {
            var exporterIso = exportCountry.getIso3();
            var exporterMatches = measures.stream()
                    .filter(m -> m.getAgreement().getExportCountry() != null
                            && exporterIso.equalsIgnoreCase(m.getAgreement().getExportCountry().getIso3()))
                    .toList();
            if (!exporterMatches.isEmpty()) {
                measures = exporterMatches;
            }

            if (requestedYear != null) {
                var yearMatches = measures.stream()
                        .filter(m -> Objects.equals(m.getYear(), requestedYear))
                        .toList();
                if (!yearMatches.isEmpty()) {
                    measures = yearMatches;
                }
            }
        }
        if (measures.isEmpty()) {
            // Try fallback: any measure with this HTS code
            measures = tariffMeasureRepository.findByHtsCode_HtsCode(req.getHtsCode());

            var exporterIso = exportCountry.getIso3();
            var exporterMatches = measures.stream()
                    .filter(m -> m.getAgreement() != null
                            && m.getAgreement().getExportCountry() != null
                            && exporterIso.equalsIgnoreCase(m.getAgreement().getExportCountry().getIso3()))
                    .toList();
            if (!exporterMatches.isEmpty()) {
                measures = exporterMatches;
            }

            if (requestedYear != null) {
                var yearMatches = measures.stream()
                        .filter(m -> Objects.equals(m.getYear(), requestedYear))
                        .toList();
                if (!yearMatches.isEmpty()) {
                    measures = yearMatches;
                }
            }
            
            if (measures.isEmpty()) {
                return new CalculateTariffResponse(
                        hts.getHtsCode(),
                        "No applicable tariff",
                        null,
                        req.getCustomsValue(),
                        req.getQuantity(),
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            }
        }

        TariffMeasure measure = measures.stream()
                .filter(m -> req.getRateTypeCode() == null || req.getRateTypeCode().equals(m.getRateTypeCode()))
                .findFirst()
                .orElse(measures.get(0));

        Agreement agreement = measure.getAgreement();

        double multiplier = 1.0;
        if (DeterministicRateAdjuster.shouldAdjust(requestedImportIso, usedFallback)) {
            multiplier = DeterministicRateAdjuster.computeMultiplier(
                    requestedImportIso,
                    exportCountry.getIso3(),
                    req.getHtsCode(),
                    measure.getRateTypeCode());
        }

        BigDecimal adValRate = DeterministicRateAdjuster.apply(measure.getAdValRate(), multiplier);
        BigDecimal specificRate = DeterministicRateAdjuster.apply(measure.getSpecificRate(), multiplier);
        BigDecimal otherRate = DeterministicRateAdjuster.apply(measure.getOtherRate(), multiplier);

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
                specificPortion = multiplyDefaultZero(specificRate, q1);
                break;
            case "2":
                // Specific * Q2
                specificPortion = multiplyDefaultZero(specificRate, q2);
                break;
            case "3":
                // (Specific * Q1) + (Other * Q2)
                specificPortion = multiplyDefaultZero(specificRate, q1);
                otherPortion = multiplyDefaultZero(otherRate, q2);
                break;
            case "4":
                // (Specific * Q1) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(specificRate, q1);
                adValPortion = percentage(req.getCustomsValue(), adValRate);
                break;
            case "5":
                // (Specific * Q2) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(specificRate, q2);
                adValPortion = percentage(req.getCustomsValue(), adValRate);
                break;
            case "6":
                // (Specific * Q1) + (Other * Q2) + (Ad Valorem * Value)
                specificPortion = multiplyDefaultZero(specificRate, q1);
                otherPortion = multiplyDefaultZero(otherRate, q2);
                adValPortion = percentage(req.getCustomsValue(), adValRate);
                break;
            case "7":
                // Ad Valorem * Value
                adValPortion = percentage(req.getCustomsValue(), adValRate);
                break;
            default:
                // Fallback to legacy behavior: ad valorem + specific * Q1
                adValPortion = percentage(req.getCustomsValue(), adValRate);
                specificPortion = multiplyDefaultZero(specificRate, q1);
                break;
        }

        BigDecimal total = adValPortion.add(specificPortion).add(otherPortion).setScale(2, RoundingMode.HALF_UP);

        return new CalculateTariffResponse(
                hts.getHtsCode(),
                agreement.getAgreement(),
                measure.getRateTypeCode(),
                req.getCustomsValue(), req.getQuantity(), adValPortion, specificPortion, otherPortion, total);
    }

    private static BigDecimal percentage(BigDecimal base, BigDecimal rate) {
        if (rate == null)
            return BigDecimal.ZERO;
        return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal multiplyDefaultZero(BigDecimal rate, BigDecimal quantity) {
        if (rate == null || quantity == null)
            return BigDecimal.ZERO;
        return rate.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }
}

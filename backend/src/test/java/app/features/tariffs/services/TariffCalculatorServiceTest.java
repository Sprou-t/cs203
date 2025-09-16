package app.features.tariffs.services;

import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.entities.*;
import app.features.tariffs.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class TariffCalculatorServiceTest {

    private CountryRepository countryRepository;
    private HtsCodeRepository htsCodeRepository;
    private AgreementRepository agreementRepository;
    private TariffMeasureRepository tariffMeasureRepository;

    private TariffCalculatorService service;

    private Country importCountry;
    private Country exportCountry;
    private HtsCode htsCode;
    private Agreement defaultAgreement;

    @BeforeEach
    void setUp() {
        countryRepository = Mockito.mock(CountryRepository.class);
        htsCodeRepository = Mockito.mock(HtsCodeRepository.class);
        agreementRepository = Mockito.mock(AgreementRepository.class);
        tariffMeasureRepository = Mockito.mock(TariffMeasureRepository.class);

        service = new TariffCalculatorService(countryRepository, htsCodeRepository, agreementRepository,
                tariffMeasureRepository);

        importCountry = Country.builder().id(1L).iso3("USA").name("United States").build();
        exportCountry = Country.builder().id(2L).iso3("AFG").name("Afghanistan").build();
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(importCountry));
        when(countryRepository.findByIso3("AFG")).thenReturn(Optional.of(exportCountry));

        htsCode = HtsCode.builder()
                .id(10L)
                .htsCode("1013000")
                .countryCode("USA")
                .briefDescription("Test HTS")
                .quantity1Code("Q1")
                .quantity2Code("Q2")
                .build();
        when(htsCodeRepository.findByHtsCodeAndCountryCode("1013000", "USA")).thenReturn(Optional.of(htsCode));
        when(htsCodeRepository.findByHtsCode("1013000")).thenReturn(List.of(htsCode));

        defaultAgreement = Agreement.builder()
                .id(100L)
                .agreement("MFN")
                .importCountry(importCountry)
                .exportCountry(exportCountry)
                .build();
        when(agreementRepository.findByImportCountry_Iso3AndExportCountry_Iso3("USA", "AFG"))
                .thenReturn(List.of(defaultAgreement));
        when(agreementRepository.findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(anyString(), anyString(),
                anyString()))
                .thenReturn(Optional.empty());
    }

    private CalculateTariffRequest baseRequest() {
        CalculateTariffRequest req = new CalculateTariffRequest();
        req.setImportIso3("USA");
        req.setExportIso3("AFG");
        req.setHtsCode("1013000");
        req.setCustomsValue(new BigDecimal("50000"));
        req.setQuantity(new BigDecimal("100"));
        return req;
    }

    private TariffMeasure measure(String rateTypeCode, String adVal, String specific, String other) {
        return TariffMeasure.builder()
                .id(200L)
                .htsCode(htsCode)
                .agreement(defaultAgreement)
                .rateTypeCode(rateTypeCode)
                .adValRate(adVal != null ? new BigDecimal(adVal) : null)
                .specificRate(specific != null ? new BigDecimal(specific) : null)
                .otherRate(other != null ? new BigDecimal(other) : null)
                .build();
    }

    private void stubMeasures(List<TariffMeasure> measures) {
        when(tariffMeasureRepository
                .findByHtsCode_HtsCodeAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
                        eq("1013000"), eq("USA"), eq("AFG")))
                .thenReturn(measures);
        when(tariffMeasureRepository.findByHtsCode_HtsCode("1013000")).thenReturn(measures);
    }

    @Test
    @DisplayName("rateType 0: duty free")
    void rateType0_dutyFree() {
        stubMeasures(List.of(measure("0", null, null, null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());

        // MPF = $50,000 * 0.003464 = $173.20 (not reaching max)
        assertEquals(new BigDecimal("173.20"), resp.getTotalDuty());
        assertEquals(new BigDecimal("0.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("0.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("0.00"), resp.getOtherPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion()); // MPF applies
        assertThat(resp.getRateTypeCode()).isEqualTo("0");
    }

    @Test
    @DisplayName("rateType 1: specific * Q1")
    void rateType1_specificTimesQ1() {
        stubMeasures(List.of(measure("1", null, "2.50", null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());

        // MPF = $50,000 * 0.003464 = $173.2 (not reaching max)
        assertEquals(new BigDecimal("250.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("423.20"), resp.getTotalDuty()); // specific + MPF
    }

    @Test
    @DisplayName("rateType 2: specific * Q2")
    void rateType2_specificTimesQ2() {
        stubMeasures(List.of(measure("2", null, "2.50", null)));

        CalculateTariffRequest req = baseRequest();
        req.setQuantity2(new BigDecimal("50"));

        CalculateTariffResponse resp = service.calculate(req);

        // MPF = $50,000 * 0.003464 = $173.2 (not reaching max)
        assertEquals(new BigDecimal("125.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("298.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType 3: (specific * Q1) + (other * Q2)")
    void rateType3_specificQ1_plus_otherQ2() {
        stubMeasures(List.of(measure("3", null, "2.00", "3.00")));

        CalculateTariffRequest req = baseRequest();
        req.setQuantity2(new BigDecimal("10"));

        CalculateTariffResponse resp = service.calculate(req);

        // specific: 2 * 100 = 200; other: 3 * 10 = 30; MPF: 173.20; total 403.20
        assertEquals(new BigDecimal("200.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("30.00"), resp.getOtherPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("403.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType 4: (specific * Q1) + (adVal * value)")
    void rateType4_specificQ1_plus_adVal() {
        stubMeasures(List.of(measure("4", "0.068", "1.00", null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());

        // adVal: 50000 * 0.068 = 3400.00; specific: 1 * 100 = 100; MPF: 173.20; total
        // 3673.20
        assertEquals(new BigDecimal("3400.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("100.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("3673.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType 5: (specific * Q2) + (adVal * value)")
    void rateType5_specificQ2_plus_adVal() {
        stubMeasures(List.of(measure("5", "0.010", "2.00", null)));

        CalculateTariffRequest req = baseRequest();
        req.setQuantity2(new BigDecimal("25"));

        CalculateTariffResponse resp = service.calculate(req);

        // adVal: 50000 * 0.01 = 500.00; specific: 2 * 25 = 50; MPF: 173.20; total
        // 723.20
        assertEquals(new BigDecimal("500.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("50.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("723.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType 6: all portions present")
    void rateType6_allPortions() {
        stubMeasures(List.of(measure("6", "0.005", "1.50", "0.25")));

        CalculateTariffRequest req = baseRequest();
        req.setQuantity2(new BigDecimal("8"));

        CalculateTariffResponse resp = service.calculate(req);

        // adVal: 50000 * 0.005 = 250.00; specific: 1.5 * 100 = 150.00;
        // other: 0.25 * 8 = 2.00; MPF: 173.20; total 575.20
        assertEquals(new BigDecimal("250.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("150.00"), resp.getSpecificPortion());
        assertEquals(new BigDecimal("2.00"), resp.getOtherPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("575.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType 7: ad valorem only")
    void rateType7_adValOnly() {
        stubMeasures(List.of(measure("7", "0.068", null, null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());

        assertEquals(new BigDecimal("3400.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("173.20"), resp.getMpfPortion());
        assertEquals(new BigDecimal("3573.20"), resp.getTotalDuty());
        assertEquals(new BigDecimal("0.00"), resp.getSpecificPortion());
    }

    @Test
    @DisplayName("Unknown rateType: fallback to (adVal * value) + (specific * Q1)")
    void unknownRateType_fallback() {
        stubMeasures(List.of(measure("X", "0.010", "3.00", null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());

        // adVal: 500.00; specific: 300.00; MPF: 173.20; total 973.20
        assertEquals(new BigDecimal("973.20"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("rateType filter selects matching measure")
    void rateTypeFilter_selectsDesiredMeasure() {
        TariffMeasure m1 = measure("1", null, "2.00", null);
        TariffMeasure m7 = measure("7", "0.010", null, null);
        stubMeasures(List.of(m1, m7));

        CalculateTariffRequest req = baseRequest();
        req.setRateTypeCode("7");

        CalculateTariffResponse resp = service.calculate(req);
        assertThat(resp.getRateTypeCode()).isEqualTo("7");
        assertEquals(new BigDecimal("673.20"), resp.getTotalDuty()); // 500.00 adVal + 173.20 MPF
    }

    @Test
    @DisplayName("HTS fallback: use any HTS when country-specific not found")
    void htsFallback_whenCountrySpecificMissing() {
        when(htsCodeRepository.findByHtsCodeAndCountryCode("1013000", "USA")).thenReturn(Optional.empty());
        when(htsCodeRepository.findByHtsCode("1013000")).thenReturn(List.of(htsCode));

        stubMeasures(List.of(measure("7", "0.010", null, null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());
        assertEquals(new BigDecimal("673.20"), resp.getTotalDuty()); // 500.00 adVal + 173.20 MPF
    }

    @Test
    @DisplayName("Agreement fallback: picks first when name not provided/found")
    void agreementFallback_picksFirst() {
        // No agreementName set; stub ensures list has MFN and we pick first
        stubMeasures(List.of(measure("7", "0.010", null, null)));
        CalculateTariffResponse resp = service.calculate(baseRequest());
        assertThat(resp.getAgreement()).isEqualTo("MFN");
    }

    @Test
    @DisplayName("Measures fallback: use any measure for HTS if pair-specific missing")
    void measureFallback_whenPairSpecificMissing() {
        when(tariffMeasureRepository
                .findByHtsCode_HtsCodeAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
                        "1013000", "USA", "AFG"))
                .thenReturn(List.of());
        when(tariffMeasureRepository.findByHtsCode_HtsCode("1013000"))
                .thenReturn(List.of(measure("7", "0.020", null, null)));

        CalculateTariffResponse resp = service.calculate(baseRequest());
        assertEquals(new BigDecimal("1173.20"), resp.getTotalDuty()); // 1000.00 adVal + 173.20 MPF
    }

    @Test
    @DisplayName("Validation: throws when countries not found")
    void validation_countriesMustExist() {
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.calculate(baseRequest()));
    }

    @Test
    @DisplayName("Rounding: HALF_UP to 2 decimals for ad valorem")
    void rounding_halfUp_adVal() {
        // Use small values to exercise rounding 0.005 -> 0.01
        stubMeasures(List.of(measure("7", "0.005", null, null)));
        CalculateTariffRequest req = baseRequest();
        req.setCustomsValue(new BigDecimal("1"));

        CalculateTariffResponse resp = service.calculate(req);
        assertEquals(new BigDecimal("0.01"), resp.getAdValPortion());
        assertEquals(new BigDecimal("32.71"), resp.getMpfPortion()); // MPF minimum applies
        assertEquals(new BigDecimal("32.72"), resp.getTotalDuty()); // adVal + MPF
    }

    @Test
    @DisplayName("MPF: uses minimum value when calculated amount is too small")
    void mpf_usesMinimumValue() {
        stubMeasures(List.of(measure("7", "0.005", null, null)));
        CalculateTariffRequest req = baseRequest();
        req.setCustomsValue(new BigDecimal("5000")); // MPF would be $17.32 without min

        CalculateTariffResponse resp = service.calculate(req);
        assertEquals(new BigDecimal("25.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("32.71"), resp.getMpfPortion()); // MPF minimum applies
        assertEquals(new BigDecimal("57.71"), resp.getTotalDuty());
    }

    @Test
    @DisplayName("MPF: direct calculation method test")
    void calculateMPF_directTest() {
        // Test normal case - within bounds
        assertEquals(new BigDecimal("173.20"), service.calculateMPF(new BigDecimal("50000")));

        // Test minimum threshold
        assertEquals(new BigDecimal("32.71"), service.calculateMPF(new BigDecimal("5000")));

        // Test maximum threshold
        assertEquals(new BigDecimal("634.62"), service.calculateMPF(new BigDecimal("200000")));
    }

    @Test
    @DisplayName("MPF: caps at maximum value when calculated amount is too large")
    void mpf_capsAtMaximumValue() {
        stubMeasures(List.of(measure("7", "0.005", null, null)));
        CalculateTariffRequest req = baseRequest();
        req.setCustomsValue(new BigDecimal("200000")); // MPF would be $692.80 without max

        CalculateTariffResponse resp = service.calculate(req);
        assertEquals(new BigDecimal("1000.00"), resp.getAdValPortion());
        assertEquals(new BigDecimal("634.62"), resp.getMpfPortion()); // MPF maximum applies
        assertEquals(new BigDecimal("1634.62"), resp.getTotalDuty());
    }
}

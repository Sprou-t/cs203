package app.features.tariffs.services;

import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.entities.Agreement;
import app.features.tariffs.entities.Country;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.AgreementRepository;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootTest
@Transactional
public class TariffCalculatorServiceIntegrationTest {

    private static final String HTS_CODE = "01012100";
    private static final LocalDateTime EFFECTIVE_FROM = LocalDateTime.of(2024, 1, 1, 0, 0);

    @Autowired
    private TariffCalculatorService tariffCalculatorService;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private HtsCodeRepository htsCodeRepository;

    @Autowired
    private AgreementRepository agreementRepository;

    @Autowired
    private TariffMeasureRepository tariffMeasureRepository;

    private Country exportCountry;

    @BeforeEach
    void setUp() {
        tariffMeasureRepository.deleteAll();
        agreementRepository.deleteAll();
        htsCodeRepository.deleteAll();
        countryRepository.deleteAll();

        exportCountry = countryRepository.save(
                Country.builder()
                        .iso3("MEX")
                        .country("Mexico")
                        .build());

        createTariffData("USA", "United States", new BigDecimal("0.05"));
        createTariffData("CHN", "China", new BigDecimal("0.12"));
    }

    private void createTariffData(String importerIso, String importerName, BigDecimal adValRate) {
        Country importer = countryRepository.save(
                Country.builder()
                        .iso3(importerIso)
                        .country(importerName)
                        .build());

        HtsCode htsCode = htsCodeRepository.save(
                HtsCode.builder()
                        .htsCode(HTS_CODE)
                        .countryCode(importerIso)
                        .importCountryId(importer.getId())
                        .hts8(101210L)
                        .briefDescription("Test HTS")
                        .quantity1Code("Q1")
                        .effectiveFrom(EFFECTIVE_FROM)
                        .build());

        Agreement agreement = agreementRepository.save(
                Agreement.builder()
                        .agreement("MFN")
                        .importCountry(importer)
                        .exportCountry(exportCountry)
                        .status(Agreement.Status.active)
                        .effectiveFrom(EFFECTIVE_FROM)
                        .build());

        tariffMeasureRepository.save(
                TariffMeasure.builder()
                        .htsCode(htsCode)
                        .agreement(agreement)
                        .rateTypeCode("7")
                        .adValRate(adValRate)
                        .effectiveFrom(EFFECTIVE_FROM)
                        .year(2025)
                        .build());
    }

    private CalculateTariffRequest buildRequest(String importerIso) {
        CalculateTariffRequest request = new CalculateTariffRequest();
        request.setImportIso3(importerIso);
        request.setExportIso3("MEX");
        request.setHtsCode(HTS_CODE);
        request.setCustomsValue(new BigDecimal("1000"));
        request.setQuantity(BigDecimal.ONE);
        return request;
    }

    @Test
    @DisplayName("Calculator uses USA-specific tariff measures")
    void calculatesUsingUsaData() {
        CalculateTariffResponse response = tariffCalculatorService.calculate(buildRequest("USA"));

        Assertions.assertThat(response.getAgreement()).isEqualTo("MFN");
        Assertions.assertThat(response.getRateTypeCode()).isEqualTo("7");
        Assertions.assertThat(response.getTotalDuty()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("Calculator uses China-specific tariff measures")
    void calculatesUsingChinaData() {
        CalculateTariffResponse response = tariffCalculatorService.calculate(buildRequest("CHN"));

        Assertions.assertThat(response.getAgreement()).isEqualTo("MFN");
        Assertions.assertThat(response.getRateTypeCode()).isEqualTo("7");
        Assertions.assertThat(response.getTotalDuty()).isEqualByComparingTo("120.00");
    }
}




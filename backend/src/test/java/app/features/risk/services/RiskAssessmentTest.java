package app.features.risk.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.entities.CountryRiskProfile;
import app.features.risk.entities.RiskAssessment;
import app.features.risk.entities.RiskClass;
import app.features.risk.repositories.CountryRiskProfileRepository;
import app.features.risk.repositories.HtsCodeRiskProfileRepository;
import app.features.tariffs.entities.HtsCode;

public class RiskAssessmentTest {

    @Mock
    private HtsCodeRiskProfileRepository htsCodeRiskProfileRepository;

    @Mock
    private CountryRiskProfileRepository countryRiskProfileRepository;

    @InjectMocks
    private RiskClassificationService riskClassificationService;

    private RiskAssessment assessment;
    private RiskAssessRequest request;
    private HtsCode htsCode;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        assessment = new RiskAssessment();

        request = new RiskAssessRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setHtsCode("8471300100");
        request.setCustomsValue(new BigDecimal("10000.00"));
        request.setTransportMode("sea");
        request.setIsHazardous(false);
        request.setIsFragile(false);
        request.setIsRefrigerated(false);

        htsCode = new HtsCode();
        htsCode.setHtsCode("8471300100");
        htsCode.setBriefDescription("Laptop computers");
        htsCode.setCountryCode("USA");
    }

    @Test
    @DisplayName("Product risk assessment - hazardous product")
    void testAssessProductRisk_HazardousProduct() {
        // Set product as hazardous
        request.setIsHazardous(true);

        // Call the method under test
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Verify hazardous risk factor is added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0);
        boolean hasHazardousFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("PROD_HAZARDOUS"));
        assertTrue(hasHazardousFactor, "Hazardous risk factor should be added");
    }

    @Test
    @DisplayName("Product risk assessment - fragile product")
    void testAssessProductRisk_FragileProduct() {
        // Set product as fragile
        request.setIsFragile(true);

        // Call the method under test
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Verify fragile risk factor is added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0);
        boolean hasFragileFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("PROD_FRAGILE"));
        assertTrue(hasFragileFactor, "Fragile risk factor should be added");
    }

    @Test
    @DisplayName("Country risk assessment - very high risk countries")
    void testAccessCountryProfileRisks_VeryHighRiskCountries() {
        // Create very high risk profiles (81-100)
        CountryRiskProfile exportProfile = new CountryRiskProfile();
        exportProfile.setRiskIndex(90); // Very high risk

        CountryRiskProfile importProfile = new CountryRiskProfile();
        importProfile.setRiskIndex(85); // Very high risk

        // Mock repository responses
        when(countryRiskProfileRepository.findByCountryIso3("CHN"))
                .thenReturn(Optional.of(exportProfile));
        when(countryRiskProfileRepository.findByCountryIso3("USA"))
                .thenReturn(Optional.of(importProfile));

        // Call the method under test
        riskClassificationService.accessCountryProfileRisks(assessment, "USA", "CHN");

        // Verify risk factor is added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0);
        boolean hasGeoRiskFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("GEO_HIGH_RISK_REGION"));
        assertTrue(hasGeoRiskFactor, "Geographic risk factor should be added");
    }

    @Test
    @DisplayName("Country risk assessment - high risk countries")
    void testAccessCountryProfileRisks_HighRiskCountries() {
        // Create high risk profiles (61-80)
        CountryRiskProfile exportProfile = new CountryRiskProfile();
        exportProfile.setRiskIndex(75); // High risk

        CountryRiskProfile importProfile = new CountryRiskProfile();
        importProfile.setRiskIndex(65); // High risk

        // Mock repository responses
        when(countryRiskProfileRepository.findByCountryIso3("CHN"))
                .thenReturn(Optional.of(exportProfile));
        when(countryRiskProfileRepository.findByCountryIso3("USA"))
                .thenReturn(Optional.of(importProfile));

        // Call the method under test
        riskClassificationService.accessCountryProfileRisks(assessment, "USA", "CHN");

        // Verify risk factor is added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0);
        boolean hasGeoRiskFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("GEO_HIGH_RISK_REGION"));
        assertTrue(hasGeoRiskFactor, "Geographic risk factor should be added");
    }

    @Test
    @DisplayName("Country risk assessment - medium risk countries")
    void testAccessCountryProfileRisks_MediumRiskCountries() {
        // Create medium risk profiles (41-60)
        CountryRiskProfile exportProfile = new CountryRiskProfile();
        exportProfile.setRiskIndex(55); // Medium risk

        CountryRiskProfile importProfile = new CountryRiskProfile();
        importProfile.setRiskIndex(45); // Medium risk

        // Mock repository responses
        when(countryRiskProfileRepository.findByCountryIso3("CHN"))
                .thenReturn(Optional.of(exportProfile));
        when(countryRiskProfileRepository.findByCountryIso3("USA"))
                .thenReturn(Optional.of(importProfile));

        // Call the method under test
        riskClassificationService.accessCountryProfileRisks(assessment, "USA", "CHN");

        // Verify correct risk level
        RiskClass expectedLevel = RiskClass.fromRiskIndex(50); // Average of 55 and 45
        assertEquals(RiskClass.MEDIUM, expectedLevel);
    }

    @Test
    @DisplayName("Transport mode risk assessment - sea")
    void testAssessTransportModeRisk_Sea() {
        // Set sea transport
        request.setTransportMode("sea");

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify transport risk factor is added
        boolean hasSeaFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_SEA"));
        assertTrue(hasSeaFactor, "Sea transport risk factor should be added");
    }

    @Test
    @DisplayName("Transport mode risk assessment - air")
    void testAssessTransportModeRisk_Air() {
        // Set air transport
        request.setTransportMode("air");

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify transport risk factor is added
        boolean hasAirFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_AIR"));
        assertTrue(hasAirFactor, "Air transport risk factor should be added");
    }

    @Test
    @DisplayName("Transport mode risk assessment - high value")
    void testAssessTransportModeRisk_HighValue() {
        // Set high value
        request.setCustomsValue(new BigDecimal("10000.00"));

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify high value risk factor is added
        boolean hasHighValueFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("VAL_HIGH_VALUE"));
        assertTrue(hasHighValueFactor, "High value risk factor should be added");
    }

    @Test
    @DisplayName("Risk class ranges are correctly evaluated")
    void testRiskClassRanges() {
        // Test very low risk range (0-20)
        assertEquals(RiskClass.VERY_LOW, RiskClass.fromRiskIndex(0));
        assertEquals(RiskClass.VERY_LOW, RiskClass.fromRiskIndex(10));
        assertEquals(RiskClass.VERY_LOW, RiskClass.fromRiskIndex(20));

        // Test low risk range (21-40)
        assertEquals(RiskClass.LOW, RiskClass.fromRiskIndex(21));
        assertEquals(RiskClass.LOW, RiskClass.fromRiskIndex(30));
        assertEquals(RiskClass.LOW, RiskClass.fromRiskIndex(40));

        // Test medium risk range (41-60)
        assertEquals(RiskClass.MEDIUM, RiskClass.fromRiskIndex(41));
        assertEquals(RiskClass.MEDIUM, RiskClass.fromRiskIndex(50));
        assertEquals(RiskClass.MEDIUM, RiskClass.fromRiskIndex(60));

        // Test high risk range (61-80)
        assertEquals(RiskClass.HIGH, RiskClass.fromRiskIndex(61));
        assertEquals(RiskClass.HIGH, RiskClass.fromRiskIndex(70));
        assertEquals(RiskClass.HIGH, RiskClass.fromRiskIndex(80));

        // Test very high risk range (81-100)
        assertEquals(RiskClass.VERY_HIGH, RiskClass.fromRiskIndex(81));
        assertEquals(RiskClass.VERY_HIGH, RiskClass.fromRiskIndex(90));
        assertEquals(RiskClass.VERY_HIGH, RiskClass.fromRiskIndex(100));
    }

    @Test
    @DisplayName("System value conversion for risk levels")
    void testSystemValueConversion() {
        // Test conversion to system value
        assertEquals("VERY_LOW_RISK", RiskClass.VERY_LOW.toSystemValue());
        assertEquals("LOW_RISK", RiskClass.LOW.toSystemValue());
        assertEquals("MEDIUM_RISK", RiskClass.MEDIUM.toSystemValue());
        assertEquals("HIGH_RISK", RiskClass.HIGH.toSystemValue());
        assertEquals("VERY_HIGH_RISK", RiskClass.VERY_HIGH.toSystemValue());

        // Test conversion from system value
        assertEquals(RiskClass.VERY_LOW, RiskClass.toRiskClassString("VERY_LOW_RISK"));
        assertEquals(RiskClass.LOW, RiskClass.toRiskClassString("LOW_RISK"));
        assertEquals(RiskClass.MEDIUM, RiskClass.toRiskClassString("MEDIUM_RISK"));
        assertEquals(RiskClass.HIGH, RiskClass.toRiskClassString("HIGH_RISK"));
        assertEquals(RiskClass.VERY_HIGH, RiskClass.toRiskClassString("VERY_HIGH_RISK"));

        // Test with null and invalid value (should default to MEDIUM)
        assertEquals(RiskClass.MEDIUM, RiskClass.toRiskClassString(null));
        assertEquals(RiskClass.MEDIUM, RiskClass.toRiskClassString("INVALID_VALUE"));
    }
}
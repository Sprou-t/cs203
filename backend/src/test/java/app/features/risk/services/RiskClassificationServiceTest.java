package app.features.risk.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import app.features.risk.entities.RiskLevel;
import app.features.risk.repositories.CountryRiskProfileRepository;
import app.features.risk.repositories.HtsCodeRiskProfileRepository;
import app.features.tariffs.entities.HtsCode;

public class RiskClassificationServiceTest {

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
    @DisplayName("Product risk assessment - default risk level")
    void testAssessProductRisk_DefaultRiskLevel() {
        // Mock repository to return empty (no specific risk profile)
        when(htsCodeRiskProfileRepository.findByClassificationLevelAndClassificationValue(eq("Chapter"), anyString()))
                .thenReturn(Optional.empty());

        // Call the method under test
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Verify no risk factors are added for default level
        assertEquals(0, assessment.getDetectedRiskFactors().size());
    }

    @Test
    @DisplayName("Product risk assessment - high risk")
    void testAssessProductRisk_HighRisk() {
        // Let's set multiple risk factors to ensure at least one is detected
        request.setIsHazardous(true);
        request.setIsFragile(true);
        request.setIsRefrigerated(true);

        // Call the method under test
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Print diagnostics in case of failure
        System.out.println("Risk factors detected: " + assessment.getDetectedRiskFactors().size());
        assessment.getDetectedRiskFactors().forEach(
                f -> System.out.println(" - " + f.getRiskFactor().getCode() + " at index " + f.getRiskIndex()));

        // Verify risk factors are added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0,
                "Expected at least one risk factor to be detected");

        // Check for specific risk factors
        boolean hasHazardousFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("PROD_HAZARDOUS"));
        assertTrue(hasHazardousFactor, "Hazardous risk factor should be added");

        boolean hasFragileFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("PROD_FRAGILE"));
        assertTrue(hasFragileFactor, "Fragile risk factor should be added");

        boolean hasRefrigeratedFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("HAND_REFRIGERATION"));
        assertTrue(hasRefrigeratedFactor, "Refrigeration risk factor should be added");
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
    @DisplayName("Product risk assessment - refrigerated product")
    void testAssessProductRisk_RefrigeratedProduct() {
        // Set product as refrigerated
        request.setIsRefrigerated(true);

        // Call the method under test
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Verify refrigerated risk factor is added
        assertTrue(assessment.getDetectedRiskFactors().size() > 0);
        boolean hasRefrigeratedFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("HAND_REFRIGERATION"));
        assertTrue(hasRefrigeratedFactor, "Refrigeration risk factor should be added");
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
        assertTrue(hasGeoRiskFactor, "Geographic risk factor should be added for very high risk");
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
        assertTrue(hasGeoRiskFactor, "Geographic risk factor should be added for high risk");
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

        // For medium risk, verify that the geo high risk factor is not added
        boolean hasGeoRiskFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("GEO_HIGH_RISK_REGION"));
        assertEquals(false, hasGeoRiskFactor,
                "No geographic high risk factor should be added for medium risk countries");
    }

    @Test
    @DisplayName("Country risk assessment - low risk countries")
    void testAccessCountryProfileRisks_LowRiskCountries() {
        // Create low risk profiles (21-40)
        CountryRiskProfile exportProfile = new CountryRiskProfile();
        exportProfile.setRiskIndex(30); // Low risk

        CountryRiskProfile importProfile = new CountryRiskProfile();
        importProfile.setRiskIndex(25); // Low risk

        // Mock repository responses
        when(countryRiskProfileRepository.findByCountryIso3("CAN"))
                .thenReturn(Optional.of(exportProfile));
        when(countryRiskProfileRepository.findByCountryIso3("USA"))
                .thenReturn(Optional.of(importProfile));

        // Call the method under test
        riskClassificationService.accessCountryProfileRisks(assessment, "USA", "CAN");

        // Verify no geographic risk factor is added for low-risk countries
        boolean hasGeoRiskFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("GEO_HIGH_RISK_REGION"));
        assertEquals(false, hasGeoRiskFactor, "No geographic risk factor should be added for low-risk countries");
    }

    @Test
    @DisplayName("Country risk assessment - very low risk countries")
    void testAccessCountryProfileRisks_VeryLowRiskCountries() {
        // Create very low risk profiles (0-20)
        CountryRiskProfile exportProfile = new CountryRiskProfile();
        exportProfile.setRiskIndex(10); // Very low risk

        CountryRiskProfile importProfile = new CountryRiskProfile();
        importProfile.setRiskIndex(5); // Very low risk

        // Mock repository responses
        when(countryRiskProfileRepository.findByCountryIso3("CAN"))
                .thenReturn(Optional.of(exportProfile));
        when(countryRiskProfileRepository.findByCountryIso3("USA"))
                .thenReturn(Optional.of(importProfile));

        // Call the method under test
        riskClassificationService.accessCountryProfileRisks(assessment, "USA", "CAN");

        // Verify no geographic risk factor is added for very low-risk countries
        boolean hasGeoRiskFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("GEO_HIGH_RISK_REGION"));
        assertEquals(false, hasGeoRiskFactor, "No geographic risk factor should be added for very low-risk countries");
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
    @DisplayName("Transport mode risk assessment - land")
    void testAssessTransportModeRisk_Land() {
        // Set land transport
        request.setTransportMode("land");

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify transport risk factor is added
        boolean hasLandFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_LAND"));
        assertTrue(hasLandFactor, "Land transport risk factor should be added");
    }

    @Test
    @DisplayName("Transport mode risk assessment - multimodal")
    void testAssessTransportModeRisk_Multimodal() {
        // Set multimodal transport
        request.setTransportMode("multimodal");

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify transport risk factor is added
        boolean hasMultimodalFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_MULTIMODAL"));
        assertTrue(hasMultimodalFactor, "Multimodal transport risk factor should be added");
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
    @DisplayName("Transport mode risk assessment - low value")
    void testAssessTransportModeRisk_LowValue() {
        // Set low value
        request.setCustomsValue(new BigDecimal("1000.00"));

        // Call the method under test
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Verify high value risk factor is not added for low values
        boolean hasHighValueFactor = assessment.getDetectedRiskFactors().stream()
                .anyMatch(factor -> factor.getRiskFactor().getCode().equals("VAL_HIGH_VALUE"));
        assertEquals(false, hasHighValueFactor, "High value risk factor should not be added for low values");
    }

    @Test
    @DisplayName("Risk levels are correctly mapped to insurance rates")
    void testRiskLevelToInsuranceRateMapping() {
        // Create assessment with different risk levels
        RiskAssessment veryLowRisk = new RiskAssessment();
        veryLowRisk.setRiskScore(10); // VERY_LOW

        RiskAssessment lowRisk = new RiskAssessment();
        lowRisk.setRiskScore(30); // LOW

        RiskAssessment mediumRisk = new RiskAssessment();
        mediumRisk.setRiskScore(50); // MEDIUM

        RiskAssessment highRisk = new RiskAssessment();
        highRisk.setRiskScore(70); // HIGH

        RiskAssessment veryHighRisk = new RiskAssessment();
        veryHighRisk.setRiskScore(90); // VERY_HIGH

        // Verify correct risk levels
        assertEquals(RiskLevel.VERY_LOW, veryLowRisk.getRiskLevel());
        assertEquals(RiskLevel.LOW, lowRisk.getRiskLevel());
        assertEquals(RiskLevel.MEDIUM, mediumRisk.getRiskLevel());
        assertEquals(RiskLevel.HIGH, highRisk.getRiskLevel());
        assertEquals(RiskLevel.VERY_HIGH, veryHighRisk.getRiskLevel());

        // Verify display names
        assertEquals("Very Low Risk", veryLowRisk.getRiskLevel().getDisplayName());
        assertEquals("Low Risk", lowRisk.getRiskLevel().getDisplayName());
        assertEquals("Medium Risk", mediumRisk.getRiskLevel().getDisplayName());
        assertEquals("High Risk", highRisk.getRiskLevel().getDisplayName());
        assertEquals("Very High Risk", veryHighRisk.getRiskLevel().getDisplayName());
    }
}

// package app.features.risk.services;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.when;

// import java.math.BigDecimal;
// import java.util.Optional;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.Mockito;
// import org.mockito.MockitoAnnotations;

// import app.features.risk.dto.RiskAssessRequest;
// import app.features.risk.entities.CountryRiskProfile;
// import app.features.risk.entities.HtsCodeRiskProfile;
// import app.features.risk.entities.RiskAssessment;
// import app.features.risk.entities.RiskLevel;
// import app.features.risk.repositories.CountryRiskProfileRepository;
// import app.features.risk.repositories.HtsCodeRiskProfileRepository;
// import app.features.tariffs.entities.HtsCode;

// public class RiskClassificationServiceTest {

// @Mock
// private HtsCodeRiskProfileRepository htsCodeRiskProfileRepository;

// @Mock
// private CountryRiskProfileRepository countryRiskProfileRepository;

// @InjectMocks
// private RiskClassificationService riskClassificationService;

// private RiskAssessment assessment;
// private RiskAssessRequest request;
// private HtsCode htsCode;

// @BeforeEach
// void setUp() {
// MockitoAnnotations.openMocks(this);

// assessment = new RiskAssessment();

// request = new RiskAssessRequest();
// request.setImportIso3("USA");
// request.setExportIso3("CHN");
// request.setHtsCode("8471300100");
// request.setCustomsValue(new BigDecimal("10000.00"));
// request.setTransportMode("sea");
// request.setIsHazardous(false);
// request.setIsFragile(false);
// request.setIsRefrigerated(false);

// htsCode = new HtsCode();
// htsCode.setHtsCode("8471300100");
// htsCode.setBriefDescription("Laptop computers");
// htsCode.setCountryCode("USA");
// }

// @Test
// @DisplayName("Product risk assessment - hazardous product")
// void testAssessProductRisk_HazardousProduct() {
// // Mock repository behavior - simplified to avoid specific method mocking
// Mockito.lenient().when(htsCodeRiskProfileRepository.findByClassificationLevelAndClassificationValue(
// Mockito.anyString(), Mockito.anyString()))
// .thenReturn(Optional.empty());

// // Set product as hazardous
// request.setIsHazardous(true);

// // Call the method under test
// riskClassificationService.assessProductRisk(assessment, request, htsCode);

// // Verify hazardous risk factor is added
// assertTrue(assessment.getDetectedRiskFactors().size() > 0);
// boolean hasHazardousFactor = assessment.getDetectedRiskFactors().stream()
// .anyMatch(factor ->
// factor.getRiskFactor().getCode().equals("PROD_HAZARDOUS"));
// assertTrue(hasHazardousFactor, "Hazardous risk factor should be added");
// }

// @Test
// @DisplayName("Product risk assessment - fragile product")
// void testAssessProductRisk_FragileProduct() {
// // Set product as fragile
// request.setIsFragile(true);

// // Call the method under test
// riskClassificationService.assessProductRisk(assessment, request, htsCode);

// // Verify fragile risk factor is added
// assertTrue(assessment.getDetectedRiskFactors().size() > 0);
// boolean hasFragileFactor = assessment.getDetectedRiskFactors().stream()
// .anyMatch(factor -> factor.getRiskFactor().getCode().equals("PROD_FRAGILE"));
// assertTrue(hasFragileFactor, "Fragile risk factor should be added");
// }

// @Test
// @DisplayName("Transport mode risk assessment - sea")
// void testAssessTransportModeRisk_Sea() {
// // Set sea transport
// request.setTransportMode("sea");

// // Call the method under test
// riskClassificationService.assessTransportModeRisk(assessment, request);

// // Verify transport risk factor is added
// boolean hasSeaFactor = assessment.getDetectedRiskFactors().stream()
// .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_SEA"));
// assertTrue(hasSeaFactor, "Sea transport risk factor should be added");
// }

// @Test
// @DisplayName("Transport mode risk assessment - air")
// void testAssessTransportModeRisk_Air() {
// // Set air transport
// request.setTransportMode("air");

// // Call the method under test
// riskClassificationService.assessTransportModeRisk(assessment, request);

// // Verify transport risk factor is added
// boolean hasAirFactor = assessment.getDetectedRiskFactors().stream()
// .anyMatch(factor -> factor.getRiskFactor().getCode().equals("TRANS_AIR"));
// assertTrue(hasAirFactor, "Air transport risk factor should be added");
// }
// }

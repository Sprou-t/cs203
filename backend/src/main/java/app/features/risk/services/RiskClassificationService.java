package app.features.risk.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import app.features.risk.config.RiskFactorConfig;
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.entities.CountryRiskProfile;
import app.features.risk.entities.HtsCodeRiskProfile;
import app.features.risk.entities.RiskAssessment;
import app.features.risk.entities.RiskFactor;
import app.features.risk.entities.RiskClass;
import app.features.risk.repositories.CountryRiskProfileRepository;
import app.features.risk.repositories.HtsCodeRiskProfileRepository;
import app.features.tariffs.entities.HtsCode;

@Service
public class RiskClassificationService {

    private final HtsCodeRiskProfileRepository htsCodeRiskProfileRepository;
    private final CountryRiskProfileRepository countryRiskProfileRepository;
    private static final RiskFactorConfig riskFactorConfig = RiskFactorConfig.getInstance();

    public RiskClassificationService(
            HtsCodeRiskProfileRepository htsCodeRiskProfileRepository,
            CountryRiskProfileRepository countryRiskProfileRepository) {
        this.htsCodeRiskProfileRepository = htsCodeRiskProfileRepository;
        this.countryRiskProfileRepository = countryRiskProfileRepository;
    }

    private static final int DEFAULT_RISK_LEVEL = 40; // Default risk level if no specific profile found

    /**
     * Classify the risk level of a product based on its HTS code.
     * 
     * @param htsCode
     * @return Risk level as an integer (e.g., 0-100)
     */
    public int classifyProductRisk(String htsCode) {
        String chapter = htsCode.substring(0, 2);

        Optional<HtsCodeRiskProfile> riskProfile = htsCodeRiskProfileRepository
                .findByClassificationLevelAndClassificationValue("Chapter", chapter);

        if (riskProfile.isPresent()) {
            return riskProfile.get().getRiskIndex();
        }

        return DEFAULT_RISK_LEVEL; // Default risk level if not found
    }

    public void assessProductRisk(RiskAssessment assessment, RiskAssessRequest request, HtsCode htsCode) {
        int productRiskIndex = classifyProductRisk(htsCode.getHtsCode());
        if (productRiskIndex >= RiskClass.HIGH.getLowerThreshold()) {
            RiskFactor highRiskProductFactor = riskFactorConfig.getRiskFactor("PROD_HIGH_RISK");
            if (highRiskProductFactor != null) {
                assessment.addDetectedRiskFactor(highRiskProductFactor, productRiskIndex);
            }
        }

        if (Boolean.TRUE.equals(request.getIsHazardous())) {
            RiskFactor hazardousFactor = riskFactorConfig.getRiskFactor("PROD_HAZARDOUS");
            if (hazardousFactor != null) {
                assessment.addDetectedRiskFactor(hazardousFactor, DEFAULT_RISK_LEVEL);
            }
        }

        if (Boolean.TRUE.equals(request.getIsFragile())) {
            RiskFactor fragileFactor = riskFactorConfig.getRiskFactor("PROD_FRAGILE");
            if (fragileFactor != null) {
                assessment.addDetectedRiskFactor(fragileFactor, DEFAULT_RISK_LEVEL);
            }
        }

        if (Boolean.TRUE.equals(request.getIsRefrigerated())) {
            RiskFactor refrigeratedFactor = riskFactorConfig.getRiskFactor("HAND_REFRIGERATION");
            if (refrigeratedFactor != null) {
                assessment.addDetectedRiskFactor(refrigeratedFactor, DEFAULT_RISK_LEVEL);
            }
        }
    }

    public int classifyCountryRisk(String exportIso3, String importIso3) {
        Optional<CountryRiskProfile> exportRiskProfile = countryRiskProfileRepository.findByCountryIso3(exportIso3);
        Optional<CountryRiskProfile> importRiskProfile = countryRiskProfileRepository.findByCountryIso3(importIso3);

        if (exportRiskProfile.isPresent() && importRiskProfile.isPresent()) {
            int exportRisk = exportRiskProfile.get().getRiskIndex();
            int importRisk = importRiskProfile.get().getRiskIndex();
            return (exportRisk + importRisk) / 2; // Average risk level
        } else if (exportRiskProfile.isPresent()) {
            return exportRiskProfile.get().getRiskIndex();
        } else if (importRiskProfile.isPresent()) {
            return importRiskProfile.get().getRiskIndex();
        }

        return DEFAULT_RISK_LEVEL;
    }

    /**
     * Assess risks related to country profiles for both import and export
     * countries.
     *
     * @param assessment    The risk assessment to update
     * @param importCountry The importing country ISO3 code
     * @param exportCountry The exporting country ISO3 code
     */
    public void accessCountryProfileRisks(RiskAssessment assessment, String importCountry, String exportCountry) {
        int routeRiskIndex = classifyCountryRisk(importCountry, exportCountry);
        if (routeRiskIndex >= RiskClass.HIGH.getLowerThreshold()) {
            RiskFactor highRiskRegionFactor = riskFactorConfig.getRiskFactor("GEO_HIGH_RISK_REGION");
            if (highRiskRegionFactor != null) {
                assessment.addDetectedRiskFactor(highRiskRegionFactor, routeRiskIndex);
            }
        }
    }

    /**
     * Assess risks related to the specific trade route, including transportation
     * mode.
     *
     * @param assessment The risk assessment to update
     * @param request    The risk assessment request
     */
    public void assessTransportModeRisk(RiskAssessment assessment, RiskAssessRequest request) {
        // Add basic transport mode assessment
        String transportMode = request.getTransportMode();
        if (transportMode != null) {
            String normalizedMode = transportMode.toLowerCase();

            switch (normalizedMode) {
                case "sea":
                    RiskFactor seaFactor = riskFactorConfig.getRiskFactor("TRANS_SEA");
                    if (seaFactor != null) {
                        assessment.addDetectedRiskFactor(seaFactor, DEFAULT_RISK_LEVEL);
                    }
                    break;
                case "air":
                    RiskFactor airFactor = riskFactorConfig.getRiskFactor("TRANS_AIR");
                    if (airFactor != null) {
                        assessment.addDetectedRiskFactor(airFactor, DEFAULT_RISK_LEVEL);
                    }
                    break;
                case "land":
                    RiskFactor landFactor = riskFactorConfig.getRiskFactor("TRANS_LAND");
                    if (landFactor != null) {
                        assessment.addDetectedRiskFactor(landFactor, DEFAULT_RISK_LEVEL);
                    }
                    break;
                case "multimodal":
                    RiskFactor multimodalFactor = riskFactorConfig.getRiskFactor("TRANS_MULTIMODAL");
                    if (multimodalFactor != null) {
                        assessment.addDetectedRiskFactor(multimodalFactor, DEFAULT_RISK_LEVEL);
                    }
                    break;
            }
        }

        // Additional value-based risk assessment
        if (request.getCustomsValue() != null && request.getCustomsValue().doubleValue() > 5000.0) {
            RiskFactor highValueFactor = riskFactorConfig.getRiskFactor("VAL_HIGH_VALUE");
            if (highValueFactor != null) {
                double impact = Math.min(1.0, request.getCustomsValue().doubleValue() / 10000.0);
                assessment.addDetectedRiskFactor(highValueFactor, (int) (impact * 100));
            }
        }
    }
}

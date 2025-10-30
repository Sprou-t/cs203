package app.features.risk.services;

import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.entities.RiskAssessment;
import app.features.risk.entities.RiskFactor;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for assessing risk and providing recommendations based on shipment
 * details.
 */
@Service
public class RiskAssessService {

    private final HtsCodeRepository htsCodeRepository;
    private final RiskClassificationService riskClassificationService;

    public RiskAssessService(HtsCodeRepository htsCodeRepository, RiskClassificationService riskClassificationService) {
        this.htsCodeRepository = htsCodeRepository;
        this.riskClassificationService = riskClassificationService;
    }

    /**
     * Assess risk based on the provided request details.
     * Main entry point for risk assessment that orchestrates the overall risk
     * assessment flow.
     *
     * @param request The risk assessment request
     * @return A risk assessment response with score, level, factors, and
     *         recommendations
     */
    public RiskAssessResponse assessRisk(RiskAssessRequest request) {
        // Validate request
        if (request.getHtsCode() == null || request.getHtsCode().isEmpty()) {
            throw new IllegalArgumentException("HTS code must be provided");
        }

        // Look up HTS code information if available
        Optional<HtsCode> htsCodeOpt = htsCodeRepository.findByHtsCodeAndCountryCode(
                request.getHtsCode(), request.getImportIso3());
        HtsCode htsCode = null;

        // If not found for import country, try any available version
        if (htsCodeOpt.isEmpty()) {
            htsCodeOpt = htsCodeRepository.findByHtsCode(request.getHtsCode()).stream().findFirst();
        }
        if (htsCodeOpt.isEmpty()) {
            System.out.println("HTS code not found in database: " + request.getHtsCode());
            throw new IllegalArgumentException("Invalid HTS code provided");
        }

        htsCode = htsCodeOpt.get();

        // Execute the full risk assessment process
        RiskAssessment assessment = performRiskAssessment(request, htsCode);

        // Convert assessment to response DTO
        return convertToResponse(assessment);
    }

    /**
     * Main risk assessment function that orchestrates the entire assessment
     * process.
     * This is the enclosing function that coordinates all the individual risk
     * assessments.
     *
     * @param request The risk assessment request
     * @param htsCode The HTS code entity (if found in database)
     * @return The complete risk assessment
     */
    private RiskAssessment performRiskAssessment(RiskAssessRequest request, HtsCode htsCode) {
        // Initialize a new assessment
        RiskAssessment assessment = new RiskAssessment();
        assessment.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        assessment.setCustomsValue(request.getCustomsValue());

        // Step 1: Assess product-related risks
        riskClassificationService.assessProductRisk(assessment, request, htsCode);

        // Step 2: Assess country profile risks
        riskClassificationService.accessCountryProfileRisks(assessment, request.getImportIso3(),
                request.getExportIso3());

        // Step 3: Assess transport mode risks
        riskClassificationService.assessTransportModeRisk(assessment, request);

        // Calculate final risk score based on all assessments
        calculateFinalRiskScore(assessment);

        // Generate recommendations based on the final assessment
        generateRecommendations(assessment);

        return assessment;
    }

    /**
     * Calculate the final risk score based on all assessed factors.
     *
     * @param assessment The risk assessment to update with final score
     */
    private void calculateFinalRiskScore(RiskAssessment assessment) {
        // This is handled internally by the RiskAssessment class when risk factors are
        // added
        // Ensure the risk level is updated based on the current score
        assessment.setRiskScore(assessment.getRiskScore()); // This will trigger risk level recalculation
    }

    /**
     * Generate recommendations based on the final assessment.
     *
     * @param assessment The risk assessment to update with recommendations
     */
    private void generateRecommendations(RiskAssessment assessment) {
        // Generate basic recommendations based on risk level
        switch (assessment.getRiskClass()) {
            case VERY_LOW:
                assessment.addRecommendation("Basic insurance coverage may be sufficient.");
                break;
            case LOW:
                assessment.addRecommendation("Standard insurance coverage recommended.");
                break;
            case MEDIUM:
                assessment.addRecommendation("Enhanced insurance coverage with additional protection recommended.");
                break;
            case HIGH:
                assessment.addRecommendation("Comprehensive insurance coverage with maximum protection recommended.");
                assessment.addRecommendation(
                        "Consider using specialized carrier with experience in high-risk shipments.");
                break;
            case VERY_HIGH:
                assessment
                        .addRecommendation("Maximum insurance coverage essential, with additional security measures.");
                assessment.addRecommendation("Use specialized carrier with experience in high-risk shipments.");
                assessment.addRecommendation("Consider alternative shipping strategies or routes.");
                break;
        }

        // Add specific recommendations based on detected risk factors
        for (RiskAssessment.DetectedRiskFactor factor : assessment.getDetectedRiskFactors()) {
            String code = factor.getRiskFactor().getCode();

            switch (code) {
                case "PROD_FRAGILE":
                    assessment.addRecommendation("Use extra packaging protection for fragile items.");
                    break;
                case "PROD_HAZARDOUS":
                    assessment.addRecommendation("Ensure proper hazardous materials documentation and handling.");
                    break;
                case "HAND_REFRIGERATION":
                    assessment.addRecommendation(
                            "Use temperature-controlled transport and include temperature breach coverage.");
                    break;
                case "VAL_HIGH_VALUE":
                    assessment.addRecommendation(
                            "Consider splitting high-value shipment into multiple smaller shipments.");
                    break;
                case "GEO_HIGH_RISK_REGION":
                    assessment.addRecommendation("Add additional risk coverage for high-risk regions.");
                    break;
            }
        }
    }

    /**
     * Convert internal risk assessment model to public response DTO.
     *
     * @param assessment The internal risk assessment model
     * @return The public-facing response DTO
     */
    private RiskAssessResponse convertToResponse(RiskAssessment assessment) {
        RiskAssessResponse response = new RiskAssessResponse();

        // Set basic risk information
        response.setRiskIndex(assessment.getRiskScore());
        response.setRiskClass(assessment.getRiskClass().getDisplayName());

        // Set risk factors
        String[] riskFactors = assessment.getDetectedRiskFactors().stream()
                .map(factor -> factor.getRiskFactor().getCode())
                .toArray(String[]::new);
        response.setRiskFactors(riskFactors);

        // Add detailed risk factor information
        Map<String, RiskAssessResponse.RiskFactorDetail> riskFactorDetails = new HashMap<>();
        assessment.getDetectedRiskFactors().forEach(detectedFactor -> {
            RiskFactor factor = detectedFactor.getRiskFactor();
            RiskAssessResponse.RiskFactorDetail detail = new RiskAssessResponse.RiskFactorDetail(
                    factor.getCode(),
                    factor.getName(),
                    factor.getDescription(),
                    factor.getCategory().getDisplayName());
            riskFactorDetails.put(factor.getCode(), detail);
        });
        response.setRiskFactorDetails(riskFactorDetails);

        // Set primary recommendation (first one if available)
        if (!assessment.getRecommendations().isEmpty()) {
            response.setRecommendation(assessment.getRecommendations().get(0));
        } else {
            response.setRecommendation("No specific recommendations available.");
        }

        return response;
    }
}

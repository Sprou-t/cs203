package app.features.insurance.services;

import org.springframework.stereotype.Service;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.entities.RiskLevel;
import app.features.risk.services.RiskAsessService;
import app.features.insurance.configs.InsuranceConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating insurance costs as part of landed cost calculations.
 */
@Service
public class InsuranceCalculationService {

    private final RiskAsessService riskAsessService;

    public InsuranceCalculationService(RiskAsessService riskAsessService) {
        this.riskAsessService = riskAsessService;
    }

    /**
     * Calculate insurance cost based on item value, HS code, and transport mode.
     * 
     * @param request The insurance calculation request
     * @return InsuranceCalculationResponse with details of the insurance
     *         calculation
     */
    public InsuranceCalculationResponse calculateInsurance(InsuranceCalculationRequest request) {
        // Validate request
        if (request.getCustomsValue() == null || request.getCustomsValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Customs value must be greater than zero");
        }

        if (request.getHtsCode() == null || request.getHtsCode().isEmpty()) {
            throw new IllegalArgumentException("HTS code must be provided");
        }

        if (request.getTransportMode() == null || request.getTransportMode().isEmpty()) {
            throw new IllegalArgumentException("Transport mode must be provided");
        }

        // // Create risk assessment request from insurance calculation request
        // RiskAssessRequest riskRequest = new RiskAssessRequest();
        // riskRequest.setImportIso3(request.getImportIso3());
        // riskRequest.setExportIso3(request.getExportIso3());
        // riskRequest.setHtsCode(request.getHtsCode());
        // riskRequest.setCustomsValue(request.getCustomsValue());
        // riskRequest.setTransportMode(request.getTransportMode());
        // riskRequest.setCurrency(request.getCurrency());
        // riskRequest.setIsHazardous(request.getIsHazardous());
        // riskRequest.setIsRefrigerated(request.getIsRefrigerated());
        // riskRequest.setIsFragile(request.getIsFragile());

        // // Get risk assessment 
        // RiskAssessResponse riskResponse = riskAsessService.assessRisk(riskRequest);

        // Convert risk class from risk assessment to the standardized format
        String standardizedRiskLevel = convertRiskClassToInsuranceRiskLevel(request.getRiskClass());

        // Calculate insurance cost using the risk level from risk assessment
        BigDecimal insuranceCost = InsuranceRateCalculator.calculateInsuranceCost(
                request.getCustomsValue(),
                request.getTransportMode(),
                standardizedRiskLevel);

        // Get the rate used for calculation
        BigDecimal rate = InsuranceRateCalculator.calculateInsuranceRate(
                request.getTransportMode(),
                standardizedRiskLevel);
    
        // Calculate buffer for insured value
        BigDecimal buffer = request.getCustomsValue().multiply(BigDecimal.valueOf(InsuranceConstants.BUFFER_RATE));

        // Create response
        InsuranceCalculationResponse response = new InsuranceCalculationResponse();
        response.setTransportMode(request.getTransportMode());
        response.setHtsCode(request.getHtsCode());
        response.setCustomsValue(request.getCustomsValue());
        // response.setRiskLevel(riskResponse.getRiskClass()); // Use the risk class from risk assessment
        // response.setRiskIndex(riskResponse.getRiskIndex()); // Include the numeric risk index (0-100)
        response.setInsuranceRate(rate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP)); 
        response.setInsuranceCost(insuranceCost);
        response.setInsuredValue(insuranceCost.add(buffer));
        // response.setRiskFactors(riskResponse.getRiskFactors());
        // response.setRecommendation(riskResponse.getRecommendation());
        response.setCurrency(request.getCurrency() == null ? "USD" : request.getCurrency()); // Use requested currency or default to USD

        return response;
    }
    
    /**
     * Convert risk class from risk assessment to standardized risk level format.
     * With the new direct mapping to risk levels, this is mostly for safety.
     * 
     * @param riskClass The risk class from risk assessment
     * @return The standardized risk level
     */
    private String convertRiskClassToInsuranceRiskLevel(String riskClass) {
        // First try to convert to enum
        try {
            RiskLevel level = RiskLevel.valueOf(riskClass);
            // Return the name as is - we now directly use these risk levels
            return level.name();
        } catch (IllegalArgumentException e) {
            // If the string doesn't match the enum, try direct mapping
            if ("VERY_LOW".equals(riskClass) || "Very Low Risk".equals(riskClass)) {
                return InsuranceConstants.VERY_LOW;
            } else if ("LOW".equals(riskClass) || "Low Risk".equals(riskClass)) {
                return InsuranceConstants.LOW;
            } else if ("MEDIUM".equals(riskClass) || "Medium Risk".equals(riskClass)) {
                return InsuranceConstants.MEDIUM;
            } else if ("HIGH".equals(riskClass) || "High Risk".equals(riskClass)) {
                return InsuranceConstants.HIGH;
            } else if ("VERY_HIGH".equals(riskClass) || "Very High Risk".equals(riskClass)) {
                return InsuranceConstants.VERY_HIGH;
            } else {
                return InsuranceConstants.MEDIUM; // Default
            }
        }
    }
}
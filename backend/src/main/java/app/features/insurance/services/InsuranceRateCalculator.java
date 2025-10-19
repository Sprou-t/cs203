package app.features.insurance.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import app.features.insurance.configs.InsuranceConstants;
import app.features.insurance.configs.InsuranceConstants.RiskRateConfig;

/**
 * Helper class to calculate insurance rates based on transport mode and risk
 * level.
 */
public class InsuranceRateCalculator {

    /**
     * Calculate the insurance rate based on transport mode and risk level.
     * 
     * @param transportMode The mode of transportation (sea, air, land)
     * @param riskLevel     The risk level (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH) from RiskAssessment
     * @return The insurance rate as a decimal (e.g., 0.0025 for 0.25%)
     */
    public static BigDecimal calculateInsuranceRate(String transportMode, String riskLevel) {
        // Normalize transport mode to lowercase
        String normalizedMode = transportMode.toLowerCase();

        // Map the risk level to the standardized format 
        String standardizedRiskLevel = standardizeRiskLevel(riskLevel);

        // Get rates for the transport mode
        Map<String, RiskRateConfig> ratesByRisk = InsuranceConstants.INSURANCE_RATES_BY_MODE.get(normalizedMode);
        if (ratesByRisk == null) {
            // Default to standard rates if mode not found
            ratesByRisk = InsuranceConstants.STANDARD_INSURANCE_RATES;
        }

        // Get rate config for risk level
        RiskRateConfig rateConfig = ratesByRisk.get(standardizedRiskLevel);
        if (rateConfig == null) {
            // Default to medium risk if risk level not found
            rateConfig = ratesByRisk.get(InsuranceConstants.MEDIUM);
        }

        // Return the default rate for the risk level
        return BigDecimal.valueOf(rateConfig.getDefaultRate());
    }

    /**
     * Calculate the insurance cost based on item value, transport mode, and risk
     * level.
     * 
     * @param itemValue     The value of the items being insured
     * @param transportMode The mode of transportation (sea, air, land)
     * @param riskLevel     The risk level from RiskAssessment (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH)
     * @return The insurance cost
     */
    public static BigDecimal calculateInsuranceCost(BigDecimal itemValue, String transportMode, String riskLevel) {
        // Get the insurance rate
        BigDecimal rate = calculateInsuranceRate(transportMode, riskLevel);

        // Calculate base insurance cost (value * rate)
        BigDecimal baseCost = itemValue.multiply(rate);

        // Return total insurance cost (base + buffer)
        return baseCost.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Standardize risk level format to match the expected constants.
     * 
     * @param riskLevel The risk level from risk assessment or insurance
     * @return The standardized risk level for insurance calculations
     */
    private static String standardizeRiskLevel(String riskLevel) {
        if (riskLevel == null) {
            return InsuranceConstants.MEDIUM; // Default
        }
        
        // Check if it's already in our standard format
        if (riskLevel.equals(InsuranceConstants.VERY_LOW) || 
            riskLevel.equals(InsuranceConstants.LOW) || 
            riskLevel.equals(InsuranceConstants.MEDIUM) || 
            riskLevel.equals(InsuranceConstants.HIGH) ||
            riskLevel.equals(InsuranceConstants.VERY_HIGH)) {
            return riskLevel;
        }
        
        // Handle legacy risk levels (LOW_RISK, MEDIUM_RISK, HIGH_RISK)
        if (riskLevel.equals(InsuranceConstants.LOW_RISK)) {
            return InsuranceConstants.LOW;
        } else if (riskLevel.equals(InsuranceConstants.MEDIUM_RISK)) {
            return InsuranceConstants.MEDIUM;
        } else if (riskLevel.equals(InsuranceConstants.HIGH_RISK)) {
            return InsuranceConstants.HIGH;
        }
        
        // Handle risk level strings
        String upperRiskLevel = riskLevel.toUpperCase();
        if (upperRiskLevel.contains("VERY") && upperRiskLevel.contains("LOW")) {
            return InsuranceConstants.VERY_LOW;
        } else if (upperRiskLevel.contains("VERY") && upperRiskLevel.contains("HIGH")) {
            return InsuranceConstants.VERY_HIGH;
        } else if (upperRiskLevel.contains("LOW")) {
            return InsuranceConstants.LOW;
        } else if (upperRiskLevel.contains("MEDIUM")) {
            return InsuranceConstants.MEDIUM;
        } else if (upperRiskLevel.contains("HIGH")) {
            return InsuranceConstants.HIGH;
        }
        
        // Default
        return InsuranceConstants.MEDIUM;
    }
}
package app.features.insurance.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import app.features.insurance.configs.InsuranceConstants;
import app.features.insurance.configs.InsuranceConstants.RiskRateConfig;
import app.features.risk.entities.RiskClass;

/**
 * Helper class to calculate insurance rates based on transport mode and risk
 * level.
 */
public class InsuranceRateCalculator {

    /**
     * Calculate the insurance rate based on transport mode and risk level.
     * 
     * @param transportMode The mode of transportation (sea, air, land)
     * @param riskClass     The risk level (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH) from RiskAssessment
     * @return The insurance rate as a decimal (e.g., 0.0025 for 0.25%)
     */
    public static BigDecimal calculateInsuranceRate(String transportMode, String riskClass) {
        // Normalize transport mode to lowercase
        String normalizedMode = transportMode.toLowerCase();

        // Map the risk level to the standardized format
        String standardizedRiskClass = RiskClass.toRiskClassString(riskClass);

        // Get rates for the transport mode
        Map<String, RiskRateConfig> ratesByRisk = InsuranceConstants.INSURANCE_RATES_BY_MODE.get(normalizedMode);
        if (ratesByRisk == null) {
            // Default to standard rates if mode not found
            ratesByRisk = InsuranceConstants.STANDARD_INSURANCE_RATES;
        }

        // Get rate config for risk class
        RiskRateConfig rateConfig = ratesByRisk.get(standardizedRiskClass);
        if (rateConfig == null) {
            // Default to medium risk if risk class not found
            rateConfig = ratesByRisk.get(InsuranceConstants.MEDIUM);
        }

        // Return the default rate for the risk class
        return BigDecimal.valueOf(rateConfig.getDefaultRate());
    }

    /**
     * Calculate the insurance cost based on item value, transport mode, and risk
     * class.
     * 
     * @param itemValue     The value of the items being insured
     * @param transportMode The mode of transportation (sea, air, land)
     * @param riskClass     The risk class from RiskAssessment (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH)
     * @return The insurance cost
     */
    public static BigDecimal calculateInsuranceCost(BigDecimal itemValue, String transportMode, String riskClass) {
        // Get the insurance rate
        BigDecimal rate = calculateInsuranceRate(transportMode, riskClass);

        // Calculate base insurance cost (value * rate)
        BigDecimal baseCost = itemValue.multiply(rate);

        // Return total insurance cost (base + buffer)
        return baseCost.setScale(2, RoundingMode.HALF_UP);
    }
}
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
     * @param riskLevel     The risk level (LOW_RISK, MEDIUM_RISK, HIGH_RISK)
     * @return The insurance rate as a decimal (e.g., 0.0025 for 0.25%)
     */
    public static BigDecimal calculateInsuranceRate(String transportMode, String riskLevel) {
        // Normalize transport mode to lowercase
        String normalizedMode = transportMode.toLowerCase();

        // Get rates for the transport mode
        Map<String, RiskRateConfig> ratesByRisk = InsuranceConstants.INSURANCE_RATES_BY_MODE.get(normalizedMode);
        if (ratesByRisk == null) {
            // Default to sea transport if mode not found
            ratesByRisk = InsuranceConstants.SEA_INSURANCE_RATES;
        }

        // Get rate config for risk level
        RiskRateConfig rateConfig = ratesByRisk.get(riskLevel);
        if (rateConfig == null) {
            // Default to medium risk if risk level not found
            rateConfig = ratesByRisk.get("MEDIUM_RISK");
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
     * @param riskLevel     The risk level (LOW_RISK, MEDIUM_RISK, HIGH_RISK)
     * @return The insurance cost
     */
    public static BigDecimal calculateInsuranceCost(BigDecimal itemValue, String transportMode, String riskLevel) {
        // Get the insurance rate
        BigDecimal rate = calculateInsuranceRate(transportMode, riskLevel);

        // Calculate base insurance cost (value * rate)
        BigDecimal baseCost = itemValue.multiply(rate);

        // Add buffer based on risk level and transport mode
        BigDecimal buffer = calculateBuffer(itemValue, transportMode, riskLevel);

        // Return total insurance cost (base + buffer)
        return baseCost.add(buffer).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the buffer amount for insurance based on value, transport mode, and
     * risk.
     * 
     * @param itemValue     The value of the items being insured
     * @param transportMode The mode of transportation
     * @param riskLevel     The risk level
     * @return The buffer amount
     */
    private static BigDecimal calculateBuffer(BigDecimal itemValue, String transportMode, String riskLevel) {
        // Normalize transport mode to lowercase
        String normalizedMode = transportMode.toLowerCase();

        // Get rates for the transport mode
        Map<String, RiskRateConfig> ratesByRisk = InsuranceConstants.INSURANCE_RATES_BY_MODE.get(normalizedMode);
        if (ratesByRisk == null) {
            // Default to sea transport if mode not found
            ratesByRisk = InsuranceConstants.SEA_INSURANCE_RATES;
        }

        // Get rate config for risk level
        RiskRateConfig rateConfig = ratesByRisk.get(riskLevel);
        if (rateConfig == null) {
            // Default to medium risk if risk level not found
            rateConfig = ratesByRisk.get("MEDIUM_RISK");
        }

        // Calculate buffer (value * rate * buffer percentage)
        BigDecimal rate = BigDecimal.valueOf(rateConfig.getDefaultRate());
        BigDecimal bufferPercentage = BigDecimal.valueOf(rateConfig.getBuffer());

        return itemValue.multiply(rate).multiply(bufferPercentage).setScale(2, RoundingMode.HALF_UP);
    }
}
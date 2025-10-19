package app.features.insurance.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object for insurance calculation responses.
 */
public class InsuranceCalculationResponse {

    private String transportMode;
    private String htsCode;
    private BigDecimal customsValue;
    private String riskLevel; // e.g., "VERY_LOW", "LOW", "MEDIUM", "HIGH", "VERY_HIGH"
    private Integer riskIndex; // 0-100 risk score
    private BigDecimal insuranceRate; // As a percentage (e.g., 0.25%)
    private BigDecimal insuranceCost;
    private BigDecimal insuredValue; // Total insured value (item value + buffer)
    private String[] riskFactors; // e.g., ["HAZARDOUS_MATERIALS", "HIGH_VALUE"]
    private String recommendation; // e.g., "Standard insurance recommended"
    private String currency;

    // Getters and setters
    public String getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(String transportMode) {
        this.transportMode = transportMode;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public BigDecimal getCustomsValue() {
        return customsValue;
    }

    public void setCustomsValue(BigDecimal customsValue) {
        this.customsValue = customsValue;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public BigDecimal getInsuranceRate() {
        return insuranceRate;
    }

    public void setInsuranceRate(BigDecimal insuranceRate) {
        this.insuranceRate = insuranceRate;
    }

    public BigDecimal getInsuranceCost() {
        return insuranceCost;
    }

    public BigDecimal getInsuredValue() {
        return insuredValue;
    }

    public void setInsuredValue(BigDecimal insuredValue) {
        this.insuredValue = insuredValue;
    }

    public void setInsuranceCost(BigDecimal insuranceCost) {
        this.insuranceCost = insuranceCost;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getRiskIndex() {
        return riskIndex;
    }

    public void setRiskIndex(Integer riskIndex) {
        this.riskIndex = riskIndex;
    }

    public String[] getRiskFactors() {
        return riskFactors;
    }

    public void setRiskFactors(String[] riskFactors) {
        this.riskFactors = riskFactors;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}
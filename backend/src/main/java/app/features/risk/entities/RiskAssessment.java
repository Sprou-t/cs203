package app.features.risk.entities;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive risk assessment result with detailed scoring.
 * This class contains all the information about a risk assessment including
 * the score, level, identified risk factors, and recommendations.
 */
public class RiskAssessment {
    private int riskScore;
    private RiskClass riskClass;
    private List<DetectedRiskFactor> detectedRiskFactors;
    private List<String> recommendations;
    private BigDecimal recommendedInsuranceRate;
    private BigDecimal customsValue;
    private String currency;

    public RiskAssessment() {
        this.riskScore = 0;
        this.riskClass = RiskClass.VERY_LOW;
        this.detectedRiskFactors = new ArrayList<>();
        this.recommendations = new ArrayList<>();
    }

    /**
     * Add a detected risk factor to the assessment.
     *
     * @param riskFactor The risk factor that was detected
     */
    public void addDetectedRiskFactor(RiskFactor riskFactor, int riskIndex) {
        DetectedRiskFactor detectedFactor = new DetectedRiskFactor(riskFactor, riskIndex);
        this.detectedRiskFactors.add(detectedFactor);
        recalculateScore();
    }

    /**
     * Add a recommendation based on the risk assessment.
     *
     * @param recommendation A recommendation text
     */
    public void addRecommendation(String recommendation) {
        this.recommendations.add(recommendation);
    }

    /**
     * Recalculate the risk score based on detected risk factors.
     */
    private void recalculateScore() {
        double weightedSum = 0;
        double totalWeight = 0;

        for (DetectedRiskFactor factor : detectedRiskFactors) {
            weightedSum += factor.getRiskFactor().getWeight() * factor.getRiskIndex();
            totalWeight += factor.getRiskFactor().getWeight();
        }

        // If no risk factors, default to 0
        if (totalWeight > 0) {
            this.riskScore = (int) Math.round(weightedSum / totalWeight);
        } else {
            this.riskScore = 0;
        }

        // Update risk class based on new score
        this.riskClass = RiskClass.fromRiskIndex(this.riskScore);
    }

    // Getters and Setters

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
        this.riskClass = RiskClass.fromRiskIndex(riskScore);
    }

    public RiskClass getRiskClass() {
        return riskClass;
    }

    public void setRiskClass(RiskClass riskClass) {
        this.riskClass = riskClass;
    }

    public List<DetectedRiskFactor> getDetectedRiskFactors() {
        return detectedRiskFactors;
    }

    public void setDetectedRiskFactors(List<DetectedRiskFactor> detectedRiskFactors) {
        this.detectedRiskFactors = detectedRiskFactors;
        recalculateScore();
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public BigDecimal getRecommendedInsuranceRate() {
        return recommendedInsuranceRate;
    }

    public void setRecommendedInsuranceRate(BigDecimal recommendedInsuranceRate) {
        this.recommendedInsuranceRate = recommendedInsuranceRate;
    }

    public BigDecimal getCustomsValue() {
        return customsValue;
    }

    public void setCustomsValue(BigDecimal customsValue) {
        this.customsValue = customsValue;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * Inner class representing a detected risk factor with its impact level and
     * evidence.
     */
    public static class DetectedRiskFactor {
        private RiskFactor riskFactor;
        private int riskIndex; // 0-100 indicating the severity/impact of this risk factor

        public DetectedRiskFactor(RiskFactor riskFactor, int riskIndex) {
            this.riskFactor = riskFactor;
            this.riskIndex = riskIndex;
        }

        public RiskFactor getRiskFactor() {
            return riskFactor;
        }

        public void setRiskFactor(RiskFactor riskFactor) {
            this.riskFactor = riskFactor;
        }

        public int getRiskIndex() {
            return riskIndex;
        }

        public void setRiskIndex(int riskIndex) {
            this.riskIndex = riskIndex;
        }
    }
}
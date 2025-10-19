package app.features.risk.dto;

public class RiskAssessResponse {
    private int riskIndex; // 0-100

    private String riskClass; // "VERY_LOW", "LOW", "MEDIUM", "HIGH", "VERY_HIGH"

    private String[] riskFactors; // e.g., ["HAZARDOUS_MATERIALS", "HIGH_VALUE"]

    private String recommendation; // e.g., "Standard insurance recommended"
    
    public int getRiskIndex() {
        return riskIndex;
    }

    public void setRiskIndex(int riskIndex) {
        this.riskIndex = riskIndex;
    }

    public String getRiskClass() {
        return riskClass;
    }

    public void setRiskClass(String riskClass) {
        this.riskClass = riskClass;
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

package app.features.risk.dto;

import java.util.Map;

public class RiskAssessResponse {
    private int riskIndex; // 0-100

    private String riskClass; // "VERY_LOW", "LOW", "MEDIUM", "HIGH", "VERY_HIGH"

    private String[] riskFactors; // e.g., ["HAZARDOUS_MATERIALS", "HIGH_VALUE"]

    private Map<String, RiskFactorDetail> riskFactorDetails; // Map of risk factor codes to their details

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

    public Map<String, RiskFactorDetail> getRiskFactorDetails() {
        return riskFactorDetails;
    }

    public void setRiskFactorDetails(Map<String, RiskFactorDetail> riskFactorDetails) {
        this.riskFactorDetails = riskFactorDetails;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    /**
     * Inner class to represent detailed information about a risk factor.
     */
    public static class RiskFactorDetail {
        private String code;
        private String name;
        private String description;
        private String category;

        public RiskFactorDetail() {
            // Default constructor for JSON serialization
        }

        public RiskFactorDetail(String code, String name, String description, String category) {
            this.code = code;
            this.name = name;
            this.description = description;
            this.category = category;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }
    }
}

package app.features.risk.entities;

import app.features.insurance.configs.InsuranceConstants;

/**
 * Enumeration of risk levels.
 * Each level has a name, description, and threshold range.
 * Enhanced with more granular risk levels.
 */
public enum RiskClass {
    VERY_LOW("Very Low Risk", "Minimal risk requiring standard insurance", 0, 20),
    LOW("Low Risk", "Low risk requiring basic enhanced insurance", 21, 40),
    MEDIUM("Medium Risk", "Moderate risk requiring enhanced insurance", 41, 60),
    HIGH("High Risk", "High risk requiring comprehensive insurance", 61, 80),
    VERY_HIGH("Very High Risk", "Significant risk requiring comprehensive insurance and special handling", 81, 100);

    private final String displayName;
    private final String description;
    private final int lowerThreshold;
    private final int upperThreshold;

    RiskClass(String displayName, String description, int lowerThreshold, int upperThreshold) {
        this.displayName = displayName;
        this.description = description;
        this.lowerThreshold = lowerThreshold;
        this.upperThreshold = upperThreshold;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getLowerThreshold() {
        return lowerThreshold;
    }

    public int getUpperThreshold() {
        return upperThreshold;
    }

    /**
     * Determine the risk level based on a numeric score.
     *
     * @param score The numeric risk score (0-100)
     * @return The appropriate risk level
     */
    public static RiskClass fromRiskIndex(int score) {
        if (score <= VERY_LOW.upperThreshold) {
            return VERY_LOW;
        } else if (score <= LOW.upperThreshold) {
            return LOW;
        } else if (score <= MEDIUM.upperThreshold) {
            return MEDIUM;
        } else if (score <= HIGH.upperThreshold) {
            return HIGH;
        } else {
            return VERY_HIGH;
        }
    }

    /**
     * Convert the enum to a string format used in the existing system.
     *
     * @return String representation compatible with the existing system
     */
    public String toSystemValue() {
        return this.name() + "_RISK";
    }

    public String toString() {
        switch (this) {
            case VERY_LOW:
                return "VERY_LOW";
            case LOW:
                return "LOW";
            case MEDIUM:
                return "MEDIUM";
            case HIGH:
                return "HIGH";
            case VERY_HIGH:
                return "VERY_HIGH";
            default:
                return "UNKNOWN";
        }
    }

    /**
     * Convert a system risk string to RiskClass enum
     * @param riskString The risk string (e.g., "VERY_LOW_RISK", "LOW_RISK", etc.)
     * @return The corresponding RiskClass enum
     */
    public static RiskClass fromRiskString(String riskString) {
        if (riskString == null) {
            return MEDIUM;
        }
        
        switch (riskString.toUpperCase().replace(" ", "_")) {
            case "VERY_LOW":
            case "VERY_LOW_RISK":
                return VERY_LOW;
            case "LOW":
            case "LOW_RISK":
                return LOW;
            case "MEDIUM":
            case "MEDIUM_RISK":
                return MEDIUM;
            case "HIGH":
            case "HIGH_RISK":
                return HIGH;
            case "VERY_HIGH":
            case "VERY_HIGH_RISK":
                return VERY_HIGH;
            default:
                return MEDIUM; // Default to MEDIUM if unknown
        }
    }

    public static String toRiskClassString(String riskString) {
        switch (riskString.toUpperCase().replace(" ", "_")) {
            case "VERY_LOW":
            case "VERY_LOW_RISK":
                return InsuranceConstants.VERY_LOW;
            case "LOW":
            case "LOW_RISK":
                return InsuranceConstants.LOW;
            case "MEDIUM":
            case "MEDIUM_RISK":
                return InsuranceConstants.MEDIUM;
            case "HIGH":
            case "HIGH_RISK":
                return InsuranceConstants.HIGH;
            case "VERY_HIGH":
            case "VERY_HIGH_RISK":
                return InsuranceConstants.VERY_HIGH;
            default:
                return InsuranceConstants.MEDIUM; // Default to MEDIUM if unknown
        }
    }
}
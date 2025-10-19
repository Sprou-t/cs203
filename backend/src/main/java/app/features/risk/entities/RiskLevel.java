package app.features.risk.entities;

/**
 * Enumeration of risk levels.
 * Each level has a name, description, and threshold range.
 * Enhanced with more granular risk levels.
 */
public enum RiskLevel {
    VERY_LOW("Very Low Risk", "Minimal risk requiring standard insurance", 0, 20),
    LOW("Low Risk", "Low risk requiring basic enhanced insurance", 21, 40),
    MEDIUM("Medium Risk", "Moderate risk requiring enhanced insurance", 41, 60),
    HIGH("High Risk", "High risk requiring comprehensive insurance", 61, 80),
    VERY_HIGH("Very High Risk", "Significant risk requiring comprehensive insurance and special handling", 81, 100);

    private final String displayName;
    private final String description;
    private final int lowerThreshold;
    private final int upperThreshold;

    RiskLevel(String displayName, String description, int lowerThreshold, int upperThreshold) {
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
    public static RiskLevel fromScore(int score) {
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

    /**
     * Convert from system value string to RiskLevel enum.
     *
     * @param systemValue The system value string (e.g., "LOW_RISK")
     * @return The corresponding RiskLevel enum value
     */
    public static RiskLevel fromSystemValue(String systemValue) {
        if (systemValue == null) {
            return MEDIUM; // Default
        }

        String normalized = systemValue.replace("_RISK", "");
        try {
            return valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return MEDIUM; // Default
        }
    }
}
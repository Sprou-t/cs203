package app.features.risk.config;

/**
 * Enumeration of risk factor categories.
 * Used to organize risk factors by their source or nature.
 */
public enum RiskFactorCategory {
    PRODUCT_NATURE("Product Nature", "Risk related to the inherent nature of the product"),
    HANDLING_REQUIREMENT("Handling Requirement", "Risk related to special handling requirements"),
    TRANSPORT_MODE("Transport Mode", "Risk related to the mode of transportation"),
    GEOGRAPHIC("Geographic", "Risk related to countries or regions involved"),
    TRADE_ROUTE("Trade Route", "Risk related to specific trade routes"),
    REGULATORY("Regulatory", "Risk related to regulatory compliance"),
    VALUE("Value", "Risk related to the value of goods"),
    OTHER("Other", "Other risk factors not covered by other categories");

    private final String displayName;
    private final String description;

    RiskFactorCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
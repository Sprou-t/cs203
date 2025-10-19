package app.features.risk.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.features.risk.entities.RiskFactor;

/**
 * Configuration class that maintains all available risk factors for risk assessment.
 * This class follows the Singleton pattern to ensure consistent access to risk
 * factors.
 */
public class RiskFactorConfig {
    private static RiskFactorConfig instance;
    private final Map<String, RiskFactor> riskFactors;

    private RiskFactorConfig() {
        this.riskFactors = new HashMap<>();
        initializeRiskFactors();
    }

    /**
     * Get the singleton instance of the registry.
     *
     * @return The singleton instance
     */
    public static synchronized RiskFactorConfig getInstance() {
        if (instance == null) {
            instance = new RiskFactorConfig();
        }
        return instance;
    }

    /**
     * Get a risk factor by its code.
     *
     * @param code The unique code of the risk factor
     * @return The risk factor or null if not found
     */
    public RiskFactor getRiskFactor(String code) {
        return riskFactors.get(code);
    }

    /**
     * Get all risk factors in the registry.
     *
     * @return List of all risk factors
     */
    public List<RiskFactor> getAllRiskFactors() {
        return new ArrayList<>(riskFactors.values());
    }

    /**
     * Get all risk factors in a specific category.
     *
     * @param category The category to filter by
     * @return List of risk factors in the specified category
     */
    public List<RiskFactor> getRiskFactorsByCategory(RiskFactorCategory category) {
        List<RiskFactor> result = new ArrayList<>();
        for (RiskFactor factor : riskFactors.values()) {
            if (factor.getCategory() == category) {
                result.add(factor);
            }
        }
        return result;
    }

    /**
     * Initialize the registry with predefined risk factors.
     */
    private void initializeRiskFactors() {
        // Product Nature Risk Factors
        addRiskFactor("PROD_HAZARDOUS", "Hazardous Material",
                "Product contains or is classified as hazardous material",
                0.8, RiskFactorCategory.PRODUCT_NATURE);

        addRiskFactor("PROD_FRAGILE", "Fragile Item",
                "Product is fragile and requires special handling",
                0.6, RiskFactorCategory.PRODUCT_NATURE);

        addRiskFactor("PROD_PERISHABLE", "Perishable Goods",
                "Product is perishable with limited shelf life",
                0.7, RiskFactorCategory.PRODUCT_NATURE);

        addRiskFactor("PROD_LUXURY", "Luxury Item",
                "Product is a luxury item with high theft risk",
                0.6, RiskFactorCategory.PRODUCT_NATURE);

        // Handling Risk Factors
        addRiskFactor("HAND_REFRIGERATION", "Refrigeration Required",
                "Product requires temperature-controlled environment",
                0.7, RiskFactorCategory.HANDLING_REQUIREMENT);

        addRiskFactor("HAND_SPECIAL_PACKAGING", "Special Packaging",
                "Product requires special packaging",
                0.4, RiskFactorCategory.HANDLING_REQUIREMENT);

        // Transport Mode Risk Factors
        addRiskFactor("TRANS_SEA", "Sea Transport",
                "Risk associated with sea transport",
                0.5, RiskFactorCategory.TRANSPORT_MODE);

        addRiskFactor("TRANS_AIR", "Air Transport",
                "Risk associated with air transport",
                0.3, RiskFactorCategory.TRANSPORT_MODE);

        addRiskFactor("TRANS_LAND", "Land Transport",
                "Risk associated with land transport",
                0.4, RiskFactorCategory.TRANSPORT_MODE);

        addRiskFactor("TRANS_MULTIMODAL", "Multimodal Transport",
                "Risk associated with transfers between transport modes",
                0.6, RiskFactorCategory.TRANSPORT_MODE);

        // Geographic Risk Factors
        addRiskFactor("GEO_HIGH_RISK_REGION", "High-Risk Region",
                "Origin or destination is in a high-risk region",
                0.7, RiskFactorCategory.GEOGRAPHIC);

        addRiskFactor("GEO_POLITICAL_INSTABILITY", "Political Instability",
                "Region has political instability affecting shipping",
                0.8, RiskFactorCategory.GEOGRAPHIC);

        addRiskFactor("GEO_EXTREME_WEATHER", "Extreme Weather Risk",
                "Region is prone to extreme weather conditions",
                0.6, RiskFactorCategory.GEOGRAPHIC);

        // Value Risk Factors
        addRiskFactor("VAL_HIGH_VALUE", "High Total Value",
                "Total shipment value exceeds typical thresholds",
                0.5, RiskFactorCategory.VALUE);

        addRiskFactor("VAL_HIGH_DENSITY", "High Value Density",
                "High value relative to size/weight",
                0.6, RiskFactorCategory.VALUE);

        // Regulatory Risk Factors
        addRiskFactor("REG_RESTRICTED", "Restricted Item",
                "Item is subject to import/export restrictions",
                0.7, RiskFactorCategory.REGULATORY);

        addRiskFactor("REG_SPECIAL_LICENSE", "Special License Required",
                "Item requires special import/export licenses",
                0.6, RiskFactorCategory.REGULATORY);
    }

    /**
     * Helper method to add a risk factor to the registry.
     */
    private void addRiskFactor(String code, String name, String description, double weight,
            RiskFactorCategory category) {
        RiskFactor factor = new RiskFactor(code, name, description, weight, category);
        riskFactors.put(code, factor);
    }
}
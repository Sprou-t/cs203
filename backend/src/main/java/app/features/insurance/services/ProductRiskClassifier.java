package app.features.insurance.services;

import app.features.insurance.configs.InsuranceConstants;
import app.features.tariffs.entities.HtsCode;

/**
 * Helper class to classify products into risk categories based on HS codes.
 */
public class ProductRiskClassifier {

    /**
     * Classify a product into a risk category based on its HS code.
     * 
     * @param htsCode The HTS code object
     * @return The risk level: LOW_RISK, MEDIUM_RISK, or HIGH_RISK
     */
    public static String classifyProductRisk(HtsCode htsCode) {
        if (htsCode == null || htsCode.getHtsCode() == null || htsCode.getHtsCode().length() < 2) {
            return "MEDIUM_RISK"; // Default to medium risk if no valid HTS code
        }

        // Extract chapter (first 2 digits of HS code)
        String chapter = htsCode.getHtsCode().substring(0, 2);

        // Look up risk level in mapping
        String riskLevel = InsuranceConstants.HS_CHAPTER_RISK_MAPPING.get(chapter);

        // Default to medium risk if chapter not found in mapping
        if (riskLevel == null) {
            riskLevel = "MEDIUM_RISK";
        }

        // Override based on product attributes (from description or special handling)
        if (htsCode.getBriefDescription() != null) {
            String description = htsCode.getBriefDescription().toLowerCase();

            // Check for high-risk keywords
            if (description.contains("hazardous") ||
                    description.contains("fragile") ||
                    description.contains("perishable") ||
                    description.contains("valuable") ||
                    description.contains("luxury") ||
                    description.contains("dangerous")) {
                return "HIGH_RISK";
            }

            // Check for low-risk keywords
            if (description.contains("clothing") ||
                    description.contains("textile") ||
                    description.contains("furniture") ||
                    description.contains("plastic")) {
                return "LOW_RISK";
            }
        }

        return riskLevel;
    }

    /**
     * Classify product risk based on the string HS code and attributes.
     * 
     * @param htsCodeStr     The HS code as a string
     * @param isHazardous    Whether the product is hazardous
     * @param isFragile      Whether the product is fragile
     * @param isRefrigerated Whether the product requires refrigeration
     * @return The risk level: LOW_RISK, MEDIUM_RISK, or HIGH_RISK
     */
    public static String classifyProductRisk(String htsCodeStr, Boolean isHazardous, Boolean isFragile,
            Boolean isRefrigerated) {
        if (htsCodeStr == null || htsCodeStr.length() < 2) {
            return "MEDIUM_RISK"; // Default to medium risk if no valid HS code
        }

        // Extract chapter (first 2 digits of HS code)
        String chapter = htsCodeStr.substring(0, 2);

        // Look up risk level in mapping
        String riskLevel = InsuranceConstants.HS_CHAPTER_RISK_MAPPING.get(chapter);

        // Default to medium risk if chapter not found in mapping
        if (riskLevel == null) {
            riskLevel = "MEDIUM_RISK";
        }

        // Override based on product attributes
        if (Boolean.TRUE.equals(isHazardous) || Boolean.TRUE.equals(isFragile) || Boolean.TRUE.equals(isRefrigerated)) {
            return "HIGH_RISK";
        }

        return riskLevel;
    }
}
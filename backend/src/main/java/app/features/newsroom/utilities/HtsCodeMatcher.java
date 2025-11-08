package app.features.newsroom.utilities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for matching HTS codes between news articles and products.
 * Handles normalization of HTS codes that may have different formats.
 */
public class HtsCodeMatcher {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Normalize HTS code by removing dots, hyphens, and leading zeros.
     *
     * Examples:
     * - "2805.30" -> "280530"
     * - "08702" -> "8702"
     * - "8702.10.50" -> "87021050"
     *
     * @param code the HTS code to normalize
     * @return normalized HTS code
     */
    public static String normalize(String code) {
        if (code == null || code.isEmpty()) {
            return "";
        }

        return code.replace(".", "")
                   .replace("-", "")
                   .replaceFirst("^0+(?!$)", ""); // Remove leading zeros but keep at least one digit
    }

    /**
     * Check if a news HTS code matches a product HTS code using category prefix matching.
     *
     * Examples:
     * - newsCode="8702", productCode="8702105" -> true (category match)
     * - newsCode="2805.30", productCode="2805301" -> true (subcategory match)
     * - newsCode="8701", productCode="8702105" -> false (different category)
     *
     * @param newsCode HTS code from news article (may have dots)
     * @param productCode HTS code from product database (normalized, no dots/leading zeros)
     * @return true if the product code falls under the news code category
     */
    public static boolean matches(String newsCode, String productCode) {
        if (newsCode == null || productCode == null) {
            return false;
        }

        String normalizedNews = normalize(newsCode);
        String normalizedProduct = normalize(productCode);

        return normalizedProduct.startsWith(normalizedNews);
    }

    /**
     * Parse JSON array of HTS codes from NewsArticle.htsCodes field.
     *
     * Examples:
     * - "[\"8702\"]" -> ["8702"]
     * - "[\"2921.29\",\"2939.99\"]" -> ["2921.29", "2939.99"]
     * - null or "" -> []
     *
     * @param htsCodesJson JSON array string
     * @return list of HTS codes, or empty list if parsing fails
     */
    public static List<String> parseHtsCodes(String htsCodesJson) {
        if (htsCodesJson == null || htsCodesJson.trim().isEmpty()) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(htsCodesJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            // If parsing fails, return empty list
            return new ArrayList<>();
        }
    }

    /**
     * Find all news HTS codes that match the given product HTS code.
     *
     * Example:
     * - newsCodes=["8702", "8701", "2805.30"], productCode="8702105"
     *   -> ["8702"] (only 8702 matches)
     *
     * @param newsCodes list of HTS codes from news article
     * @param productCode HTS code from product
     * @return list of matching news codes
     */
    public static List<String> findMatches(List<String> newsCodes, String productCode) {
        if (newsCodes == null || productCode == null) {
            return new ArrayList<>();
        }

        return newsCodes.stream()
                .filter(newsCode -> matches(newsCode, productCode))
                .collect(Collectors.toList());
    }

    /**
     * Check if any news HTS codes match the product HTS code.
     *
     * @param newsCodes list of HTS codes from news article
     * @param productCode HTS code from product
     * @return true if at least one match is found
     */
    public static boolean hasAnyMatch(List<String> newsCodes, String productCode) {
        return !findMatches(newsCodes, productCode).isEmpty();
    }
}

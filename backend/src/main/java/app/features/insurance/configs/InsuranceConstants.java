package app.features.insurance.configs;

import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;

/**
 * Constants for insurance calculations based on transport mode and risk level.
 */
public class InsuranceConstants {

    // Sea transport insurance rates
    public static final Map<String, RiskRateConfig> SEA_INSURANCE_RATES = Map.of(
            "LOW_RISK", new RiskRateConfig(0.002, 0.003, 0.0025, 0.10,
                    Arrays.asList("clothing", "furniture", "toys", "paper", "wood products", "plastic goods")),
            "MEDIUM_RISK", new RiskRateConfig(0.003, 0.005, 0.004, 0.10,
                    Arrays.asList("electronics", "machinery", "appliances", "auto parts", "metal products")),
            "HIGH_RISK", new RiskRateConfig(0.005, 0.007, 0.006, 0.10,
                    Arrays.asList("hazardous chemicals", "perishables", "fragile goods", "glass", "artwork",
                            "antiques")));

    // Air transport insurance rates
    public static final Map<String, RiskRateConfig> AIR_INSURANCE_RATES = Map.of(
            "LOW_RISK", new RiskRateConfig(0.002, 0.003, 0.0025, 0.05,
                    Arrays.asList("clothing", "books", "non-fragile items", "paper goods", "textiles")),
            "MEDIUM_RISK", new RiskRateConfig(0.003, 0.005, 0.004, 0.08,
                    Arrays.asList("electronics", "medical supplies", "pharmaceuticals", "precision instruments")),
            "HIGH_RISK", new RiskRateConfig(0.005, 0.007, 0.006, 0.10,
                    Arrays.asList("fragile instruments", "luxury goods", "jewelry", "artwork")));

    // Land transport insurance rates
    public static final Map<String, RiskRateConfig> LAND_INSURANCE_RATES = Map.of(
            "LOW_RISK", new RiskRateConfig(0.001, 0.002, 0.0015, 0.05,
                    Arrays.asList("furniture", "packaged goods", "building materials", "textiles")),
            "MEDIUM_RISK", new RiskRateConfig(0.002, 0.003, 0.0025, 0.05,
                    Arrays.asList("consumer electronics", "appliances", "auto parts", "machinery")),
            "HIGH_RISK", new RiskRateConfig(0.003, 0.005, 0.004, 0.08,
                    Arrays.asList("hazardous materials", "perishables", "high-value goods", "fragile items")));

    // Default rates by transport mode
    public static final Map<String, Map<String, RiskRateConfig>> INSURANCE_RATES_BY_MODE = Map.of(
            "sea", SEA_INSURANCE_RATES,
            "air", AIR_INSURANCE_RATES,
            "land", LAND_INSURANCE_RATES);

    // HS Code chapter mapping to risk categories (first 2 digits of HS code)
    public static final Map<String, String> HS_CHAPTER_RISK_MAPPING = createHsChapterRiskMapping();

    private static Map<String, String> createHsChapterRiskMapping() {
        Map<String, String> mapping = new HashMap<>();

        // Low-risk categories
        for (String chapter : Arrays.asList(
                "01", "02", "03", "04", "05", // Live animals, animal products
                "06", "07", "08", "09", "10", "11", "12", "13", "14", // Vegetable products (non-perishable)
                "44", "45", "46", // Wood and wood products
                "50", "51", "52", "53", "54", "55", "56", "57", "58", "59", "60", "61", "62", "63", // Textiles
                "49", // Printed books, newspapers
                "94", "95", "96" // Furniture, toys, miscellaneous
        )) {
            mapping.put(chapter, "LOW_RISK");
        }

        // Medium-risk categories
        for (String chapter : Arrays.asList(
                "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", // Prepared foodstuffs
                "39", "40", // Plastics and rubber
                "64", "65", "66", "67", // Footwear, headgear
                "72", "73", "74", "75", "76", "77", "78", "79", "80", "81", // Base metals
                "82", "83", // Tools, base metal articles
                "84", "85", // Machinery, electrical equipment
                "86", "87", "88", "89", // Vehicles, aircraft, vessels
                "90", "91", "92" // Optical, photographic, precision instruments
        )) {
            mapping.put(chapter, "MEDIUM_RISK");
        }

        // High-risk categories
        for (String chapter : Arrays.asList(
                "25", "26", "27", // Mineral products
                "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", // Chemicals
                "41", "42", "43", // Leather goods
                "47", "48", // Pulp and paper
                "68", "69", "70", "71", // Stone, ceramics, glass, precious stones
                "93", // Arms and ammunition
                "97" // Art, collectibles
        )) {
            mapping.put(chapter, "HIGH_RISK");
        }

        return mapping;
    }

    /**
     * Configuration class for risk-based insurance rates.
     */
    public static class RiskRateConfig {
        private final double minRate;
        private final double maxRate;
        private final double defaultRate;
        private final double buffer;
        private final List<String> exampleProducts;

        public RiskRateConfig(double minRate, double maxRate, double defaultRate, double buffer,
                List<String> exampleProducts) {
            this.minRate = minRate;
            this.maxRate = maxRate;
            this.defaultRate = defaultRate;
            this.buffer = buffer;
            this.exampleProducts = exampleProducts;
        }

        public double getMinRate() {
            return minRate;
        }

        public double getMaxRate() {
            return maxRate;
        }

        public double getDefaultRate() {
            return defaultRate;
        }

        public double getBuffer() {
            return buffer;
        }

        public List<String> getExampleProducts() {
            return exampleProducts;
        }
    }
}
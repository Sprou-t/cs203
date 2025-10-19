package app.features.insurance.configs;

import java.util.Map;
import java.util.Arrays;
import java.util.List;

/**
 * Constants for insurance calculations based on transport mode and risk level.
 * Directly aligned with the risk levels from the risk assessment module.
 */
public class InsuranceConstants {
        
    public static final double BUFFER_RATE = 0.10; // 10% buffer for insured value

    // Risk levels matching the RiskLevel enum
    public static final String VERY_LOW = "VERY_LOW";
    public static final String LOW = "LOW";
    public static final String MEDIUM = "MEDIUM";
    public static final String HIGH = "HIGH";
    public static final String VERY_HIGH = "VERY_HIGH";

    // Legacy risk levels for backward compatibility
    public static final String LOW_RISK = "LOW_RISK";
    public static final String MEDIUM_RISK = "MEDIUM_RISK";
    public static final String HIGH_RISK = "HIGH_RISK";

    // Standard insurance rates (base rates)
    public static final Map<String, RiskRateConfig> STANDARD_INSURANCE_RATES = Map.of(
            VERY_LOW, new RiskRateConfig(0.001, 0.002, 0.0015,
                    Arrays.asList("clothing", "books", "non-perishable basic goods")), // 0.1% - 0.2%
            LOW, new RiskRateConfig(0.002, 0.004, 0.003,
                    Arrays.asList("furniture", "toys", "paper", "wood products", "plastic goods")), // 0.2% - 0.4%
            MEDIUM, new RiskRateConfig(0.004, 0.007, 0.005,
                    Arrays.asList("electronics", "machinery", "appliances", "auto parts", "metal products")), // 0.4% - 0.7%
            HIGH, new RiskRateConfig(0.007, 0.012, 0.009,
                    Arrays.asList("precision instruments", "pharmaceuticals", "some chemicals")), // 0.7% - 1.2%
            VERY_HIGH, new RiskRateConfig(0.012, 0.025, 0.0175,
                    Arrays.asList("hazardous chemicals", "perishables", "fragile goods", "artwork", "antiques"))); // 1.2% - 2.5%

    // Sea transport insurance rates
    public static final Map<String, RiskRateConfig> SEA_INSURANCE_RATES = Map.of(
            VERY_LOW, new RiskRateConfig(0.001, 0.002, 0.0015,
                    Arrays.asList("clothing", "non-perishable bulk goods")),
            LOW, new RiskRateConfig(0.002, 0.004, 0.003,
                    Arrays.asList("furniture", "toys", "paper", "wood products", "plastic goods")),
            MEDIUM, new RiskRateConfig(0.004, 0.007, 0.005,
                    Arrays.asList("electronics", "machinery", "appliances", "auto parts", "metal products")),
            HIGH, new RiskRateConfig(0.007, 0.012, 0.009,
                    Arrays.asList("precision instruments", "pharmaceuticals", "sensitive equipment")),
            VERY_HIGH, new RiskRateConfig(0.012, 0.025, 0.0175,
                    Arrays.asList("hazardous chemicals", "perishables", "fragile goods", "artwork", "antiques")));

    // Air transport insurance rates (slightly lower due to less transit time)
    public static final Map<String, RiskRateConfig> AIR_INSURANCE_RATES = Map.of(
            VERY_LOW, new RiskRateConfig(0.0008, 0.0018, 0.0013,
                    Arrays.asList("clothing", "books", "documents", "non-fragile items")),
            LOW, new RiskRateConfig(0.0018, 0.0035, 0.0025,
                    Arrays.asList("textiles", "packaged consumer goods", "paper products")),
            MEDIUM, new RiskRateConfig(0.0035, 0.0065, 0.0045,
                    Arrays.asList("electronics", "medical supplies", "pharmaceuticals", "precision instruments")),
            HIGH, new RiskRateConfig(0.0065, 0.011, 0.008,
                    Arrays.asList("sensitive electronics", "luxury goods", "medical equipment")),
            VERY_HIGH, new RiskRateConfig(0.011, 0.022, 0.015,
                    Arrays.asList("fragile instruments", "luxury jewelry", "artwork", "high-value pharmaceuticals")));

    // Land transport insurance rates
    public static final Map<String, RiskRateConfig> LAND_INSURANCE_RATES = Map.of(
            VERY_LOW, new RiskRateConfig(0.0007, 0.0015, 0.0012,
                    Arrays.asList("bulk non-perishable goods", "construction materials")),
            LOW, new RiskRateConfig(0.0015, 0.003, 0.0022,
                    Arrays.asList("furniture", "packaged goods", "building materials", "textiles")),
            MEDIUM, new RiskRateConfig(0.003, 0.006, 0.004,
                    Arrays.asList("consumer electronics", "appliances", "auto parts", "machinery")),
            HIGH, new RiskRateConfig(0.006, 0.01, 0.007,
                    Arrays.asList("medical equipment", "specialized machinery", "valuable metals")),
            VERY_HIGH, new RiskRateConfig(0.01, 0.02, 0.014,
                    Arrays.asList("hazardous materials", "perishables", "high-value goods", "fragile items")));

    // Default rates by transport mode
    public static final Map<String, Map<String, RiskRateConfig>> INSURANCE_RATES_BY_MODE = Map.of(
            "sea", SEA_INSURANCE_RATES,
            "air", AIR_INSURANCE_RATES,
            "land", LAND_INSURANCE_RATES,
            "standard", STANDARD_INSURANCE_RATES); // For cases where transport mode isn't recognized

    // Legacy risk level mapping from Risk Assessment module to old Insurance risk levels
    public static final Map<String, String> LEGACY_RISK_LEVEL_MAPPING = Map.of(
            VERY_LOW, LOW_RISK,
            LOW, LOW_RISK,
            MEDIUM, MEDIUM_RISK,
            HIGH, HIGH_RISK,
            VERY_HIGH, HIGH_RISK
    );

    /**
     * Configuration class for risk-based insurance rates.
     */
    public static class RiskRateConfig {
        private final double minRate;
        private final double maxRate;
        private final double defaultRate;
        private final List<String> exampleProducts;

        public RiskRateConfig(double minRate, double maxRate, double defaultRate,
                List<String> exampleProducts) {
            this.minRate = minRate;
            this.maxRate = maxRate;
            this.defaultRate = defaultRate;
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

        public List<String> getExampleProducts() {
            return exampleProducts;
        }
    }
}
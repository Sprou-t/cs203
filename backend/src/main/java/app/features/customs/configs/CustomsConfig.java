package app.features.customs.configs;

import java.math.BigDecimal;

/**
 * Constants for tariff calculations, including Merchandise Processing Fee rates
 * and other fixed values used in tariff calculations.
 */
public class CustomsConfig {
    /*
     * Merchandise Processing Fee (MPF) constants without considering the Manual
     * Surcharge Fee (3.93) from submitting in physical paper instead of
     * electronically.
     */
    public static final BigDecimal MPF_RATE = new BigDecimal("0.003464"); // 0.3464%
    public static final BigDecimal MPF_MINIMUM = new BigDecimal("32.71");
    public static final BigDecimal MPF_MAXIMUM = new BigDecimal("634.62");

    // Harbor Maintenance Fee (HMF) constant
    public static final BigDecimal HMF_RATE = new BigDecimal("0.00125"); // 0.125%

    private CustomsConfig() {
        // Prevent instantiation of this utility class
    }

}

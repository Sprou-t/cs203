package app.features.tariffs.config;

import java.math.BigDecimal;

/**
 * Constants for tariff calculations, including Merchandise Processing Fee rates
 * and other fixed values used in tariff calculations.
 */
public class TariffConstants {

    // Merchandise Processing Fee (MPF) constants
    public static final BigDecimal MPF_RATE = new BigDecimal("0.003464"); // 0.3464%
    public static final BigDecimal MPF_MINIMUM = new BigDecimal("32.71");
    public static final BigDecimal MPF_MAXIMUM = new BigDecimal("634.62");
    // Manual Surcharge to be implemented later
    public static final BigDecimal MPF_MANUAL_SURCHARGE = new BigDecimal("3.93");

    private TariffConstants() {
        // Prevent instantiation of this utility class
    }
}
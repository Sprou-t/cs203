package app.features.tariffs.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

final class DeterministicRateAdjuster {

    private static final double MIN_MULTIPLIER = 0.0;
    private static final double MAX_MULTIPLIER = 1.95;
    private static final double SPREAD = 0.20;

    private DeterministicRateAdjuster() {
        // Utility class
    }

    static boolean shouldAdjust(String importIso3, boolean usedFallback) {
        return usedFallback && importIso3 != null && !"USA".equalsIgnoreCase(importIso3);
    }

    static double computeMultiplier(String importIso3, String exportIso3, String htsCode, String rateTypeCode) {
        String key = String.join("|",
            safeUpper(importIso3),
            safeUpper(exportIso3),
            safe(htsCode),
            safeUpper(rateTypeCode)
        );

        double base = hashToUnitInterval(key);
        double delta = (base * 2.0) - 1.0; // [-1, 1]

        double multiplier = 1.0 + (delta * SPREAD);
        if (multiplier < MIN_MULTIPLIER) {
            multiplier = MIN_MULTIPLIER;
        } else if (multiplier > MAX_MULTIPLIER) {
            multiplier = MAX_MULTIPLIER;
        }

        return round(multiplier);
    }

    static BigDecimal apply(BigDecimal value, double multiplier) {
        if (value == null) {
            return null;
        }
        return value.multiply(BigDecimal.valueOf(multiplier)).setScale(4, RoundingMode.HALF_UP);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String safeUpper(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    private static double hashToUnitInterval(String key) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(key.getBytes(StandardCharsets.UTF_8));
            long value = 0;
            for (int i = 0; i < 8; i++) {
                value = (value << 8) | (hash[i] & 0xFF);
            }
            return (value + 0.5d) / Math.pow(2d, 64d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    private static double round(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }
}







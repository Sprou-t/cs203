package app.features.history.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Utility methods for calculation history operations.
 * Extracted from CalculationHistoryService to follow Single Responsibility Principle.
 */
public final class CalculationUtils {

    private CalculationUtils() {
        // Utility class - prevent instantiation
    }

    /**
     * Calculate percentage change between two periods (for long values).
     * Returns positive percentage for growth, negative for decline.
     * Returns null if previous period has no data (avoid division by zero).
     *
     * @param previousValue Value from previous period
     * @param currentValue  Value from current period
     * @return Percentage change rounded to 1 decimal place, or null if no previous data
     */
    public static BigDecimal calculatePercentageChange(long previousValue, long currentValue) {
        if (previousValue == 0) {
            // If no previous data, return null (frontend can show "N/A" or hide the change)
            return null;
        }

        BigDecimal previous = BigDecimal.valueOf(previousValue);
        BigDecimal current = BigDecimal.valueOf(currentValue);
        BigDecimal difference = current.subtract(previous);

        // Formula: ((current - previous) / previous) * 100
        return difference
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * Calculate percentage change between two periods (for BigDecimal values).
     * Returns positive percentage for growth, negative for decline.
     * Returns null if previous period has no data (avoid division by zero).
     *
     * @param previousValue Value from previous period
     * @param currentValue  Value from current period
     * @return Percentage change rounded to 1 decimal place, or null if no previous data
     */
    public static BigDecimal calculatePercentageChange(BigDecimal previousValue, BigDecimal currentValue) {
        if (previousValue == null || previousValue.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        BigDecimal difference = currentValue.subtract(previousValue);

        // Formula: ((current - previous) / previous) * 100
        return difference
                .divide(previousValue, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * Helper method to format time difference in human-readable format.
     *
     * @param dateTime The date/time to format
     * @return Human-readable time difference string (e.g., "5 minutes ago", "2 hours ago")
     */
    public static String formatTimeAgo(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(dateTime, now).toMinutes();

        if (minutes < 1)
            return "Just now";
        if (minutes < 60)
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";

        long hours = minutes / 60;
        if (hours < 24)
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";

        long days = hours / 24;
        if (days < 30)
            return days + " day" + (days > 1 ? "s" : "") + " ago";

        long months = days / 30;
        if (months < 12)
            return months + " month" + (months > 1 ? "s" : "") + " ago";

        long years = months / 12;
        return years + " year" + (years > 1 ? "s" : "") + " ago";
    }
}


package app.features.freight.models;

/**
 * Enum representing different modes of freight transport.
 * Eliminates magic strings and provides type safety.
 */
public enum TransportMode {
    SEA("sea"),
    AIR("air"),
    LAND("land"),
    RAIL("rail");

    private final String code;

    TransportMode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * Convert from string (case-insensitive) to enum.
     * 
     * @param mode The transport mode string
     * @return The corresponding TransportMode enum
     * @throws IllegalArgumentException if mode is invalid
     */
    public static TransportMode fromString(String mode) {
        if (mode == null || mode.trim().isEmpty()) {
            throw new IllegalArgumentException("Transport mode cannot be null or empty");
        }

        String normalizedMode = mode.trim().toUpperCase();
        try {
            return TransportMode.valueOf(normalizedMode);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid transport mode: " + mode + ". Valid options are: SEA, AIR, LAND, RAIL",
                    e);
        }
    }

    @Override
    public String toString() {
        return code;
    }
}

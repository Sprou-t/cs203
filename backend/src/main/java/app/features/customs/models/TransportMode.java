package app.features.customs.models;

/**
 * Enum representing transport modes for customs calculations.
 * Provides type safety and prevents invalid transport mode values.
 */
public enum TransportMode {
    SEA("sea"),
    AIR("air"),
    LAND("land"),
    RAIL("rail");

    private final String value;

    TransportMode(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Parse a string value to TransportMode.
     * Case-insensitive comparison.
     *
     * @param value The string value to parse
     * @return The corresponding TransportMode
     * @throws IllegalArgumentException if the value is invalid
     */
    public static TransportMode fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Transport mode cannot be null");
        }

        for (TransportMode mode : TransportMode.values()) {
            if (mode.value.equalsIgnoreCase(value)) {
                return mode;
            }
        }

        throw new IllegalArgumentException("Invalid transport mode: " + value);
    }

    /**
     * Check if this transport mode qualifies for Harbor Maintenance Fee (HMF).
     * HMF only applies to sea transport.
     *
     * @return true if HMF applies, false otherwise
     */
    public boolean qualifiesForHMF() {
        return this == SEA;
    }

    @Override
    public String toString() {
        return value;
    }
}

package app.features.freight.config;

/**
 * Constants for freight calculations, including transport rates, speeds,
 * emissions factors and surcharges.
 */
public class FreightConstants {

    // Default transport rates per kilometer per cubic meter (in USD)
    public static final double SEA_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG = 0.057; // Average value within $0.036 – $0.078 $/km/m3/kg
    public static final double AIR_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG = 0.217; // Average value within ~$0.162 – $0.272 $/km/m3/kg
    public static final double LAND_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG = 0.11; // Typical value (range: ~$0.11 $/km/m3/kg)
    public static final double RAIL_TRANSPORT_RATE_PER_KM_PER_M3_PER_KG = 0.0083; // Typical value (range: ~$0.0083 $/km/m3/kg)

    // Default transport speeds (km per day)
    public static final double SEA_TRANSPORT_SPEED = 800.0; // ~33 km/h
    public static final double AIR_TRANSPORT_SPEED = 9600.0; // ~400 km/h
    public static final double LAND_TRANSPORT_SPEED = 600.0; // ~25 km/h
    public static final double RAIL_TRANSPORT_SPEED = 1200.0; // ~50 km/h

    // CO2 emissions per ton-km (in kg)
    public static final double SEA_CO2_EMISSIONS = 0.015;
    public static final double AIR_CO2_EMISSIONS = 0.5;
    public static final double LAND_CO2_EMISSIONS = 0.06;
    public static final double RAIL_CO2_EMISSIONS = 0.03;

    // Surcharge rates
    public static final double HAZARDOUS_MATERIAL_SURCHARGE = 0.5; // 50% increase
    public static final double REFRIGERATED_SURCHARGE = 0.3; // 30% increase
    public static final double FRAGILE_SURCHARGE = 0.2; // 20% increase
    public static final double FUEL_SURCHARGE = 0.15; // 15% of base rate

    // Earth radius in kilometers (for distance calculations)
    public static final int EARTH_RADIUS = 6371;

    // Dimensional weight factors
    public static final double AIR_DIMENSIONAL_FACTOR = 167.0;
    public static final double OTHER_DIMENSIONAL_FACTOR = 333.0;

    // Minimum charges
    public static final double MINIMUM_BASE_RATE = 50.0;

    // Additional transit days
    public static final int SEA_ADDITIONAL_DAYS = 2;
    public static final int AIR_ADDITIONAL_DAYS = 1;
    public static final int LAND_ADDITIONAL_DAYS = 1;
    public static final int RAIL_ADDITIONAL_DAYS = 1;

    // weight surcharge
    public static final double SEA_WEIGHT_SURCHARGE_RATE = 0.01; // $0.10 per kg for sea
    public static final double AIR_WEIGHT_SURCHARGE_RATE = 0.1; // $1.00 per kg for air
    public static final double LAND_WEIGHT_SURCHARGE_RATE = 0.02; // $0.20 per kg for land
    public static final double RAIL_WEIGHT_SURCHARGE_RATE = 0.015; // $0.15 per kg

    private FreightConstants() {
        // Prevent instantiation of this utility class
    }
}
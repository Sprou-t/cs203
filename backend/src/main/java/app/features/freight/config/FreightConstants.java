package app.features.freight.config;

/**
 * Constants for freight calculations with component-based pricing.
 * Base Rate = Distance Component + Volume Component + Weight Component
 * Each component has minimum and maximum caps to prevent unrealistic costs.
 */
public class FreightConstants {

    // ==================== DISTANCE COMPONENT ====================
    // Fixed rate per kilometer (base transportation cost)
    // Reduced significantly to prevent distance from dominating costs
    public static final double SEA_RATE_PER_KM = 0.05; // $0.05 per km (reduced from $0.20)
    public static final double AIR_RATE_PER_KM = 0.15; // $0.15 per km (reduced from $0.70)
    public static final double LAND_RATE_PER_KM = 0.20; // $0.20 per km (reduced from $0.80)
    public static final double RAIL_RATE_PER_KM = 0.04; // $0.08 per km (reduced from $0.15)

    // ==================== VOLUME COMPONENT ====================
    // Rate per cubic meter (space utilization cost)
    public static final double SEA_RATE_PER_M3 = 15.0; // $15 per m³
    public static final double AIR_RATE_PER_M3 = 40.0; // $40 per m³
    public static final double LAND_RATE_PER_M3 = 50.0; // $50 per m³ (trucks have limited space)
    public static final double RAIL_RATE_PER_M3 = 10.0; // $10 per m³

    // ==================== WEIGHT COMPONENT ====================
    // Rate per kilogram (weight-based cost using chargeable weight)
    // Reduced to prevent weight from dominating the calculation
    public static final double SEA_RATE_PER_KG = 0.05; // $0.05 per kg (reduced from $0.10)
    public static final double AIR_RATE_PER_KG = 0.15; // $0.15 per kg (reduced from $0.30)
    public static final double LAND_RATE_PER_KG = 0.12; // $0.12 per kg (reduced from $0.25)
    public static final double RAIL_RATE_PER_KG = 0.05; // $0.05 per kg (reduced from $0.10)

    // ==================== FINAL FREIGHT CAPS ====================
    // Cap the TOTAL base freight cost (not individual components)
    // Caps should be high enough to allow distance to matter for cost
    // differentiation
    // but prevent extreme edge cases from causing unrealistic costs
    public static final double SEA_MAX_BASE_FREIGHT = 20000.0; // Max $20k for sea freight
    public static final double AIR_MAX_BASE_FREIGHT = 30000.0; // Max $30k for air freight
    public static final double LAND_MAX_BASE_FREIGHT = 25000.0; // Max $25k for land freight
    public static final double RAIL_MAX_BASE_FREIGHT = 18000.0; // Max $18k for rail freight

    // ==================== DIMENSIONAL WEIGHT ====================
    // Dimensional weight factors (kg/m³)
    // Reduced to be more reasonable for small/light shipments
    public static final double AIR_DIMENSIONAL_FACTOR = 167.0; // Industry standard for air
    public static final double SEA_DIMENSIONAL_FACTOR = 250.0; // Reduced from 1000 (more reasonable)
    public static final double LAND_DIMENSIONAL_FACTOR = 200.0; // Reduced from 333
    public static final double RAIL_DIMENSIONAL_FACTOR = 200.0; // Reduced from 333

    // ==================== SURCHARGES ====================
    // Percentage-based surcharges applied to base rate
    public static final double HAZARDOUS_MATERIAL_SURCHARGE = 0.25; // 25%
    public static final double REFRIGERATED_SURCHARGE = 0.20; // 20%
    public static final double FRAGILE_SURCHARGE = 0.15; // 15%
    public static final double FUEL_SURCHARGE = 0.15; // 15%

    // Surcharge caps
    public static final double MAX_SPECIAL_HANDLING_SURCHARGE = 10000.0;
    public static final double MAX_FUEL_SURCHARGE = 20000.0;

    // ==================== MINIMUM CHARGES ====================
    public static final double MINIMUM_TOTAL_FREIGHT_COST = 100.0;

    // ==================== TRANSPORT SPEEDS ====================
    // Default transport speeds (km per day) for transit time calculation
    public static final double SEA_TRANSPORT_SPEED = 800.0; // ~33 km/h
    public static final double AIR_TRANSPORT_SPEED = 9600.0; // ~400 km/h
    public static final double LAND_TRANSPORT_SPEED = 600.0; // ~25 km/h
    public static final double RAIL_TRANSPORT_SPEED = 1200.0; // ~50 km/h

    // Additional transit days for handling/customs
    public static final int SEA_ADDITIONAL_DAYS = 2;
    public static final int AIR_ADDITIONAL_DAYS = 1;
    public static final int LAND_ADDITIONAL_DAYS = 1;
    public static final int RAIL_ADDITIONAL_DAYS = 1;

    // ==================== CO2 EMISSIONS ====================
    // CO2 emissions per ton-km (in kg)
    public static final double SEA_CO2_EMISSIONS = 0.015;
    public static final double AIR_CO2_EMISSIONS = 0.5;
    public static final double LAND_CO2_EMISSIONS = 0.06;
    public static final double RAIL_CO2_EMISSIONS = 0.03;

    // ==================== OTHER ====================
    // Earth radius in kilometers (for distance calculations)
    public static final int EARTH_RADIUS = 6371;

    private FreightConstants() {
        // Prevent instantiation of this utility class
    }
}
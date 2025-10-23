package app.utilities.constants;

/**
 * Contains API-related constants used across the application
 */
public final class ApiConstants {

    // Prevent instantiation
    private ApiConstants() {
    }

    // API Endpoints
    public static final String API_BASE_PATH = "/api";
    public static final String API_VERSION_V1 = "/v1";
    public static final String GEOCODING_API_URL = "https://maps.googleapis.com/maps/api/geocode/json";

    // Controller Base Paths
    public static final String BASE_PATH = API_BASE_PATH + API_VERSION_V1;
    public static final String CURRENCY_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/currency";
    public static final String FREIGHT_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/freight";
    public static final String INSURANCE_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/insurance";
    public static final String TARIFF_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/tariffs";
    public static final String CUSTOMS_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/customs";
    public static final String RISK_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/risk";
    public static final String DISCOVERY_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/discovery";

    // Response Messages
    public static final String SUCCESS_MESSAGE = "Operation completed successfully";
    public static final String VALIDATION_ERROR = "Validation failed";
    public static final String UNAUTHORIZED_ERROR = "Authentication required";

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // JWT
    public static final long JWT_EXPIRATION_TIME_MS = 86400000; // 24 hours
    public static final String JWT_TOKEN_PREFIX = "Bearer ";
    public static final String JWT_HEADER_STRING = "Authorization";
}

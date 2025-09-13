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

    // Controller Base Paths
    public static final String CURRENCY_CONTROLLER_BASE_PATH = API_BASE_PATH + API_VERSION_V1 + "/currency";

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

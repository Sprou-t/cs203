package app.utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for controller-related operations like error handling
 */
@Component
public class ControllerUtils {
    
    private static final Logger log = LoggerFactory.getLogger(ControllerUtils.class);
    
    /**
     * Handles runtime exceptions in controllers and returns appropriate HTTP responses
     * 
     * @param e The RuntimeException to handle
     * @return ResponseEntity with error details and appropriate HTTP status
     */
    public static ResponseEntity<Map<String, Object>> handleControllerException(RuntimeException e) {
        log.error("An error occurred in controller: {}", e.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("error", e.getClass().getSimpleName());
        error.put("message", e.getMessage());
        error.put("timestamp", System.currentTimeMillis());

        // Determine appropriate HTTP status based on error message
        if (e.getMessage().contains("User with ID") || e.getMessage().contains("Clerk user ID")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        if (e.getMessage().contains("not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        if (e.getMessage().contains("not authenticated") || e instanceof SecurityException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        if (e.getMessage().contains("access denied") || e.getMessage().contains("unauthorized")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        if (e.getMessage().contains("invalid") || e.getMessage().contains("bad request")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    /**
     * Creates a standardized success response
     * 
     * @param message Success message
     * @param data Data to include in response
     * @return ResponseEntity with success details
     */
    public static ResponseEntity<Map<String, Object>> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        if (data != null) {
            response.put("data", data);
        }
        return ResponseEntity.ok(response);
    }
    
    /**
     * Creates a standardized success response without data
     * 
     * @param message Success message
     * @return ResponseEntity with success details
     */
    public static ResponseEntity<Map<String, Object>> createSuccessResponse(String message) {
        return createSuccessResponse(message, null);
    }
}

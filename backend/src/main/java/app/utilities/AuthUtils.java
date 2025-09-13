package app.utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utility class for authentication-related operations
 */
@Component
public class AuthUtils {
    
    private static final Logger log = LoggerFactory.getLogger(AuthUtils.class);
    
    /**
     * Extracts the Clerk user ID from the current JWT authentication context
     * 
     * @return The Clerk user ID from the JWT token
     * @throws SecurityException if user is not authenticated or authentication type is invalid
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new SecurityException("User not authenticated");
        }
        
        // Get JWT token to extract Clerk user ID
        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            String clerkUserId = jwt.getSubject(); // Clerk user ID
            log.debug("Retrieved Clerk user ID from JWT: {}", clerkUserId);
            return clerkUserId;
        }
        
        throw new SecurityException("Invalid authentication type");
    }

    /**
     * Extracts the user email from the current JWT authentication context
     * 
     * @return The user email from the JWT token, or "unknown@clerk.dev" if not available
     * @throws SecurityException if user is not authenticated
     */
    public static String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new SecurityException("User not authenticated");
        }
        
        // Get JWT token to extract user email
        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            String email = jwt.getClaimAsString("email");
            return email != null ? email : "unknown@clerk.dev";
        }
        
        return "unknown@clerk.dev";
    }
    
    /**
     * Checks if the current user is authenticated with a valid JWT token
     * 
     * @return true if user is authenticated with JWT, false otherwise
     */
    public static boolean isAuthenticated() {
        try {
            getCurrentUserId();
            return true;
        } catch (SecurityException e) {
            return false;
        }
    }
}

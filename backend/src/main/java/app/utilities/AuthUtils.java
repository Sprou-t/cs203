package app.utilities;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Utility class for authentication-related operations
 * Handles user identification, role extraction, and permission checks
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
    
    /**
     * Extracts the Clerk user ID directly from a JWT token
     * 
     * @param jwt The JWT token
     * @return The Clerk user ID from the JWT token
     */
    public static String getClerkUserId(Jwt jwt) {
        return jwt.getSubject();
    }
    
    /**
     * Extract role from JWT token (from Clerk publicMetadata)
     * 
     * @return The user's role (USER, ADMIN, or SUPERADMIN)
     */
    @SuppressWarnings("unchecked")
    public static String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            return "USER"; // Default role if not authenticated
        }
        
        return getCurrentUserRole(jwt);
    }
    
    /**
     * Extract role from JWT token (from Clerk publicMetadata)
     * 
     * @param jwt The JWT token
     * @return The user's role (USER, ADMIN, or SUPERADMIN)
     */
    @SuppressWarnings("unchecked")
    public static String getCurrentUserRole(Jwt jwt) {
        // Clerk puts publicMetadata in JWT token
        Object publicMetadataObj = jwt.getClaim("public_metadata");
        if (publicMetadataObj instanceof Map) {
            Map<String, Object> publicMetadata = (Map<String, Object>) publicMetadataObj;
            if (publicMetadata.containsKey("role")) {
                String role = (String) publicMetadata.get("role");
                log.debug("Retrieved role from JWT: {}", role);
                return role;
            }
        }
        
        return "USER"; // Default role
    }
    
    /**
     * Check if user has specific role
     * 
     * @param role The role to check
     * @return true if user has the specified role
     */
    public static boolean hasRole(String role) {
        return getCurrentUserRole().equals(role);
    }
    
    /**
     * Check if user is USER
     * 
     * @return true if user has USER role
     */
    public static boolean isUser() {
        return "USER".equals(getCurrentUserRole());
    }
    
    /**
     * Check if user is ADMIN or SUPERADMIN
     * 
     * @return true if user has ADMIN or SUPERADMIN role
     */
    public static boolean isAdmin() {
        String role = getCurrentUserRole();
        return "ADMIN".equals(role) || "SUPERADMIN".equals(role);
    }
    
    /**
     * Check if user is ADMIN or SUPERADMIN (from JWT)
     * 
     * @param jwt The JWT token
     * @return true if user has ADMIN or SUPERADMIN role
     */
    public static boolean isAdmin(Jwt jwt) {
        String role = getCurrentUserRole(jwt);
        return "ADMIN".equals(role) || "SUPERADMIN".equals(role);
    }
    
    /**
     * Check if user is SUPERADMIN
     * 
     * @return true if user has SUPERADMIN role
     */
    public static boolean isSuperAdmin() {
        return "SUPERADMIN".equals(getCurrentUserRole());
    }
    
    /**
     * Check if user is SUPERADMIN (from JWT)
     * 
     * @param jwt The JWT token
     * @return true if user has SUPERADMIN role
     */
    public static boolean isSuperAdmin(Jwt jwt) {
        return "SUPERADMIN".equals(getCurrentUserRole(jwt));
    }
    
    /**
     * Check if user has permission to perform action
     * SUPERADMIN can do everything
     * ADMIN can do everything except superadmin duties
     * USER has basic permissions
     * 
     * @param permission The permission to check
     * @return true if user has the permission
     */
    public static boolean hasPermission(String permission) {
        String role = getCurrentUserRole();
        
        return switch (permission) {
            // USER permissions (everyone can do)
            case "USE_CALCULATOR", "SAVE_CALCULATIONS", "VIEW_NEWS", "COMMENT_NEWS" -> true;
            
            // ADMIN permissions (ADMIN + SUPERADMIN)
            case "MANAGE_TARIFFS", "CRUD_HTS_CODES", "CREATE_ANNOUNCEMENTS", 
                 "MODERATE_COMMENTS", "APPLY_FOR_SUPERADMIN" -> 
                "ADMIN".equals(role) || "SUPERADMIN".equals(role);
            
            // SUPERADMIN only permissions
            case "APPROVE_APPLICATIONS", "MANAGE_USERS", "SYSTEM_MAINTENANCE" -> 
                "SUPERADMIN".equals(role);
            
            default -> false;
        };
    }
}

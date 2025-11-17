package app.exceptions;

/**
 * Exception thrown when a user attempts to access a resource they don't own or have permission for.
 * Used for authorization failures.
 */
public class AccessDeniedException extends RuntimeException {
    
    public AccessDeniedException(String message) {
        super(message);
    }
    
    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}


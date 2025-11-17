package app.exceptions;

/**
 * Exception thrown when user-related operations fail due to invalid user data.
 * Replaces generic RuntimeException for user validation errors.
 */
public class InvalidUserException extends RuntimeException {
    
    public InvalidUserException(String message) {
        super(message);
    }
    
    public InvalidUserException(String message, Throwable cause) {
        super(message, cause);
    }
}


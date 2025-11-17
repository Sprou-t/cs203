package app.exceptions;

/**
 * Exception thrown when a calculation request contains invalid data or violates business rules.
 * Used instead of IllegalArgumentException for business logic violations.
 */
public class InvalidCalculationRequestException extends RuntimeException {
    
    public InvalidCalculationRequestException(String message) {
        super(message);
    }
    
    public InvalidCalculationRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}


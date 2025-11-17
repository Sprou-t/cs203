package app.features.intelligence.services.exceptions;

/**
 * Exception thrown when streaming is aborted.
 * Extracted from CheapestRouteDiscoveryService.
 */
public class StreamingAbortedException extends RuntimeException {
    public StreamingAbortedException(Throwable cause) {
        super(cause != null ? cause.getMessage() : "Streaming aborted", cause);
    }
}


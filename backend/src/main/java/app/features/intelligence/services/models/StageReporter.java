package app.features.intelligence.services.models;

/**
 * Functional interface for reporting discovery stages.
 * Extracted from CheapestRouteDiscoveryService.
 */
@FunctionalInterface
public interface StageReporter {
    void report(int step, int total, String message);
}


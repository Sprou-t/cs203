package app.features.intelligence.services.models;

import app.features.intelligence.dto.CheapestRouteDiscoveryResponse.ScenarioResult;

/**
 * Outcome of evaluating a scenario combination.
 * Extracted from CheapestRouteDiscoveryService.
 */
public class ScenarioEvaluationOutcome {
    private final CandidateCombination combination;
    private final ScenarioResult result;
    private final String errorMessage;

    private ScenarioEvaluationOutcome(
            CandidateCombination combination,
            ScenarioResult result,
            String errorMessage) {
        this.combination = combination;
        this.result = result;
        this.errorMessage = errorMessage;
    }

    public static ScenarioEvaluationOutcome success(CandidateCombination combination, ScenarioResult result) {
        return new ScenarioEvaluationOutcome(combination, result, null);
    }

    public static ScenarioEvaluationOutcome failure(CandidateCombination combination, Exception ex) {
        String message = ex != null && ex.getMessage() != null
                ? ex.getMessage()
                : "Unknown error during scenario evaluation";
        return new ScenarioEvaluationOutcome(combination, null, message);
    }

    public boolean isSuccess() {
        return result != null;
    }

    public CandidateCombination getCombination() {
        return combination;
    }

    public ScenarioResult getResult() {
        return result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}


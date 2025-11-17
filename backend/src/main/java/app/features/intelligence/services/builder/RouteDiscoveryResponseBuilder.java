package app.features.intelligence.services.builder;

import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse.ScenarioResult;
import app.features.intelligence.services.models.DiscoveryContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service for building route discovery responses.
 * Extracted from CheapestRouteDiscoveryService to follow Single Responsibility Principle.
 */
@Service
public class RouteDiscoveryResponseBuilder {
    
    private static final int MAX_RESULTS = 20;
    
    /**
     * Build the final response from evaluated scenarios.
     * 
     * @param request Original discovery request
     * @param context Discovery context
     * @param evaluated List of evaluated scenario results
     * @param shortlistedCount Number of scenarios that were evaluated
     * @param totalCombinations Total number of combinations that were considered
     * @return Complete discovery response
     */
    public CheapestRouteDiscoveryResponse buildResponse(
            CheapestRouteDiscoveryRequest request,
            DiscoveryContext context,
            List<ScenarioResult> evaluated,
            int shortlistedCount,
            int totalCombinations) {
        
        List<ScenarioResult> sorted = new ArrayList<>(evaluated);
        sorted.sort(Comparator.comparing(ScenarioResult::getTotalLandedCost));
        
        List<ScenarioResult> finalResults = selectFinalResults(sorted);
        
        // Mark best option
        finalResults.forEach(result -> result.setBestOption(false));
        if (!finalResults.isEmpty()) {
            finalResults.get(0).setBestOption(true);
        }
        
        CheapestRouteDiscoveryResponse response = new CheapestRouteDiscoveryResponse();
        response.setImportIso3(request.getImportIso3());
        response.setHtsCode(request.getHtsCode());
        response.setCustomsValue(context.getCustomsValue());
        response.setQuantity(context.getQuantity());
        response.setQuantity2(context.getQuantity2());
        response.setScenarios(finalResults);
        response.setEvaluatedScenarios(shortlistedCount);
        response.setTruncated(shortlistedCount < totalCombinations);
        return response;
    }
    
    /**
     * Select final results from sorted list.
     * Returns top MAX_RESULTS, plus worst case if more than MAX_RESULTS exist.
     * 
     * @param sorted Sorted list of scenario results
     * @return Final list of results to return
     */
    private List<ScenarioResult> selectFinalResults(List<ScenarioResult> sorted) {
        if (sorted.size() <= MAX_RESULTS) {
            return new ArrayList<>(sorted);
        } else if (sorted.isEmpty()) {
            return new ArrayList<>();
        } else {
            List<ScenarioResult> finalResults = new ArrayList<>(sorted.subList(0, MAX_RESULTS));
            ScenarioResult worstCase = sorted.get(sorted.size() - 1);
            finalResults.add(worstCase);
            return finalResults;
        }
    }
}


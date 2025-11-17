package app.features.intelligence.services.models;

import java.util.List;

/**
 * Result of discovery preparation phase.
 * Contains context, all combinations, and shortlisted combinations.
 * Extracted from CheapestRouteDiscoveryService.
 */
public class DiscoveryPreparation {
    private final DiscoveryContext context;
    private final List<CandidateCombination> combinations;
    private final List<CandidateCombination> shortlist;

    public DiscoveryPreparation(
            DiscoveryContext context,
            List<CandidateCombination> combinations,
            List<CandidateCombination> shortlist) {
        this.context = context;
        this.combinations = List.copyOf(combinations);
        this.shortlist = List.copyOf(shortlist);
    }

    public DiscoveryContext getContext() {
        return context;
    }

    public List<CandidateCombination> getShortlist() {
        return shortlist;
    }

    public int getTotalCombinationCount() {
        return combinations.size();
    }
}


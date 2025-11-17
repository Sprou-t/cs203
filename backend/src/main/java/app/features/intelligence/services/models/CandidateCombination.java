package app.features.intelligence.services.models;

import app.features.tariffs.entities.TariffMeasure;

import java.math.BigDecimal;

/**
 * Represents a candidate combination of export country and transport mode.
 * Extracted from CheapestRouteDiscoveryService.
 */
public record CandidateCombination(
        String exportIso3,
        String transportMode,
        TariffMeasure referenceMeasure,
        double distanceKm,
        BigDecimal freightEstimate,
        BigDecimal customsEstimate,
        BigDecimal insuranceEstimate,
        BigDecimal heuristicScore,
        int preferenceRank) {
}

package app.features.intelligence.services;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import app.features.coordinate.CoordinateDTO;
import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse.ScenarioResult;
import app.features.intelligence.dto.CheapestRouteProgressEvent;
import app.features.intelligence.services.builder.CandidateBuilderService;
import app.features.intelligence.services.builder.RouteDiscoveryResponseBuilder;
import app.features.intelligence.services.cache.RouteDiscoveryCacheService;
import app.features.intelligence.services.evaluator.ScenarioEvaluatorService;
import app.features.intelligence.services.exceptions.StreamingAbortedException;
import app.features.intelligence.services.models.*;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;
import app.features.coordinate.services.CoordinateService;
import app.features.intelligence.config.TradeLaneHeuristicsProvider;

@Service
public class CheapestRouteDiscoveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CheapestRouteDiscoveryService.class);
    private static final BigDecimal ONE_POINT_ONE = BigDecimal.valueOf(1.10);

    private final TariffMeasureRepository tariffMeasureRepository;
    private final CoordinateService coordinateService;
    private final TradeLaneHeuristicsProvider heuristicsProvider;
    private final CountryRepository countryRepository;
    
    // Extracted services
    private final RouteDiscoveryCacheService cacheService;
    private final CandidateBuilderService candidateBuilderService;
    private final ScenarioEvaluatorService scenarioEvaluatorService;
    private final RouteDiscoveryResponseBuilder responseBuilder;

    public CheapestRouteDiscoveryService(
            TariffMeasureRepository tariffMeasureRepository,
            CoordinateService coordinateService,
            TradeLaneHeuristicsProvider heuristicsProvider,
            CountryRepository countryRepository,
            RouteDiscoveryCacheService cacheService,
            CandidateBuilderService candidateBuilderService,
            ScenarioEvaluatorService scenarioEvaluatorService,
            RouteDiscoveryResponseBuilder responseBuilder) {
        this.tariffMeasureRepository = tariffMeasureRepository;
        this.coordinateService = coordinateService;
        this.heuristicsProvider = heuristicsProvider;
        this.countryRepository = countryRepository;
        this.cacheService = cacheService;
        this.candidateBuilderService = candidateBuilderService;
        this.scenarioEvaluatorService = scenarioEvaluatorService;
        this.responseBuilder = responseBuilder;
    }

    @Transactional
    public CheapestRouteDiscoveryResponse discover(CheapestRouteDiscoveryRequest request) {
        DiscoveryPreparation preparation = prepareDiscovery(request, null);
        List<ScenarioResult> evaluated = scenarioEvaluatorService.evaluateShortlist(
                preparation.getShortlist(), preparation.getContext());
        return responseBuilder.buildResponse(
                request,
                preparation.getContext(),
                evaluated,
                preparation.getShortlist().size(),
                preparation.getTotalCombinationCount());
    }

    @Transactional
    public void discoverStream(CheapestRouteDiscoveryRequest request, SseEmitter emitter) {
        StageReporter stageReporter = (step, total, message) -> {
            try {
                emitter.send(SseEmitter.event()
                        .name("stage")
                        .data(CheapestRouteProgressEvent.stage(message, step, total)));
            } catch (IOException ioEx) {
                throw new StreamingAbortedException(ioEx);
            }
        };

        DiscoveryPreparation preparation;
        try {
            emitter.send(SseEmitter.event()
                    .name("preparing")
                    .data(CheapestRouteProgressEvent.preparing(
                            "Building candidate shortlist...")));

            preparation = prepareDiscovery(request, stageReporter);
            emitter.send(SseEmitter.event()
                    .name("started")
                    .data(CheapestRouteProgressEvent.started(
                            preparation.getShortlist().size(),
                            preparation.getTotalCombinationCount(),
                            request)));
        } catch (StreamingAbortedException aborted) {
            LOGGER.debug("Cheapest route discovery streaming aborted during preparation: {}",
                    aborted.getMessage());
            emitter.completeWithError(aborted.getCause() != null ? aborted.getCause() : aborted);
            return;
        } catch (IOException ioEx) {
            LOGGER.debug("Client closed discovery stream before start: {}", ioEx.getMessage());
            emitter.completeWithError(ioEx);
            return;
        } catch (Exception ex) {
            handleStreamingError(emitter, ex);
            return;
        }

        List<ScenarioResult> aggregated = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger completed = new AtomicInteger();

        try {
            scenarioEvaluatorService.evaluateShortlistDetailed(
                    preparation.getShortlist(), 
                    preparation.getContext(), 
                    outcome -> {
                        int current = completed.incrementAndGet();
                        try {
                            if (outcome.isSuccess()) {
                                aggregated.add(outcome.getResult());
                                emitter.send(SseEmitter.event()
                                        .name("scenario")
                                        .data(CheapestRouteProgressEvent.scenarioEvaluated(
                                                outcome.getResult(),
                                                current,
                                                preparation.getShortlist().size())));
                            } else {
                                emitter.send(SseEmitter.event()
                                        .name("scenario-error")
                                        .data(CheapestRouteProgressEvent.scenarioFailed(
                                                outcome.getCombination().exportIso3(),
                                                outcome.getCombination().transportMode(),
                                                outcome.getErrorMessage(),
                                                current,
                                                preparation.getShortlist().size())));
                            }
                        } catch (IOException ioEx) {
                            throw new StreamingAbortedException(ioEx);
                        }
                    }, 
                    true);

            CheapestRouteDiscoveryResponse finalResponse = responseBuilder.buildResponse(
                    request,
                    preparation.getContext(),
                    aggregated,
                    preparation.getShortlist().size(),
                    preparation.getTotalCombinationCount());

            emitter.send(SseEmitter.event()
                    .name("completed")
                    .data(CheapestRouteProgressEvent.completed(finalResponse)));
            emitter.complete();
        } catch (StreamingAbortedException aborted) {
            LOGGER.debug("Cheapest route discovery streaming aborted: {}", aborted.getMessage());
            emitter.completeWithError(aborted.getCause() != null ? aborted.getCause() : aborted);
        } catch (Exception ex) {
            handleStreamingError(emitter, ex);
        }
    }

    private DiscoveryPreparation prepareDiscovery(CheapestRouteDiscoveryRequest request, StageReporter stageReporter) {
        final int totalStages = 5;
        int stageIndex = 0;

        // Get cached tariff measures
        List<TariffMeasure> measures = cacheService.getCachedTariffMeasures(
                request.getImportIso3(), 
                request.getHtsCode(),
                () -> List.copyOf(tariffMeasureRepository.findByHtsCodeAndImportCountry(
                        request.getHtsCode(), request.getImportIso3())));
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Tariff measures ready (%d entries)".formatted(measures.size()));

        DiscoveryContext context = DiscoveryContext.fromRequest(request);

        // Get cached countries
        List<app.features.tariffs.entities.Country> allCountries = cacheService.getCachedCountries(
                () -> List.copyOf(countryRepository.findAll()));
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Loaded country directory (%d countries)".formatted(allCountries.size()));

        // Build export candidates
        Map<String, ExportCandidate> exportCandidates = candidateBuilderService.buildExportCandidates(
                request.getImportIso3(), measures, context, allCountries);

        if (exportCandidates.isEmpty()) {
            throw new IllegalStateException("Unable to derive export candidates for HTS " + request.getHtsCode());
        }

        // Get cached import coordinates
        CoordinateDTO importCoordinate = cacheService.getCachedCoordinate(
                request.getImportIso3(),
                () -> coordinateService.getCoordinateByCountryIso3(request.getImportIso3()))
                .orElseThrow(() -> new IllegalStateException(
                        "Coordinates not available for import country " + request.getImportIso3()));

        // Get cached preferred exports
        List<String> preferredExports = cacheService.getCachedPreferredExports(
                request.getImportIso3(),
                () -> List.copyOf(heuristicsProvider.getPreferredExports(request.getImportIso3())));
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Loaded trade-lane heuristics (%d preferred partners)".formatted(preferredExports.size()));
        
        List<String> shippingModes = candidateBuilderService.normalizeShippingModes(request.getShippingModes());
        Set<String> excluded = candidateBuilderService.toUpperCaseSet(request.getExcludedExportCountries());

        // Build combinations
        List<CandidateCombination> combinations = candidateBuilderService.buildCombinations(
                exportCandidates.values(), 
                shippingModes, 
                importCoordinate, 
                context, 
                preferredExports, 
                excluded,
                iso3 -> cacheService.getCachedCoordinate(iso3, 
                        () -> coordinateService.getCoordinateByCountryIso3(iso3)));
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Generated %d candidate combinations".formatted(combinations.size()));

        if (combinations.isEmpty()) {
            throw new IllegalStateException("No viable export & shipping combinations found for discovery request");
        }

        // Shortlist candidates
        int maxToEvaluate = Math.min(50, Math.max(1, context.getMaxEvaluations()));
        List<CandidateCombination> shortlisted = shortlistCandidates(combinations, maxToEvaluate);
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Shortlisted top %d candidates (of %d)".formatted(shortlisted.size(), combinations.size()));

        LOGGER.info("Evaluating top {} of {} combinations (shortlisted by heuristic scores)",
                shortlisted.size(), combinations.size());

        return new DiscoveryPreparation(context, combinations, shortlisted);
    }
    
    /**
     * Shortlist candidates based on max evaluations and cost threshold.
     * Preserves preference hierarchy while allowing cost-based filtering.
     */
    private List<CandidateCombination> shortlistCandidates(List<CandidateCombination> combinations, int maxEvaluations) {
        if (combinations.isEmpty()) {
            return combinations;
        }

        BigDecimal bestScore = combinations.get(0).heuristicScore();
        BigDecimal threshold = bestScore.multiply(ONE_POINT_ONE); // Allow 10% tolerance

        List<CandidateCombination> shortlisted = new ArrayList<>();
        for (CandidateCombination combo : combinations) {
            // Take up to maxEvaluations preferred candidates
            // PLUS any additional candidates within 10% of best cost
            if (shortlisted.size() < maxEvaluations ||
                    combo.heuristicScore().compareTo(threshold) <= 0) {
                shortlisted.add(combo);
            } else {
                // Once we exceed maxEvaluations AND cost threshold, stop
                break;
            }
        }
        return shortlisted;
    }

    private void reportStage(StageReporter reporter, int step, int total, String message) {
        if (reporter != null) {
            reporter.report(step, total, message);
        }
    }

    private void handleStreamingError(SseEmitter emitter, Exception ex) {
        LOGGER.error("Failed to stream cheapest route discovery", ex);
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(CheapestRouteProgressEvent.error(ex.getMessage())));
        } catch (IOException ioEx) {
            LOGGER.debug("Unable to emit discovery error event: {}", ioEx.getMessage());
        }
        emitter.completeWithError(ex);
    }
}

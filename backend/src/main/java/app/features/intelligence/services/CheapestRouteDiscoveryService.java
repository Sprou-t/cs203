package app.features.intelligence.services;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import app.features.customs.configs.CustomsConfig;
import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.services.CustomsCalculationService;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.FreightCalculationService;
import app.features.freight.services.FreightRateCalculator;
import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.insurance.services.InsuranceCalculationService;
import app.features.insurance.services.InsuranceRateCalculator;
import app.features.intelligence.config.TradeLaneHeuristicsProvider;
import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse.ScenarioResult;
import app.features.intelligence.dto.CheapestRouteProgressEvent;
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.entities.RiskClass;
import app.features.risk.services.RiskAssessService;
import app.features.risk.services.RiskClassificationService;
import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;
import app.features.tariffs.services.TariffCalculatorService;
import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.services.CoordinateService;
import app.features.freight.services.DistanceCalculator;

@Service
public class CheapestRouteDiscoveryService {

    private final RiskClassificationService riskClassificationService;

    private static final Logger LOGGER = LoggerFactory.getLogger(CheapestRouteDiscoveryService.class);
    private static final List<String> DEFAULT_SHIPPING_MODES = List.of("sea", "air", "land");
    private static final BigDecimal BIG_DECIMAL_HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ONE_POINT_ONE = BigDecimal.valueOf(1.10);
    private static final Duration DEFAULT_CACHE_TTL = Duration.ofMinutes(15);

    private final TariffMeasureRepository tariffMeasureRepository;
    private final TariffCalculatorService tariffCalculatorService;
    private final CustomsCalculationService customsCalculationService;
    private final FreightCalculationService freightCalculationService;
    private final InsuranceCalculationService insuranceCalculationService;
    private final CoordinateService coordinateService;
    private final TradeLaneHeuristicsProvider heuristicsProvider;
    private final CountryRepository countryRepository;
    private final RiskAssessService riskAssessService;

    private final ConcurrentMap<String, CacheEntry<List<TariffMeasure>>> tariffMeasureCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<List<app.features.tariffs.entities.Country>>> countryCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<Optional<CoordinateDTO>>> coordinateCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<List<String>>> preferredExportsCache = new ConcurrentHashMap<>();

    public CheapestRouteDiscoveryService(
            TariffMeasureRepository tariffMeasureRepository,
            TariffCalculatorService tariffCalculatorService,
            CustomsCalculationService customsCalculationService,
            FreightCalculationService freightCalculationService,
            InsuranceCalculationService insuranceCalculationService,
            CoordinateService coordinateService,
            TradeLaneHeuristicsProvider heuristicsProvider,
            CountryRepository countryRepository,
            RiskAssessService riskAssessService,
            RiskClassificationService riskClassificationService) {
        this.tariffMeasureRepository = tariffMeasureRepository;
        this.tariffCalculatorService = tariffCalculatorService;
        this.customsCalculationService = customsCalculationService;
        this.freightCalculationService = freightCalculationService;
        this.insuranceCalculationService = insuranceCalculationService;
        this.coordinateService = coordinateService;
        this.heuristicsProvider = heuristicsProvider;
        this.countryRepository = countryRepository;
        this.riskAssessService = riskAssessService;
        this.riskClassificationService = riskClassificationService;
    }

    @Transactional
    public CheapestRouteDiscoveryResponse discover(CheapestRouteDiscoveryRequest request) {
        DiscoveryPreparation preparation = prepareDiscovery(request, null);
        List<ScenarioResult> evaluated = evaluateShortlist(preparation.shortlist(), preparation.context());
        return buildResponse(
                request,
                preparation.context(),
                evaluated,
                preparation.shortlist().size(),
                preparation.totalCombinationCount());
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
                            preparation.shortlist().size(),
                            preparation.totalCombinationCount(),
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
            evaluateShortlistDetailed(preparation.shortlist(), preparation.context(), outcome -> {
                int current = completed.incrementAndGet();
                try {
                    if (outcome.isSuccess()) {
                        aggregated.add(outcome.result());
                        emitter.send(SseEmitter.event()
                                .name("scenario")
                                .data(CheapestRouteProgressEvent.scenarioEvaluated(
                                        outcome.result(),
                                        current,
                                        preparation.shortlist().size())));
                    } else {
                        emitter.send(SseEmitter.event()
                                .name("scenario-error")
                                .data(CheapestRouteProgressEvent.scenarioFailed(
                                        outcome.combination().exportIso3(),
                                        outcome.combination().transportMode(),
                                        outcome.errorMessage(),
                                        current,
                                        preparation.shortlist().size())));
                    }
                } catch (IOException ioEx) {
                    throw new StreamingAbortedException(ioEx);
                }
            }, true);

            CheapestRouteDiscoveryResponse finalResponse = buildResponse(
                    request,
                    preparation.context(),
                    aggregated,
                    preparation.shortlist().size(),
                    preparation.totalCombinationCount());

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

        List<TariffMeasure> measures = getCachedTariffMeasures(request.getImportIso3(), request.getHtsCode());
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Tariff measures ready (%d entries)".formatted(measures.size()));

        DiscoveryContext context = DiscoveryContext.fromRequest(request);

        List<app.features.tariffs.entities.Country> allCountries = getCachedCountries();
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Loaded country directory (%d countries)".formatted(allCountries.size()));

        Map<String, ExportCandidate> exportCandidates = buildExportCandidates(
                request.getImportIso3(), measures, context, allCountries);

        if (exportCandidates.isEmpty()) {
            throw new IllegalStateException("Unable to derive export candidates for HTS " + request.getHtsCode());
        }

        CoordinateDTO importCoordinate = getCachedCoordinate(request.getImportIso3())
                .orElseThrow(() -> new IllegalStateException(
                        "Coordinates not available for import country " + request.getImportIso3()));

        List<String> preferredExports = getCachedPreferredExports(request.getImportIso3());
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Loaded trade-lane heuristics (%d preferred partners)".formatted(preferredExports.size()));
        List<String> shippingModes = normaliseShippingModes(request.getShippingModes());
        Set<String> excluded = toUpperCaseSet(request.getExcludedExportCountries());

        List<CandidateCombination> combinations = buildCombinations(
                exportCandidates.values(), shippingModes, importCoordinate, context, preferredExports, excluded);
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Generated %d candidate combinations".formatted(combinations.size()));

        if (combinations.isEmpty()) {
            throw new IllegalStateException("No viable export & shipping combinations found for discovery request");
        }

        int maxToEvaluate = Math.min(50, Math.max(1, context.getMaxEvaluations()));
        List<CandidateCombination> shortlisted;
        if (combinations.size() <= maxToEvaluate) {
            shortlisted = new ArrayList<>(combinations);
        } else {
            shortlisted = new ArrayList<>(combinations.subList(0, maxToEvaluate));
        }
        reportStage(stageReporter, ++stageIndex, totalStages,
                "Shortlisted top %d candidates (of %d)".formatted(shortlisted.size(), combinations.size()));

        LOGGER.info("Evaluating top {} of {} combinations (shortlisted by heuristic scores)",
                    shortlisted.size(), combinations.size());

        return new DiscoveryPreparation(context, combinations, shortlisted);
    }

    private CheapestRouteDiscoveryResponse buildResponse(
            CheapestRouteDiscoveryRequest request,
            DiscoveryContext context,
            List<ScenarioResult> evaluated,
            int shortlistedCount,
            int totalCombinations) {

        List<ScenarioResult> sorted = new ArrayList<>(evaluated);
        sorted.sort(Comparator.comparing(ScenarioResult::getTotalLandedCost));

        int maxResults = 20;
        List<ScenarioResult> finalResults;
        if (sorted.size() <= maxResults) {
            finalResults = new ArrayList<>(sorted);
        } else if (sorted.isEmpty()) {
            finalResults = new ArrayList<>();
        } else {
            finalResults = new ArrayList<>(sorted.subList(0, maxResults));
            ScenarioResult worstCase = sorted.get(sorted.size() - 1);
            finalResults.add(worstCase);
        }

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

    private Map<String, ExportCandidate> buildExportCandidates(
            String importIso3,
            List<TariffMeasure> measures,
            DiscoveryContext context,
            List<app.features.tariffs.entities.Country> allCountries) {

        Map<String, List<TariffMeasure>> measuresByCountry = new HashMap<>();
        for (TariffMeasure measure : measures) {
            String exportIso = measure.getAgreement().getExportCountry().getIso3();
            measuresByCountry.computeIfAbsent(exportIso, k -> new ArrayList<>()).add(measure);
        }

        // Build candidates for ALL countries (except import country itself)
        Map<String, ExportCandidate> exportCandidates = new HashMap<>();
        for (app.features.tariffs.entities.Country country : allCountries) {
            String exportIso = country.getIso3();

            // Skip if this is the import country itself
            if (exportIso.equalsIgnoreCase(importIso3)) {
                continue;
            }

            ExportCandidate candidate = new ExportCandidate(exportIso);

            // If tariff measures exist for this country, consider them
            List<TariffMeasure> countryMeasures = measuresByCountry.get(exportIso);
            if (countryMeasures != null && !countryMeasures.isEmpty()) {
                for (TariffMeasure measure : countryMeasures) {
                    candidate.considerMeasure(measure, context);
                }
            } else {
                // No tariff measures = 0% duty (free trade)
                candidate.setDutyFree();
            }

            exportCandidates.put(exportIso, candidate);
        }

        return exportCandidates;
    }

    private List<String> normaliseShippingModes(List<String> shippingModes) {
        if (shippingModes == null || shippingModes.isEmpty()) {
            return DEFAULT_SHIPPING_MODES;
        }
        return shippingModes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());
    }

    private Set<String> toUpperCaseSet(List<String> values) {
        if (values == null || values.isEmpty()) {
            return Set.of();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private List<CandidateCombination> buildCombinations(
            Collection<ExportCandidate> exportCandidates,
            List<String> shippingModes,
            CoordinateDTO importCoordinate,
            DiscoveryContext context,
            List<String> preferredExports,
            Set<String> excludedExports) {

        List<CandidateCombination> combinations = exportCandidates.parallelStream()
                .filter(candidate -> !excludedExports.contains(candidate.getExportIso3()))
                .flatMap(candidate -> {
                    Optional<CoordinateDTO> exportCoordinateOpt = getCachedCoordinate(candidate.getExportIso3());
                    if (exportCoordinateOpt.isEmpty()) {
                        LOGGER.warn("Skipping export {} due to missing coordinates (geocoding failed)",
                                candidate.getExportIso3());
                        return Stream.empty();
                    }

                    CoordinateDTO exportCoordinate = exportCoordinateOpt.get();
                    double distanceKm = DistanceCalculator.calculateDistance(
                            exportCoordinate.getLatitude(), exportCoordinate.getLongitude(),
                            importCoordinate.getLatitude(), importCoordinate.getLongitude());

                    return shippingModes.stream().map(mode -> {
                        BigDecimal freightEstimate = estimateFreightCost(mode, context, distanceKm);
                        BigDecimal customsEstimate = estimateCustomsFees(mode, context.getCustomsValue());
                        BigDecimal insuranceEstimate = estimateInsuranceCost(mode, context);
                        BigDecimal totalEstimate = candidate.getDutyEstimate()
                                .add(freightEstimate)
                                .add(customsEstimate)
                                .add(insuranceEstimate);

                        int preferenceRank = preferenceRank(preferredExports, candidate.getExportIso3());

                        return new CandidateCombination(
                                candidate.getExportIso3(),
                                mode,
                                candidate.getRepresentativeMeasure(),
                                distanceKm,
                                freightEstimate,
                                customsEstimate,
                                insuranceEstimate,
                                totalEstimate,
                                preferenceRank);
                    });
                })
                .collect(Collectors.toCollection(ArrayList::new));

        combinations.sort(Comparator
                .comparingInt(CandidateCombination::preferenceRank)
                .thenComparing(CandidateCombination::heuristicScore));
        return combinations;
    }

    private int preferenceRank(List<String> preferredExports, String exportIso3) {
        if (preferredExports == null || preferredExports.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        int index = preferredExports.indexOf(exportIso3);
        return index >= 0 ? index : Integer.MAX_VALUE;
    }

    private BigDecimal estimateFreightCost(String transportMode, DiscoveryContext context, double distanceKm) {
        BigDecimal baseRate = FreightRateCalculator.calculateBaseRate(transportMode, distanceKm,
                context.getVolumeCubicMeters(), context.getWeightKg());
        BigDecimal weightSurcharge = FreightRateCalculator.calculateWeightSurcharge(
                transportMode,
                context.getWeightKg(),
                context.getVolumeCubicMeters());
        BigDecimal specialHandling = FreightRateCalculator.calculateSpecialHandlingSurcharge(
                baseRate,
                context.getIsHazardous(),
                context.getIsRefrigerated(),
                context.getIsFragile());
        BigDecimal fuel = FreightRateCalculator.calculateFuelSurcharge(baseRate);
        return baseRate.add(weightSurcharge).add(specialHandling).add(fuel).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal estimateCustomsFees(String transportMode, BigDecimal customsValue) {
        BigDecimal mpf = customsValue.multiply(CustomsConfig.MPF_RATE).setScale(2, RoundingMode.HALF_UP);
        if (mpf.compareTo(CustomsConfig.MPF_MINIMUM) < 0) {
            mpf = CustomsConfig.MPF_MINIMUM;
        } else if (mpf.compareTo(CustomsConfig.MPF_MAXIMUM) > 0) {
            mpf = CustomsConfig.MPF_MAXIMUM;
        }
        BigDecimal hmf = "sea".equalsIgnoreCase(transportMode)
                ? customsValue.multiply(CustomsConfig.HMF_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);
        return mpf.add(hmf);
    }

    private BigDecimal estimateInsuranceCost(String transportMode, DiscoveryContext context) {
        int riskIndex = riskClassificationService.classifyProductRisk(context.getHtsCode());
        riskIndex += riskClassificationService.classifyCountryRisk("", context.getImportIso3()); // "" for export
                                                                                                 // country as it's
                                                                                                 // unknown at this
                                                                                                 // stage
        riskIndex /= 2;
        RiskClass riskClass = RiskClass.fromRiskIndex(riskIndex);

        return InsuranceRateCalculator.calculateInsuranceCost(context.getCustomsValue(), transportMode,
                riskClass.toString());
    }

    private List<CandidateCombination> shortlistCandidates(List<CandidateCombination> combinations,
            int maxEvaluations) {
        if (combinations.isEmpty()) {
            return combinations;
        }

        // DON'T re-sort! Combinations are already sorted by (preferenceRank,
        // heuristicScore)
        // from buildCombinations(). Re-sorting by cost alone discards preference
        // hierarchy,
        // leading to unrealistic routes (e.g., AFG, BHS) dominating over preferred
        // partners
        // (e.g., CAN, MEX). Instead, filter while preserving the existing
        // multi-criteria order.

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

    private List<ScenarioResult> evaluateShortlist(List<CandidateCombination> shortlist, DiscoveryContext context) {
        List<ScenarioResult> results = new ArrayList<>();
        evaluateShortlistDetailed(shortlist, context, outcome -> {
            if (outcome.isSuccess()) {
                results.add(outcome.result());
            }
        }, false);
        return results;
    }

    private void evaluateShortlistDetailed(
            List<CandidateCombination> shortlist,
            DiscoveryContext context,
            Consumer<ScenarioEvaluationOutcome> listener,
            boolean parallel) {
        if (!parallel || shortlist.size() <= 1) {
            for (CandidateCombination combination : shortlist) {
                ScenarioEvaluationOutcome outcome = evaluateCombinationSafely(combination, context);
                if (listener != null) {
                    listener.accept(outcome);
                }
            }
            return;
        }

        int poolSize = Math.min(shortlist.size(), Math.max(2, Runtime.getRuntime().availableProcessors()));
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        try {
            List<CompletableFuture<Void>> futures = new ArrayList<>(shortlist.size());
            for (CandidateCombination combination : shortlist) {
                futures.add(CompletableFuture.runAsync(() -> {
                    ScenarioEvaluationOutcome outcome = evaluateCombinationSafely(combination, context);
                    if (listener != null) {
                        listener.accept(outcome);
                    }
                }, executor));
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            executor.shutdown();
        }
    }

    private ScenarioEvaluationOutcome evaluateCombinationSafely(
            CandidateCombination combination,
            DiscoveryContext context) {
        try {
            ScenarioResult scenarioResult = evaluateCombination(combination, context);
            return ScenarioEvaluationOutcome.success(combination, scenarioResult);
        } catch (Exception ex) {
            LOGGER.warn("Failed to evaluate combination {} -> {} ({}): {}",
                    combination.exportIso3(), context.getImportIso3(), combination.transportMode(),
                    ex.getMessage());
            return ScenarioEvaluationOutcome.failure(combination, ex);
        }
    }

    private ScenarioResult evaluateCombination(CandidateCombination combination, DiscoveryContext context) {
        CalculateTariffRequest tariffRequest = new CalculateTariffRequest();
        tariffRequest.setImportIso3(context.getImportIso3());
        tariffRequest.setExportIso3(combination.exportIso3());
        tariffRequest.setHtsCode(context.getHtsCode());
        tariffRequest.setCustomsValue(context.getCustomsValue());
        tariffRequest.setQuantity(context.getQuantity());
        tariffRequest.setQuantity2(context.getQuantity2());

        CalculateTariffResponse tariffResponse = tariffCalculatorService.calculate(tariffRequest);

        CustomsCalculationRequest customsRequest = new CustomsCalculationRequest();
        customsRequest.setImportIso3(context.getImportIso3());
        customsRequest.setExportIso3(combination.exportIso3());
        customsRequest.setHtsCode(context.getHtsCode());
        customsRequest.setCustomsValue(context.getCustomsValue());
        customsRequest.setTransportMode(combination.transportMode());
        CustomsCalculationResponse customsResponse = customsCalculationService.calculateCustoms(customsRequest);

        RiskAssessRequest riskRequest = new RiskAssessRequest();
        riskRequest.setImportIso3(context.getImportIso3());
        riskRequest.setExportIso3(combination.exportIso3());
        riskRequest.setHtsCode(context.getHtsCode());
        riskRequest.setTransportMode(combination.transportMode());
        riskRequest.setCustomsValue(context.getCustomsValue());
        riskRequest.setIsHazardous(context.getIsHazardous());
        riskRequest.setIsRefrigerated(context.getIsRefrigerated());
        riskRequest.setIsFragile(context.getIsFragile());
        RiskAssessResponse riskResponse = riskAssessService
                .assessRisk(riskRequest);

        FreightCalculationRequest freightRequest = new FreightCalculationRequest();
        freightRequest.setImportIso3(context.getImportIso3());
        freightRequest.setExportIso3(combination.exportIso3());
        freightRequest.setTransportMode(combination.transportMode());
        freightRequest.setWeightKg(context.getWeightKg());
        freightRequest.setVolumeCubicMeters(context.getVolumeCubicMeters());
        freightRequest.setRiskClass(riskResponse.getRiskClass());
        freightRequest.setIsHazardous(context.getIsHazardous());
        freightRequest.setIsRefrigerated(context.getIsRefrigerated());
        freightRequest.setIsFragile(context.getIsFragile());
        FreightCalculationResponse freightResponse = freightCalculationService
                .calculateFreightForDistance(freightRequest, combination.distanceKm());

        InsuranceCalculationRequest insuranceRequest = new InsuranceCalculationRequest();
        insuranceRequest.setImportIso3(context.getImportIso3());
        insuranceRequest.setExportIso3(combination.exportIso3());
        insuranceRequest.setHtsCode(context.getHtsCode());
        insuranceRequest.setTransportMode(combination.transportMode());
        insuranceRequest.setCustomsValue(context.getCustomsValue());
        insuranceRequest.setRiskClass(riskResponse.getRiskClass());
        insuranceRequest.setIsHazardous(context.getIsHazardous());
        insuranceRequest.setIsRefrigerated(context.getIsRefrigerated());
        insuranceRequest.setIsFragile(context.getIsFragile());
        InsuranceCalculationResponse insuranceResponse = insuranceCalculationService
                .calculateInsurance(insuranceRequest);

        ScenarioResult scenarioResult = new ScenarioResult();
        scenarioResult.setExportIso3(combination.exportIso3());
        scenarioResult.setTransportMode(combination.transportMode());
        scenarioResult.setDistanceKm(freightResponse.getDistanceKm() != null ? freightResponse.getDistanceKm()
                : combination.distanceKm());

        BigDecimal goodsValue = context.getCustomsValue().setScale(2, RoundingMode.HALF_UP);
        BigDecimal duty = safe(tariffResponse.getTotalDuty());
        BigDecimal customsFees = safe(customsResponse.getTotal());
        BigDecimal freightCost = safe(freightResponse.getFreightCost());
        BigDecimal insuranceCost = safe(insuranceResponse.getInsuranceCost());

        BigDecimal landedCost = goodsValue.add(duty).add(customsFees).add(freightCost).add(insuranceCost)
                .setScale(2, RoundingMode.HALF_UP);

        scenarioResult.setGoodsValue(goodsValue);
        scenarioResult.setTotalDuty(duty);
        scenarioResult.setCustomsFees(customsFees);
        scenarioResult.setFreightCost(freightCost);
        scenarioResult.setInsuranceCost(insuranceCost);
        scenarioResult.setTotalLandedCost(landedCost);
        scenarioResult.setHeuristicScore(combination.heuristicScore());
        scenarioResult.setTariff(tariffResponse);
        scenarioResult.setCustoms(customsResponse);
        scenarioResult.setFreight(freightResponse);
        scenarioResult.setInsurance(insuranceResponse);
        scenarioResult.setRiskAssessment(riskResponse);

        return scenarioResult;
    }

    private List<TariffMeasure> getCachedTariffMeasures(String importIso3, String htsCode) {
        String key = importIso3.toUpperCase() + "|" + htsCode.toUpperCase();
        return getCachedValue(key, tariffMeasureCache,
                () -> List.copyOf(tariffMeasureRepository.findByHtsCodeAndImportCountry(htsCode, importIso3)),
                DEFAULT_CACHE_TTL);
    }

    private List<app.features.tariffs.entities.Country> getCachedCountries() {
        return getCachedValue("ALL", countryCache,
                () -> List.copyOf(countryRepository.findAll()),
                DEFAULT_CACHE_TTL);
    }

    private Optional<CoordinateDTO> getCachedCoordinate(String iso3) {
        String key = iso3.toUpperCase();
        return getCachedValue(key, coordinateCache,
                () -> coordinateService.getCoordinateByCountryIso3(iso3),
                DEFAULT_CACHE_TTL);
    }

    private List<String> getCachedPreferredExports(String importIso3) {
        String key = importIso3.toUpperCase();
        return getCachedValue(key, preferredExportsCache,
                () -> List.copyOf(heuristicsProvider.getPreferredExports(importIso3)),
                DEFAULT_CACHE_TTL);
    }

    private <T> T getCachedValue(String key, ConcurrentMap<String, CacheEntry<T>> cache,
            Supplier<T> loader, Duration ttl) {
        CacheEntry<T> existing = cache.get(key);
        if (existing != null && !existing.isExpired()) {
            return existing.value();
        }
        T value = loader.get();
        cache.put(key, new CacheEntry<>(value, ttl));
        return value;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : value.setScale(2, RoundingMode.HALF_UP);
    }

    private static class ExportCandidate {
        private final String exportIso3;
        private BigDecimal dutyEstimate = BigDecimal.valueOf(Double.MAX_VALUE);
        private TariffMeasure representativeMeasure;

        ExportCandidate(String exportIso3) {
            this.exportIso3 = exportIso3;
        }

        void considerMeasure(TariffMeasure measure, DiscoveryContext context) {
            BigDecimal estimate = estimateDuty(measure, context);
            if (estimate.compareTo(dutyEstimate) < 0) {
                this.dutyEstimate = estimate;
                this.representativeMeasure = measure;
            }
        }

        void setDutyFree() {
            // No tariff measures exist = 0% duty (free trade)
            this.dutyEstimate = BigDecimal.ZERO;
            this.representativeMeasure = null; // No measure to reference
        }

        public String getExportIso3() {
            return exportIso3;
        }

        public BigDecimal getDutyEstimate() {
            return dutyEstimate;
        }

        public TariffMeasure getRepresentativeMeasure() {
            return representativeMeasure;
        }

        private BigDecimal estimateDuty(TariffMeasure measure, DiscoveryContext context) {
            BigDecimal adVal = BigDecimal.ZERO;
            BigDecimal specific = BigDecimal.ZERO;
            BigDecimal other = BigDecimal.ZERO;

            String rateType = measure.getRateTypeCode() != null ? measure.getRateTypeCode().trim() : "";

            switch (rateType) {
                case "0":
                    break;
                case "1":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity());
                    break;
                case "2":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity2());
                    break;
                case "3":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity());
                    other = multiply(measure.getOtherRate(), context.getQuantity2());
                    break;
                case "4":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity());
                    adVal = percentage(context.getCustomsValue(), measure.getAdValRate());
                    break;
                case "5":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity2());
                    adVal = percentage(context.getCustomsValue(), measure.getAdValRate());
                    break;
                case "6":
                    specific = multiply(measure.getSpecificRate(), context.getQuantity());
                    other = multiply(measure.getOtherRate(), context.getQuantity2());
                    adVal = percentage(context.getCustomsValue(), measure.getAdValRate());
                    break;
                case "7":
                    adVal = percentage(context.getCustomsValue(), measure.getAdValRate());
                    break;
                default:
                    adVal = percentage(context.getCustomsValue(), measure.getAdValRate());
                    specific = multiply(measure.getSpecificRate(), context.getQuantity());
                    break;
            }

            return adVal.add(specific).add(other).setScale(2, RoundingMode.HALF_UP);
        }

        private BigDecimal percentage(BigDecimal base, BigDecimal rate) {
            if (rate == null) {
                return BigDecimal.ZERO;
            }
            return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        }

        private BigDecimal multiply(BigDecimal a, BigDecimal b) {
            if (a == null || b == null) {
                return BigDecimal.ZERO;
            }
            return a.multiply(b).setScale(2, RoundingMode.HALF_UP);
        }
    }

    private static final class CacheEntry<T> {
        private final T value;
        private final Instant expiresAt;

        CacheEntry(T value, Duration ttl) {
            this.value = value;
            this.expiresAt = Instant.now().plus(ttl);
        }

        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }

        T value() {
            return value;
        }
    }

    private record CandidateCombination(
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

    @FunctionalInterface
    private interface StageReporter {
        void report(int step, int total, String message);
    }

    private void reportStage(StageReporter reporter, int step, int total, String message) {
        if (reporter != null) {
            reporter.report(step, total, message);
        }
    }

    private static class ScenarioEvaluationOutcome {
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

        static ScenarioEvaluationOutcome success(CandidateCombination combination, ScenarioResult result) {
            return new ScenarioEvaluationOutcome(combination, result, null);
        }

        static ScenarioEvaluationOutcome failure(CandidateCombination combination, Exception ex) {
            String message = ex != null && ex.getMessage() != null
                    ? ex.getMessage()
                    : "Unknown error during scenario evaluation";
            return new ScenarioEvaluationOutcome(combination, null, message);
        }

        boolean isSuccess() {
            return result != null;
        }

        CandidateCombination combination() {
            return combination;
        }

        ScenarioResult result() {
            return result;
        }

        String errorMessage() {
            return errorMessage;
        }
    }

    private static class DiscoveryPreparation {
        private final DiscoveryContext context;
        private final List<CandidateCombination> combinations;
        private final List<CandidateCombination> shortlist;

        DiscoveryPreparation(
                DiscoveryContext context,
                List<CandidateCombination> combinations,
                List<CandidateCombination> shortlist) {
            this.context = context;
            this.combinations = List.copyOf(combinations);
            this.shortlist = List.copyOf(shortlist);
        }

        DiscoveryContext context() {
            return context;
        }

        List<CandidateCombination> shortlist() {
            return shortlist;
        }

        int totalCombinationCount() {
            return combinations.size();
        }
    }

    private static class StreamingAbortedException extends RuntimeException {
        StreamingAbortedException(Throwable cause) {
            super(cause != null ? cause.getMessage() : "Streaming aborted", cause);
        }
    }

    private static class DiscoveryContext {
        private final String importIso3;
        private final String htsCode;
        private final BigDecimal customsValue;
        private final BigDecimal quantity;
        private final BigDecimal quantity2;
        private final BigDecimal weightKg;
        private final BigDecimal volumeCubicMeters;
        private final Boolean isHazardous;
        private final Boolean isRefrigerated;
        private final Boolean isFragile;
        private final int maxEvaluations;

        static DiscoveryContext fromRequest(CheapestRouteDiscoveryRequest request) {
            BigDecimal quantity = defaultOrOne(request.getQuantity());
            BigDecimal quantity2 = defaultOrZero(request.getQuantity2());
            BigDecimal weight = defaultOrValue(request.getWeightKg(), BigDecimal.valueOf(1));
            BigDecimal volume = defaultOrValue(request.getVolumeCubicMeters(), BigDecimal.valueOf(0.01));
            int maxEval = request.getMaxEvaluations() != null && request.getMaxEvaluations() > 0
                    ? request.getMaxEvaluations()
                    : 10;

            return new DiscoveryContext(
                    request.getImportIso3(),
                    request.getHtsCode(),
                    request.getCustomsValue(),
                    quantity,
                    quantity2,
                    weight,
                    volume,
                    request.getIsHazardous(),
                    request.getIsRefrigerated(),
                    request.getIsFragile(),
                    maxEval);
        }

        private static BigDecimal defaultOrOne(BigDecimal value) {
            return value == null || value.compareTo(BigDecimal.ZERO) <= 0
                    ? BigDecimal.ONE
                    : value;
        }

        private static BigDecimal defaultOrZero(BigDecimal value) {
            return value == null ? BigDecimal.ZERO : value;
        }

        private static BigDecimal defaultOrValue(BigDecimal value, BigDecimal fallback) {
            return value == null || value.compareTo(BigDecimal.ZERO) <= 0 ? fallback : value;
        }

        private DiscoveryContext(
                String importIso3,
                String htsCode,
                BigDecimal customsValue,
                BigDecimal quantity,
                BigDecimal quantity2,
                BigDecimal weightKg,
                BigDecimal volumeCubicMeters,
                Boolean isHazardous,
                Boolean isRefrigerated,
                Boolean isFragile,
                int maxEvaluations) {
            this.importIso3 = importIso3;
            this.htsCode = htsCode;
            this.customsValue = customsValue;
            this.quantity = quantity;
            this.quantity2 = quantity2;
            this.weightKg = weightKg;
            this.volumeCubicMeters = volumeCubicMeters;
            this.isHazardous = Boolean.TRUE.equals(isHazardous);
            this.isRefrigerated = Boolean.TRUE.equals(isRefrigerated);
            this.isFragile = Boolean.TRUE.equals(isFragile);
            this.maxEvaluations = maxEvaluations;
        }

        public String getImportIso3() {
            return importIso3;
        }

        public String getHtsCode() {
            return htsCode;
        }

        public BigDecimal getCustomsValue() {
            return customsValue;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public BigDecimal getQuantity2() {
            return quantity2;
        }

        public BigDecimal getWeightKg() {
            return weightKg;
        }

        public BigDecimal getVolumeCubicMeters() {
            return volumeCubicMeters;
        }

        public Boolean getIsHazardous() {
            return isHazardous;
        }

        public Boolean getIsRefrigerated() {
            return isRefrigerated;
        }

        public Boolean getIsFragile() {
            return isFragile;
        }

        public int getMaxEvaluations() {
            return maxEvaluations;
        }
    }
}

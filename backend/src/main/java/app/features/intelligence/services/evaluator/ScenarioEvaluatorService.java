package app.features.intelligence.services.evaluator;

import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.services.CustomsCalculationService;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.FreightCalculationService;
import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.insurance.services.InsuranceCalculationService;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse.ScenarioResult;
import app.features.intelligence.services.models.CandidateCombination;
import app.features.intelligence.services.models.DiscoveryContext;
import app.features.intelligence.services.models.ScenarioEvaluationOutcome;
import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.services.RiskAssessService;
import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.services.TariffCalculatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Service for evaluating scenario combinations.
 * Extracted from CheapestRouteDiscoveryService to follow Single Responsibility Principle.
 */
@Service
public class ScenarioEvaluatorService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioEvaluatorService.class);
    
    private final TariffCalculatorService tariffCalculatorService;
    private final CustomsCalculationService customsCalculationService;
    private final FreightCalculationService freightCalculationService;
    private final InsuranceCalculationService insuranceCalculationService;
    private final RiskAssessService riskAssessService;
    
    public ScenarioEvaluatorService(
            TariffCalculatorService tariffCalculatorService,
            CustomsCalculationService customsCalculationService,
            FreightCalculationService freightCalculationService,
            InsuranceCalculationService insuranceCalculationService,
            RiskAssessService riskAssessService) {
        this.tariffCalculatorService = tariffCalculatorService;
        this.customsCalculationService = customsCalculationService;
        this.freightCalculationService = freightCalculationService;
        this.insuranceCalculationService = insuranceCalculationService;
        this.riskAssessService = riskAssessService;
    }
    
    /**
     * Evaluate a list of combinations and return results.
     * 
     * @param shortlist List of candidate combinations to evaluate
     * @param context Discovery context
     * @return List of successful scenario results
     */
    public List<ScenarioResult> evaluateShortlist(List<CandidateCombination> shortlist, DiscoveryContext context) {
        List<ScenarioResult> results = new ArrayList<>();
        evaluateShortlistDetailed(shortlist, context, outcome -> {
            if (outcome.isSuccess()) {
                results.add(outcome.getResult());
            }
        }, false);
        return results;
    }
    
    /**
     * Evaluate combinations with detailed callback support for streaming.
     * 
     * @param shortlist List of candidate combinations to evaluate
     * @param context Discovery context
     * @param listener Callback for each evaluation outcome
     * @param parallel Whether to evaluate in parallel
     */
    public void evaluateShortlistDetailed(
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
    
    /**
     * Safely evaluate a combination, catching any exceptions.
     * 
     * @param combination Candidate combination to evaluate
     * @param context Discovery context
     * @return Evaluation outcome (success or failure)
     */
    public ScenarioEvaluationOutcome evaluateCombinationSafely(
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
    
    /**
     * Evaluate a single combination and return the scenario result.
     * 
     * @param combination Candidate combination to evaluate
     * @param context Discovery context
     * @return Scenario result with all calculated costs
     */
    public ScenarioResult evaluateCombination(CandidateCombination combination, DiscoveryContext context) {
        // Calculate tariff
        CalculateTariffRequest tariffRequest = new CalculateTariffRequest();
        tariffRequest.setImportIso3(context.getImportIso3());
        tariffRequest.setExportIso3(combination.exportIso3());
        tariffRequest.setHtsCode(context.getHtsCode());
        tariffRequest.setCustomsValue(context.getCustomsValue());
        tariffRequest.setQuantity(context.getQuantity());
        tariffRequest.setQuantity2(context.getQuantity2());
        CalculateTariffResponse tariffResponse = tariffCalculatorService.calculate(tariffRequest);

        // Calculate customs fees
        CustomsCalculationRequest customsRequest = new CustomsCalculationRequest();
        customsRequest.setImportIso3(context.getImportIso3());
        customsRequest.setExportIso3(combination.exportIso3());
        customsRequest.setHtsCode(context.getHtsCode());
        customsRequest.setCustomsValue(context.getCustomsValue());
        customsRequest.setTransportMode(combination.transportMode());
        CustomsCalculationResponse customsResponse = customsCalculationService.calculateCustoms(customsRequest);

        // Assess risk
        RiskAssessRequest riskRequest = new RiskAssessRequest();
        riskRequest.setImportIso3(context.getImportIso3());
        riskRequest.setExportIso3(combination.exportIso3());
        riskRequest.setHtsCode(context.getHtsCode());
        riskRequest.setTransportMode(combination.transportMode());
        riskRequest.setCustomsValue(context.getCustomsValue());
        riskRequest.setIsHazardous(context.getIsHazardous());
        riskRequest.setIsRefrigerated(context.getIsRefrigerated());
        riskRequest.setIsFragile(context.getIsFragile());
        RiskAssessResponse riskResponse = riskAssessService.assessRisk(riskRequest);

        // Calculate freight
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

        // Calculate insurance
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

        // Build scenario result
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
    
    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : value.setScale(2, RoundingMode.HALF_UP);
    }
}


package app.features.intelligence.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.features.customs.dto.CustomsCalculationResponse;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.risk.dto.RiskAssessResponse;
import app.features.tariffs.dto.CalculateTariffResponse;

public class CheapestRouteDiscoveryResponse {

    private String importIso3;
    private String htsCode;
    private BigDecimal customsValue;
    private BigDecimal quantity;
    private BigDecimal quantity2;
    private List<ScenarioResult> scenarios = new ArrayList<>();
    private int evaluatedScenarios;
    private boolean truncated;

    public String getImportIso3() {
        return importIso3;
    }

    public void setImportIso3(String importIso3) {
        this.importIso3 = importIso3;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public BigDecimal getCustomsValue() {
        return customsValue;
    }

    public void setCustomsValue(BigDecimal customsValue) {
        this.customsValue = customsValue;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getQuantity2() {
        return quantity2;
    }

    public void setQuantity2(BigDecimal quantity2) {
        this.quantity2 = quantity2;
    }

    public List<ScenarioResult> getScenarios() {
        return Collections.unmodifiableList(scenarios);
    }

    public void setScenarios(List<ScenarioResult> scenarios) {
        this.scenarios = new ArrayList<>(scenarios);
    }

    public int getEvaluatedScenarios() {
        return evaluatedScenarios;
    }

    public void setEvaluatedScenarios(int evaluatedScenarios) {
        this.evaluatedScenarios = evaluatedScenarios;
    }

    public boolean isTruncated() {
        return truncated;
    }

    public void setTruncated(boolean truncated) {
        this.truncated = truncated;
    }

    public static class ScenarioResult {
        private String exportIso3;
        private String transportMode;
        private BigDecimal totalLandedCost;
        private BigDecimal goodsValue;
        private BigDecimal totalDuty;
        private BigDecimal customsFees;
        private BigDecimal freightCost;
        private BigDecimal insuranceCost;
        private double distanceKm;
        private boolean bestOption;
        private BigDecimal heuristicScore;
        private CalculateTariffResponse tariff;
        private CustomsCalculationResponse customs;
        private FreightCalculationResponse freight;
        private InsuranceCalculationResponse insurance;
        private RiskAssessResponse riskAssessment;

        public String getExportIso3() {
            return exportIso3;
        }

        public void setExportIso3(String exportIso3) {
            this.exportIso3 = exportIso3;
        }

        public String getTransportMode() {
            return transportMode;
        }

        public void setTransportMode(String transportMode) {
            this.transportMode = transportMode;
        }

        public BigDecimal getTotalLandedCost() {
            return totalLandedCost;
        }

        public void setTotalLandedCost(BigDecimal totalLandedCost) {
            this.totalLandedCost = totalLandedCost;
        }

        public BigDecimal getGoodsValue() {
            return goodsValue;
        }

        public void setGoodsValue(BigDecimal goodsValue) {
            this.goodsValue = goodsValue;
        }

        public BigDecimal getTotalDuty() {
            return totalDuty;
        }

        public void setTotalDuty(BigDecimal totalDuty) {
            this.totalDuty = totalDuty;
        }

        public BigDecimal getCustomsFees() {
            return customsFees;
        }

        public void setCustomsFees(BigDecimal customsFees) {
            this.customsFees = customsFees;
        }

        public BigDecimal getFreightCost() {
            return freightCost;
        }

        public void setFreightCost(BigDecimal freightCost) {
            this.freightCost = freightCost;
        }

        public BigDecimal getInsuranceCost() {
            return insuranceCost;
        }

        public void setInsuranceCost(BigDecimal insuranceCost) {
            this.insuranceCost = insuranceCost;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(double distanceKm) {
            this.distanceKm = distanceKm;
        }

        public boolean isBestOption() {
            return bestOption;
        }

        public void setBestOption(boolean bestOption) {
            this.bestOption = bestOption;
        }

        public BigDecimal getHeuristicScore() {
            return heuristicScore;
        }

        public void setHeuristicScore(BigDecimal heuristicScore) {
            this.heuristicScore = heuristicScore;
        }

        public CalculateTariffResponse getTariff() {
            return tariff;
        }

        public void setTariff(CalculateTariffResponse tariff) {
            this.tariff = tariff;
        }

        public CustomsCalculationResponse getCustoms() {
            return customs;
        }

        public void setCustoms(CustomsCalculationResponse customs) {
            this.customs = customs;
        }

        public FreightCalculationResponse getFreight() {
            return freight;
        }

        public void setFreight(FreightCalculationResponse freight) {
            this.freight = freight;
        }

        public InsuranceCalculationResponse getInsurance() {
            return insurance;
        }

        public void setInsurance(InsuranceCalculationResponse insurance) {
            this.insurance = insurance;
        }

        public RiskAssessResponse getRiskAssessment() {
            return riskAssessment;
        }

        public void setRiskAssessment(RiskAssessResponse riskAssessment) {
            this.riskAssessment = riskAssessment;
        }
    }
}

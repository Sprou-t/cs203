package app.features.intelligence.services.models;

import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;

import java.math.BigDecimal;

/**
 * Context object containing all discovery parameters.
 * Extracted from CheapestRouteDiscoveryService.
 */
public class DiscoveryContext {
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

    public static DiscoveryContext fromRequest(CheapestRouteDiscoveryRequest request) {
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

    public DiscoveryContext(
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


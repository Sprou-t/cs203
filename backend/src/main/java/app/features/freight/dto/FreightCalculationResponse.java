package app.features.freight.dto;

import java.math.BigDecimal;

public class FreightCalculationResponse {

    private String transportMode;
    private BigDecimal freightCost;
    private String currency;
    private Integer estimatedTransitDays;
    private Double distanceKm;
    private BigDecimal co2EmissionsKg;
    private String exportCountry;
    private String importCountry;

    // Additional details
    private BigDecimal baseRate;
    private BigDecimal weightSurcharge;
    private BigDecimal specialHandlingSurcharge;
    private BigDecimal fuelSurcharge;

    // Original request inputs for transparency
    private BigDecimal weightKg;
    private BigDecimal volumeCubicMeters;
    private Boolean isHazardous;
    private Boolean isRefrigerated;
    private Boolean isFragile;

    // Getters and setters
    public String getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(String transportMode) {
        this.transportMode = transportMode;
    }

    public BigDecimal getFreightCost() {
        return freightCost;
    }

    public void setFreightCost(BigDecimal freightCost) {
        this.freightCost = freightCost;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getEstimatedTransitDays() {
        return estimatedTransitDays;
    }

    public void setEstimatedTransitDays(Integer estimatedTransitDays) {
        this.estimatedTransitDays = estimatedTransitDays;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public BigDecimal getCo2EmissionsKg() {
        return co2EmissionsKg;
    }

    public void setCo2EmissionsKg(BigDecimal co2EmissionsKg) {
        this.co2EmissionsKg = co2EmissionsKg;
    }

    public String getExportCountry() {
        return exportCountry;
    }

    public void setExportCountry(String exportCountry) {
        this.exportCountry = exportCountry;
    }

    public String getImportCountry() {
        return importCountry;
    }

    public void setImportCountry(String importCountry) {
        this.importCountry = importCountry;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }

    public BigDecimal getWeightSurcharge() {
        return weightSurcharge;
    }

    public void setWeightSurcharge(BigDecimal weightSurcharge) {
        this.weightSurcharge = weightSurcharge;
    }

    public BigDecimal getSpecialHandlingSurcharge() {
        return specialHandlingSurcharge;
    }

    public void setSpecialHandlingSurcharge(BigDecimal specialHandlingSurcharge) {
        this.specialHandlingSurcharge = specialHandlingSurcharge;
    }

    public BigDecimal getFuelSurcharge() {
        return fuelSurcharge;
    }

    public void setFuelSurcharge(BigDecimal fuelSurcharge) {
        this.fuelSurcharge = fuelSurcharge;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public BigDecimal getVolumeCubicMeters() {
        return volumeCubicMeters;
    }

    public void setVolumeCubicMeters(BigDecimal volumeCubicMeters) {
        this.volumeCubicMeters = volumeCubicMeters;
    }

    public Boolean getIsHazardous() {
        return isHazardous;
    }

    public void setIsHazardous(Boolean isHazardous) {
        this.isHazardous = isHazardous;
    }

    public Boolean getIsRefrigerated() {
        return isRefrigerated;
    }

    public void setIsRefrigerated(Boolean isRefrigerated) {
        this.isRefrigerated = isRefrigerated;
    }

    public Boolean getIsFragile() {
        return isFragile;
    }

    public void setIsFragile(Boolean isFragile) {
        this.isFragile = isFragile;
    }
}

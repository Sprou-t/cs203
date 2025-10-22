package app.features.freight.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class FreightCalculationRequest {

    @NotBlank
    private String importIso3;

    @NotBlank
    private String exportIso3;

    @NotBlank
    private String transportMode; // "sea", "air", "land", etc.

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal weightKg;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal volumeCubicMeters;

    // Risk level from risk assessment
    private String riskClass;

    // Optional fields
    private Boolean isHazardous = false;
    private Boolean isRefrigerated = false;
    private Boolean isFragile = false;

    // Getters and setters
    public String getImportIso3() {
        return importIso3;
    }

    public void setImportIso3(String importIso3) {
        this.importIso3 = importIso3;
    }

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

    public String getRiskClass() {
        return riskClass;
    }

    public void setRiskClass(String riskClass) {
        this.riskClass = riskClass;
    }
}

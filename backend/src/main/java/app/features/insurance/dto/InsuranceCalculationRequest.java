package app.features.insurance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Data Transfer Object for insurance calculation requests.
 */
public class InsuranceCalculationRequest {

    @NotBlank
    private String importIso3;

    @NotBlank
    private String exportIso3;

    @NotBlank
    private String htsCode;

    @NotBlank
    private String transportMode; // "sea", "air", "land", etc.

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal customsValue;

    private String currency;

    @NotNull
    private String riskClass; // "VERY_LOW", "LOW", "MEDIUM", "HIGH", "VERY_HIGH"

    // Optional fields for risk assessment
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setExportIso3(String exportIso3) {
        this.exportIso3 = exportIso3;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public String getRiskClass() {
        return riskClass;
    }

    public void setRiskClass(String riskClass) {
        this.riskClass = riskClass;
    }

    public String getTransportMode() {
        return transportMode;
    }

    public void setTransportMode(String transportMode) {
        this.transportMode = transportMode;
    }

    public BigDecimal getCustomsValue() {
        return customsValue;
    }

    public void setCustomsValue(BigDecimal customsValue) {
        this.customsValue = customsValue;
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
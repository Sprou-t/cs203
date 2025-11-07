package app.features.intelligence.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CheapestRouteDiscoveryRequest {

    @NotBlank
    private String importIso3;

    @NotBlank
    private String htsCode;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal customsValue;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal quantity;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal quantity2;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal weightKg;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal volumeCubicMeters;

    private Boolean isHazardous = Boolean.FALSE;
    private Boolean isRefrigerated = Boolean.FALSE;
    private Boolean isFragile = Boolean.FALSE;

    private List<String> shippingModes;
    private List<String> excludedExportCountries;
    private Integer maxEvaluations;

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

    public List<String> getShippingModes() {
        return shippingModes;
    }

    public void setShippingModes(List<String> shippingModes) {
        this.shippingModes = shippingModes;
    }

    public List<String> getExcludedExportCountries() {
        return excludedExportCountries;
    }

    public void setExcludedExportCountries(List<String> excludedExportCountries) {
        this.excludedExportCountries = excludedExportCountries;
    }

    public Integer getMaxEvaluations() {
        return maxEvaluations;
    }

    public void setMaxEvaluations(Integer maxEvaluations) {
        this.maxEvaluations = maxEvaluations;
    }
}

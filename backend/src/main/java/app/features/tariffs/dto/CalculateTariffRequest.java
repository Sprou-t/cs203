package app.features.tariffs.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CalculateTariffRequest {

    @NotBlank
    private String importIso3;

    @NotBlank
    private String exportIso3;

    @NotBlank
    private String htsCode;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal customsValue;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal quantity;

    // Optional secondary quantity (Q2) used by some rate types
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal quantity2;

    // Optional filters
    private String agreementName;
    private String rateTypeCode;
    private Integer year;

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

    public String getAgreementName() {
        return agreementName;
    }

    public void setAgreementName(String agreementName) {
        this.agreementName = agreementName;
    }

    public String getRateTypeCode() {
        return rateTypeCode;
    }

    public void setRateTypeCode(String rateTypeCode) {
        this.rateTypeCode = rateTypeCode;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}

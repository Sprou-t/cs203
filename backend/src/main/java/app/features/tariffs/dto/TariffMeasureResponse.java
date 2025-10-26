package app.features.tariffs.dto;

import app.features.tariffs.entities.TariffMeasure;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TariffMeasureResponse {

    private Long id;
    private String htsCode;
    private String agreementName;
    private String importCountryIso3;
    private String exportCountryIso3;
    private String rateTypeCode;
    private BigDecimal adValRate;
    private BigDecimal specificRate;
    private BigDecimal otherRate;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // Constructor for easy conversion from entity
    public TariffMeasureResponse(TariffMeasure tariffMeasure) {
        this.id = tariffMeasure.getId();
        this.htsCode = tariffMeasure.getHtsCode() != null ?
            tariffMeasure.getHtsCode().getHtsCode() : null;
        this.agreementName = tariffMeasure.getAgreementType() != null ?
            tariffMeasure.getAgreementType().getAgreement() : null;
        this.importCountryIso3 = tariffMeasure.getAgreementType() != null &&
            tariffMeasure.getAgreementType().getImportCountry() != null ?
            tariffMeasure.getAgreementType().getImportCountry().getIso3() : null;
        this.exportCountryIso3 = tariffMeasure.getAgreementType() != null &&
            tariffMeasure.getAgreementType().getExportCountry() != null ?
            tariffMeasure.getAgreementType().getExportCountry().getIso3() : null;
        this.rateTypeCode = tariffMeasure.getRateTypeCode();
        this.adValRate = tariffMeasure.getAdValRate();
        this.specificRate = tariffMeasure.getSpecificRate();
        this.otherRate = tariffMeasure.getOtherRate();
        this.effectiveFrom = tariffMeasure.getEffectiveFrom();
        this.effectiveTo = tariffMeasure.getEffectiveTo();
        this.createdAt = tariffMeasure.getCreatedAt();
        this.updatedAt = tariffMeasure.getUpdatedAt();
        this.createdBy = tariffMeasure.getCreatedBy();
        this.updatedBy = tariffMeasure.getUpdatedBy();
    }

    // Default constructor
    public TariffMeasureResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public String getAgreementName() {
        return agreementName;
    }

    public void setAgreementName(String agreementName) {
        this.agreementName = agreementName;
    }

    public String getImportCountryIso3() {
        return importCountryIso3;
    }

    public void setImportCountryIso3(String importCountryIso3) {
        this.importCountryIso3 = importCountryIso3;
    }

    public String getExportCountryIso3() {
        return exportCountryIso3;
    }

    public void setExportCountryIso3(String exportCountryIso3) {
        this.exportCountryIso3 = exportCountryIso3;
    }

    public String getRateTypeCode() {
        return rateTypeCode;
    }

    public void setRateTypeCode(String rateTypeCode) {
        this.rateTypeCode = rateTypeCode;
    }

    public BigDecimal getAdValRate() {
        return adValRate;
    }

    public void setAdValRate(BigDecimal adValRate) {
        this.adValRate = adValRate;
    }

    public BigDecimal getSpecificRate() {
        return specificRate;
    }

    public void setSpecificRate(BigDecimal specificRate) {
        this.specificRate = specificRate;
    }

    public BigDecimal getOtherRate() {
        return otherRate;
    }

    public void setOtherRate(BigDecimal otherRate) {
        this.otherRate = otherRate;
    }

    public LocalDateTime getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDateTime effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public LocalDateTime getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDateTime effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
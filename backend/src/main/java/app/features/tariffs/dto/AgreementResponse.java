package app.features.tariffs.dto;

import app.features.tariffs.entities.Agreement;
import java.time.LocalDateTime;

public class AgreementResponse {

    private Long id;
    private String agreement;
    private String importCountryIso3;
    private String exportCountryIso3;
    private String status;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // Constructor for easy conversion from entity
    public AgreementResponse(Agreement agreement) {
        this.id = agreement.getId();
        this.agreement = agreement.getAgreement();
        this.importCountryIso3 = agreement.getImportCountry() != null ?
            agreement.getImportCountry().getIso3() : null;
        this.exportCountryIso3 = agreement.getExportCountry() != null ?
            agreement.getExportCountry().getIso3() : null;
        this.status = agreement.getStatus() != null ?
            agreement.getStatus().toString() : null;
        this.effectiveFrom = agreement.getEffectiveFrom();
        this.effectiveTo = agreement.getEffectiveTo();
        this.createdAt = agreement.getCreatedAt();
        this.updatedAt = agreement.getUpdatedAt();
        this.createdBy = agreement.getCreatedBy();
        this.updatedBy = agreement.getUpdatedBy();
    }

    // Default constructor
    public AgreementResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAgreement() {
        return agreement;
    }

    public void setAgreement(String agreement) {
        this.agreement = agreement;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
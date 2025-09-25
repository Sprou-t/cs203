package app.features.tariffs.dto;

import app.features.tariffs.entities.HtsCode;
import java.time.LocalDateTime;

public class HtsCodeResponse {

    private Long id;
    private String htsCode;
    private String briefDescription;
    private String countryCode;
    private String quantity1Code;
    private String quantity2Code;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // Constructor for easy conversion from entity
    public HtsCodeResponse(HtsCode htsCode) {
        this.id = htsCode.getId();
        this.htsCode = htsCode.getHtsCode();
        this.briefDescription = htsCode.getBriefDescription();
        this.countryCode = htsCode.getCountryCode();
        this.quantity1Code = htsCode.getQuantity1Code();
        this.quantity2Code = htsCode.getQuantity2Code();
        this.effectiveFrom = htsCode.getEffectiveFrom();
        this.effectiveTo = htsCode.getEffectiveTo();
        this.createdAt = htsCode.getCreatedAt();
        this.updatedAt = htsCode.getUpdatedAt();
        this.createdBy = htsCode.getCreatedBy();
        this.updatedBy = htsCode.getUpdatedBy();
    }

    // Default constructor
    public HtsCodeResponse() {}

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

    public String getBriefDescription() {
        return briefDescription;
    }

    public void setBriefDescription(String briefDescription) {
        this.briefDescription = briefDescription;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getQuantity1Code() {
        return quantity1Code;
    }

    public void setQuantity1Code(String quantity1Code) {
        this.quantity1Code = quantity1Code;
    }

    public String getQuantity2Code() {
        return quantity2Code;
    }

    public void setQuantity2Code(String quantity2Code) {
        this.quantity2Code = quantity2Code;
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
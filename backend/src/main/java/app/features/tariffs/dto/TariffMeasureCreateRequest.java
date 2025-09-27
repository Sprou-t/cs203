package app.features.tariffs.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TariffMeasureCreateRequest {

    @NotNull(message = "HTS code ID is required")
    private Long htsCodeId;

    @NotNull(message = "Agreement ID is required")
    private Long agreementId;

    @NotBlank(message = "Rate type code is required")
    @Size(max = 10, message = "Rate type code cannot exceed 10 characters")
    private String rateTypeCode;

    @DecimalMin(value = "0.0", inclusive = true, message = "Ad valorem rate must be non-negative")
    private BigDecimal adValRate;

    @DecimalMin(value = "0.0", inclusive = true, message = "Specific rate must be non-negative")
    private BigDecimal specificRate;

    @DecimalMin(value = "0.0", inclusive = true, message = "Other rate must be non-negative")
    private BigDecimal otherRate;

    @NotBlank(message = "Created by is required")
    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    private String createdBy;

    private LocalDateTime effectiveFrom;

    public Long getHtsCodeId() {
        return htsCodeId;
    }

    public void setHtsCodeId(Long htsCodeId) {
        this.htsCodeId = htsCodeId;
    }

    public Long getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(Long agreementId) {
        this.agreementId = agreementId;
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDateTime effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
}
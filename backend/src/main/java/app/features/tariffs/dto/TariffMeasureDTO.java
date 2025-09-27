package app.features.tariffs.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Data Transfer Object for TariffMeasure to avoid Hibernate proxy serialization issues.
 * Contains only the fields needed by the frontend.
 */
public class TariffMeasureDTO {
    
    private Long measureId;
    
    private String rateTypeCode;
    
    private BigDecimal adValRate;
    
    private BigDecimal specificRate;
    
    private BigDecimal otherRate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;
    
    // Related entity data
    private HtsCodeDTO htsCode;
    private AgreementDTO agreement;
    
    // Constructors
    public TariffMeasureDTO() {}
    
    public TariffMeasureDTO(Long measureId, String rateTypeCode, BigDecimal adValRate, 
                           BigDecimal specificRate, BigDecimal otherRate, LocalDate effectiveFrom, 
                           LocalDate effectiveTo, HtsCodeDTO htsCode, AgreementDTO agreement) {
        this.measureId = measureId;
        this.rateTypeCode = rateTypeCode;
        this.adValRate = adValRate;
        this.specificRate = specificRate;
        this.otherRate = otherRate;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.htsCode = htsCode;
        this.agreement = agreement;
    }
    
    // Getters and Setters
    public Long getMeasureId() {
        return measureId;
    }
    
    public void setMeasureId(Long measureId) {
        this.measureId = measureId;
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
    
    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }
    
    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
    
    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
    
    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }
    
    public HtsCodeDTO getHtsCode() {
        return htsCode;
    }
    
    public void setHtsCode(HtsCodeDTO htsCode) {
        this.htsCode = htsCode;
    }
    
    public AgreementDTO getAgreement() {
        return agreement;
    }
    
    public void setAgreement(AgreementDTO agreement) {
        this.agreement = agreement;
    }
}
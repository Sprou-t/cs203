package app.features.tariffs.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

/**
 * Data Transfer Object for HtsCode to avoid Hibernate proxy serialization issues.
 */
public class HtsCodeDTO {
    
    private Long htsCodeId;
    private String htsCode;
    private String briefDescription;
    private String countryCode;
    private String quantity1Code;
    private String quantity2Code;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;
    
    // Constructors
    public HtsCodeDTO() {}
    
    public HtsCodeDTO(Long htsCodeId, String htsCode, String briefDescription, 
                     String countryCode, String quantity1Code, String quantity2Code,
                     LocalDate effectiveFrom, LocalDate effectiveTo) {
        this.htsCodeId = htsCodeId;
        this.htsCode = htsCode;
        this.briefDescription = briefDescription;
        this.countryCode = countryCode;
        this.quantity1Code = quantity1Code;
        this.quantity2Code = quantity2Code;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }
    
    // Getters and Setters
    public Long getHtsCodeId() {
        return htsCodeId;
    }
    
    public void setHtsCodeId(Long htsCodeId) {
        this.htsCodeId = htsCodeId;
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
}
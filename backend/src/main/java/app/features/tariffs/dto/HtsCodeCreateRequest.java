package app.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class HtsCodeCreateRequest {

    @NotBlank(message = "HTS code is required")
    @Size(max = 20, message = "HTS code cannot exceed 20 characters")
    private String htsCode;

    @Size(max = 10000, message = "Brief description cannot exceed 10000 characters")
    private String briefDescription;

    @NotBlank(message = "Country code is required")
    @Size(min = 3, max = 3, message = "Country code must be exactly 3 characters")
    private String countryCode;

    @Size(max = 10, message = "Quantity 1 code cannot exceed 10 characters")
    private String quantity1Code;

    @Size(max = 10, message = "Quantity 2 code cannot exceed 10 characters")
    private String quantity2Code;

    @NotBlank(message = "Created by is required")
    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    private String createdBy;

    private LocalDateTime effectiveFrom;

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
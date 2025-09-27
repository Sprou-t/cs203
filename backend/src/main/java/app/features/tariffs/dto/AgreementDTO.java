package app.features.tariffs.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

/**
 * Data Transfer Object for Agreement to avoid Hibernate proxy serialization issues.
 * Contains only essential fields without complex country relationships.
 */
public class AgreementDTO {
    
    private Long agreementId;
    private String agreement;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;
    
    // Simple country info instead of full Country entities
    private Long exportCountryId;
    private Long importCountryId;
    
    // Constructors
    public AgreementDTO() {}
    
    public AgreementDTO(Long agreementId, String agreement, String status,
                       LocalDate effectiveFrom, LocalDate effectiveTo,
                       Long exportCountryId, Long importCountryId) {
        this.agreementId = agreementId;
        this.agreement = agreement;
        this.status = status;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.exportCountryId = exportCountryId;
        this.importCountryId = importCountryId;
    }
    
    // Getters and Setters
    public Long getAgreementId() {
        return agreementId;
    }
    
    public void setAgreementId(Long agreementId) {
        this.agreementId = agreementId;
    }
    
    public String getAgreement() {
        return agreement;
    }
    
    public void setAgreement(String agreement) {
        this.agreement = agreement;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public Long getExportCountryId() {
        return exportCountryId;
    }
    
    public void setExportCountryId(Long exportCountryId) {
        this.exportCountryId = exportCountryId;
    }
    
    public Long getImportCountryId() {
        return importCountryId;
    }
    
    public void setImportCountryId(Long importCountryId) {
        this.importCountryId = importCountryId;
    }
}
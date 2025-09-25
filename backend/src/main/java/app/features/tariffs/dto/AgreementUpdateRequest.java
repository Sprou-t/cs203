package app.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class AgreementUpdateRequest {

    @Size(max = 100, message = "Agreement name cannot exceed 100 characters")
    private String agreement;

    private Long importCountryId;

    private Long exportCountryId;

    @NotBlank(message = "Updated by is required")
    @Size(max = 100, message = "Updated by cannot exceed 100 characters")
    private String updatedBy;

    private LocalDateTime effectiveFrom;

    public String getAgreement() {
        return agreement;
    }

    public void setAgreement(String agreement) {
        this.agreement = agreement;
    }

    public Long getImportCountryId() {
        return importCountryId;
    }

    public void setImportCountryId(Long importCountryId) {
        this.importCountryId = importCountryId;
    }

    public Long getExportCountryId() {
        return exportCountryId;
    }

    public void setExportCountryId(Long exportCountryId) {
        this.exportCountryId = exportCountryId;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDateTime effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
}
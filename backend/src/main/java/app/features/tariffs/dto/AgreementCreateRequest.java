package app.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class AgreementCreateRequest {

    @NotBlank(message = "Agreement name is required")
    @Size(max = 100, message = "Agreement name cannot exceed 100 characters")
    private String agreement;

    @NotNull(message = "Import country ID is required")
    private Long importCountryId;

    @NotNull(message = "Export country ID is required")
    private Long exportCountryId;

    @NotBlank(message = "Created by is required")
    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    private String createdBy;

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
package app.features.tariffs.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "agreements", uniqueConstraints = {
        @UniqueConstraint(name = "uq_agreement_countries", columnNames = { "agreement", "import_country_id",
                "export_country_id" })
})
public class Agreement {

    public enum Status {
        active, inactive
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agreement_id")
    private Long id;

    @Column(name = "agreement", nullable = false, length = 255)
    private String agreement;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "import_country_id", nullable = false)
    private Country importCountry;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "export_country_id", nullable = false)
    private Country exportCountry;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;

    // Default constructor
    public Agreement() {}

    // Constructor with all fields
    public Agreement(Long id, String agreement, Country importCountry, Country exportCountry, 
                   Status status, LocalDateTime createdAt, LocalDateTime updatedAt, 
                   String createdBy, String updatedBy, LocalDateTime effectiveFrom, LocalDateTime effectiveTo) {
        this.id = id;
        this.agreement = agreement;
        this.importCountry = importCountry;
        this.exportCountry = exportCountry;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    // Getters
    public Long getId() { return id; }
    public String getAgreement() { return agreement; }
    public Country getImportCountry() { return importCountry; }
    public Country getExportCountry() { return exportCountry; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public String getUpdatedBy() { return updatedBy; }
    public LocalDateTime getEffectiveFrom() { return effectiveFrom; }
    public LocalDateTime getEffectiveTo() { return effectiveTo; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setAgreement(String agreement) { this.agreement = agreement; }
    public void setImportCountry(Country importCountry) { this.importCountry = importCountry; }
    public void setExportCountry(Country exportCountry) { this.exportCountry = exportCountry; }
    public void setStatus(Status status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public void setEffectiveFrom(LocalDateTime effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public void setEffectiveTo(LocalDateTime effectiveTo) { this.effectiveTo = effectiveTo; }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Agreement agreement = new Agreement();

        public Builder id(Long id) { agreement.setId(id); return this; }
        public Builder agreement(String agreement) { this.agreement.setAgreement(agreement); return this; }
        public Builder importCountry(Country importCountry) { agreement.setImportCountry(importCountry); return this; }
        public Builder exportCountry(Country exportCountry) { agreement.setExportCountry(exportCountry); return this; }
        public Builder status(Status status) { agreement.setStatus(status); return this; }
        public Builder createdAt(LocalDateTime createdAt) { agreement.setCreatedAt(createdAt); return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { agreement.setUpdatedAt(updatedAt); return this; }
        public Builder createdBy(String createdBy) { agreement.setCreatedBy(createdBy); return this; }
        public Builder updatedBy(String updatedBy) { agreement.setUpdatedBy(updatedBy); return this; }
        public Builder effectiveFrom(LocalDateTime effectiveFrom) { agreement.setEffectiveFrom(effectiveFrom); return this; }
        public Builder effectiveTo(LocalDateTime effectiveTo) { agreement.setEffectiveTo(effectiveTo); return this; }

        public Agreement build() {
            return agreement;
        }
    }
}

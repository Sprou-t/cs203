package app.features.tariffs.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "country_agreements")
public class CountryAgreement {

    @Id
    @Column(name = "country_agreement_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "import_country_id", nullable = false)
    private Country importCountry;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "export_country_id", nullable = false)
    private Country exportCountry;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "agreement_type_id", nullable = false)
    private AgreementType agreementType;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Default constructor
    public CountryAgreement() {}

    // Constructor with all fields
    public CountryAgreement(Long id, Country importCountry, Country exportCountry, 
                           AgreementType agreementType, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.importCountry = importCountry;
        this.exportCountry = exportCountry;
        this.agreementType = agreementType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public Long getId() { return id; }
    public Country getImportCountry() { return importCountry; }
    public Country getExportCountry() { return exportCountry; }
    public AgreementType getAgreementType() { return agreementType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setImportCountry(Country importCountry) { this.importCountry = importCountry; }
    public void setExportCountry(Country exportCountry) { this.exportCountry = exportCountry; }
    public void setAgreementType(AgreementType agreementType) { this.agreementType = agreementType; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private CountryAgreement countryAgreement = new CountryAgreement();

        public Builder id(Long id) { countryAgreement.setId(id); return this; }
        public Builder importCountry(Country importCountry) { countryAgreement.setImportCountry(importCountry); return this; }
        public Builder exportCountry(Country exportCountry) { countryAgreement.setExportCountry(exportCountry); return this; }
        public Builder agreementType(AgreementType agreementType) { countryAgreement.setAgreementType(agreementType); return this; }
        public Builder createdAt(LocalDateTime createdAt) { countryAgreement.setCreatedAt(createdAt); return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { countryAgreement.setUpdatedAt(updatedAt); return this; }

        public CountryAgreement build() {
            return countryAgreement;
        }
    }

    @Override
    public String toString() {
        return "CountryAgreement{" +
                "id=" + id +
                ", importCountry=" + (importCountry != null ? importCountry.getCountry() : null) +
                ", exportCountry=" + (exportCountry != null ? exportCountry.getCountry() : null) +
                ", agreementType=" + (agreementType != null ? agreementType.getAgreementType() : null) +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CountryAgreement that = (CountryAgreement) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}

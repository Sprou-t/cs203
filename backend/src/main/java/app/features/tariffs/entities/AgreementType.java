package app.features.tariffs.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "agreement_types")
public class AgreementType {

    @Id
    @Column(name = "agreement_type_id")
    private Long id;

    @Column(name = "agreement_type", nullable = false, length = 255)
    private String agreementType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Default constructor
    public AgreementType() {}

    // Constructor with all fields
    public AgreementType(Long id, String agreementType, String description, 
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.agreementType = agreementType;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getAgreementType() { return agreementType; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setAgreementType(String agreementType) { this.agreementType = agreementType; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private AgreementType agreementType = new AgreementType();

        public Builder id(Long id) { agreementType.setId(id); return this; }
        public Builder agreementType(String agreementType) { this.agreementType.setAgreementType(agreementType); return this; }
        public Builder description(String description) { agreementType.setDescription(description); return this; }
        public Builder createdAt(LocalDateTime createdAt) { agreementType.setCreatedAt(createdAt); return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { agreementType.setUpdatedAt(updatedAt); return this; }

        public AgreementType build() {
            return agreementType;
        }
    }

    @Override
    public String toString() {
        return "AgreementType{" +
                "id=" + id +
                ", agreementType='" + agreementType + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AgreementType that = (AgreementType) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}

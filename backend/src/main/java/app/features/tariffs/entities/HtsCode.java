package app.features.tariffs.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hts_codes", uniqueConstraints = {
        @UniqueConstraint(name = "uq_hts_country", columnNames = { "hts_code", "country_code" })
}, indexes = {
        @Index(name = "idx_hts_country", columnList = "country_code")
})
public class HtsCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hts_code_id")
    private Long id;

    @Column(name = "hts_code", nullable = false, length = 20)
    private String htsCode;

    @Column(name = "brief_description", columnDefinition = "TEXT")
    private String briefDescription;

    @Column(name = "country_code", nullable = false, length = 3)
    private String countryCode; // String to match "USA", "CHN", etc.

    @Column(name = "hts8")
    private Long hts8;

    @Column(name = "import_country_id")
    private Long importCountryId;

    @Column(name = "quantity_1_code", length = 10)
    private String quantity1Code;

    @Column(name = "quantity_2_code", length = 10)
    private String quantity2Code;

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
    public HtsCode() {}

    // Constructor with all fields
    public HtsCode(Long id, String htsCode, String briefDescription, String countryCode, 
                   Long hts8, Long importCountryId, String quantity1Code, String quantity2Code,
                   LocalDateTime createdAt, LocalDateTime updatedAt, String createdBy, 
                   String updatedBy, LocalDateTime effectiveFrom, LocalDateTime effectiveTo) {
        this.id = id;
        this.htsCode = htsCode;
        this.briefDescription = briefDescription;
        this.countryCode = countryCode;
        this.hts8 = hts8;
        this.importCountryId = importCountryId;
        this.quantity1Code = quantity1Code;
        this.quantity2Code = quantity2Code;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    // Getters
    public Long getId() { return id; }
    public String getHtsCode() { return htsCode; }
    public String getBriefDescription() { return briefDescription; }
    public String getCountryCode() { return countryCode; }
    public Long getHts8() { return hts8; }
    public Long getImportCountryId() { return importCountryId; }
    public String getQuantity1Code() { return quantity1Code; }
    public String getQuantity2Code() { return quantity2Code; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public String getUpdatedBy() { return updatedBy; }
    public LocalDateTime getEffectiveFrom() { return effectiveFrom; }
    public LocalDateTime getEffectiveTo() { return effectiveTo; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setHtsCode(String htsCode) { this.htsCode = htsCode; }
    public void setBriefDescription(String briefDescription) { this.briefDescription = briefDescription; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public void setHts8(Long hts8) { this.hts8 = hts8; }
    public void setImportCountryId(Long importCountryId) { this.importCountryId = importCountryId; }
    public void setQuantity1Code(String quantity1Code) { this.quantity1Code = quantity1Code; }
    public void setQuantity2Code(String quantity2Code) { this.quantity2Code = quantity2Code; }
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
        private HtsCode htsCode = new HtsCode();

        public Builder id(Long id) { htsCode.setId(id); return this; }
        public Builder htsCode(String htsCode) { this.htsCode.setHtsCode(htsCode); return this; }
        public Builder briefDescription(String briefDescription) { htsCode.setBriefDescription(briefDescription); return this; }
        public Builder countryCode(String countryCode) { htsCode.setCountryCode(countryCode); return this; }
        public Builder hts8(Long hts8) { htsCode.setHts8(hts8); return this; }
        public Builder importCountryId(Long importCountryId) { htsCode.setImportCountryId(importCountryId); return this; }
        public Builder quantity1Code(String quantity1Code) { htsCode.setQuantity1Code(quantity1Code); return this; }
        public Builder quantity2Code(String quantity2Code) { htsCode.setQuantity2Code(quantity2Code); return this; }
        public Builder createdAt(LocalDateTime createdAt) { htsCode.setCreatedAt(createdAt); return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { htsCode.setUpdatedAt(updatedAt); return this; }
        public Builder createdBy(String createdBy) { htsCode.setCreatedBy(createdBy); return this; }
        public Builder updatedBy(String updatedBy) { htsCode.setUpdatedBy(updatedBy); return this; }
        public Builder effectiveFrom(LocalDateTime effectiveFrom) { htsCode.setEffectiveFrom(effectiveFrom); return this; }
        public Builder effectiveTo(LocalDateTime effectiveTo) { htsCode.setEffectiveTo(effectiveTo); return this; }

        public HtsCode build() {
            return htsCode;
        }
    }
}

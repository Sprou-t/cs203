package app.features.tariffs.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tariff_measures", indexes = {
        @Index(name = "idx_tm_hts", columnList = "hts_code_id"),
        @Index(name = "idx_tm_agreement_type", columnList = "agreement_type_id")
})
public class TariffMeasure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measure_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hts_code_id", nullable = false)
    private HtsCode htsCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "agreement_type_id", nullable = false)
    private AgreementType agreementType;

    @Column(name = "rate_type_code", nullable = false, length = 10)
    private String rateTypeCode;

    @Column(name = "ad_val_rate", precision = 12, scale = 6)
    private BigDecimal adValRate;

    @Column(name = "specific_rate", precision = 18, scale = 6)
    private BigDecimal specificRate;

    @Column(name = "other_rate", precision = 18, scale = 6)
    private BigDecimal otherRate;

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

    @Column(name = "year")
    private Integer year;

    // Default constructor
    public TariffMeasure() {}

    // Constructor with all fields
    public TariffMeasure(Long id, HtsCode htsCode, AgreementType agreementType, String rateTypeCode,
                        BigDecimal adValRate, BigDecimal specificRate, BigDecimal otherRate,
                        LocalDateTime createdAt, LocalDateTime updatedAt, String createdBy,
                        String updatedBy, LocalDateTime effectiveFrom, LocalDateTime effectiveTo, Integer year) {
        this.id = id;
        this.htsCode = htsCode;
        this.agreementType = agreementType;
        this.rateTypeCode = rateTypeCode;
        this.adValRate = adValRate;
        this.specificRate = specificRate;
        this.otherRate = otherRate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.year = year;
    }

    // Getters
    public Long getId() { return id; }
    public HtsCode getHtsCode() { return htsCode; }
    public AgreementType getAgreementType() { return agreementType; }
    public String getRateTypeCode() { return rateTypeCode; }
    public BigDecimal getAdValRate() { return adValRate; }
    public BigDecimal getSpecificRate() { return specificRate; }
    public BigDecimal getOtherRate() { return otherRate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public String getUpdatedBy() { return updatedBy; }
    public LocalDateTime getEffectiveFrom() { return effectiveFrom; }
    public LocalDateTime getEffectiveTo() { return effectiveTo; }
    public Integer getYear() { return year; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setHtsCode(HtsCode htsCode) { this.htsCode = htsCode; }
    public void setAgreementType(AgreementType agreementType) { this.agreementType = agreementType; }
    public void setRateTypeCode(String rateTypeCode) { this.rateTypeCode = rateTypeCode; }
    public void setAdValRate(BigDecimal adValRate) { this.adValRate = adValRate; }
    public void setSpecificRate(BigDecimal specificRate) { this.specificRate = specificRate; }
    public void setOtherRate(BigDecimal otherRate) { this.otherRate = otherRate; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public void setEffectiveFrom(LocalDateTime effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public void setEffectiveTo(LocalDateTime effectiveTo) { this.effectiveTo = effectiveTo; }
    public void setYear(Integer year) { this.year = year; }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private TariffMeasure tariffMeasure = new TariffMeasure();

        public Builder id(Long id) { tariffMeasure.setId(id); return this; }
        public Builder htsCode(HtsCode htsCode) { tariffMeasure.setHtsCode(htsCode); return this; }
        public Builder agreementType(AgreementType agreementType) { tariffMeasure.setAgreementType(agreementType); return this; }
        public Builder rateTypeCode(String rateTypeCode) { tariffMeasure.setRateTypeCode(rateTypeCode); return this; }
        public Builder adValRate(BigDecimal adValRate) { tariffMeasure.setAdValRate(adValRate); return this; }
        public Builder specificRate(BigDecimal specificRate) { tariffMeasure.setSpecificRate(specificRate); return this; }
        public Builder otherRate(BigDecimal otherRate) { tariffMeasure.setOtherRate(otherRate); return this; }
        public Builder createdAt(LocalDateTime createdAt) { tariffMeasure.setCreatedAt(createdAt); return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { tariffMeasure.setUpdatedAt(updatedAt); return this; }
        public Builder createdBy(String createdBy) { tariffMeasure.setCreatedBy(createdBy); return this; }
        public Builder updatedBy(String updatedBy) { tariffMeasure.setUpdatedBy(updatedBy); return this; }
        public Builder effectiveFrom(LocalDateTime effectiveFrom) { tariffMeasure.setEffectiveFrom(effectiveFrom); return this; }
        public Builder effectiveTo(LocalDateTime effectiveTo) { tariffMeasure.setEffectiveTo(effectiveTo); return this; }
        public Builder year(Integer year) { tariffMeasure.setYear(year); return this; }

        public TariffMeasure build() {
            return tariffMeasure;
        }
    }
}

package app.features.tariffs.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tariff_measures", indexes = {
        @Index(name = "idx_tm_hts", columnList = "hts_code_id"),
        @Index(name = "idx_tm_agreement_type", columnList = "agreement_type_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
    private Agreement agreementType;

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
}

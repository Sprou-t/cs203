package app.features.tariffs.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tariff_measures", indexes = {
        @Index(name = "idx_tm_hts", columnList = "hts_code_id"),
        @Index(name = "idx_tm_agreement", columnList = "agreement_id")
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hts_code_id", nullable = false)
    private HtsCode htsCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agreement_id", nullable = false)
    private Agreement agreement;

    @Column(name = "rate_type_code", nullable = false, length = 10)
    private String rateTypeCode;

    @Column(name = "ad_val_rate", precision = 12, scale = 6)
    private BigDecimal adValRate;

    @Column(name = "specific_rate", precision = 18, scale = 6)
    private BigDecimal specificRate;

    @Column(name = "other_rate", precision = 18, scale = 6)
    private BigDecimal otherRate;
}

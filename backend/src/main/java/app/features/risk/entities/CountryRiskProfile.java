package app.features.risk.entities;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.features.tariffs.entities.Country;

@Entity
@Table(name = "country_risk_profiles", indexes = {
    @Index(name = "idx_country_risk_profiles_year", columnList = "country_id, assessment_year"),
    @Index(name = "idx_country_risk_profiles_risk_class", columnList = "country_id, risk_class"),
    @Index(name = "idx_country_risk_profiles_risk_index", columnList = "country_id, risk_index")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "country")
public class CountryRiskProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", referencedColumnName = "country_id", insertable = false, updatable = false, unique = true)
    @JsonIgnore
    private Country country;

    @Column(name = "risk_class", nullable = false, length = 50)
    private String riskClass;

    @Column(name = "lack_coping_capacity", nullable = false)
    private Integer lackCopingCapacity;

    @Column(name = "hazard_exposure", nullable = false)
    private Integer hazardExposure;

    @Column(name = "vulnerability_index", nullable = false)
    private Integer vulnerabilityIndex;

    @Column(name = "risk_index", nullable = false)
    private Integer riskIndex;

    @Column(name = "assessment_year", nullable = false)
    private Integer assessmentYear;

    @Column(name = "notes", length = 500)
    private String notes;
}

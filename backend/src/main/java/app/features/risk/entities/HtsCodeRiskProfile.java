package app.features.risk.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "hts_code_risk_profiles", indexes = {
    @Index(name = "idx_hts_code_risk_profiles_year", columnList = "classification_level, classification_value"),
    @Index(name = "idx_hts_code_risk_profiles_risk_class", columnList = "classification_level, risk_class"),
    @Index(name = "idx_hts_code_risk_profiles_risk_index", columnList = "classification_level, risk_index")
})
@IdClass(HtsCodeRiskProfileId.class) 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HtsCodeRiskProfile {
    @Id
    @Column(name = "classification_level", nullable = false, length = 50)
    String classificationLevel;

    @Id
    @Column(name = "classification_value", nullable = false, length = 50)
    String classificationValue;

    @Column(name = "risk_class", nullable = false, length = 50)
    String riskClass;

    @Column(name = "risk_index", nullable = false)
    int riskIndex;

    @Column(name = "description", length = 255)
    String description;
}

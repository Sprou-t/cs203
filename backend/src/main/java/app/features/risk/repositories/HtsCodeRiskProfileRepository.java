package app.features.risk.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import app.features.risk.entities.HtsCodeRiskProfile;
import app.features.risk.entities.HtsCodeRiskProfileId;

@Repository
public interface HtsCodeRiskProfileRepository extends JpaRepository<HtsCodeRiskProfile, HtsCodeRiskProfileId> {
    // Find risk profile by chapter heading of HTS Code
    @Query ("SELECT r FROM HtsCodeRiskProfile r WHERE r.classificationLevel = :classificationLevel and r.classificationValue = :classificationValue")
    Optional<HtsCodeRiskProfile> findByClassificationLevelAndClassificationValue(String classificationLevel, String classificationValue);
}

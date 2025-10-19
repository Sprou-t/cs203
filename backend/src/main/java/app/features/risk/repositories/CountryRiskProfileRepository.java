package app.features.risk.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import app.features.risk.entities.CountryRiskProfile;

@Repository
public interface CountryRiskProfileRepository extends JpaRepository<CountryRiskProfile, Long> {
    // Define methods for accessing country risk profile data
    Optional<CountryRiskProfile> findByCountryIso3(String iso3);
}

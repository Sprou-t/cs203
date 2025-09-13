package app.features.tariffs.repositories;

import app.features.tariffs.entities.HtsCode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HtsCodeRepository extends JpaRepository<HtsCode, Long> {
    Optional<HtsCode> findByHtsCodeAndCountryCode(String htsCode, String countryCode);

    java.util.List<HtsCode> findByHtsCode(String htsCode);
}

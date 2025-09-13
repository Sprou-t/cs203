package app.features.tariffs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HtsCodeRepository extends JpaRepository<HtsCode, Long> {
    Optional<HtsCode> findByHtsCodeAndCountry_Iso3(String htsCode, String iso3);

    java.util.List<HtsCode> findByHtsCode(String htsCode);
}

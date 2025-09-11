package app.features.tariffs.repositories;

import app.features.tariffs.entities.Agreement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgreementRepository extends JpaRepository<Agreement, Long> {
    Optional<Agreement> findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(String agreement, String importIso3,
            String exportIso3);

    java.util.List<Agreement> findByImportCountry_Iso3AndExportCountry_Iso3(String importIso3, String exportIso3);
}

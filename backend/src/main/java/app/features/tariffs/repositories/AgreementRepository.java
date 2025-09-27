package app.features.tariffs.repositories;

import app.features.tariffs.entities.Agreement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgreementRepository extends JpaRepository<Agreement, Long> {

    // Find current active agreement (effective_to is null)
    @Query("SELECT a FROM Agreement a WHERE a.agreement = :agreement " +
           "AND a.importCountry.iso3 = :importIso3 AND a.exportCountry.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND a.effectiveTo IS NULL")
    Optional<Agreement> findCurrentActiveAgreement(@Param("agreement") String agreement,
                                                 @Param("importIso3") String importIso3,
                                                 @Param("exportIso3") String exportIso3);

    // Find agreement valid at specific date
    @Query("SELECT a FROM Agreement a WHERE a.agreement = :agreement " +
           "AND a.importCountry.iso3 = :importIso3 AND a.exportCountry.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND a.effectiveFrom <= :date " +
           "AND (a.effectiveTo IS NULL OR a.effectiveTo > :date)")
    Optional<Agreement> findAgreementValidAtDate(@Param("agreement") String agreement,
                                               @Param("importIso3") String importIso3,
                                               @Param("exportIso3") String exportIso3,
                                               @Param("date") LocalDateTime date);

    // Find all active agreements between countries
    @Query("SELECT a FROM Agreement a WHERE a.importCountry.iso3 = :importIso3 " +
           "AND a.exportCountry.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND a.effectiveTo IS NULL")
    List<Agreement> findActiveAgreementsByCountries(@Param("importIso3") String importIso3,
                                                   @Param("exportIso3") String exportIso3);

    // Get all unique agreement names/types
    @Query("SELECT DISTINCT a.agreement FROM Agreement a WHERE a.status = 'active' ORDER BY a.agreement")
    List<String> findDistinctAgreementNames();

    // Legacy methods for backward compatibility
    Optional<Agreement> findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(String agreement, String importIso3,
            String exportIso3);

    java.util.List<Agreement> findByImportCountry_Iso3AndExportCountry_Iso3(String importIso3, String exportIso3);
}

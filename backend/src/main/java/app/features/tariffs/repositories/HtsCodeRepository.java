package app.features.tariffs.repositories;

import app.features.tariffs.entities.HtsCode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HtsCodeRepository extends JpaRepository<HtsCode, Long> {
    // For exact HTS lookup (used in calculations) - direct string comparison
    Optional<HtsCode> findByHtsCodeAndCountryCode(String htsCode, String countryCode);

    List<HtsCode> findByHtsCode(String htsCode);

    // For HTS suggestion system - direct string comparison 
    @Query("SELECT h FROM HtsCode h " +
           "WHERE LOWER(h.briefDescription) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "AND h.countryCode = :countryIso3 " +
           "ORDER BY h.htsCode")
    List<HtsCode> findByBriefDescriptionContainingIgnoreCaseAndCountryCode(
        @Param("keyword") String keyword,
        @Param("countryIso3") String countryIso3
    );

    @Query(value = "SELECT h.* FROM hts_codes h " +
           "WHERE h.country_code = :countryIso3 " +
           "ORDER BY h.hts_code " +
           "LIMIT :limit", nativeQuery = true)
    List<HtsCode> findByCountryCodeWithLimit(
        @Param("countryIso3") String countryIso3,
        @Param("limit") int limit
    );

    @Query(value = "SELECT h.* FROM hts_codes h " +
           "WHERE h.hts_code LIKE CONCAT(:prefix, '%') " +
           "AND h.country_code = :countryIso3 " +
           "ORDER BY h.hts_code " +
           "LIMIT 10", nativeQuery = true)
    List<HtsCode> findByHtsCodeStartingWithAndCountryCode(
        @Param("prefix") String prefix,
        @Param("countryIso3") String countryIso3
    );
}

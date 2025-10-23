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

    // Find current active HTS code
    @Query("SELECT h FROM HtsCode h WHERE h.htsCode = :htsCode AND h.countryCode = :countryCode " +
           "AND h.effectiveTo IS NULL")
    Optional<HtsCode> findCurrentActiveByHtsCodeAndCountryCode(@Param("htsCode") String htsCode,
                                                              @Param("countryCode") String countryCode);

    // Find HTS code valid at specific date
    @Query("SELECT h FROM HtsCode h WHERE h.htsCode = :htsCode AND h.countryCode = :countryCode " +
           "AND h.effectiveFrom <= :date AND (h.effectiveTo IS NULL OR h.effectiveTo > :date)")
    Optional<HtsCode> findByHtsCodeAndCountryCodeAtDate(@Param("htsCode") String htsCode,
                                                       @Param("countryCode") String countryCode,
                                                       @Param("date") java.time.LocalDateTime date);

    // Legacy methods for backward compatibility
    Optional<HtsCode> findByHtsCodeAndCountryCode(String htsCode, String countryCode);

    List<HtsCode> findByHtsCode(String htsCode);

    // For HTS suggestion system - PostgreSQL full-text search using GIN index
    @Query(value = "SELECT h.* FROM hts_codes h " +
           "WHERE to_tsvector('english', h.brief_description) @@ plainto_tsquery('english', :keyword) " +
           "AND h.country_code = :countryIso3 " +
           "ORDER BY ts_rank(to_tsvector('english', h.brief_description), plainto_tsquery('english', :keyword)) DESC, h.hts_code",
           nativeQuery = true)
    List<HtsCode> findByBriefDescriptionContainingIgnoreCaseAndCountryCode(
        @Param("keyword") String keyword,
        @Param("countryIso3") String countryIso3
    );

    // Fallback method using LIKE search when full-text search returns no results
    @Query(value = "SELECT h.* FROM hts_codes h " +
           "WHERE LOWER(h.brief_description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "AND h.country_code = :countryIso3 " +
           "ORDER BY h.hts_code " +
           "LIMIT 10",
           nativeQuery = true)
    List<HtsCode> findByBriefDescriptionLikeAndCountryCode(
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

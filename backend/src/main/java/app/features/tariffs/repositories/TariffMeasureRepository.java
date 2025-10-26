package app.features.tariffs.repositories;

import app.features.tariffs.entities.TariffMeasure;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TariffMeasureRepository extends JpaRepository<TariffMeasure, Long> {

    // Find current active tariff measures
    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.htsCode hc " +
           "JOIN tm.agreementType a " +
           "JOIN a.importCountry ic " +
           "JOIN a.exportCountry ec " +
           "WHERE hc.htsCode = :htsCode " +
           "AND ic.iso3 = :importIso3 " +
           "AND ec.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND tm.effectiveTo IS NULL " +
           "AND a.effectiveTo IS NULL")
    List<TariffMeasure> findCurrentActiveMeasures(@Param("htsCode") String htsCode,
                                                @Param("importIso3") String importIso3,
                                                @Param("exportIso3") String exportIso3);

    // Find tariff measures valid at specific date
    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.htsCode hc " +
           "JOIN tm.agreementType a " +
           "JOIN a.importCountry ic " +
           "JOIN a.exportCountry ec " +
           "WHERE hc.htsCode = :htsCode " +
           "AND ic.iso3 = :importIso3 " +
           "AND ec.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND tm.effectiveFrom <= :date " +
           "AND (tm.effectiveTo IS NULL OR tm.effectiveTo > :date) " +
           "AND a.effectiveFrom <= :date " +
           "AND (a.effectiveTo IS NULL OR a.effectiveTo > :date)")
    List<TariffMeasure> findMeasuresValidAtDate(@Param("htsCode") String htsCode,
                                              @Param("importIso3") String importIso3,
                                              @Param("exportIso3") String exportIso3,
                                              @Param("date") LocalDateTime date);

    // Find current active tariff measure by HTS code ID
    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.agreementType a " +
           "WHERE tm.htsCode.id = :htsCodeId " +
           "AND a.importCountry.iso3 = :importIso3 " +
           "AND a.exportCountry.iso3 = :exportIso3 " +
           "AND a.status = 'active' " +
           "AND tm.effectiveTo IS NULL " +
           "AND a.effectiveTo IS NULL")
    List<TariffMeasure> findCurrentActiveMeasuresByHtsCodeId(@Param("htsCodeId") Long htsCodeId,
                                                           @Param("importIso3") String importIso3,
                                                           @Param("exportIso3") String exportIso3);

    // Legacy methods for backward compatibility
    List<TariffMeasure> findByHtsCode_HtsCodeAndAgreementType_ImportCountry_Iso3AndAgreementType_ExportCountry_Iso3(
            String htsCode, String importIso3, String exportIso3);

    List<TariffMeasure> findByHtsCode_HtsCode(String htsCode);

    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.agreementType a " +
           "JOIN a.importCountry ic " +
           "WHERE tm.htsCode.htsCode = :htsCode " +
           "AND ic.iso3 = :importIso3")
    List<TariffMeasure> findByHtsCodeAndImportCountry(
            @Param("htsCode") String htsCode,
            @Param("importIso3") String importIso3);

    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.htsCode hc " +
           "JOIN tm.agreementType a " +
           "JOIN a.importCountry ic " +
           "JOIN a.exportCountry ec " +
           "WHERE hc.id = :htsCodeId " +
           "AND ic.iso3 = :importIso3 " +
           "AND ec.iso3 = :exportIso3")
    List<TariffMeasure> findByHtsCode_IdAndAgreementType_ImportCountry_Iso3AndAgreementType_ExportCountry_Iso3(
            @Param("htsCodeId") Long htsCodeId,
            @Param("importIso3") String importIso3,
            @Param("exportIso3") String exportIso3);
    @Query("SELECT DISTINCT tm.rateTypeCode FROM TariffMeasure tm WHERE tm.rateTypeCode IS NOT NULL ORDER BY tm.rateTypeCode")
    List<String> findDistinctRateTypeCodes();

    // Complex filtering query with optional parameters - shows all records (active and deactivated)
    @Query("SELECT tm FROM TariffMeasure tm " +
           "LEFT JOIN tm.htsCode hc " +
           "LEFT JOIN tm.agreementType a " +
           "LEFT JOIN a.importCountry ic " +
           "LEFT JOIN a.exportCountry ec " +
           "WHERE (:search IS NULL OR :search = '' OR " +
           "     LOWER(hc.htsCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(hc.briefDescription) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(a.agreement) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:agreement IS NULL OR :agreement = '' OR a.agreement = :agreement) " +
           "AND (:countryCode IS NULL OR :countryCode = '' OR " +
           "     ic.iso3 = :countryCode OR ec.iso3 = :countryCode) " +
           "AND (:rateType IS NULL OR :rateType = '' OR " +
           "     tm.rateTypeCode = :rateType OR " +
           "     tm.rateTypeCode = CONCAT(:rateType, '.0') OR " +
           "     REPLACE(tm.rateTypeCode, '.0', '') = :rateType) " +
           "ORDER BY CASE WHEN tm.effectiveTo IS NULL THEN 0 ELSE 1 END, tm.effectiveFrom DESC")
    Page<TariffMeasure> findTariffMeasuresWithFilters(
            Pageable pageable,
            @Param("search") String search,
            @Param("agreement") String agreement, 
            @Param("countryCode") String countryCode,
            @Param("rateType") String rateType);

}

package app.features.tariffs.repositories;

import app.features.tariffs.entities.TariffMeasure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TariffMeasureRepository extends JpaRepository<TariffMeasure, Long> {
    List<TariffMeasure> findByHtsCode_HtsCodeAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
            String htsCode, String importIso3, String exportIso3);

    List<TariffMeasure> findByHtsCode_HtsCode(String htsCode);

    // Custom query to fix the complex join issue
    @Query("SELECT tm FROM TariffMeasure tm " +
           "JOIN tm.htsCode hc " +
           "JOIN tm.agreement a " +
           "JOIN a.importCountry ic " +
           "JOIN a.exportCountry ec " +
           "WHERE hc.id = :htsCodeId " +
           "AND ic.iso3 = :importIso3 " +
           "AND ec.iso3 = :exportIso3")
    List<TariffMeasure> findByHtsCode_IdAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
            @Param("htsCodeId") Long htsCodeId,
            @Param("importIso3") String importIso3,
            @Param("exportIso3") String exportIso3);
}

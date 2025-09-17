package app.features.tariffs.repositories;

import app.features.tariffs.entities.TariffMeasure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TariffMeasureRepository extends JpaRepository<TariffMeasure, Long> {
    List<TariffMeasure> findByHtsCode_HtsCodeAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
            String htsCode, String importIso3, String exportIso3);

    List<TariffMeasure> findByHtsCode_HtsCode(String htsCode);
    
    List<TariffMeasure> findByHtsCode_IdAndAgreement_ImportCountry_Iso3AndAgreement_ExportCountry_Iso3(
            Long htsCodeId, String importIso3, String exportIso3);
}

package app.features.tariffs.services;

import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.TariffMeasureRepository;
import app.exceptions.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TariffMeasureService {

    private final TariffMeasureRepository tariffMeasureRepository;

    public TariffMeasureService(TariffMeasureRepository tariffMeasureRepository) {
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    // CREATE - Create a new tariff measure
    public TariffMeasure createTariffMeasure(TariffMeasure tariffMeasure, String createdBy) {
        tariffMeasure.setCreatedBy(createdBy);
        // updatedBy should be NULL on creation - only set during updates
        tariffMeasure.setUpdatedBy(null);
        tariffMeasure.setEffectiveFrom(LocalDateTime.now());
        return tariffMeasureRepository.save(tariffMeasure);
    }

    // READ - Find all tariff measures with pagination and filtering
    @Transactional(readOnly = true)
    public Page<TariffMeasure> findTariffMeasuresWithFilters(Pageable pageable, String search, 
            String agreement, String countryCode, String rateType) {
        return tariffMeasureRepository.findTariffMeasuresWithFilters(
                pageable, search, agreement, countryCode, rateType);
    }

    // READ - Find all tariff measures with pagination (original method)
    @Transactional(readOnly = true)
    public Page<TariffMeasure> findAllTariffMeasures(Pageable pageable) {
        return tariffMeasureRepository.findAll(pageable);
    }

    // READ - Find tariff measure by ID
    @Transactional(readOnly = true)
    public TariffMeasure findTariffMeasureById(Long id) {
        return tariffMeasureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TariffMeasure not found with id: " + id));
    }

    // READ - Find current active measures
    @Transactional(readOnly = true)
    public List<TariffMeasure> findCurrentActiveMeasures(String htsCode, String importIso3, String exportIso3) {
        return tariffMeasureRepository.findCurrentActiveMeasures(htsCode, importIso3, exportIso3);
    }

    // READ - Find measures valid at specific date
    @Transactional(readOnly = true)
    public List<TariffMeasure> findMeasuresValidAtDate(String htsCode, String importIso3, String exportIso3, LocalDateTime date) {
        return tariffMeasureRepository.findMeasuresValidAtDate(htsCode, importIso3, exportIso3, date);
    }

    // READ - Find current active measures by HTS code ID
    @Transactional(readOnly = true)
    public List<TariffMeasure> findCurrentActiveMeasuresByHtsCodeId(Long htsCodeId, String importIso3, String exportIso3) {
        return tariffMeasureRepository.findCurrentActiveMeasuresByHtsCodeId(htsCodeId, importIso3, exportIso3);
    }

    // UPDATE - Update tariff measure (creates new temporal version)
    public TariffMeasure updateTariffMeasure(Long id, TariffMeasure updatedMeasure, String updatedBy) {
        TariffMeasure currentMeasure = findTariffMeasureById(id);

        // End the current version
        currentMeasure.setEffectiveTo(LocalDateTime.now());
        currentMeasure.setUpdatedBy(updatedBy);
        tariffMeasureRepository.save(currentMeasure);

        // Create new version
        TariffMeasure newVersion = TariffMeasure.builder()
                .htsCode(updatedMeasure.getHtsCode() != null ?
                    updatedMeasure.getHtsCode() : currentMeasure.getHtsCode())
                .agreement(updatedMeasure.getAgreement() != null ?
                    updatedMeasure.getAgreement() : currentMeasure.getAgreement())
                .rateTypeCode(updatedMeasure.getRateTypeCode() != null ?
                    updatedMeasure.getRateTypeCode() : currentMeasure.getRateTypeCode())
                .adValRate(updatedMeasure.getAdValRate() != null ?
                    updatedMeasure.getAdValRate() : currentMeasure.getAdValRate())
                .specificRate(updatedMeasure.getSpecificRate() != null ?
                    updatedMeasure.getSpecificRate() : currentMeasure.getSpecificRate())
                .otherRate(updatedMeasure.getOtherRate() != null ?
                    updatedMeasure.getOtherRate() : currentMeasure.getOtherRate())
                .effectiveFrom(LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(updatedBy)
                .updatedBy(updatedBy)
                .build();

        return tariffMeasureRepository.save(newVersion);
    }

    // UPDATE - Update tariff rate specifically (common operation)
    public TariffMeasure updateTariffRate(Long id, java.math.BigDecimal newRate, String rateType, String updatedBy) {
        TariffMeasure currentMeasure = findTariffMeasureById(id);

        // End the current version
        currentMeasure.setEffectiveTo(LocalDateTime.now());
        currentMeasure.setUpdatedBy(updatedBy);
        tariffMeasureRepository.save(currentMeasure);

        // Create new version with updated rate
        TariffMeasure newVersion = TariffMeasure.builder()
                .htsCode(currentMeasure.getHtsCode())
                .agreement(currentMeasure.getAgreement())
                .rateTypeCode(currentMeasure.getRateTypeCode())
                .adValRate(rateType.equals("adval") ? newRate : currentMeasure.getAdValRate())
                .specificRate(rateType.equals("specific") ? newRate : currentMeasure.getSpecificRate())
                .otherRate(rateType.equals("other") ? newRate : currentMeasure.getOtherRate())
                .effectiveFrom(LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(updatedBy)
                .updatedBy(updatedBy)
                .build();

        return tariffMeasureRepository.save(newVersion);
    }

    // DELETE - Soft delete (set effectiveTo to current time)
    public void deleteTariffMeasure(Long id, String deletedBy) {
        TariffMeasure tariffMeasure = findTariffMeasureById(id);
        tariffMeasure.setEffectiveTo(LocalDateTime.now());
        tariffMeasure.setUpdatedBy(deletedBy);
        tariffMeasureRepository.save(tariffMeasure);
    }

    // DELETE - Permanent delete (completely remove from database)
    public void permanentlyDeleteTariffMeasure(Long id, String deletedBy) {
        TariffMeasure tariffMeasure = findTariffMeasureById(id);
        // Only allow permanent deletion of records created by the user requesting deletion
        if (!deletedBy.equals(tariffMeasure.getCreatedBy())) {
            throw new IllegalStateException("Cannot permanently delete tariff measure created by another user");
        }
        tariffMeasureRepository.delete(tariffMeasure);
    }

    // READ - Find all distinct rate type codes
    @Transactional(readOnly = true)
    public List<String> findDistinctRateTypeCodes() {
        return tariffMeasureRepository.findDistinctRateTypeCodes();
    }
}
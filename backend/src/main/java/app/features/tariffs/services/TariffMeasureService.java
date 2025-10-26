package app.features.tariffs.services;

import app.exceptions.ResourceNotFoundException;
import app.features.tariffs.dto.TariffMeasureCreateRequest;
import app.features.tariffs.dto.TariffMeasureUpdateRequest;
import app.features.tariffs.entities.Agreement;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.repositories.AgreementRepository;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.repositories.TariffMeasureRepository;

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
    private final HtsCodeRepository htsCodeRepository;
    private final AgreementRepository agreementRepository;

    public TariffMeasureService(TariffMeasureRepository tariffMeasureRepository,
                                HtsCodeRepository htsCodeRepository,
                                AgreementRepository agreementRepository) {
        this.tariffMeasureRepository = tariffMeasureRepository;
        this.htsCodeRepository = htsCodeRepository;
        this.agreementRepository = agreementRepository;
    }

    // CREATE - Create a new tariff measure
    public TariffMeasure createTariffMeasure(TariffMeasureCreateRequest request, String createdBy) {
        HtsCode htsCode = htsCodeRepository.findById(request.getHtsCodeId())
                .orElseThrow(() -> new ResourceNotFoundException("HTS Code not found with id: " + request.getHtsCodeId()));

        Agreement agreement = agreementRepository.findById(request.getAgreementId())
                .orElseThrow(() -> new ResourceNotFoundException("Agreement not found with id: " + request.getAgreementId()));

        TariffMeasure tariffMeasure = TariffMeasure.builder()
                .htsCode(htsCode)
                .agreementType(agreement)
                .rateTypeCode(request.getRateTypeCode())
                .adValRate(request.getAdValRate())
                .specificRate(request.getSpecificRate())
                .otherRate(request.getOtherRate())
                .effectiveFrom(request.getEffectiveFrom() != null ? request.getEffectiveFrom() : LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(createdBy)
                .updatedBy(null)
                .build();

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
    public TariffMeasure updateTariffMeasure(Long id, TariffMeasureUpdateRequest request, String updatedBy) {
        TariffMeasure currentMeasure = findTariffMeasureById(id);

        // End the current version
        currentMeasure.setEffectiveTo(LocalDateTime.now());
        currentMeasure.setUpdatedBy(updatedBy);
        tariffMeasureRepository.save(currentMeasure);

        HtsCode nextHtsCode = currentMeasure.getHtsCode();
        if (request.getHtsCodeId() != null && !request.getHtsCodeId().equals(currentMeasure.getHtsCode().getId())) {
            nextHtsCode = htsCodeRepository.findById(request.getHtsCodeId())
                    .orElseThrow(() -> new ResourceNotFoundException("HTS Code not found with id: " + request.getHtsCodeId()));
        }

        Agreement nextAgreement = currentMeasure.getAgreementType();
        if (request.getAgreementId() != null && !request.getAgreementId().equals(currentMeasure.getAgreementType().getId())) {
            nextAgreement = agreementRepository.findById(request.getAgreementId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agreement not found with id: " + request.getAgreementId()));
        }

        // Create new version
        TariffMeasure newVersion = TariffMeasure.builder()
                .htsCode(nextHtsCode)
                .agreementType(nextAgreement)
                .rateTypeCode(request.getRateTypeCode() != null ?
                    request.getRateTypeCode() : currentMeasure.getRateTypeCode())
                .adValRate(request.getAdValRate() != null ?
                    request.getAdValRate() : currentMeasure.getAdValRate())
                .specificRate(request.getSpecificRate() != null ?
                    request.getSpecificRate() : currentMeasure.getSpecificRate())
                .otherRate(request.getOtherRate() != null ?
                    request.getOtherRate() : currentMeasure.getOtherRate())
                .effectiveFrom(request.getEffectiveFrom() != null ?
                    request.getEffectiveFrom() : LocalDateTime.now())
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
                .agreementType(currentMeasure.getAgreementType())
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

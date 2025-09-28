package app.features.tariffs.services;

import app.features.tariffs.entities.Agreement;
import app.features.tariffs.repositories.AgreementRepository;
import app.features.tariffs.repositories.CountryRepository;
import app.exceptions.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AgreementService {

    private final AgreementRepository agreementRepository;
    private final CountryRepository countryRepository;

    public AgreementService(AgreementRepository agreementRepository, CountryRepository countryRepository) {
        this.agreementRepository = agreementRepository;
        this.countryRepository = countryRepository;
    }

    // CREATE - Create a new agreement
    public Agreement createAgreement(Agreement agreement, String createdBy) {
        agreement.setCreatedBy(createdBy);
        agreement.setUpdatedBy(createdBy);
        agreement.setEffectiveFrom(LocalDateTime.now());
        agreement.setStatus(Agreement.Status.active);
        return agreementRepository.save(agreement);
    }

    // READ - Find all agreements with pagination
    @Transactional(readOnly = true)
    public Page<Agreement> findAllAgreements(Pageable pageable) {
        return agreementRepository.findAll(pageable);
    }

    // READ - Find agreement by ID
    @Transactional(readOnly = true)
    public Agreement findAgreementById(Long id) {
        return agreementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agreement not found with id: " + id));
    }

    // READ - Find current active agreement
    @Transactional(readOnly = true)
    public Optional<Agreement> findCurrentActiveAgreement(String agreementName, String importIso3, String exportIso3) {
        return agreementRepository.findCurrentActiveAgreement(agreementName, importIso3, exportIso3);
    }

    // READ - Find agreement valid at specific date
    @Transactional(readOnly = true)
    public Optional<Agreement> findAgreementValidAtDate(String agreementName, String importIso3, String exportIso3, LocalDateTime date) {
        return agreementRepository.findAgreementValidAtDate(agreementName, importIso3, exportIso3, date);
    }

    // READ - Find all active agreements between countries
    @Transactional(readOnly = true)
    public List<Agreement> findActiveAgreementsByCountries(String importIso3, String exportIso3) {
        return agreementRepository.findActiveAgreementsByCountries(importIso3, exportIso3);
    }

    // READ - Get all unique agreement names/types
    @Transactional(readOnly = true)
    public List<String> findDistinctAgreementNames() {
        return agreementRepository.findDistinctAgreementNames();
    }

    // UPDATE - Update agreement (creates new temporal version)
    public Agreement updateAgreement(Long id, Agreement updatedAgreement, String updatedBy) {
        Agreement currentAgreement = findAgreementById(id);

        // End the current version
        currentAgreement.setEffectiveTo(LocalDateTime.now());
        currentAgreement.setUpdatedBy(updatedBy);
        agreementRepository.save(currentAgreement);

        // Create new version
        Agreement newVersion = Agreement.builder()
                .agreement(updatedAgreement.getAgreement())
                .importCountry(updatedAgreement.getImportCountry() != null ?
                    updatedAgreement.getImportCountry() : currentAgreement.getImportCountry())
                .exportCountry(updatedAgreement.getExportCountry() != null ?
                    updatedAgreement.getExportCountry() : currentAgreement.getExportCountry())
                .status(updatedAgreement.getStatus() != null ?
                    updatedAgreement.getStatus() : currentAgreement.getStatus())
                .effectiveFrom(LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(updatedBy)
                .updatedBy(updatedBy)
                .build();

        return agreementRepository.save(newVersion);
    }

    // DELETE - Soft delete (set effectiveTo to current time)
    public void deleteAgreement(Long id, String deletedBy) {
        Agreement agreement = findAgreementById(id);
        agreement.setEffectiveTo(LocalDateTime.now());
        agreement.setUpdatedBy(deletedBy);
        agreement.setStatus(Agreement.Status.inactive);
        agreementRepository.save(agreement);
    }

    // BUSINESS METHOD - Activate agreement
    public Agreement activateAgreement(Long id, String activatedBy) {
        Agreement agreement = findAgreementById(id);
        agreement.setStatus(Agreement.Status.active);
        agreement.setUpdatedBy(activatedBy);
        return agreementRepository.save(agreement);
    }

    // BUSINESS METHOD - Deactivate agreement
    public Agreement deactivateAgreement(Long id, String deactivatedBy) {
        Agreement agreement = findAgreementById(id);
        agreement.setStatus(Agreement.Status.inactive);
        agreement.setUpdatedBy(deactivatedBy);
        return agreementRepository.save(agreement);
    }
}
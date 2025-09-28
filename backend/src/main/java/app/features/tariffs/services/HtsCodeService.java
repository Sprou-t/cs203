package app.features.tariffs.services;

import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;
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
public class HtsCodeService {

    private final HtsCodeRepository htsCodeRepository;

    public HtsCodeService(HtsCodeRepository htsCodeRepository) {
        this.htsCodeRepository = htsCodeRepository;
    }

    // CREATE - Create a new HTS code
    public HtsCode createHtsCode(HtsCode htsCode, String createdBy) {
        htsCode.setCreatedBy(createdBy);
        htsCode.setUpdatedBy(createdBy);
        htsCode.setEffectiveFrom(LocalDateTime.now());
        return htsCodeRepository.save(htsCode);
    }

    // READ - Find all HTS codes with pagination
    @Transactional(readOnly = true)
    public Page<HtsCode> findAllHtsCodes(Pageable pageable) {
        return htsCodeRepository.findAll(pageable);
    }

    // READ - Find HTS code by ID
    @Transactional(readOnly = true)
    public HtsCode findHtsCodeById(Long id) {
        return htsCodeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HtsCode not found with id: " + id));
    }

    // READ - Find current active HTS code
    @Transactional(readOnly = true)
    public Optional<HtsCode> findCurrentActiveByHtsCodeAndCountryCode(String htsCode, String countryCode) {
        return htsCodeRepository.findCurrentActiveByHtsCodeAndCountryCode(htsCode, countryCode);
    }

    // READ - Find HTS code valid at specific date
    @Transactional(readOnly = true)
    public Optional<HtsCode> findByHtsCodeAndCountryCodeAtDate(String htsCode, String countryCode, LocalDateTime date) {
        return htsCodeRepository.findByHtsCodeAndCountryCodeAtDate(htsCode, countryCode, date);
    }

    // READ - Search HTS codes by description (for suggestion system)
    @Transactional(readOnly = true)
    public List<HtsCode> findByBriefDescriptionContaining(String keyword, String countryCode) {
        return htsCodeRepository.findByBriefDescriptionContainingIgnoreCaseAndCountryCode(keyword, countryCode);
    }

    // READ - Find HTS codes by prefix
    @Transactional(readOnly = true)
    public List<HtsCode> findByHtsCodeStartingWith(String prefix, String countryCode) {
        return htsCodeRepository.findByHtsCodeStartingWithAndCountryCode(prefix, countryCode);
    }

    // UPDATE - Update HTS code (creates new temporal version)
    public HtsCode updateHtsCode(Long id, HtsCode updatedHtsCode, String updatedBy) {
        HtsCode currentHtsCode = findHtsCodeById(id);

        // End the current version
        currentHtsCode.setEffectiveTo(LocalDateTime.now());
        currentHtsCode.setUpdatedBy(updatedBy);
        htsCodeRepository.save(currentHtsCode);

        // Create new version
        HtsCode newVersion = HtsCode.builder()
                .htsCode(updatedHtsCode.getHtsCode() != null ?
                    updatedHtsCode.getHtsCode() : currentHtsCode.getHtsCode())
                .briefDescription(updatedHtsCode.getBriefDescription() != null ?
                    updatedHtsCode.getBriefDescription() : currentHtsCode.getBriefDescription())
                .countryCode(updatedHtsCode.getCountryCode() != null ?
                    updatedHtsCode.getCountryCode() : currentHtsCode.getCountryCode())
                .quantity1Code(updatedHtsCode.getQuantity1Code() != null ?
                    updatedHtsCode.getQuantity1Code() : currentHtsCode.getQuantity1Code())
                .quantity2Code(updatedHtsCode.getQuantity2Code() != null ?
                    updatedHtsCode.getQuantity2Code() : currentHtsCode.getQuantity2Code())
                .effectiveFrom(LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(updatedBy)
                .updatedBy(updatedBy)
                .build();

        return htsCodeRepository.save(newVersion);
    }

    // UPDATE - Update description only (common operation)
    public HtsCode updateDescription(Long id, String newDescription, String updatedBy) {
        HtsCode currentHtsCode = findHtsCodeById(id);

        // End the current version
        currentHtsCode.setEffectiveTo(LocalDateTime.now());
        currentHtsCode.setUpdatedBy(updatedBy);
        htsCodeRepository.save(currentHtsCode);

        // Create new version with updated description
        HtsCode newVersion = HtsCode.builder()
                .htsCode(currentHtsCode.getHtsCode())
                .briefDescription(newDescription)
                .countryCode(currentHtsCode.getCountryCode())
                .quantity1Code(currentHtsCode.getQuantity1Code())
                .quantity2Code(currentHtsCode.getQuantity2Code())
                .effectiveFrom(LocalDateTime.now())
                .effectiveTo(null)
                .createdBy(updatedBy)
                .updatedBy(updatedBy)
                .build();

        return htsCodeRepository.save(newVersion);
    }

    // DELETE - Soft delete (set effectiveTo to current time)
    // Note: HTS codes are rarely deleted, more often superseded by new versions
    public void deleteHtsCode(Long id, String deletedBy) {
        HtsCode htsCode = findHtsCodeById(id);
        htsCode.setEffectiveTo(LocalDateTime.now());
        htsCode.setUpdatedBy(deletedBy);
        htsCodeRepository.save(htsCode);
    }
}
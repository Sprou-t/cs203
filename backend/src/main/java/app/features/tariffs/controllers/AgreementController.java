package app.features.tariffs.controllers;

import app.features.tariffs.entities.Agreement;
import app.features.tariffs.services.AgreementService;
import app.utilities.constants.ApiConstants;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(ApiConstants.TARIFF_CONTROLLER_BASE_PATH + "/agreements")
@Tag(name = "Agreement Management", description = "CRUD operations for trade agreements")
public class AgreementController {

    private final AgreementService agreementService;

    public AgreementController(AgreementService agreementService) {
        this.agreementService = agreementService;
    }

    @PostMapping
    @Operation(summary = "Create a new agreement")
    public ResponseEntity<Agreement> createAgreement(@Valid @RequestBody Agreement agreement,
                                                   @RequestParam String createdBy) {
        Agreement savedAgreement = agreementService.createAgreement(agreement, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAgreement);
    }

    @GetMapping
    @Operation(summary = "Get all agreements with pagination")
    public ResponseEntity<Page<Agreement>> getAllAgreements(Pageable pageable) {
        Page<Agreement> agreements = agreementService.findAllAgreements(pageable);
        return ResponseEntity.ok(agreements);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get agreement by ID")
    public ResponseEntity<Agreement> getAgreementById(@PathVariable Long id) {
        Agreement agreement = agreementService.findAgreementById(id);
        return ResponseEntity.ok(agreement);
    }

    @GetMapping("/current")
    @Operation(summary = "Get current active agreement")
    public ResponseEntity<Agreement> getCurrentActiveAgreement(@RequestParam String agreementName,
                                                             @RequestParam String importIso3,
                                                             @RequestParam String exportIso3) {
        Optional<Agreement> agreement = agreementService.findCurrentActiveAgreement(agreementName, importIso3, exportIso3);
        return agreement.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/at-date")
    @Operation(summary = "Get agreement valid at specific date")
    public ResponseEntity<Agreement> getAgreementAtDate(@RequestParam String agreementName,
                                                      @RequestParam String importIso3,
                                                      @RequestParam String exportIso3,
                                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        Optional<Agreement> agreement = agreementService.findAgreementValidAtDate(agreementName, importIso3, exportIso3, date);
        return agreement.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/between-countries")
    @Operation(summary = "Get all active agreements between two countries")
    public ResponseEntity<List<Agreement>> getActiveAgreementsByCountries(@RequestParam String importIso3,
                                                                        @RequestParam String exportIso3) {
        List<Agreement> agreements = agreementService.findActiveAgreementsByCountries(importIso3, exportIso3);
        return ResponseEntity.ok(agreements);
    }

    @GetMapping("/names")
    @Operation(summary = "Get all unique agreement names/types")
    public ResponseEntity<List<String>> getDistinctAgreementNames() {
        List<String> agreementNames = agreementService.findDistinctAgreementNames();
        return ResponseEntity.ok(agreementNames);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update agreement (creates new temporal version)")
    public ResponseEntity<Agreement> updateAgreement(@PathVariable Long id,
                                                    @Valid @RequestBody Agreement updatedAgreement,
                                                    @RequestParam String updatedBy) {
        Agreement agreement = agreementService.updateAgreement(id, updatedAgreement, updatedBy);
        return ResponseEntity.ok(agreement);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete agreement")
    public ResponseEntity<Void> deleteAgreement(@PathVariable Long id,
                                               @RequestParam String deletedBy) {
        agreementService.deleteAgreement(id, deletedBy);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate agreement")
    public ResponseEntity<Agreement> activateAgreement(@PathVariable Long id,
                                                      @RequestParam String activatedBy) {
        Agreement agreement = agreementService.activateAgreement(id, activatedBy);
        return ResponseEntity.ok(agreement);
    }

    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate agreement")
    public ResponseEntity<Agreement> deactivateAgreement(@PathVariable Long id,
                                                        @RequestParam String deactivatedBy) {
        Agreement agreement = agreementService.deactivateAgreement(id, deactivatedBy);
        return ResponseEntity.ok(agreement);
    }
}
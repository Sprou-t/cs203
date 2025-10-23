package app.features.tariffs.controllers;

import app.features.tariffs.dto.TariffMeasureCreateRequest;
import app.features.tariffs.dto.TariffMeasureUpdateRequest;
import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.services.TariffMeasureService;
import app.utilities.constants.ApiConstants;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.TARIFF_CONTROLLER_BASE_PATH + "/measures")
@Tag(name = "Tariff Measure Management", description = "CRUD operations for tariff measures")
public class TariffMeasureController {

    private final TariffMeasureService tariffMeasureService;

    public TariffMeasureController(TariffMeasureService tariffMeasureService) {
        this.tariffMeasureService = tariffMeasureService;
    }

    @PostMapping
    @Operation(summary = "Create a new tariff measure")
    public ResponseEntity<TariffMeasure> createTariffMeasure(@Valid @RequestBody TariffMeasureCreateRequest request,
                                                           @RequestParam String createdBy) {
        TariffMeasure savedMeasure = tariffMeasureService.createTariffMeasure(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMeasure);
    }

    @GetMapping
    @Operation(summary = "Get all tariff measures with pagination and optional filtering")
    public ResponseEntity<Page<TariffMeasure>> getAllTariffMeasures(
            Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String agreement,
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String rateType) {
        
        Page<TariffMeasure> measures = tariffMeasureService.findTariffMeasuresWithFilters(
                pageable, search, agreement, countryCode, rateType);
        return ResponseEntity.ok(measures);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tariff measure by ID")
    public ResponseEntity<TariffMeasure> getTariffMeasureById(@PathVariable Long id) {
        TariffMeasure measure = tariffMeasureService.findTariffMeasureById(id);
        return ResponseEntity.ok(measure);
    }

    @GetMapping("/current")
    @Operation(summary = "Get current active tariff measures")
    public ResponseEntity<List<TariffMeasure>> getCurrentActiveMeasures(@RequestParam String htsCode,
                                                                       @RequestParam String importIso3,
                                                                       @RequestParam String exportIso3) {
        List<TariffMeasure> measures = tariffMeasureService.findCurrentActiveMeasures(htsCode, importIso3, exportIso3);
        return ResponseEntity.ok(measures);
    }

    @GetMapping("/at-date")
    @Operation(summary = "Get tariff measures valid at specific date")
    public ResponseEntity<List<TariffMeasure>> getMeasuresAtDate(@RequestParam String htsCode,
                                                               @RequestParam String importIso3,
                                                               @RequestParam String exportIso3,
                                                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<TariffMeasure> measures = tariffMeasureService.findMeasuresValidAtDate(htsCode, importIso3, exportIso3, date);
        return ResponseEntity.ok(measures);
    }

    @GetMapping("/by-hts-code-id")
    @Operation(summary = "Get current active measures by HTS code ID")
    public ResponseEntity<List<TariffMeasure>> getMeasuresByHtsCodeId(@RequestParam Long htsCodeId,
                                                                    @RequestParam String importIso3,
                                                                    @RequestParam String exportIso3) {
        List<TariffMeasure> measures = tariffMeasureService.findCurrentActiveMeasuresByHtsCodeId(htsCodeId, importIso3, exportIso3);
        return ResponseEntity.ok(measures);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update tariff measure (creates new temporal version)")
    public ResponseEntity<TariffMeasure> updateTariffMeasure(@PathVariable Long id,
                                                           @Valid @RequestBody TariffMeasureUpdateRequest request,
                                                           @RequestParam String updatedBy) {
        TariffMeasure measure = tariffMeasureService.updateTariffMeasure(id, request, updatedBy);
        return ResponseEntity.ok(measure);
    }

    @PutMapping("/{id}/rate")
    @Operation(summary = "Update tariff rate specifically")
    public ResponseEntity<TariffMeasure> updateTariffRate(@PathVariable Long id,
                                                        @RequestParam BigDecimal newRate,
                                                        @RequestParam String rateType,
                                                        @RequestParam String updatedBy) {
        TariffMeasure measure = tariffMeasureService.updateTariffRate(id, newRate, rateType, updatedBy);
        return ResponseEntity.ok(measure);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete tariff measure (soft delete by default, permanent delete if specified)")
    public ResponseEntity<Void> deleteTariffMeasure(@PathVariable Long id,
                                                   @RequestParam String deletedBy,
                                                   @RequestParam(defaultValue = "false") boolean permanent) {
        if (permanent) {
            tariffMeasureService.permanentlyDeleteTariffMeasure(id, deletedBy);
        } else {
            tariffMeasureService.deleteTariffMeasure(id, deletedBy);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rate-types")
    @Operation(summary = "Get all distinct rate type codes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getDistinctRateTypeCodes() {
        try {
            List<String> rateTypeCodes = tariffMeasureService.findDistinctRateTypeCodes();
            return ResponseEntity.ok(rateTypeCodes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

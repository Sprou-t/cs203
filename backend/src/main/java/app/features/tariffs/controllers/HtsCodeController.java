package app.features.tariffs.controllers;

import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.services.HtsCodeService;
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
@RequestMapping(ApiConstants.TARIFF_CONTROLLER_BASE_PATH + "/hts-codes")
@Tag(name = "HTS Code Management", description = "CRUD operations for HTS codes")
public class HtsCodeController {

    private final HtsCodeService htsCodeService;

    public HtsCodeController(HtsCodeService htsCodeService) {
        this.htsCodeService = htsCodeService;
    }

    @PostMapping
    @Operation(summary = "Create a new HTS code")
    public ResponseEntity<HtsCode> createHtsCode(@Valid @RequestBody HtsCode htsCode,
                                               @RequestParam String createdBy) {
        HtsCode savedHtsCode = htsCodeService.createHtsCode(htsCode, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedHtsCode);
    }

    @GetMapping
    @Operation(summary = "Get all HTS codes with pagination")
    public ResponseEntity<Page<HtsCode>> getAllHtsCodes(Pageable pageable) {
        Page<HtsCode> htsCodes = htsCodeService.findAllHtsCodes(pageable);
        return ResponseEntity.ok(htsCodes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get HTS code by ID")
    public ResponseEntity<HtsCode> getHtsCodeById(@PathVariable Long id) {
        HtsCode htsCode = htsCodeService.findHtsCodeById(id);
        return ResponseEntity.ok(htsCode);
    }

    @GetMapping("/current")
    @Operation(summary = "Get current active HTS code")
    public ResponseEntity<HtsCode> getCurrentActiveHtsCode(@RequestParam String htsCode,
                                                         @RequestParam String countryCode) {
        Optional<HtsCode> result = htsCodeService.findCurrentActiveByHtsCodeAndCountryCode(htsCode, countryCode);
        return result.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/at-date")
    @Operation(summary = "Get HTS code valid at specific date")
    public ResponseEntity<HtsCode> getHtsCodeAtDate(@RequestParam String htsCode,
                                                  @RequestParam String countryCode,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        Optional<HtsCode> result = htsCodeService.findByHtsCodeAndCountryCodeAtDate(htsCode, countryCode, date);
        return result.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @Operation(summary = "Search HTS codes by description")
    public ResponseEntity<List<HtsCode>> searchHtsCodesByDescription(@RequestParam String keyword,
                                                                   @RequestParam String countryCode) {
        List<HtsCode> htsCodes = htsCodeService.findByBriefDescriptionContaining(keyword, countryCode);
        return ResponseEntity.ok(htsCodes);
    }

    @GetMapping("/by-prefix")
    @Operation(summary = "Find HTS codes by prefix")
    public ResponseEntity<List<HtsCode>> getHtsCodesByPrefix(@RequestParam String prefix,
                                                           @RequestParam String countryCode) {
        List<HtsCode> htsCodes = htsCodeService.findByHtsCodeStartingWith(prefix, countryCode);
        return ResponseEntity.ok(htsCodes);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update HTS code (creates new temporal version)")
    public ResponseEntity<HtsCode> updateHtsCode(@PathVariable Long id,
                                               @Valid @RequestBody HtsCode updatedHtsCode,
                                               @RequestParam String updatedBy) {
        HtsCode htsCode = htsCodeService.updateHtsCode(id, updatedHtsCode, updatedBy);
        return ResponseEntity.ok(htsCode);
    }

    @PutMapping("/{id}/description")
    @Operation(summary = "Update HTS code description only")
    public ResponseEntity<HtsCode> updateDescription(@PathVariable Long id,
                                                    @RequestParam String newDescription,
                                                    @RequestParam String updatedBy) {
        HtsCode htsCode = htsCodeService.updateDescription(id, newDescription, updatedBy);
        return ResponseEntity.ok(htsCode);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete HTS code")
    public ResponseEntity<Void> deleteHtsCode(@PathVariable Long id,
                                             @RequestParam String deletedBy) {
        htsCodeService.deleteHtsCode(id, deletedBy);
        return ResponseEntity.noContent().build();
    }
}
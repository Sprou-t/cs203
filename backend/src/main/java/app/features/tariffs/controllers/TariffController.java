package app.features.tariffs.controllers;

import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.dto.HtsSuggestionRequest;
import app.features.tariffs.dto.HtsSuggestionResponse;
import app.features.tariffs.dto.HtsDetailsRequest;
import app.features.tariffs.dto.HtsDetailsResponse;
import app.features.tariffs.dto.HtsSuggestionRequest;
import app.features.tariffs.dto.HtsSuggestionResponse;
import app.features.tariffs.dto.HtsDetailsRequest;
import app.features.tariffs.dto.HtsDetailsResponse;
import app.features.tariffs.services.TariffCalculatorService;
import app.features.tariffs.services.HtsSuggestionService;
import app.features.tariffs.services.HtsDetailsService;
import app.features.tariffs.repositories.HtsCodeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tariffs")
@Tag(name = "Tariff Calculator", description = "Calculate duties based on HTS and agreements")
public class TariffController {

    private final TariffCalculatorService tariffCalculatorService;
    private final HtsSuggestionService htsSuggestionService;
    private final HtsDetailsService htsDetailsService;
    private final HtsCodeRepository htsCodeRepository;

    public TariffController(TariffCalculatorService tariffCalculatorService, 
                           HtsSuggestionService htsSuggestionService,
                           HtsDetailsService htsDetailsService,
                           HtsCodeRepository htsCodeRepository) {
        this.tariffCalculatorService = tariffCalculatorService;
        this.htsSuggestionService = htsSuggestionService;
        this.htsDetailsService = htsDetailsService;
        this.htsCodeRepository = htsCodeRepository;
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate total duty using HTS + agreement + inputs")
    public ResponseEntity<CalculateTariffResponse> calculate(@Valid @RequestBody CalculateTariffRequest request) {
        CalculateTariffResponse resp = tariffCalculatorService.calculate(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/hts-suggestions")
    @Operation(summary = "Get HTS code suggestions based on product details")
    public ResponseEntity<HtsSuggestionResponse> suggestHtsCodes(@Valid @RequestBody HtsSuggestionRequest request) {
        HtsSuggestionResponse resp = htsSuggestionService.suggestHtsCodes(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/hts-details")
    @Operation(summary = "Get HTS code details and form field requirements")
    public ResponseEntity<HtsDetailsResponse> getHtsDetails(@Valid @RequestBody HtsDetailsRequest request) {
        HtsDetailsResponse resp = htsDetailsService.getHtsDetails(request);
        return ResponseEntity.ok(resp);
    }

    // Temporary endpoint to test fuzzy search limit - REMOVE IN PRODUCTION
    @GetMapping("/test-fuzzy-limit/{countryCode}")
    @Operation(summary = "Test endpoint to verify fuzzy search limit")
    public ResponseEntity<String> testFuzzyLimit(@PathVariable String countryCode) {
        var allHtsCodes = htsCodeRepository.findByCountryCodeWithLimit(countryCode, 100);
        return ResponseEntity.ok("Fuzzy search retrieved: " + allHtsCodes.size() + " records (limit: 100)");
    }

}

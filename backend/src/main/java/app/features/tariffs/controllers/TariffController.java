package app.features.tariffs.controllers;

import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.dto.HtsSuggestionRequest;
import app.features.tariffs.dto.HtsSuggestionResponse;
import app.features.tariffs.services.TariffCalculatorService;
import app.features.tariffs.services.HtsSuggestionService;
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

    public TariffController(TariffCalculatorService tariffCalculatorService, HtsSuggestionService htsSuggestionService) {
        this.tariffCalculatorService = tariffCalculatorService;
        this.htsSuggestionService = htsSuggestionService;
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
}

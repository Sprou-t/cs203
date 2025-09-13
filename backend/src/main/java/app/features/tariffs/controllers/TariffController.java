package app.features.tariffs.controllers;

import app.features.tariffs.dto.CalculateTariffRequest;
import app.features.tariffs.dto.CalculateTariffResponse;
import app.features.tariffs.services.TariffCalculatorService;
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

    public TariffController(TariffCalculatorService tariffCalculatorService) {
        this.tariffCalculatorService = tariffCalculatorService;
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate total duty using HTS + agreement + inputs")
    public ResponseEntity<CalculateTariffResponse> calculate(@Valid @RequestBody CalculateTariffRequest request) {
        CalculateTariffResponse resp = tariffCalculatorService.calculate(request);
        return ResponseEntity.ok(resp);
    }
}

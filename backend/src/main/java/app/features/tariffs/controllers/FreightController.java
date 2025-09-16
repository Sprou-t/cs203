package app.features.tariffs.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.tariffs.dto.FreightCalculationRequest;
import app.features.tariffs.dto.FreightCalculationResponse;
import app.features.tariffs.services.FreightCalculationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/freight")
public class FreightController {

    private final FreightCalculationService freightCalculationService;
    
    public FreightController(FreightCalculationService freightCalculationService) {
        this.freightCalculationService = freightCalculationService;
    }
    
    /**
     * Calculate freight costs based on origin, destination, and transport mode
     * 
     * @param request The freight calculation request
     * @return FreightCalculationResponse with cost and transit time
     */
    @PostMapping("/calculate")
    public ResponseEntity<FreightCalculationResponse> calculateFreight(@Valid @RequestBody FreightCalculationRequest request) {
        FreightCalculationResponse response = freightCalculationService.calculateFreight(request);
        return ResponseEntity.ok(response);
    }
}

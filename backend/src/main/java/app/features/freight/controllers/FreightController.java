package app.features.freight.controllers;

import org.springframework.context.annotation.Description;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.FreightCalculationService;
import jakarta.validation.Valid;

import app.utilities.constants.ApiConstants;

@RestController
@RequestMapping(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH)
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
    @Description("Calculate freight costs based on origin, destination, and transport mode")
    public ResponseEntity<FreightCalculationResponse> calculateFreight(@Valid @RequestBody FreightCalculationRequest request) {
        FreightCalculationResponse response = freightCalculationService.calculateFreight(request);
        return ResponseEntity.ok(response);
    }
}

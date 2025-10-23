package app.features.customs.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Description;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.services.CustomsCalculationService;
import jakarta.validation.Valid;

import app.utilities.constants.ApiConstants;

@RestController
@RequestMapping(ApiConstants.CUSTOMS_CONTROLLER_BASE_PATH)
public class CustomsController {

    private final CustomsCalculationService customsCalculationService;

    public CustomsController(CustomsCalculationService customsCalculationService) {
        this.customsCalculationService = customsCalculationService;
    }
    
    /**
     * Calculate customs duties and taxes based on the provided request.
     *
     * @param request The customs calculation request
     * @return ResponseEntity with the calculation result
     */
    @PostMapping("/calculate")
    @Description("Calculate customs duties and taxes based on the provided request")
    public ResponseEntity<CustomsCalculationResponse> calculateCustoms(@Valid @RequestBody CustomsCalculationRequest request) {
        CustomsCalculationResponse response = customsCalculationService.calculateCustoms(request);
        return ResponseEntity.ok(response);
    }
}
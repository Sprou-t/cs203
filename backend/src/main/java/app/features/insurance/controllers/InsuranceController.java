package app.features.insurance.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.insurance.services.InsuranceCalculationService;
import app.utilities.constants.ApiConstants;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * REST controller for insurance calculations.
 */
@RestController
@RequestMapping(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH)
public class InsuranceController {

    private final InsuranceCalculationService insuranceCalculationService;

    public InsuranceController(InsuranceCalculationService insuranceCalculationService) {
        this.insuranceCalculationService = insuranceCalculationService;
    }

    /**
     * Calculate insurance costs based on the provided request.
     * 
     * @param request The insurance calculation request
     * @return ResponseEntity containing the insurance calculation response
     */
    @PostMapping("/calculate")
    @Operation(summary = "Calculate insurance costs", description = "Calculate insurance costs based on item value, coverage type, and risk factors")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Insurance calculation completed successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = InsuranceCalculationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or calculation parameters")
    })
    public ResponseEntity<InsuranceCalculationResponse> calculateInsurance(
            @Valid @RequestBody InsuranceCalculationRequest request) {
        InsuranceCalculationResponse response = insuranceCalculationService.calculateInsurance(request);
        return ResponseEntity.ok(response);
    }
}
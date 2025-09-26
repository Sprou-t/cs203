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

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * REST controller for insurance calculations.
 */
@RestController
@RequestMapping(ApiConstants.INSURANCE_CONTROLLER_BASE_PATH)
@Tag(name = "Insurance Calculator", description = "Calculate insurance costs for international trade shipments")
public class InsuranceController {

    private final InsuranceCalculationService insuranceCalculationService;

    public InsuranceController(InsuranceCalculationService insuranceCalculationService) {
        this.insuranceCalculationService = insuranceCalculationService;
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate insurance costs", description = "Calculate insurance premiums based on cargo value, type, destination, and risk factors")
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
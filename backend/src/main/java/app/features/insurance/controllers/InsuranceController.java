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
    public ResponseEntity<InsuranceCalculationResponse> calculateInsurance(
            @Valid @RequestBody InsuranceCalculationRequest request) {
        InsuranceCalculationResponse response = insuranceCalculationService.calculateInsurance(request);
        return ResponseEntity.ok(response);
    }
}
package app.features.customs.controllers;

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

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping(ApiConstants.CUSTOMS_CONTROLLER_BASE_PATH)
@Tag(name = "Customs Calculator", description = "Calculate customs duties and taxes for international trade")
public class CustomsController {

    private final CustomsCalculationService customsCalculationService;

    public CustomsController(CustomsCalculationService customsCalculationService) {
        this.customsCalculationService = customsCalculationService;
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate customs duties and taxes", description = "Calculate customs duties and taxes based on product details, country information, and trade agreements")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customs calculation completed successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomsCalculationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or calculation parameters")
    })
    public ResponseEntity<CustomsCalculationResponse> calculateCustoms(
            @Valid @RequestBody CustomsCalculationRequest request) {
        CustomsCalculationResponse response = customsCalculationService.calculateCustoms(request);
        return ResponseEntity.ok(response);
    }
}
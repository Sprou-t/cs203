package app.features.freight.controllers;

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

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping(ApiConstants.FREIGHT_CONTROLLER_BASE_PATH)
@Tag(name = "Freight Calculator", description = "Calculate shipping and freight costs for international trade")
public class FreightController {

    private final FreightCalculationService freightCalculationService;

    public FreightController(FreightCalculationService freightCalculationService) {
        this.freightCalculationService = freightCalculationService;
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate freight costs", description = "Calculate shipping costs and transit times based on origin, destination, transport mode, and cargo details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Freight calculation completed successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = FreightCalculationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or calculation parameters")
    })
    public ResponseEntity<FreightCalculationResponse> calculateFreight(
            @Valid @RequestBody FreightCalculationRequest request) {
        FreightCalculationResponse response = freightCalculationService.calculateFreight(request);
        return ResponseEntity.ok(response);
    }
}

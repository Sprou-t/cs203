package app.features.risk.controllers;

import app.features.risk.dto.RiskAssessRequest;
import app.features.risk.dto.RiskAssessResponse;
import app.features.risk.services.RiskAssessService;
import app.utilities.constants.ApiConstants;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

@RestController
@RequestMapping(ApiConstants.RISK_CONTROLLER_BASE_PATH)
public class RiskController {

    private final RiskAssessService riskAsessService;

    public RiskController(RiskAssessService riskAsessService) {
        this.riskAsessService = riskAsessService;
    }

    /**
     * Assess risk for a shipment based on product details, origin/destination, and
     * transport mode.
     * 
     * @param request The risk assessment request
     * @return Risk assessment with score, level, factors and recommendations
     */
    @PostMapping("/assess")
    @Operation(summary = "Assess shipment risk", description = "Evaluate risk level based on product, route, and handling requirements")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Risk assessment completed successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RiskAssessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or assessment parameters")
    })
    public RiskAssessResponse assessRisk(@Valid @RequestBody RiskAssessRequest request) {
        return riskAsessService.assessRisk(request);
    }
}

package app.features.intelligence.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.intelligence.dto.CheapestRouteDiscoveryRequest;
import app.features.intelligence.dto.CheapestRouteDiscoveryResponse;
import app.features.intelligence.services.CheapestRouteDiscoveryService;
import app.utilities.constants.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping(ApiConstants.DISCOVERY_CONTROLLER_BASE_PATH)
@Tag(name = "Trade Route Discovery", description = "Discover promising export routes and transport modes for a given import scenario")
public class TradeDiscoveryController {

    private final CheapestRouteDiscoveryService discoveryService;

    public TradeDiscoveryController(CheapestRouteDiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @PostMapping("/cheapest-route")
    @Operation(summary = "Find the cheapest trade route configuration")
    public ResponseEntity<CheapestRouteDiscoveryResponse> discoverCheapestRoute(
            @Valid @RequestBody CheapestRouteDiscoveryRequest request) {
        CheapestRouteDiscoveryResponse response = discoveryService.discover(request);
        return ResponseEntity.ok(response);
    }
}

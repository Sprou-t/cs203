package app.features.history.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import app.features.history.dto.*;
import app.features.history.services.CalculationHistoryService;
import app.utilities.AuthUtils;
import app.utilities.ControllerUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST controller for managing calculation history.
 * Provides endpoints for saving, retrieving, updating, and deleting tariff
 * calculations.
 * All operations are scoped to the authenticated user via Clerk JWT.
 */
@RestController
@RequestMapping("/api/v1/calculations")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Calculation History", description = "Manage saved tariff calculations and view calculation statistics")
@Validated
public class CalculationHistoryController {

    private final CalculationHistoryService calculationHistoryService;

    @Autowired
    public CalculationHistoryController(CalculationHistoryService calculationHistoryService) {
        this.calculationHistoryService = calculationHistoryService;
    }

    /**
     * Save a new calculation to history.
     * Creates a new saved calculation with all scenarios, breakdowns, and input
     * parameters.
     *
     * @param request The calculation data to save
     * @return The saved calculation with generated ID
     */
    @PostMapping
    @Operation(summary = "Save calculation", description = "Save a new tariff calculation to user's history with all scenarios and breakdowns")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Calculation saved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SavedCalculationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Referenced country not found")
    })
    public ResponseEntity<Map<String, Object>> saveCalculation(
            @Valid @RequestBody SaveCalculationRequest request) {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            SavedCalculationResponse savedCalculation = calculationHistoryService.saveCalculation(request, clerkUserId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Calculation saved successfully");
            response.put("calculation", savedCalculation);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    /**
     * Get all saved calculations for the current user.
     * Returns a paginated list of calculation summaries.
     *
     * @param pageable Pagination parameters (page, size, sort)
     * @return Page of calculation summaries
     */
    @GetMapping
    @Operation(summary = "Get user calculations", description = "Retrieve all saved calculations for the authenticated user with pagination support")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calculations retrieved successfully", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<?> getUserCalculations(
            @PageableDefault(size = 20, sort = "createdAt") @Parameter(description = "Pagination parameters (page, size, sort)") Pageable pageable) {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            Page<CalculationSummaryResponse> calculations = calculationHistoryService.getUserCalculations(clerkUserId,
                    pageable);
            return ResponseEntity.ok(calculations);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    /**
     * Get a specific calculation by ID.
     * Returns full calculation details including all scenarios and breakdowns.
     *
     * @param id The calculation ID
     * @return Full calculation details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get calculation details", description = "Retrieve full details of a specific saved calculation including all scenarios and cost breakdowns")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calculation found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SavedCalculationResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Calculation not found or access denied")
    })
    public ResponseEntity<?> getCalculationById(
            @Parameter(description = "Calculation ID") @PathVariable Long id) {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            SavedCalculationResponse calculation = calculationHistoryService.getCalculationById(id, clerkUserId);
            return ResponseEntity.ok(calculation);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    /**
     * Update calculation metadata (name and notes).
     * Only updates the name and notes fields, all other data remains unchanged.
     *
     * @param id      The calculation ID
     * @param request The updated name and notes
     * @return Updated calculation details
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update calculation metadata", description = "Update the name and notes of a saved calculation. All other calculation data remains unchanged.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calculation updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SavedCalculationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Calculation not found or access denied")
    })
    public ResponseEntity<Map<String, Object>> updateCalculation(
            @Parameter(description = "Calculation ID") @PathVariable Long id,
            @Valid @RequestBody UpdateCalculationRequest request) {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            SavedCalculationResponse updatedCalculation = calculationHistoryService.updateCalculation(id, request,
                    clerkUserId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Calculation updated successfully");
            response.put("calculation", updatedCalculation);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    /**
     * Delete a saved calculation.
     * Permanently removes the calculation and all associated data (scenarios,
     * breakdowns, input params).
     *
     * @param id The calculation ID
     * @return Deletion confirmation message
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete calculation", description = "Permanently delete a saved calculation and all associated scenarios and breakdowns")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Calculation deleted successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DeleteCalculationResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "Calculation not found or access denied")
    })
    public ResponseEntity<?> deleteCalculation(
            @Parameter(description = "Calculation ID") @PathVariable Long id) {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            DeleteCalculationResponse response = calculationHistoryService.deleteCalculation(id, clerkUserId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    /**
     * Get calculation statistics for the current user.
     * Provides analytics including total calculations, total duties paid,
     * most used countries, recent activity, and shipping method breakdown.
     *
     * @return User's calculation statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get calculation statistics", description = "Retrieve analytics and statistics about the user's calculation history")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CalculationStatsResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<?> getUserStats() {
        try {
            String clerkUserId = AuthUtils.getCurrentUserId();
            CalculationStatsResponse stats = calculationHistoryService.getUserStats(clerkUserId);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }
}

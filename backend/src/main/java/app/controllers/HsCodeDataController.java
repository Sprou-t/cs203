package app.controllers;

import app.features.tariffs.services.HsCodeImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for HS Code data management operations
 */
@RestController
@RequestMapping("/api/admin/hscode")
@Hidden
public class HsCodeDataController {

    private final HsCodeImportService hsCodeImportService;

    public HsCodeDataController(HsCodeImportService hsCodeImportService) {
        this.hsCodeImportService = hsCodeImportService;
    }

    @PostMapping("/import-from-downloads")
    @Operation(summary = "Import HS codes from CSV file", description = "Imports HS codes from a CSV file located in the downloads directory")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Import completed successfully"),
            @ApiResponse(responseCode = "400", description = "Import failed due to file error"),
            @ApiResponse(responseCode = "500", description = "Import failed due to server error")
    })
    public ResponseEntity<Map<String, Object>> importFromDownloads() {
        Map<String, Object> response = new HashMap<>();

        try {
            String csvFilePath = "C:\\Users\\lauwe\\Downloads\\harmonized-system.csv";
            hsCodeImportService.importFromCsv(csvFilePath);
            long count = hsCodeImportService.getHsCodeCount();

            response.put("success", true);
            response.put("message", "Successfully imported HS codes!");
            response.put("totalRecords", count);
            response.put("filePath", csvFilePath);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("error", "Import failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/count")
    @Operation(summary = "Get HS code count", description = "Returns the total number of HS codes in the database")
    @ApiResponse(responseCode = "200", description = "Count retrieved successfully")
    public ResponseEntity<Long> getHsCodeCount() {
        long count = hsCodeImportService.getHsCodeCount();
        return ResponseEntity.ok(count);
    }

    @PostMapping("/clear-all")
    @Operation(summary = "Clear all HS codes", description = "Removes all HS codes from the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Clear operation completed"),
            @ApiResponse(responseCode = "500", description = "Clear operation failed")
    })
    public ResponseEntity<Map<String, Object>> clearAllHsCodes() {
        Map<String, Object> response = new HashMap<>();

        try {
            // TODO: Add method to clear all HS codes if needed
            response.put("success", true);
            response.put("message", "Feature not implemented yet");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Clear operation failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
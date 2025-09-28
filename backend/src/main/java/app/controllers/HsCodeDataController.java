package app.controllers;

import app.services.HsCodeImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Hidden;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/hscode")
@Hidden
public class HsCodeDataController {

    @Autowired
    private HsCodeImportService hsCodeImportService;

    @PostMapping("/import-from-downloads")
    public ResponseEntity<?> importFromDownloads() {
        try {
            String csvFilePath = "C:\\Users\\lauwe\\Downloads\\harmonized-system.csv";
            System.out.println("Starting import of HS codes from: " + csvFilePath);

            hsCodeImportService.importFromCsv(csvFilePath);
            long count = hsCodeImportService.getHsCodeCount();

            String message = "Successfully imported HS codes! Total records in database: " + count;
            System.out.println("✅ " + message);

            return ResponseEntity.ok().body("{\"message\": \"" + message + "\", \"totalRecords\": " + count + "}");
        } catch (IOException e) {
            String error = "Import failed: " + e.getMessage();
            System.err.println("❌ " + error);
            return ResponseEntity.badRequest().body("{\"error\": \"" + error + "\"}");
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getHsCodeCount() {
        long count = hsCodeImportService.getHsCodeCount();
        return ResponseEntity.ok(count);
    }

    @PostMapping("/clear-all")
    public ResponseEntity<?> clearAllHsCodes() {
        try {
            // Add method to clear all HS codes if needed
            return ResponseEntity.ok().body("{\"message\": \"Feature not implemented yet\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
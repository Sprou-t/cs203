package app.features.tariffs.controllers;

import app.features.tariffs.services.DataSeedingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/data-seeding")
@RequiredArgsConstructor
@Slf4j
public class DataSeedingController {

    private final DataSeedingService dataSeedingService;

    @PostMapping("/seed")
    public ResponseEntity<String> seedData() {
        try {
            log.info("Starting data seeding process...");
            dataSeedingService.seedAllData();
            return ResponseEntity.ok("Data seeding completed successfully!");
        } catch (Exception e) {
            log.error("Data seeding failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Data seeding failed: " + e.getMessage());
        }
    }

    @PostMapping("/clear")
    public ResponseEntity<String> clearData() {
        try {
            log.info("Starting data clearing process...");
            dataSeedingService.clearAllData();
            return ResponseEntity.ok("Data clearing completed successfully!");
        } catch (Exception e) {
            log.error("Data clearing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Data clearing failed: " + e.getMessage());
        }
    }

    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("Data seeding service is ready");
    }

    @GetMapping("/test-file")
    public ResponseEntity<String> testFile() {
        try {
            log.info("Testing file access...");
            String filePath = "../etl/data/dataframes/countries.csv";
            log.info("Trying to read file: {}", filePath);
            
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(filePath))) {
                String line = reader.readLine();
                log.info("First line: {}", line);
                return ResponseEntity.ok("File read successfully. First line: " + line);
            }
        } catch (Exception e) {
            log.error("File test failed: {}", e.getMessage(), e);
            return ResponseEntity.ok("File test failed: " + e.getMessage());
        }
    }

    @GetMapping("/test-db")
    public ResponseEntity<String> testDatabase() {
        try {
            log.info("Testing database operations...");
            dataSeedingService.testDatabaseConnection();
            return ResponseEntity.ok("Database test successful");
        } catch (Exception e) {
            log.error("Database test failed: {}", e.getMessage(), e);
            return ResponseEntity.ok("Database test failed: " + e.getMessage());
        }
    }

    @PostMapping("/seed-countries-only")
    public ResponseEntity<String> seedCountriesOnly() {
        try {
            log.info("Testing countries seeding only...");
            dataSeedingService.seedCountries();
            return ResponseEntity.ok("Countries seeding completed successfully!");
        } catch (Exception e) {
            log.error("Countries seeding failed: {}", e.getMessage(), e);
            return ResponseEntity.ok("Countries seeding failed: " + e.getMessage());
        }
    }

    @GetMapping("/check-data")
    public ResponseEntity<String> checkData() {
        try {
            log.info("Checking current database data...");
            String result = dataSeedingService.checkCurrentData();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Data check failed: {}", e.getMessage(), e);
            return ResponseEntity.ok("Data check failed: " + e.getMessage());
        }
    }

    @PostMapping("/fast-clear")
    public ResponseEntity<String> fastClearData() {
        try {
            log.info("Starting fast data clearing process...");
            dataSeedingService.fastClearAllData();
            return ResponseEntity.ok("Fast data clearing completed successfully!");
        } catch (Exception e) {
            log.error("Fast data clearing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Fast data clearing failed: " + e.getMessage());
        }
    }

    @PostMapping("/fast-seed")
    public ResponseEntity<String> fastSeedData() {
        try {
            log.info("Starting FAST data seeding process using PostgreSQL COPY...");
            dataSeedingService.fastSeedAllData();
            return ResponseEntity.ok("Fast data seeding completed successfully!");
        } catch (Exception e) {
            log.error("Fast data seeding failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Fast data seeding failed: " + e.getMessage());
        }
    }
}

package app.features.tariffs.services;

import app.features.tariffs.entities.*;
import app.features.tariffs.repositories.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
public class DataSeedingService {

    private static final Logger log = LoggerFactory.getLogger(DataSeedingService.class);

    @Autowired
    private CountryRepository countryRepository;
    
    @Autowired
    private AgreementRepository agreementRepository;
    
    @Autowired
    private AgreementTypeRepository agreementTypeRepository;
    
    @Autowired
    private HtsCodeRepository htsCodeRepository;
    
    @Autowired
    private TariffMeasureRepository tariffMeasureRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${app.data.seed.path:../etl/data/dataframes}")
    private String dataPath;
    
    private final java.util.Map<Long, Agreement> agreementCache = new java.util.HashMap<>();

    // CSV parsing method that handles quoted fields with commas
    private String[] parseCsvLine(String line) {
        // Pattern to match CSV fields, including quoted fields with commas
        Pattern csvPattern = Pattern.compile("(?:^|,)(?:\"([^\"]*(?:\"\"[^\"]*)*)\"|([^,]*))");
        java.util.List<String> fields = new java.util.ArrayList<>();
        java.util.regex.Matcher matcher = csvPattern.matcher(line);
        
        while (matcher.find()) {
            String field = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (field != null) {
                // Handle escaped quotes
                field = field.replace("\"\"", "\"");
                fields.add(field);
            }
        }
        
        return fields.toArray(new String[0]);
    }

    @Transactional
    public void seedAllData() {
        log.info("Starting data seeding process...");
        
        try {
            // Seed in order: Countries -> Agreements -> HTS Codes -> Tariff Measures
            seedCountries();
            seedAgreements();
            seedHtsCodes();
            seedTariffMeasures();
            
            log.info("Data seeding completed successfully!");
        } catch (Exception e) {
            log.error("Error during data seeding: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Data seeding failed: " + e.getMessage(), e);
        }
    }

    public void testDatabaseConnection() {
        try {
            log.info("Testing database connection...");
            long countryCount = countryRepository.count();
            log.info("Current country count: {}", countryCount);
            
            // Try to create a simple test country (let ID be auto-generated)
            Country testCountry = new Country();
            testCountry.setIso3("TST");
            testCountry.setCountry("Test Country");
            
            Country savedCountry = countryRepository.save(testCountry);
            log.info("Test country saved successfully with ID: {}", savedCountry.getId());
            
            // Clean up test country using the auto-generated ID
            countryRepository.deleteById(savedCountry.getId());
            log.info("Test country deleted successfully");
            
        } catch (Exception e) {
            log.error("Database test failed: {}", e.getMessage(), e);
            throw new RuntimeException("Database test failed", e);
        }
    }

    public String checkCurrentData() {
        try {
            log.info("Checking current database data...");
            
            long countryCount = countryRepository.count();
            long agreementTypeCount = agreementTypeRepository.count();
            long htsCodeCount = htsCodeRepository.count();
            long tariffMeasureCount = tariffMeasureRepository.count();
            
            String result = String.format(
                "Current database data:\n" +
                "- Countries: %d\n" +
                "- Agreements: %d\n" +
                "- HTS Codes: %d\n" +
                "- Tariff Measures: %d",
                countryCount, agreementTypeCount, htsCodeCount, tariffMeasureCount
            );
            
            log.info(result);
            return result;
            
        } catch (Exception e) {
            log.error("Data check failed: {}", e.getMessage(), e);
            throw new RuntimeException("Data check failed", e);
        }
    }

    @Transactional
    public void seedCountries() {
        log.info("Seeding countries...");
        String filePath = dataPath + "/countries.csv";
        log.info("Reading countries from: {}", filePath);
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                
                String[] values = parseCsvLine(line);
                if (values.length >= 3) {
                    Long countryId = Long.parseLong(values[0]);
                    String iso3 = values[1];
                    String countryName = values[2];
                    
                    // Check if country already exists by iso3 (since we can't set ID manually)
                    if (countryRepository.findByIso3(iso3).isEmpty()) {
                        Country country = new Country();
                        // Don't set ID - let it be auto-generated
                        country.setIso3(iso3);
                        country.setCountry(countryName);
                        
                        countryRepository.save(country);
                        log.debug("Saved country: {} ({})", countryName, iso3);
                    } else {
                        log.debug("Country {} already exists, skipping", countryName);
                    }
                }
            }
            
            log.info("Seeded {} countries", countryRepository.count());
        } catch (IOException e) {
            log.error("Error reading countries file: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to seed countries: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error seeding countries: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to seed countries: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void seedAgreements() {
        log.info("Seeding agreements...");
        String filePath = dataPath + "/agreements.csv";
        agreementCache.clear();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                
                String[] values = parseCsvLine(line);
                if (values.length >= 4) {
                    Long agreementId = Long.parseLong(values[0]);
                    String agreementName = values[1];
                    Long importCountryId = Long.parseLong(values[2]);
                    Long exportCountryId = Long.parseLong(values[3]);
                    
                    // Find the countries by ID
                    Country importCountry = countryRepository.findById(importCountryId).orElse(null);
                    Country exportCountry = countryRepository.findById(exportCountryId).orElse(null);
                    
                    if (importCountry != null && exportCountry != null) {
                        // Create AgreementType
                        AgreementType agreementType = new AgreementType();
                        agreementType.setId(agreementId);
                        agreementType.setAgreementType(agreementName);
                        agreementType.setDescription("Agreement between " + importCountry.getCountry() + " and " + exportCountry.getCountry());
                        agreementType.setCreatedAt(LocalDateTime.now());
                        agreementType.setUpdatedAt(LocalDateTime.now());
                        
                        agreementTypeRepository.save(agreementType);

                        // Create Agreement
                        Agreement agreement = agreementRepository
                                .findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(
                                        agreementName,
                                        importCountry.getIso3(),
                                        exportCountry.getIso3())
                                .orElseGet(() -> {
                                    Agreement newAgreement = new Agreement();
                                    newAgreement.setAgreement(agreementName);
                                    newAgreement.setImportCountry(importCountry);
                                    newAgreement.setExportCountry(exportCountry);
                                    newAgreement.setStatus(Agreement.Status.active);
                                    newAgreement.setEffectiveFrom(LocalDateTime.now());
                                    newAgreement.setCreatedBy("CSV_SEEDING");
                                    newAgreement.setUpdatedBy("CSV_SEEDING");
                                    return agreementRepository.save(newAgreement);
                                });
                        agreementCache.put(agreementId, agreement);
                    }
                }
            }
            
            log.info("Seeded {} agreements", agreementTypeRepository.count());
        } catch (IOException e) {
            log.error("Error reading agreements file: {}", e.getMessage());
            throw new RuntimeException("Failed to seed agreements", e);
        }
    }

    @Transactional
    public void seedHtsCodes() {
        log.info("Seeding HTS codes...");
        
        // Seed USA HTS codes
        seedHtsCodesForCountry("hts_codes_usa.csv", 237L);
        
        // Seed China HTS codes  
        seedHtsCodesForCountry("hts_codes_chn.csv", 45L);
    }

    private void seedHtsCodesForCountry(String fileName, Long countryId) {
        String filePath = dataPath + "/" + fileName;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                
                String[] values = parseCsvLine(line);
                if (values.length >= 6) {
                    Long htsCodeId = Long.parseLong(values[0]);
                    Long hts8 = Long.parseLong(values[1]);
                    String briefDescription = values[2];
                    Long importCountryId = Long.parseLong(values[3]);
                    String quantity1Code = values.length > 4 && !values[4].equals("NULL") ? values[4] : null;
                    String quantity2Code = values.length > 5 && !values[5].equals("NULL") ? values[5] : null;
                    
                    HtsCode htsCode = new HtsCode();
                    htsCode.setId(htsCodeId);
                    htsCode.setHtsCode(String.valueOf(hts8));
                    htsCode.setBriefDescription(briefDescription);
                    htsCode.setCountryCode(countryId == 237L ? "USA" : "CHN");
                    htsCode.setHts8(hts8);
                    htsCode.setImportCountryId(importCountryId);
                    htsCode.setQuantity1Code(quantity1Code);
                    htsCode.setQuantity2Code(quantity2Code);
                    htsCode.setCreatedAt(LocalDateTime.now());
                    htsCode.setUpdatedAt(LocalDateTime.now());
                    htsCode.setCreatedBy("ETL_SEEDING");
                    htsCode.setUpdatedBy("ETL_SEEDING");
                    htsCode.setEffectiveFrom(LocalDateTime.now());
                    
                    htsCodeRepository.save(htsCode);
                }
            }
            
            log.info("Seeded HTS codes for country {}", countryId);
        } catch (IOException e) {
            log.error("Error reading HTS codes file {}: {}", fileName, e.getMessage());
            throw new RuntimeException("Failed to seed HTS codes for " + fileName, e);
        }
    }

    @Transactional
    public void seedTariffMeasures() {
        log.info("Seeding tariff measures...");
        
        // Seed USA tariff measures
        seedTariffMeasuresForCountry("tariff_measures_usa.csv", 237L);
        
        // Seed China tariff measures
        seedTariffMeasuresForCountry("tariff_measures_chn.csv", 45L);
    }

    private void seedTariffMeasuresForCountry(String fileName, Long countryId) {
        String filePath = dataPath + "/" + fileName;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            int batchSize = 1000;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                
                String[] values = parseCsvLine(line);
                if (values.length >= 9) {
                    Long measureId = Long.parseLong(values[0]);
                    Long htsCodeId = Long.parseLong(values[1]);
                    Long agreementId = Long.parseLong(values[2]);
                    Long importCountryId = Long.parseLong(values[3]);
                    Integer year = Integer.parseInt(values[4]);
                    String rateTypeCode = values[5];
                    BigDecimal adValRate = values[6].equals("NULL") ? null : new BigDecimal(values[6]);
                    BigDecimal specificRate = values[7].equals("NULL") ? null : new BigDecimal(values[7]);
                    BigDecimal otherRate = values[8].equals("NULL") ? null : new BigDecimal(values[8]);
                    
                    TariffMeasure tariffMeasure = new TariffMeasure();
                    tariffMeasure.setId(measureId);
                    tariffMeasure.setHtsCode(htsCodeRepository.findById(htsCodeId).orElse(null));
                    Agreement agreement = agreementCache.get(agreementId);
                    if (agreement == null) {
                        log.warn("Agreement not found in cache for id {}. Skipping tariff measure {}", agreementId, measureId);
                        continue;
                    }
                    tariffMeasure.setAgreement(agreement);
                    tariffMeasure.setRateTypeCode(rateTypeCode);
                    tariffMeasure.setAdValRate(adValRate);
                    tariffMeasure.setSpecificRate(specificRate);
                    tariffMeasure.setOtherRate(otherRate);
                    tariffMeasure.setYear(year);
                    tariffMeasure.setCreatedAt(LocalDateTime.now());
                    tariffMeasure.setUpdatedAt(LocalDateTime.now());
                    tariffMeasure.setCreatedBy("ETL_SEEDING");
                    tariffMeasure.setUpdatedBy("ETL_SEEDING");
                    tariffMeasure.setEffectiveFrom(LocalDateTime.now());
                    
                    tariffMeasureRepository.save(tariffMeasure);
                    count++;
                    
                    if (count % batchSize == 0) {
                        log.info("Processed {} tariff measures for country {}", count, countryId);
                    }
                }
            }
            
            log.info("Seeded {} tariff measures for country {}", count, countryId);
        } catch (IOException e) {
            log.error("Error reading tariff measures file {}: {}", fileName, e.getMessage());
            throw new RuntimeException("Failed to seed tariff measures for " + fileName, e);
        }
    }

    @Transactional
    public void clearAllData() {
        log.info("Clearing all seeded data...");
        
        tariffMeasureRepository.deleteAll();
        htsCodeRepository.deleteAll();
        agreementTypeRepository.deleteAll();
        agreementRepository.deleteAll();
        agreementCache.clear();
        countryRepository.deleteAll();
        
        log.info("All data cleared successfully");
    }

    @Transactional
    public void fastClearAllData() {
        log.info("Fast clearing all data using TRUNCATE...");
        
        // Use TRUNCATE which is much faster than DELETE
        jdbcTemplate.execute("TRUNCATE TABLE tariff_measures CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE hts_codes CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE agreements CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE countries CASCADE");
        
        log.info("Fast data clearing completed!");
    }

    @Transactional
    public void fastSeedAllData() {
        log.info("Starting FAST data seeding using PostgreSQL COPY...");
        
        try {
            // Fast seed using COPY command (fastest possible method)
            fastSeedCountries();
            fastSeedAgreements();
            fastSeedHtsCodes();
            fastSeedTariffMeasures();
            
            log.info("Fast data seeding completed successfully!");
        } catch (Exception e) {
            log.error("Error during fast data seeding: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Fast data seeding failed: " + e.getMessage(), e);
        }
    }

    private void fastSeedCountries() {
        log.info("Fast seeding countries using chunked batch inserts...");
        String filePath = dataPath + "/countries.csv";
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            String insertSql = "INSERT INTO countries (country_id, iso3, country) VALUES (?, ?, ?)";
            java.util.List<Object[]> batchArgs = new java.util.ArrayList<>();
            int batchSize = 100; // Process in chunks of 100
            int totalProcessed = 0;
            
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 3) {
                    batchArgs.add(new Object[]{
                        Long.parseLong(fields[0]), // country_id
                        fields[1], // iso3
                        fields[2]  // country
                    });
                    
                    // Process in chunks to avoid memory issues
                    if (batchArgs.size() >= batchSize) {
                        jdbcTemplate.batchUpdate(insertSql, batchArgs);
                        totalProcessed += batchArgs.size();
                        log.info("Processed {} countries so far...", totalProcessed);
                        batchArgs.clear();
                    }
                }
            }
            
            // Process remaining records
            if (!batchArgs.isEmpty()) {
                jdbcTemplate.batchUpdate(insertSql, batchArgs);
                totalProcessed += batchArgs.size();
            }
            
            log.info("Fast seeded {} countries from {}", totalProcessed, filePath);
        } catch (Exception e) {
            log.error("Error fast seeding countries: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to fast seed countries: " + e.getMessage(), e);
        }
    }

    private void fastSeedAgreements() {
        log.info("Fast seeding agreements using chunked batch inserts...");
        String filePath = dataPath + "/agreements.csv";
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            String insertSql = "INSERT INTO agreements (agreement_id, agreement, import_country_id, export_country_id) VALUES (?, ?, ?, ?)";
            java.util.List<Object[]> batchArgs = new java.util.ArrayList<>();
            int batchSize = 100; // Process in chunks of 100
            int totalProcessed = 0;
            
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 4) {
                    batchArgs.add(new Object[]{
                        Long.parseLong(fields[0]), // agreement_id
                        fields[1], // agreement
                        Long.parseLong(fields[2]), // import_country_id
                        Long.parseLong(fields[3])  // export_country_id
                    });
                    
                    // Process in chunks to avoid memory issues
                    if (batchArgs.size() >= batchSize) {
                        jdbcTemplate.batchUpdate(insertSql, batchArgs);
                        totalProcessed += batchArgs.size();
                        log.info("Processed {} agreements so far...", totalProcessed);
                        batchArgs.clear();
                    }
                }
            }
            
            // Process remaining records
            if (!batchArgs.isEmpty()) {
                jdbcTemplate.batchUpdate(insertSql, batchArgs);
                totalProcessed += batchArgs.size();
            }
            
            log.info("Fast seeded {} agreements from {}", totalProcessed, filePath);
        } catch (Exception e) {
            log.error("Error fast seeding agreements: {}", e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to fast seed agreements: " + e.getMessage(), e);
        }
    }

    private void fastSeedHtsCodes() {
        log.info("Fast seeding HTS codes using COPY...");
        
        // Seed USA HTS codes
        fastSeedHtsCodesForCountry("hts_codes_usa.csv", "USA");
        
        // Seed China HTS codes  
        fastSeedHtsCodesForCountry("hts_codes_chn.csv", "CHN");
    }

    private void fastSeedHtsCodesForCountry(String fileName, String countryCode) {
        String filePath = dataPath + "/" + fileName;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            String insertSql = "INSERT INTO hts_codes (hts_code_id, hts_code, hts8, brief_description, import_country_id, quantity_1_code, quantity_2_code) VALUES (?, ?, ?, ?, ?, ?, ?)";
            java.util.List<Object[]> batchArgs = new java.util.ArrayList<>();
            int batchSize = 500; // Process in chunks of 500 for HTS codes
            int totalProcessed = 0;
            long idOffset = countryCode.equals("USA") ? 0 : 20000; // Offset to avoid ID conflicts
            
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 6) {
                    long adjustedId = Long.parseLong(fields[0]) + idOffset;
                    batchArgs.add(new Object[]{
                        adjustedId, // hts_code_id (adjusted to avoid conflicts)
                        "HTS" + adjustedId, // hts_code (use unique ID-based code)
                        fields[1].isEmpty() ? null : Long.parseLong(fields[1]), // hts8
                        fields[2], // brief_description
                        Long.parseLong(fields[3]), // import_country_id
                        fields[4].isEmpty() ? null : fields[4], // quantity_1_code
                        fields[5].isEmpty() ? null : fields[5]  // quantity_2_code
                    });
                    
                    // Process in chunks to avoid memory issues
                    if (batchArgs.size() >= batchSize) {
                        jdbcTemplate.batchUpdate(insertSql, batchArgs);
                        totalProcessed += batchArgs.size();
                        log.info("Processed {} HTS codes for {} so far...", totalProcessed, countryCode);
                        batchArgs.clear();
                    }
                }
            }
            
            // Process remaining records
            if (!batchArgs.isEmpty()) {
                jdbcTemplate.batchUpdate(insertSql, batchArgs);
                totalProcessed += batchArgs.size();
            }
            
            log.info("Fast seeded {} HTS codes for {} from {}", totalProcessed, countryCode, filePath);
        } catch (Exception e) {
            log.error("Error fast seeding HTS codes for {}: {}", countryCode, e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to fast seed HTS codes for " + countryCode + ": " + e.getMessage(), e);
        }
    }

    private void fastSeedTariffMeasures() {
        log.info("Fast seeding tariff measures using COPY...");
        
        // Seed USA tariff measures
        fastSeedTariffMeasuresForCountry("tariff_measures_usa.csv");
        
        // Seed China tariff measures
        fastSeedTariffMeasuresForCountry("tariff_measures_chn.csv");
    }

    private void fastSeedTariffMeasuresForCountry(String fileName) {
        String filePath = dataPath + "/" + fileName;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            String insertSql = "INSERT INTO tariff_measures (measure_id, hts_code_id, agreement_id, rate_type_code, ad_val_rate, specific_rate, other_rate) VALUES (?, ?, ?, ?, ?, ?, ?)";
            java.util.List<Object[]> batchArgs = new java.util.ArrayList<>();
            int batchSize = 1000; // Process in chunks of 1000 for tariff measures (largest dataset)
            int totalProcessed = 0;
            long idOffset = fileName.contains("usa") ? 0 : 20000; // Offset to match HTS code IDs
            long measureIdOffset = fileName.contains("usa") ? 0 : 1000000; // Offset for measure IDs
            
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 9) {
                    batchArgs.add(new Object[]{
                        Long.parseLong(fields[0]) + measureIdOffset, // measure_id (adjusted)
                        Long.parseLong(fields[1]) + idOffset, // hts_code_id (adjusted to match HTS codes)
                        Long.parseLong(fields[2]), // agreement_id
                        fields[5], // rate_type_code
                        fields[6].isEmpty() ? null : new BigDecimal(fields[6]), // ad_val_rate
                        fields[7].isEmpty() ? null : new BigDecimal(fields[7]), // specific_rate
                        fields[8].isEmpty() ? null : new BigDecimal(fields[8])  // other_rate
                    });
                    
                    // Process in chunks to avoid memory issues
                    if (batchArgs.size() >= batchSize) {
                        jdbcTemplate.batchUpdate(insertSql, batchArgs);
                        totalProcessed += batchArgs.size();
                        log.info("Processed {} tariff measures from {} so far...", totalProcessed, fileName);
                        batchArgs.clear();
                    }
                }
            }
            
            // Process remaining records
            if (!batchArgs.isEmpty()) {
                jdbcTemplate.batchUpdate(insertSql, batchArgs);
                totalProcessed += batchArgs.size();
            }
            
            log.info("Fast seeded {} tariff measures from {}", totalProcessed, filePath);
        } catch (Exception e) {
            log.error("Error fast seeding tariff measures from {}: {}", fileName, e.getMessage(), e);
            log.error("Full error details: ", e);
            throw new RuntimeException("Failed to fast seed tariff measures from " + fileName + ": " + e.getMessage(), e);
        }
    }
}

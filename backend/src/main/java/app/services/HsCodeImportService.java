package app.services;

import app.features.hscode.HsCode;
import app.features.hscode.HsCodeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class HsCodeImportService {
    
    private static final Logger logger = LoggerFactory.getLogger(HsCodeImportService.class);
    
    @Autowired
    private HsCodeRepository hsCodeRepository;
    
    @Transactional
    public void importFromCsv(String csvFilePath) throws IOException {
        List<HsCode> hsCodes = new ArrayList<>();
        int lineNumber = 0;
        int imported = 0;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFilePath))) {
            String line;
            
            // Skip header
            reader.readLine();
            lineNumber++;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                try {
                    String[] fields = parseCsvLine(line);
                    
                    if (fields.length >= 3) {
                        String section = fields[0].trim();
                        String hsCode = fields[1].trim();
                        String description = fields[2].trim();
                        
                        // Skip if hsCode is empty or less than 2 characters
                        if (hsCode.isEmpty() || hsCode.length() < 2) {
                            continue;
                        }
                        
                        // Check if already exists
                        if (!hsCodeRepository.existsByHsCode(hsCode)) {
                            HsCode entity = new HsCode();
                            entity.setHsCode(hsCode);
                            entity.setDescription(description);
                            entity.setCategory(section);
                            entity.setActive(true);
                            
                            hsCodes.add(entity);
                            imported++;
                            
                            // Batch save every 100 records
                            if (hsCodes.size() >= 100) {
                                hsCodeRepository.saveAll(hsCodes);
                                hsCodes.clear();
                                logger.info("Imported {} HS codes so far...", imported);
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Error parsing line {}: {} - {}", lineNumber, line, e.getMessage());
                }
            }
            
            // Save remaining records
            if (!hsCodes.isEmpty()) {
                hsCodeRepository.saveAll(hsCodes);
            }
            
            logger.info("Successfully imported {} HS codes from {}", imported, csvFilePath);
        }
    }
    
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Escaped quote
                    currentField.append('"');
                    i++; // Skip next quote
                } else {
                    // Toggle quote state
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                // Field separator
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(c);
            }
        }
        
        // Add last field
        fields.add(currentField.toString());
        
        return fields.toArray(new String[0]);
    }
    
    public long getHsCodeCount() {
        return hsCodeRepository.count();
    }
}
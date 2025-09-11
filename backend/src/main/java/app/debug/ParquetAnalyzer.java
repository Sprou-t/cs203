package app.debug;

import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.conf.Configuration;
import org.apache.parquet.avro.AvroParquetReader;
import org.apache.parquet.hadoop.ParquetReader;
import org.apache.hadoop.fs.Path;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class ParquetAnalyzer {

    public static void main(String[] args) {
        analyzeHtsParquet();
    }

    public static void analyzeHtsParquet() {
        String filePath = "C:/Users/lauwe/side_projects/cs203/backend/data/hts_data.parquet";

        try {
            Configuration conf = new Configuration();
            conf.set("fs.hdfs.impl", org.apache.hadoop.hdfs.DistributedFileSystem.class.getName());
            conf.set("fs.file.impl", org.apache.hadoop.fs.LocalFileSystem.class.getName());

            Path path = new Path(filePath);

            ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(path)
                    .withConf(conf)
                    .build();

            GenericRecord record;
            int totalRows = 0;
            int validRows = 0;
            int invalidRows = 0;
            Set<String> htsCodes = new HashSet<>();
            Set<String> countryCodes = new HashSet<>();
            Set<String> issues = new HashSet<>();

            System.out.println("=== HTS Parquet File Analysis ===");
            System.out.println("File: " + filePath);
            System.out.println();

            // Show first 10 records for structure understanding
            System.out.println("=== First 10 Records ===");
            int displayCount = 0;

            while ((record = reader.read()) != null && displayCount < 10) {
                totalRows++;
                displayCount++;

                try {
                    String htsCode = record.get("hts_code") != null ? record.get("hts_code").toString() : null;
                    String countryCode = record.get("country_code") != null ? record.get("country_code").toString() : null;
                    String description = record.get("brief_description") != null ? record.get("brief_description").toString() : null;

                    System.out.println("Record " + totalRows + ":");
                    System.out.println("  hts_code: " + htsCode);
                    System.out.println("  country_code: " + countryCode);
                    System.out.println("  description: " + (description != null ? description.substring(0, Math.min(50, description.length())) + "..." : "null"));

                    // Validate record
                    boolean isValid = true;
                    if (htsCode == null || htsCode.trim().isEmpty()) {
                        issues.add("Empty HTS code");
                        isValid = false;
                    }
                    if (countryCode == null || countryCode.trim().isEmpty()) {
                        issues.add("Empty country code");
                        isValid = false;
                    }
                    if (description == null || description.trim().isEmpty()) {
                        issues.add("Empty description");
                        isValid = false;
                    }

                    if (isValid) {
                        validRows++;
                        htsCodes.add(htsCode);
                        countryCodes.add(countryCode);
                    } else {
                        invalidRows++;
                    }

                } catch (Exception e) {
                    invalidRows++;
                    issues.add("Parse error: " + e.getMessage());
                    System.out.println("  ERROR: " + e.getMessage());
                }
                System.out.println();
            }

            // Continue counting remaining records
            while ((record = reader.read()) != null) {
                totalRows++;

                try {
                    String htsCode = record.get("hts_code") != null ? record.get("hts_code").toString() : null;
                    String countryCode = record.get("country_code") != null ? record.get("country_code").toString() : null;
                    String description = record.get("brief_description") != null ? record.get("brief_description").toString() : null;

                    boolean isValid = true;
                    if (htsCode == null || htsCode.trim().isEmpty()) {
                        issues.add("Empty HTS code");
                        isValid = false;
                    }
                    if (countryCode == null || countryCode.trim().isEmpty()) {
                        issues.add("Empty country code");
                        isValid = false;
                    }
                    if (description == null || description.trim().isEmpty()) {
                        issues.add("Empty description");
                        isValid = false;
                    }

                    if (isValid) {
                        validRows++;
                        htsCodes.add(htsCode);
                        countryCodes.add(countryCode);
                    } else {
                        invalidRows++;
                    }

                } catch (Exception e) {
                    invalidRows++;
                    issues.add("Parse error: " + e.getMessage());
                }
            }

            reader.close();

            // Print summary
            System.out.println("=== Analysis Summary ===");
            System.out.println("Total rows in parquet: " + totalRows);
            System.out.println("Valid rows: " + validRows);
            System.out.println("Invalid rows: " + invalidRows);
            System.out.println("Unique HTS codes: " + htsCodes.size());
            System.out.println("Unique country codes: " + countryCodes.size());
            System.out.println();

            System.out.println("=== Country Codes Found ===");
            countryCodes.stream().sorted().forEach(System.out::println);
            System.out.println();

            if (!issues.isEmpty()) {
                System.out.println("=== Issues Found ===");
                issues.forEach(System.out::println);
            }

            System.out.println();
            System.out.println("=== Comparison with Database ===");
            System.out.println("Database has 12,917 HTS codes");
            System.out.println("Parquet has " + validRows + " valid rows");
            if (validRows != 12917) {
                System.out.println("MISMATCH: Expected 12,917 but parquet has " + validRows + " valid rows");
                System.out.println("Difference: " + (12917 - validRows) + " rows");
            } else {
                System.out.println("ROW COUNT MATCHES!");
            }

        } catch (IOException e) {
            System.err.println("Error reading parquet file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
package app.features.tariffs.utilities;

import app.features.tariffs.entities.*;
import app.features.tariffs.repositories.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.conf.Configuration;
import org.apache.parquet.avro.AvroParquetReader;
import org.apache.parquet.hadoop.ParquetReader;
import org.apache.parquet.hadoop.ParquetFileReader;
import org.apache.parquet.hadoop.util.HadoopInputFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@Profile({ "default", "dev" })
public class ParquetTariffSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ParquetTariffSeeder.class);
    private final CountryRepository countryRepository;
    private final HsCodeRepository hsCodeRepository;
    private final HtsCodeRepository htsCodeRepository;
    private final AgreementRepository agreementRepository;
    private final AgreementTypeRepository agreementTypeRepository;
    private final TariffMeasureRepository tariffMeasureRepository;

    private final Map<Long, Country> sourceCountryIdToCountry = new HashMap<>();
    private final Map<Long, HtsCode> sourceHtsIdToHts = new HashMap<>();
    private final Map<Long, AgreementType> sourceAgreementIdToAgreement = new HashMap<>();

    @Value("${seed.tariffs.enabled:false}")
    private boolean seedEnabled;

    @Value("${seed.tariffs.dataDir:data}")
    private String dataDir;

    public ParquetTariffSeeder(CountryRepository countryRepository,
            HsCodeRepository hsCodeRepository,
            HtsCodeRepository htsCodeRepository,
            AgreementRepository agreementRepository,
            AgreementTypeRepository agreementTypeRepository,
            TariffMeasureRepository tariffMeasureRepository) {
        this.countryRepository = countryRepository;
        this.hsCodeRepository = hsCodeRepository;
        this.htsCodeRepository = htsCodeRepository;
        this.agreementRepository = agreementRepository;
        this.agreementTypeRepository = agreementTypeRepository;
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!seedEnabled) {
            log.debug("Tariff seeding disabled (seed.tariffs.enabled=false)");
            return;
        }

        Path base = Path.of(dataDir);
        if (!Files.exists(base)) {
            log.warn("Tariff seeding skipped: data directory not found: {} (cwd: {})", base.toAbsolutePath(),
                    Path.of("").toAbsolutePath());
            return;
        }

        log.info("Tariff seeding process starting from {}", base.toAbsolutePath());

        log.info("Building lookup maps from parquet files...");
        seedCountries(base.resolve("countries_data.parquet"));
        seedHs(base.resolve("hts_data.parquet"));
        seedAgreements(base.resolve("agreements_data.parquet"));
        log.info("Lookup maps built.");

        log.info("Starting resumable seeding of tariff measures...");
        seedTariffMeasures(base.resolve("tariff_measure_data.parquet"));

        log.info("Tariff seeding process finished.");
    }

    @Transactional
    public void seedCountries(Path parquetPath) throws Exception {
        if (!Files.exists(parquetPath)) {
            log.warn("Countries parquet not found: {}", parquetPath.toAbsolutePath());
            return;
        }
        int seen = 0;
        int inserted = 0;
        try (ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(
                new org.apache.hadoop.fs.Path(parquetPath.toAbsolutePath().toString()))
                .withConf(new Configuration())
                .build()) {
            GenericRecord rec;
            while ((rec = reader.read()) != null) {
                seen++;
                Long sourceCountryId = getLong(rec, "country_id");
                String iso3 = getString(rec, "iso3");
                String name = coalesce(getString(rec, "country"), getString(rec, "name"));
                if (iso3 == null || iso3.isBlank())
                    continue;
                Country saved = countryRepository.findByIso3(iso3.trim()).orElse(null);
                if (saved == null) {
                    saved = findOrCreateCountry(iso3.trim(), name);
                    inserted++;
                }
                if (sourceCountryId != null) {
                    sourceCountryIdToCountry.put(sourceCountryId, saved);
                }
            }
        }
        log.info("Seed countries: seen={}, inserted={}", seen, inserted);
    }

    @Transactional
    public void seedHs(Path parquetPath) throws Exception {
        if (!Files.exists(parquetPath)) {
            log.warn("HTS parquet not found: {}", parquetPath.toAbsolutePath());
            return;
        }
        int seen = 0;
        int inserted = 0;
        try (ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(
                new org.apache.hadoop.fs.Path(parquetPath.toAbsolutePath().toString()))
                .withConf(new Configuration())
                .build()) {
            GenericRecord rec;
            while ((rec = reader.read()) != null) {
                seen++;
                Long sourceHtsId = getLong(rec, "hts_code_id");
                Long htsNumeric = getLong(rec, "hts_code");
                String hts = htsNumeric != null ? String.valueOf(htsNumeric) : getString(rec, "hts_code");
                String brief = coalesce(getString(rec, "brief_description"), getString(rec, "description"));
                Long sourceCountryId = getLong(rec, "country_code");
                String q1 = coalesce(getString(rec, "quantity_1_code"), getString(rec, "qty1"));
                String q2 = coalesce(getString(rec, "quantity_2_code"), getString(rec, "qty2"));
                if (hts == null || sourceCountryId == null)
                    continue;
                Country country = sourceCountryIdToCountry.get(sourceCountryId);
                if (country == null) {
                    log.warn("HTS row references unknown country_id={} (skipping)", sourceCountryId);
                    continue;
                }
                HtsCode saved = htsCodeRepository.findByHtsCodeAndCountryCode(hts.trim(), country.getIso3())
                        .orElse(null);
                if (saved == null) {
                    saved = findOrCreateHts(hts.trim(), country, brief, q1, q2);
                    inserted++;
                }
                if (sourceHtsId != null) {
                    sourceHtsIdToHts.put(sourceHtsId, saved);
                }
            }
        }
        log.info("Seed hts_codes: seen={}, inserted={}", seen, inserted);
    }

    @Transactional
    public void seedAgreements(Path parquetPath) throws Exception {
        if (!Files.exists(parquetPath)) {
            log.warn("Agreements parquet not found: {}", parquetPath.toAbsolutePath());
            return;
        }
        int seen = 0;
        int inserted = 0;
        try (ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(
                new org.apache.hadoop.fs.Path(parquetPath.toAbsolutePath().toString()))
                .withConf(new Configuration())
                .build()) {
            GenericRecord rec;
            while ((rec = reader.read()) != null) {
                seen++;
                Long sourceAgreementId = getLong(rec, "agreement_id");
                String agreementName = coalesce(getString(rec, "agreement"), getString(rec, "agreement_name"));
                Long importCountryId = getLong(rec, "import_country_id");
                Long exportCountryId = getLong(rec, "export_country_id");
                if (agreementName == null || importCountryId == null || exportCountryId == null)
                    continue;
                Country importCountry = sourceCountryIdToCountry.get(importCountryId);
                Country exportCountry = sourceCountryIdToCountry.get(exportCountryId);
                if (importCountry == null || exportCountry == null) {
                    log.warn("Agreement row references unknown country ids import={}, export={} (skipping)",
                            importCountryId, exportCountryId);
                    continue;
                }
                AgreementType savedType = agreementTypeRepository.findByAgreementType(agreementName.trim()).orElse(null);
                if (savedType == null) {
                    savedType = findOrCreateAgreementType(agreementName.trim());
                    inserted++;
                }
                Agreement savedAgreement = agreementRepository
                        .findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(
                                agreementName.trim(),
                                importCountry.getIso3(),
                                exportCountry.getIso3())
                        .orElseGet(() -> {
                            Agreement agreement = new Agreement();
                            agreement.setAgreement(agreementName.trim());
                            agreement.setImportCountry(importCountry);
                            agreement.setExportCountry(exportCountry);
                            agreement.setStatus(Agreement.Status.active);
                            agreement.setEffectiveFrom(java.time.LocalDateTime.now());
                            agreement.setEffectiveTo(null);
                            agreement.setCreatedBy("PARQUET_SEEDER");
                            agreement.setUpdatedBy("PARQUET_SEEDER");
                            return agreementRepository.save(agreement);
                        });
                if (sourceAgreementId != null) {
                    sourceAgreementIdToAgreement.put(sourceAgreementId, savedAgreement);
                }
            }
        }
        log.info("Seed agreements: seen={}, inserted={}", seen, inserted);
    }

    public void seedTariffMeasures(Path parquetPath) throws Exception {
        if (!Files.exists(parquetPath)) {
            log.warn("Tariff measures parquet not found: {}", parquetPath.toAbsolutePath());
            return;
        }

        long totalRows = getTotalRowCount(parquetPath);
        long existingMeasures = tariffMeasureRepository.count();

        if (totalRows != -1) {
            log.info("Total records in file: {}. Existing in DB: {}. Records to process: {}", totalRows, existingMeasures, totalRows - existingMeasures);
        }

        int seen = 0;
        int insertedThisRun = 0;
        int skipped = 0;
        int nullHts = 0;
        int nullAgreement = 0;
        int notFoundHts = 0;
        int notFoundAgreement = 0;
        final int BATCH_SIZE = 200;
        List<TariffMeasure> batch = new ArrayList<>(BATCH_SIZE);

        try (ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(
                new org.apache.hadoop.fs.Path(parquetPath.toAbsolutePath().toString()))
                .withConf(new Configuration())
                .build()) {

            if (existingMeasures > 0) {
                log.info("Resuming seeding. Skipping {} already processed records.", existingMeasures);
                for (long i = 0; i < existingMeasures; i++) {
                    if (reader.read() == null) {
                        log.info("All records were already processed.");
                        return;
                    }
                    seen++;
                }
                log.info("Skipped {} records. Starting insertion.", seen);
            }

            GenericRecord rec;
            while ((rec = reader.read()) != null) {
                seen++;

                Long sourceHtsId = getLong(rec, "hts_code_id");
                Long sourceAgreementId = getLong(rec, "agreement_id");
                String rateType = coalesce(getString(rec, "rate_type_code"), getString(rec, "rate_type"));
                BigDecimal adVal = getBigDecimal(rec, "ad_val_rate");
                BigDecimal specific = getBigDecimal(rec, "specific_rate");
                BigDecimal other = getBigDecimal(rec, "other_rate");

                if (seen > 24400 && seen <= 24600) {
                    log.info("Processing record {}: ad_val_rate={}, specific_rate={}, other_rate={}", seen, adVal, specific, other);
                }

                if (sourceHtsId == null) {
                    nullHts++;
                    skipped++;
                    continue;
                }
                if (sourceAgreementId == null) {
                    nullAgreement++;
                    skipped++;
                    continue;
                }

                AgreementType agreementType = sourceAgreementIdToAgreement.get(sourceAgreementId);
                HtsCode htsCode = sourceHtsIdToHts.get(sourceHtsId);

                if (htsCode == null) {
                    notFoundHts++;
                    skipped++;
                    continue;
                }
                if (agreementType == null) {
                    notFoundAgreement++;
                    skipped++;
                    continue;
                }

                TariffMeasure measure = new TariffMeasure();
                measure.setHtsCode(htsCode);
                measure.setAgreementType(agreementType);
                measure.setRateTypeCode(rateType != null ? rateType.trim() : "");
                measure.setAdValRate(adVal);
                measure.setSpecificRate(specific);
                measure.setOtherRate(other);
                batch.add(measure);

                if (batch.size() == BATCH_SIZE) {
                    try {
                        tariffMeasureRepository.saveAll(batch);
                        insertedThisRun += batch.size();
                        batch.clear();
                        if (totalRows != -1) {
                            log.info("Progress: {} / {} records transferred.", (existingMeasures + insertedThisRun), totalRows);
                        } else {
                            log.info("Transferred {} records in this run.", insertedThisRun);
                        }
                    } catch (Exception e) {
                        log.error("Error saving batch of tariff measures. Seeding will stop. You can resume it later.", e);
                        throw e;
                    }
                }
            }

            if (!batch.isEmpty()) {
                try {
                    tariffMeasureRepository.saveAll(batch);
                    insertedThisRun += batch.size();
                    if (totalRows != -1) {
                        log.info("Progress: {} / {} records transferred.", (existingMeasures + insertedThisRun), totalRows);
                    }
                } catch (Exception e) {
                    log.error("Error saving final batch of tariff measures. Seeding will stop. You can resume it later.", e);
                    throw e;
                }
            }
        }
        log.info(
                "Seed tariff_measures: seen={}, insertedThisRun={}, skipped={} (nullHts={}, nullAgreement={}, notFoundHts={}, notFoundAgreement={})",
                seen, insertedThisRun, skipped, nullHts, nullAgreement, notFoundHts, notFoundAgreement);
    }

    private Country findOrCreateCountry(String iso3, String name) {
        Optional<Country> existing = countryRepository.findByIso3(iso3);
        if (existing.isPresent())
            return existing.get();
        Country created = new Country();
        created.setIso3(iso3);
        created.setCountry(name != null ? name : iso3);
        return countryRepository.save(created);
    }

    private AgreementType findOrCreateAgreementType(String agreementName) {
        return agreementTypeRepository.findByAgreementType(agreementName)
                .orElseGet(() -> {
                    AgreementType at = new AgreementType();
                    at.setAgreementType(agreementName);
                    at.setDescription("Auto-generated from parquet data");
                    return agreementTypeRepository.save(at);
                });
    }

    private HtsCode findOrCreateHts(String htsCode, Country country, String briefDescription,
            String q1, String q2) {
        return htsCodeRepository.findByHtsCodeAndCountryCode(htsCode, country.getIso3())
                .orElseGet(() -> {
                    HtsCode h = new HtsCode();
                    h.setHtsCode(htsCode);
                    h.setCountryCode(country.getIso3());
                    h.setBriefDescription(briefDescription);
                    h.setQuantity1Code(q1);
                    h.setQuantity2Code(q2);
                    return htsCodeRepository.save(h);
                });
    }

    private long getTotalRowCount(Path parquetPath) {
        try (ParquetFileReader reader = ParquetFileReader.open(HadoopInputFile.fromPath(new org.apache.hadoop.fs.Path(parquetPath.toUri()), new Configuration()))) {
            return reader.getRecordCount();
        } catch (Exception e) {
            log.warn("Could not determine total row count for {}. Progress will not be shown as a total.", parquetPath.toAbsolutePath(), e);
            return -1;
        }
    }

    private static String getString(GenericRecord rec, String field) {
        Object val = getField(rec, field);
        return val == null ? null : val.toString();
    }

    private static BigDecimal getBigDecimal(GenericRecord rec, String field) {
        Object val = getField(rec, field);
        if (val == null)
            return null;
        if (val instanceof BigDecimal bd)
            return bd;
        if (val instanceof Number n)
            return new BigDecimal(n.toString());
        try {
            return new BigDecimal(val.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private static String coalesce(String a, String b) {
        return (a != null && !a.isBlank()) ? a : b;
    }

    private static Object getField(GenericRecord rec, String field) {
        return rec.getSchema().getField(field) == null ? null : rec.get(field);
    }

    private static Long getLong(GenericRecord rec, String field) {
        Object val = getField(rec, field);
        if (val == null)
            return null;
        if (val instanceof Long l)
            return l;
        if (val instanceof Number n)
            return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (Exception e) {
            return null;
        }
    }
}

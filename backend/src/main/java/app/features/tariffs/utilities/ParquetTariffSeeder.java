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
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.conf.Configuration;
import org.apache.parquet.avro.AvroParquetReader;
import org.apache.parquet.hadoop.ParquetReader;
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
    private final TariffMeasureRepository tariffMeasureRepository;

    // Temporary source-id → entity maps (built during seeding from parquet schemas)
    private final Map<Long, Country> sourceCountryIdToCountry = new HashMap<>();
    private final Map<Long, HtsCode> sourceHtsIdToHts = new HashMap<>();
    private final Map<Long, Agreement> sourceAgreementIdToAgreement = new HashMap<>();

    @Value("${seed.tariffs.enabled:false}")
    private boolean seedEnabled;

    @Value("${seed.tariffs.dataDir:data}")
    private String dataDir;

    public ParquetTariffSeeder(CountryRepository countryRepository,
            HsCodeRepository hsCodeRepository,
            HtsCodeRepository htsCodeRepository,
            AgreementRepository agreementRepository,
            TariffMeasureRepository tariffMeasureRepository) {
        this.countryRepository = countryRepository;
        this.hsCodeRepository = hsCodeRepository;
        this.htsCodeRepository = htsCodeRepository;
        this.agreementRepository = agreementRepository;
        this.tariffMeasureRepository = tariffMeasureRepository;
    }

    @Override
    @Transactional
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

        long countriesCount = countryRepository.count();
        long htsCount = htsCodeRepository.count();
        long agreementsCount = agreementRepository.count();
        long measuresCount = tariffMeasureRepository.count();

        log.info(
                "Tariff seeding starting from {} (countries={}, hts_codes={}, agreements={}, tariff_measures={})",
                base.toAbsolutePath(), countriesCount, htsCount, agreementsCount, measuresCount);

        // Always read parquet to populate source-id → entity maps; insert only if
        // missing
        seedCountries(base.resolve("countries_data.parquet"));
        seedHs(base.resolve("hts_data.parquet"));
        seedAgreements(base.resolve("agreements_data.parquet"));
        // Only measures depend on the maps being fully built; insert missing measures
        seedTariffMeasures(base.resolve("tariff_measure_data.parquet"));

        log.info("Tariff seeding finished");
    }

    private boolean databaseIsEmpty() {
        return countryRepository.count() == 0
                && htsCodeRepository.count() == 0
                && agreementRepository.count() == 0
                && tariffMeasureRepository.count() == 0;
    }

    private void seedCountries(Path parquetPath) throws Exception {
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

    private void seedHs(Path parquetPath) throws Exception {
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
                // hts_code is numeric in parquet → store as string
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

    private void seedAgreements(Path parquetPath) throws Exception {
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
                Agreement saved = agreementRepository
                        .findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(agreementName.trim(),
                                importCountry.getIso3(), exportCountry.getIso3())
                        .orElse(null);
                if (saved == null) {
                    saved = findOrCreateAgreement(agreementName.trim(), importCountry, exportCountry);
                    inserted++;
                }
                if (sourceAgreementId != null) {
                    sourceAgreementIdToAgreement.put(sourceAgreementId, saved);
                }
            }
        }
        log.info("Seed agreements: seen={}, inserted={}", seen, inserted);
    }

    private void seedTariffMeasures(Path parquetPath) throws Exception {
        if (!Files.exists(parquetPath)) {
            log.warn("Tariff measures parquet not found: {}", parquetPath.toAbsolutePath());
            return;
        }
        int seen = 0;
        int inserted = 0;
        int skipped = 0;
        try (ParquetReader<GenericRecord> reader = AvroParquetReader.<GenericRecord>builder(
                new org.apache.hadoop.fs.Path(parquetPath.toAbsolutePath().toString()))
                .withConf(new Configuration())
                .build()) {
            GenericRecord rec;
            while ((rec = reader.read()) != null) {
                seen++;
                Long sourceHtsId = getLong(rec, "hts_code_id");
                Long sourceAgreementId = getLong(rec, "agreement_id");
                String rateType = coalesce(getString(rec, "rate_type_code"), getString(rec, "rate_type"));
                BigDecimal adVal = getBigDecimal(rec, "ad_val_rate");
                BigDecimal specific = getBigDecimal(rec, "specific_rate");
                BigDecimal other = getBigDecimal(rec, "other_rate");

                if (sourceHtsId == null || sourceAgreementId == null) {
                    skipped++;
                    continue;
                }

                Agreement agreement = sourceAgreementIdToAgreement.get(sourceAgreementId);
                HtsCode htsCode = sourceHtsIdToHts.get(sourceHtsId);
                if (agreement == null || htsCode == null) {
                    skipped++;
                    continue;
                }
                createTariffMeasure(htsCode, agreement, rateType != null ? rateType.trim() : "", adVal, specific,
                        other);
                inserted++;
            }
        }
        log.info("Seed tariff_measures: seen={}, inserted={}, skipped={}", seen, inserted, skipped);
    }

    // Helper upsert-like utilities
    private Country findOrCreateCountry(String iso3, String name) {
        Optional<Country> existing = countryRepository.findByIso3(iso3);
        if (existing.isPresent())
            return existing.get();
        Country created = new Country();
        created.setIso3(iso3);
        created.setName(name != null ? name : iso3);
        return countryRepository.save(created);
    }

    private Agreement findOrCreateAgreement(String agreementName, Country importCountry, Country exportCountry) {
        return agreementRepository
                .findByAgreementAndImportCountry_Iso3AndExportCountry_Iso3(
                        agreementName, importCountry.getIso3(), exportCountry.getIso3())
                .orElseGet(() -> {
                    Agreement a = new Agreement();
                    a.setAgreement(agreementName);
                    a.setImportCountry(importCountry);
                    a.setExportCountry(exportCountry);
                    return agreementRepository.save(a);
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

    private void createTariffMeasure(HtsCode hts, Agreement agreement, String rateType,
            BigDecimal adVal, BigDecimal specific, BigDecimal other) {
        TariffMeasure measure = new TariffMeasure();
        measure.setHtsCode(hts);
        measure.setAgreement(agreement);
        measure.setRateTypeCode(rateType);
        measure.setAdValRate(adVal);
        measure.setSpecificRate(specific);
        measure.setOtherRate(other);
        tariffMeasureRepository.save(measure);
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
        // Avoid AvroRuntimeException when requesting non-existent schema field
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

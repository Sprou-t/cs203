# Database migrations and one-time seeding

This project uses Flyway for schema migrations and Hibernate set to validate (not mutate) the schema. For tariff data, we provide a one-time Parquet seeder you can enable locally.

## Components

- Flyway: runs versioned SQL files in `backend/src/main/resources/db/migration/`.
- Hibernate: `spring.jpa.hibernate.ddl-auto=validate` so startup fails if entities and schema drift.
- Parquet seeder: reads `data/*.parquet` and inserts into the tariff tables once.

## Fresh database (0 → 1)

- On app start, Flyway applies `V1__init.sql` to create:
  - `countries`, `hs_codes`, `hts_codes`, `agreements`, `tariff_measures`
  - `users`, `todos`, `exchange_rates`
- Keep Flyway as the only tool that changes schema across environments.

Example config (already set in `application.yml`):

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
    locations: classpath:db/migration
```

## One-time tariff seeding from Parquet

- Place files under `backend/data/` (default) with exact names:
  - `countries_data.parquet`
  - `hts_data.parquet`
  - `agreements_data.parquet`
  - `tariff_measure_data.parquet`
- Run once with seeding enabled:

```bash
cd backend
SEED_TARIFFS_ENABLED=true ./mvnw spring-boot:run
```

- After success, stop the app and run normally (seeding disabled by default).

Notes

- Seeder expects these parquet schemas (IDs are used to link rows):
  - Country: `country_id`, `iso3`, `country`
  - HTS: `hts_code_id`, `hts_code` (numeric stored as string), `country_code`, `quantity_1_code`, `quantity_2_code`
  - Agreement: `agreement_id`, `agreement`, `import_country_id`, `export_country_id`
  - Tariff_Measure: `measure_id`, `hts_code_id`, `agreement_id`, `rate_type_code`, `ad_val_rate`, `specific_rate`, `other_rate`
- Logs will show `seen/inserted/skipped` counts per file and warn on missing files/IDs.
- You can change the directory via `-Dseed.tariffs.dataDir=some/dir`.

## Local reset (dev-only)

- Prefer creating a new empty database, then restart the app to re-apply `V1`.
- Alternatively (dev only), you can run a clean and re-apply:

```bash
# WARNING: never run against shared/staging/prod DBs
# Use DB admin tooling or a separate local DB instance instead.
```

## Daily workflow for schema changes

1. Change entities as needed.
2. Add a new migration `V2__<change>.sql` with explicit SQL.
3. Start the app; Flyway applies `V2`, then Hibernate validates.
4. Commit entity + migration together.

Gotchas

- Ensure entity column names match SQL (naming strategy).
- Align identity/sequence strategy with your SQL definitions.
- Make additive, backward-compatible changes first; remove columns later.

## Troubleshooting

- "Found non-empty schema(s) but no schema history table" → When adopting an existing DB, set `spring.flyway.baseline-on-migrate=true` once, then create `V2+` for future changes.
- Seeder inserted 0 `tariff_measures` → ensure `hts` and `agreements` parquet files were processed first and share the same IDs referenced by `tariff_measure_data.parquet`.

# Database migration workflow (Flyway)

A concise, repeatable process to evolve the database schema with Flyway. This guide intentionally excludes data seeding. See the separate seeding guide if needed.

## Principles

- Flyway owns schema changes; Hibernate validates (`ddl-auto=validate`).
- Every schema change is captured in a versioned migration committed to git.
- Migrations are forward‑only; prefer additive, backward‑compatible changes.

## Where migrations live

- `backend/src/main/resources/db/migration/`
  - Versioned: `V1__init.sql`, `V2__add_users_status.sql`, `V3__add_indexes.sql` …
  - Repeatable (optional): `R__views.sql`, `R__materialized_views.sql`

## Naming & ordering

- `V<integer>__<snake_or_kebab_title>.sql` (two underscores between version and title)
- Keep versions linear, no gaps (CI/CD will run them in lexicographic order).

## Typical change flow

1. Update entities (or plan the change first if SQL‑only).
2. Create a new migration file, e.g. `V2__add_status_to_user.sql`:

```sql
ALTER TABLE users ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
-- Optional: backfill/normalize here
-- Optional: tighten later
-- ALTER TABLE users ALTER COLUMN status DROP DEFAULT;
```

3. Start the app locally; Flyway runs pending migrations, then Hibernate validates.
4. Verify locally (queries, app behaviour).
5. Commit entity + migration together and open a PR.

## Local testing tips

- Fresh DB bootstrapping: just start the app; `V1__init.sql` creates all tables.
- Validations: startup fails if entities and DB drift (by design).
- Idempotency: write migrations to succeed on a fresh DB and no‑op safely if objects already exist (use `IF NOT EXISTS` where reasonable).

## Backward‑compatible rollout pattern

1. Additive first (add new columns/indexes with defaults or nullability).
2. Deploy app using the new structure.
3. Backfill/normalize data in a follow‑up migration if needed.
4. Remove old columns/constraints in a later migration once code no longer uses them.

## Baseline for existing databases

- If adopting an already‑populated DB, run once (per environment):

```yaml
spring:
  flyway:
    baseline-on-migrate: true
    baseline-version: 1
```

- Then start your first authored change at `V2__...`. Remove the baseline setting afterwards.

## Rollback strategy

- Prefer forward fixes (new migrations) rather than altering/removing history.
- If a migration causes issues in an environment, deploy a new `Vx+1` that reverts or compensates safely.

## Conventions & gotchas

- Keep DDL in SQL (not Java) unless logic is required.
- Align JPA annotations with SQL names (columns, indexes, constraints).
- Use explicit index names and constraint names for clarity and later changes.
- Be careful with non‑transactional DDL on some databases; split risky changes.

## Example checklist (PR)

- Migration file present and named `Vx__...sql`.
- SQL is safe on fresh DB and existing DB (idempotent where feasible).
- Entities match SQL (Hibernate validate passes locally).
- Tests/queries updated as needed.

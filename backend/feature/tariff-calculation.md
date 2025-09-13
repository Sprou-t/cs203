# Tariff Calculation Feature

This feature exposes an API to compute import duty using HTS code and country pair. It looks up the relevant `Agreement` and `TariffMeasure`, then applies ad valorem and specific components.

## Endpoint

- POST `/api/tariffs/calculate`

## Minimal request (recommended)

```json
{
  "importIso3": "USA",
  "exportIso3": "AFG",
  "htsCode": "1013000",
  "customsValue": 50000,
  "quantity": 100
}
```

## Optional fields

- `agreementName` (string): force a specific agreement (e.g., `"MFN"`). If omitted, the service picks one for the pair.
- `rateTypeCode` (string): filter by rate type when multiple measures exist. If omitted, the service picks a matching one.

## Response

```json
{
  "htsCode": "1013000",
  "agreement": "MFN",
  "rateTypeCode": "7",
  "customsValue": 50000,
  "quantity": 100,
  "adValPortion": 3400.0,
  "specificPortion": 0.0,
  "totalDuty": 3400.0
}
```

## Behaviour & fallbacks

- HTS lookup: try exact `(hts_code, import country)`; if missing, fall back to any HTS with same `hts_code`.
- Agreement selection: try by `agreementName`; else pick the first agreement for the `(import, export)` pair.
- Measure selection: try by pair; if none, fall back to any measure for that `hts_code`.
- Calculation:
  - Ad valorem = `ad_val_rate * customsValue` (0 if `ad_val_rate` null)
  - Specific = `specific_rate * quantity` (0 if missing)
  - Total = `ad valorem + specific` (rounded to 2 dp)

## Example curl

```bash
curl -X POST http://localhost:8080/api/tariffs/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3":"USA",
    "exportIso3":"AFG",
    "htsCode":"1013000",
    "customsValue":50000,
    "quantity":100
  }'
```

## Notes

- Ensure `countries`, `hts_codes`, `agreements`, `tariff_measures` are populated (see db migrations and seeding docs).
- Quantity can be set to 0 for purely ad valorem cases.

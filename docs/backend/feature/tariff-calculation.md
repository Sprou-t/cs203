# Tariff Calculation Feature

This feature exposes an API to compute import duty using HTS code and country pair. It looks up the relevant `Agreement` and `TariffMeasure`, then applies ad valorem and specific components.

## Endpoint

- POST `/api/v1/tariffs/calculate`

## Key Capabilities

- Calculate import duties based on HTS code and country pair
- Apply appropriate trade agreements between countries
- Support multiple rate types including ad valorem and specific rates
- Handle quantity-based and value-based calculations

## Minimal request (recommended)

```json
{
  "importIso3": "USA",
  "exportIso3": "AFG",
  "htsCode": "1013000",
  "customsValue": 50000,
  "quantity": 100,
  "quantity2": 0
}
```

## Optional fields

- `agreementName` (string): force a specific agreement (e.g., `"MFN"`). If omitted, the service picks one for the pair.
- `rateTypeCode` (string): filter by rate type when multiple measures exist. If omitted, the service picks a matching one.
- `quantity2` (number): secondary quantity (Q2), used for certain rate types.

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
  - Rate type logic
    - `0`: Duty free → total = 0
    - `1`: `specific_rate * Q1`
    - `2`: `specific_rate * Q2`
    - `3`: `(specific_rate * Q1) + (other_rate * Q2)`
    - `4`: `(specific_rate * Q1) + (ad_val_rate * Value)`
    - `5`: `(specific_rate * Q2) + (ad_val_rate * Value)`
    - `6`: `(specific_rate * Q1) + (other_rate * Q2) + (ad_val_rate * Value)`
    - `7`: `ad_val_rate * Value`
  - Portions missing in the measure or quantities left blank are treated as 0.
  - Total is rounded to 2 dp.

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
- `quantity` maps to Q1; `quantity2` maps to Q2 as indicated by the HTS code's quantity units.
- Quantity can be set to 0 for purely ad valorem cases.

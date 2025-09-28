# Insurance Calculation Feature

This feature provides an API to calculate cargo insurance costs based on product type, transport mode, and risk factors.

## Endpoint

- POST `/api/v1/insurance/calculate`

## Request

```json
{
  "importIso3": "USA",
  "exportIso3": "CHN",
  "htsCode": "85171200",
  "transportMode": "sea",
  "customsValue": 5000,
  "currency": "USD",
  "isHazardous": false,
  "isRefrigerated": false,
  "isFragile": true
}
```

### Fields

- `importIso3` (string, required): ISO3 code of the importing country
- `exportIso3` (string, required): ISO3 code of the exporting country
- `htsCode` (string, required): HTS code of the product being shipped
- `transportMode` (string, required): Transport method - "sea", "air", or "land"
- `customsValue` (number, required): Value of the goods being insured
- `currency` (string, optional): Currency code for the value (defaults to USD)
- `isHazardous` (boolean, optional): Whether the cargo contains hazardous materials
- `isRefrigerated` (boolean, optional): Whether the cargo requires refrigeration
- `isFragile` (boolean, optional): Whether the cargo contains fragile items

## Response

```json
{
  "transportMode": "sea",
  "htsCode": "85171200",
  "customsValue": 50000,
  "riskLevel": "string",
  "insuranceRate": 0,
  "insuranceCost": 0,
  "currency": "string"
}
```

### Response Fields

- `insuranceCost`: The total insurance cost
- `riskLevel`: Risk classification (LOW_RISK, MEDIUM_RISK, HIGH_RISK)
- `currency`: The currency of the calculated costs

## Risk Classification

The service classifies products into risk categories based on:

1. First two digits of the HTS code (product category)
2. Transport mode (sea, air, land)
3. Special handling requirements (hazardous, refrigerated, fragile)

Each risk category has associated premium rates that vary by transport mode.

## Example curl

```bash
curl -X POST http://localhost:8080/api/v1/insurance/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "htsCode": "8517120000",
    "transportMode": "sea",
    "customsValue": 50000,
    "isFragile": true
  }'
```

## Notes

- Insurance rates are configured based on transport modes and risk categories
- Additional surcharges apply for special handling requirements
- A buffer amount is added to all calculations to account for potential claim processing costs

# Customs Calculation Feature

This feature provides an API to calculate customs processing fees and other mandatory import charges separate from tariff duties.

## Endpoint

- POST `/api/v1/customs/calculate`

## Request

```json
{
  "importIso3": "USA",
  "exportIso3": "CHN",
  "htsCode": "8517120000",
  "customsValue": 50000,
  "transportMode": "sea"
}
```

### Fields

- `importIso3` (string, required): ISO3 code of the importing country
- `exportIso3` (string, required): ISO3 code of the exporting country
- `htsCode` (string, required): HTS code of the product being imported
- `customsValue` (number, required): Value of the goods being imported
- `transportMode` (string, required): Transport method - "sea", "air", or "land"

## Response

```json
{
  "mpfPortion": 634.62,
  "hmfPortion": 122.71,
  "total": 757.33
}
```

### Response Fields

- `total`: The total of all customs processing fees
- `mpfPortion`: Administrative fee for processing imports (Merchandise Processing Fee)
- `hmfPortion`: Fee applied to sea shipments (Harbour Maintenance Fee)

## Fee Calculation

### Merchandise Processing Fee (MPF)

- **Rate**: 0.3464% of declared value
- **Minimum**: $32.71
- **Maximum**: $634.62

### Harbor Maintenance Fee (HMF)

- **Rate**: 0.125% of declared value
- Applied only to sea shipments arriving at US ports
- No minimum or maximum

## Example curl

```bash
curl -X POST http://localhost:8080/api/v1/customs/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "htsCode": "8517120000",
    "customsValue": 50000,
    "transportMode": "sea"
  }'
```

## Notes

- Currently implements US customs fees primarily (MPF and HMF)
- Fees are separate from tariff duties (see tariff calculation feature)
- Fee rates are configured as constants in the application
- Additional country-specific fees may be added in future versions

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
  "customsValue": 50000,
  "currency": "USD",
  "riskClass": "MEDIUM",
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
- `customsValue` (number, required): Declared value of the goods being insured
- `riskClass` (string, required): Risk classification from risk assessment (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH)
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
  "riskClass": "MEDIUM",
  "riskIndex": 45,
  "insuranceRate": 0.35,
  "insuranceCost": 175.00,
  "insuredValue": 175.50,
  "currency": "USD"
}
```

### Response Fields

- `transportMode`: The transport mode used for calculation
- `htsCode`: The HTS code of the product
- `customsValue`: The declared customs value
- `riskClass`: Risk classification used (VERY_LOW, LOW, MEDIUM, HIGH, VERY_HIGH)
- `riskIndex`: Numeric risk score (0-100) if provided
- `insuranceRate`: Insurance rate applied as a percentage (e.g., 0.35%)
- `insuranceCost`: The calculated insurance premium
- `insuredValue`: Total insured value including buffer
- `currency`: The currency of all monetary values

## Insurance Rate Structure

Insurance rates vary based on **transport mode** and **risk class**:

### Sea Transport Rates
| Risk Class | Base Rate |
|------------|-----------|
| Very Low   | 0.15%     |
| Low        | 0.25%     |
| Medium     | 0.35%     |
| High       | 0.50%     |
| Very High  | 0.75%     |

### Air Transport Rates
| Risk Class | Base Rate |
|------------|-----------|
| Very Low   | 0.10%     |
| Low        | 0.20%     |
| Medium     | 0.30%     |
| High       | 0.45%     |
| Very High  | 0.65%     |

### Land Transport Rates
| Risk Class | Base Rate |
|------------|-----------|
| Very Low   | 0.12%     |
| Low        | 0.22%     |
| Medium     | 0.32%     |
| High       | 0.47%     |
| Very High  | 0.70%     |

## Calculation Process

The insurance cost is calculated as follows:

1. **Determine Base Rate**: Select rate based on transport mode and risk class
2. **Calculate Insurance Premium**: `Premium = Customs Value × Rate`
3. **Add Buffer**: Small buffer (0.1%) added to insured value for claim processing
4. **Round Result**: Final cost rounded to 2 decimal places

### Formula
```
Insurance Cost = Customs Value × Insurance Rate
Insured Value = Customs Value × Buffer Rate
```

Where:
- `Insurance Rate` = Rate from table based on transport mode and risk class
- `Buffer Rate` = 0.1% (0.001)

## Integration with Risk Assessment

The insurance calculation feature is designed to work in conjunction with the Risk Assessment feature:

### Recommended Flow
1. **First**, call Risk Assessment endpoint (`/api/v1/risk/assess`) with shipment details
2. **Extract** the `riskClass` from the risk assessment response
3. **Then**, call Insurance Calculation endpoint with the obtained `riskClass`

### Example Integration
```bash
# Step 1: Assess Risk
RISK_RESPONSE=$(curl -X POST http://localhost:8080/api/v1/risk/assess \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "htsCode": "8517120000",
    "transportMode": "sea",
    "customsValue": 50000,
    "isFragile": true
  }')

# Extract riskClass from response
RISK_CLASS=$(echo $RISK_RESPONSE | jq -r '.riskClass')

# Step 2: Calculate Insurance
curl -X POST http://localhost:8080/api/v1/insurance/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "htsCode": "8517120000",
    "transportMode": "sea",
    "customsValue": 50000,
    "riskClass": "'$RISK_CLASS'",
    "isFragile": true
  }'
```

## Risk Class Mapping

The service accepts risk class values in multiple formats:

- Standard format: `VERY_LOW`, `LOW`, `MEDIUM`, `HIGH`, `VERY_HIGH`
- Alternative format: `VERY_LOW_RISK`, `LOW_RISK`, `MEDIUM_RISK`, `HIGH_RISK`, `VERY_HIGH_RISK`
- Display format: `Very Low Risk`, `Low Risk`, `Medium Risk`, `High Risk`, `Very High Risk`

All formats are automatically normalized to the standard format internally.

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
    "riskClass": "MEDIUM",
    "currency": "USD",
    "isFragile": true
  }'
```

## Validation

The service validates:
- Customs value must be greater than zero
- HTS code must be provided
- Transport mode must be provided
- Risk class must be provided

Invalid requests return HTTP 400 with error details.

## Notes

- Insurance rates are configured in `InsuranceConstants` class
- Rates can be customized per transport mode and risk level
- The buffer rate (0.1%) accounts for potential claim processing costs
- Currency defaults to USD if not specified
- Special handling flags (hazardous, refrigerated, fragile) are captured but primarily used in risk assessment
- For accurate insurance costs, always use risk assessment first to determine the correct risk class

````

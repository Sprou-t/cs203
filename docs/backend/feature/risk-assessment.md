# Risk Assessment Feature

This feature provides a comprehensive risk assessment API that evaluates shipment risk based on product characteristics, trade routes, transport modes, and various risk factors.

## Endpoint

- POST `/api/v1/risk/assess`

## Request

```json
{
  "importIso3": "USA",
  "exportIso3": "CHN",
  "htsCode": "85171200",
  "transportMode": "sea",
  "customsValue": 50000,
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
- `transportMode` (string, required): Transport method - "sea", "air", "land", or "multimodal"
- `customsValue` (number, required): Declared value of the goods being shipped
- `currency` (string, optional): Currency code for the value (defaults to USD)
- `isHazardous` (boolean, optional): Whether the cargo contains hazardous materials
- `isRefrigerated` (boolean, optional): Whether the cargo requires refrigeration
- `isFragile` (boolean, optional): Whether the cargo contains fragile items

## Response

```json
{
  "riskIndex": 45,
  "riskClass": "Medium Risk",
  "riskFactors": [
    "PROD_FRAGILE",
    "TRANS_SEA",
    "VAL_HIGH_VALUE"
  ],
  "recommendation": "Enhanced insurance coverage with additional protection recommended."
}
```

### Response Fields

- `riskIndex`: Numeric risk score from 0-100
- `riskClass`: Risk classification (Very Low Risk, Low Risk, Medium Risk, High Risk, Very High Risk)
- `riskFactors`: Array of risk factor codes that were detected
- `recommendation`: Primary recommendation based on the risk assessment

## Risk Assessment Process

The service performs a comprehensive multi-layer risk assessment:

### 1. Product Risk Assessment
Evaluates risks based on:
- Product category (derived from HTS code chapter)
- Hazardous material classification
- Fragile item handling requirements
- Refrigeration requirements

### 2. Geographic Risk Assessment
Analyzes risks related to:
- Origin country risk profile
- Destination country risk profile
- Political stability of regions
- Regional security concerns

### 3. Transport Mode Risk Assessment
Considers risks associated with:
- Transport mode (sea, air, land, multimodal)
- Transfer risks for multimodal transport
- Mode-specific vulnerabilities

### 4. Value-Based Risk Assessment
Evaluates risks from:
- Total shipment value (high-value cargo)
- Value density (value relative to size/weight)

## Risk Classification Levels

The system uses five risk levels with specific thresholds:

| Risk Class | Score Range | Description |
|------------|-------------|-------------|
| **Very Low** | 0-20 | Minimal risk requiring standard insurance |
| **Low** | 21-40 | Low risk requiring basic enhanced insurance |
| **Medium** | 41-60 | Moderate risk requiring enhanced insurance |
| **High** | 61-80 | High risk requiring comprehensive insurance |
| **Very High** | 81-100 | Significant risk requiring comprehensive insurance and special handling |

## Risk Factor Categories

Risk factors are organized into six categories:

### Product Nature
- `PROD_HAZARDOUS`: Hazardous materials (weight: 0.8)
- `PROD_FRAGILE`: Fragile items (weight: 0.6)
- `PROD_PERISHABLE`: Perishable goods (weight: 0.7)
- `PROD_LUXURY`: Luxury items with high theft risk (weight: 0.6)

### Handling Requirements
- `HAND_REFRIGERATION`: Temperature-controlled requirements (weight: 0.7)
- `HAND_SPECIAL_PACKAGING`: Special packaging needs (weight: 0.4)

### Transport Mode
- `TRANS_SEA`: Sea transport risks (weight: 0.5)
- `TRANS_AIR`: Air transport risks (weight: 0.3)
- `TRANS_LAND`: Land transport risks (weight: 0.4)
- `TRANS_MULTIMODAL`: Multiple mode transfer risks (weight: 0.6)

### Geographic
- `GEO_HIGH_RISK_REGION`: High-risk origin/destination (weight: 0.7)
- `GEO_POLITICAL_INSTABILITY`: Political instability (weight: 0.8)
- `GEO_EXTREME_WEATHER`: Extreme weather risks (weight: 0.6)

### Value
- `VAL_HIGH_VALUE`: High total value (weight: 0.5)
- `VAL_HIGH_DENSITY`: High value density (weight: 0.6)

### Regulatory
- `REG_RESTRICTED`: Import/export restrictions (weight: 0.7)
- `REG_SPECIAL_LICENSE`: Special licensing requirements (weight: 0.6)

## Risk Score Calculation

The final risk score is calculated using a weighted average of all detected risk factors:

```
Risk Score = Σ(Risk Factor Weight × Risk Factor Index) / Σ(Risk Factor Weight)
```

Each risk factor contributes to the final score based on:
- Its predefined weight (importance level)
- Its specific risk index (0-100) for the shipment

## Recommendations

The service provides tailored recommendations based on:

### Risk Level Recommendations
- **Very Low**: Basic insurance coverage may be sufficient
- **Low**: Standard insurance coverage recommended
- **Medium**: Enhanced insurance coverage with additional protection recommended
- **High**: Comprehensive insurance coverage with maximum protection recommended; consider specialized carriers
- **Very High**: Maximum insurance coverage essential with additional security measures; consider alternative routes

### Risk Factor-Specific Recommendations
- **Fragile items**: Use extra packaging protection
- **Hazardous materials**: Ensure proper documentation and handling
- **Refrigeration required**: Use temperature-controlled transport with breach coverage
- **High value**: Consider splitting into multiple smaller shipments
- **High-risk regions**: Add additional risk coverage

## Data Sources

The risk assessment relies on several data sources:

### HTS Code Risk Profiles
- Stored in database: `hts_code_risk_profiles`
- Provides risk indices for product categories by HTS chapter
- Includes detailed risk characteristics for specific products

### Country Risk Profiles
- Stored in database: `country_risk_profiles`
- Contains risk indices for countries based on:
  - Political stability
  - Security situation
  - Trade infrastructure
  - Customs efficiency

## Example curl

```bash
curl -X POST http://localhost:8080/api/v1/risk/assess \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "htsCode": "8517120000",
    "transportMode": "sea",
    "customsValue": 50000,
    "isFragile": true,
    "isHazardous": false
  }'
```

## Integration with Other Features

The Risk Assessment feature is designed to integrate with:

### Insurance Calculation
- Risk assessment results (risk class) are used as input for insurance calculations
- The `riskClass` from the assessment response is passed to the insurance service
- Ensures consistent risk evaluation across landed cost calculations

### Landed Cost Calculation
- Risk assessment is performed early in the landed cost calculation flow
- Results inform insurance premium calculations
- Recommendations help users make informed shipping decisions

## Notes

- Risk profiles are continuously updated based on global trade data
- The system uses fallback defaults if specific profiles are not found
- HTS code lookup tries exact match first, then falls back to any version with same code
- All risk factors are configurable through the `RiskFactorConfig` class
- Risk assessments are calculated in real-time and not persisted to database

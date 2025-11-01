````markdown
# Freight Calculation Feature

This feature provides an API to calculate shipping costs and transit times based on origin, destination, transport mode, and cargo characteristics. It uses real geographic distances and mode-specific rates to provide accurate freight cost estimates.

## Endpoint

- POST `/api/v1/freight/calculate`

## Request

```json
{
  "importIso3": "USA",
  "exportIso3": "CHN",
  "transportMode": "sea",
  "weightKg": 500,
  "volumeCubicMeters": 2.5,
  "riskClass": "HIGH",
  "isHazardous": false,
  "isRefrigerated": false,
  "isFragile": false
}
```

### Fields

- `importIso3` (string, required): ISO3 code of the importing country
- `exportIso3` (string, required): ISO3 code of the exporting country
- `transportMode` (string, required): Transport method - "sea", "air", "land", or "rail"
- `weightKg` (number, required): Weight of the cargo in kilograms
- `volumeCubicMeters` (number, required): Volume of the cargo in cubic meters
- `isHazardous` (boolean, optional): Whether the cargo contains hazardous materials (default: false)
- `isRefrigerated` (boolean, optional): Whether the cargo requires refrigeration (default: false)
- `isFragile` (boolean, optional): Whether the cargo contains fragile items (default: false)

## Response

```json
{
  "transportMode": "sea",
  "freightCost": 12450.75,
  "currency": "USD",
  "estimatedTransitDays": 28,
  "distanceKm": 11500.5,
  "co2EmissionsKg": 575.03,
  "exportCountry": "CHN",
  "importCountry": "USA",
  "baseRate": 0.85,
  "weightSurcharge": 125.50,
  "specialHandlingSurcharge": 250.00,
  "fuelSurcharge": 1874.11,
  "dimensionalWeight": 417.0,
  "chargingWeight": 500.0
}
```

### Response Fields

- `freightCost`: Total shipping cost in specified currency
- `currency`: Currency of the calculated costs (default: USD)
- `estimatedTransitDays`: Estimated shipping time in days (includes processing)
- `distanceKm`: Distance between origin and destination in kilometers
- `co2EmissionsKg`: Estimated carbon dioxide emissions for the shipment
- `exportCountry`: Export country ISO3 code
- `importCountry`: Import country ISO3 code
- `baseRate`: Base rate per kilometer for the selected transport mode
- `weightSurcharge`: Additional cost for cargo weight
- `specialHandlingSurcharge`: Surcharge for special handling requirements
- `fuelSurcharge`: Fuel surcharge based on distance and mode
- `dimensionalWeight`: Weight calculated from cargo volume
- `chargingWeight`: The higher of actual weight and dimensional weight (used for billing)

## Calculation Factors

The service calculates shipping costs using:

1. Distance between origin and destination (using coordinate data)
2. Transport mode-specific rates per kilometer
3. Cargo weight and volume (using dimensional weight calculation)
4. Special handling surcharges (hazardous, refrigerated, fragile)
5. Transport mode-specific speeds for transit time calculation

## Example curl

```bash
curl -X POST http://localhost:8080/api/v1/freight/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "importIso3": "USA",
    "exportIso3": "CHN",
    "transportMode": "air",
    "riskClass": "HIGH",
    "weightKg": 300,
    "volumeCubicMeters": 1.8,
    "isFragile": true
  }'
```

## Notes

- The service uses the coordinate system to calculate distances
- Transit times include processing days based on transport mode
- Dimensional weight is calculated using mode-specific factors
- CO2 emissions are estimated using mode-specific emission factors

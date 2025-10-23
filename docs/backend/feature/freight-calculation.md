# Freight Calculation Feature

This feature provides an API to calculate shipping costs and transit times based on origin, destination, transport mode, and cargo characteristics.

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
  "isHazardous": false,
  "isRefrigerated": false,
  "isFragile": false
}
```

### Fields

- `importIso3` (string, required): ISO3 code of the importing country
- `exportIso3` (string, required): ISO3 code of the exporting country
- `transportMode` (string, required): Transport method - "sea", "air", "land", "rail"
- `weightKg` (number, required): Weight of the cargo in kilograms
- `volumeCubicMeters` (number, required): Volume of the cargo in cubic meters
- `isHazardous` (boolean, optional): Whether the cargo contains hazardous materials
- `isRefrigerated` (boolean, optional): Whether the cargo requires refrigeration
- `isFragile` (boolean, optional): Whether the cargo contains fragile items

## Response

```json
{
  "transportMode": "sea",
  "freightCost": 0,
  "currency": "USD",
  "estimatedTransitDays": 0,
  "distanceKm": 0,
  "co2EmissionsKg": 0,
  "exportCountry": "USA",
  "importCountry": "CHN",
  "baseRate": 0,
  "weightSurcharge": 0,
  "specialHandlingSurcharge": 0,
  "fuelSurcharge": 0
}
```

### Response Fields

- `freightCost`: Total shipping cost
- `transitDays`: Estimated shipping time in days
- `distanceKm`: Distance between origin and destination
- `currency`: The currency of the calculated costs (default: USD)
- `transportMode`: The selected transport mode
- `breakdownCosts`: Detailed breakdown of freight cost components
- `dimensionalWeight`: Weight calculated based on cargo volume
- `chargingWeight`: The higher of actual weight and dimensional weight
- `co2EmissionsKg`: Estimated carbon emissions for the shipment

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

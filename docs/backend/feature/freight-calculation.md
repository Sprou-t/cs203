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
- `riskClass` (string, optional): Risk classification - "Very Low Risk", "Low Risk", "Medium Risk", "High Risk", or "Very High Risk"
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
  "baseRate": 10250.00,
  "weightSurcharge": 125.50,
  "specialHandlingSurcharge": 250.00,
  "fuelSurcharge": 1874.11,
  "weightKg": 500.00,
  "volumeCubicMeters": 2.500,
  "isHazardous": false,
  "isRefrigerated": false,
  "isFragile": false
}
```

### Response Fields

- `freightCost`: Total shipping cost in USD (base + weight surcharge + surcharges)
- `currency`: Currency of the calculated costs (always "USD")
- `estimatedTransitDays`: Estimated shipping time in days (mode-specific calculation)
- `distanceKm`: Distance between origin and destination in kilometers (Haversine formula)
- `co2EmissionsKg`: Estimated carbon dioxide emissions for the shipment
- `exportCountry`: Export country ISO3 code
- `importCountry`: Import country ISO3 code
- `baseRate`: Base freight rate (distance + volume components, before weight)
- `weightSurcharge`: Additional cost for cargo weight (shown separately for transparency)
- `specialHandlingSurcharge`: Surcharge for special handling (hazardous/refrigerated/fragile) × risk factor
- `fuelSurcharge`: Fuel surcharge (15% of base rate, max $20,000)
- `weightKg`: Echo of request weight
- `volumeCubicMeters`: Echo of request volume
- `isHazardous`: Echo of hazardous flag
- `isRefrigerated`: Echo of refrigerated flag
- `isFragile`: Echo of fragile flag

## Calculation Factors

The service calculates shipping costs using the **Strategy Pattern** with the following factors:

### 1. Distance Calculation
- Uses **Haversine formula** to calculate great circle distance
- Coordinates retrieved from `CoordinateService`
- Accounts for Earth's curvature for accurate long-distance calculations

### 2. Transport Mode Strategies
Each transport mode has dedicated rate calculation logic:

| Transport Mode | Distance Rate | Volume Rate | Dimensional Factor | Transit Speed |
|----------------|---------------|-------------|-------------------|---------------|
| **Sea** | $0.05/km | $15/m³ | 250 kg/m³ | 30-40 days |
| **Air** | $0.15/km | $40/m³ | 167 kg/m³ | 1-3 days |
| **Land** | $0.20/km | $50/m³ | 200 kg/m³ | 5-14 days |
| **Rail** | $0.04/km | $10/m³ | 200 kg/m³ | 10-20 days |

### 3. Base Freight Calculation
```
Distance Component = Distance (km) × Distance Rate
Volume Component = Volume (m³) × Volume Rate
Base Rate = Distance Component + Volume Component
Minimum Base Rate = $50.00
```

### 4. Weight Surcharge
```
Dimensional Weight = Volume (m³) × Dimensional Factor (kg/m³)
Chargeable Weight = max(Actual Weight, Dimensional Weight)
Weight Surcharge = (Chargeable Weight - Minimum Weight) × Weight Rate
```

### 5. Surcharge Strategies

#### Fuel Surcharge
- **Formula**: Base Rate × 15%
- **Maximum Cap**: $20,000
- **Applies to**: All shipments

#### Special Handling Surcharge
Base calculation:
```
Hazardous Materials: +25%
Refrigerated: +20%
Fragile: +15%
Base Surcharge = Base Rate × (sum of applicable percentages)
```

Risk factor multiplier:
```
Very Low Risk: 0.8× (20% discount)
Low Risk: 0.9× (10% discount)
Medium Risk: 1.0× (no change)
High Risk: 1.2× (20% premium)
Very High Risk: 1.5× (50% premium)

Final Surcharge = Base Surcharge × Risk Factor
Maximum Cap: $15,000
```

### 6. Total Freight Cost
```
Total = Base Rate + Weight Surcharge + Fuel Surcharge + Special Handling Surcharge
```

### 7. Maximum Base Freight Caps (before surcharges)
- Sea: $50,000
- Air: $100,000
- Land: $75,000
- Rail: $40,000

If (Base Rate + Weight Surcharge) exceeds cap, both are scaled proportionally.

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

- The service uses the coordinate system to calculate distances with Haversine formula
- Transit times calculated using mode-specific speeds (sea: 25-35 km/h, air: 800 km/h, etc.)
- Dimensional weight prevents shipping low-density, high-volume cargo at low rates
- CO2 emissions estimated using mode-specific emission factors (air highest, sea lowest)
- Risk class affects special handling surcharge multiplier (shared entity from risk feature)
- Weight and volume must be non-negative (zero allowed for edge cases)

## Architecture

### Refactored Design (November 2024)

The freight calculation feature has been refactored to follow SOLID principles using the **Strategy Pattern** and **Value Objects**:

#### Value Objects
- **`TransportMode`**: Enum for transport modes with validation (SEA, AIR, LAND, RAIL)
- **`FreightDistance`**: Immutable distance wrapper with validation
- **`CargoSpecifications`**: Encapsulates weight, volume, special handling flags, and risk class
- **`FreightCost`**: Immutable cost breakdown (base, surcharges, total)
- **`TransitMetrics`**: Transit days and CO2 emissions

#### Strategy Pattern

**Transport Rate Strategies:**
- **`TransportRateStrategy`** (interface): Defines contract for mode-specific calculations
- **`SeaRateStrategy`**: Sea freight rates and metrics
- **`AirRateStrategy`**: Air freight rates and metrics  
- **`LandRateStrategy`**: Land freight rates and metrics
- **`RailRateStrategy`**: Rail freight rates and metrics

**Surcharge Strategies:**
- **`SurchargeStrategy`** (interface): Defines contract for surcharge calculations
- **`FuelSurchargeStrategy`**: 15% fuel surcharge with $20k cap
- **`SpecialHandlingSurchargeStrategy`**: Hazardous/refrigerated/fragile with risk multiplier

#### Service Layer
**`FreightCalculationService`**: Orchestrates freight calculations by:
1. Converting DTO to domain models (distance, cargo, transport mode)
2. Finding appropriate transport rate strategy
3. Calculating base rate components using strategy
4. Applying surcharges using strategy list
5. Calculating transit metrics using strategy
6. Converting back to response DTO

#### Shared Entities
- **`RiskClass`** (from risk feature): Single source of truth for risk classifications
  - Includes `freightRiskFactor` field (0.8 - 1.5)
  - Used by freight, risk, and insurance features

#### Benefits
- **Extensibility**: New transport modes = new strategy class
- **Testability**: Each strategy tested independently (69 tests passing)
- **Maintainability**: Calculation logic isolated per mode/surcharge
- **SOLID Compliance**: Single Responsibility, Open/Closed, Dependency Inversion
- **No Code Duplication**: Eliminated duplicate RiskClass enum

#### File Structure
```
freight/
├── controllers/
│   └── FreightController.java
├── services/
│   ├── FreightCalculationService.java
│   ├── DistanceCalculator.java (utility)
│   └── strategies/
│       ├── TransportRateStrategy.java
│       ├── SeaRateStrategy.java
│       ├── AirRateStrategy.java
│       ├── LandRateStrategy.java
│       ├── RailRateStrategy.java
│       ├── SurchargeStrategy.java
│       ├── FuelSurchargeStrategy.java
│       └── SpecialHandlingSurchargeStrategy.java
├── models/
│   ├── TransportMode.java
│   ├── FreightDistance.java
│   ├── CargoSpecifications.java
│   ├── FreightCost.java
│   └── TransitMetrics.java
├── dto/
│   ├── FreightCalculationRequest.java
│   └── FreightCalculationResponse.java
└── config/
    └── FreightConstants.java
```

**Test Coverage**: 69 tests passing (100% success rate - 27 controller + 42 service tests)

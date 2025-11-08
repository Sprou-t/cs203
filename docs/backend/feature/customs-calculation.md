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
- `customsValue` (number, required): Declared value of the goods being imported (in USD or specified currency)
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
- `mpfPortion`: Merchandise Processing Fee - administrative fee for processing imports
- `hmfPortion`: Harbor Maintenance Fee - fee applied to sea shipments (0 for non-sea transport)

## Fee Calculation Details

### Merchandise Processing Fee (MPF)

The MPF is charged for customs processing services:

- **Rate**: 0.3464% of declared value
- **Minimum**: $32.71 (applied to low-value shipments)
- **Maximum**: $634.62 (cap for high-value shipments)

**Calculation Logic**:

```
1. Base Fee = Customs Value × 0.003464
2. If Base Fee < $32.71, then MPF = $32.71
3. If Base Fee > $634.62, then MPF = $634.62
4. Otherwise, MPF = Base Fee
```

**Examples**:

- Shipment value $5,000: MPF = $32.71 (minimum applied)
- Shipment value $50,000: MPF = $173.20
- Shipment value $200,000: MPF = $634.62 (maximum cap)

### Harbor Maintenance Fee (HMF)

The HMF funds port infrastructure maintenance:

- **Rate**: 0.125% of declared value
- **Applies to**: Sea shipments only
- **No minimum or maximum**: Directly proportional to value

**Calculation Logic**:

```
If Transport Mode = "sea":
    HMF = Customs Value × 0.00125
Else:
    HMF = 0
```

**Examples**:

- $50,000 sea shipment: HMF = $62.50
- $50,000 air shipment: HMF = $0.00

## Calculation Formula

```
Total Customs Fee = MPF + HMF

Where:
  MPF = max($32.71, min($634.62, Customs Value × 0.003464))
  HMF = Customs Value × 0.00125 (if sea transport, else 0)
```

## Transport Mode Impact

| Transport Mode | MPF       | HMF           | Total Impact |
| -------------- | --------- | ------------- | ------------ |
| Sea            | ✓ Applied | ✓ Applied     | Highest fees |
| Air            | ✓ Applied | ✗ Not Applied | MPF only     |
| Land           | ✓ Applied | ✗ Not Applied | MPF only     |

## Example Calculations

### Example 1: Low-Value Sea Shipment

```json
{
  "customsValue": 5000,
  "transportMode": "sea"
}
```

- MPF: $32.71 (minimum)
- HMF: $6.25 (5000 × 0.00125)
- **Total: $38.96**

### Example 2: Medium-Value Air Shipment

```json
{
  "customsValue": 50000,
  "transportMode": "air"
}
```

- MPF: $173.20 (50000 × 0.003464)
- HMF: $0.00 (not sea transport)
- **Total: $173.20**

### Example 3: High-Value Sea Shipment

```json
{
  "customsValue": 200000,
  "transportMode": "sea"
}
```

- MPF: $634.62 (maximum cap)
- HMF: $250.00 (200000 × 0.00125)
- **Total: $884.62**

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

## Architecture

### Refactored Design (November 2024)

The customs calculation feature has been refactored to follow SOLID principles using the **Strategy Pattern** and **Value Objects**:

#### Value Objects

- **`CustomsValue`**: Immutable wrapper for customs value amounts with validation
- **`FeeAmount`**: Represents calculated fee amounts with fee type information
- **`TransportMode`**: Enum for transport modes (SEA, AIR, LAND, RAIL)

#### Strategy Pattern

Fee calculations are delegated to strategy implementations:

- **`FeeCalculationStrategy`** (interface): Defines contract for fee calculations
- **`MPFCalculationStrategy`**: Implements MPF calculation logic (0.3464% with min/max)
- **`HMFCalculationStrategy`**: Implements HMF calculation logic (0.125%, sea only)

#### Service Layer

**`CustomsCalculationService`**: Orchestrates fee calculations by:

1. Converting DTO to domain models
2. Iterating through all registered fee strategies
3. Aggregating calculated fees
4. Converting back to response DTO

#### Benefits

- **Extensibility**: New fee types can be added by creating new strategy classes
- **Testability**: Each strategy can be tested independently
- **Maintainability**: Fee logic isolated in dedicated classes
- **SOLID Compliance**: Single Responsibility, Open/Closed, Dependency Inversion principles

#### File Structure

```
customs/
├── controllers/
│   └── CustomsController.java
├── services/
│   ├── CustomsCalculationService.java
│   └── strategies/
│       ├── FeeCalculationStrategy.java
│       ├── MPFCalculationStrategy.java
│       └── HMFCalculationStrategy.java
├── models/
│   ├── CustomsValue.java
│   ├── FeeAmount.java
│   └── TransportMode.java
├── dto/
│   ├── CustomsCalculationRequest.java
│   └── CustomsCalculationResponse.java
└── configs/
    └── CustomsConfig.java
```

**Test Coverage**: 72 tests passing (100% success rate)

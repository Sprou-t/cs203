# JavaMoney Integration Guide

## Overview

We have successfully integrated JavaMoney (JSR 354) into the Spring Boot backend for the tariff calculator. This provides type-safe monetary operations, proper currency handling, and exchange rate management.

## What Was Added

### 1. Dependencies (pom.xml)

- **javax.money:money-api** - JavaMoney API specification
- **org.javamoney:moneta** - Reference implementation
- **org.zalando:jackson-datatype-money** - JSON serialization support

### 2. Core Infrastructure

#### MoneyConfig

- Configures Jackson ObjectMapper for JSON serialization
- Provides currency unit beans (USD, EUR, SGD)
- Sets up monetary formatting

### 3. Exchange Rate Management

#### ExchangeRate Entity

- Stores historical exchange rates
- Includes base/counter currency, rate, effective date, source
- Indexed for efficient querying

#### ExchangeRateRepository

- Trimmed to exact-date lookup only (no nearest-prior), supporting the fallback flow

#### CurrencyService

- Core service for currency operations
- Currency conversion using stored rates
- Fallback to JavaMoney default providers
- Helper methods for creating MonetaryAmount

### 4. REST API (current endpoints)

Base: `/api/v1/currency`

- `GET /exchange-rates` — Exact-date lookup; if not found, fetches from Frankfurter, persists, and returns
  - Query: `fromCurrency`, `toCurrency`, `date` (optional, defaults to today)
- `POST /exchange-rates` — Store a rate
  - Body: `{ baseCurrency, counterCurrency, rate, dateEffective, source }`
- `POST /convert` — Convert an amount using stored rate (falls back to default provider when missing)
  - Body: `{ amount, fromCurrency, toCurrency, date }`

### 5. Feature structure (folders)

Following the feature-based guide, currency components live under `features/currency/`:

- `features/currency/ExchangeRate.java` — entity
- `features/currency/ExchangeRateRepository.java` — repository
- `features/currency/controller/CurrencyController.java` — REST endpoints
- `features/currency/service/CurrencyService.java` — business logic
- `features/currency/dto/` — request/response DTOs

### 6. Sample Data

## Usage Examples

### Creating Monetary Amounts

```java
// Using CurrencyService
MonetaryAmount usdAmount = currencyService.createMoney(BigDecimal.valueOf(100.00), "USD");

// Direct creation
MonetaryAmount eurAmount = Monetary.getDefaultAmountFactory()
    .setCurrency("EUR")
    .setNumber(85.00)
    .create();
```

### Currency Conversion

```java
LocalDate tradeDate = LocalDate.now();
CurrencyUnit targetCurrency = Monetary.getCurrency("SGD");
MonetaryAmount converted = currencyService.convert(usdAmount, targetCurrency, tradeDate);
```

### External provider fallback (Frankfurter)

- Flow: try exact-date in DB → if missing, call Frankfurter (ECB-backed), persist the rate with the provider's `date` (may be prior business day) and `source="FRANKFURTER"` → return the saved row.
- Uniqueness: one row per `(base_currency, counter_currency, date_effective)`; `save` upserts by that key.

### Testing via API (curl)

Note: add `-H "Authorization: Bearer <token>"` if your environment secures `/api/**`.

1. Store a rate

```bash
curl -X POST http://localhost:8080/api/v1/currency/exchange-rates \
  -H "Content-Type: application/json" \
  -d '{
    "baseCurrency": "USD",
    "counterCurrency": "SGD",
    "rate": 1.35,
    "dateEffective": "2025-09-01",
    "source": "SAMPLE_DATA"
  }'
```

2. Get a rate

```bash
curl "http://localhost:8080/api/v1/currency/exchange-rates?fromCurrency=USD&toCurrency=SGD&date=2025-09-10"
```

2a. Trigger fallback (choose a date you didn't seed, e.g. weekend/older date):

```bash
curl "http://localhost:8080/api/v1/currency/exchange-rates?fromCurrency=USD&toCurrency=SGD&date=2025-08-31"
```

- First call: fetches from Frankfurter, saves with `source: FRANKFURTER` and the provider's `dateEffective` (e.g., previous business day), and returns the row.
- Subsequent calls for the same date will hit the DB.

3. Convert an amount

```bash
curl -X POST http://localhost:8080/api/v1/currency/convert \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "fromCurrency": "USD",
    "toCurrency": "SGD",
    "date": "2025-09-10"
  }'
```

Expected behavior for the example above (with the stored 1.35 USD→SGD):

- Converted response contains `convertedAmount: 135.00` and echoes the input date and currencies.

### Tariff Calculations

```java
// Calculate duty on imported goods
MonetaryAmount goodsValue = currencyService.createMoney(BigDecimal.valueOf(5000.00), "EUR");
MonetaryAmount sgdValue = currencyService.convert(goodsValue, sgdCurrency, tradeDate);
MonetaryAmount duty = sgdValue.multiply(0.05); // 5% duty rate
MonetaryAmount totalCost = sgdValue.add(duty);
```

## Database Schema Changes

### New Tables

```sql
-- Exchange rates table
CREATE TABLE exchange_rates (
    id BIGSERIAL PRIMARY KEY,
    base_currency VARCHAR(3) NOT NULL,
    counter_currency VARCHAR(3) NOT NULL,
    rate DECIMAL(19,6) NOT NULL,
    date_effective DATE NOT NULL,
    source VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_currencies_date ON exchange_rates(base_currency, counter_currency, date_effective);
CREATE INDEX idx_date_effective ON exchange_rates(date_effective);
```

### Notes

- Repository is trimmed to exact-date lookup; external fallback handles misses.

## API Documentation

The currency endpoints are automatically documented in Swagger/OpenAPI. After starting the application, visit:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

## Integration with Tariff Calculator Workflow

This JavaMoney integration supports the tariff calculation workflow:

1. **Deterministic Calculations**: Exchange rates are stored and can be referenced for reproducible results
2. **Multi-currency Support**: Handle goods priced in different currencies
3. **Audit Trail**: Each calculation can reference the specific exchange rate used
4. **Type Safety**: MonetaryAmount prevents currency mismatch errors
5. **Precision**: Proper rounding and precision handling for financial calculations

## Next Steps

1. **Migrate existing price data** in the database
2. **Add validation** for currency codes
3. **Implement rate fetching** from external APIs (ECB, etc.)
4. **Add caching** for frequently used rates
5. **Create tariff rule entities** using MonetaryAmount
6. **Add comprehensive tests** for currency operations

## Best Practices

1. Always store the exchange rate ID or snapshot used in calculations
2. Use appropriate rounding for the target currency
3. Validate currency codes before creating MonetaryAmount
4. Consider time zones when dealing with rate effective dates
5. Cache exchange rates for performance but ensure data freshness
6. Use the embeddable pattern for clean JPA integration

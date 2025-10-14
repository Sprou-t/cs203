# Maintaining the Integrated Cost Breakdown

This guide explains the touchpoints you need to review whenever we add a new backend calculation or change an existing one so that the calculator summary accurately reflects the numbers that come back from the APIs.

## Overview

The integrated results page (`frontend/src/app/calculator/integrated-page.tsx`) aggregates responses from four services:

- Tariff: `POST /api/v1/tariffs/calculate`
- Customs: `POST /api/v1/customs/calculate`
- Freight: `POST /api/v1/freight/calculate`
- Insurance: `POST /api/v1/insurance/calculate`

Each block in the **Cost Breakdown** accordion is derived from these payloads and rendered via `CostBreakdownItem` objects that feed into `frontend/src/features/tariff-calculator/components/cost-breakdown.tsx`.

Any time we modify a calculation or add a new fee component, confirm the following:

1. **Backend response contains every data point we want to display.**
2. **`breakdownItems` memo is updated to translate that response into a card entry.**
3. **Formatting helpers cover new numbers or units.**
4. **Session and restart behaviour stay consistent.**
5. **Tests and docs are refreshed.**

## Detailed Checklist

### 1. Backend API contract

- Update the relevant `*CalculationResponse` DTO to expose any new inputs or computed values that should appear in the UI.
- Populate those fields in the corresponding service (e.g. `FreightCalculationService`). The frontend must not back-solve values; it only displays what the API returns.
- For new fee types, extend the aggregate totals so the backend’s `total` fields remain accurate.
- Run the backend build: `cd backend && mvn -q -DskipTests package`.

### 2. Frontend data mapping

- In `integrated-page.tsx`, adjust the hooks that fetch each API (`handleTariffInfoSubmit`, `handleShippingInfoSubmit`, etc.) if the request payloads changed.
- Update the `breakdownItems` `useMemo`:
  - Create or modify a `CostBreakdownItem` with:
    - `id`, `title`, and `amountLabel` sourced directly from API numbers.
    - `formula`, `rateSource`, `reference`, and `dataPoints` explaining the calculation using the new fields.
  - Avoid accessing properties that may be `undefined`; guard with null checks or default strings.
- If new formatting is needed (e.g. percentages, units), extend helper utilities such as `formatMoney`, `formatPercent`, or create a dedicated formatter.

### 3. UI components

- Ensure `CostBreakdown` supports any extra sections (footnotes, tags). Extend the `CostBreakdownItem` interface if new metadata is required.
- Preserve accordion behaviour by keeping item `id`s stable and storing open state in `sessionStorage` (`COST_BREAKDOWN_SESSION_KEY`). If you add new IDs, no further change is required.

### 4. Summary totals and badges

- Adjust the `grandTotal` computation when adding new cost contributions so the number matches the sum of the cards.
- If a change affects duty-free logic (e.g. new duty portions), update the `isDutyFree` calculation so the banner remains accurate.

### 5. Restart flows

- Confirm `handleRestart` resets any new state, such as cached API responses or open panels.
- If the new calculation depends on shipping inputs, ensure `shippingData` captures the necessary form fields and passes them through to the backend request.

### 6. Testing & validation

- Run frontend linting and type checks: `npm run lint` and `npm run type-check`.
- Exercise the calculator manually using scenarios that hit the new logic.
- If we add substantial logic, consider adding unit tests (React Testing Library) around the breakdown card rendering.

### 7. Documentation

- Update this guide and any feature-specific docs (e.g. `docs/backend/feature/*.md`) to describe the new fee component or calculation change.
- Mention the change in release notes or change logs if applicable.

## Quick Reference

| Step | File(s)                                                                           | Description                                             |
| ---- | --------------------------------------------------------------------------------- | ------------------------------------------------------- |
| 1    | `backend/src/main/java/app/features/**/services/*CalculationService.java`         | Return the data the UI needs.                           |
| 2    | `frontend/src/app/calculator/integrated-page.tsx`                                 | Map API responses into `CostBreakdownItem`s and totals. |
| 3    | `frontend/src/features/tariff-calculator/components/cost-breakdown.tsx`           | Extend the accordion UI if the card shape changes.      |
| 4    | `frontend/src/features/tariff-calculator/utils/*`                                 | Add formatters or mappers for new inputs.               |
| 5    | `frontend/src/app/calculator/integrated-page.tsx` (`handleRestart`, `useEffect`s) | Keep state reset behaviour consistent.                  |

Following this checklist keeps the summary page authoritative: every figure the user sees matches the backend’s source of truth, and new calculations fold into the experience without surprises.

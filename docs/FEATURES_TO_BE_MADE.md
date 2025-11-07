# Features To Be Made

This document guides the implementation of three roadmap features aimed at international trade persona buyers: an interactive landed-cost narrative, scenario-based duty optimization, and a risk & insurance advisor. For each, we outline required datasets, backend/frontend changes, and talking points for pitching the capability.

---

## 1. Interactive Landed-Cost Narrative

### 1.1 Data Requirements

- **Tariff measure payloads**: leverage `tariff_measures.calc_fields` JSON; ensure each payload contains `rateTypeCode`, rate breakdown, source metadata, and formula mnemonic.
- **Auxiliary costs**: customs fees, freight, brokerage, duties, insurance (from existing services `frontend/src/app/calculator/integrated-page.tsx` and corresponding backend responses).
- **Agreement metadata**: pull agreement names, effective dates, and status (`backend/src/main/java/app/features/tariffs/entities/Agreement.java`).
- **Reference copy**: short plain-language explanations for common formulas (store in code or Markdown snippets consumed by the service).

### 1.2 Backend Implementation

1. **Normalize cost vectors**: extend tariff/customs calculators to emit a structured response (e.g., `CostComponent { id, label, amount, source, explanationKey }`).
2. **Narration service**: add a `LandedCostNarrator` component that maps `explanationKey` + payload data into human-friendly strings (e.g., “Ad valorem duty of 6.85% per US HTS schedule”).
3. **API contract**: create `/api/v1/analysis/landed-cost` endpoint aggregating tariff, customs, shipping, insurance data into `[CostComponent] + narrative array`. Ensure error handling if any component is missing.
4. **Caching**: reuse calculation results via request hash to avoid redundant duty computations.

### 1.3 Frontend Implementation

1. **UI placement**: enhance the calculator result section `frontend/src/app/calculator/integrated-page.tsx` to render:
   - Stacked bar chart or waterfall view of cost components (using existing chart library or lightweight custom SVG).
   - Expandable panels showing narrative strings (component summary, data source, reduction tip).
2. **Diff view**: optional toggle comparing current quote vs. previous baseline (store prior result state in `useState`).
3. **Accessibility**: ensure text explanations are available for screen readers and exportable (copy/share button).

### 1.4 GTM / Pitch Notes

- **Value proposition**: “Audit-ready landed cost explanations in one click.”
- **Slide content**: show before/after screenshot, highlight compliance confidence (“Clients understand how duty is computed”) and time saved in quote approvals.
- **KPI to claim**: reduced clarification emails, faster quote acceptance.

---

## 2. Scenario-Based Duty Optimization

### 2.1 Data Requirements

- **Candidate routes**: export country list, ports, carriers; collect from shipping service dataset or external API (e.g., Freightos, UN/LOCODE).
- **Agreements & tariffs**: existing database plus JSON payload for rate calculations across countries.
- **Logistics costs**: per route transport costs and lead times (current shipping microservice or manual seeding).
- **Business constraints**: acceptable delivery windows, quantity limits, preferred partners (capture via UI inputs or user profile).

### 2.2 Backend Implementation

1. **Scenario model**: define `TradeScenario` entity capturing `{exportCountry, importCountry, htsCode, route, transportMode, agreementOverride, incoterm}`.
2. **Scoring**: integrate OptaPlanner (Java) or ILP solver;
   - Hard constraints: compliance (agreement availability, HS eligibility), delivery deadline.
   - Soft constraints: minimize `landedCost`, optionally minimize `leadTime`.
   - Reuse JSON-based duty calculator for quick scoring per scenario.
3. **API**: add `/api/v1/optimization/scenarios` accepting baseline quote input and optional preferences; return top-N scenarios with breakdown (cost, time impact, compliance notes).
4. **Performance**: implement batching and caching; limit scenario count per request (e.g., 50) and prune dominated options.

### 2.3 Frontend Implementation

1. **Trigger**: add “Optimize quote” CTA in calculator results.
2. **Inputs**: allow user to specify optimization goal (min cost vs. balanced), optional constraints (max extra days).
3. **Results UI**: show ranked cards with savings, timeline, suggested actions (selecting card updates base quote state and re-runs calculators).
4. **Explainer**: attach the landed-cost narrative to each scenario for immediate comparison.

### 2.4 GTM / Pitch Notes

- **Value proposition**: “AI-assisted routed quotes that surface hidden savings while keeping compliance.”
- **Slide**: flow diagram (input quote → optimizer → recommended scenarios) with a case example showing dollar savings.
- **KPI**: average savings per shipment, faster decision cycles, increased margin per deal.

---

## 3. Risk & Insurance Advisor

### 3.1 Data Requirements

- **Risk signals**: HS-based hazard categories (`ProductRiskClassifier`), lane risk indexes (piracy, weather, political risk), seasonality data, historical claim rates.
- **Insurance pricing tables**: base premiums, loading factors by transport mode and risk tier (existing placeholders in `InsuranceRateCalculator`).
- **Customer preferences**: coverage limits, tolerance; capture via additional fields in insurance form.

### 3.2 Backend Implementation

1. **Risk aggregator**: extend `ProductRiskClassifier` to accept lane metadata (origin/destination, season) and external feeds; produce risk scores (0–100) and tier labels.
2. **Insurance recommendation service**: enhance `InsuranceCalculationService` to return coverage suggestion, premium estimate, and rationale (top risk factors).
3. **API**: add `/api/v1/risk-assessment` that combines risk score, recommended insurance package, and optional mitigation checklist (e.g., “use reinforced packaging”). Ensure outputs align with existing insurance endpoint for compatibility.
4. **Data ingestion**: plan background job or manual updates to keep risk index data fresh.

### 3.3 Frontend Implementation

1. **UI additions**: display risk gauge alongside landed cost results, with action button “Add recommended insurance.”
2. **Education**: include short paragraphs explaining risk drivers and coverage benefits; provide exportable PDF/email summary.
3. **Feedback loop**: allow user to accept/override recommendation; feed choice back to backend for analytics.

### 3.4 GTM / Pitch Notes

- **Value proposition**: “Predictive risk scoring that bundles the right insurance upsell.”
- **Slide**: gauge graphic with example (“Route risk: High → recommended premium US$1,120 → mitigation tips”).
- **KPI**: higher insurance attachment rate, reduced loss exposure, improved client trust.

---

## 4. Regulatory Change Radar

### 4.1 Data Requirements

- **Regulatory feeds**: RSS/JSON bulletins from USTR, EU TARIC, WTO, national customs agencies; store URL + polling cadence.
- **Watchlist**: user-saved HTS codes and country pairs (existing quote history or new `tariff_watchlist` table).
- **Change catalog**: normalized structure capturing notice ID, effective date, impacted HS/agreements, summary text.

### 4.2 Backend Implementation

1. **Ingestion job**: scheduled Spring task that fetches configured feeds, normalizes entries, and stores them in a `regulatory_notices` table.
2. **Impact resolver**: match notices against the watchlist using HS code prefixes and agreement references; flag relevant entries.
3. **Notification API**: expose `/api/v1/regulations/alerts` returning unread notices with impact summaries; mark-as-read endpoint for dismissal.
4. **Persistence**: audit table recording which user was notified and when for future analytics.

### 4.3 Frontend Implementation

1. **Notification surface**: reuse existing alert drawer on calculator results page to show newest regulatory alerts.
2. **Detail view**: modal or side panel with full notice text, effective timelines, and recommended actions (“re-quote before date X”).
3. **Preferences**: allow users to manage watchlist (add/remove HS-country pairs) from profile settings.

### 4.4 GTM / Pitch Notes

- **Value proposition**: “Stay ahead of tariff changes with proactive alerts on the commodities you quote.”
- **Slide**: screenshot of alert banner + stats on notices caught early.
- **KPI**: reduction in surprise duty adjustments, increased compliance confidence.

---

## 5. Quota & Safeguard Watchlist

### 5.1 Data Requirements

- **Quota datasets**: tariff-rate quotas, safeguard thresholds, anti-dumping duty schedules from official releases; seed as JSON fixtures if APIs unavailable.
- **Measure metadata**: extend `calc_fields` with optional `quota` block (`threshold`, `dutyBeyond`, `validFrom/To`).
- **Shipment context**: quantities/values already captured in calculator forms.

### 5.2 Backend Implementation

1. **Metadata enrichment**: update seeding pipeline to populate quota fields when available; fallback to manual admin uploads.
2. **Evaluation service**: compute utilization vs. threshold per quote and determine risk level (e.g., safe, approaching, exceeded).
3. **API response**: augment landed-cost narrative endpoint with quota status, recommended actions (alternate HTS, defer shipment).
4. **Batch monitor**: nightly job to refresh quota utilization aggregates for user watchlists.

### 5.3 Frontend Implementation

1. **Status badge**: display quota alert (green/amber/red) alongside duty results with tooltip explaining impact.
2. **Action prompts**: suggest optimizer scenarios (e.g., different source country) when quota nearing exhaustion.
3. **History tab**: optional chart showing quota usage trend for repeated shipments.

### 5.4 GTM / Pitch Notes

- **Value proposition**: “Never get caught by quota penalties—see risk before you commit.”
- **Slide**: quota gauge visual plus example savings from early reroute.
- **KPI**: avoided safeguard charges, improved shipment planning.

---

## 6. Document Readiness Checklist

### 6.1 Data Requirements

- **Compliance matrix**: mapping of HTS + agreement + destination to required documents (certificate of origin, import license, inspection report). Seed via curated CSV.
- **Tariff metadata**: reuse `calc_fields` and agreement details to auto-select applicable documents.
- **Template references**: storage location or URLs for document templates.

### 6.2 Backend Implementation

1. **Lookup service**: implement `ComplianceChecklistService` that resolves required documents based on quote input and tariff payload metadata.
2. **API**: extend landed-cost endpoint or add `/api/v1/compliance/checklist` returning document list with status (`required`, `optional`, `complete`), links, and guidance.
3. **Persistence**: allow users to mark documents as prepared/uploaded; store state for future quotes.

### 6.3 Frontend Implementation

1. **Checklist UI**: render interactive list in results panel with progress indicators and quick links to templates/uploads.
2. **Export**: provide “Download checklist” PDF/email for sharing with logistics partners.
3. **Integration**: tie completion states into quote summary so sales can confirm readiness before issuing final price.

### 6.4 GTM / Pitch Notes

- **Value proposition**: “Quote-to-compliance in one workflow—know exactly which documents to prepare.”
- **Slide**: screenshot of checklist and testimonial about reduced clearance delays.
- **KPI**: fewer shipment holds, faster customs clearance, improved customer satisfaction.

---

## Execution Checklist

- Align stakeholders on feature sequencing and KPIs.
- Finalize JSON payload schema before branching feature work.
- Stand up sandbox datasets for SG/CN to exercise multilateral calculations.
- Update pitch deck with mockups and quantified benefits once prototypes validate.

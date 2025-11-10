# TariffEase Feature Overview (Non-Technical Summary)

TariffEase is a digital workspace that helps trade, logistics, and finance teams understand the true landed cost of moving goods across borders. The platform blends duty calculation, freight optimization, risk insight, and regulatory intelligence so users can make confident shipping decisions and keep stakeholders informed.

---

## Guided Customer Journeys

### 1. Getting Started
1. **Landing page & sign-up** – Visitors are greeted by the TariffEase header with navigation items (`Calculator`, `Products`, `Dashboard`, `News`, `Admin`) plus a call-to-action button that routes to Clerk-hosted authentication.  
2. **Account creation** – The Clerk modal offers email/password, social login, and magic-link options. Successful sign-up shows a “You’re in!” confirmation and immediately redirects to the calculator onboarding screen.  
3. **First-time walkthrough** – A toast and subtle tooltip highlight the left-side stepper in the calculator, encouraging users to follow the guided flow. No configuration is required; sample data is available for sandbox exploration.

### 2. Dashboard Orientation
1. **Welcome banner** – Signed-in users land on `/dashboard`, where a cyan hero line reads “Welcome back, {FirstName}!” followed by a gray helper sentence (“Here’s your tariff calculation overview and recent activity”).  
2. **Performance tiles** – Four cards line the top row:  
   - *Total Calculations* (Calculator icon) – displays the number completed by the current account; the change badge turns emerald for upward trends or amber if activity has dropped.  
   - *Duties Calculated* (Dollar icon) – shows cumulative value of duties computed; currency matches the user’s preference.  
   - *Countries* (Globe icon) – tallies distinct import/export countries touched in recent activity.  
   - *Product Types* (Package icon) – counts saved products; this pulls live from the product library and updates as soon as new items are added.  
   Hovering over any tile reveals a tooltip explaining how the metric is derived.
3. **Recent Activity feed** – The left panel lists the latest four events (e.g., “Calculated tariff for Electronic Components”). Each row shows a status bullet (green for complete, gray for pending), a timestamp (“2 hours ago”), and optional monetary impact in emerald text. Clicking opens the linked record in the calculator or products module.  
4. **Quick Actions** – The right panel houses cards for “New Calculation,” “View Reports,” “Manage Products,” and “Country Settings.” Active entries highlight on hover and navigate to their respective pages; disabled cards appear dim with an explanatory tooltip (“Coming soon”).

### 3. Running a Calculation (Current Flow)
1. **Import country first** – The “Import Country (To)” dropdown is the only active field initially. Users can pick from the list or click the interactive globe to select visually. Choosing a destination immediately enables the rest of the form.  
2. **Export country second** – Once the destination is set, the “Export Country (From)” dropdown unlocks. Selecting the same country as import shows an inline warning and clears the field.  
3. **Tariff year third** – The “Tariff Year” button opens a dropdown of available years. When the user picks one, the selection appears on the button; closing the dropdown resets it to “Select tariff year…” if no year is chosen.  
4. **Product name** – Typing a product name (optional but recommended) triggers on-screen hints under the input (“Enter your product name to see matching HTS codes”). If the user selected a saved product earlier, the input shows a cyan border and a note (“From saved product – edit to refresh suggestions”).  
5. **HTS code selection** – The HTS input offers autocomplete with classification suggestions that reflect the product name, description, and selected destination. Each suggestion lists the code and short description. Selecting one updates the “Selected Classification” badge above the measurement section.  
6. **Measurement prompts** – Based on HTS details and tariff measure requirements, the form reveals quantity fields labeled with units (e.g., “Primary Quantity (KG)”). Only the required fields display; optional ones remain hidden to keep the form concise.  
7. **Customs value entry** – A currency input appears with a dollar icon inside the field. Helper text below clarifies that the customs value should include the price paid plus freight/insurance up to the border. Missing this value triggers a red validation message (“Customs value is required for duty and MPF calculation”).  
8. **Review notices** – An info banner summarizes rate-type expectations and any agreement used. If no additional measurements are required, a green panel confirms “No additional measurements needed – duty calculated as percentage of value.”  
9. **Submit** – The action button stays disabled until all required fields are complete and then reads “Calculate.” Submitting closes Step 1 and advances the progress indicator to Step 2 (“Scenario Planning”).

### 4. Planning Scenarios & Comparing Results
1. **Progress steps** – A three-step progress bar (“Product Classification → Scenario Planning → Compare Results”) stays anchored near the top so teams always know where they are in the journey.  
2. **Logistics Scenarios form** – Step 2 renders a “Logistics Scenarios” card. Shared shipment details capture weight, volume, and special-handling flags, while each variation gets its own export country picker and shipping-method tiles (Sea, Air, Land). Users can add or remove scenarios, and a “Discover Cheapest Route” button kicks off backend optimization.  
3. **Product summary & controls** – Under the form, a Product Summary card confirms the HTS code, trade lane target, customs value, and measurements. It offers “Back to Product Info” plus a primary “Calculate” button (or “Discovering…” animation while optimization runs).  
4. **Live status feedback** – A status panel shows validation errors or progress hints (“Reviewing cargo profile and special handling needs…”). When discovery is running, cyan banners explain how many evaluations have completed.  
5. **Best-option spotlight** – Step 3 opens the Scenario Comparison panel. The top section highlights the best scenario with a crowned badge, animated total-landed-cost ticker, cost-composition progress bar, and a list that quantifies differences versus the runner-up.  
6. **Risk and intelligence context** – If risk scoring or news impact is available, dedicated cards surface beneath the winner, embedding the full risk assessment widget and a newsroom banner tied to the HTS code and trade lane.  
7. **Detailed breakdown & table** – An accordion shows the full duty and fee breakdown for the winning scenario, while a comparison table lines up every scenario’s duties, customs fees, freight, insurance, and grand total. Deltas vs. the best option appear in green/red text, and each row reiterates the trade route and transport mode.  
8. **Save & restart** – A “Save scenario set” control stores the best metrics to local storage for later reference, and a “Start over” button resets the flow back to Step 1 when teams need to reclassify or change assumptions.

### 5. Managing Products & Catalog Data
1. **Products page layout** – The “My Saved Products” table lists every saved item with columns for name, HTS code, origin/destination, dimensional defaults, declared value, and action buttons. Empty states encourage the first save.  
2. **Add/Edit workflow** – Selecting “Add Product” navigates to a dedicated form page. The form mirrors calculator fields (including HTS autocomplete and country selectors), validates entries, and posts success or error toasts before returning to the table. Editing a row reuses the same form with prefilled values.  
3. **Impact on dashboard** – Saving a product immediately updates the dashboard’s “Product Types” tile and records the event inside Recent Activity (e.g., “Added product – Textile Materials”).

### 6. Monitoring Trade News
1. **News landing page** – A card grid shows recent articles with urgency badges, cost-direction badges (Cost ↑/↓ plus percentage), publication timestamp, headline, summary snippet, and engagement stats (views, likes, comments). Pagination controls let users browse older stories.  
2. **Article detail** – Each article page includes urgency and impact badges, summary, admin/user impact callouts, affected HTS codes, tag chips, citation links, and a prominent “Read Full Article” button that opens the original source.  
3. **Error and loading states** – Skeleton loaders render while data fetches, and descriptive banners handle API errors, guiding users back to the newsroom list.

### 7. Administrative Oversight
1. **Admin dashboard** – Users with permission see an “Admin” navigation link that opens a stats overview (total tariff measures, countries, HTS counts) plus a “Get Token” button that copies the Clerk-issued JWT for API testing.  
2. **Tariff Measures management** – The enabled module provides a paginated table with add/edit actions, and a slide-over form lets admins create or update measures. Returning to the dashboard reveals other sections (Countries, HTS Codes) marked “Coming Soon,” signaling roadmap items without exposing unfinished screens.

---

## Feature Highlights (What Users Experience)

- **Tariff & Duty Intelligence** – Auto-selects the best agreement, explains why a rate type was chosen, and highlights required quantities in tooltips.  
- **Customs, Freight, Insurance & Risk** – Presents estimated fees and surcharges with context (“Fuel surcharge calculated using current bunker index”). Risk dials change color and offer mitigation tips.  
- **Integrated Calculator Workspace** – Keeps every cost component aligned through real-time recalculation and in-context charts.  
- **Scenario Planning & Route Optimization** – A dedicated logistics planner collects shared shipment details, supports multiple scenario variations, and surfaces the best option with cost composition, savings, and live discovery progress.  
- **Saved Products & Knowledge Support** – Centralized product templates keep HTS details, default weights/volumes, and notes in sync with the calculator.  
- **Newsroom Intelligence** – Card-based news browsing with impact badges, engagement stats, and detailed article views keeps teams current on tariff changes.

---

## Roles & Permissions

- **Public visitors** can browse trade news, check country references, and read documentation.  
- **Authenticated users** gain access to the full calculator suite, scenario comparisons, product library, and export features.  
- **Administrators** manage HTS data, tariff measures, agreements, newsroom ingestion, announcements, and upcoming analytics.

---

## Administrative Toolkit (High-Level)

- Upload or revise tariff, HTS, currency, and country datasets in bulk.  
- Trigger news-processing jobs, moderate newsroom content, and publish announcements.  
- Plan future enhancements such as user analytics dashboards, comment moderation, and collaboration workflows.

---

## Roadmap Themes (Public-Facing)

- **Enhanced storytelling** – clearer narratives for each cost component with visual explanations.  
- **Advanced optimization** – deeper “what-if” analysis for tariff engineering, substantial transformation, and free-trade-zone advantages.  
- **Compliance alerts** – watchlists for regulatory changes, quotas, and safeguard measures with proactive notifications.  
- **Collaboration & communication** – shared quotes, approval workflows, announcement center, and personalized news feeds.

---

## Onboarding & Support

- The calculator’s progress steps, inline validation messages, and status panel give real-time guidance whenever a field is missing or an evaluation fails.  
- Dashboard metrics, product tables, and newsroom cards include descriptive helper text so teams understand what each surface represents.  
- Admins can retrieve JWT tokens directly from the Admin dashboard for troubleshooting API calls without leaving the app.

TariffEase continues to evolve, but its mission stays constant: give companies a single, trustworthy view of global trade costs so they can ship smarter, faster, and with complete confidence.


what can be done concurrently: regulatory advisory + others
prereq/ important things that might break our features: multiple country data with 1,3,6
maybe we include the data at the last part when all things are done?
<<<<<<< HEAD
***

### 1. Interactive Landed-Cost Narrative

*   **What it is:** Instead of just showing the final tariff cost, this feature provides a transparent, line-by-line breakdown of every single component that makes up the total "landed cost." It's designed to build trust and provide audit-ready explanations.
*   **Example:** Imagine you're importing $10,000 worth of leather shoes from Italy to the United States.
    *   Instead of just seeing a final bill of "$984.64", you would see an interactive breakdown like this:
        *   **Customs Value:** `$10,000.00`
        *   **Ad Valorem Duty (8.5%):** `+ $850.00`
            *   *(Click to expand)* -> "Based on HTS code 6403.99.90 for leather footwear, the U.S. normal trade rate is 8.5%."
        *   **Merchandise Processing Fee (MPF):** `+ $34.64`
            *   *(Click to expand)* -> "Calculated as 0.3464% of the customs value. This is a standard U.S. Customs fee."
        *   **Freight & Insurance Estimate:** `+ $100.00`
        *   ---
        *   **Total Landed Cost:** **`$984.64`**

### 2. Scenario-Based Duty Optimization

*   **What it is:** This is an AI-powered "what-if" analysis tool. After you get an initial quote, you can ask the system to find you a better deal. It will automatically explore different sourcing strategies, shipping routes, and product configurations to find ways to legally reduce your duty and shipping costs.

*   **A Note on Legality (Your Question):** You are right to be cautious. Illegally circumventing tariffs, for example by shipping goods from Country A through Country B and simply re-labeling them as "Made in B" without any significant work being done, is known as **illegal transshipment** and constitutes customs fraud.

    Our optimization feature would **only** model legal strategies. The key legal principle is **"Substantial Transformation."** For a product to legally claim a new country of origin, it must be fundamentally transformed there. This is a legal and widely used practice. Here are the common, legal methods companies use, which this feature would help you explore:

    1.  **Changing Origin via Manufacturing (Substantial Transformation):** This is the most common method. If you perform significant manufacturing in a country that has a Free Trade Agreement (FTA) with the destination country, the product's origin legally changes.
        *   **Legal Loophole Example:** A US company designs a shirt. Instead of importing finished shirts from China (subject to high tariffs), they import Chinese fabric into Vietnam. In their Vietnamese factory, they cut and sew the fabric into finished shirts. Because the product was substantially transformed (from fabric to shirt), its country of origin is now legally Vietnam. It can now be imported into the US under the more favorable US-Vietnam trade terms.

    2.  **Tariff Engineering (Product Modification):** This involves slightly altering a product's design or material composition to legally re-classify it under a different HTS code that has a lower duty rate. This is legal as long as the product genuinely fits the new classification.

    3.  **Utilizing Foreign Trade Zones (FTZs):** Companies can use an FTZ (a secured area treated as outside the customs territory) to import components, manufacture a product, and then export it, often without paying duties to the host country. Duties are only paid if the final product enters the host country's domestic market.

*   **Updated Example:** You want to ship a container of solar panels from Shanghai, China to Los Angeles, USA.
    *   **Your Initial Quote:** $4,500 in duties, 30-day transit time.
    *   You click the **"Optimize Quote"** button. The system presents you with cards:
        *   **Scenario A: Cost Saver (via Manufacturing)**
            *   "Perform final assembly at your partner factory in **Malaysia**. The components will be substantially transformed, legally changing the origin."
            *   **New Duty:** `$2,800` (You save $1,700!)
            *   **New Transit Time:** 34 days
        *   **Scenario B: Time Saver**
            *   "Use an expedited sea & rail route via the Port of Prince Rupert, Canada."
            *   **New Duty:** `$4,600`
            *   **New Transit Time:** 22 days (You save 8 days!)

### 3. Risk & Insurance Advisor

*   **What it is:** This feature acts as a risk analyst for your shipment. It assesses the product type and shipping lane for potential hazards (like piracy, political instability, or weather) and then recommends the specific type and amount of insurance you need.
*   **Example:** You're shipping sensitive electronics through the Red Sea during a period of political tension.
    *   Next to your cost results, a **Risk Gauge** appears, showing **"High (82/100)"**.
    *   The advisor notes:
        *   **Identified Risks:** High piracy threat in the current shipping lane; product is susceptible to damage from humidity.
        *   **Recommendation:** "We suggest an 'All-Risk' insurance policy to cover theft and environmental damage. The estimated premium is $520. We also recommend adding moisture-absorbent packets to the container."

### 4. Regulatory Change Radar

*   **What it is:** This is a proactive alert system. You can "watch" certain products or trade routes that are important to your business. The system then monitors global regulatory agencies, and if a new tariff or rule is announced that will affect you, it sends you an immediate notification.
*   **Example:** Your company frequently imports cheese from the EU to the USA. You have this route on your "Watchlist."
    *   The U.S. government announces new retaliatory tariffs on European dairy products, effective in 60 days.
    *   You receive an email and an in-app alert:
        *   **"Regulatory Alert:** A new 25% tariff has been announced for your watched 'EU to USA Cheese' route. This will impact shipments arriving after [Effective Date]. We recommend you re-quote your future orders now."

### 5. Quota & Safeguard Watchlist

*   **What it is:** This feature helps you avoid massive, unexpected fees by tracking import quotas. Many countries allow a certain quantity of a product to be imported at a low duty rate, but charge a much higher rate for anything over that limit. This tool watches those limits for you.
*   **Example:** You want to import a large quantity of aluminum from Canada to the USA.
    *   The system knows the U.S. has a Tariff-Rate Quota (TRQ) on Canadian aluminum.
    *   As you enter your shipment details, a **Quota Status Badge** appears:
        *   **"Amber Alert:** The U.S. quota for Canadian aluminum is currently 92% full. Your planned shipment volume may push you over the limit, subjecting a portion of it to a higher 10% duty instead of the usual 0%.
        *   **Suggestion:** Consider splitting the shipment to arrive over two months."

### 6. Document Readiness Checklist

*   **What it is:** This feature automatically generates a complete, interactive checklist of all the customs and compliance documents required for your specific shipment. It takes the guesswork out of the paperwork.
*   **Example:** You are shipping medical devices from Germany to Brazil.
    *   After you calculate your tariff, a new "Compliance" tab appears with the following checklist:
        *   `[ ]` **Commercial Invoice**
        *   `[ ]` **Certificate of Origin** (Needed to claim EU-Mercosur agreement rates)
        *   `[ ]` **ANVISA Import License** (Required for medical devices in Brazil)
        *   `[ ]` **Bill of Lading / Air Waybill**
    *   You can click on each item to see details, download a template, or mark it as complete, ensuring you have everything ready for a smooth customs clearance.
=======

---

### Progress Tracker

- [x] Interactive Landed-Cost Narrative — implemented in `frontend/src/app/calculator/integrated-page.tsx`
- [x] AI-Powered HTS Code Classification — implemented with AWS Bedrock + pgvector
- [ ] Scenario-Based Duty Optimization
- [ ] Risk & Insurance Advisor
- [ ] Tariff Negotiation Watch
- [ ] Regulatory Change Radar
- [ ] Quota & Safeguard Watchlist

---

### 1. Interactive Landed-Cost Narrative

*   **What it is:** Instead of just showing the final tariff cost, this feature provides a transparent, line-by-line breakdown of every single component that makes up the total "landed cost." It's designed to build trust and provide audit-ready explanations.
*   **Example:** Imagine you're importing $10,000 worth of leather shoes from Italy to the United States.
    *   Instead of just seeing a final bill of "$984.64", you would see an interactive breakdown like this:
        *   **Customs Value:** `$10,000.00`
        *   **Ad Valorem Duty (8.5%):** `+ $850.00`
            *   *(Click to expand)* -> "Based on HTS code 6403.99.90 for leather footwear, the U.S. normal trade rate is 8.5%."
        *   **Merchandise Processing Fee (MPF):** `+ $34.64`
            *   *(Click to expand)* -> "Calculated as 0.3464% of the customs value. This is a standard U.S. Customs fee."
        *   **Freight & Insurance Estimate:** `+ $100.00`
        *   ---
        *   **Total Landed Cost:** **`$984.64`**

### 2. AI-Powered HTS Code Classification Assistant

- **What it is:** An intelligent search system that uses AWS Bedrock AI to help users find the correct HTS (Harmonized Tariff Schedule) code for their products. Instead of manually browsing through 12,000+ codes, users simply describe their product in natural language.

- **How it works:** Uses semantic search powered by AWS Bedrock's **Cohere Embed Multilingual V4** model and PostgreSQL's pgvector extension. The system understands meaning in 108+ languages, not just keywords, so it can match "car parts" with "automobile components" even without exact keyword overlap. Uses 1024-dimensional vectors for high accuracy classification. Optimized for Singapore region.

- **Example:** You're importing a product but don't know the HTS code.

  - **Traditional approach:** Browse through tariff schedules, search by chapter, manually find the code (15-30 minutes)
  - **With AI Classification:**
    - User types: _"wireless bluetooth headphones with active noise cancellation"_
    - System returns:
      1. **8518.30.20** - Headphones and earphones (Confidence: **HIGH** 92%)
      2. **8518.30.90** - Other audio equipment (Confidence: **HIGH** 87%)
      3. **8517.62.00** - Wireless communication devices (Confidence: **MEDIUM** 73%)
    - User selects top match → automatically used in tariff calculation
  - **Time saved:** 2 seconds vs 15+ minutes

- **Technical Implementation:**
  - **Backend:** Spring Boot + AWS Bedrock SDK
  - **Database:** PostgreSQL with pgvector extension (stores 1024-dimensional vectors)
  - **AI Model:** Cohere Embed Multilingual V4 (108+ languages, multimodal)
  - **Region:** AWS Singapore (ap-southeast-1)
  - **Search Methods:**
    - Pure vector similarity (best for ambiguous descriptions)
    - Hybrid (vector + keyword boosting) — recommended default
    - Full-text search fallback (if AI unavailable)
- **API Endpoints:**

  - `POST /api/v1/hts/search` - Advanced search with confidence scoring
  - `GET /api/v1/hts/search/simple?query=...` - Quick search

- **Cost:**

  - One-time setup: ~$1.30 (generate embeddings for all codes)
  - Per search: ~$0.0001 (essentially free)
  - 10,000 searches/month: ~$1.00

- **Business Value:**

  - **Reduces classification errors** (penalties can be 20% of shipment value)
  - **Saves time** (2 seconds vs 15+ minutes per product)
  - **Improves user experience** (no tariff expertise required)
  - **Increases accuracy** (semantic understanding vs keyword matching)

- **Documentation:** See `docs/backend/feature/hts-code-ai-classification.md` and `backend/AWS_BEDROCK_SETUP.md`

---

### 3. Scenario-Based Duty Optimization

*   **What it is:** This is an AI-powered "what-if" analysis tool. After you get an initial quote, you can ask the system to find you a better deal. It will automatically explore different sourcing strategies, shipping routes, and product configurations to find ways to legally reduce your duty and shipping costs.

*   **A Note on Legality (Your Question):** You are right to be cautious. Illegally circumventing tariffs, for example by shipping goods from Country A through Country B and simply re-labeling them as "Made in B" without any significant work being done, is known as **illegal transshipment** and constitutes customs fraud.

    Our optimization feature would **only** model legal strategies. The key legal principle is **"Substantial Transformation."** For a product to legally claim a new country of origin, it must be fundamentally transformed there. This is a legal and widely used practice. Here are the common, legal methods companies use, which this feature would help you explore:

    1.  **Changing Origin via Manufacturing (Substantial Transformation):** This is the most common method. If you perform significant manufacturing in a country that has a Free Trade Agreement (FTA) with the destination country, the product's origin legally changes.
        *   **Legal Loophole Example:** A US company designs a shirt. Instead of importing finished shirts from China (subject to high tariffs), they import Chinese fabric into Vietnam. In their Vietnamese factory, they cut and sew the fabric into finished shirts. Because the product was substantially transformed (from fabric to shirt), its country of origin is now legally Vietnam. It can now be imported into the US under the more favorable US-Vietnam trade terms.

    2.  **Tariff Engineering (Product Modification):** This involves slightly altering a product's design or material composition to legally re-classify it under a different HTS code that has a lower duty rate. This is legal as long as the product genuinely fits the new classification.

    3.  **Utilizing Foreign Trade Zones (FTZs):** Companies can use an FTZ (a secured area treated as outside the customs territory) to import components, manufacture a product, and then export it, often without paying duties to the host country. Duties are only paid if the final product enters the host country's domestic market.

*   **Updated Example:** You want to ship a container of solar panels from Shanghai, China to Los Angeles, USA.
    *   **Your Initial Quote:** $4,500 in duties, 30-day transit time.
    *   You click the **"Optimize Quote"** button. The system presents you with cards:
        *   **Scenario A: Cost Saver (via Manufacturing)**
            *   "Perform final assembly at your partner factory in **Malaysia**. The components will be substantially transformed, legally changing the origin."
            *   **New Duty:** `$2,800` (You save $1,700!)
            *   **New Transit Time:** 34 days
        *   **Scenario B: Time Saver**
            *   "Use an expedited sea & rail route via the Port of Prince Rupert, Canada."
            *   **New Duty:** `$4,600`
            *   **New Transit Time:** 22 days (You save 8 days!)

### 4. Risk & Insurance Advisor

*   **What it is:** This feature acts as a risk analyst for your shipment. It assesses the product type and shipping lane for potential hazards (like piracy, political instability, or weather) and then recommends the specific type and amount of insurance you need.
*   **Example:** You're shipping sensitive electronics through the Red Sea during a period of political tension.
    *   Next to your cost results, a **Risk Gauge** appears, showing **"High (82/100)"**.
    *   The advisor notes:
        *   **Identified Risks:** High piracy threat in the current shipping lane; product is susceptible to damage from humidity.
        *   **Recommendation:** "We suggest an 'All-Risk' insurance policy to cover theft and environmental damage. The estimated premium is $520. We also recommend adding moisture-absorbent packets to the container."

### 5. Regulatory Change Radar

*   **What it is:** This is a proactive alert system. You can "watch" certain products or trade routes that are important to your business. The system then monitors global regulatory agencies, and if a new tariff or rule is announced that will affect you, it sends you an immediate notification.
*   **Example:** Your company frequently imports cheese from the EU to the USA. You have this route on your "Watchlist."
    *   The U.S. government announces new retaliatory tariffs on European dairy products, effective in 60 days.
    *   You receive an email and an in-app alert:
        *   **"Regulatory Alert:** A new 25% tariff has been announced for your watched 'EU to USA Cheese' route. This will impact shipments arriving after [Effective Date]. We recommend you re-quote your future orders now."

### 6. Quota & Safeguard Watchlist

*   **What it is:** This feature helps you avoid massive, unexpected fees by tracking import quotas. Many countries allow a certain quantity of a product to be imported at a low duty rate, but charge a much higher rate for anything over that limit. This tool watches those limits for you.
*   **Example:** You want to import a large quantity of aluminum from Canada to the USA.
    *   The system knows the U.S. has a Tariff-Rate Quota (TRQ) on Canadian aluminum.
    *   As you enter your shipment details, a **Quota Status Badge** appears:
        *   **"Amber Alert:** The U.S. quota for Canadian aluminum is currently 92% full. Your planned shipment volume may push you over the limit, subjecting a portion of it to a higher 10% duty instead of the usual 0%.
        *   **Suggestion:** Consider splitting the shipment to arrive over two months."

### 7. Tariff Negotiation Watch

- **What it is:** A lightweight module on the integrated results page that surfaces current tariff-related headlines tied to the shipment’s HTS and trade lane, then lets users explore duty volatility scenarios.
- **Example Demo Flow:**
  - User views a China → USA shipment. The page shows **Headline Snapshot** cards (mocked for demo) based on recent tariff talks, each tagged with sentiment such as "de-escalating risk."
  - A **Volatility Slider** or toggle applies ±X% duty adjustments for "Talks Succeed" vs. "Talks Collapse," instantly recomputing the landed-cost breakdown so users see exposure shifts.
  - Pair with Scenario-Based Duty Optimization (e.g., "If talks fail, consider Scenario B: assemble in Malaysia to change origin") to reinforce actionable next steps.
- **Status:** Not started. Demo can ship with local JSON for headlines and slider logic in `frontend/src/app/calculator/integrated-page.tsx`.

---

### Shared Event Intelligence Pipeline (Tariff Negotiation Watch & Regulatory Change Radar)

- **Shared Components:** Common ingestion + LLM summarization service that normalizes events into structured fields (keywords/HTS/country, sentiment, effective date) and routes them to user watchlists.
- **Tariff Negotiation Watch Sources:** High-frequency media feeds (e.g., GDELT, NewsAPI, Bing News) filtered by HTS/trade lane keywords. Headlines decay quickly (24–48h) and get lightweight LLM tagging for escalating vs. de-escalating sentiment.
- **Regulatory Change Radar Sources:** Authoritative releases (USTR, WTO, customs gazettes) ingested daily/weekly. LLM extracts effective dates, new rates, and impacted HTS codes; alerts persist longer and trigger notifications.
- **Next Steps:** Prototype the shared ingestion service with two source configs (news vs. regulatory bulletins), define routing rules that map events to saved shipments/watchlists, and expose APIs for the UI modules.
>>>>>>> origin/dev

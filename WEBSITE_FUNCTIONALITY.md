# TariffEase - Complete Website Functionality Documentation

**Project Name:** TariffEase  
**Type:** International Trade & Tariff Calculation Platform  
**Tech Stack:** Spring Boot 3.x (Backend) + Next.js (Frontend) + PostgreSQL (AWS RDS)  
**Last Updated:** November 2, 2025

---

## Table of Contents

1. [Overview](#overview)
2. [Core Features](#core-features)
3. [API Endpoints Reference](#api-endpoints-reference)
4. [User Roles & Permissions](#user-roles--permissions)
5. [Planned Features (Roadmap)](#planned-features-roadmap)
6. [Technical Architecture](#technical-architecture)

---

## Overview

TariffEase is a comprehensive international trade platform that helps businesses calculate landed costs, optimize shipping routes, assess risks, and stay informed about regulatory changes. The platform integrates multiple cost components (tariffs, customs, freight, insurance) into a single unified calculation system.

### Key Value Propositions

- **Transparent Cost Calculation**: Line-by-line breakdown of all import/export costs
- **Trade Intelligence**: AI-powered route optimization and scenario planning
- **Risk Management**: Integrated risk assessment and insurance recommendations
- **Regulatory Compliance**: Real-time trade news and regulatory alerts
- **Audit-Ready Documentation**: Complete paper trail for customs compliance

---

## Core Features

### 1. Authentication & User Management

**Technology:** Clerk (Frontend) + JWT (Backend)  
**Status:** ✅ Implemented

#### Capabilities:

- **User Registration**: Handled by Clerk on frontend
- **User Login**: Clerk-based authentication with JWT token generation
- **Username/Email Validation**: Check availability before registration
- **Secure Logout**: Backend cleanup and token invalidation
- **Role-Based Access**: User and Admin roles with different permissions

#### Endpoints:

- `POST /api/auth/register` - ⚠️ Deprecated (Clerk handles this)
- `POST /api/auth/login` - ⚠️ Deprecated (Clerk handles this)
- `POST /api/auth/logout` - Logout cleanup
- `GET /api/auth/check-username/{username}` - Check username availability
- `GET /api/auth/check-email/{email}` - Check email availability

---

### 2. Tariff Calculation

**Status:** ✅ Fully Implemented  
**Complexity:** High - Multi-rate type support with temporal versioning

#### 2.1 Core Tariff Calculator

**Endpoint:** `POST /api/v1/tariffs/calculate`

**Functionality:**

- Calculates import duties based on HTS (Harmonized Tariff Schedule) codes
- Supports multiple rate types (0-7):
  - **Type 0**: Duty free
  - **Type 1**: Specific rate × Quantity 1
  - **Type 2**: Specific rate × Quantity 2
  - **Type 3**: (Specific × Q1) + (Other rate × Q2)
  - **Type 4**: (Specific × Q1) + (Ad valorem % × Value)
  - **Type 5**: (Specific × Q2) + (Ad valorem % × Value)
  - **Type 6**: (Specific × Q1) + (Other × Q2) + (Ad valorem × Value)
  - **Type 7**: Ad valorem % × Value
- Automatic agreement selection between country pairs
- Fallback logic for missing HTS codes or agreements

**Input:**

```json
{
  "importIso3": "USA",
  "exportIso3": "AFG",
  "htsCode": "1013000",
  "customsValue": 50000,
  "quantity": 100,
  "quantity2": 0,
  "agreementName": "MFN", // Optional
  "rateTypeCode": "7" // Optional
}
```

**Output:**

```json
{
  "htsCode": "1013000",
  "agreement": "MFN",
  "rateTypeCode": "7",
  "customsValue": 50000,
  "quantity": 100,
  "adValPortion": 3400.0,
  "specificPortion": 0.0,
  "totalDuty": 3400.0
}
```

#### 2.2 HTS Code Intelligence

**Endpoints:**

- `POST /api/v1/tariffs/hts-suggestions` - AI-powered HTS code recommendations
- `POST /api/v1/tariffs/hts-details` - Get detailed HTS code information and required form fields

**Functionality:**

- Natural language product description → HTS code suggestions
- Dynamic form field generation based on HTS requirements
- Product classification assistance

#### 2.3 HTS Code Management (Admin)

**Base Path:** `/api/v1/tariffs/hts-codes`

**Endpoints:**

- `POST /` - Create new HTS code
- `GET /` - Get all HTS codes (paginated)
- `GET /{id}` - Get specific HTS code by ID
- `GET /current` - Get current active HTS code for country/code pair
- `GET /at-date` - Get HTS code valid at specific date (temporal queries)
- `GET /search` - Search by description keyword
- `GET /by-prefix` - Find codes by prefix (e.g., "84" for machinery)
- `PUT /{id}` - Update HTS code (creates new temporal version)
- `PUT /{id}/description` - Update description only
- `DELETE /{id}` - Soft delete HTS code

**Key Features:**

- Temporal versioning (tracks historical changes)
- Country-specific HTS codes
- Full-text search capabilities

#### 2.4 Tariff Measure Management (Admin)

**Base Path:** `/api/v1/tariffs/tariff-measures`

**Endpoints:**

- `POST /` - Create tariff measure
- `GET /` - Get all measures (paginated)
- `GET /{id}` - Get specific measure
- `GET /current` - Get current active measures
- `GET /at-date` - Get measures valid at date
- `GET /by-hts-code-id` - Get measures for HTS code
- `PUT /{id}` - Update measure
- `PUT /{id}/rate` - Update rate only
- `DELETE /{id}` - Soft delete measure
- `GET /rate-types` - Get available rate type codes

**Key Features:**

- Multiple rate types per HTS code
- Agreement-based rate differentiation
- Temporal tracking of rate changes

#### 2.5 Trade Agreement Management

**Endpoints:**

- Create, read, update agreements between countries
- Track bilateral and multilateral trade agreements
- Support for MFN (Most Favored Nation), FTA (Free Trade Agreement), etc.

---

### 3. Customs Calculation

**Endpoint:** `POST /api/v1/customs/calculate`  
**Status:** ✅ Implemented

#### Functionality:

- Calculates customs duties and taxes
- Merchandise Processing Fees (MPF) for US imports
- Harbor Maintenance Fees
- Country-specific customs calculations
- Integration with tariff calculator for total landed cost

**Output Includes:**

- Base customs value
- Applicable fees and taxes
- Total customs amount
- Fee calculation breakdown

---

### 4. Freight Calculation

**Endpoint:** `POST /api/v1/freight/calculate`  
**Status:** ✅ Implemented

#### Functionality:

- **Multi-modal transport support**:
  - Sea freight (FCL/LCL)
  - Air freight
  - Rail
  - Road/Truck
- **Route optimization**: Origin → Destination cost and time calculations
- **Cost components**:
  - Base freight rate
  - Fuel surcharges
  - Terminal handling charges
  - Documentation fees
- **Transit time estimates**
- **Cargo details**: Weight, volume, dimensions

**Key Features:**

- Distance-based calculations
- Seasonal rate adjustments
- Container type pricing (20ft, 40ft, 40ft HC)

---

### 5. Insurance Calculation

**Endpoint:** `POST /api/v1/insurance/calculate`  
**Status:** ✅ Implemented

#### Functionality:

- **Coverage types**:
  - All-Risk insurance
  - Named Perils
  - War & Strikes
  - Theft & Pilferage
- **Premium calculation** based on:
  - Cargo value
  - Transport mode
  - Route risk level
  - Product category (hazardous, fragile, etc.)
- **Risk-adjusted pricing**

**Output:**

- Recommended coverage amount
- Premium estimate
- Policy type recommendations
- Terms and conditions summary

---

### 6. Risk Assessment

**Endpoint:** `POST /api/v1/risk/assess`  
**Status:** ✅ Implemented

#### Functionality:

- **Multi-factor risk scoring**:
  - Product hazard classification (HTS-based)
  - Shipping lane security (piracy, political instability)
  - Seasonal weather risks
  - Handling requirements
- **Risk levels**: Low, Medium, High, Critical (0-100 scale)
- **Risk factors breakdown**:
  - Country political stability
  - Route-specific threats
  - Product fragility/hazard
  - Regulatory complexity
- **Mitigation recommendations**

**Output:**

```json
{
  "riskScore": 82,
  "riskLevel": "HIGH",
  "factors": [
    "High piracy threat in shipping lane",
    "Product susceptible to humidity damage"
  ],
  "recommendations": [
    "Use All-Risk insurance",
    "Add moisture-absorbent packets",
    "Consider armed escort in high-risk zones"
  ],
  "insuranceRecommendation": {
    "coverageType": "ALL_RISK",
    "estimatedPremium": 520.0
  }
}
```

---

### 7. Trade Route Discovery & Optimization

**Endpoint:** `POST /api/v1/discovery/cheapest-route`  
**Status:** ✅ Implemented

#### Functionality:

- **Intelligent route discovery**: Finds optimal import/export configurations
- **Multi-variable optimization**:
  - Minimize total landed cost
  - Balance cost vs. transit time
  - Legal tariff engineering opportunities
- **Scenario generation**:
  - Alternative source countries (utilizing FTAs)
  - Different transport modes
  - Transit hub optimization
- **Compliance-first**: Only suggests legal strategies (no illegal transshipment)

**Use Cases:**

1. **Manufacturing Relocation**: Find countries with favorable trade agreements
2. **Tariff Engineering**: Legal product modifications to change HTS classification
3. **Route Alternatives**: Different ports/shipping lanes
4. **Time vs. Cost Trade-offs**: Expedited vs. economical routes

**Example Output:**

```json
{
  "scenarios": [
    {
      "scenarioId": "1",
      "description": "Manufacture in Vietnam, ship via Ho Chi Minh Port",
      "totalCost": 12450.0,
      "savings": 3200.0,
      "savingsPercent": 20.5,
      "transitDays": 28,
      "legalRationale": "Substantial transformation in Vietnam under US-Vietnam trade agreement"
    },
    {
      "scenarioId": "2",
      "description": "Direct from China via Port of Los Angeles",
      "totalCost": 15650.0,
      "savings": 0,
      "savingsPercent": 0,
      "transitDays": 24
    }
  ]
}
```

---

### 8. Country & Geographic Data

**Base Path:** `/api/v1/countries`  
**Status:** ✅ Implemented

#### Endpoints:

- `GET /` - Get all countries (without coordinate data for performance)
- `GET /{iso3}` - Get country by ISO3 code (lightweight)
- `GET /{iso3}/with-coordinates` - Get country with geographic coordinates

#### Functionality:

- **Country master data**:
  - ISO3 codes (USA, CHN, SGP, etc.)
  - Country names
  - Geographic coordinates (for mapping)
  - Regional groupings
- **Performance optimization**: Coordinates loaded only when needed
- **Integration**: Links to tariff measures, trade agreements, risk profiles

**Use Cases:**

- Populate dropdown menus
- Map visualizations
- Route planning
- Country-specific regulations

---

### 9. Currency Management

**Base Path:** `/api/v1/currency`  
**Status:** ✅ Implemented

#### Endpoints:

- `GET /exchange-rates` - Get exchange rate for currency pair and date
- `POST /exchange-rates` - Create new exchange rate (Admin)
- `POST /convert` - Convert amount between currencies

#### Functionality:

- **Multi-currency support**: All major world currencies
- **Historical rates**: Time-series exchange rate data
- **Automatic conversion**: Customs value, freight, insurance calculations
- **Rate sources**: Multiple data providers with fallback

**Use Cases:**

- Convert invoice amounts to destination currency
- Historical rate lookups for past transactions
- Multi-currency landed cost breakdowns

---

### 10. Newsroom (Trade Intelligence)

**Base Path:** `/api/news`  
**Status:** ✅ Backend Complete | ⏳ Frontend In Progress

#### 10.1 Public News Endpoints

**Endpoints:**

- `GET /api/news` - Get all news articles (paginated)
- `GET /api/news/{newsId}` - Get specific article (increments view count)
- `GET /api/news/date-range` - Filter articles by date range
- `GET /api/news/by-country` - Filter by import/export country

#### 10.2 Admin News Management

**Base Path:** `/api/admin/newsroom`  
**Admin Only - Requires ADMIN role**

**Endpoints:**

- `POST /process-news` - Manually trigger news processing
- `GET /test-perplexity` - Test Perplexity API connection

#### Functionality:

- **Automated news aggregation**: Perplexity API integration
- **Scheduled updates**: Every 4 hours (6 times/day)
- **AI-powered analysis**:
  - Trade policy changes
  - Tariff updates
  - Regulatory announcements
  - Country-specific impacts
- **Smart categorization**:
  - Affected countries (import/export)
  - Affected HTS codes
  - Impact direction (positive/negative)
  - Affected user percentage
  - Urgency level
- **Engagement features** (Coming Soon):
  - View counts
  - Like/dislike
  - Comment threads
  - Share functionality

**News Article Structure:**

```json
{
  "newsId": 1,
  "headline": "US Announces 25% Tariff on Steel Imports",
  "summary": "Effective March 2025...",
  "adminImpact": "Update HTS codes 7208-7216 with new rates",
  "userImpact": "Steel importers will see 25% cost increase",
  "originalUrl": "https://...",
  "tags": ["tariffs", "steel", "USA"],
  "affectedPercentage": 15,
  "affectedDirection": "NEGATIVE",
  "importCountries": ["USA"],
  "exportCountries": ["CHN", "JPN"],
  "htsCodes": ["720890", "721070"],
  "effectiveDate": "2025-03-15",
  "urgencyLevel": "high",
  "viewCount": 1247,
  "likeCount": 89,
  "commentCount": 23,
  "createdAt": "2025-11-01T14:30:00"
}
```

**Cost Analysis:**

- Per API call: $0.005
- Daily calls: 6 (every 4 hours)
- Monthly cost: ~$0.90
- $5 initial credit = 5.5 months of operation

---

### 11. Integrated Cost Calculator (Frontend)

**Path:** `/calculator`  
**Status:** ✅ Fully Implemented

#### Features:

- **Single unified interface** for all cost calculations
- **Step-by-step wizard**:
  1. Product details (HTS code, description)
  2. Shipping information (origin, destination, transport mode)
  3. Cargo details (weight, volume, value)
  4. Insurance preferences
- **Real-time calculations** as user inputs data
- **Cost breakdown visualization**:
  - Stacked bar chart
  - Line-by-line itemization
  - Percentage distribution pie chart
- **Scenario comparison**:
  - Save multiple quote scenarios
  - Side-by-side comparison
  - Highlight cost differences
- **Export functionality**:
  - PDF reports
  - Excel spreadsheets
  - Email quotes to clients

#### Components Integrated:

- Tariff calculation
- Customs duties
- Freight costs
- Insurance premiums
- Risk assessment
- Route optimization suggestions

---

### 12. Administrative Features

**Base Path:** `/api/admin/*`  
**Status:** ✅ Partially Implemented  
**Access:** ADMIN role required

#### Admin Dashboard Features:

**12.1 Data Seeding**

- Bulk import HTS codes
- Load tariff measures from CSV/Parquet files
- Update country data
- Seed exchange rates

**12.2 Newsroom Management**

- Manual news processing trigger
- Article moderation
- Announcement creation/management
- Email notification testing

**12.3 Tariff Data Management**

- CRUD operations on HTS codes
- Tariff measure versioning
- Agreement management
- Rate type configuration

**12.4 User Management** (Planned)

- View all users
- Role assignment
- Usage analytics
- Account suspension

---

### 13. Developer & Testing Tools

#### 13.1 Swagger/OpenAPI Documentation

**URL:** `http://localhost:8080/swagger-ui.html`  
**Status:** ✅ Implemented

- Interactive API documentation
- Try-it-now functionality
- Request/response examples
- Schema definitions

#### 13.2 Health Check Endpoints

- `GET /api/test/health` - Application health status
- `GET /api/test/db-connection` - Database connectivity check
- `GET /api/test/news/perplexity` - External API connection test

#### 13.3 HTS Code Data Explorer

- `GET /api/tariffs/hts-codes/explore` - Browse HTS database
- Search and filter capabilities
- Data validation tools

---

## API Endpoints Reference

### Summary Table

| Feature            | Base Path                         | Endpoints | Auth Required | Status |
| ------------------ | --------------------------------- | --------- | ------------- | ------ |
| Authentication     | `/api/auth`                       | 5         | Mixed         | ✅     |
| Tariff Calculation | `/api/v1/tariffs`                 | 3         | Yes           | ✅     |
| HTS Management     | `/api/v1/tariffs/hts-codes`       | 10        | Admin         | ✅     |
| Tariff Measures    | `/api/v1/tariffs/tariff-measures` | 10        | Admin         | ✅     |
| Customs            | `/api/v1/customs`                 | 1         | Yes           | ✅     |
| Freight            | `/api/v1/freight`                 | 1         | Yes           | ✅     |
| Insurance          | `/api/v1/insurance`               | 1         | Yes           | ✅     |
| Risk Assessment    | `/api/v1/risk`                    | 1         | Yes           | ✅     |
| Route Discovery    | `/api/v1/discovery`               | 1         | Yes           | ✅     |
| Countries          | `/api/v1/countries`               | 3         | No            | ✅     |
| Currency           | `/api/v1/currency`                | 3         | Mixed         | ✅     |
| News (Public)      | `/api/news`                       | 4         | No            | ✅     |
| News (Admin)       | `/api/admin/newsroom`             | 2         | Admin         | ✅     |
| Testing            | `/api/test`                       | 3+        | No            | ✅     |

**Total Endpoints:** 48+

---

## User Roles & Permissions

### Public (Unauthenticated)

- View news articles
- Access country data
- View API documentation
- Health checks

### User (Authenticated)

- All public access
- Create tariff calculations
- Save calculation scenarios
- Export reports
- Receive personalized news alerts (planned)
- Comment on news articles (planned)

### Admin (Authenticated + Admin Role)

- All user access
- Manage HTS codes
- Manage tariff measures
- Create trade agreements
- Trigger news processing
- Create announcements
- Moderate comments (planned)
- View user analytics (planned)
- Data seeding operations

---

## Planned Features (Roadmap)

### Phase 1: Enhanced Intelligence (Q1 2026)

#### 1.1 Interactive Landed-Cost Narrative ⏳

- **What**: Line-by-line explanation of every cost component
- **Why**: Build trust, audit-ready documentation, reduce clarification emails
- **Output**:
  - Expandable cost panels with plain-English explanations
  - Source citations for each charge
  - Waterfall chart visualization
  - Before/after comparison view

#### 1.2 Scenario-Based Duty Optimization ⏳

- **What**: AI-powered "what-if" analysis for cost reduction
- **Why**: Find legal ways to reduce landed costs
- **Methods**:
  - **Substantial Transformation**: Manufacturing in FTA countries
  - **Tariff Engineering**: Product modification to change HTS classification
  - **Foreign Trade Zones**: Defer or eliminate duties
- **Output**: Top-N optimization scenarios with savings, compliance notes, timeline impact

#### 1.3 Risk & Insurance Advisor ⏳

- **What**: Proactive risk assessment with insurance recommendations
- **Why**: Reduce loss exposure, increase insurance attachment rates
- **Features**:
  - Real-time risk gauge (0-100)
  - Top risk factors identification
  - Recommended coverage type and premium
  - Mitigation checklist (packaging, routing, documentation)

### Phase 2: Compliance & Alerts (Q2 2026)

#### 2.1 Regulatory Change Radar ⏳

- **What**: Proactive alerts for tariff/rule changes
- **Data Sources**: USTR, EU TARIC, WTO, national customs agencies
- **Features**:
  - User watchlists (HTS codes, country pairs)
  - Email/in-app notifications
  - Impact analysis (cost, timeline)
  - Recommended actions (re-quote, defer shipment)

#### 2.2 Quota & Safeguard Watchlist ⏳

- **What**: Track import quotas and safeguard measures
- **Why**: Avoid unexpected penalty duties
- **Features**:
  - Real-time quota utilization tracking
  - Status badges (Green/Amber/Red)
  - Alternate route suggestions when quota exhausted
  - Historical trend charts

#### 2.3 Document Readiness Checklist ⏳

- **What**: Auto-generated compliance document checklists
- **Why**: Faster customs clearance, reduce shipment holds
- **Features**:
  - HTS + destination → required documents
  - Interactive checklist with progress tracking
  - Document templates and upload
  - Exportable PDF/email for logistics partners

### Phase 3: Social & Collaboration (Q3 2026)

#### 3.1 Newsroom Enhancements ⏳

- Comment system (threaded discussions)
- Like/dislike functionality
- Share to social media
- Email article digests
- Personalized news feed based on user's trade lanes

#### 3.2 Announcement System ⏳

- Admin-created platform announcements
- Priority levels (Low, Medium, High, Urgent)
- Expiration dates
- Targeted announcements (by user segment)
- In-app notification center

#### 3.3 User Collaboration (Planned)

- Share quotes with team members
- Collaborative scenario planning
- Quote approval workflows
- Audit trails for compliance

---

## Technical Architecture

### Backend Stack

- **Framework**: Spring Boot 3.x
- **Language**: Java 21
- **Database**: PostgreSQL (AWS RDS)
- **ORM**: JPA/Hibernate
- **Security**: Spring Security + JWT
- **API Documentation**: Swagger/OpenAPI
- **External APIs**:
  - Perplexity Sonar (news aggregation)
  - WITS API (trade data)
- **Build Tool**: Maven

### Frontend Stack

- **Framework**: Next.js 14+ (React)
- **Language**: TypeScript
- **Styling**: Tailwind CSS
- **Authentication**: Clerk
- **State Management**: React Hooks
- **HTTP Client**: Axios with custom authorized API wrapper
- **Charts**: Custom charting components

### Database Schema Highlights

**Core Tables:**

- `users` - User accounts and authentication
- `countries` - Country master data with coordinates
- `hts_codes` - Harmonized Tariff Schedule codes (temporal)
- `tariff_measures` - Tariff rates and rules (temporal)
- `agreements` - Bilateral/multilateral trade agreements
- `exchange_rates` - Currency conversion rates (time-series)
- `news_articles` - Trade news and intelligence
- `news_comments` - Article discussion threads (planned)
- `news_likes` - User engagement tracking (planned)
- `announcements` - Platform announcements (planned)

**Key Features:**

- **Temporal tables**: Track historical changes in tariffs and HTS codes
- **Foreign key constraints**: Maintain referential integrity
- **Indexes**: Optimized for fast queries (country pairs, date ranges)
- **JSON fields**: Store flexible metadata (tags, citations, risk factors)

### Security Architecture

- **Authentication**: Clerk (frontend) → JWT verification (backend)
- **Authorization**: Role-based (USER, ADMIN)
- **Data Isolation**: Users only access their own calculations/scenarios
- **API Security**: CORS configuration, rate limiting (planned)
- **Password Storage**: BCrypt hashing
- **SQL Injection Prevention**: Parameterized queries via JPA

### Performance Optimizations

- **Lazy loading**: Geographic coordinates only loaded when needed
- **Pagination**: All list endpoints support paging
- **Caching**: Planned for frequently accessed data (countries, exchange rates)
- **Database indexing**: Query optimization for common access patterns
- **Connection pooling**: HikariCP for efficient database connections

---

## Integration Points

### External APIs

#### 1. Perplexity Sonar API

- **Purpose**: Trade news aggregation and AI analysis
- **Frequency**: Every 4 hours (6 requests/day)
- **Cost**: $0.005/request (~$0.90/month)
- **Model**: Sonar (optimized for factual queries)
- **Response Format**: JSON with structured news articles

#### 2. WITS API (World Integrated Trade Solution)

- **Purpose**: Official tariff data
- **Data**: HTS codes, tariff rates, trade statistics
- **Update Frequency**: As needed (manual/scheduled)

#### 3. AWS Services

- **RDS PostgreSQL**: Primary database
- **SES (planned)**: Email notifications for news alerts
- **S3 (planned)**: Document storage for user uploads

### Frontend-Backend Communication

- **API Base URL**: Configurable via environment variables
- **Request Format**: JSON
- **Response Format**: JSON with standardized error handling
- **Authentication**: Bearer token in `Authorization` header
- **CORS**: Configured for `localhost:3000` (dev) and production domain

---

## Data Seeding & ETL

**Location:** `/etl` folder

### ETL Pipeline Features:

- **Kaggle data extraction**: World Bank trade data
- **Parquet file processing**: High-performance data loading
- **Database seeding**: Bulk insert of HTS codes, tariff measures
- **Data transformation**: Clean, normalize, validate before loading
- **Scripts**:
  - `seed_database.py` - Main seeding orchestrator
  - `test_tariff_calculations.py` - Verify calculation accuracy
  - `check_db.py` - Database health and data integrity checks
  - `drop_country.py` - Remove specific country data

### Data Sources:

- World Bank WITS database
- UN Comtrade
- Country-specific customs authorities
- Manual curation for latest updates

---

## Getting Started

### For Users:

1. Visit the website
2. Sign up for an account (via Clerk)
3. Navigate to `/calculator`
4. Enter shipment details
5. Get instant landed cost breakdown
6. Explore optimization scenarios
7. Export quotes for your records

### For Developers:

1. Clone repository
2. Set up PostgreSQL database (AWS RDS or local)
3. Configure `.env` file with database credentials and API keys
4. Backend: Run `mvn spring-boot:run`
5. Frontend: Run `npm run dev`
6. Access Swagger UI at `http://localhost:8080/swagger-ui.html`
7. Start building!

---

## Support & Documentation

- **Backend Setup**: `docs/backend/getting-started/setup-guide.md`
- **Database Setup**: `docs/backend/getting-started/database-setup.md`
- **Feature Development**: `docs/backend/guides/feature-development.md`
- **API Reference**: `docs/backend/reference/api-guide.md`
- **Frontend README**: `frontend/README.md`

---

## Conclusion

TariffEase is a comprehensive, production-ready platform for international trade cost calculation and intelligence. With 48+ API endpoints, multi-factor cost integration, AI-powered optimization, and real-time trade news, it provides everything businesses need to make informed import/export decisions.

The platform continues to evolve with planned features for enhanced compliance, risk management, and collaborative workflows, positioning it as the go-to solution for trade finance and logistics professionals.

---

**Version:** 1.0  
**Last Updated:** November 2, 2025  
**Maintained by:** SinSinAlliance Team

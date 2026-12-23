# CreatorRise — Milestone 1.6: AI-Powered Trend Intelligence
## Technical Architecture & Feature Specification

### 1. Overview & Objective
Milestone 1.6 introduces the **AI-Powered Trend Intelligence** module in CreatorRise.
The objective is to empower creators across all 32 niches to discover verified content patterns, emerging topic momentum, and audience interest signals without falling prey to vanity hype or fabricated virality.

The system is built on **100% Java 11 and Native Android XML**, strictly adhering to multi-tenant fail-closed authorization, authentic data verification, transparent relevance scoring, and seamless two-way workflow integrations with **AI Content Studio (Milestone 1.4)** and **Personal AI Creator Coach (Milestone 1.5)**.

---

### 2. Architecture & Data Model (Room Database Version 12)

#### 2.1 TrendEntity (`trends` table)
Total of 20 columns with indices on `niche`, `platform`, `freshness_status`, and `region`:
- `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
- `topic` (TEXT NOT NULL) — Core trend keyword / subject
- `platform` (TEXT) — Primary distribution platform (`YouTube`, `Instagram`, `Facebook`, `TikTok`, `All Platforms`)
- `niche` (TEXT) — Matching domain among all 32 creator domains
- `why_trending` (TEXT) — Concise explanation of underlying audience interest driver
- `example_hook` (TEXT) — Proven 3-second opening hook pattern
- `suggested_title` (TEXT) — High-CTR, high-clarity title framework
- `recommended_format` (TEXT) — Ideal structure (`Long-form (8-12m)`, `Shorts / Reels (<60s)`, `Carousel`, `Community Post`)
- `freshness_indicator` (TEXT) — Semantic display tag (`FRESH THIS WEEK`, `RISING MOMENTUM`, `ACTIVE`, `COOLING`)
- `source_and_date` (TEXT) — Transparent source attribution and date
- `description` (TEXT DEFAULT '') — Detailed breakdown of topic mechanics
- `category` (TEXT DEFAULT '') — Domain category taxonomy
- `region` (TEXT DEFAULT 'GLOBAL') — Regional boundary (`IN`, `US`, `GLOBAL`)
- `source_name` (TEXT DEFAULT '') — Source name (e.g., Curated Development Sample, GitHub Trending, PubMed)
- `source_url` (TEXT DEFAULT '') — Direct verified source link (empty for unverified developmental sample content)
- `first_observed_timestamp` (INTEGER NOT NULL DEFAULT 0) — UNIX epoch timestamp of initial observation (0 for sample data)
- `last_updated_timestamp` (INTEGER NOT NULL DEFAULT 0) — UNIX epoch timestamp of most recent signal confirmation (0 for sample data)
- `freshness_status` (TEXT DEFAULT 'UNKNOWN') — Dynamic status (`EMERGING`, `RISING`, `ACTIVE`, `COOLING`, `HISTORICAL`, `UNKNOWN`, `INVALID_TIMESTAMP`)
- `evidence_summary` (TEXT DEFAULT '') — Grounded factual summary of verification signals or developmental sample notice
- `data_origin` (TEXT DEFAULT 'CURATED_SAMPLE') — Data provenance (`CURATED_SAMPLE`, `LIVE_API`, `AI_SUGGESTION`)
- `verification_status` (TEXT DEFAULT 'UNVERIFIED') — Reliability state (`VERIFIED`, `UNVERIFIED`)

#### 2.2 SavedTrendEntity (`saved_trends` table)
Dedicated multi-tenant bookmark store enforcing tenant isolation and cascading deletions:
- `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
- `user_id` (INTEGER NOT NULL) — Scoped authenticated user ID
- `trend_id` (INTEGER NOT NULL) — Foreign key referencing `trends.id` (ON DELETE CASCADE)
- `saved_at` (INTEGER NOT NULL) — UNIX epoch timestamp
- Indices: `user_id`, `trend_id`, and `UNIQUE(user_id, trend_id)`.

---

### 3. Dynamic Freshness Calculation Engine

Trend freshness is dynamically derived from actual verified observation timestamps rather than arbitrary labels:
$$\Delta t = t_{\text{current}} - t_{\text{last\_updated}}$$

| Age Range ($\Delta t$) | Status Classification | UI Presentation | Behavioral Rules |
|---|---|---|---|
| $< 3$ days | `EMERGING` | Purple Badge • "Emerging (< 3d)" | Breaking patterns; high first-mover advantage; test with agile short-form |
| $3 - 7$ days | `RISING` | Emerald Green • "Rising (3-7d)" | Accelerated momentum; strong audience search volume; ideal for long-form deep dive |
| $7 - 14$ days | `ACTIVE` | Blue Badge • "Active (1-2w)" | Established interest; high competition; requires unique angle or contrarian perspective |
| $14 - 30$ days | `COOLING` | Amber Badge • "Cooling (2-4w)" | Saturation peak passed; recommended for evergreen repurposing only |
| $> 30$ days | `HISTORICAL` | Slate Gray • "Historical Archive" | Evergreen foundational reference; never promoted as breaking hype |

---

### 4. Transparent Personalized Relevance Scoring Engine

Instead of black-box opaque sorting, the relevance engine scores trends against the creator's calibrated **Creator DNA** on a transparent 0–100 scale:

$$\text{Score} = \text{Base} + S_{\text{primary}} + S_{\text{secondary}} + S_{\text{platform}} + S_{\text{format}} + S_{\text{freshness}}$$

- **Primary Niche Match ($S_{\text{primary}}$):** $+40$ points if `trend.niche` matches `dna.primaryDomain`.
- **Secondary Niche Match ($S_{\text{secondary}}$):** $+20$ points if `trend.niche` matches any domain in `dna.secondaryDomains`.
- **Platform Match ($S_{\text{platform}}$):** $+20$ points if `trend.platform` matches `dna.selectedPlatforms` (or $+15$ if either is "All Platforms").
- **Content Format Match ($S_{\text{format}}$):** $+10$ points if `trend.recommendedFormat` matches creator's preferred formats (including semantic short/long format alignment).
- **Freshness Bonus ($S_{\text{freshness}}$):** $+10$ points if status is `EMERGING`, `RISING`, or `ACTIVE`.
- **Neutral Baseline:** 50 points if Creator DNA has not yet been completed.
- **Score Bounds:** Clamped between $[10, 100]$.

Each trend detail view displays both the numeric score and a human-readable **Relevance Rationale** explaining exactly why the trend was recommended.

---

### 5. Multi-Tenant Fail-Closed Security

All user-specific bookmark operations (`saveTrend`, `unsaveTrend`, `isTrendSaved`, `getSavedTrends`, `getSavedTrendIds`) enforce the fail-closed authorization pattern established across Milestones 1.4 and 1.5:
1. `resolveAuthenticatedUserId(requestedUserId)` inspects `sessionManager.getUserId()`.
2. If `sessionManager == null` or `authUserId <= 0`, operation immediately aborts and returns an unauthorized error.
3. If caller supplies a spoofed `requestedUserId` that does not match `authUserId`, operation fails closed with `-1L`.
4. Database queries filter by `user_id = :authUserId`. No user can observe, modify, or delete another user's saved trends.

---

### 6. Grounded AI Opportunity Generation

The AI analysis layer generates 5 actionable content opportunities grounded in the trend's verified evidence:
1. **Trend Analysis Response (`TrendAnalysisResponse`)**:
   - `whyAttractingAttention` — Psychological and algorithmic interest driver
   - `creatorNiches` — Applicable creator domains
   - `suitableFormats` — Matching production formats
   - `potentialRisks` — Niche traps, oversaturation risks, and policy caveats
   - `originalAngleGuidance` — How to avoid copycat commoditization
   - Exactly 5 **ContentOpportunityDto** items, each providing:
     - `title` — Distinct conceptual framing
     - `openingHook` — Hook structure
     - `suggestedFormat` — Format assignment
     - `targetAudience` — Specific viewer demographic
     - `practicalExecution` — Concrete production advice
2. **Offline Local Heuristic Transparency**:
   - If network or API is unavailable, the local grounded engine analyzes the trend and Creator DNA calibrations.
   - Transparent disclaimer prominently included:
     `"[Offline Trend Intelligence — AI analysis generated locally based on verified topic signals and Creator DNA calibration]"`.

---

### 7. Two-Way Workflow Integrations

1. **Trend to Content Studio (`createContentPlanFromTrend`)**:
   - Seamlessly converts any trend into a structured `ContentPlanEntity` in Content Studio.
   - Auto-populates title, platform, format, niche, opening hook, outline, and audit notes.
   - Notes record source attribution: `"Grounded in Trend Intelligence: [Topic] | Source: [SourceName]"`.
2. **Trend to Content Calendar (`scheduleTrendInCalendar`)**:
   - Creates a calendar entry with status `SCHEDULED` and user-chosen epoch execution date.
3. **Cross-Navigation to Studio & Coach**:
   - One-tap navigation from `TrendDetailActivity` to:
     - `ScriptWriterActivity` (prefilled topic)
     - `IdeaGeneratorActivity` (prefilled topic)
     - `MainActivity` (navigates directly to the AI Creator Coach tab for strategic discussion).

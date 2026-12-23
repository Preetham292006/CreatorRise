# CreatorRise — Trend Curation & Verification Guidelines
## Standards for Honest Trend Discovery and Creator Opportunity Research

### 1. Fundamental Philosophy: Zero Fabricated Hype
CreatorRise is built on the principle of creator empowerment through authentic, actionable intelligence.
Many creator tools invent inflated "search volume" estimates, fake virality scores, or pretend that recycled listicle topics are "breaking virality."

**CreatorRise strictly prohibits:**
1. Fabricating real-time search volume numbers (e.g. claiming "1.4M searches today" or "92/100 breakout index" without a direct verified API response).
2. Inventing synthetic observation dates or future timestamps.
3. Attributing generic portal URLs (e.g., copying Google Trends homepage) to unrelated regulatory or scientific documents.
4. Guaranteeing algorithmic virality, subscriber counts, or view surges.
5. Mixing unverified developmental sample content into verified queries (`getTrendingNow()`, `getRisingTrends()`).
6. Hiding data provenance: every record must state its origin (`CURATED_SAMPLE`, `LIVE_API`, `AI_SUGGESTION`) and verification status (`VERIFIED`, `UNVERIFIED`).

---

### 2. Strict Data Provenance Tiers

CreatorRise enforces three clearly defined tiers of trend provenance:

| Data Origin | Verification Status | Allowed Timestamps | Freshness Status | UI Display Tier |
|---|---|---|---|---|
| **`CURATED_SAMPLE`** | `UNVERIFIED` | `0L` (Not verified) | `UNKNOWN` | Displayed exclusively under the dedicated **"Sample Data"** tab. Card badge reads `"SAMPLE DATA"`. Timestamp reads `"Freshness not verified (Sample)"`. Source reads `"Curated Development Sample"`. |
| **`LIVE_API`** | `VERIFIED` | Positive past epoch $\le \text{now}$ | Dynamic (`EMERGING`, `RISING`, `ACTIVE`, `COOLING`, `HISTORICAL`) | Displayed in **"Trending Now"**, **"Rising"**, **"Recommended"**, and **"Recently Updated"**. Sourced from verified remote API endpoints. |
| **`AI_SUGGESTION`** | `UNVERIFIED` | Positive epoch | `UNKNOWN` | Clearly disclosed as AI-assisted topic suggestions. Requires creator validation prior to production. |

---

### 3. Freshness Assessment Protocol

Every trend record evaluates freshness using two explicit UNIX epoch timestamps:
1. `first_observed_timestamp`: The exact epoch time when the pattern signal was first verified.
2. `last_updated_timestamp`: The most recent epoch time when the signal was re-validated against active engagement.

**Timestamp Validation Rules:**
- If `first_observed_timestamp > now || last_updated_timestamp > now`: Rejected as `INVALID_TIMESTAMP` (ingestion fails closed with `-1L`).
- If `last_updated_timestamp <= 0` or record is `CURATED_SAMPLE` or `UNVERIFIED`: Freshness evaluates to `UNKNOWN` ("Freshness not verified").
- For verified trends with valid past timestamps:
  - **`EMERGING` (< 3 days):** Breaking topic; recommended for creators with fast agile production workflows.
  - **`RISING` (3 to 7 days):** Expanding audience attention; optimal time for in-depth educational long-form videos.
  - **`ACTIVE` (7 to 14 days):** Mainstream topic; creators must lead with a contrarian perspective, personal story, or niche angle.
  - **`COOLING` (14 to 30 days):** Declining momentum; avoid high-effort production; suitable for quick community posts or evergreen summaries.
  - **`HISTORICAL` ($\ge$ 30 days):** Foundational topic; archive status; clearly labelled so creators understand it is not current breaking news.

---

### 4. Source URL & Attribution Integrity

- **Verified Sources Only:** Retain external URLs (`sourceUrl`) only when pointing to verifiable, relevant documentation.
- **Leave Unverified URLs Empty:** If a source cannot be directly verified, leave `sourceUrl = ""` empty. In the UI, the "Open External Source" button automatically hides when `sourceUrl` is empty.
- **Never Synthesize Addresses:** Never copy generic search engine homepages as proxies for regulatory or clinical sources.
- **Trusted Backend Verification Responsibilities:** Client-side URL format checking (e.g., verifying `https://`) does not constitute proof of truthfulness. Authenticity auditing, origin domain reputation scoring, cryptographic signature verification of telemetry feeds, and rate-limit mitigation are the core responsibilities of the trusted CreatorRise backend prior to emitting records with `VERIFIED` status.

---

### 5. Constructor Safeguards & Sample Immutability

To prevent regressions, the `TrendEntity` data layer enforces strict constructor safeguards:
1. **Zero-arg & Sample Constructors:** All constructors used for development samples default to `dataOrigin = "CURATED_SAMPLE"`, `verificationStatus = "UNVERIFIED"`, `sourceUrl = ""`, `firstObservedTimestamp = 0L`, `lastUpdatedTimestamp = 0L`, and `freshnessStatus = "UNKNOWN"`.
2. **Defensive Invariant:** The 20-parameter constructor explicitly enforces that if `dataOrigin == "CURATED_SAMPLE"`, the record is automatically clamped to `UNVERIFIED`, `UNKNOWN` freshness, `0L` timestamps, and an empty `sourceUrl`, regardless of caller arguments.
3. **No Synthetic Timestamps:** Sample records must never be generated with `System.currentTimeMillis()` or relative historical timestamps.

---

### 6. Ethical AI Content Guidance: Originality over Imitation

When generating content opportunities from trends:
1. **Never advise creators to copy existing viral videos word-for-word.**
2. **Transparent Heuristic Disclaimers:** When analyzing developmental sample data, prominently display:
   `"[Sample Data Heuristic Analysis — Development Example. Generated locally based on sample topic concepts and Creator DNA calibration. Not live public data.]"`
3. **Honest Audience Relevance:** For sample trends, label audience relevance as `"[Heuristic Hypothesis] Audience relevance is estimated based on domain topic modeling rather than live search volume telemetry."`
4. **Originality Guidance:** Encourage creators to differentiate with regional context, personal experiments, and authentic friction points.

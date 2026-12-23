# CREATORRISE — REST API SPECIFICATION

Base URL: `http://<host>:8000/api/v1/`

All endpoints accept and return JSON. Endpoints marked with `[Auth]` require:
`Authorization: Bearer <access_token>`

---

## 1. AUTHENTICATION (`/api/v1/auth/`)
- `POST /register/`: Register a new user (`email`, `full_name`, `password`, `role`). Returns user profile + JWT pair.
- `POST /login/`: Authenticate user (`email`, `password`). Returns JWT access and refresh tokens.
- `POST /token/refresh/`: Refresh JWT access token (`refresh`).
- `GET /me/` `[Auth]`: Retrieve current authenticated user profile.
- `PUT /profile/` `[Auth]`: Update user profile details (`avatar_url`, `bio`, `primary_niche`).

---

## 2. CREATOR DNA & ARCHETYPES (`/api/v1/dna/`)
- `GET /assessment-questions/`: Returns the 32 Creator DNA assessment questions across 8 dimensions.
- `POST /submit-assessment/` `[Auth]`: Submit answers to compute Creator Archetype, confidence, and primary/secondary style strengths.
- `GET /my-dna/` `[Auth]`: Retrieve current user's calculated DNA profile and archetype breakdown.

---

## 3. CREATOR ACADEMY (`/api/v1/academy/`)
- `GET /courses/`: List all 8 courses with category, duration, and lesson counts.
- `GET /courses/<slug_or_id>/`: Detailed course curriculum including all lessons and quiz modules.
- `GET /lessons/<id>/`: Full lesson content, key takeaways, and action items.
- `POST /lessons/<id>/complete/` `[Auth]`: Mark a lesson as completed; returns updated course progress.
- `POST /quizzes/<id>/submit/` `[Auth]`: Submit quiz answers; returns score and pass/fail certificate eligibility.

---

## 4. AI CONTENT STUDIO (`/api/v1/studio/`)
- `POST /generate-ideas/` `[Auth]`: Generate viral, searchable, and community content ideas grounded in niche and format.
- `POST /generate-script/` `[Auth]`: Generate full structured 3-act video scripts (Hook, Retain, Payoff/CTA).
- `POST /generate-hooks/` `[Auth]`: Generate high-retention opening hooks with psychologically tested curiosity triggers.
- `POST /generate-titles/` `[Auth]`: Generate clickable titles with predicted curiosity and CTR ratings.
- `GET /items/` `[Auth]`: List user's saved studio creations.
- `POST /items/` `[Auth]`: Save a generated or custom idea/script to local vault.
- `DELETE /items/<id>/` `[Auth]`: Remove an item from the studio vault.

---

## 5. AI CREATOR COACH (`/api/v1/ai/coach/`)
- `POST /chat/` `[Auth]`: Multi-turn conversational AI coach grounded in Creator DNA and Course 4 content. Supports offline heuristic mode.
- `POST /action-plans/` `[Auth]`: Generate a customized 7-day or 30-day growth action plan.
- `POST /channel-audit/` `[Auth]`: Run an automated channel health diagnosis on views, CTR, retention, and consistency.

---

## 6. TREND INTELLIGENCE (`/api/v1/trends/`)
- `GET /` `[Auth]`: Retrieve curated discovery trends with provenance metadata (`source_name`, `first_observed_timestamp`, `verification_status`).
- `POST /analyze/` `[Auth]`: AI-driven relevance scoring formula:
  $$\text{Relevance} = 0.40 \cdot \text{NicheMatch} + 0.25 \cdot \text{GrowthRate} + 0.20 \cdot \text{AudienceFit} + 0.15 \cdot \text{Freshness}$$

---

## 7. CREATOR ANALYTICS (`/api/v1/analytics/`)
- `GET /records/` `[Auth]`: List user's historical performance logs.
- `POST /records/` `[Auth]`: Add a new video performance entry (`views`, `impressions`, `ctr_percent`, `retention_percent`, `shares`).
- `GET /overview/` `[Auth]`: Aggregate statistics, overall growth trend, and AI health diagnosis.

---

## 8. MENTORS MARKETPLACE (`/api/v1/mentors/`)
- `GET /` `[Auth]`: Browse verified creator mentors with niches, hourly rates, and bios.
- `GET /<id>/packages/` `[Auth]`: Available booking packages (1-on-1 strategy, channel audit, script review).
- `POST /bookings/` `[Auth]`: Create a booking request with preferred session date.

---

## 9. EQUIPMENT ADVISOR (`/api/v1/equipment/`)
- `GET /categories/`: List gear tiers (Budget, Intermediate, Pro) across Cameras, Microphones, Lighting.
- `POST /recommend/` `[Auth]`: Recommend equipment setup given user's budget, primary content format, and filming environment.

---

## 10. CREATOR ROADMAP (`/api/v1/roadmap/`)
- `GET /stages/` `[Auth]`: Creator milestone journey (Zero to 1K, 1K to 10K, 10K to 100K).
- `POST /tasks/<id>/toggle/` `[Auth]`: Check off a completed milestone task.

---

## 11. CREATOR COMMUNITY (`/api/v1/community/`)
- `GET /posts/` `[Auth]`: Community feed with pagination.
- `POST /posts/` `[Auth]`: Create a discussion post or collaboration pitch.
- `POST /posts/<id>/like/` `[Auth]`: Like or unlike a community post.
- `POST /posts/<id>/comments/` `[Auth]`: Add a comment to a discussion thread.

---

## 12. NOTIFICATIONS (`/api/v1/notifications/`)
- `GET /` `[Auth]`: Retrieve creator activity alerts and milestone achievements.
- `POST /<id>/read/` `[Auth]`: Mark notification as read.

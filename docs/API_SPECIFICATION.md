# CreatorRise REST API Specification (v1.0)
**Base URL:** `https://api.creatorrise.com/api/v1`  
**Protocol:** HTTPS / TLS 1.3  
**Content-Type:** `application/json`  
**Authentication Scheme:** `Authorization: Bearer <JWT_ACCESS_TOKEN>`

---

## 1. Global Standards & Conventions

### 1.1 Standard Response Envelopes
- **Success Response (2xx):**
  ```json
  {
    "status": "success",
    "data": { ... },
    "meta": { "timestamp": "2026-11-05T20:15:00Z" }
  }
  ```
- **Error Response (4xx / 5xx):**
  ```json
  {
    "status": "error",
    "code": "VALIDATION_ERROR",
    "message": "Human-readable explanation of error.",
    "errors": [
      { "field": "email", "message": "Enter a valid email address." }
    ],
    "meta": { "timestamp": "2026-11-05T20:15:00Z", "trace_id": "req-98f24b-32" }
  }
  ```

### 1.2 Standard Pagination (Limit / Offset)
- Query parameters: `?limit=20&offset=0`
- Response format:
  ```json
  {
    "count": 142,
    "next": "https://api.creatorrise.com/api/v1/community/posts/?limit=20&offset=20",
    "previous": null,
    "results": [ ... ]
  }
  ```

---

## 2. Authentication & User Profiles

### 2.1 Register New Creator
- **Endpoint:** `POST /api/v1/auth/register/`
- **Purpose:** Registers a new account with email, password, full name, and role.
- **Authentication:** None.
- **Permissions:** Public.
- **Rate Limit:** 5 requests / min per IP.
- **Request Body:**
  ```json
  {
    "email": "creator@example.com",
    "password": "StrongPassword@123",
    "full_name": "Rohan Sharma",
    "role": "CREATOR",
    "consent_given": true,
    "consent_version": "v1.0"
  }
  ```
- **Validation Rules:**
  - `email`: Required, valid email format, max 255 chars, unique.
  - `password`: Min 8 chars, at least 1 uppercase, 1 lowercase, 1 digit, 1 special symbol.
  - `full_name`: Required, min 2 chars, max 150 chars.
  - `consent_given`: Must be `true` (DPDPA 2023 requirement).
- **Response (201 Created):**
  ```json
  {
    "status": "success",
    "data": {
      "user_id": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
      "email": "creator@example.com",
      "full_name": "Rohan Sharma",
      "role": "CREATOR",
      "tokens": {
        "access": "eyJhbGciOiJIUzI1NiIsIn...",
        "refresh": "eyJhbGciOiJIUzI1NiIsIn..."
      }
    }
  }
  ```
- **Errors:** `400 Bad Request` (Validation errors), `409 Conflict` (Email already registered).

### 2.2 Login User
- **Endpoint:** `POST /api/v1/auth/login/`
- **Purpose:** Authenticates user and returns JWT access and refresh token pair.
- **Authentication:** None.
- **Permissions:** Public.
- **Rate Limit:** 5 requests / min per IP.
- **Request Body:**
  ```json
  {
    "email": "creator@example.com",
    "password": "StrongPassword@123"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "user_id": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
      "full_name": "Rohan Sharma",
      "role": "CREATOR",
      "is_onboarding_completed": false,
      "tokens": {
        "access": "eyJhbGciOiJIUzI1NiIsIn...",
        "refresh": "eyJhbGciOiJIUzI1NiIsIn..."
      }
    }
  }
  ```
- **Errors:** `401 Unauthorized` (Invalid credentials), `429 Too Many Requests`.

---

## 3. Creator DNA System

### 3.1 Submit Initial Creator DNA Assessment
- **Endpoint:** `POST /api/v1/dna/assessment/`
- **Purpose:** Ingests the 5-step onboarding wizard data, computes initial Progress Score, and builds tailored roadmap.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Rate Limit:** 10 requests / min.
- **Request Body:**
  ```json
  {
    "experience_level": "BEGINNER_ZERO_EXPERIENCE",
    "camera_comfort": "ANXIOUS_NEEDS_PRACTICE",
    "equipment_budget_inr": 5000,
    "available_daily_hours": 1.5,
    "available_weekly_hours": 10.0,
    "target_creation_frequency": "2_SHORTS_1_LONG_WEEKLY",
    "primary_goal": "BUILD_AUDIENCE_REACH_10K",
    "preferred_languages": ["Hindi", "English"],
    "content_formats": ["SHORT_FORM_REELS", "LONG_FORM_YOUTUBE"],
    "primary_domain_id": 1,
    "secondary_domain_ids": [10, 8],
    "target_platform_ids": [1, 2],
    "existing_equipment": [
      {
        "category": "CAMERA",
        "item_name": "Samsung Galaxy S22",
        "condition": "FUNCTIONAL",
        "is_primary": true
      },
      {
        "category": "AUDIO",
        "item_name": "Smartphone Internal Mic",
        "condition": "SUBPAR",
        "is_primary": true
      }
    ],
    "social_handles": [
      { "platform": "YouTube", "handle": "@rohancreates", "follower_count": 45 }
    ]
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "status": "success",
    "data": {
      "dna_id": "c10b58cc-4372-a567-0e02-b2c3d479f47a",
      "calculated_progress_score": 30,
      "recommended_starting_course": {
        "id": 1,
        "title": "Starting Your Creator Journey"
      },
      "immediate_gear_bottleneck": "AUDIO_UPGRADE_RECOMMENDED"
    }
  }
  ```

---

## 4. Creator Academy

### 4.1 Get All Domains
- **Endpoint:** `GET /api/v1/academy/domains/`
- **Purpose:** Fetches all active database-driven creator domains.
- **Authentication:** None or Bearer.
- **Permissions:** Public.
- **Rate Limit:** 60 requests / min.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": [
      {
        "id": 1,
        "title": "Technology & Gadgets",
        "slug": "technology-gadgets",
        "icon_name": "ic_domain_tech",
        "display_order": 1,
        "is_active": true
      },
      {
        "id": 27,
        "title": "News & Current Affairs Journalism",
        "slug": "news-journalism",
        "icon_name": "ic_domain_news",
        "display_order": 27,
        "is_active": true
      }
    ]
  }
  ```

### 4.2 Submit Lesson Quiz
- **Endpoint:** `POST /api/v1/academy/lessons/{id}/quiz-submit/`
- **Purpose:** Validates quiz answer, marks lesson completed, and updates Creator Progress Score.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Request Body:**
  ```json
  {
    "selected_option": 2
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "is_correct": true,
      "correct_option": 2,
      "explanation": "Pattern interrupts within the first 3 seconds reset cognitive attention.",
      "score_delta": 2,
      "new_progress_score": 32,
      "course_completed": false
    }
  }
  ```

---

## 5. AI Creator Coach

### 5.1 Send Prompt to AI Coach
- **Endpoint:** `POST /api/v1/coach/message/`
- **Purpose:** Dispatches user question through PII scrubber and RAG pgvector pipeline, returning grounded advice with structured UI action.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Rate Limit:** 20 requests / day (Free tier), 200 requests / day (Pro tier).
- **Request Body:**
  ```json
  {
    "conversation_id": "a567-0e02-b2c3d479f47a-c10b58cc",
    "message": "I get very nervous recording on camera and forget my lines. What should I do on my budget?"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "message_id": "e02b2c3d-479f-47ac-10b5-8cc4372a5670",
      "reply_markdown": "Based on your Creator DNA, camera anxiety is completely normal when starting! Since you have your Samsung Galaxy S22 and budget audio, don't try to memorize a 10-minute script.\n\n**Actionable Steps:**\n1. Use the **Sentence-by-Sentence Batching Method**: Record 1 sentence looking directly at the lens, pause, glance at your bullet point, and record the next sentence. Cut out pauses in editing.\n2. In *Course 4 (Content Creation)*, complete the exercise on 'Psychological Camera Ease'.",
      "action_type": "OPEN_COURSE",
      "action_payload": { "course_id": 4, "lesson_order": 2 },
      "tokens_consumed": 384,
      "remaining_daily_tokens": 14616
    }
  }
  ```

---

## 6. Content Studio & Performance Logs

### 6.1 Create Video Script Plan
- **Endpoint:** `POST /api/v1/studio/plans/`
- **Purpose:** Stores a structured video plan with hook, body, and CTA.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Request Body:**
  ```json
  {
    "title": "5 Free AI Tools for Freelancers in 2026",
    "niche": "Technology & Gadgets",
    "platform_id": 1,
    "hook": "Stop wasting 15 hours a week doing manual client billing.",
    "script_outline": "1. Hook (0-5s)\n2. Tool 1: AutoInvoicer\n3. Tool 2: ContractBot\n4. Mid-CTA\n5. Final Summary",
    "call_to_action": "Download the free cheat sheet linked in the first comment.",
    "thumbnail_concept": "Shocked face next to a red calendar crossed out with zero hours"
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "status": "success",
    "data": {
      "plan_id": "d479f47a-c10b-58cc-4372-a5670e02b2c3",
      "stage": "SCRIPTED",
      "is_checklist_passed": false
    }
  }
  ```

---

## 7. Verified Trends

### 7.1 Fetch Verified Trends
- **Endpoint:** `GET /api/v1/trends/`
- **Purpose:** Retrieves official public trending topics filtered by region and category.
- **Query Parameters:** `?category=Technology&region=IN&limit=10`
- **Authentication:** Bearer Token or None.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": [
      {
        "id": "b2c3d479-f47a-c10b-58cc-4372a5670e02",
        "platform": "YouTube",
        "topic": "AI Smartphone Assistant Comparisons",
        "hook_pattern": "I tested both assistants for 48 hours so you don't waste your money.",
        "why_it_works": "Comparative testing creates natural suspense and high viewer retention.",
        "suggested_angle": "Focus on real-world Indian accent recognition accuracy.",
        "viral_velocity_score": 88,
        "provenance": {
          "source_type": "OFFICIAL_API",
          "source_name": "YouTube Data API v3 (videos.list mostPopular)",
          "fetched_at": "2026-11-05T18:00:00Z",
          "region": "IN"
        }
      }
    ]
  }
  ```

---

## 8. Mentorship & Payments

### 8.1 Create 15-Minute Booking Hold
- **Endpoint:** `POST /api/v1/mentorship/holds/`
- **Purpose:** Acquires a PostgreSQL transactional row lock (`SELECT FOR UPDATE`) on a mentor's slot and issues a 15-minute hold.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Request Body:**
  ```json
  {
    "mentor_id": "8cc4372a-5670-e02b-2c3d-479f47ac10b5",
    "package_id": "372a5670-e02b-2c3d-479f-47ac10b58cc4",
    "scheduled_date": "2026-11-12",
    "time_slot": "10:00 AM - 11:00 AM"
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "status": "success",
    "data": {
      "hold_id": "2c3d479f-47ac-10b5-8cc4-372a5670e02b",
      "mentor_name": "Alex Rivera",
      "amount_inr": 3500.00,
      "currency": "INR",
      "expires_at": "2026-11-05T20:30:00Z",
      "gateway_order_id": "order_Nz83xKlq12a"
    }
  }
  ```
- **Errors:** `409 Conflict` (Slot already held or booked).

### 8.2 Payment Gateway Webhook
- **Endpoint:** `POST /api/v1/mentorship/payments/webhook/`
- **Purpose:** Secure webhook listener verifying Razorpay/Stripe digital signature, logging idempotency, and finalizing appointment.
- **Authentication:** Gateway HMAC Signature Header (`X-Razorpay-Signature` or `Stripe-Signature`).
- **Response (200 OK):**
  ```json
  { "status": "processed", "idempotency_key": "evt_1P83aK2eZvKYlo2C" }
  ```

---

## 9. Community & Moderation

### 9.1 Report Inappropriate Post / User
- **Endpoint:** `POST /api/v1/community/report/`
- **Purpose:** Flags offensive content or user for moderator review.
- **Authentication:** Bearer Token.
- **Request Body:**
  ```json
  {
    "target_type": "POST",
    "target_id": "47ac10b5-8cc4-372a-5670-e02b2c3d479f",
    "reason": "HARASSMENT_OR_HATE_SPEECH",
    "explanation": "User made personal threats in comments."
  }
  ```
- **Response (201 Created):**
  ```json
  { "status": "success", "message": "Report submitted and content hidden from your feed." }
  ```

---

## 10. Privacy, Data Export & Deletion (India DPDPA 2023 / GDPR)

### 10.1 Request Full Personal Data Export
- **Endpoint:** `POST /api/v1/users/export-data/`
- **Purpose:** Generates a secure machine-readable ZIP archive of all user DNA, scripts, quizzes, and chat messages.
- **Authentication:** Bearer Token + Password confirmation.
- **Response (202 Accepted):**
  ```json
  {
    "status": "success",
    "message": "Export initiated. You will receive an encrypted download link via email within 24 hours."
  }
  ```

---
*API Specification v1.0 Locked & Compliant.*

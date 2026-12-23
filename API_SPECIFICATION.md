# CreatorRise Comprehensive REST API Specification (v1.1)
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
    "meta": { "timestamp": "2026-11-05T20:30:00Z", "version": "v1" }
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
    "meta": { "timestamp": "2026-11-05T20:30:00Z", "trace_id": "req-98f24b-32" }
  }
  ```

### 1.2 Pagination Standard (Limit / Offset)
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

## 2. Authentication & Account Recovery

### 2.1 Register New Creator
- **Endpoint:** `POST /api/v1/auth/register/`
- **Purpose:** Registers a new creator account with email, password, full name, and role.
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
- **Errors:** `400 Bad Request` (Invalid input), `409 Conflict` (Email already registered).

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
      "tokens": {
        "access": "eyJhbGciOiJIUzI1NiIsIn...",
        "refresh": "eyJhbGciOiJIUzI1NiIsIn..."
      }
    }
  }
  ```
- **Errors:** `401 Unauthorized` (Invalid credentials), `429 Too Many Requests`.

### 2.3 Token Refresh
- **Endpoint:** `POST /api/v1/auth/token/refresh/`
- **Purpose:** Rotates refresh token and returns a new access token.
- **Authentication:** None.
- **Request Body:** `{ "refresh": "eyJhbGciOiJIUzI1NiIsIn..." }`
- **Response (200 OK):** `{ "status": "success", "data": { "access": "eyJhbGciOi...", "refresh": "eyJhbGciOi..." } }`

### 2.4 Request Password Reset
- **Endpoint:** `POST /api/v1/auth/password-reset/`
- **Purpose:** Sends a secure password reset token via email.
- **Authentication:** None.
- **Request Body:** `{ "email": "creator@example.com" }`
- **Response (200 OK):** `{ "status": "success", "message": "If the account exists, a reset link has been dispatched." }`

### 2.5 Confirm Password Reset
- **Endpoint:** `POST /api/v1/auth/password-reset/confirm/`
- **Purpose:** Resets password using one-time token.
- **Authentication:** None.
- **Request Body:** `{ "token": "xyz-token-abc", "new_password": "NewStrongPassword@123" }`
- **Response (200 OK):** `{ "status": "success", "message": "Password successfully reset. Please log in." }`

---

## 3. User Profile & Settings

### 3.1 Fetch Current User Profile
- **Endpoint:** `GET /api/v1/users/me/`
- **Purpose:** Retrieves user account details, role, and verification status.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "user_id": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
      "email": "creator@example.com",
      "full_name": "Rohan Sharma",
      "role": "CREATOR",
      "preferred_currency": "INR",
      "is_onboarding_completed": true,
      "created_at": "2026-11-01T10:00:00Z"
    }
  }
  ```

### 3.2 Update User Settings
- **Endpoint:** `PUT /api/v1/users/me/settings/`
- **Purpose:** Updates preferred notification channels, language, and display settings.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "preferred_currency": "INR", "preferred_language": "Hindi" }`
- **Response (200 OK):** `{ "status": "success", "data": { "updated": true } }`

---

## 4. Creator DNA System

### 4.1 Submit Initial Creator DNA Assessment
- **Endpoint:** `POST /api/v1/dna/assessment/`
- **Purpose:** Ingests onboarding wizard data, calculates initial Progress Score, and generates 90-day roadmap.
- **Authentication:** Bearer Token.
- **Permissions:** `IsAuthenticated`.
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
      { "category": "CAMERA", "item_name": "Samsung Galaxy S22", "condition": "FUNCTIONAL", "is_primary": true },
      { "category": "AUDIO", "item_name": "Internal Mic", "condition": "SUBPAR", "is_primary": true }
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
      "recommended_starting_course": { "id": 1, "title": "Starting Your Creator Journey" },
      "immediate_gear_bottleneck": "AUDIO_UPGRADE_RECOMMENDED"
    }
  }
  ```

### 4.2 Full Lifecycle Update of Creator DNA
- **Endpoint:** `PUT /api/v1/dna/update/`
- **Purpose:** Allows creators to update gear, budget, camera comfort, and goals post-onboarding.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "equipment_budget_inr": 15000, "camera_comfort": "SCRIPT_DEPENDENT" }`
- **Response (200 OK):** `{ "status": "success", "data": { "updated": true, "recalculated_progress_score": 34 } }`

---

## 5. Creator Academy & Curriculum

### 5.1 Fetch All Active Domains (Database-Driven)
- **Endpoint:** `GET /api/v1/academy/domains/`
- **Purpose:** Returns all active creator domains (including News, Sports, Lifestyle, Dance, Reaction).
- **Authentication:** None.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": [
      { "id": 1, "title": "Technology & Gadgets", "slug": "tech", "is_active": true },
      { "id": 27, "title": "News & Current Affairs Journalism", "slug": "news", "is_active": true }
    ]
  }
  ```

### 5.2 Fetch All 8 Core Courses
- **Endpoint:** `GET /api/v1/academy/courses/`
- **Purpose:** Lists the master 8 courses with enrollment status and user completion percentages.
- **Authentication:** Bearer Token.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": [
      { "id": 1, "title": "Starting Your Creator Journey", "completion_percentage": 100 },
      { "id": 4, "title": "Content Creation", "completion_percentage": 40 },
      { "id": 6, "title": "Analytics", "completion_percentage": 0 }
    ]
  }
  ```

### 5.3 Submit Quiz for Lesson
- **Endpoint:** `POST /api/v1/academy/lessons/{id}/quiz-submit/`
- **Purpose:** Grades quiz answer; updates progress and recalculates Creator Progress Score.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "selected_option": 2 }`
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "is_correct": true,
      "correct_option": 2,
      "explanation": "Pattern interrupts within the first 3 seconds reset cognitive attention.",
      "score_delta": 2,
      "new_progress_score": 32
    }
  }
  ```

### 5.4 Submit Lesson Practical Assignment
- **Endpoint:** `POST /api/v1/academy/lessons/{id}/assignment/`
- **Purpose:** Submits homework script or unlisted video link for peer/mentor review.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "submission_text": "Draft script for 60-second tech short...", "media_url": "https://youtu.be/test" }`
- **Response (201 Created):** `{ "status": "success", "message": "Assignment submitted." }`

### 5.5 Course Completion Certificate
- **Endpoint:** `GET /api/v1/academy/certificates/{course_id}/`
- **Purpose:** Generates a verifiable digital completion certificate for a completed course.
- **Authentication:** Bearer Token.
- **Response (200 OK):** `{ "status": "success", "data": { "certificate_url": "https://cdn.creatorrise.com/certs/c1-98a.pdf" } }`

---

## 6. AI Creator Coach

### 6.1 Send Prompt to AI Coach
- **Endpoint:** `POST /api/v1/coach/message/`
- **Purpose:** Dispatches user question through PII scrubber and pgvector RAG pipeline, returning grounded advice with structured client action.
- **Authentication:** Bearer Token.
- **Rate Limit:** 20 requests / day (Free tier), 200 requests / day (Pro tier).
- **Request Body:**
  ```json
  {
    "conversation_id": "a567-0e02-b2c3d479f47a",
    "message": "I get very nervous recording on camera and forget my lines. What should I do on my budget?"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "message_id": "e02b2c3d-479f-47ac-10b5-8cc4372a5670",
      "reply_markdown": "Based on your Creator DNA, camera anxiety is normal! Since you have your Samsung Galaxy S22 and budget audio, use the Sentence-by-Sentence Batching Method.",
      "action_type": "OPEN_COURSE",
      "action_payload": { "course_id": 4, "lesson_order": 2 },
      "tokens_consumed": 384,
      "remaining_daily_tokens": 14616
    }
  }
  ```

### 6.2 Submit Feedback on AI Recommendation
- **Endpoint:** `POST /api/v1/coach/recommendations/{id}/feedback/`
- **Purpose:** Logs creator rating (thumbs up/down) to evaluate RAG model precision.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "is_helpful": true, "user_notes": "The batching tip helped me record my first take." }`
- **Response (200 OK):** `{ "status": "success", "message": "Feedback recorded." }`

---

## 7. Content Studio & Content Calendar

### 7.1 Create Video Script Plan
- **Endpoint:** `POST /api/v1/studio/plans/`
- **Purpose:** Creates a video plan with hook, body, and CTA.
- **Authentication:** Bearer Token.
- **Request Body:**
  ```json
  {
    "title": "5 Free AI Tools for Freelancers in 2026",
    "niche": "Technology & Gadgets",
    "platform_id": 1,
    "hook": "Stop wasting 15 hours a week doing manual client billing.",
    "script_outline": "1. Hook (0-5s)\n2. Tool 1: AutoInvoicer\n3. Tool 2: ContractBot\n4. Mid-CTA\n5. Final Summary",
    "call_to_action": "Download the free cheat sheet linked in the first comment.",
    "scheduled_date": "2026-11-15T10:00:00Z"
  }
  ```
- **Response (201 Created):** `{ "status": "success", "data": { "plan_id": "d479f47a-c10b-58cc-4372-a5670e02b2c3" } }`

### 7.2 Validate 12-Point Pre-Flight Checklist
- **Endpoint:** `POST /api/v1/studio/plans/{id}/checklist/`
- **Purpose:** Submits checklist verification state; increments Progress Score if passed.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "checklist_items_passed": [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12] }`
- **Response (200 OK):** `{ "status": "success", "data": { "is_checklist_passed": true, "score_awarded": 1.5 } }`

### 7.3 Fetch Content Calendar
- **Endpoint:** `GET /api/v1/studio/calendar/`
- **Purpose:** Fetches scheduled, filmed, and published content mapped by calendar date.
- **Authentication:** Bearer Token.
- **Response (200 OK):** `{ "status": "success", "data": [ { "date": "2026-11-15", "plans": [ ... ] } ] }`

---

## 8. Verified Trends

### 8.1 Fetch Verified Trends
- **Endpoint:** `GET /api/v1/trends/`
- **Purpose:** Retrieves official public trending topics filtered by region and category.
- **Query Parameters:** `?category=Technology&region=IN&limit=10`
- **Authentication:** None or Bearer.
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

## 9. Analytics & Performance Doctor

### 9.1 Log Video Performance & Trigger AI Doctor
- **Endpoint:** `POST /api/v1/analytics/records/`
- **Purpose:** Logs metrics (views, watch time %, drop-off point) and generates diagnostic prescription.
- **Authentication:** Bearer Token.
- **Request Body:**
  ```json
  {
    "content_plan_id": "d479f47a-c10b-58cc-4372-a5670e02b2c3",
    "title": "5 Free AI Tools",
    "platform": "YouTube",
    "views": 420,
    "likes": 38,
    "comments": 12,
    "average_watch_percentage": 28.5,
    "dropoff_point": "HOOK_0_3S"
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "status": "success",
    "data": {
      "record_id": "98a12b3c-47ac-10b5-8cc4-372a5670e02b",
      "ai_doctor_diagnosis": "High 0-3 second drop-off (71% abandonment). You spent the first 4 seconds introducing your channel name rather than stating the stakes. Recommend applying the Course 4 Pattern Interrupt."
    }
  }
  ```

---

## 10. Mentorship & Concurrency-Safe Appointments

### 10.1 Create 15-Minute Booking Hold
- **Endpoint:** `POST /api/v1/mentorship/holds/`
- **Purpose:** Acquires a PostgreSQL transactional row lock (`SELECT FOR UPDATE`) on a mentor's slot and issues a 15-minute hold. Enforced via `idx_unique_active_mentor_slot`.
- **Authentication:** Bearer Token.
- **Request Body:**
  ```json
  {
    "mentor_id": "8cc4372a-5670-e02b-2c3d-479f47ac10b5",
    "package_id": "372a5670-e02b-2c3d-479f-47ac10b58cc4",
    "scheduled_date": "2026-11-12",
    "start_time": "10:00:00",
    "end_time": "11:00:00"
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
      "expires_at": "2026-11-05T20:45:00Z",
      "gateway_order_id": "order_Nz83xKlq12a"
    }
  }
  ```
- **Errors:** `409 Conflict` (Slot already held or booked).

### 10.2 Cancel Appointment per Refund Policy
- **Endpoint:** `POST /api/v1/mentorship/appointments/{id}/cancel/`
- **Purpose:** Cancels appointment and calculates refund amount based on cancellation window.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "reason": "Unavoidable emergency." }`
- **Response (200 OK):** `{ "status": "success", "data": { "status": "CANCELLED", "refund_percentage": 100, "refund_amount_inr": 3500.00 } }`

### 10.3 Mentor Submits Session Notes & Completes Consultation
- **Endpoint:** `POST /api/v1/mentorship/sessions/{id}/complete/`
- **Purpose:** Mentor logs notes and action items, unlocking payout release eligibility.
- **Authentication:** Bearer Token (Role: `VERIFIED_MENTOR`).
- **Request Body:** `{ "session_notes": "Reviewed audio setup; recommended Fifine K688.", "action_items": "1. Buy dynamic mic\n2. Re-record Hook" }`
- **Response (200 OK):** `{ "status": "success", "message": "Session completed. Progress score awarded to mentee." }`

---

## 11. Payments, Refunds & Disputes

### 11.1 Payment Webhook Listener
- **Endpoint:** `POST /api/v1/payments/webhooks/{gateway}/`
- **Purpose:** Validates digital signature (HMAC), checks duplicate event IDs (`idempotency_key`), and settles transaction.
- **Authentication:** Digital Signature Header.
- **Response (200 OK):** `{ "status": "processed", "idempotency_key": "evt_1P83aK2eZvKYlo2C" }`

### 11.2 Request Partial or Full Refund
- **Endpoint:** `POST /api/v1/payments/refunds/`
- **Purpose:** Admin or mentor initiates refund for an unfulfilled service.
- **Authentication:** Bearer Token (Role: `ADMIN` or `VERIFIED_MENTOR`).
- **Request Body:** `{ "transaction_id": "tx_839a", "amount_inr": 1750.00, "reason": "Mentor unavailable for session 2 of package" }`
- **Response (201 Created):** `{ "status": "success", "data": { "refund_id": "ref_98a", "status": "PROCESSED" } }`

---

## 12. Community & Moderation

### 12.1 Publish Community Post / Collab Call
- **Endpoint:** `POST /api/v1/community/posts/`
- **Purpose:** Publishes a discussion topic or co-creator request.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "channel_category": "YouTube", "title": "Looking for tech co-host in Mumbai", "content": "Planning a weekly tech breakdown podcast...", "tags": "#YouTube #Podcast #MumbaiCollab" }`
- **Response (201 Created):** `{ "status": "success", "data": { "post_id": "47ac10b5-8cc4-372a-5670-e02b2c3d479f" } }`

### 12.2 Report Post / User
- **Endpoint:** `POST /api/v1/community/report/`
- **Purpose:** Reports offensive content to moderation queue.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "target_type": "POST", "target_id": "47ac10b5-8cc4", "reason": "HARASSMENT" }`
- **Response (201 Created):** `{ "status": "success", "message": "Report logged." }`

### 12.3 Block User
- **Endpoint:** `POST /api/v1/community/block-user/`
- **Purpose:** Prevents blocked user from seeing profile or commenting on posts.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "blocked_user_id": "8cc4372a-5670" }`
- **Response (200 OK):** `{ "status": "success", "message": "User blocked." }`

---

## 13. Equipment Advisor & 90-Day Roadmap

### 13.1 Get DNA-Tailored Gear Recommendations
- **Endpoint:** `GET /api/v1/equipment/recommendations/`
- **Purpose:** Returns budget-tiered hardware recommendations matched to creator's budget (INR) and current bottlenecks.
- **Authentication:** Bearer Token.
- **Response (200 OK):**
  ```json
  {
    "status": "success",
    "data": {
      "budget_tier": "UNDER_5000_INR",
      "primary_bottleneck": "AUDIO",
      "recommended_gear": [
        { "name": "Boya BY-M1 Lavalier Mic", "category": "AUDIO", "price_inr": 899.00 }
      ]
    }
  }
  ```

### 13.2 Fetch 90-Day Roadmap Progression
- **Endpoint:** `GET /api/v1/roadmap/`
- **Purpose:** Returns 4-phase milestone progress based on Progress Score.
- **Authentication:** Bearer Token.
- **Response (200 OK):** `{ "status": "success", "data": { "overall_progress_percentage": 35, "active_phase": 2 } }`

---

## 14. Notifications & Device Registration

### 14.1 Register Device for Push Notifications
- **Endpoint:** `POST /api/v1/notifications/devices/register/`
- **Purpose:** Registers Android device FCM token for push notifications.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "fcm_token": "fcm_token_string_abc", "device_id": "android_hardware_id_xyz", "app_version": "1.0.0" }`
- **Response (200 OK):** `{ "status": "success", "message": "Device registered." }`

---

## 15. Privacy & Data Governance (India DPDPA 2023 / GDPR)

### 15.1 Record User Consent
- **Endpoint:** `POST /api/v1/privacy/consents/`
- **Purpose:** Logs explicit consent with IP, timestamp, and purpose checkboxes.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "consent_version": "v1.0", "analytics_consent": true, "ai_processing_consent": true }`
- **Response (201 Created):** `{ "status": "success", "message": "Consent logged." }`

### 15.2 Withdraw Consent
- **Endpoint:** `POST /api/v1/privacy/consents/withdraw/`
- **Purpose:** Revokes specific consent purposes; halts background syncing.
- **Authentication:** Bearer Token.
- **Request Body:** `{ "purpose": "ai_processing_consent" }`
- **Response (200 OK):** `{ "status": "success", "message": "Consent withdrawn." }`

### 15.3 Export Personal Data
- **Endpoint:** `POST /api/v1/privacy/export-data/`
- **Purpose:** Generates machine-readable data takeout archive.
- **Authentication:** Bearer Token + Password verification.
- **Response (202 Accepted):** `{ "status": "success", "message": "Archive scheduled." }`

### 15.4 Request Account Deletion
- **Endpoint:** `POST /api/v1/privacy/delete-account/`
- **Purpose:** Initiates 30-day soft-delete grace period followed by hard purge.
- **Authentication:** Bearer Token + Password verification.
- **Response (200 OK):** `{ "status": "success", "message": "Account scheduled for deletion in 30 days." }`

---

## 16. Administration & Moderation Operations

### 16.1 Administrative Domain CRUD
- **Endpoint:** `POST /api/v1/admin/domains/`
- **Purpose:** Adds a new creator domain without releasing an Android app update.
- **Authentication:** Bearer Token (Role: `ADMIN`).
- **Request Body:** `{ "title": "Robotics & Hardware Hacking", "slug": "robotics", "icon_name": "ic_domain_robotics" }`
- **Response (201 Created):** `{ "status": "success", "data": { "domain_id": 33 } }`

### 16.2 Review Moderation Queue
- **Endpoint:** `GET /api/v1/admin/moderation/queue/`
- **Purpose:** Lists flagged posts and user reports.
- **Authentication:** Bearer Token (Role: `COMMUNITY_MODERATOR` or `ADMIN`).
- **Response (200 OK):** `{ "status": "success", "data": [ ... ] }`

---
*API Specification v1.1 Complete & Locked for Implementation.*

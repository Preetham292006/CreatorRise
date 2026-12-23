# CreatorRise – Learn. Create. Level Up.

> **AI-Powered Creator Development, Education, Mentorship and Social Media Growth Platform.**

## 🚀 Live Interactive Demo (No Install Required)

**Live Demo (Browser Emulator):** [Try CreatorRise on Appetize](https://appetize.io/app/b_dhvsk2yvsra7ypbtuex3rc2egi)  
**Direct APK Download:** [v1.0.0 Release](https://github.com/Preetham292006/CreatorRise/releases/latest)

---

## 1. Project Overview & Identity

**CreatorRise** is a comprehensive native Android application designed to take aspiring and struggling content creators from zero experience to developing the skills, strategy, mindset, and consistency required to build a thriving digital identity.

### Core Philosophy:
$$\text{Learn} \longrightarrow \text{Plan} \longrightarrow \text{Create} \longrightarrow \text{Publish} \longrightarrow \text{Analyse} \longrightarrow \text{Improve} \longrightarrow \text{Grow} \longrightarrow \text{Monetize}$$

CreatorRise supports creators across **YouTube, Instagram Reels, Facebook, TikTok, Podcasts, and Livestreaming**, providing practical, evidence-based guidance rather than false promises of overnight virality.

---

## 2. Technical Stack & Strict Constraints

| Layer | Technology |
|---|---|
| **Language** | **100% Java 11** *(Strict Guardrail: Zero Kotlin / `.kt` files)* |
| **User Interface** | **100% XML Layouts & Material Design 3** *(Zero Jetpack Compose)* |
| **Local Persistence** | **Android Room Database 2.6.1** *(Version 7 with 15 Entities & 13 DAOs)* |
| **View Layer** | **Android ViewBinding** *(Type-safe layout binding throughout)* |
| **Async Execution** | **Java ThreadPool Executors & Background Executors** |
| **Backend REST API** | **Node.js, Express, PostgreSQL, JWT, bcrypt** (`/backend`) |
| **Design System** | Dark obsidian aesthetic (`#0A0D14`), surface cards (`#121620`), violet accent (`#7C3AED`), coral accent (`#FF5364`), emerald green (`#10B981`) |

---

## 3. Comprehensive Feature Architecture (8 Phases)

```mermaid
flowchart TD
    A[Splash & Onboarding] --> B[Auth & Creator DNA Assessment Wizard]
    B --> C[MainActivity 5-Tab Shell]
    
    C --> D[Tab 1: Home Dashboard]
    D --> D1[Progress Score 0-100]
    D --> D2[Creator DNA Snapshot]
    D --> D3[Equipment & Studio Advisor]
    D --> D4[90-Day Visual Roadmap]
    D --> D5[Analytics Doctor & Trends]
    
    C --> E[Tab 2: Creator Academy]
    E --> E1[26 Content Domains]
    E --> E2[8 Core Courses with Progress Tracking]
    E --> E3[Interactive Quizzes with Instant Scoring]
    
    C --> F[Tab 3: AI Content Studio]
    F --> F1[Idea Generator by Niche]
    F --> F2[Hook & Script Outline Writer]
    F --> F3[12-Point Quality Gate Checklist]
    
    C --> G[Tab 4: AI Creator Coach]
    G --> G1[DNA-Grounded RAG Conversational Engine]
    G --> G2[Actionable Course Recommendations]
    
    C --> H[Tab 5: Community & Collabs]
    H --> H1[Platform Channel Filters: YT, Reels, Podcasts, Gaming]
    H --> H2[Collab Requests & Upvoting]
    H --> H3[Moderation Safety Flagging]
    
    D --> I[Influencer Mentorship Marketplace]
    I --> I1[Verified Mentor Profiles]
    I --> I2[Multi-Session Structured Packages]
    I --> I3[Double-Booking Safe Scheduling]
```

---

### Detailed Breakdown by Phase:

### Phase 1: Foundation, Design System, Room DB, Auth & Creator DNA
- **Design System:** Material3 Dark theme with custom typography, obsidian palettes, and glowing status pills.
- **Authentication:** Local session management (`SessionManager`) with persistent encrypted credentials.
- **5-Step Creator DNA Wizard (`CreatorDnaAssessmentActivity`):**
  1. *Experience & Identity:* Novice vs Struggling Creator, country, and languages.
  2. *Niche & Category:* Multi-select chips across 26 distinct creative domains.
  3. *Platforms & Goals:* Target platform matrix and primary goal (Audience Growth, Career Transition, Monetization).
  4. *Gear & Budget:* Equipment breakdown (Smartphone, Mic, Lighting, Desktop) and monthly budget tier.
  5. *On-Camera Comfort:* Camera confidence scale (Confident, Script-Dependent, Faceless Voiceover, Anxious).
- Dynamically computes baseline **Creator Progress Score (0–100)** and custom roadmap.

### Phase 2: Creator Academy Learning Engine
- **26 Content Domains:** Technology, Gaming, Personal Finance, Fitness, Cooking, Travel, Fashion, Science, Productivity, Art, AI, Podcasting, and more.
- **8 Core Interactive Courses:**
  1. *Creator Foundations: From Zero to First 1,000 True Fans*
  2. *Hook Engineering & Audience Retention Mastery*
  3. *Smartphone Cinematography & Mobile Editing*
  4. *Studio Lighting & Crisp Audio on a $50 Budget*
  5. *Algorithm Mechanics: Demystifying YouTube & Reels Recommendations*
  6. *Scriptwriting & Visual Storytelling Frameworks*
  7. *Community Building & Audience Feedback Loops*
  8. *Monetization Strategies: Brand Deals, Affiliates & Digital Products*
- **Lesson Player (`LessonActivity`):** Complete structured text content, actionable exercises, key takeaways, and interactive multiple-choice quiz validation.

### Phase 3: AI Creator Coach (Context & Conversational Engine)
- **`AICoachFragment` & `AICoachRepository`:**
- **Context Grounding:** Every chat turn injects the user's Creator DNA (target platform, equipment limitations, camera comfort level, and current score).
- **Interactive Action Routing:** Directly routes users into courses, script writers, or studio checklists from within the conversation bubble.

### Phase 4: AI Content Studio & Production Workspace
- **`StudioFragment` & `ScriptWriterActivity`:**
- **AI Idea Generator:** Generates 3 platform-tailored video ideas with viral hooks and target angles.
- **Script Outline Editor:** Interactive 3-part script builder (The Hook 0–5s, The Core Story Value, The Single Action CTA).
- **12-Point Publishing Quality Gate (`PublishingChecklistDialog`):**
  - Audio clarity check (no reverb/peaking).
  - First 3 seconds pattern interrupt.
  - Lighting 45-degree key illumination.
  - End-screen video card and pinned comment prep.

### Phase 5: Analytics Doctor & Real-Time Trend Intelligence
- **`TrendsActivity` & `TrendAdapter`:** Daily curated viral trends with hook patterns, rationale ("Why it works"), and platform filters.
- **`AnalyticsActivity` & `PerformanceRecordAdapter`:**
  - Metric logging (Views, Likes, Comments, Shares, Average Watch Time %).
  - **Retention Drop-off Doctor:** Analyzes drop-off points (0–5s Hook Drop, 30s Dip, Mid-Video Sag, Pre-CTA Drop) and provides tailored diagnosis.
  - Dynamically rewards consistent creators by elevating their Creator Progress Score.

### Phase 6: Influencer Mentorship & Expert Connect
- **`MentorDiscoveryActivity` & `MentorProfileActivity`:**
- Verified mentor marketplace across Technology, Education, Gaming, and Fitness.
- Multi-session structured coaching packages (e.g. *3-Week Starter Accelerator*, *YouTube Retention Blueprint*).
- **Interactive Scheduler (`BookAppointmentDialog`):** Prevents double-booking conflicts on same date and time slot.

### Phase 7: Creator Community & Collaboration Hub
- **`CommunityFragment` & `CreatePostDialog`:**
- Dedicated platform channels: `#YouTube`, `#Instagram Reels`, `#Podcasting`, `#Gaming`, `#General Collab`.
- Collaboration calls (seeking co-hosts, video editors, cross-promotion partners).
- Optimistic upvoting and community moderation reporting (`flagPost`).

### Phase 8: Equipment Advisor, Personalized Roadmap & Production Backend
- **`EquipmentAdvisorActivity`:** 3 curated gear tiers (Starter < $50, Creator $50–$250, Studio Pro $250+) + pre-flight camera settings checklist.
- **`RoadmapActivity`:** 90-day 4-phase milestone roadmap visualizing daily progression.
- **Production Backend API (`/backend`):** Complete Node.js / Express / PostgreSQL service with JWT auth, AI Coach proxy, and appointment booking.

---

## 4. Directory Structure Map

```text
CreatorRise/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/example/creatorrise/
│   │   │   │   ├── MainActivity.java
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── AppDatabase.java (Room v7)
│   │   │   │   │   │   ├── AcademyDataSeeder.java
│   │   │   │   │   │   ├── dao/ (13 DAOs)
│   │   │   │   │   │   └── entity/ (15 Entities)
│   │   │   │   │   └── repository/ (7 Repositories)
│   │   │   │   ├── ui/
│   │   │   │   │   ├── auth/ (SplashActivity, LoginActivity, RegisterActivity)
│   │   │   │   │   ├── onboarding/ (OnboardingActivity, CreatorDnaAssessmentActivity)
│   │   │   │   │   ├── home/ (HomeDashboardFragment)
│   │   │   │   │   ├── academy/ (AcademyFragment, CourseDetailActivity, LessonActivity, QuizDialog)
│   │   │   │   │   ├── coach/ (AICoachFragment, ChatMessageAdapter)
│   │   │   │   │   ├── studio/ (StudioFragment, ScriptWriterActivity, PublishingChecklistDialog)
│   │   │   │   │   ├── trends/ (TrendsActivity, TrendAdapter)
│   │   │   │   │   ├── analytics/ (AnalyticsActivity, PerformanceRecordAdapter, LogPerformanceDialog)
│   │   │   │   │   ├── mentor/ (MentorDiscoveryActivity, MentorProfileActivity, BookAppointmentDialog)
│   │   │   │   │   ├── community/ (CommunityFragment, CreatePostDialog, CommunityPostAdapter)
│   │   │   │   │   ├── equipment/ (EquipmentAdvisorActivity)
│   │   │   │   │   └── roadmap/ (RoadmapActivity)
│   │   │   │   └── util/ (SessionManager.java)
│   │   │   └── res/
│   │   │       ├── drawable/ (25+ Vector icons & card backgrounds)
│   │   │       ├── layout/ (35+ Clean XML layouts)
│   │   │       ├── menu/ (bottom_nav_menu.xml)
│   │   │       └── values/ (colors.xml, strings.xml, themes.xml)
│   │   └── build.gradle.kts
│   ├── build.gradle.kts
│   └── settings.gradle.kts
├── backend/
│   ├── package.json
│   ├── server.js
│   ├── schema.sql (PostgreSQL Production Schema)
│   ├── .env.example
│   └── routes/
│       ├── auth.js
│       ├── coach.js
│       ├── mentor.js
│       └── community.js
└── README.md
```

---

## 5. Room Database Schema (Version 7)

| Entity Class | Table Name | Purpose |
|---|---|---|
| `UserEntity` | `users` | User credentials, email, and authentication state |
| `CreatorDnaEntity` | `creator_dna` | Niche, gear, budget, camera comfort & progress score |
| `DomainEntity` | `domains` | 26 content creation domains |
| `CourseEntity` | `courses` | 8 core curriculum modules |
| `LessonEntity` | `lessons` | Structured lesson texts, exercises & quiz questions |
| `LessonProgressEntity` | `lesson_progress` | Completed lessons and quiz scores |
| `ChatMessageEntity` | `chat_messages` | Full conversational AI coach transcripts |
| `ContentPlanEntity` | `content_plans` | Video scripts, hooks, and publishing checklist flags |
| `TrendEntity` | `trends` | Daily viral trends and pattern breakdowns |
| `PerformanceRecordEntity` | `performance_records` | Video analytics, retention drop-off & AI diagnosis |
| `MentorEntity` | `mentors` | Verified influencer profiles and rates |
| `MentorshipPackageEntity` | `mentorship_packages` | Multi-week coaching packages |
| `AppointmentEntity` | `appointments` | Booked 1-on-1 consultations with conflict detection |
| `CommunityPostEntity` | `community_posts` | Channel discussion posts and collab requests |
| `CommunityCommentEntity` | `community_comments` | Discussion replies and peer feedback |

---

## 6. How to Build & Run

### Android Application
1. Open **Android Studio** (Giraffe or newer).
2. Select **Open Project** and navigate to `CreatorRise`.
3. Ensure JDK is set to **Java 11 or higher** (e.g. Embedded Android Studio JBR).
4. Allow Gradle to sync dependencies (`Room 2.6.1`, `Material3`, `Retrofit`, `Gson`).
5. Select an Android Virtual Device (API 26+) or a physical device with USB Debugging enabled.
6. Click **Run** (`Shift + F10`).

### Backend REST API
1. Navigate to the `backend/` directory:
   ```bash
   cd backend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Set up environment variables:
   ```bash
   cp .env.example .env
   ```
4. Run the development server:
   ```bash
   npm run dev
   ```
5. Verify health check:
   ```text
   GET http://localhost:5000/health
   ```

---

## 7. Compliance Statement

- **100% Java & XML:** This project contains strictly **0% Kotlin** and **0% Jetpack Compose**. Every activity, adapter, fragment, and database DAO is authored in standard Java 11 with Material Design XML layouts.
- **Preservation & Architecture:** All components follow clean architecture separation (Data Layer -> Repository Layer -> ViewBinding UI Layer).

---
*Created with focus and precision for the next generation of digital creators.*

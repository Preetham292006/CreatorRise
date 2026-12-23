# CreatorRise — Final Submission Demonstration Instructions

This guide provides step-by-step instructions for installing, configuring, and demonstrating the complete **CreatorRise** native Android application.

---

## 1. Quick Installation & Launch

### Option A: Install Standalone Debug APK
```bash
adb install -r app-debug.apk
```
Or use the copy inside the submission package:
```bash
adb install -r CreatorRise_Final_Submission_Package/APK/app-debug.apk
```

### Option B: Open in Android Studio
1. Open **Android Studio** (Hedgehog or newer recommended).
2. Select **Open Project** and navigate to `CreatorRise_Final_Submission_Package` or the workspace root.
3. Wait for Gradle sync to complete (Java 11, minSdk 24, targetSdk 37).
4. Run on an emulator or connected physical device running Android 7.0 (API 24) or above.

---

## 2. End-to-End Walkthrough Demonstration Flow

### Step 1: Splash, Local Demo Authentication & Creator DNA Assessment
1. **Launch App:** The branded splash screen appears and smoothly transitions to the **Login** screen (`LoginActivity`).
2. **Local Demonstration Registration (Zero Backend Required):**
   - Tap **"Don't have an account? Sign up"** (`RegisterActivity`).
   - Enter:
     - **Full Name:** e.g., *"Alex Creator"*
     - **Email:** e.g., *"alex@creatorrise.dev"*
     - **Password:** e.g., *"SecurePass123!"* (must be >= 8 chars and contain a number)
     - **Confirm Password:** *"SecurePass123!"*
     - **Role:** Select *Creator* (or *Mentor*)
     - **Terms:** Check the Terms of Service & Privacy Policy checkbox
   - Tap **"Create Account"**:
     - The app detects offline demonstration mode and securely creates a persistent local account in SQLite Room (`users` and `local_credentials` tables).
     - Plaintext passwords are NEVER stored: passwords are salted with a 16-byte cryptographically secure random salt and hashed using **PBKDF2WithHmacSHA256** (12,000 iterations).
     - Attempts to register duplicate emails are detected and rejected with clear user error messaging.
3. **Creator DNA Assessment Wizard:**
   - Immediately launches into the 5-step interactive questionnaire (`CreatorDnaAssessmentActivity`).
   - Answer the 5 interactive cards: Experience level, Camera comfort, Focus niche, Equipment, Goals.
   - Upon completion, the assessment calculates your personalized **Creator Progress Score** and saves your profile to the local Room database (`creator_dna` table).

### Step 2: Creator Academy (Curriculum & Learning)
1. Tap the **Academy** tab in the bottom navigation bar (`nav_learn`).
2. Browse through **8 structured creator courses** containing **73 verified lessons**.
3. Open **Course 4: The Content Formula**:
   - Tap **Lesson 1: "Understanding Content Formats"** to see genuine lesson text, key takeaways, and action items.
   - Complete lessons to advance your course progress and unlock certificates.

### Step 3: AI Content Studio (Creation Engine)
1. Tap the **Studio** tab (`nav_create`).
2. Tap **"AI Script Writer"**:
   - Enter a topic (e.g., *"Why 3B AI Models Beat 70B Models"*).
   - Select your target format (*Short-form Video* or *Long-form Video*).
   - Generate a 3-part structured video script (Hook, Body, Call to Action) with visual cues and timing markers.
3. Tap **"Content Calendar"**:
   - View scheduled video scripts arranged by date.
   - Tap any entry to inspect notes, production status, and checklist gates.

### Step 4: AI Creator Coach (Personalized Coaching)
1. Tap the **AI Coach** tab (`nav_coach`).
2. View your personalized **Coaching Dashboard** showing active action plans and conversation history.
3. Tap **"Chat with Coach"** (`AICoachChatActivity`):
   - Ask: *"How should I improve my click-through rate?"*
   - Observe that the coach references your **Creator DNA** focus (e.g. Technology & YouTube), compares CTR against your own historical baseline rather than universal thresholds, and cites **Course 4 Lesson 1** from the Creator Academy.
4. Tap **"View Action Plan"** to see prioritized, trackable milestone steps.

### Step 5: AI-Powered Trend Intelligence (Trend Radar)
1. From the Home Dashboard, tap **"Trend Radar"** (`TrendsActivity`).
2. **Strict Provenance Separation:**
   - View the **"Sample Data"** tab showing 12 curated development trends labeled `[SAMPLE DATA]`, `UNVERIFIED`, with `UNKNOWN` freshness and empty external links.
   - Tap **"All Platforms"** or filter by platform (*YouTube, Instagram, TikTok*) or niche (*Technology & Gadgets, Finance, Gaming*).
   - Use the live search bar to query topics (e.g., *"AI"*, *"Audio"*).
3. Tap any trend card to open **Trend Detail** (`TrendDetailActivity`):
   - Review transparent **Personalized Relevance Score** (e.g., 80/100) with clear rationale breakdown.
   - Review 5 structured **Content Opportunities** with originality guidance.
   - Tap **"Add to Studio Pipeline"** to turn the trend into a Content Studio plan.
   - Tap **"Schedule in Calendar"** to schedule a production shoot directly.

### Step 6: Creator Analytics Dashboard
1. From the Home Dashboard, tap **"Creator Analytics"** or **"Creator Progress Score"** (`AnalyticsActivity`).
2. **Performance Overview & KPIs:**
   - Review Total Views, Watch Hours, Average Retention, Average CTR, Estimated Followers, and Engagement Ratio.
   - Notice the prominent, honest data provenance banner explaining local log and simulated benchmark origin.
3. **Interactive Trajectory Bar Chart:**
   - Toggle between **[Views]**, **[Retention]**, and **[CTR]** to inspect visual performance trends across uploads rendered on custom native Android Canvas.
4. **AI Performance Doctor:**
   - Review Diagnosed Strengths, Identified Bottlenecks, and Prescribed Next Experiments.
5. **Demo Showcase Mode:**
   - Tap **"Demo Showcase Logs"** to instantly inject 5 realistic video performance logs into the Room database and watch the chart and metrics dynamically animate to life.
6. **Workflow Hub Navigation:**
   - Use the quick navigation buttons at the bottom to jump seamlessly back into Studio, Coach, Trends, or Calendar.

### Step 7: Mentors, Community, Profile & Sign Out Verification
1. **Mentors:** Tap Mentorship to browse verified creator coaches, package offerings, and book simulated advisory sessions.
2. **Community:** Tap Community to browse creator discussions, questions, and collaborate with peer creators.
3. **Profile & Sign Out:**
   - Tap the Profile icon in the top toolbar.
   - Tap **"Sign Out"** (`sessionManager.logout()`).
   - The session tokens are securely cleared from EncryptedSharedPreferences and user is returned to `LoginActivity`.
4. **Login Back In:**
   - Enter your registered email: *"alex@creatorrise.dev"*
   - Enter your password: *"SecurePass123!"*
   - Tap **"Sign In"**.
   - The app verifies your password in constant-time against the stored PBKDF2 hash.
   - Because your Creator DNA assessment was already completed, you are routed directly to the **Home Dashboard** with all previously saved data intact!

---

## 3. Verification Commands

### Execute Unit Test Suite (180 Tests, 100% Pass Rate):
```bash
.\gradlew testDebugUnitTest --no-daemon
```

### Build Production Debug APK:
```bash
.\gradlew assembleDebug --no-daemon
```

### Verify SHA-256 Hash:
```bash
Get-FileHash -Path "app-debug.apk" -Algorithm SHA256
# Result: 4B448E522A51FA1F25A18593123A9D95F33A691BE7BC88BF012D4DA6609DB5F7
```

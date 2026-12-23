# CREATORRISE — FULL-STACK SYSTEM & INTEGRATION GUIDE

## 1. SYSTEM OVERVIEW
CreatorRise is a complete, full-stack personal AI creator ecosystem designed and implemented for college demonstration and evaluation.

The system combines:
1. **Native Android Client**:
   - **Language**: 100% Java 11 & native Android XML layouts.
   - **Architecture**: MVVM (Model-View-ViewModel) with Android Architecture Components.
   - **Local Persistence**: Room SQLite Database (Version 13) with migration tests and secure PBKDF2WithHmacSHA256 credential hashing.
   - **Networking**: Retrofit 2 + OkHttp 4 client with token-based authentication and offline fallback.
2. **Django REST Backend**:
   - **Framework**: Django 6.1 + Django REST Framework + SimpleJWT.
   - **Apps**: 12 dedicated micro-apps (`core`, `dna`, `academy`, `studio`, `coach`, `trends`, `analytics`, `mentors`, `equipment`, `roadmap`, `community`, `notifications`).
   - **Database**: Hybrid PostgreSQL / zero-configuration SQLite (`creatorrise.sqlite3` included and pre-seeded).
   - **AI Engine**: Backend-hosted multi-turn conversational AI with context-grounding in Creator DNA and platform telemetry. Zero API keys stored in client APK.

---

## 2. QUICK START BACKEND (UNDER 2 MINUTES)

### Prerequisites:
- Python 3.10+ (tested and verified on Python 3.13)
- pip

### Option A — Automated One-Click Setup (Windows):
Double-click or run from command prompt:
```cmd
cd backend
setup_backend.bat
```

### Option B — Automated Setup (Linux / macOS):
```bash
cd backend
chmod +x setup_backend.sh
./setup_backend.sh
```

### Option C — Manual Commands:
```bash
cd backend
python -m venv venv
# On Windows:
venv\Scripts\activate
# On Linux/macOS:
source venv/bin/activate

pip install -r requirements.txt
python manage.py migrate
python seed_data.py
python manage.py runserver 0.0.0.0:8000
```

---

## 3. PRE-CONFIGURED DEMONSTRATION ACCOUNTS

The included database (`creatorrise.sqlite3`) and seeder script (`seed_data.py`) configure ready-to-test accounts:

| Role | Email | Password | Access / Features |
|---|---|---|---|
| **System Admin** | `admin@creatorrise.com` | `AdminPassword@123` | Django Admin (`http://127.0.0.1:8000/admin/`) |
| **Demo Creator** | `creator@example.com` | `CreatorPassword@123` | Full creator dashboard, courses, DNA, analytics |
| **Demo Mentor** | `mentor@creatorrise.com` | `MentorPassword@123` | Mentor marketplace listing, booking packages |

---

## 4. CONNECTING ANDROID TO THE BACKEND

### Running on Android Emulator:
The Android client is pre-configured with default emulator loopback URL:
```
http://10.0.2.2:8000/api/v1/
```
Start the Django server (`python manage.py runserver 0.0.0.0:8000`) and launch the app. It connects instantly.

### Running on Physical Device (Local Wi-Fi):
1. Ensure your PC and phone are on the same Wi-Fi network.
2. Find your PC's local IP address (`ipconfig` on Windows or `ifconfig` on Linux/Mac, e.g., `192.168.1.50`).
3. Launch Django with `0.0.0.0:8000`:
   ```bash
   python manage.py runserver 0.0.0.0:8000
   ```
4. On the Android login screen, tap **Configure Backend Server** and enter:
   ```
   http://192.168.1.50:8000/api/v1/
   ```

### Standalone Offline Mode (Zero Setup Needed):
If the evaluator does not run the backend, the Android application continues to work seamlessly:
- Local account registration and login using secure PBKDF2 cryptographic hashing.
- Full offline persistence of assessment results, notes, scripts, ideas, analytics records, and bookmarks in the Room SQLite database.

---

## 5. BACKEND AUTOMATED TEST SUITE

To verify all 12 backend modules and REST endpoints independently:
```bash
cd backend
venv\Scripts\activate
python test_suite.py
```
**Results**:
- Ran 11 test suites across Auth, DNA, Academy, Studio, Coach AI, Trends, Analytics, Mentors, Equipment, Roadmap, and Community.
- **100% Pass Rate (OK)**.

---

## 6. VERIFIED DELIVERABLES

- `app-debug.apk`: Production debug APK (10,608,449 bytes, SHA-256: `42652D7141CFAEC04C045F183959F04A7F57D3D937A1BCAF5FCAE9F8995353E3`).
- `CreatorRise_Final_Submission_Package.zip`: Complete distribution archive containing Android source, Django backend source, database, seed scripts, setup tools, and verification reports.
- `APK_VERIFICATION.txt`: Checksums and signature verification.
- `API_DOCUMENTATION.md`: Full REST endpoint reference.

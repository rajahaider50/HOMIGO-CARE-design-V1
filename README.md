# HOMIGO CARE — Complete Prototype Handover & Setup Guide (Master PDF v6.0)

> **Prototype Disclaimer:** Prototype — Not Real Medical Service. Fictional demo data only. No algorithm-generated prescriptions, no ambulance dispatch claims, no real CNIC/patient records.

## Handover Package Contents
1. **Installable Android APK (`/homigo-care.apk`)**: Unified Kotlin + Jetpack Compose Android application containing the **Admin Console**, **Patient App (`PA-01`..`PA-19`)**, and **Professional App (`PR-01`..`PR-12`)** with real-time shared repository sync for the 10-minute live pitch.
2. **Vercel-Ready Public Website + Web Admin (`/admin/`)**: Next.js 14 App Router + TypeScript + Tailwind CSS (PostCSS) + Firebase SDK v10, including `vercel.json`, `.env.example`, Public Website (`/`), and Web Admin Console (`/admin`).
3. **Firebase Rules & Tests (`/firestore.rules`, `/realtime.rules.json`, `/firestore.test.js`, `/firebase-blueprint.json`)**: Zero-trust Firestore rules verified with `7/7` emulator tests and deployed to the provisioned Firebase project.
4. **Documentation & Pitching Guides (`/docs/`)**:
   - `docs/FEATURES.md` — Full feature & status registry across Admin, Patient, Professional & Website
   - `docs/ROADMAP.md` — Phase 0–5 completion checklist
   - `docs/SCREEN_MAP.md` — Navigation routes and `BackHandler` paths for all screens
   - `docs/QA_REPORT.md` — Final static, rules, asset, RTL, and APK verification report
   - `docs/VERCEL_DEPLOY_GUIDE.md` — Click-by-click Vercel + Firebase deployment steps
   - `docs/DEMO_ACCOUNTS_1PAGE.md` — Section 11 demo credentials & 10-minute pitching flow

---

## Technologies Used & Rationale
- **Kotlin + Jetpack Compose (`/app/`)**: Material 3 Light Premium theme (`#0E7C7B` Primary Teal, `#0A4F4E` Deep Teal, `#E6F4F3` Light Teal, `#C9A227` Gold Accent), local fonts (`Poppins`, `Inter`, `Noto Nastaliq Urdu`), edge-to-edge safe areas, zero-permission `PickVisualMedia` picker, and instant EN / Roman Urdu / Urdu Nastaliq RTL switching.
- **Next.js + Tailwind CSS + TypeScript (`/admin/`)**: Production Vercel web hosting for Public Website (Home, Services, Approved-Only Clinicians directory, APK downloads, Contact) and Web Admin Console.
- **Firebase Auth & Cloud Firestore**: Google Sign-In (`CredentialManager` on Android; `signInWithPopup` on Web), owner/clinician-scoped Firestore queries, create-only `auditLogs`, immutable `clinicalNotes`, and `appSettings/*` integration storage.
- **WhatsApp OTP Private Server (`https://whatsapp-otp.bot-keep.xyz`)**: Real `POST /api/v1/send-otp` and `POST /api/v1/verify-otp` via `x-api-key` header (runtime configurable in Admin Settings; never hardcoded), plus Demo OTP `123456` pitching fallback.

---

## Build & Verification Commands
- **Build Debug APK (already generated at `/homigo-care.apk`):**
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Unit Tests:**
  ```bash
  ./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"
  ```
- **Run Firestore Security Rules Tests (with Emulator on `127.0.0.1:8085`):**
  ```bash
  FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
  ```
- **Web Admin (`admin/`):**
  ```bash
  cd admin && npm install && npm run build
  ```

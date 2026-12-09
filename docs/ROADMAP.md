# HOMIGO CARE — Phase-by-Phase Roadmap (Master PDF v6.0)

## Phase 0 — Setup & Foundation (Completed)
- [x] Initialize unique Android `applicationId`, app name (`Homigo Care`), and `metadata.json`
- [x] Create `docs/FEATURES.md`, `docs/ROADMAP.md`, `docs/SCREEN_MAP.md`, and `README.md`
- [x] Provision Firebase Firestore & Auth (`ProvisionFirebase`)
- [x] Write hardened `firestore.rules`, `firebase-blueprint.json`, `firebase.json`, `realtime.rules.json`, and `firestore.test.js` (5/5 passing)
- [x] Bundle typography (`Poppins`, `Inter`, `Noto Nastaliq Urdu`) and create custom adaptive launcher icon

## Phase 1 — Admin Panel + Public Website Preview (Completed)
- [x] Shared Design System (`#0E7C7B`, `#0A4F4E`, `#E6F4F3`, `#C9A227`, 16dp cards, 14dp buttons, shimmer skeletons, EN / Roman Urdu / Urdu Nastaliq RTL)
- [x] Auto-collection Firestore seeder + Offline/Demo fallback switch (`appSettings`, demo accounts from §11)
- [x] Admin Dashboard (clickable stats)
- [x] Approvals Queue (full profile, document zoom/export, Approve/Reject + mandatory reason + Audit log)
- [x] Users & Professionals (search + multi-filter + clear + count + block/unblock)
- [x] Appointments & Bookings (filter + cancel/reschedule + reason + fee breakup receipt)
- [x] Services & Categories (add/edit + Android Photo Picker + price range + active toggle)
- [x] Payments & Refunds (transactions, filter, refund with reason, receipt, CSV export)
- [x] Complaints (Ref No., status, assign, reply, close + audit)
- [x] Notifications (All / Patients / Pros / Single dispatch)
- [x] Content CMS (FAQ, Help, About, Terms, Privacy)
- [x] Settings (Firebase Config, Cloudinary, EmailJS, real WhatsApp Private Server `https://whatsapp-otp.bot-keep.xyz` `POST /api/v1/send-otp` & `/api/v1/verify-otp` with `x-api-key` + live test card, Demo Mode Sample Data toggle, Super Admin / Viewer Roles)
- [x] Official GitHub `HomigoCare_Android_Assets.zip` brand logos & adaptive launcher icons integrated
- [x] Audit Log Viewer + Public Website Preview + Section 9 Checklist + 10-Min Pitching Flow + Step 1 `docs/QA_REPORT.md`

## Phase 2 — Patient App Module (Screens PA-01 to PA-19) (Completed)
- [x] Update `firestore.rules`, `firebase-blueprint.json`, and `firestore.test.js` (6/6 passing) for patient collections (`patients`, `medicalRecords`, `familyMembers`, `walletTransactions`, `reviews`)
- [x] Implement `PatientRepository` with least-privilege scoped queries + shared `HomigoRepository` synchronization with Admin Panel
- [x] Build Onboarding & Auth (PA-01 Splash, PA-02 EN/Roman/Urdu RTL Language, PA-03 WhatsApp OTP Login w/ 60s timer & Ali Raza demo, PA-04 Register w/ `PickVisualMedia` & 4 separate consents)
- [x] Build Discovery & Booking (PA-05 Home, PA-06 Categories, PA-07 Doctor List + 8-Filter Sheet + 4 Sort Options + Clear + Empty State, PA-08 Doctor Detail, PA-09 5-Step Red-Flag Booking Flow + Transparent PKR Fee Breakup + 4-digit Arrival OTP)
- [x] Build Bookings, Tracking & Care Tools (PA-10 My Bookings w/ tabs/reschedule/cancel/1–5★ rating, PA-11 Tracking w/ Arrival OTP & Maps link, PA-12 Health Passport QR & Share, PA-13 Medical Records w/ `PickVisualMedia`, PA-14 Family CRUD & booking, PA-15 Wallet & Simulated Receipts)
- [x] Build Notifications, Account & Safety (PA-16 Notifications, PA-17 Profile/Privacy/Delete Request, PA-18 Searchable CMS FAQ & Complaint Form `HC-CMP-XXXX`, PA-19 Emergency 1122 Dialer & Summary QR)
- [x] Wire adaptive `PatientShell` + Portal Switcher cleanly in `MainActivity` & verify `compile_applet`

## Phase 3 — Professional App Module (Screens PR-01 to PR-12) (Completed)
- [x] Update `firestore.rules`, `firebase-blueprint.json`, and `firestore.test.js` (7/7 passing) for immutable `clinicalNotes`, `availabilitySlots`, `earnings`, `withdrawals`, and re-approval on sensitive `professionals` edits
- [x] Build `ProfessionalRepository` & `ProfessionalViewModel` with least-privilege Firestore queries and shared sync across Admin & Patient portals
- [x] Build PR-01..PR-03 Onboarding (Splash, 3-Language RTL, WhatsApp OTP w/ Dr. Ayesha & Dr. Sara demos, 5-Step Registration w/ `PickVisualMedia` & 4 consents, Pending Approval Gate)
- [x] Build PR-04..PR-06 Clinical Visits (Dashboard, Today/Upcoming/Completed/Cancelled/All Appointments w/ Search & Reject Reason, Appointment Detail w/ Maps link, Red-flags, On My Way → Arrived → 4-digit Arrival OTP → Start → Complete + Earnings credit)
- [x] Build PR-07..PR-09 Practice Management (Assigned Patients w/ Immutable Clinical Notes & Addenda, Schedule/Leave/Service Areas/Mode Toggles, Simulated Earnings Ledger, Share Receipt & Withdrawal Requests)
- [x] Build PR-10..PR-12 Account & Safety (Profile + Docs w/ `PickVisualMedia` & sensitive credential re-approval trigger, Reviews + Policy-Gated Replies, Notifications/Settings/Searchable CMS Help/Complaints/Emergency 1122)
- [x] Wire `ProfessionalShell` into `AuthScreen`, `AdminShell`, `PatientShell`, and `MainActivity`

## Phase 4 — Public Website + Vercel Deployment Prep (Completed)
- [x] Build Vercel-ready Next.js + Tailwind CSS + Firebase bundle in `/admin/` (`src/app/page.tsx` Public Website + `src/app/admin/page.tsx` Web Admin Console)
- [x] Configure `vercel.json`, `/admin/.env.example`, `/admin/tailwind.config.ts`, `/admin/public/homigo-care.apk`, and `docs/VERCEL_DEPLOY_GUIDE.md`

## Phase 5 — Final QA Audit, APK & Handover (Completed)
- [x] Run static completeness & security scans, Firestore emulator test suite (7/7), `compile_applet`, and update `docs/QA_REPORT.md` & `docs/SCREEN_MAP.md`
- [x] Build signed debug APK installer at project root (`/homigo-care.apk`)
- [x] Deliver `docs/DEMO_ACCOUNTS_1PAGE.md` and updated `README.md` for final pitching & client handover

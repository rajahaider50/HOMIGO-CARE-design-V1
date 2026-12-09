# HOMIGO CARE — Screen & Navigation Map (Step 1 Admin Panel)

| Screen ID | Destination | Back Path | Key Features |
|---|---|---|---|
| `AUTH-01` | `AuthScreen` | System exit | Google Sign-In (`CredentialManager`) + Demo Admin (`admin@homigocare.pk` / `Admin@123`) + Language toggle + 1122 sheet |
| `ADM-02` | `AdminDashboardScreen` | Root | 6 clickable KPI cards (Users, Approved Pros, Pending Queue, Today Visits, Revenue Sim, Complaints) + Pending Quick List + Recent Audit Trail |
| `ADM-03` | `AdminApprovalsScreen` | `BackHandler` → Dashboard | Search + Pending/Approved/Rejected/All filter + Sort + Result Count + Document Zoom/Export + Approve/Reject with mandatory audit reason |
| `ADM-04` | `AdminUsersScreen` | `BackHandler` → Dashboard | Search + Role/City filter + Block/Unblock with audit reason |
| `ADM-05` | `AdminAppointmentsScreen` | `BackHandler` → Dashboard | Search + Status filter + Fee Breakup Receipt + Arrival OTP + Reschedule/Cancel with audit reason |
| `ADM-06` | `AdminServicesScreen` | `BackHandler` → Dashboard | Services CRUD + Android Photo Picker + Categories Active/Inactive toggle |
| `ADM-07` | `AdminPaymentsScreen` | `BackHandler` → Dashboard | Search + Status filter + Simulated Receipt + CSV Share Export + Simulated Refund with audit reason |
| `ADM-08` | `AdminComplaintsScreen` | `BackHandler` → Dashboard | Search by Ref No. + Filter + Assign/Reply/Close + audit log |
| `ADM-09` | `AdminNotificationsScreen` | `BackHandler` → Dashboard | Audience (All/Patients/Pros/Single) + Channel (WhatsApp/Email/Push) + Dispatch Log |
| `ADM-10` | `AdminContentCmsScreen` | `BackHandler` → Dashboard | Edit FAQ, Help, About, Terms, Privacy in English, Roman Urdu & Urdu Nastaliq |
| `ADM-11` | `AdminSettingsScreen` | `BackHandler` → Dashboard | WhatsApp Private Server, Firebase Config, Cloudinary, EmailJS, Demo Mode, Super Admin / Viewer Roles |
| `ADM-12` | `AdminAuditLogsScreen` | `BackHandler` → Dashboard | Create-only immutable audit log search & viewer |
| `WEB-01` | `PublicWebsitePreviewScreen` | `BackHandler` → Dashboard | Public Website preview (Approved Doctors Only, Services, Pricing, How It Works, APK Links, 1122 Disclaimer) |
| `QA-01` | `ChecklistAndPitchingScreen` | `BackHandler` → Dashboard | Section 9 interactive checklist + Section 11 10-minute pitching guide |

---

## Step 2 — Patient App (`PatientShell` — Screens PA-01 to PA-19)

| Screen ID | Destination | Back Path | Key Features |
|---|---|---|---|
| `PA-01` | `PatientSplashScreen` (`pa_01_splash`) | Auto-advances (2s) | Brand logo + Teal gradient + animated title |
| `PA-02` | `PatientLanguageScreen` (`pa_02_language`) | System exit | Instant switch between English, Roman Urdu & Urdu Nastaliq (`RTL`) |
| `PA-03` | `PatientLoginOtpScreen` (`pa_03_login_otp`) | `BackHandler` → `PA-02` | Real `WhatsAppOtpService` (`whatsapp-otp.bot-keep.xyz`), 60s resend cooldown, Demo Ali Raza quick login (`0300-1234567` / `123456`) |
| `PA-04` | `PatientRegistrationScreen` (`pa_04_register`) | `BackHandler` → `PA-03` | Profile details, `PickVisualMedia` avatar, masked CNIC/emergency contact, 4 separate non-pre-ticked consents |
| `PA-05` | `PatientHomeScreen` (`pa_05_home`) | Root tab | Greeting, search bar, categories, quick filter chips, active visit card, top approved doctors, 1122 emergency banner |
| `PA-06` | `PatientCategoriesScreen` (`pa_06_categories`) | `BackHandler` → `PA-05` | Doctor, Nurse, Physio, Lab, Pharmacy, Caregiver cards with Material icons & live approved counts |
| `PA-07` | `PatientDoctorListScreen` (`pa_07_doctor_list`) | `BackHandler` → `PA-05` | Search + 8-Filter ModalBottomSheet + 4 Sort Options + Clear filters + Result count + Empty state |
| `PA-08` | `PatientDoctorDetailScreen` (`pa_08_doctor_detail`) | `BackHandler` → `PA-07` | Photo, bio, experience, PKR fee breakup, honest `Verified (demo)` badge, slots, reviews, Book CTA |
| `PA-09` | `PatientBookingFlowScreen` (`pa_09_booking_flow`) | `BackHandler` → `PA-08` | 5-step wizard: Service/Family/Mode → Date/Slot/Gender/Chaperone → Red-Flag Checklist (1122 gate) → Fee Breakup + Simulated Pay → 4-digit Arrival OTP Confirmation |
| `PA-10` | `PatientMyBookingsScreen` (`pa_10_my_bookings`) | `BackHandler` → `PA-05` | Upcoming/Completed/Cancelled tabs + status/mode filter + Reschedule/Cancel w/ reason + 1–5★ Review |
| `PA-11` | `PatientTrackingScreen` (`pa_11_tracking`) | `BackHandler` → `PA-10` | En-route timeline, Arrival OTP display, Google Maps deep link, demo stage advance simulator |
| `PA-12` | `PatientHealthPassportScreen` (`pa_12_health_passport`) | `BackHandler` → `PA-05` | Allergies, medicines, conditions, emergency info + explicit Share Consent + Canvas QR visual + Android Share export |
| `PA-13` | `PatientMedicalRecordsScreen` (`pa_13_medical_records`) | `BackHandler` → `PA-05` | `PickVisualMedia` upload, Lab/Prescription/Imaging filters, search, share export, delete |
| `PA-14` | `PatientFamilyScreen` (`pa_14_family`) | `BackHandler` → `PA-05` | Family member CRUD, masked CNIC, guardian consent, Book for Member shortcut |
| `PA-15` | `PatientWalletPaymentsScreen` (`pa_15_wallet`) | `BackHandler` → `PA-05` | Simulated PKR balance, transaction history, fee breakup receipts, JazzCash/EasyPaisa/Cash info |
| `PA-16` | `PatientNotificationsScreen` (`pa_16_notifications`) | `BackHandler` → `PA-05` | All/Unread filter + Mark single/all read |
| `PA-17` | `PatientProfileSettingsScreen` (`pa_17_profile_settings`) | `BackHandler` → `PA-05` | Avatar upload, city/emergency contact edit, 3-language selector, privacy toggles, delete account request |
| `PA-18` | `PatientHelpFaqAboutScreen` (`pa_18_help_faq`) | `BackHandler` → `PA-05` | Searchable live CMS FAQ, About/Terms, Complaint form (`HC-CMP-XXXX` ref), Feedback rating |
| `PA-19` | `PatientEmergency1122Screen` (`pa_19_emergency`) | `BackHandler` → `PA-05` | Direct `tel:1122` Rescue dialer, Lahore address/location, emergency contact dial, Health Summary QR, non-emergency disclaimer |

---

## Step 3 — Professional App (`ProfessionalShell` — Screens PR-01 to PR-12)

| Screen ID | Destination | Back Path | Key Features |
|---|---|---|---|
| `PR-01` | `ProSplashScreen`, `ProLanguageScreen`, `ProLoginOtpScreen` (`pr_01_*`) | System exit / Step back | Splash, 3-language RTL toggle, WhatsApp OTP (`whatsapp-otp.bot-keep.xyz`), Demo Dr. Ayesha (`0301-7654321`) & Dr. Sara (`0302-1112223`) |
| `PR-02` | `ProRegistrationFiveStepScreen` (`pr_02_register_5step`) | `BackHandler` → `PR-01` | 5-step wizard: Personal & `PickVisualMedia` avatar → Category & PMDC Licence → CNIC/Licence/Degree Docs → Services/Fee/Areas → Review & 4 separate un-ticked consents |
| `PR-03` | `ProPendingApprovalScreen` (`pr_03_pending_approval`) | Portal switch / Help | Blocks operational screens until Admin approves; displays credential docs, status, Help, 1122, and Approved demo switcher |
| `PR-04` | `ProDashboardScreen` (`pr_04_dashboard`) | Root tab | Today KPIs, Simulated Earnings, Pending Actions, Rating, Available Today switch, quick Accept/Reject requests |
| `PR-05` | `ProAppointmentsScreen` (`pr_05_appointments`) | `BackHandler` → `PR-04` | Today / Upcoming / Completed / Cancelled / All filter tabs + Search + Clear + Count + Accept/Reject w/ mandatory reason |
| `PR-06` | `ProAppointmentDetailScreen` (`pr_06_appointment_detail`) | `BackHandler` → `PR-05` | Patient summary, red-flag status, Google Maps link, Fee breakup, On My Way → Arrived → 4-digit Arrival OTP → Start → Complete + signed clinical note |
| `PR-07` | `ProPatientsScreen` (`pr_07_patients`) | `BackHandler` → `PR-04` | Assigned patient roster, visit history, immutable signed clinical notes + append addendum |
| `PR-08` | `ProScheduleScreen` (`pr_08_schedule`) | `BackHandler` → `PR-04` | Toggle time slots, add/remove leave dates, manage service areas, Home Visit / Online / Available Today switches |
| `PR-09` | `ProEarningsWalletScreen` (`pr_09_earnings`) | `BackHandler` → `PR-04` | Available/Pending/Withdrawn KPIs, simulated visit ledger, Android Share receipt, JazzCash/EasyPaisa/Bank withdrawal request |
| `PR-10` | `ProProfileAndDocsScreen` (`pr_10_profile_docs`) | `BackHandler` → `PR-04` | Live profile bio/area/fee/mode edit; editing Licence/CNIC/Category warns and transitions account to `pending` re-approval; `PickVisualMedia` doc upload |
| `PR-11` | `ProReviewsScreen` (`pr_11_reviews`) | `BackHandler` → `PR-04` | Average rating + 5★/4★/3★ bar breakdown, filter/search reviews, inline replies when Admin `allowProfessionalReviewReply` is enabled |
| `PR-12` | `ProMoreNotificationsHelpEmergencyScreen` (`pr_12_notifications_settings_help`) | `BackHandler` → `PR-04` | Notifications (All/Unread), 3-Language RTL Settings, Searchable CMS Help + Complaint form (`HC-CMP-XXXX`), Rescue 1122 direct dialer |


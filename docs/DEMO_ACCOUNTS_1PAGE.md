# HOMIGO CARE — 1-Page Demo Accounts & 10-Minute Pitching Sheet (Step 5 Handover)

> **Prototype Disclaimer:** Prototype — Not Real Medical Service. Fictional demo data only. No algorithm-generated prescriptions, no ambulance dispatch claims (`Rescue 1122` only), and no real patient/CNIC records.

---

## Section 11 Demo Accounts

| Portal / Role | Login / Phone | OTP / Password | Seeded Demo Context |
|---|---|---|---|
| **Admin Demo** | `admin@homigocare.pk` | `Admin@123` | Full Super Admin access, 2 Pending approvals (`Dr. Sara Malik`, `Bilal Ahmed`) |
| **Patient Demo** | `0300-1234567` | Demo `123456` | Ali Raza, Lahore, 2 Appointments (`appt_1001` Confirmed w/ Arrival OTP `4821`, `appt_1002` Completed) |
| **Professional (Approved)** | `0301-7654321` | Demo `123456` | Dr. Ayesha Khan, General Physician, Lahore — **APPROVED** |
| **Professional (Pending)** | `0302-1112223` | Demo `123456` | Dr. Sara Malik, Family Medicine, Lahore — **PENDING** (live Admin approval demo) |

---

## 10-Minute Live Pitching Script

- **0:00 — Splash & 3-Language RTL:** Launch `/homigo-care.apk`, open Patient App → show English, Roman Urdu, and Urdu Nastaliq (`LayoutDirection.Rtl`) instant switch.
- **1:00 — Patient Login (`PA-03`):** Sign in with `0300-1234567` (WhatsApp OTP or Demo `123456`).
- **2:00 — Search, 8 Filters & Sort (`PA-07`):** Open Doctor List → filter by Speciality, City (`Lahore`), Fee range, Today Available, Home/Online + Sort by Rating/Fee + Clear Filters.
- **3:30 — Red-Flag Booking & Fee Breakup (`PA-09`):** Select `Dr. Ayesha Khan`, verify Red-Flag safety check (`1122` escalation if checked), inspect transparent PKR fee breakup, confirm booking → receive **4-digit Arrival OTP**.
- **5:00 — Professional Accept (`PR-04 / PR-05`):** Open Drawer → Switch Portal → **Professional App** (`0301-7654321`) → Accept pending booking or view active request.
- **6:00 — En Route & Arrival OTP Verification (`PR-06`):** Tap `On My Way` → `Arrived` → Enter 4-digit **Arrival OTP** (`4821` or new booking OTP) → `Complete Visit` (credits net simulated earning + immutable clinical note).
- **7:00 — Patient Rating (`PA-10 / PR-11`):** Switch to Patient → My Bookings → Rate visit `5★`.
- **8:00 — Admin Stats, Approvals & Audit (`ADM-02 / ADM-03 / ADM-12`):** Switch to **Admin Panel** → inspect updated dashboard KPIs, approve `Dr. Sara Malik` with mandatory audit reason, and show immutable `Audit Log`.
- **9:30 — Closing:** Highlight safety guardrails (`Prototype — not real medical advice`, Rescue `1122` only, no AI prescriptions, separate un-ticked consents).

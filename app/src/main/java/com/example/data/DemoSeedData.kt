/**
 * HOMIGO CARE — Fictional Demo & Auto-Seed Dataset (Master PDF v6.0 Section 5 & Section 11)
 * Technology: Kotlin data provider (Prototype — clearly labelled DEMO data, masked CNICs, no real PII)
 */
package com.example.data

import com.google.firebase.Timestamp

object DemoSeedData {

    fun users(): List<UserAccount> = listOf(
        UserAccount(
            id = "demo_patient_ali",
            userId = "demo_patient_ali",
            name = "Ali Raza (Demo Patient)",
            email = "ali.raza.demo@homigocare.pk",
            phone = "0300-1234567",
            role = "patient",
            adminSubRole = "none",
            city = "Lahore",
            status = "active"
        ),
        UserAccount(
            id = "demo_patient_fatima",
            userId = "demo_patient_fatima",
            name = "Fatima Noor (Demo Patient)",
            email = "fatima.demo@homigocare.pk",
            phone = "0333-4455667",
            role = "patient",
            adminSubRole = "none",
            city = "Karachi",
            status = "active"
        ),
        UserAccount(
            id = "demo_prof_ayesha",
            userId = "demo_prof_ayesha",
            name = "Dr. Ayesha Khan (Demo)",
            email = "ayesha.khan.demo@homigocare.pk",
            phone = "0301-7654321",
            role = "professional",
            adminSubRole = "none",
            city = "Lahore",
            status = "active"
        ),
        UserAccount(
            id = "demo_prof_sara",
            userId = "demo_prof_sara",
            name = "Dr. Sara Malik (Pending Demo)",
            email = "sara.malik.demo@homigocare.pk",
            phone = "0302-1112223",
            role = "professional",
            adminSubRole = "none",
            city = "Lahore",
            status = "active"
        ),
        UserAccount(
            id = "demo_prof_bilal",
            userId = "demo_prof_bilal",
            name = "Dr. Bilal Ahmed (Pending Demo)",
            email = "bilal.ahmed.demo@homigocare.pk",
            phone = "0321-8899001",
            role = "professional",
            adminSubRole = "none",
            city = "Karachi",
            status = "active"
        ),
        UserAccount(
            id = "demo_admin_main",
            userId = "demo_admin_main",
            name = "Homigo Admin (Demo)",
            email = "admin@homigocare.pk",
            phone = "0300-0000100",
            role = "admin",
            adminSubRole = "super_admin",
            city = "Lahore",
            status = "active"
        )
    )

    fun professionals(): List<ProfessionalProfile> = listOf(
        ProfessionalProfile(
            id = "prof_ayesha_khan",
            userId = "demo_prof_ayesha",
            name = "Dr. Ayesha Khan",
            category = "Doctor",
            speciality = "General Physician",
            city = "Lahore",
            area = "Gulberg III",
            gender = "Female",
            languages = listOf("English", "Urdu", "Punjabi"),
            licenceNo = "PMC-44109-P (Demo)",
            maskedCnic = "35202-*******-2",
            experienceYears = 8L,
            feePkr = 2500L,
            rating = 4.9,
            reviewCount = 34L,
            approvalStatus = "approved",
            verificationBadge = "Verified (demo)",
            homeVisitEnabled = true,
            onlineEnabled = true,
            availabilityToday = true,
            bio = "MBBS, FCPS Part-I. Home primary care consultations & vitals follow-up in Lahore (Demo profile)."
        ),
        ProfessionalProfile(
            id = "prof_sara_malik",
            userId = "demo_prof_sara",
            name = "Dr. Sara Malik",
            category = "Doctor",
            speciality = "General Physician",
            city = "Lahore",
            area = "DHA Phase 5",
            gender = "Female",
            languages = listOf("English", "Urdu"),
            licenceNo = "PMC-67821-P (Demo)",
            maskedCnic = "35201-*******-6",
            experienceYears = 5L,
            feePkr = 2200L,
            rating = 4.7,
            reviewCount = 9L,
            approvalStatus = "pending",
            verificationBadge = "Pending",
            homeVisitEnabled = true,
            onlineEnabled = true,
            availabilityToday = true,
            bio = "MBBS home visit clinician awaiting admin document verification for live pitching demo."
        ),
        ProfessionalProfile(
            id = "prof_bilal_ahmed",
            userId = "demo_prof_bilal",
            name = "Dr. Bilal Ahmed",
            category = "Physio",
            speciality = "Orthopedic Physiotherapist",
            city = "Karachi",
            area = "Clifton Block 4",
            gender = "Male",
            languages = listOf("English", "Urdu", "Sindhi"),
            licenceNo = "PPTA-20911 (Demo)",
            maskedCnic = "42301-*******-9",
            experienceYears = 6L,
            feePkr = 2800L,
            rating = 4.8,
            reviewCount = 15L,
            approvalStatus = "pending",
            verificationBadge = "Pending",
            homeVisitEnabled = true,
            onlineEnabled = false,
            availabilityToday = false,
            bio = "DPT specialist in post-op mobility & home physiotherapy sessions (Demo profile)."
        ),
        ProfessionalProfile(
            id = "prof_nadia_tariq",
            userId = "demo_prof_nadia",
            name = "Nadia Tariq, RN",
            category = "Nurse",
            speciality = "Home Nursing & Wound Care",
            city = "Islamabad",
            area = "F-10 Markaz",
            gender = "Female",
            languages = listOf("Urdu", "English"),
            licenceNo = "PNC-88412 (Demo)",
            maskedCnic = "61101-*******-8",
            experienceYears = 7L,
            feePkr = 1800L,
            rating = 4.8,
            reviewCount = 21L,
            approvalStatus = "approved",
            verificationBadge = "Verified (demo)",
            homeVisitEnabled = true,
            onlineEnabled = false,
            availabilityToday = true,
            bio = "Registered Nurse for post-discharge vitals, dressing & elder care support (Demo profile)."
        )
    )

    fun professionalDocuments(): List<ProfessionalDocument> = listOf(
        ProfessionalDocument(
            id = "doc_sara_cnic",
            professionalId = "prof_sara_malik",
            userId = "demo_prof_sara",
            docType = "CNIC",
            title = "Masked CNIC Verification (35201-*******-6)",
            cloudinaryUrl = "demo://cnic_masked_sara",
            status = "pending",
            reviewNote = "Awaiting admin visual confirmation"
        ),
        ProfessionalDocument(
            id = "doc_sara_licence",
            professionalId = "prof_sara_malik",
            userId = "demo_prof_sara",
            docType = "Licence",
            title = "PMDC / PMC Practice Licence (PMC-67821-P)",
            cloudinaryUrl = "demo://pmc_licence_sara",
            status = "pending",
            reviewNote = "Valid demo certificate uploaded"
        ),
        ProfessionalDocument(
            id = "doc_sara_degree",
            professionalId = "prof_sara_malik",
            userId = "demo_prof_sara",
            docType = "Degree",
            title = "MBBS Degree Transcript (Demo)",
            cloudinaryUrl = "demo://mbbs_degree_sara",
            status = "pending",
            reviewNote = ""
        ),
        ProfessionalDocument(
            id = "doc_bilal_licence",
            professionalId = "prof_bilal_ahmed",
            userId = "demo_prof_bilal",
            docType = "Licence",
            title = "DPT Registration Certificate (PPTA-20911)",
            cloudinaryUrl = "demo://dpt_licence_bilal",
            status = "pending",
            reviewNote = "Uploaded via mobile camera demo"
        ),
        ProfessionalDocument(
            id = "doc_ayesha_licence",
            professionalId = "prof_ayesha_khan",
            userId = "demo_prof_ayesha",
            docType = "Licence",
            title = "PMDC / PMC Practice Licence (PMC-44109-P)",
            cloudinaryUrl = "demo://pmc_licence_ayesha",
            status = "approved",
            reviewNote = "Verified (demo)"
        )
    )

    fun categories(): List<ServiceCategory> = listOf(
        ServiceCategory(id = "cat_doctor", name = "Doctor", iconKey = "medical_services", description = "Home & online physician visits", active = true, sortOrder = 1L),
        ServiceCategory(id = "cat_nurse", name = "Nurse", iconKey = "healing", description = "Post-op & home nursing care", active = true, sortOrder = 2L),
        ServiceCategory(id = "cat_physio", name = "Physio", iconKey = "accessibility_new", description = "Mobility & rehab sessions", active = true, sortOrder = 3L),
        ServiceCategory(id = "cat_lab", name = "Lab", iconKey = "biotech", description = "Home sample collection (demo)", active = true, sortOrder = 4L),
        ServiceCategory(id = "cat_pharmacy", name = "Pharmacy", iconKey = "local_pharmacy", description = "Prescription coordination (demo)", active = true, sortOrder = 5L),
        ServiceCategory(id = "cat_caregiver", name = "Caregiver", iconKey = "home", description = "Assisted senior home support", active = true, sortOrder = 6L)
    )

    fun services(): List<HealthcareService> = listOf(
        HealthcareService(
            id = "srv_gp_visit",
            categoryId = "cat_doctor",
            categoryName = "Doctor",
            title = "Home General Physician Visit",
            description = "Non-emergency home consultation, vitals check, and care plan.",
            minFeePkr = 2000L,
            maxFeePkr = 3500L,
            platformFeePkr = 250L,
            travelFeePkr = 300L,
            active = true
        ),
        HealthcareService(
            id = "srv_nurse_care",
            categoryId = "cat_nurse",
            categoryName = "Nurse",
            title = "Post-Surgery Nursing & Dressing",
            description = "Wound care, IV/vitals monitoring by registered nurse.",
            minFeePkr = 1500L,
            maxFeePkr = 2800L,
            platformFeePkr = 200L,
            travelFeePkr = 250L,
            active = true
        ),
        HealthcareService(
            id = "srv_physio_rehab",
            categoryId = "cat_physio",
            categoryName = "Physio",
            title = "Home Orthopedic Physiotherapy",
            description = "45-minute guided physiotherapy & mobility recovery session.",
            minFeePkr = 2200L,
            maxFeePkr = 4000L,
            platformFeePkr = 250L,
            travelFeePkr = 300L,
            active = true
        ),
        HealthcareService(
            id = "srv_video_consult",
            categoryId = "cat_doctor",
            categoryName = "Doctor",
            title = "Online Video Follow-Up",
            description = "15-minute video follow-up with verified demo doctor.",
            minFeePkr = 1000L,
            maxFeePkr = 2000L,
            platformFeePkr = 150L,
            travelFeePkr = 0L,
            active = true
        )
    )

    fun appointments(): List<AppointmentRecord> = listOf(
        AppointmentRecord(
            id = "appt_1001",
            userId = "demo_patient_ali",
            patientName = "Ali Raza",
            patientPhone = "0300-1234567",
            professionalId = "prof_ayesha_khan",
            professionalUserId = "demo_prof_ayesha",
            professionalName = "Dr. Ayesha Khan",
            category = "Doctor",
            serviceTitle = "Home General Physician Visit",
            city = "Lahore",
            area = "Model Town Block C",
            visitMode = "home",
            scheduledSlot = "Today, 04:30 PM",
            status = "confirmed",
            arrivalOtp = "4821",
            professionalFeePkr = 2500L,
            platformFeePkr = 250L,
            travelFeePkr = 300L,
            totalFeePkr = 3050L,
            paymentMethod = "Cash on Visit",
            paymentStatus = "pending",
            redFlagChecked = true,
            genderPreference = "Female",
            chaperoneRequested = true,
            createdAt = Timestamp.now()
        ),
        AppointmentRecord(
            id = "appt_1002",
            userId = "demo_patient_ali",
            patientName = "Ali Raza",
            patientPhone = "0300-1234567",
            professionalId = "prof_nadia_tariq",
            professionalUserId = "demo_prof_nadia",
            professionalName = "Nadia Tariq, RN",
            category = "Nurse",
            serviceTitle = "Post-Surgery Nursing & Dressing",
            city = "Lahore",
            area = "Model Town Block C",
            visitMode = "home",
            scheduledSlot = "Yesterday, 11:00 AM",
            status = "completed",
            arrivalOtp = "7194",
            professionalFeePkr = 1800L,
            platformFeePkr = 200L,
            travelFeePkr = 250L,
            totalFeePkr = 2250L,
            paymentMethod = "JazzCash (Sim)",
            paymentStatus = "paid",
            redFlagChecked = true,
            genderPreference = "Female",
            chaperoneRequested = false,
            rating = 5.0,
            reviewComment = "Punctual and very caring follow-up.",
            createdAt = Timestamp.now()
        ),
        AppointmentRecord(
            id = "appt_1003",
            userId = "demo_patient_fatima",
            patientName = "Fatima Noor",
            patientPhone = "0333-4455667",
            professionalId = "prof_ayesha_khan",
            professionalUserId = "demo_prof_ayesha",
            professionalName = "Dr. Ayesha Khan",
            category = "Doctor",
            serviceTitle = "Online Video Follow-Up",
            city = "Karachi",
            area = "PECHS Block 2",
            visitMode = "online",
            scheduledSlot = "Today, 06:00 PM",
            status = "pending",
            arrivalOtp = "3309",
            professionalFeePkr = 1500L,
            platformFeePkr = 150L,
            travelFeePkr = 0L,
            totalFeePkr = 1650L,
            paymentMethod = "EasyPaisa (Sim)",
            paymentStatus = "paid",
            redFlagChecked = true,
            genderPreference = "Female",
            chaperoneRequested = false,
            createdAt = Timestamp.now()
        )
    )

    fun payments(): List<PaymentRecord> = listOf(
        PaymentRecord(
            id = "pay_5001",
            userId = "demo_patient_ali",
            appointmentId = "appt_1002",
            patientName = "Ali Raza",
            professionalName = "Nadia Tariq, RN",
            amountPkr = 2250L,
            platformFeePkr = 200L,
            method = "JazzCash (Simulated)",
            status = "paid",
            receiptNo = "HC-RCP-5001"
        ),
        PaymentRecord(
            id = "pay_5002",
            userId = "demo_patient_fatima",
            appointmentId = "appt_1003",
            patientName = "Fatima Noor",
            professionalName = "Dr. Ayesha Khan",
            amountPkr = 1650L,
            platformFeePkr = 150L,
            method = "EasyPaisa (Simulated)",
            status = "paid",
            receiptNo = "HC-RCP-5002"
        ),
        PaymentRecord(
            id = "pay_5003",
            userId = "demo_patient_ali",
            appointmentId = "appt_1001",
            patientName = "Ali Raza",
            professionalName = "Dr. Ayesha Khan",
            amountPkr = 3050L,
            platformFeePkr = 250L,
            method = "Cash on Visit (Simulated)",
            status = "pending",
            receiptNo = "HC-RCP-5003"
        )
    )

    fun complaints(): List<ComplaintTicket> = listOf(
        ComplaintTicket(
            id = "cmp_1041",
            userId = "demo_patient_ali",
            referenceNo = "HC-CMP-1041",
            reporterName = "Ali Raza",
            reporterRole = "patient",
            subject = "Delay in arrival notification",
            description = "Professional reached on time, but SMS notification arrived 10 minutes late.",
            category = "Tracking / OTP",
            status = "open",
            assignedTo = "Support Lead (Demo)",
            adminReply = ""
        ),
        ComplaintTicket(
            id = "cmp_1042",
            userId = "demo_prof_ayesha",
            referenceNo = "HC-CMP-1042",
            reporterName = "Dr. Ayesha Khan",
            reporterRole = "professional",
            subject = "Simulated travel fee zone check",
            description = "Requesting review of DHA Phase 6 travel fee band in Lahore.",
            category = "Payments Fairness",
            status = "assigned",
            assignedTo = "Ops Reviewer (Demo)",
            adminReply = "Under review for Phase 1 fee table."
        )
    )

    fun notifications(): List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif_1",
            userId = "all",
            targetSegment = "all",
            channel = "Push",
            title = "Prototype Safety Notice",
            body = "HOMIGO CARE is a prototype platform. For emergencies, always call 1122 directly.",
            read = false
        ),
        NotificationItem(
            id = "notif_2",
            userId = "demo_prof_sara",
            targetSegment = "professionals",
            channel = "WhatsApp",
            title = "Application Received (Pending)",
            body = "Dr. Sara Malik, your demo credentials are in the Admin Approval Queue.",
            read = false
        )
    )

    fun contentPages(): List<ContentPage> = listOf(
        ContentPage(
            id = "page_faq",
            slug = "faq",
            titleEn = "Frequently Asked Questions",
            titleUrdu = "عام سوالات",
            bodyEn = "1. Is HOMIGO CARE an emergency ambulance service? No. Call Rescue 1122 for emergencies.\n2. Are payments real in this prototype? No, all fees and receipts are clearly labelled simulated.",
            bodyRomanUrdu = "1. Kya HOMIGO CARE emergency service hai? Nahi, emergency me 1122 call karein.\n2. Kya payments asli hain? Nahi, prototype me sab fees simulated hain.",
            bodyUrdu = "۱۔ کیا ہومیگو کیئر ایمرجنسی سروس ہے؟ نہیں، ایمرجنسی میں ۱۲۲۲ پر کال کریں۔\n۲۔ کیا ادائیگیاں حقیقی ہیں؟ نہیں، اس پروٹوٹائپ میں تمام فیسیں فرضی ہیں۔",
            updatedBy = "admin@homigocare.pk"
        ),
        ContentPage(
            id = "page_help",
            slug = "help",
            titleEn = "Help & Support",
            titleUrdu = "مدد اور سپورٹ",
            bodyEn = "Use the Complaints screen with your Reference No. for follow-ups. For urgent medical crises, dial 1122.",
            bodyRomanUrdu = "Madad ke liye apna Reference No. Complaints screen me darj karein. Emergency me 1122 milayein.",
            bodyUrdu = "مدد کے لیے اپنا ریفرنس نمبر شکایات اسکرین میں درج کریں۔ ایمرجنسی میں ۱۲۲۲ ملائیں۔",
            updatedBy = "admin@homigocare.pk"
        ),
        ContentPage(
            id = "page_about",
            slug = "about",
            titleEn = "About HOMIGO CARE",
            titleUrdu = "ہومیگو کیئر کے بارے میں",
            bodyEn = "HOMIGO CARE (Prototype v6.0) connects families in Lahore, Karachi, Islamabad & Rawalpindi with verified home healthcare professionals.",
            bodyRomanUrdu = "HOMIGO CARE (Prototype v6.0) Pakistan ke bade shehron me ghar par sehat ki sahulat faraham karne ka prototype hai.",
            bodyUrdu = "ہومیگو کیئر پاکستان کے بڑے شہروں میں گھر پر صحت کی سہولیات کا پروٹوٹائپ پلیٹ فارم ہے۔",
            updatedBy = "admin@homigocare.pk"
        ),
        ContentPage(
            id = "page_terms",
            slug = "terms",
            titleEn = "Terms & Safety Rules",
            titleUrdu = "شرائط و ضوابط",
            bodyEn = "Separate explicit consents are required for Terms, Health Data, Location, and Marketing. No algorithm-generated prescriptions.",
            bodyRomanUrdu = "Terms, Health Data, Location aur Marketing ke liye alag alag razamandi zaroori hai.",
            bodyUrdu = "شرائط، ہیلتھ ڈیٹا، لوکیشن اور مارکیٹنگ کے لیے علیحدہ رضامندی ضروری ہے۔",
            updatedBy = "admin@homigocare.pk"
        ),
        ContentPage(
            id = "page_privacy",
            slug = "privacy",
            titleEn = "Privacy & CNIC Masking Policy",
            titleUrdu = "رازداری کی پالیسی",
            bodyEn = "CNIC numbers are always masked in the UI (e.g. 35202-*******-2). No real patient data is stored in this demo.",
            bodyRomanUrdu = "CNIC hamesha mask dikhaya jata hai. Is demo me kisi asli mareez ka data mehfooz nahi kiya jata.",
            bodyUrdu = "شناختی کارڈ ہمیشہ چھپا کر دکھایا جاتا ہے۔ اس ڈیمو میں کسی حقیقی مریض کا ڈیٹا محفوظ نہیں ہے۔",
            updatedBy = "admin@homigocare.pk"
        )
    )

    fun defaultSettings(): AdminIntegrationSettings = AdminIntegrationSettings()

    fun auditLogs(): List<AuditLog> = listOf(
        AuditLog(
            id = "audit_init_1",
            actorUid = "demo_admin_main",
            actorEmail = "admin@homigocare.pk",
            actorRole = "super_admin",
            action = "APPROVE_PROFESSIONAL",
            targetCollection = "professionals",
            targetId = "prof_ayesha_khan",
            reason = "Initial demo verification complete — Verified (demo)",
            details = "Dr. Ayesha Khan approved for Lahore home visits"
        ),
        AuditLog(
            id = "audit_init_2",
            actorUid = "demo_admin_main",
            actorEmail = "admin@homigocare.pk",
            actorRole = "super_admin",
            action = "SEED_DEMO_DATA",
            targetCollection = "appSettings",
            targetId = "demo_mode",
            reason = "Section 11 pitching accounts initialized",
            details = "Patient Demo, Professional Approved, Professional Pending, Admin Demo"
        )
    )

    fun patientProfile(): PatientProfile = PatientProfile(
        id = "demo_patient_ali",
        userId = "demo_patient_ali",
        name = "Ali Raza (Demo Patient)",
        phone = "0300-1234567",
        city = "Lahore",
        area = "Model Town Block C",
        gender = "Male",
        dob = "1992-08-14",
        address = "House 14-B, Model Town Block C, Lahore (Demo Address)",
        emergencyContactName = "Usman Raza (Brother)",
        emergencyContactPhone = "0301-0009911",
        bloodGroup = "O+",
        allergies = "Penicillin (Mild rash)",
        medications = "Vitamin D3 2000 IU daily (patient-entered demo)",
        chronicConditions = "Mild seasonal allergic rhinitis",
        photoUrl = "",
        sharePassportConsent = false,
        consentTerms = true,
        consentHealthData = true,
        consentLocation = true,
        consentMarketing = false
    )

    fun medicalRecords(): List<MedicalRecordItem> = listOf(
        MedicalRecordItem(
            id = "rec_demo_1",
            userId = "demo_patient_ali",
            title = "Complete Blood Count (CBC) Lab Report",
            recordType = "Lab Report",
            doctorOrLabName = "Chughtai Lab Lahore (Demo)",
            recordDate = "2026-11-20",
            notes = "Hb 14.2 g/dL, WBC normal range (Demo sample record)."
        ),
        MedicalRecordItem(
            id = "rec_demo_2",
            userId = "demo_patient_ali",
            title = "Clinician Follow-Up Care Note",
            recordType = "Prescription",
            doctorOrLabName = "Dr. Ayesha Khan (PMC-44109-P)",
            recordDate = "2026-12-02",
            notes = "Signed clinician visit summary & hydration care instructions (no auto-generated Rx)."
        ),
        MedicalRecordItem(
            id = "rec_demo_3",
            userId = "demo_patient_ali",
            title = "Post-Recovery Home Nursing Summary",
            recordType = "Discharge Summary",
            doctorOrLabName = "Nadia Tariq, RN",
            recordDate = "2026-12-05",
            notes = "Dressing clean & dry; vitals stable (Demo record)."
        )
    )

    fun familyMembers(): List<FamilyMemberItem> = listOf(
        FamilyMemberItem(
            id = "fam_demo_1",
            userId = "demo_patient_ali",
            name = "Amna Raza",
            relation = "Mother",
            ageYears = 62L,
            gender = "Female",
            bloodGroup = "B+",
            allergies = "Sulfa drugs",
            consentAuthorized = true
        ),
        FamilyMemberItem(
            id = "fam_demo_2",
            userId = "demo_patient_ali",
            name = "Zainab Ali",
            relation = "Daughter",
            ageYears = 7L,
            gender = "Female",
            bloodGroup = "O+",
            allergies = "None",
            consentAuthorized = true
        )
    )

    fun walletTransactions(): List<WalletTransactionItem> = listOf(
        WalletTransactionItem(
            id = "wtx_demo_1",
            userId = "demo_patient_ali",
            title = "Demo Wallet Pitching Top-Up",
            amountPkr = 10000L,
            txType = "credit",
            method = "JazzCash (Simulated)",
            receiptNo = "HC-WAL-9001"
        ),
        WalletTransactionItem(
            id = "wtx_demo_2",
            userId = "demo_patient_ali",
            title = "Post-Surgery Nursing & Dressing — Nadia Tariq, RN",
            amountPkr = 2250L,
            txType = "simulated_fee",
            method = "JazzCash (Simulated)",
            receiptNo = "HC-RCP-5001"
        ),
        WalletTransactionItem(
            id = "wtx_demo_3",
            userId = "demo_patient_ali",
            title = "Home General Physician Visit — Dr. Ayesha Khan",
            amountPkr = 3050L,
            txType = "debit",
            method = "Cash on Visit (Simulated)",
            receiptNo = "HC-RCP-5003"
        )
    )

    fun patientReviews(): List<PatientReviewItem> = listOf(
        PatientReviewItem(
            id = "rev_demo_1",
            userId = "demo_patient_ali",
            appointmentId = "appt_1002",
            professionalId = "prof_nadia_tariq",
            professionalUserId = "demo_prof_nadia",
            patientName = "Ali Raza",
            rating = 5.0,
            comment = "Punctual and very caring post-op follow-up."
        ),
        PatientReviewItem(
            id = "rev_demo_2",
            userId = "demo_patient_fatima",
            appointmentId = "appt_prev_1",
            professionalId = "prof_ayesha_khan",
            professionalUserId = "demo_prof_ayesha",
            patientName = "Fatima Noor",
            rating = 4.9,
            comment = "Clear explanation in Urdu, respectful home visit."
        ),
        PatientReviewItem(
            id = "rev_demo_3",
            userId = "demo_patient_ali",
            appointmentId = "appt_prev_2",
            professionalId = "prof_ayesha_khan",
            professionalUserId = "demo_prof_ayesha",
            patientName = "Ali Raza",
            rating = 5.0,
            comment = "Thorough vitals review at home with polite guidance.",
            professionalReply = "Thank you Ali! Glad the home follow-up helped."
        )
    )

    fun clinicalNotes(): List<ClinicalNoteItem> = listOf(
        ClinicalNoteItem(
            id = "cnote_demo_1",
            appointmentId = "appt_1001",
            patientUserId = "demo_patient_ali",
            patientName = "Ali Raza",
            professionalId = "prof_ayesha_khan",
            professionalUserId = "demo_prof_ayesha",
            professionalName = "Dr. Ayesha Khan",
            noteType = "visit_summary",
            noteText = "Baseline vitals intake scheduled for home visit. Allergies noted: Penicillin (mild rash). Clinician note only — no automated prescription.",
            signedBy = "Dr. Ayesha Khan (PMC-44109-P)",
            createdAt = Timestamp.now()
        ),
        ClinicalNoteItem(
            id = "cnote_demo_2",
            appointmentId = "appt_1002",
            patientUserId = "demo_patient_ali",
            patientName = "Ali Raza",
            professionalId = "prof_nadia_tariq",
            professionalUserId = "demo_prof_nadia",
            professionalName = "Nadia Tariq, RN",
            noteType = "visit_summary",
            noteText = "Post-surgery sterile dressing completed; wound clean and dry, vitals stable.",
            signedBy = "Nadia Tariq, RN (PNC-88412)",
            createdAt = Timestamp.now()
        )
    )

    fun availabilitySlots(): List<AvailabilitySlotItem> = listOf(
        AvailabilitySlotItem(
            id = "slot_prof_ayesha_khan",
            professionalId = "prof_ayesha_khan",
            userId = "demo_prof_ayesha",
            timeSlots = listOf("09:30 AM", "11:30 AM", "02:30 PM", "04:30 PM", "06:00 PM"),
            leaveDates = listOf("2026-12-25 (Gazetted Holiday)"),
            serviceAreas = listOf("Gulberg III", "Model Town", "DHA Phase 5", "Garden Town"),
            homeVisitEnabled = true,
            onlineEnabled = true,
            availableToday = true
        ),
        AvailabilitySlotItem(
            id = "slot_prof_sara_malik",
            professionalId = "prof_sara_malik",
            userId = "demo_prof_sara",
            timeSlots = listOf("10:00 AM", "01:00 PM", "05:00 PM"),
            leaveDates = emptyList(),
            serviceAreas = listOf("DHA Phase 5", "Cantt Lahore"),
            homeVisitEnabled = true,
            onlineEnabled = true,
            availableToday = true
        )
    )

    fun professionalEarnings(): List<ProfessionalEarningItem> = listOf(
        ProfessionalEarningItem(
            id = "earn_demo_1",
            userId = "demo_prof_ayesha",
            professionalId = "prof_ayesha_khan",
            appointmentId = "appt_prev_1",
            patientName = "Fatima Noor",
            serviceTitle = "Home General Physician Visit",
            grossPkr = 2750L,
            platformFeePkr = 250L,
            netEarningPkr = 2500L,
            status = "available",
            receiptNo = "HC-ERN-4101",
            createdAt = Timestamp.now()
        ),
        ProfessionalEarningItem(
            id = "earn_demo_2",
            userId = "demo_prof_ayesha",
            professionalId = "prof_ayesha_khan",
            appointmentId = "appt_1003",
            patientName = "Fatima Noor",
            serviceTitle = "Online Video Follow-Up",
            grossPkr = 1650L,
            platformFeePkr = 150L,
            netEarningPkr = 1500L,
            status = "pending",
            receiptNo = "HC-ERN-4102",
            createdAt = Timestamp.now()
        ),
        ProfessionalEarningItem(
            id = "earn_demo_3",
            userId = "demo_prof_ayesha",
            professionalId = "prof_ayesha_khan",
            appointmentId = "appt_1001",
            patientName = "Ali Raza",
            serviceTitle = "Home General Physician Visit",
            grossPkr = 3050L,
            platformFeePkr = 250L,
            netEarningPkr = 2800L,
            status = "pending",
            receiptNo = "HC-ERN-4103",
            createdAt = Timestamp.now()
        )
    )

    fun withdrawalRequests(): List<WithdrawalRequestItem> = listOf(
        WithdrawalRequestItem(
            id = "wdr_demo_1",
            userId = "demo_prof_ayesha",
            professionalId = "prof_ayesha_khan",
            professionalName = "Dr. Ayesha Khan",
            amountPkr = 2500L,
            method = "JazzCash (Simulated)",
            accountTitle = "Ayesha Khan",
            maskedAccountNo = "0301-***4321",
            status = "processed_demo",
            referenceNo = "HC-WDR-8801",
            createdAt = Timestamp.now()
        )
    )
}

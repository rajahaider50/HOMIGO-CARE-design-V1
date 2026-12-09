const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "aunabbas42201@gmail.com";
const ADMIN_UID = "admin_bootstrapped_1";
const PATIENT_UID = "patient_ali_1";
const OTHER_UID = "patient_bob_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function unverifiedAdminSpoofDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").get());
  await assertFails(unauth.collection("appSettings").get());
  await assertFails(unauth.collection("auditLogs").get());
  await assertFails(
    unauth.collection("professionals").doc("prof_1").set({
      userId: PATIENT_UID,
      name: "Dr Fake",
      category: "Doctor",
      city: "Lahore",
      approvalStatus: "approved",
      feePkr: 2000,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing with email_verified=false cannot access admin collections", async () => {
  const spoof = unverifiedAdminSpoofDb();
  await assertFails(spoof.collection("appSettings").get());
  await assertFails(spoof.collection("auditLogs").get());
  await assertFails(
    spoof.collection("categories").doc("cat_doc").set({
      name: "Doctor",
      iconKey: "medical_services",
      active: true,
      sortOrder: 1,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Patient cannot self-assign admin role or read appSettings / auditLogs", async () => {
  const patientDb = testEnv.authenticatedContext(PATIENT_UID).firestore();
  await assertFails(
    patientDb.collection("users").doc(PATIENT_UID).set({
      userId: PATIENT_UID,
      name: "Ali Raza",
      role: "admin",
      status: "active",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(patientDb.collection("appSettings").get());
  await assertFails(patientDb.collection("auditLogs").get());

  // Valid patient self-registration succeeds
  await assertSucceeds(
    patientDb.collection("users").doc(PATIENT_UID).set({
      userId: PATIENT_UID,
      name: "Ali Raza",
      role: "patient",
      status: "active",
      city: "Lahore",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Bootstrapped Admin can seed, approve professional, write create-only audit log, and update appSettings", async () => {
  const db = adminDb();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    db.collection("professionals").doc("prof_sara").set({
      userId: "prof_user_sara",
      name: "Dr. Sara Malik",
      category: "Doctor",
      speciality: "General Physician",
      city: "Lahore",
      area: "DHA Phase 5",
      gender: "Female",
      languages: ["English", "Urdu"],
      licenceNo: "PMC-98412-P",
      maskedCnic: "35202-*******-4",
      experienceYears: 6,
      feePkr: 2500,
      rating: 4.8,
      reviewCount: 12,
      approvalStatus: "pending",
      verificationBadge: "Pending",
      homeVisitEnabled: true,
      onlineEnabled: true,
      availabilityToday: true,
      bio: "MBBS general physician",
      photoUrl: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("professionals").doc("prof_sara").update({
      approvalStatus: "approved",
      verificationBadge: "Verified (demo)",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    db.collection("appSettings").doc("whatsapp").set({
      settingKey: "whatsapp",
      updatedBy: ADMIN_EMAIL,
      values: { enabled: true, phoneNumber: "+923001234567" },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("auditLogs").doc("audit_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      actorRole: "super_admin",
      action: "APPROVE_PROFESSIONAL",
      targetCollection: "professionals",
      targetId: "prof_sara",
      reason: "Documents verified against demo checklist",
      createdAt: ts,
    })
  );

  // auditLogs are strictly create-only even for Admin
  await assertFails(
    db.collection("auditLogs").doc("audit_1").update({ reason: "Tampered" })
  );
  await assertFails(db.collection("auditLogs").doc("audit_1").delete());
});

test("Patient PII isolation: Bob cannot read Ali's appointment or user doc", async () => {
  const db = adminDb();
  const ts = new Date(Date.now() - 5000);
  await assertSucceeds(
    db.collection("appointments").doc("appt_1").set({
      userId: PATIENT_UID,
      patientName: "Ali Raza",
      professionalId: "prof_ayesha",
      professionalName: "Dr. Ayesha Khan",
      serviceTitle: "Home Physician Visit",
      city: "Lahore",
      status: "confirmed",
      totalFeePkr: 2800,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(bobDb.collection("appointments").doc("appt_1").get());
  await assertFails(bobDb.collection("appointments").get());

  const aliDb = testEnv.authenticatedContext(PATIENT_UID).firestore();
  await assertSucceeds(
    aliDb.collection("appointments").where("userId", "==", PATIENT_UID).get()
  );
});

test("Patient Health Passport, Medical Records & Family isolation enforced", async () => {
  const aliDb = testEnv.authenticatedContext(PATIENT_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliDb.collection("patients").doc(PATIENT_UID).set({
      userId: PATIENT_UID,
      name: "Ali Raza",
      phone: "0300-1234567",
      city: "Lahore",
      bloodGroup: "O+",
      allergies: "Penicillin",
      consentTerms: true,
      consentHealthData: true,
      consentLocation: false,
      consentMarketing: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliDb.collection("medicalRecords").doc("rec_1").set({
      userId: PATIENT_UID,
      title: "CBC Lab Report",
      recordType: "Lab Report",
      doctorOrLabName: "Chughtai Lab (Demo)",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliDb.collection("familyMembers").doc("fam_1").set({
      userId: PATIENT_UID,
      name: "Amna Raza",
      relation: "Mother",
      ageYears: 58,
      consentAuthorized: true,
      createdAt: ts,
    })
  );

  // Bob cannot read or hijack Ali's Health Passport, medical records, or family members
  await assertFails(bobDb.collection("patients").doc(PATIENT_UID).get());
  await assertFails(bobDb.collection("medicalRecords").doc("rec_1").get());
  await assertFails(bobDb.collection("familyMembers").doc("fam_1").get());
});

test("Professional cannot self-approve; clinicalNotes are immutable; earnings/withdrawals isolated", async () => {
  const proUid = "prof_user_ayesha";
  const otherProUid = "prof_user_other";
  const proDb = testEnv.authenticatedContext(proUid).firestore();
  const otherProDb = testEnv.authenticatedContext(otherProUid).firestore();
  const ts = new Date(Date.now() - 5000);

  // Cannot self-create as approved
  await assertFails(
    proDb.collection("professionals").doc("prof_ayesha_new").set({
      userId: proUid,
      name: "Dr. Ayesha Khan",
      category: "Doctor",
      city: "Lahore",
      approvalStatus: "approved",
      feePkr: 2500,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid pending registration succeeds
  await assertSucceeds(
    proDb.collection("professionals").doc("prof_ayesha_new").set({
      userId: proUid,
      name: "Dr. Ayesha Khan",
      category: "Doctor",
      city: "Lahore",
      approvalStatus: "pending",
      feePkr: 2500,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create immutable clinical note succeeds
  await assertSucceeds(
    proDb.collection("clinicalNotes").doc("note_1").set({
      appointmentId: "appt_1001",
      patientUserId: PATIENT_UID,
      patientName: "Ali Raza",
      professionalId: "prof_ayesha_new",
      professionalUserId: proUid,
      professionalName: "Dr. Ayesha Khan",
      noteType: "visit_summary",
      noteText: "Vitals BP 120/80, afebrile. Home care instructions discussed.",
      signedBy: "Dr. Ayesha Khan",
      createdAt: ts,
    })
  );

  // Clinical note cannot be updated or deleted (must use addendum)
  await assertFails(
    proDb.collection("clinicalNotes").doc("note_1").update({ noteText: "Altered" })
  );
  await assertFails(proDb.collection("clinicalNotes").doc("note_1").delete());

  // Patient can read their own clinical note, another user cannot
  const aliDb = testEnv.authenticatedContext(PATIENT_UID).firestore();
  await assertSucceeds(aliDb.collection("clinicalNotes").doc("note_1").get());
  await assertFails(otherProDb.collection("clinicalNotes").doc("note_1").get());

  // Withdrawal & earning isolation
  await assertSucceeds(
    proDb.collection("withdrawals").doc("wd_1").set({
      userId: proUid,
      professionalId: "prof_ayesha_new",
      professionalName: "Dr. Ayesha Khan",
      amountPkr: 2000,
      method: "JazzCash (Sim)",
      accountTitle: "Ayesha Khan",
      maskedAccountNo: "0301-***4321",
      status: "pending",
      referenceNo: "HC-WDR-9001",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(otherProDb.collection("withdrawals").doc("wd_1").get());
});



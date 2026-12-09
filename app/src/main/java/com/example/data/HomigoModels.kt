/**
 * HOMIGO CARE — Domain Models (1:1 Parity with firestore.rules & firebase-blueprint.json)
 * Technology: Kotlin data classes with @Keep, @IgnoreExtraProperties, @DocumentId, @ServerTimestamp
 */
package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val shortLabel: String, val displayName: String) {
    ENGLISH("EN", "English"),
    ROMAN_URDU("Roman", "Roman Urdu"),
    URDU_NASTALIQ("اردو", "اردو (RTL)")
}

enum class AppPortalMode {
    AUTH_SELECT,
    ADMIN_PANEL,
    PATIENT_APP,
    PROFESSIONAL_APP
}

enum class AdminDestination(val route: String) {
    DASHBOARD("dashboard"),
    APPROVALS("approvals"),
    USERS("users"),
    APPOINTMENTS("appointments"),
    SERVICES("services"),
    PAYMENTS("payments"),
    COMPLAINTS("complaints"),
    NOTIFICATIONS("notifications"),
    CONTENT("content"),
    SETTINGS("settings"),
    AUDIT_LOGS("audit_logs"),
    PUBLIC_WEBSITE("public_website"),
    CHECKLIST_DEMO("checklist_demo")
}

enum class PatientDestination(val route: String) {
    SPLASH("pa_01_splash"),
    LANGUAGE("pa_02_language"),
    LOGIN_OTP("pa_03_login_otp"),
    REGISTER("pa_04_register"),
    HOME("pa_05_home"),
    CATEGORIES("pa_06_categories"),
    DOCTOR_LIST("pa_07_doctor_list"),
    DOCTOR_DETAIL("pa_08_doctor_detail"),
    BOOKING_FLOW("pa_09_booking_flow"),
    MY_BOOKINGS("pa_10_my_bookings"),
    TRACKING("pa_11_tracking"),
    HEALTH_PASSPORT("pa_12_health_passport"),
    MEDICAL_RECORDS("pa_13_medical_records"),
    FAMILY("pa_14_family"),
    WALLET("pa_15_wallet"),
    NOTIFICATIONS("pa_16_notifications"),
    PROFILE_SETTINGS("pa_17_profile_settings"),
    HELP_FAQ("pa_18_help_faq"),
    EMERGENCY("pa_19_emergency")
}

enum class ProfessionalDestination(val route: String) {
    SPLASH("pr_01_splash"),
    LANGUAGE("pr_01_language"),
    LOGIN_OTP("pr_01_login_otp"),
    REGISTER_5STEP("pr_02_register_5step"),
    PENDING_APPROVAL("pr_03_pending_approval"),
    DASHBOARD("pr_04_dashboard"),
    APPOINTMENTS("pr_05_appointments"),
    APPOINTMENT_DETAIL("pr_06_appointment_detail"),
    PATIENTS("pr_07_patients"),
    SCHEDULE("pr_08_schedule"),
    EARNINGS("pr_09_earnings"),
    PROFILE_DOCS("pr_10_profile_docs"),
    REVIEWS("pr_11_reviews"),
    MORE_HUB("pr_12_notifications_settings_help")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "patient",
    val adminSubRole: String = "none",
    val city: String = "Lahore",
    val status: String = "active",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProfessionalProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Doctor",
    val speciality: String = "",
    val city: String = "Lahore",
    val area: String = "",
    val gender: String = "Female",
    val languages: List<String> = listOf("English", "Urdu"),
    val licenceNo: String = "",
    val maskedCnic: String = "",
    val experienceYears: Long = 0L,
    val feePkr: Long = 0L,
    val rating: Double = 0.0,
    val reviewCount: Long = 0L,
    val approvalStatus: String = "pending",
    val verificationBadge: String = "Pending",
    val homeVisitEnabled: Boolean = true,
    val onlineEnabled: Boolean = true,
    val availabilityToday: Boolean = true,
    val bio: String = "",
    val photoUrl: String = "",
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProfessionalDocument(
    @DocumentId val id: String = "",
    val professionalId: String = "",
    val userId: String = "",
    val docType: String = "Licence",
    val title: String = "",
    val cloudinaryUrl: String = "",
    val status: String = "pending",
    val reviewNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconKey: String = "medical_services",
    val description: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HealthcareService(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val title: String = "",
    val description: String = "",
    val minFeePkr: Long = 1000L,
    val maxFeePkr: Long = 3500L,
    val platformFeePkr: Long = 200L,
    val travelFeePkr: Long = 300L,
    val imageUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppointmentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val professionalId: String = "",
    val professionalUserId: String = "",
    val professionalName: String = "",
    val category: String = "Doctor",
    val serviceTitle: String = "",
    val city: String = "Lahore",
    val area: String = "",
    val visitMode: String = "home",
    val scheduledSlot: String = "",
    val status: String = "pending",
    val arrivalOtp: String = "4821",
    val professionalFeePkr: Long = 2000L,
    val platformFeePkr: Long = 200L,
    val travelFeePkr: Long = 300L,
    val totalFeePkr: Long = 2500L,
    val paymentMethod: String = "Cash on Visit",
    val paymentStatus: String = "pending",
    val redFlagChecked: Boolean = true,
    val genderPreference: String = "Any",
    val chaperoneRequested: Boolean = false,
    val reason: String = "",
    val rating: Double = 0.0,
    val reviewComment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val appointmentId: String = "",
    val patientName: String = "",
    val professionalName: String = "",
    val amountPkr: Long = 0L,
    val platformFeePkr: Long = 0L,
    val method: String = "Cash on Visit",
    val status: String = "pending",
    val receiptNo: String = "",
    val refundReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ComplaintTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceNo: String = "",
    val reporterName: String = "",
    val reporterRole: String = "patient",
    val subject: String = "",
    val description: String = "",
    val category: String = "Service",
    val status: String = "open",
    val assignedTo: String = "",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "all",
    val targetSegment: String = "all",
    val channel: String = "Push",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentPage(
    @DocumentId val id: String = "",
    val slug: String = "",
    val titleEn: String = "",
    val titleUrdu: String = "",
    val bodyEn: String = "",
    val bodyRomanUrdu: String = "",
    val bodyUrdu: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSetting(
    @DocumentId val id: String = "",
    val settingKey: String = "",
    val updatedBy: String = "",
    val values: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actorRole: String = "super_admin",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AdminIntegrationSettings(
    // Firebase Config (stored in appSettings/firebase, never hardcoded)
    val firebaseApiKey: String = "",
    val firebaseProjectId: String = "",
    val firebaseAuthDomain: String = "",
    val firebaseDatabaseUrl: String = "",
    // Cloudinary
    val cloudinaryCloudName: String = "",
    val cloudinaryUploadPreset: String = "",
    val cloudinaryFolder: String = "homigo_care_demo",
    // EmailJS
    val emailJsServiceId: String = "",
    val emailJsTemplateId: String = "",
    val emailJsPublicKey: String = "",
    // WhatsApp Private Server (whatsapp-otp.bot-keep.xyz)
    val whatsappApiUrl: String = "https://whatsapp-otp.bot-keep.xyz",
    val whatsappSendPath: String = "/api/v1/send-otp",
    val whatsappVerifyPath: String = "/api/v1/verify-otp",
    val whatsappApiKey: String = "",
    val whatsappPhoneNumber: String = "923495031007",
    val whatsappTemplate: String = "Your HOMIGO CARE verification OTP is {{otp}}.",
    val whatsappOtpLifetimeSec: Int = 300,
    val whatsappResendCooldownSec: Int = 60,
    val whatsappEnabled: Boolean = true,
    val emailFallbackEnabled: Boolean = true,
    val demoOtpEnabled: Boolean = true,
    // Demo Mode & Roles
    val demoSampleDataEnabled: Boolean = true,
    val demoOtpVisibleInUi: Boolean = true,
    val activeAdminRole: String = "super_admin",
    val allowProfessionalReviewReply: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class PatientProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val city: String = "Lahore",
    val area: String = "Model Town",
    val gender: String = "Male",
    val dob: String = "1994-05-12",
    val address: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val bloodGroup: String = "O+",
    val allergies: String = "None reported",
    val medications: String = "None",
    val chronicConditions: String = "None",
    val photoUrl: String = "",
    val sharePassportConsent: Boolean = false,
    val consentTerms: Boolean = false,
    val consentHealthData: Boolean = false,
    val consentLocation: Boolean = false,
    val consentMarketing: Boolean = false,
    val deleteRequested: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicalRecordItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val recordType: String = "Lab Report",
    val doctorOrLabName: String = "",
    val recordDate: String = "",
    val notes: String = "",
    val imageUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMemberItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val relation: String = "Mother",
    val ageYears: Long = 50L,
    val gender: String = "Female",
    val bloodGroup: String = "B+",
    val allergies: String = "None",
    val consentAuthorized: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransactionItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amountPkr: Long = 0L,
    val txType: String = "simulated_fee",
    val method: String = "Cash on Visit",
    val receiptNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PatientReviewItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val appointmentId: String = "",
    val professionalId: String = "",
    val professionalUserId: String = "",
    val patientName: String = "",
    val rating: Double = 5.0,
    val comment: String = "",
    val professionalReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClinicalNoteItem(
    @DocumentId val id: String = "",
    val appointmentId: String = "",
    val patientUserId: String = "",
    val patientName: String = "",
    val professionalId: String = "",
    val professionalUserId: String = "",
    val professionalName: String = "",
    val noteType: String = "visit_summary", // visit_summary / addendum
    val parentNoteId: String = "",
    val noteText: String = "",
    val signedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AvailabilitySlotItem(
    @DocumentId val id: String = "",
    val professionalId: String = "",
    val userId: String = "",
    val timeSlots: List<String> = listOf("09:00 AM", "11:00 AM", "02:30 PM", "04:30 PM", "06:00 PM"),
    val leaveDates: List<String> = emptyList(),
    val serviceAreas: List<String> = listOf("Gulberg III", "Model Town", "DHA Phase 5"),
    val homeVisitEnabled: Boolean = true,
    val onlineEnabled: Boolean = true,
    val availableToday: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProfessionalEarningItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val professionalId: String = "",
    val appointmentId: String = "",
    val patientName: String = "",
    val serviceTitle: String = "",
    val grossPkr: Long = 0L,
    val platformFeePkr: Long = 0L,
    val netEarningPkr: Long = 0L,
    val status: String = "available", // pending / available / withdrawn
    val receiptNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequestItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val professionalId: String = "",
    val professionalName: String = "",
    val amountPkr: Long = 0L,
    val method: String = "JazzCash (Simulated)",
    val accountTitle: String = "",
    val maskedAccountNo: String = "",
    val status: String = "pending", // pending / processed_demo / rejected
    val referenceNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

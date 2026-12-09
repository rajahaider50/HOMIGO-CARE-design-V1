/**
 * HOMIGO CARE — Professional App ViewModel (Screens PR-01 to PR-12)
 * Technology: Kotlin / AndroidX ViewModel / StateFlow / WhatsAppOtpService
 */
package com.example.ui.professional

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppointmentRecord
import com.example.data.AvailabilitySlotItem
import com.example.data.DemoSeedData
import com.example.data.PatientReviewItem
import com.example.data.ProfessionalDestination
import com.example.data.ProfessionalDocument
import com.example.data.ProfessionalProfile
import com.example.data.ProfessionalRepository
import com.example.data.ProfessionalWorkspaceSnapshot
import com.example.data.WhatsAppOtpResult
import com.example.data.WhatsAppOtpService
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProApptTab(val label: String) {
    TODAY("Today"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    ALL("All")
}

class ProfessionalViewModel(
    private val repository: ProfessionalRepository,
    private val sessionKey: String,
    private val isLiveMode: Boolean,
    skipOnboarding: Boolean = false
) : ViewModel() {

    private val initialDest = if (skipOnboarding) {
        ProfessionalDestination.DASHBOARD
    } else {
        ProfessionalDestination.SPLASH
    }

    private val _destination = MutableStateFlow(initialDest)
    val destination: StateFlow<ProfessionalDestination> = _destination.asStateFlow()

    private val backStack = mutableListOf<ProfessionalDestination>()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _selectedAppointmentId = MutableStateFlow("appt_1001")
    val selectedAppointmentId: StateFlow<String> = _selectedAppointmentId.asStateFlow()

    private val _apptTab = MutableStateFlow(ProApptTab.ALL)
    val apptTab: StateFlow<ProApptTab> = _apptTab.asStateFlow()

    private val _apptQuery = MutableStateFlow("")
    val apptQuery: StateFlow<String> = _apptQuery.asStateFlow()

    // WhatsApp OTP Login state
    private val _otpLoading = MutableStateFlow(false)
    val otpLoading: StateFlow<Boolean> = _otpLoading.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _otpCooldown = MutableStateFlow(0)
    val otpCooldown: StateFlow<Int> = _otpCooldown.asStateFlow()

    private val _otpResult = MutableStateFlow<WhatsAppOtpResult?>(null)
    val otpResult: StateFlow<WhatsAppOtpResult?> = _otpResult.asStateFlow()

    private var cooldownJob: Job? = null

    val snapshot: StateFlow<ProfessionalWorkspaceSnapshot> = buildSnapshotFlow()
        .catch { e ->
            val firestoreErr = generateSequence(e) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreErr == null && e is CancellationException) throw e
            Log.e("ProfessionalVM", "Snapshot stream error: ${e.message}", e)
            _statusBanner.value = "Sync note: ${firestoreErr?.localizedMessage ?: e.localizedMessage ?: "Using cached prototype data"}"
            emit(demoSnapshotFrom(repository.sharedDemoState.value, repository.personalDemoState.value))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = demoSnapshotFrom(repository.sharedDemoState.value, repository.personalDemoState.value)
        )

    private fun demoSnapshotFrom(
        shared: com.example.data.AdminDashboardSnapshot,
        personal: com.example.data.ProfessionalPersonalDemoState
    ): ProfessionalWorkspaceSnapshot {
        val activeUid = personal.activeDemoUserId
        val prof = shared.professionals.firstOrNull { it.userId == activeUid }
            ?: shared.professionals.firstOrNull { it.id == "prof_ayesha_khan" }
        val profId = prof?.id ?: "prof_ayesha_khan"
        val docs = shared.documents.filter { it.userId == activeUid || it.professionalId == profId }
        val appts = shared.appointments.filter {
            it.professionalUserId == activeUid || it.professionalId == profId
        }
        val notes = personal.clinicalNotes.filter {
            it.professionalUserId == activeUid || it.professionalId == profId
        }
        val slot = personal.availabilitySlots.firstOrNull {
            it.userId == activeUid || it.professionalId == profId
        } ?: AvailabilitySlotItem(
            professionalId = profId,
            userId = activeUid,
            homeVisitEnabled = prof?.homeVisitEnabled ?: true,
            onlineEnabled = prof?.onlineEnabled ?: true,
            availableToday = prof?.availabilityToday ?: true
        )
        val earnings = personal.earnings.filter { it.userId == activeUid || it.professionalId == profId }
        val withdrawals = personal.withdrawals.filter { it.userId == activeUid || it.professionalId == profId }
        val reviews = personal.reviews.filter { it.professionalUserId == activeUid || it.professionalId == profId }
        val notifs = shared.notifications.filter {
            it.targetSegment in listOf("all", "professionals") || it.userId == activeUid || it.userId == profId
        }
        val complaints = shared.complaints.filter { it.userId == activeUid }

        return ProfessionalWorkspaceSnapshot(
            profile = prof,
            documents = docs,
            appointments = appts,
            clinicalNotes = notes,
            availability = slot,
            earnings = earnings,
            withdrawals = withdrawals,
            reviews = reviews,
            notifications = notifs,
            complaints = complaints,
            contentPages = shared.contentPages,
            settings = shared.settings
        )
    }

    private fun buildSnapshotFlow(): Flow<ProfessionalWorkspaceSnapshot> {
        if (!isLiveMode) {
            return combine(repository.sharedDemoState, repository.personalDemoState) { shared, personal ->
                demoSnapshotFrom(shared, personal)
            }
        }
        val uid = repository.currentUid(true)
        val tierA = combine(
            repository.observeMyProfileLive(),
            repository.observeMyDocumentsLive(),
            repository.observeMyAppointmentsLive(),
            repository.observeMyClinicalNotesLive(),
            repository.observeMyAvailabilityLive()
        ) { profiles, docs, appts, notes, slots ->
            LiveProPartA(profiles.firstOrNull(), docs, appts, notes, slots.firstOrNull())
        }
        val tierB = combine(
            repository.observeMyEarningsLive(),
            repository.observeMyWithdrawalsLive(),
            repository.observeMyReviewsLive(),
            repository.observeAllNotificationsLive(),
            repository.observeMyComplaintsLive()
        ) { earnings, withdrawals, reviews, notifs, complaints ->
            LiveProPartB(earnings, withdrawals, reviews, notifs, complaints)
        }
        return combine(tierA, tierB, repository.observeContentPagesLive()) { a, b, pages ->
            val prof = a.profile
            ProfessionalWorkspaceSnapshot(
                profile = prof,
                documents = a.docs,
                appointments = a.appts,
                clinicalNotes = a.notes,
                availability = a.slot ?: AvailabilitySlotItem(
                    professionalId = prof?.id ?: "",
                    userId = uid,
                    homeVisitEnabled = prof?.homeVisitEnabled ?: true,
                    onlineEnabled = prof?.onlineEnabled ?: true,
                    availableToday = prof?.availabilityToday ?: true
                ),
                earnings = b.earnings,
                withdrawals = b.withdrawals,
                reviews = b.reviews,
                notifications = b.notifs,
                complaints = b.complaints,
                contentPages = pages,
                settings = DemoSeedData.defaultSettings()
            )
        }
    }

    private data class LiveProPartA(
        val profile: ProfessionalProfile?,
        val docs: List<ProfessionalDocument>,
        val appts: List<AppointmentRecord>,
        val notes: List<com.example.data.ClinicalNoteItem>,
        val slot: AvailabilitySlotItem?
    )

    private data class LiveProPartB(
        val earnings: List<com.example.data.ProfessionalEarningItem>,
        val withdrawals: List<com.example.data.WithdrawalRequestItem>,
        val reviews: List<PatientReviewItem>,
        val notifs: List<com.example.data.NotificationItem>,
        val complaints: List<com.example.data.ComplaintTicket>
    )

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun setApptTab(tab: ProApptTab) {
        _apptTab.value = tab
    }

    fun setApptQuery(query: String) {
        _apptQuery.value = query
    }

    fun navigate(dest: ProfessionalDestination, addToBackStack: Boolean = true) {
        val current = _destination.value
        if (current == dest) return
        val prof = snapshot.value.profile
        val isApproved = prof?.approvalStatus == "approved"
        val restrictedScreens = setOf(
            ProfessionalDestination.DASHBOARD,
            ProfessionalDestination.APPOINTMENTS,
            ProfessionalDestination.APPOINTMENT_DETAIL,
            ProfessionalDestination.PATIENTS,
            ProfessionalDestination.SCHEDULE,
            ProfessionalDestination.EARNINGS,
            ProfessionalDestination.REVIEWS
        )
        val resolvedDest = if (dest in restrictedScreens && !isApproved) {
            if (prof == null) ProfessionalDestination.REGISTER_5STEP
            else ProfessionalDestination.PENDING_APPROVAL
        } else dest

        if (addToBackStack && current !in setOf(
                ProfessionalDestination.SPLASH,
                ProfessionalDestination.LANGUAGE,
                ProfessionalDestination.LOGIN_OTP
            )
        ) {
            backStack.add(current)
        }
        _destination.value = resolvedDest
    }

    fun navigateRootTab(dest: ProfessionalDestination) {
        backStack.clear()
        navigate(dest, addToBackStack = false)
    }

    fun canNavigateBack(): Boolean = backStack.isNotEmpty() || _destination.value !in setOf(
        ProfessionalDestination.SPLASH,
        ProfessionalDestination.LANGUAGE,
        ProfessionalDestination.DASHBOARD,
        ProfessionalDestination.PENDING_APPROVAL
    )

    fun navigateBack() {
        if (backStack.isNotEmpty()) {
            _destination.value = backStack.removeAt(backStack.lastIndex)
        } else {
            val isApproved = snapshot.value.profile?.approvalStatus == "approved"
            _destination.value = if (isApproved) {
                ProfessionalDestination.DASHBOARD
            } else {
                ProfessionalDestination.PENDING_APPROVAL
            }
        }
    }

    fun openAppointmentDetail(apptId: String) {
        _selectedAppointmentId.value = apptId
        navigate(ProfessionalDestination.APPOINTMENT_DETAIL)
    }

    fun filteredAppointments(): List<AppointmentRecord> {
        val tab = _apptTab.value
        val q = _apptQuery.value.trim().lowercase()
        return snapshot.value.appointments.filter { a ->
            val matchesTab = when (tab) {
                ProApptTab.TODAY -> a.scheduledSlot.contains("Today", ignoreCase = true) && a.status != "cancelled"
                ProApptTab.UPCOMING -> a.status in listOf("pending", "confirmed", "on_way", "arrived", "in_progress")
                ProApptTab.COMPLETED -> a.status == "completed"
                ProApptTab.CANCELLED -> a.status == "cancelled"
                ProApptTab.ALL -> true
            }
            val matchesQuery = q.isBlank() ||
                a.patientName.lowercase().contains(q) ||
                a.serviceTitle.lowercase().contains(q) ||
                a.area.lowercase().contains(q) ||
                a.city.lowercase().contains(q) ||
                a.id.lowercase().contains(q)
            matchesTab && matchesQuery
        }
    }

    // --- Section 11 Demo Account Switchers ---
    fun enterDemoProfessionalAccount(demoUserId: String) {
        if (!isLiveMode) {
            repository.selectDemoAccount(demoUserId)
        }
        val prof = repository.sharedDemoState.value.professionals.firstOrNull { it.userId == demoUserId }
        val target = if (prof?.approvalStatus == "approved") {
            ProfessionalDestination.DASHBOARD
        } else {
            ProfessionalDestination.PENDING_APPROVAL
        }
        backStack.clear()
        _destination.value = target
        _statusBanner.value = "Signed in as ${prof?.name ?: "Demo Professional"} (${prof?.approvalStatus ?: "pending"})"
    }

    fun sendProLoginOtp(phone: String) {
        val cfg = snapshot.value.settings
        _otpLoading.value = true
        viewModelScope.launch {
            val res = WhatsAppOtpService.sendOtp(cfg, phone)
            _otpLoading.value = false
            _otpResult.value = res
            if (res.success) {
                _otpSent.value = true
                startCooldown(cfg.whatsappResendCooldownSec.coerceAtLeast(10))
            }
            _statusBanner.value = res.message
        }
    }

    fun verifyProLoginOtp(phone: String, otp: String) {
        val cfg = snapshot.value.settings
        _otpLoading.value = true
        viewModelScope.launch {
            val res = WhatsAppOtpService.verifyOtp(cfg, phone, otp)
            _otpLoading.value = false
            _otpResult.value = res
            if (res.success) {
                val normalized = WhatsAppOtpService.normalizePakistanNumber(phone)
                when {
                    normalized.endsWith("3017654321") -> enterDemoProfessionalAccount("demo_prof_ayesha")
                    normalized.endsWith("3021112223") -> enterDemoProfessionalAccount("demo_prof_sara")
                    snapshot.value.profile == null -> {
                        backStack.clear()
                        _destination.value = ProfessionalDestination.REGISTER_5STEP
                    }
                    snapshot.value.profile?.approvalStatus == "approved" -> {
                        backStack.clear()
                        _destination.value = ProfessionalDestination.DASHBOARD
                    }
                    else -> {
                        backStack.clear()
                        _destination.value = ProfessionalDestination.PENDING_APPROVAL
                    }
                }
            } else {
                _statusBanner.value = res.message
            }
        }
    }

    private fun startCooldown(seconds: Int) {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                _otpCooldown.value = remaining
                delay(1000L)
                remaining--
            }
            _otpCooldown.value = 0
        }
    }

    fun submitFiveStepRegistration(
        profileInput: ProfessionalProfile,
        documentsInput: List<ProfessionalDocument>,
        serviceAreas: List<String>
    ) {
        viewModelScope.launch {
            val res = repository.submitFiveStepRegistration(profileInput, documentsInput, serviceAreas, isLiveMode)
            if (res.isSuccess) {
                backStack.clear()
                _destination.value = ProfessionalDestination.PENDING_APPROVAL
                _statusBanner.value = "Registration submitted — awaiting Admin credential approval"
            } else {
                _statusBanner.value = "Error: ${res.exceptionOrNull()?.localizedMessage ?: "Submission failed"}"
            }
        }
    }

    fun acceptAppointment(appt: AppointmentRecord) {
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "confirmed", "Accepted by professional", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Appointment confirmed with ${appt.patientName}" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun rejectAppointment(appt: AppointmentRecord, reason: String) {
        if (reason.isBlank()) {
            _statusBanner.value = "Rejection reason is required"
            return
        }
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "cancelled", "Pro Rejected: $reason", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Appointment rejected & logged" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun markOnWay(appt: AppointmentRecord) {
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "on_way", "Professional en route", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Status updated: On My Way" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun markArrived(appt: AppointmentRecord) {
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "arrived", "Arrived at patient location", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Marked Arrived — ask patient for 4-digit Arrival OTP" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun verifyArrivalOtpAndStart(appt: AppointmentRecord, enteredOtp: String) {
        if (enteredOtp.trim() != appt.arrivalOtp.trim()) {
            _statusBanner.value = "Invalid Arrival OTP — confirm 4-digit code with patient"
            return
        }
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "in_progress", "Arrival OTP verified", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Arrival OTP verified — visit started!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun completeVisit(appt: AppointmentRecord) {
        viewModelScope.launch {
            val res = repository.transitionAppointmentStatus(appt, "completed", "Visit completed", isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Visit completed & simulated earning credited!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun addClinicalNote(
        appt: AppointmentRecord,
        noteText: String,
        noteType: String,
        parentNoteId: String = ""
    ) {
        val prof = snapshot.value.profile ?: return
        if (noteText.isBlank()) {
            _statusBanner.value = "Clinical note cannot be empty"
            return
        }
        viewModelScope.launch {
            val res = repository.addClinicalNote(appt, prof, noteText, noteType, parentNoteId, isLiveMode)
            _statusBanner.value = if (res.isSuccess) {
                if (noteType == "addendum") "Immutable addendum appended" else "Signed visit note saved (immutable)"
            } else {
                "Error: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun saveAvailability(slotItem: AvailabilitySlotItem) {
        val prof = snapshot.value.profile ?: return
        viewModelScope.launch {
            val res = repository.saveAvailability(prof, slotItem, isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Schedule & availability saved" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun toggleAvailableToday(enabled: Boolean) {
        val currentSlot = snapshot.value.availability
        saveAvailability(currentSlot.copy(availableToday = enabled))
    }

    fun requestWithdrawal(
        amountPkr: Long,
        method: String,
        accountTitle: String,
        maskedAccountNo: String
    ) {
        val prof = snapshot.value.profile ?: return
        val avail = snapshot.value.availableForWithdrawalPkr
        if (amountPkr < 100L || amountPkr > avail) {
            _statusBanner.value = "Enter simulated amount between PKR 100 and PKR $avail"
            return
        }
        viewModelScope.launch {
            val res = repository.requestWithdrawal(prof, amountPkr, method, accountTitle, maskedAccountNo, isLiveMode)
            _statusBanner.value = if (res.isSuccess) {
                "Simulated withdrawal queued: ${res.getOrNull()?.referenceNo}"
            } else {
                "Error: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun updateProfile(updated: ProfessionalProfile, sensitiveCredentialChanged: Boolean) {
        viewModelScope.launch {
            val res = repository.updateProfessionalProfile(updated, sensitiveCredentialChanged, isLiveMode)
            if (res.isSuccess) {
                if (sensitiveCredentialChanged) {
                    _statusBanner.value = "Sensitive licence/CNIC edited — Re-approval required by Admin"
                    backStack.clear()
                    _destination.value = ProfessionalDestination.PENDING_APPROVAL
                } else {
                    _statusBanner.value = "Profile changes saved live"
                }
            } else {
                _statusBanner.value = "Error: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun uploadDocument(docType: String, title: String, cloudinaryUrl: String) {
        val prof = snapshot.value.profile ?: return
        viewModelScope.launch {
            val res = repository.uploadDocument(prof, docType, title, cloudinaryUrl, isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Document uploaded & queued for Admin verification" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun replyToReview(reviewId: String, replyText: String) {
        if (!snapshot.value.settings.allowProfessionalReviewReply) {
            _statusBanner.value = "Review replies are currently disabled by Admin policy"
            return
        }
        if (replyText.isBlank()) return
        viewModelScope.launch {
            val res = repository.replyToReview(reviewId, replyText, isLiveMode)
            _statusBanner.value = if (res.isSuccess) "Reply published" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id, isLiveMode)
        }
    }

    fun submitComplaint(subject: String, category: String, description: String) {
        val name = snapshot.value.profile?.name ?: "Professional"
        viewModelScope.launch {
            val res = repository.submitComplaint(name, subject, category, description, isLiveMode)
            _statusBanner.value = if (res.isSuccess) {
                "Complaint logged: Ref ${res.getOrNull()}"
            } else {
                "Error: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }
}

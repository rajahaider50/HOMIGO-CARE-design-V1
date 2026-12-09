/**
 * HOMIGO CARE — Patient App ViewModel (Screens PA-01 to PA-19)
 * Technology: Kotlin / AndroidX ViewModel / StateFlow / WhatsAppOtpService
 */
package com.example.ui.patient

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminDashboardSnapshot
import com.example.data.AppLanguage
import com.example.data.AppointmentRecord
import com.example.data.FamilyMemberItem
import com.example.data.HealthcareService
import com.example.data.PatientDestination
import com.example.data.PatientPersonalState
import com.example.data.PatientProfile
import com.example.data.PatientRepository
import com.example.data.PatientWorkspaceSnapshot
import com.example.data.ProfessionalProfile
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

enum class DoctorSortOption(val label: String) {
    RATING_DESC("Rating High → Low"),
    FEE_ASC("Fee Low → High"),
    FEE_DESC("Fee High → Low"),
    EARLIEST("Earliest Available")
}

data class DoctorFilterState(
    val query: String = "",
    val category: String = "All",
    val city: String = "All",
    val gender: String = "All",
    val maxFeePkr: Long = 5000L,
    val minRating: Double = 0.0,
    val todayOnly: Boolean = false,
    val language: String = "All",
    val visitMode: String = "All", // All / Home / Online
    val sortOption: DoctorSortOption = DoctorSortOption.RATING_DESC
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() ||
            category != "All" ||
            city != "All" ||
            gender != "All" ||
            maxFeePkr < 5000L ||
            minRating > 0.0 ||
            todayOnly ||
            language != "All" ||
            visitMode != "All"
}

class PatientViewModel(
    private val repository: PatientRepository,
    private val sessionKey: String,
    private val isLiveMode: Boolean,
    skipOnboarding: Boolean = false
) : ViewModel() {

    private val initialDest = if (skipOnboarding) PatientDestination.HOME else PatientDestination.SPLASH
    private val _destination = MutableStateFlow(initialDest)
    val destination: StateFlow<PatientDestination> = _destination.asStateFlow()

    private val backStack = mutableListOf<PatientDestination>()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _doctorFilter = MutableStateFlow(DoctorFilterState())
    val doctorFilter: StateFlow<DoctorFilterState> = _doctorFilter.asStateFlow()

    private val _selectedDoctorId = MutableStateFlow("prof_ayesha_khan")
    val selectedDoctorId: StateFlow<String> = _selectedDoctorId.asStateFlow()

    private val _bookingForMemberName = MutableStateFlow<String?>(null)
    val bookingForMemberName: StateFlow<String?> = _bookingForMemberName.asStateFlow()

    private val _selectedTrackingApptId = MutableStateFlow<String?>(null)
    val selectedTrackingApptId: StateFlow<String?> = _selectedTrackingApptId.asStateFlow()

    // WhatsApp OTP Login state (PA-03)
    private val _otpLoading = MutableStateFlow(false)
    val otpLoading: StateFlow<Boolean> = _otpLoading.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _otpResendCooldown = MutableStateFlow(0)
    val otpResendCooldown: StateFlow<Int> = _otpResendCooldown.asStateFlow()

    private val _otpResult = MutableStateFlow<WhatsAppOtpResult?>(null)
    val otpResult: StateFlow<WhatsAppOtpResult?> = _otpResult.asStateFlow()

    private val _otpVerified = MutableStateFlow(skipOnboarding || isLiveMode)
    val otpVerified: StateFlow<Boolean> = _otpVerified.asStateFlow()

    private var cooldownJob: Job? = null

    private fun <T> Flow<List<T>>.safePatientList(fallback: List<T>): Flow<List<T>> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w("PatientVM", "Firestore fallback ($sessionKey): ${firestoreError?.message ?: error.message}")
        emit(fallback)
    }

    private fun buildDemoWorkspace(
        shared: AdminDashboardSnapshot,
        personal: PatientPersonalState
    ): PatientWorkspaceSnapshot {
        val approvedPros = shared.professionals.filter { it.approvalStatus == "approved" }
        val activeCats = shared.categories.filter { it.active }
        val activeSrvs = shared.services.filter { it.active }
        return PatientWorkspaceSnapshot(
            profile = personal.profile,
            approvedProfessionals = approvedPros,
            categories = activeCats,
            services = activeSrvs,
            appointments = shared.appointments,
            payments = shared.payments,
            complaints = shared.complaints,
            notifications = shared.notifications,
            contentPages = shared.contentPages,
            medicalRecords = personal.medicalRecords,
            familyMembers = personal.familyMembers,
            walletTransactions = personal.walletTransactions,
            reviews = personal.reviews,
            settings = shared.settings
        )
    }

    val snapshot: StateFlow<PatientWorkspaceSnapshot> = if (!isLiveMode) {
        combine(
            repository.sharedDemoState,
            repository.personalDemoState
        ) { shared, personal ->
            buildDemoWorkspace(shared, personal)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = buildDemoWorkspace(repository.sharedDemoState.value, repository.personalDemoState.value)
        )
    } else {
        val publicPart = combine(
            repository.observeApprovedProfessionalsLive().safePatientList(emptyList()),
            repository.observeActiveCategoriesLive().safePatientList(emptyList()),
            repository.observeActiveServicesLive().safePatientList(emptyList()),
            repository.observeContentPagesLive().safePatientList(emptyList()),
            repository.observeReviewsLive().safePatientList(emptyList())
        ) { pros, cats, srvs, cms, revs -> Tuple5(pros, cats, srvs, cms, revs) }

        val userPart = combine(
            repository.observeMyPatientProfileLive().safePatientList(emptyList()),
            repository.observeMyAppointmentsLive().safePatientList(emptyList()),
            repository.observeMyPaymentsLive().safePatientList(emptyList()),
            repository.observeMyComplaintsLive().safePatientList(emptyList()),
            repository.observeAllNotificationsLive().safePatientList(emptyList())
        ) { profList, appts, pays, cmps, notifs -> Tuple5(profList, appts, pays, cmps, notifs) }

        val healthPart = combine(
            repository.observeMyMedicalRecordsLive().safePatientList(emptyList()),
            repository.observeMyFamilyMembersLive().safePatientList(emptyList()),
            repository.observeMyWalletTransactionsLive().safePatientList(emptyList()),
            repository.sharedDemoState,
            repository.personalDemoState
        ) { recs, fams, txs, sharedDemo, personalDemo ->
            Tuple5(recs, fams, txs, sharedDemo, personalDemo)
        }

        combine(publicPart, userPart, healthPart) { pub, usr, hlth ->
            val sharedDemo = hlth.fourth
            val personalDemo = hlth.fifth
            val useFallbackPros = pub.first.isEmpty() && sharedDemo.settings.demoSampleDataEnabled
            PatientWorkspaceSnapshot(
                profile = usr.first.firstOrNull() ?: personalDemo.profile.copy(userId = repository.currentUid()),
                approvedProfessionals = if (useFallbackPros) sharedDemo.professionals.filter { it.approvalStatus == "approved" } else pub.first,
                categories = if (pub.second.isEmpty() && sharedDemo.settings.demoSampleDataEnabled) sharedDemo.categories.filter { it.active } else pub.second,
                services = if (pub.third.isEmpty() && sharedDemo.settings.demoSampleDataEnabled) sharedDemo.services.filter { it.active } else pub.third,
                appointments = usr.second,
                payments = usr.third,
                complaints = usr.fourth,
                notifications = usr.fifth,
                contentPages = if (pub.fourth.isEmpty()) sharedDemo.contentPages else pub.fourth,
                medicalRecords = hlth.first,
                familyMembers = hlth.second,
                walletTransactions = hlth.third,
                reviews = if (pub.fifth.isEmpty()) personalDemo.reviews else pub.fifth,
                settings = sharedDemo.settings
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = buildDemoWorkspace(repository.sharedDemoState.value, repository.personalDemoState.value)
        )
    }

    fun setLanguage(lang: AppLanguage) { _language.value = lang }
    fun clearBanner() { _statusBanner.value = null }

    fun navigate(dest: PatientDestination, addToBackStack: Boolean = true) {
        val current = _destination.value
        if (current == dest) return
        if (addToBackStack && current != PatientDestination.SPLASH) {
            backStack.add(current)
        }
        _destination.value = dest
    }

    fun navigateRootTab(dest: PatientDestination) {
        backStack.clear()
        _destination.value = dest
    }

    fun canNavigateBack(): Boolean =
        backStack.isNotEmpty() || _destination.value != PatientDestination.HOME

    fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            _destination.value = backStack.removeAt(backStack.lastIndex)
            return true
        }
        val mainTabs = setOf(
            PatientDestination.HOME,
            PatientDestination.SPLASH,
            PatientDestination.LANGUAGE,
            PatientDestination.LOGIN_OTP
        )
        if (_destination.value !in mainTabs) {
            _destination.value = PatientDestination.HOME
            return true
        }
        return false
    }

    // --- PA-03 WhatsApp OTP Login ---
    fun sendPatientLoginOtp(rawPhone: String) {
        val settings = snapshot.value.settings
        viewModelScope.launch {
            _otpLoading.value = true
            val res = WhatsAppOtpService.sendOtp(settings, rawPhone)
            _otpLoading.value = false
            _otpResult.value = res
            _statusBanner.value = res.message
            if (res.success) {
                _otpSent.value = true
                startResendCooldown(settings.whatsappResendCooldownSec.coerceAtLeast(15))
            }
        }
    }

    fun verifyPatientLoginOtp(rawPhone: String, otp: String, onVerified: (needsRegistration: Boolean) -> Unit) {
        val settings = snapshot.value.settings
        viewModelScope.launch {
            _otpLoading.value = true
            val res = WhatsAppOtpService.verifyOtp(settings, rawPhone, otp)
            _otpLoading.value = false
            _otpResult.value = res
            if (res.success) {
                _otpVerified.value = true
                val normalized = WhatsAppOtpService.normalizePakistanNumber(rawPhone)
                val isDemoAli = normalized == "923001234567" || rawPhone.contains("0300-1234567")
                _statusBanner.value = "OTP verified! Welcome to HOMIGO CARE."
                onVerified(!isDemoAli && !snapshot.value.profile.consentTerms)
            } else {
                _statusBanner.value = res.message
            }
        }
    }

    private fun startResendCooldown(seconds: Int) {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            _otpResendCooldown.value = seconds
            while (_otpResendCooldown.value > 0) {
                delay(1000L)
                _otpResendCooldown.value = (_otpResendCooldown.value - 1).coerceAtLeast(0)
            }
        }
    }

    // --- PA-04 & PA-17 Patient Registration / Profile / Health Passport ---
    fun savePatientProfile(profile: PatientProfile, navigateHomeAfter: Boolean = false) {
        viewModelScope.launch {
            val res = repository.savePatientProfile(profile, isLiveMode)
            res.fold(
                onSuccess = {
                    _statusBanner.value = "Patient profile & consents saved."
                    if (navigateHomeAfter) navigateRootTab(PatientDestination.HOME)
                },
                onFailure = { _statusBanner.value = it.localizedMessage ?: "Failed to save profile" }
            )
        }
    }

    // --- PA-06 / PA-07 / PA-08 Discovery, Filters & Booking ---
    fun updateDoctorFilter(transform: (DoctorFilterState) -> DoctorFilterState) {
        _doctorFilter.update(transform)
    }

    fun clearDoctorFilters() {
        _doctorFilter.value = DoctorFilterState()
    }

    fun openCategoryDoctors(categoryName: String) {
        _doctorFilter.update { it.copy(category = categoryName) }
        navigate(PatientDestination.DOCTOR_LIST)
    }

    fun openDoctorDetail(professionalId: String) {
        _selectedDoctorId.value = professionalId
        navigate(PatientDestination.DOCTOR_DETAIL)
    }

    fun startBookingFor(professionalId: String, forMemberName: String? = null) {
        _selectedDoctorId.value = professionalId
        _bookingForMemberName.value = forMemberName
        navigate(PatientDestination.BOOKING_FLOW)
    }

    fun bookForFamilyMember(memberName: String) {
        _bookingForMemberName.value = memberName
        navigate(PatientDestination.DOCTOR_LIST)
    }

    fun filteredAndSortedDoctors(): List<ProfessionalProfile> {
        val f = _doctorFilter.value
        val q = f.query.trim().lowercase()
        val list = snapshot.value.approvedProfessionals.filter { doc ->
            val matchesQuery = q.isEmpty() ||
                doc.name.lowercase().contains(q) ||
                doc.speciality.lowercase().contains(q) ||
                doc.city.lowercase().contains(q) ||
                doc.area.lowercase().contains(q)
            val matchesCat = f.category == "All" || doc.category.equals(f.category, ignoreCase = true)
            val matchesCity = f.city == "All" || doc.city.equals(f.city, ignoreCase = true)
            val matchesGender = f.gender == "All" || doc.gender.equals(f.gender, ignoreCase = true)
            val matchesFee = doc.feePkr <= f.maxFeePkr
            val matchesRating = doc.rating >= f.minRating
            val matchesToday = !f.todayOnly || doc.availabilityToday
            val matchesLang = f.language == "All" || doc.languages.any { it.equals(f.language, ignoreCase = true) }
            val matchesMode = when (f.visitMode) {
                "Home" -> doc.homeVisitEnabled
                "Online" -> doc.onlineEnabled
                else -> true
            }
            matchesQuery && matchesCat && matchesCity && matchesGender &&
                matchesFee && matchesRating && matchesToday && matchesLang && matchesMode
        }
        return when (f.sortOption) {
            DoctorSortOption.RATING_DESC -> list.sortedByDescending { it.rating }
            DoctorSortOption.FEE_ASC -> list.sortedBy { it.feePkr }
            DoctorSortOption.FEE_DESC -> list.sortedByDescending { it.feePkr }
            DoctorSortOption.EARLIEST -> list.sortedByDescending { it.availabilityToday }
        }
    }

    fun confirmBooking(
        professional: ProfessionalProfile,
        service: HealthcareService,
        bookingForName: String,
        visitMode: String,
        scheduledSlot: String,
        address: String,
        genderPreference: String,
        chaperoneRequested: Boolean,
        paymentMethod: String,
        onBooked: (AppointmentRecord) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createPatientBooking(
                professional = professional,
                service = service,
                patientProfile = snapshot.value.profile,
                bookingForName = bookingForName,
                visitMode = visitMode,
                scheduledSlot = scheduledSlot,
                address = address,
                genderPreference = genderPreference,
                chaperoneRequested = chaperoneRequested,
                paymentMethod = paymentMethod,
                liveMode = isLiveMode
            )
            res.fold(
                onSuccess = { appt ->
                    _selectedTrackingApptId.value = appt.id
                    _bookingForMemberName.value = null
                    _statusBanner.value = "Booking confirmed! Arrival OTP: ${appt.arrivalOtp}"
                    onBooked(appt)
                },
                onFailure = { _statusBanner.value = it.localizedMessage ?: "Booking failed" }
            )
        }
    }

    // --- PA-10 / PA-11 My Bookings, Tracking & Review ---
    fun openTracking(appointmentId: String) {
        _selectedTrackingApptId.value = appointmentId
        navigate(PatientDestination.TRACKING)
    }

    fun cancelBooking(appointmentId: String, reason: String) {
        viewModelScope.launch {
            val res = repository.updatePatientAppointment(
                appointmentId = appointmentId,
                newStatus = "cancelled",
                reason = reason,
                liveMode = isLiveMode
            )
            _statusBanner.value = res.fold(
                onSuccess = { "Appointment cancelled." },
                onFailure = { it.localizedMessage ?: "Cancel failed" }
            )
        }
    }

    fun rescheduleBooking(appointmentId: String, newSlot: String, reason: String) {
        viewModelScope.launch {
            val res = repository.updatePatientAppointment(
                appointmentId = appointmentId,
                newStatus = "confirmed",
                newSlot = newSlot,
                reason = reason,
                liveMode = isLiveMode
            )
            _statusBanner.value = res.fold(
                onSuccess = { "Appointment rescheduled to $newSlot" },
                onFailure = { it.localizedMessage ?: "Reschedule failed" }
            )
        }
    }

    fun advanceTrackingStageDemo(appt: AppointmentRecord) {
        val nextStage = when (appt.status.lowercase()) {
            "pending" -> "confirmed"
            "confirmed" -> "on_way"
            "on_way" -> "arrived"
            "arrived" -> "in_progress"
            "in_progress" -> "completed"
            else -> "completed"
        }
        viewModelScope.launch {
            val res = repository.updatePatientAppointment(
                appointmentId = appt.id,
                newStatus = nextStage,
                reason = "Demo tracking stage progression",
                liveMode = isLiveMode
            )
            _statusBanner.value = res.fold(
                onSuccess = { "Live tracking stage updated: ${nextStage.replace("_", " ").uppercase()}" },
                onFailure = { it.localizedMessage ?: "Stage update failed" }
            )
        }
    }

    fun submitReview(appt: AppointmentRecord, rating: Double, comment: String) {
        viewModelScope.launch {
            val res = repository.submitPatientReview(
                appointment = appt,
                patientName = snapshot.value.profile.name,
                rating = rating,
                comment = comment,
                liveMode = isLiveMode
            )
            _statusBanner.value = res.fold(
                onSuccess = { "Thank you! Your ${rating.toInt()}★ review has been saved." },
                onFailure = { it.localizedMessage ?: "Review failed" }
            )
        }
    }

    // --- PA-13 Medical Records ---
    fun addMedicalRecord(
        title: String,
        recordType: String,
        doctorOrLabName: String,
        recordDate: String,
        notes: String,
        imageUrl: String
    ) {
        viewModelScope.launch {
            val res = repository.addMedicalRecord(title, recordType, doctorOrLabName, recordDate, notes, imageUrl, isLiveMode)
            _statusBanner.value = res.fold(
                onSuccess = { "Medical record uploaded & saved." },
                onFailure = { it.localizedMessage ?: "Failed to add record" }
            )
        }
    }

    fun deleteMedicalRecord(recordId: String) {
        viewModelScope.launch {
            val res = repository.deleteMedicalRecord(recordId, isLiveMode)
            _statusBanner.value = res.fold(
                onSuccess = { "Record removed." },
                onFailure = { it.localizedMessage ?: "Delete failed" }
            )
        }
    }

    // --- PA-14 Family ---
    fun saveFamilyMember(member: FamilyMemberItem) {
        viewModelScope.launch {
            val res = repository.upsertFamilyMember(member, isLiveMode)
            _statusBanner.value = res.fold(
                onSuccess = { "Family member '${member.name}' saved." },
                onFailure = { it.localizedMessage ?: "Save failed" }
            )
        }
    }

    fun removeFamilyMember(memberId: String) {
        viewModelScope.launch {
            val res = repository.removeFamilyMember(memberId, isLiveMode)
            _statusBanner.value = res.fold(
                onSuccess = { "Family member removed." },
                onFailure = { it.localizedMessage ?: "Remove failed" }
            )
        }
    }

    // --- PA-16 Notifications ---
    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id, isLiveMode) }
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsReadLocal()
        _statusBanner.value = "All notifications marked read."
    }

    // --- PA-18 Help / Complaints / Feedback ---
    fun submitComplaint(subject: String, category: String, description: String) {
        viewModelScope.launch {
            val res = repository.submitPatientComplaint(
                reporterName = snapshot.value.profile.name,
                subject = subject,
                category = category,
                description = description,
                liveMode = isLiveMode
            )
            _statusBanner.value = res.fold(
                onSuccess = { ref -> "Complaint submitted! Reference No: $ref" },
                onFailure = { it.localizedMessage ?: "Complaint submit failed" }
            )
        }
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A, val second: B, val third: C, val fourth: D, val fifth: E
    )
}

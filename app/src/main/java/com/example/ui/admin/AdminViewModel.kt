/**
 * HOMIGO CARE — Admin Panel ViewModel (Dual-Mode Live Firestore + Demo Pitching StateFlow)
 * Technology: Kotlin / AndroidX ViewModel / StateFlow
 */
package com.example.ui.admin

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminDashboardSnapshot
import com.example.data.AdminDestination
import com.example.data.AdminIntegrationSettings
import com.example.data.AppLanguage
import com.example.data.ContentPage
import com.example.data.HealthcareService
import com.example.data.HomigoRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: HomigoRepository,
    private val sessionKey: String,
    private val isLiveMode: Boolean
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _destination = MutableStateFlow(AdminDestination.DASHBOARD)
    val destination: StateFlow<AdminDestination> = _destination.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Pre-selected filters when clicking Dashboard stat cards
    private val _approvalFilter = MutableStateFlow("Pending")
    val approvalFilter: StateFlow<String> = _approvalFilter.asStateFlow()

    private val _usersTabFilter = MutableStateFlow("All")
    val usersTabFilter: StateFlow<String> = _usersTabFilter.asStateFlow()

    private val _appointmentFilter = MutableStateFlow("All")
    val appointmentFilter: StateFlow<String> = _appointmentFilter.asStateFlow()

    private val _complaintFilter = MutableStateFlow("All")
    val complaintFilter: StateFlow<String> = _complaintFilter.asStateFlow()

    private val _liveSettings = MutableStateFlow(AdminIntegrationSettings())

    private fun <T> Flow<List<T>>.safeList(fallback: List<T>): Flow<List<T>> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w("AdminVM", "Firestore stream fallback for $sessionKey: ${firestoreError?.message ?: error.message}")
        _statusBanner.value = "Using backup demo data (${firestoreError?.message ?: "offline"})"
        emit(fallback)
    }

    val snapshot: StateFlow<AdminDashboardSnapshot> = if (!isLiveMode) {
        repository.demoState
    } else {
        val partA = combine(
            repository.observeUsersLive().safeList(emptyList()),
            repository.observeProfessionalsLive().safeList(emptyList()),
            repository.observeDocumentsLive().safeList(emptyList()),
            repository.observeCategoriesLive().safeList(emptyList()),
            repository.observeServicesLive().safeList(emptyList())
        ) { u, p, d, c, s -> Tuple5(u, p, d, c, s) }

        val partB = combine(
            repository.observeAppointmentsLive().safeList(emptyList()),
            repository.observePaymentsLive().safeList(emptyList()),
            repository.observeComplaintsLive().safeList(emptyList()),
            repository.observeNotificationsLive().safeList(emptyList()),
            repository.observeContentPagesLive().safeList(emptyList())
        ) { a, pay, cmp, n, cp -> Tuple5(a, pay, cmp, n, cp) }

        val partC = combine(
            repository.observeAuditLogsLive().safeList(emptyList()),
            repository.observeAppSettingsLive().safeList(emptyList()),
            _liveSettings
        ) { logs, appSettings, localSettings ->
            val merged = mergeSettings(appSettings, localSettings)
            Triple(logs, appSettings, merged)
        }

        combine(partA, partB, partC, repository.demoState) { a, b, c, demo ->
            val useBackupDemo = c.third.demoSampleDataEnabled && a.first.isEmpty() && a.second.isEmpty()
            if (useBackupDemo) {
                demo.copy(settings = c.third)
            } else {
                AdminDashboardSnapshot(
                    users = a.first,
                    professionals = a.second,
                    documents = a.third,
                    categories = a.fourth,
                    services = a.fifth,
                    appointments = b.first,
                    payments = b.second,
                    complaints = b.third,
                    notifications = b.fourth,
                    contentPages = b.fifth,
                    auditLogs = c.first.sortedByDescending { it.createdAt?.seconds ?: 0L },
                    settings = c.third
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = repository.demoState.value
        )
    }

    init {
        if (isLiveMode) {
            viewModelScope.launch {
                _isLoading.value = true
                val res = repository.seedInitialCollectionsIfEmpty()
                if (res.isFailure) {
                    _statusBanner.value = "Note: ${res.exceptionOrNull()?.localizedMessage ?: "Auto-seed skipped (read-only or offline)"}"
                }
                _isLoading.value = false
            }
        }
    }

    fun setLanguage(lang: AppLanguage) { _language.value = lang }
    fun navigate(dest: AdminDestination) { _destination.value = dest }
    fun clearBanner() { _statusBanner.value = null }

    fun openApprovals(filter: String = "Pending") {
        _approvalFilter.value = filter
        _destination.value = AdminDestination.APPROVALS
    }

    fun openUsers(filter: String = "All") {
        _usersTabFilter.value = filter
        _destination.value = AdminDestination.USERS
    }

    fun openAppointments(filter: String = "All") {
        _appointmentFilter.value = filter
        _destination.value = AdminDestination.APPOINTMENTS
    }

    fun openComplaints(filter: String = "All") {
        _complaintFilter.value = filter
        _destination.value = AdminDestination.COMPLAINTS
    }

    fun setApprovalFilter(filter: String) { _approvalFilter.value = filter }
    fun setUsersFilter(filter: String) { _usersTabFilter.value = filter }
    fun setAppointmentFilter(filter: String) { _appointmentFilter.value = filter }
    fun setComplaintFilter(filter: String) { _complaintFilter.value = filter }

    fun approveOrReject(professionalId: String, approve: Boolean, reason: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.approveOrRejectProfessional(professionalId, approve, reason, isLiveMode, role)
            _statusBanner.value = if (res.isSuccess) {
                if (approve) "Approved + WhatsApp/Email alert logged" else "Rejected + Audit logged"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Action failed"
            }
        }
    }

    fun toggleUserBlock(userId: String, block: Boolean, reason: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.toggleUserBlock(userId, block, reason, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { if (block) "User blocked + audit logged" else "User unblocked + audit logged" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun updateAppointment(appointmentId: String, newStatus: String, newSlot: String, reason: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.updateAppointment(appointmentId, newStatus, newSlot, reason, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Appointment updated ($newStatus) + audit logged" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun upsertService(service: HealthcareService, isNew: Boolean) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.upsertService(service, isNew, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Service saved: ${service.title}" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun toggleCategoryActive(categoryId: String, active: Boolean) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.toggleCategoryActive(categoryId, active, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Category updated" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun refundPayment(paymentId: String, reason: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.refundPayment(paymentId, reason, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Simulated refund recorded + audit logged" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun updateComplaint(complaintId: String, status: String, assignedTo: String, reply: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.updateComplaint(complaintId, status, assignedTo, reply, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Complaint updated + audit logged" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun sendNotification(targetSegment: String, channel: String, title: String, body: String) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.sendNotification(targetSegment, channel, title, body, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Notification queued via $channel" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun saveContentPage(page: ContentPage) {
        val role = snapshot.value.settings.activeAdminRole
        viewModelScope.launch {
            val res = repository.saveContentPage(page, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "CMS page '${page.slug}' saved" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    fun saveSettings(updated: AdminIntegrationSettings, sectionKey: String) {
        val role = snapshot.value.settings.activeAdminRole
        _liveSettings.value = updated
        viewModelScope.launch {
            val res = repository.saveIntegrationSettings(updated, sectionKey, isLiveMode, role)
            _statusBanner.value = res.fold(
                onSuccess = { "Saved '$sectionKey' settings + audit logged" },
                onFailure = { it.localizedMessage ?: "Failed" }
            )
        }
    }

    private val _whatsappTestResult = MutableStateFlow<com.example.data.WhatsAppOtpResult?>(null)
    val whatsappTestResult: StateFlow<com.example.data.WhatsAppOtpResult?> = _whatsappTestResult.asStateFlow()

    private val _isTestingWhatsApp = MutableStateFlow(false)
    val isTestingWhatsApp: StateFlow<Boolean> = _isTestingWhatsApp.asStateFlow()

    fun testSendWhatsAppOtp(draft: AdminIntegrationSettings, phone: String) {
        viewModelScope.launch {
            _isTestingWhatsApp.value = true
            try {
                val res = com.example.data.WhatsAppOtpService.sendOtp(draft, phone)
                _whatsappTestResult.value = res
                _statusBanner.value = res.message
            } finally {
                _isTestingWhatsApp.value = false
            }
        }
    }

    fun testVerifyWhatsAppOtp(draft: AdminIntegrationSettings, phone: String, otp: String) {
        viewModelScope.launch {
            _isTestingWhatsApp.value = true
            try {
                val res = com.example.data.WhatsAppOtpService.verifyOtp(draft, phone, otp)
                _whatsappTestResult.value = res
                _statusBanner.value = res.message
            } finally {
                _isTestingWhatsApp.value = false
            }
        }
    }

    fun resetDemoData() {
        repository.resetDemoData()
        _statusBanner.value = "Demo sample dataset reset"
    }

    private fun mergeSettings(
        docs: List<com.example.data.AppSetting>,
        fallback: AdminIntegrationSettings
    ): AdminIntegrationSettings {
        if (docs.isEmpty()) return fallback
        var s = fallback
        docs.forEach { doc ->
            val v = doc.values
            when (doc.settingKey) {
                "firebase" -> s = s.copy(
                    firebaseApiKey = v["apiKey"] ?: s.firebaseApiKey,
                    firebaseProjectId = v["projectId"] ?: s.firebaseProjectId,
                    firebaseAuthDomain = v["authDomain"] ?: s.firebaseAuthDomain,
                    firebaseDatabaseUrl = v["databaseUrl"] ?: s.firebaseDatabaseUrl
                )
                "cloudinary" -> s = s.copy(
                    cloudinaryCloudName = v["cloudName"] ?: s.cloudinaryCloudName,
                    cloudinaryUploadPreset = v["uploadPreset"] ?: s.cloudinaryUploadPreset,
                    cloudinaryFolder = v["folder"] ?: s.cloudinaryFolder
                )
                "emailjs" -> s = s.copy(
                    emailJsServiceId = v["serviceId"] ?: s.emailJsServiceId,
                    emailJsTemplateId = v["templateId"] ?: s.emailJsTemplateId,
                    emailJsPublicKey = v["publicKey"] ?: s.emailJsPublicKey
                )
                "whatsapp" -> s = s.copy(
                    whatsappApiUrl = v["apiUrl"] ?: s.whatsappApiUrl,
                    whatsappSendPath = v["sendPath"] ?: s.whatsappSendPath,
                    whatsappVerifyPath = v["verifyPath"] ?: s.whatsappVerifyPath,
                    whatsappApiKey = v["apiKey"] ?: s.whatsappApiKey,
                    whatsappPhoneNumber = v["phoneNumber"] ?: s.whatsappPhoneNumber,
                    whatsappTemplate = v["template"] ?: s.whatsappTemplate,
                    whatsappOtpLifetimeSec = v["otpLifetimeSec"]?.toIntOrNull() ?: s.whatsappOtpLifetimeSec,
                    whatsappResendCooldownSec = v["resendCooldownSec"]?.toIntOrNull() ?: s.whatsappResendCooldownSec,
                    whatsappEnabled = v["enabled"]?.toBooleanStrictOrNull() ?: s.whatsappEnabled,
                    emailFallbackEnabled = v["emailFallbackEnabled"]?.toBooleanStrictOrNull() ?: s.emailFallbackEnabled,
                    demoOtpEnabled = v["demoOtpEnabled"]?.toBooleanStrictOrNull() ?: s.demoOtpEnabled
                )
                "demo_mode" -> s = s.copy(
                    demoSampleDataEnabled = v["sampleDataEnabled"]?.toBooleanStrictOrNull() ?: s.demoSampleDataEnabled,
                    demoOtpVisibleInUi = v["demoOtpVisibleInUi"]?.toBooleanStrictOrNull() ?: s.demoOtpVisibleInUi
                )
                "roles" -> s = s.copy(
                    activeAdminRole = v["activeAdminRole"] ?: s.activeAdminRole
                )
            }
        }
        return s
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A, val second: B, val third: C, val fourth: D, val fifth: E
    )
}

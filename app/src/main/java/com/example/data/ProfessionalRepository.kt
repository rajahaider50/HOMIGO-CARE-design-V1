/**
 * HOMIGO CARE — Professional App Repository (Screens PR-01 to PR-12)
 * Technology: Kotlin / Coroutines / Flow / Firebase Firestore (Least-Privilege Queries + Shared Demo Sync)
 */
package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

data class ProfessionalPersonalDemoState(
    val activeDemoUserId: String = "demo_prof_ayesha",
    val clinicalNotes: List<ClinicalNoteItem> = DemoSeedData.clinicalNotes(),
    val availabilitySlots: List<AvailabilitySlotItem> = DemoSeedData.availabilitySlots(),
    val earnings: List<ProfessionalEarningItem> = DemoSeedData.professionalEarnings(),
    val withdrawals: List<WithdrawalRequestItem> = DemoSeedData.withdrawalRequests(),
    val reviews: List<PatientReviewItem> = DemoSeedData.patientReviews()
)

data class ProfessionalWorkspaceSnapshot(
    val profile: ProfessionalProfile? = null,
    val documents: List<ProfessionalDocument> = emptyList(),
    val appointments: List<AppointmentRecord> = emptyList(),
    val clinicalNotes: List<ClinicalNoteItem> = emptyList(),
    val availability: AvailabilitySlotItem = AvailabilitySlotItem(),
    val earnings: List<ProfessionalEarningItem> = emptyList(),
    val withdrawals: List<WithdrawalRequestItem> = emptyList(),
    val reviews: List<PatientReviewItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val complaints: List<ComplaintTicket> = emptyList(),
    val contentPages: List<ContentPage> = emptyList(),
    val settings: AdminIntegrationSettings = DemoSeedData.defaultSettings()
) {
    val totalNetEarningsPkr: Long
        get() = earnings.sumOf { it.netEarningPkr }

    val availableForWithdrawalPkr: Long
        get() {
            val avail = earnings.filter { it.status == "available" }.sumOf { it.netEarningPkr }
            val requested = withdrawals.filter { it.status != "rejected" }.sumOf { it.amountPkr }
            return (avail - requested).coerceAtLeast(0L)
        }

    val pendingEarningsPkr: Long
        get() = earnings.filter { it.status == "pending" }.sumOf { it.netEarningPkr }

    val withdrawnTotalPkr: Long
        get() = withdrawals.filter { it.status == "processed_demo" }.sumOf { it.amountPkr }
}

class ProfessionalRepository(
    private val sharedRepo: HomigoRepository
) {
    private val db get() = sharedRepo.dbInstance
    private val auth get() = sharedRepo.authInstance

    val sharedDemoState: StateFlow<AdminDashboardSnapshot> = sharedRepo.demoState

    private val _personalDemoState = MutableStateFlow(ProfessionalPersonalDemoState())
    val personalDemoState: StateFlow<ProfessionalPersonalDemoState> = _personalDemoState.asStateFlow()

    fun currentUid(liveMode: Boolean): String = if (liveMode) {
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required")
    } else {
        _personalDemoState.value.activeDemoUserId
    }

    fun selectDemoAccount(demoUserId: String) {
        _personalDemoState.update { it.copy(activeDemoUserId = demoUserId) }
    }

    private fun <T> observeQuery(
        path: String,
        clazz: Class<T>,
        queryBuilder: (String) -> Query
    ): Flow<List<T>> = flow {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required for live Professional queries.")
        emit(emptyList())
        queryBuilder(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(ex, OperationType.LIST, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    fun observeMyProfileLive(): Flow<List<ProfessionalProfile>> =
        observeQuery("professionals", ProfessionalProfile::class.java) { uid ->
            db.collection("professionals").whereEqualTo("userId", uid)
        }

    fun observeMyDocumentsLive(): Flow<List<ProfessionalDocument>> =
        observeQuery("professionalDocuments", ProfessionalDocument::class.java) { uid ->
            db.collection("professionalDocuments").whereEqualTo("userId", uid)
        }

    fun observeMyAppointmentsLive(): Flow<List<AppointmentRecord>> =
        observeQuery("appointments", AppointmentRecord::class.java) { uid ->
            db.collection("appointments").whereEqualTo("professionalUserId", uid)
        }

    fun observeMyClinicalNotesLive(): Flow<List<ClinicalNoteItem>> =
        observeQuery("clinicalNotes", ClinicalNoteItem::class.java) { uid ->
            db.collection("clinicalNotes").whereEqualTo("professionalUserId", uid)
        }

    fun observeMyAvailabilityLive(): Flow<List<AvailabilitySlotItem>> =
        observeQuery("availabilitySlots", AvailabilitySlotItem::class.java) { uid ->
            db.collection("availabilitySlots").whereEqualTo("userId", uid)
        }

    fun observeMyEarningsLive(): Flow<List<ProfessionalEarningItem>> =
        observeQuery("earnings", ProfessionalEarningItem::class.java) { uid ->
            db.collection("earnings").whereEqualTo("userId", uid)
        }

    fun observeMyWithdrawalsLive(): Flow<List<WithdrawalRequestItem>> =
        observeQuery("withdrawals", WithdrawalRequestItem::class.java) { uid ->
            db.collection("withdrawals").whereEqualTo("userId", uid)
        }

    fun observeMyReviewsLive(): Flow<List<PatientReviewItem>> =
        observeQuery("reviews", PatientReviewItem::class.java) { uid ->
            db.collection("reviews").whereEqualTo("professionalUserId", uid)
        }

    fun observeAllNotificationsLive(): Flow<List<NotificationItem>> =
        observeQuery("notifications", NotificationItem::class.java) {
            db.collection("notifications").whereEqualTo("targetSegment", "all")
        }

    fun observeMyComplaintsLive(): Flow<List<ComplaintTicket>> =
        observeQuery("complaints", ComplaintTicket::class.java) { uid ->
            db.collection("complaints").whereEqualTo("userId", uid)
        }

    fun observeContentPagesLive(): Flow<List<ContentPage>> =
        sharedRepo.observeContentPagesLive()

    suspend fun submitFiveStepRegistration(
        profileInput: ProfessionalProfile,
        documentsInput: List<ProfessionalDocument>,
        serviceAreas: List<String>,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = if (liveMode) {
            auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Google Sign-In required"))
        } else {
            "demo_prof_${UUID.randomUUID().toString().take(6)}"
        }
        val profId = "prof_${uid.take(12)}"
        val savedProf = profileInput.copy(
            id = profId,
            userId = uid,
            approvalStatus = "pending",
            verificationBadge = "Pending",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        val savedDocs = documentsInput.mapIndexed { idx, doc ->
            doc.copy(
                id = doc.id.ifBlank { "doc_${profId}_$idx" },
                professionalId = profId,
                userId = uid,
                status = "pending",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        }
        val slotDoc = AvailabilitySlotItem(
            id = "slot_$profId",
            professionalId = profId,
            userId = uid,
            serviceAreas = serviceAreas.ifEmpty { listOf(profileInput.area.ifBlank { profileInput.city }) },
            homeVisitEnabled = profileInput.homeVisitEnabled,
            onlineEnabled = profileInput.onlineEnabled,
            availableToday = profileInput.availabilityToday,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )

        if (!liveMode) {
            _personalDemoState.update { state ->
                state.copy(
                    activeDemoUserId = uid,
                    availabilitySlots = listOf(slotDoc) + state.availabilitySlots.filterNot { it.userId == uid }
                )
            }
            sharedRepo.updateSharedDemoState { shared ->
                val notif = NotificationItem(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = uid,
                    targetSegment = "professionals",
                    channel = "WhatsApp + Email (Sim)",
                    title = "Application Submitted — Pending Admin Review",
                    body = "${savedProf.name}, your 5-step registration and ${savedDocs.size} credentials are queued for Admin approval.",
                    read = false,
                    createdAt = Timestamp.now()
                )
                val userRow = UserAccount(
                    id = uid,
                    userId = uid,
                    name = savedProf.name,
                    phone = "0300-0000000",
                    role = "professional",
                    city = savedProf.city,
                    status = "active"
                )
                shared.copy(
                    users = listOf(userRow) + shared.users.filterNot { it.userId == uid },
                    professionals = listOf(savedProf) + shared.professionals.filterNot { it.userId == uid },
                    documents = savedDocs + shared.documents.filterNot { it.userId == uid },
                    notifications = listOf(notif) + shared.notifications
                )
            }
            return Result.success(Unit)
        }

        return sharedRepo.executeFirestoreWrite("professionals/$profId") {
            val batch = db.batch()
            batch.set(
                db.collection("professionals").document(profId),
                mapOf(
                    "userId" to uid,
                    "name" to savedProf.name,
                    "category" to savedProf.category,
                    "speciality" to savedProf.speciality,
                    "city" to savedProf.city,
                    "area" to savedProf.area,
                    "gender" to savedProf.gender,
                    "languages" to savedProf.languages,
                    "licenceNo" to savedProf.licenceNo,
                    "maskedCnic" to savedProf.maskedCnic,
                    "experienceYears" to savedProf.experienceYears,
                    "feePkr" to savedProf.feePkr,
                    "rating" to 0.0,
                    "reviewCount" to 0L,
                    "approvalStatus" to "pending",
                    "verificationBadge" to "Pending",
                    "homeVisitEnabled" to savedProf.homeVisitEnabled,
                    "onlineEnabled" to savedProf.onlineEnabled,
                    "availabilityToday" to savedProf.availabilityToday,
                    "bio" to savedProf.bio,
                    "photoUrl" to savedProf.photoUrl,
                    "rejectionReason" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            savedDocs.forEach { d ->
                batch.set(
                    db.collection("professionalDocuments").document(d.id),
                    mapOf(
                        "professionalId" to profId,
                        "userId" to uid,
                        "docType" to d.docType,
                        "title" to d.title,
                        "cloudinaryUrl" to d.cloudinaryUrl.ifBlank { "cloudinary://pending_demo" },
                        "status" to "pending",
                        "reviewNote" to "Submitted via 5-step onboarding",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                db.collection("availabilitySlots").document(slotDoc.id),
                mapOf(
                    "professionalId" to profId,
                    "userId" to uid,
                    "timeSlots" to slotDoc.timeSlots,
                    "leaveDates" to slotDoc.leaveDates,
                    "serviceAreas" to slotDoc.serviceAreas,
                    "homeVisitEnabled" to slotDoc.homeVisitEnabled,
                    "onlineEnabled" to slotDoc.onlineEnabled,
                    "availableToday" to slotDoc.availableToday,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
    }

    suspend fun transitionAppointmentStatus(
        appointment: AppointmentRecord,
        newStatus: String,
        reason: String = "",
        liveMode: Boolean
    ): Result<Unit> {
        val nextPayStatus = if (newStatus == "completed") "paid" else appointment.paymentStatus
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { shared ->
                val updatedAppts = shared.appointments.map { a ->
                    if (a.id == appointment.id) a.copy(
                        status = newStatus,
                        reason = reason.ifBlank { a.reason },
                        paymentStatus = nextPayStatus,
                        updatedAt = Timestamp.now()
                    ) else a
                }
                val notif = NotificationItem(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = appointment.userId,
                    targetSegment = "single",
                    channel = "Push + WhatsApp (Sim)",
                    title = "Visit Update: ${newStatus.replace('_', ' ').uppercase()}",
                    body = "${appointment.professionalName} updated ${appointment.serviceTitle} (${appointment.scheduledSlot}).",
                    read = false,
                    createdAt = Timestamp.now()
                )
                shared.copy(
                    appointments = updatedAppts,
                    notifications = listOf(notif) + shared.notifications
                )
            }
            if (newStatus == "completed") {
                _personalDemoState.update { state ->
                    val alreadyEarned = state.earnings.any { it.appointmentId == appointment.id }
                    val nextEarnings = if (alreadyEarned) {
                        state.earnings.map {
                            if (it.appointmentId == appointment.id) it.copy(status = "available", updatedAt = Timestamp.now()) else it
                        }
                    } else {
                        listOf(
                            ProfessionalEarningItem(
                                id = "earn_${UUID.randomUUID().toString().take(8)}",
                                userId = appointment.professionalUserId.ifBlank { _personalDemoState.value.activeDemoUserId },
                                professionalId = appointment.professionalId,
                                appointmentId = appointment.id,
                                patientName = appointment.patientName,
                                serviceTitle = appointment.serviceTitle,
                                grossPkr = appointment.totalFeePkr,
                                platformFeePkr = appointment.platformFeePkr,
                                netEarningPkr = (appointment.totalFeePkr - appointment.platformFeePkr).coerceAtLeast(0L),
                                status = "available",
                                receiptNo = "HC-ERN-${Random.nextInt(4200, 9999)}",
                                createdAt = Timestamp.now(),
                                updatedAt = Timestamp.now()
                            )
                        ) + state.earnings
                    }
                    state.copy(earnings = nextEarnings)
                }
            }
            return Result.success(Unit)
        }

        return sharedRepo.executeFirestoreWrite("appointments/${appointment.id}") {
            db.collection("appointments").document(appointment.id).update(
                mapOf(
                    "status" to newStatus,
                    "reason" to reason.ifBlank { appointment.reason },
                    "paymentStatus" to nextPayStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (newStatus == "completed") {
                val uid = currentUid(liveMode = true)
                val earnId = "earn_${appointment.id}"
                db.collection("earnings").document(earnId).set(
                    mapOf(
                        "userId" to uid,
                        "professionalId" to appointment.professionalId,
                        "appointmentId" to appointment.id,
                        "patientName" to appointment.patientName,
                        "serviceTitle" to appointment.serviceTitle,
                        "grossPkr" to appointment.totalFeePkr,
                        "platformFeePkr" to appointment.platformFeePkr,
                        "netEarningPkr" to (appointment.totalFeePkr - appointment.platformFeePkr).coerceAtLeast(0L),
                        "status" to "available",
                        "receiptNo" to "HC-ERN-${Random.nextInt(4200, 9999)}",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun addClinicalNote(
        appointment: AppointmentRecord,
        professional: ProfessionalProfile,
        noteText: String,
        noteType: String,
        parentNoteId: String = "",
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid(liveMode)
        val noteId = "cnote_${UUID.randomUUID().toString().take(8)}"
        val note = ClinicalNoteItem(
            id = noteId,
            appointmentId = appointment.id,
            patientUserId = appointment.userId,
            patientName = appointment.patientName,
            professionalId = professional.id,
            professionalUserId = uid,
            professionalName = professional.name,
            noteType = noteType,
            parentNoteId = parentNoteId,
            noteText = noteText.trim(),
            signedBy = "${professional.name} (${professional.licenceNo.ifBlank { "Verified" }})",
            createdAt = Timestamp.now()
        )
        if (!liveMode) {
            _personalDemoState.update { it.copy(clinicalNotes = listOf(note) + it.clinicalNotes) }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("clinicalNotes/$noteId") {
            val payload = mutableMapOf<String, Any>(
                "appointmentId" to note.appointmentId,
                "patientUserId" to note.patientUserId,
                "patientName" to note.patientName,
                "professionalId" to note.professionalId,
                "professionalUserId" to uid,
                "professionalName" to note.professionalName,
                "noteType" to note.noteType,
                "noteText" to note.noteText,
                "signedBy" to note.signedBy,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (parentNoteId.isNotBlank()) payload["parentNoteId"] = parentNoteId
            db.collection("clinicalNotes").document(noteId).set(payload).await()
        }
    }

    suspend fun saveAvailability(
        professional: ProfessionalProfile,
        slotItem: AvailabilitySlotItem,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid(liveMode)
        val slotId = slotItem.id.ifBlank { "slot_${professional.id}" }
        val savedSlot = slotItem.copy(
            id = slotId,
            professionalId = professional.id,
            userId = uid,
            updatedAt = Timestamp.now()
        )
        if (!liveMode) {
            _personalDemoState.update { state ->
                val list = listOf(savedSlot) + state.availabilitySlots.filterNot { it.userId == uid || it.professionalId == professional.id }
                state.copy(availabilitySlots = list)
            }
            sharedRepo.updateSharedDemoState { shared ->
                shared.copy(
                    professionals = shared.professionals.map { p ->
                        if (p.id == professional.id) p.copy(
                            availabilityToday = savedSlot.availableToday,
                            homeVisitEnabled = savedSlot.homeVisitEnabled,
                            onlineEnabled = savedSlot.onlineEnabled,
                            updatedAt = Timestamp.now()
                        ) else p
                    }
                )
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("availabilitySlots/$slotId") {
            val docRef = db.collection("availabilitySlots").document(slotId)
            val snap = docRef.get().await()
            val data = mapOf(
                "professionalId" to professional.id,
                "userId" to uid,
                "timeSlots" to savedSlot.timeSlots,
                "leaveDates" to savedSlot.leaveDates,
                "serviceAreas" to savedSlot.serviceAreas,
                "homeVisitEnabled" to savedSlot.homeVisitEnabled,
                "onlineEnabled" to savedSlot.onlineEnabled,
                "availableToday" to savedSlot.availableToday,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(data).await()
            } else {
                docRef.set(data + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            db.collection("professionals").document(professional.id).update(
                mapOf(
                    "availabilityToday" to savedSlot.availableToday,
                    "homeVisitEnabled" to savedSlot.homeVisitEnabled,
                    "onlineEnabled" to savedSlot.onlineEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun requestWithdrawal(
        professional: ProfessionalProfile,
        amountPkr: Long,
        method: String,
        accountTitle: String,
        maskedAccountNo: String,
        liveMode: Boolean
    ): Result<WithdrawalRequestItem> {
        val uid = currentUid(liveMode)
        val wdrId = "wdr_${UUID.randomUUID().toString().take(8)}"
        val ref = "HC-WDR-${Random.nextInt(1000, 9999)}"
        val request = WithdrawalRequestItem(
            id = wdrId,
            userId = uid,
            professionalId = professional.id,
            professionalName = professional.name,
            amountPkr = amountPkr,
            method = method,
            accountTitle = accountTitle.trim(),
            maskedAccountNo = maskedAccountNo.trim(),
            status = "pending",
            referenceNo = ref,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        if (!liveMode) {
            _personalDemoState.update { it.copy(withdrawals = listOf(request) + it.withdrawals) }
            sharedRepo.updateSharedDemoState { shared ->
                val notif = NotificationItem(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = uid,
                    targetSegment = "professionals",
                    channel = "Push (Sim)",
                    title = "Simulated Withdrawal Queued ($ref)",
                    body = "PKR $amountPkr via $method logged as prototype payout request.",
                    read = false,
                    createdAt = Timestamp.now()
                )
                shared.copy(notifications = listOf(notif) + shared.notifications)
            }
            return Result.success(request)
        }

        val writeRes = sharedRepo.executeFirestoreWrite("withdrawals/$wdrId") {
            db.collection("withdrawals").document(wdrId).set(
                mapOf(
                    "userId" to uid,
                    "professionalId" to professional.id,
                    "professionalName" to professional.name,
                    "amountPkr" to amountPkr,
                    "method" to method,
                    "accountTitle" to request.accountTitle,
                    "maskedAccountNo" to request.maskedAccountNo,
                    "status" to "pending",
                    "referenceNo" to ref,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        return if (writeRes.isSuccess) Result.success(request)
        else Result.failure(writeRes.exceptionOrNull() ?: Exception("Withdrawal failed"))
    }

    suspend fun updateProfessionalProfile(
        updated: ProfessionalProfile,
        sensitiveCredentialChanged: Boolean,
        liveMode: Boolean
    ): Result<Unit> {
        val nextStatus = if (sensitiveCredentialChanged) "pending" else updated.approvalStatus
        val nextBadge = if (sensitiveCredentialChanged) "Pending" else updated.verificationBadge
        val saved = updated.copy(
            approvalStatus = nextStatus,
            verificationBadge = nextBadge,
            updatedAt = Timestamp.now()
        )

        if (!liveMode) {
            sharedRepo.updateSharedDemoState { shared ->
                val notif = if (sensitiveCredentialChanged) {
                    NotificationItem(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = saved.userId,
                        targetSegment = "professionals",
                        channel = "WhatsApp + Push (Sim)",
                        title = "Re-Approval Triggered",
                        body = "Sensitive licence/CNIC details updated — moved to Admin Approval Queue.",
                        read = false,
                        createdAt = Timestamp.now()
                    )
                } else null
                shared.copy(
                    professionals = shared.professionals.map { if (it.id == saved.id) saved else it },
                    notifications = if (notif != null) listOf(notif) + shared.notifications else shared.notifications
                )
            }
            return Result.success(Unit)
        }

        return sharedRepo.executeFirestoreWrite("professionals/${saved.id}") {
            val payload = if (sensitiveCredentialChanged) {
                mapOf(
                    "name" to saved.name,
                    "category" to saved.category,
                    "speciality" to saved.speciality,
                    "city" to saved.city,
                    "area" to saved.area,
                    "gender" to saved.gender,
                    "languages" to saved.languages,
                    "licenceNo" to saved.licenceNo,
                    "maskedCnic" to saved.maskedCnic,
                    "experienceYears" to saved.experienceYears,
                    "feePkr" to saved.feePkr,
                    "verificationBadge" to "Pending",
                    "approvalStatus" to "pending",
                    "homeVisitEnabled" to saved.homeVisitEnabled,
                    "onlineEnabled" to saved.onlineEnabled,
                    "availabilityToday" to saved.availabilityToday,
                    "bio" to saved.bio,
                    "photoUrl" to saved.photoUrl,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "bio" to saved.bio,
                    "area" to saved.area,
                    "languages" to saved.languages,
                    "availabilityToday" to saved.availabilityToday,
                    "homeVisitEnabled" to saved.homeVisitEnabled,
                    "onlineEnabled" to saved.onlineEnabled,
                    "photoUrl" to saved.photoUrl,
                    "feePkr" to saved.feePkr,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("professionals").document(saved.id).update(payload).await()
        }
    }

    suspend fun uploadDocument(
        professional: ProfessionalProfile,
        docType: String,
        title: String,
        cloudinaryUrl: String,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid(liveMode)
        val docId = "doc_${UUID.randomUUID().toString().take(8)}"
        val doc = ProfessionalDocument(
            id = docId,
            professionalId = professional.id,
            userId = uid,
            docType = docType,
            title = title.trim(),
            cloudinaryUrl = cloudinaryUrl.ifBlank { "cloudinary://pending_upload" },
            status = "pending",
            reviewNote = "Uploaded by professional — awaiting Admin check",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { shared ->
                shared.copy(documents = listOf(doc) + shared.documents)
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("professionalDocuments/$docId") {
            db.collection("professionalDocuments").document(docId).set(
                mapOf(
                    "professionalId" to doc.professionalId,
                    "userId" to uid,
                    "docType" to doc.docType,
                    "title" to doc.title,
                    "cloudinaryUrl" to doc.cloudinaryUrl,
                    "status" to "pending",
                    "reviewNote" to doc.reviewNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun replyToReview(
        reviewId: String,
        replyText: String,
        liveMode: Boolean
    ): Result<Unit> {
        if (!liveMode) {
            _personalDemoState.update { state ->
                state.copy(
                    reviews = state.reviews.map {
                        if (it.id == reviewId) it.copy(professionalReply = replyText.trim()) else it
                    }
                )
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("reviews/$reviewId") {
            db.collection("reviews").document(reviewId).update(
                mapOf("professionalReply" to replyText.trim())
            ).await()
        }
    }

    suspend fun markNotificationRead(notificationId: String, liveMode: Boolean) {
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s ->
                s.copy(notifications = s.notifications.map { if (it.id == notificationId) it.copy(read = true) else it })
            }
            return
        }
        sharedRepo.executeFirestoreWrite("notifications/$notificationId") {
            db.collection("notifications").document(notificationId).update(mapOf("read" to true)).await()
        }
    }

    suspend fun submitComplaint(
        reporterName: String,
        subject: String,
        category: String,
        description: String,
        liveMode: Boolean
    ): Result<String> {
        val uid = currentUid(liveMode)
        val cmpId = "cmp_${UUID.randomUUID().toString().take(8)}"
        val refNo = "HC-CMP-${Random.nextInt(2000, 9999)}"
        val ticket = ComplaintTicket(
            id = cmpId,
            userId = uid,
            referenceNo = refNo,
            reporterName = reporterName,
            reporterRole = "professional",
            subject = subject.trim(),
            description = description.trim(),
            category = category,
            status = "open",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s -> s.copy(complaints = listOf(ticket) + s.complaints) }
            return Result.success(refNo)
        }
        val res = sharedRepo.executeFirestoreWrite("complaints/$cmpId") {
            db.collection("complaints").document(cmpId).set(
                mapOf(
                    "userId" to uid,
                    "referenceNo" to refNo,
                    "reporterName" to reporterName,
                    "reporterRole" to "professional",
                    "subject" to ticket.subject,
                    "description" to ticket.description,
                    "category" to category,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        return if (res.isSuccess) Result.success(refNo)
        else Result.failure(res.exceptionOrNull() ?: Exception("Complaint failed"))
    }
}

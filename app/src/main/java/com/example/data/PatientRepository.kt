/**
 * HOMIGO CARE — Patient App Repository (Screens PA-01 to PA-19)
 * Technology: Kotlin / Coroutines / Flow / Firebase Firestore (Least-Privilege Scoped Queries + Shared Demo Store)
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

data class PatientPersonalState(
    val profile: PatientProfile = DemoSeedData.patientProfile(),
    val medicalRecords: List<MedicalRecordItem> = DemoSeedData.medicalRecords(),
    val familyMembers: List<FamilyMemberItem> = DemoSeedData.familyMembers(),
    val walletTransactions: List<WalletTransactionItem> = DemoSeedData.walletTransactions(),
    val reviews: List<PatientReviewItem> = DemoSeedData.patientReviews()
)

data class PatientWorkspaceSnapshot(
    val profile: PatientProfile = DemoSeedData.patientProfile(),
    val approvedProfessionals: List<ProfessionalProfile> = emptyList(),
    val categories: List<ServiceCategory> = emptyList(),
    val services: List<HealthcareService> = emptyList(),
    val appointments: List<AppointmentRecord> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val complaints: List<ComplaintTicket> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val contentPages: List<ContentPage> = emptyList(),
    val medicalRecords: List<MedicalRecordItem> = emptyList(),
    val familyMembers: List<FamilyMemberItem> = emptyList(),
    val walletTransactions: List<WalletTransactionItem> = emptyList(),
    val reviews: List<PatientReviewItem> = emptyList(),
    val settings: AdminIntegrationSettings = DemoSeedData.defaultSettings()
) {
    val simulatedWalletBalancePkr: Long
        get() {
            val credits = walletTransactions.filter { it.txType == "credit" }.sumOf { it.amountPkr }
            val debits = walletTransactions.filter { it.txType != "credit" }.sumOf { it.amountPkr }
            return (credits - debits).coerceAtLeast(0L)
        }
}

class PatientRepository(
    private val sharedRepo: HomigoRepository
) {
    private val db get() = sharedRepo.dbInstance
    private val auth get() = sharedRepo.authInstance

    val sharedDemoState: StateFlow<AdminDashboardSnapshot> = sharedRepo.demoState

    private val _personalDemoState = MutableStateFlow(PatientPersonalState())
    val personalDemoState: StateFlow<PatientPersonalState> = _personalDemoState.asStateFlow()

    fun currentUid(): String = auth.currentUser?.uid ?: "demo_patient_ali"

    private fun <T> observeQuery(
        path: String,
        clazz: Class<T>,
        queryBuilder: (String) -> Query
    ): Flow<List<T>> = flow {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required for live Patient queries.")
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

    fun observeApprovedProfessionalsLive(): Flow<List<ProfessionalProfile>> =
        observeQuery("professionals", ProfessionalProfile::class.java) {
            db.collection("professionals").whereEqualTo("approvalStatus", "approved")
        }

    fun observeActiveCategoriesLive(): Flow<List<ServiceCategory>> =
        observeQuery("categories", ServiceCategory::class.java) {
            db.collection("categories").whereEqualTo("active", true)
        }

    fun observeActiveServicesLive(): Flow<List<HealthcareService>> =
        observeQuery("services", HealthcareService::class.java) {
            db.collection("services").whereEqualTo("active", true)
        }

    fun observeMyAppointmentsLive(): Flow<List<AppointmentRecord>> =
        observeQuery("appointments", AppointmentRecord::class.java) { uid ->
            db.collection("appointments").whereEqualTo("userId", uid)
        }

    fun observeMyPaymentsLive(): Flow<List<PaymentRecord>> =
        observeQuery("payments", PaymentRecord::class.java) { uid ->
            db.collection("payments").whereEqualTo("userId", uid)
        }

    fun observeMyComplaintsLive(): Flow<List<ComplaintTicket>> =
        observeQuery("complaints", ComplaintTicket::class.java) { uid ->
            db.collection("complaints").whereEqualTo("userId", uid)
        }

    fun observeAllNotificationsLive(): Flow<List<NotificationItem>> =
        observeQuery("notifications", NotificationItem::class.java) {
            db.collection("notifications").whereEqualTo("targetSegment", "all")
        }

    fun observeContentPagesLive(): Flow<List<ContentPage>> =
        sharedRepo.observeContentPagesLive()

    fun observeMyPatientProfileLive(): Flow<List<PatientProfile>> =
        observeQuery("patients", PatientProfile::class.java) { uid ->
            db.collection("patients").whereEqualTo("userId", uid)
        }

    fun observeMyMedicalRecordsLive(): Flow<List<MedicalRecordItem>> =
        observeQuery("medicalRecords", MedicalRecordItem::class.java) { uid ->
            db.collection("medicalRecords").whereEqualTo("userId", uid)
        }

    fun observeMyFamilyMembersLive(): Flow<List<FamilyMemberItem>> =
        observeQuery("familyMembers", FamilyMemberItem::class.java) { uid ->
            db.collection("familyMembers").whereEqualTo("userId", uid)
        }

    fun observeMyWalletTransactionsLive(): Flow<List<WalletTransactionItem>> =
        observeQuery("walletTransactions", WalletTransactionItem::class.java) { uid ->
            db.collection("walletTransactions").whereEqualTo("userId", uid)
        }

    fun observeReviewsLive(): Flow<List<PatientReviewItem>> =
        observeQuery("reviews", PatientReviewItem::class.java) {
            db.collection("reviews")
        }

    suspend fun savePatientProfile(
        profile: PatientProfile,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid()
        val updatedProfile = profile.copy(
            id = if (profile.id.isBlank()) uid else profile.id,
            userId = uid,
            updatedAt = Timestamp.now()
        )
        if (!liveMode) {
            _personalDemoState.update { it.copy(profile = updatedProfile) }
            sharedRepo.updateSharedDemoState { shared ->
                val exists = shared.users.any { it.userId == uid }
                val newUsers = if (exists) {
                    shared.users.map { u ->
                        if (u.userId == uid) u.copy(name = updatedProfile.name, phone = updatedProfile.phone, city = updatedProfile.city) else u
                    }
                } else {
                    listOf(
                        UserAccount(
                            id = uid,
                            userId = uid,
                            name = updatedProfile.name,
                            phone = updatedProfile.phone,
                            role = "patient",
                            city = updatedProfile.city,
                            status = "active"
                        )
                    ) + shared.users
                }
                shared.copy(users = newUsers)
            }
            return Result.success(Unit)
        }

        return sharedRepo.executeFirestoreWrite("patients/$uid") {
            val docRef = db.collection("patients").document(uid)
            val snap = docRef.get().await()
            val data = mapOf(
                "userId" to uid,
                "name" to updatedProfile.name,
                "phone" to updatedProfile.phone,
                "city" to updatedProfile.city,
                "area" to updatedProfile.area,
                "gender" to updatedProfile.gender,
                "dob" to updatedProfile.dob,
                "address" to updatedProfile.address,
                "emergencyContactName" to updatedProfile.emergencyContactName,
                "emergencyContactPhone" to updatedProfile.emergencyContactPhone,
                "bloodGroup" to updatedProfile.bloodGroup,
                "allergies" to updatedProfile.allergies,
                "medications" to updatedProfile.medications,
                "chronicConditions" to updatedProfile.chronicConditions,
                "photoUrl" to updatedProfile.photoUrl,
                "sharePassportConsent" to updatedProfile.sharePassportConsent,
                "consentTerms" to updatedProfile.consentTerms,
                "consentHealthData" to updatedProfile.consentHealthData,
                "consentLocation" to updatedProfile.consentLocation,
                "consentMarketing" to updatedProfile.consentMarketing,
                "deleteRequested" to updatedProfile.deleteRequested,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(data).await()
            } else {
                docRef.set(data + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    suspend fun createPatientBooking(
        professional: ProfessionalProfile,
        service: HealthcareService,
        patientProfile: PatientProfile,
        bookingForName: String,
        visitMode: String,
        scheduledSlot: String,
        address: String,
        genderPreference: String,
        chaperoneRequested: Boolean,
        paymentMethod: String,
        liveMode: Boolean
    ): Result<AppointmentRecord> {
        val uid = currentUid()
        val apptId = "appt_${UUID.randomUUID().toString().take(8)}"
        val payId = "pay_${UUID.randomUUID().toString().take(8)}"
        val wtxId = "wtx_${UUID.randomUUID().toString().take(8)}"
        val receiptNo = "HC-RCP-${Random.nextInt(6000, 9999)}"
        val arrivalOtp = Random.nextInt(1000, 9999).toString()

        val profFee = professional.feePkr.coerceAtLeast(service.minFeePkr)
        val platformFee = service.platformFeePkr
        val travelFee = if (visitMode == "home") service.travelFeePkr else 0L
        val totalFee = profFee + platformFee + travelFee
        val payStatus = if (paymentMethod.contains("Cash", ignoreCase = true)) "pending" else "paid"

        val record = AppointmentRecord(
            id = apptId,
            userId = uid,
            patientName = bookingForName.ifBlank { patientProfile.name },
            patientPhone = patientProfile.phone,
            professionalId = professional.id,
            professionalUserId = professional.userId,
            professionalName = professional.name,
            category = professional.category,
            serviceTitle = service.title,
            city = patientProfile.city,
            area = address.ifBlank { patientProfile.area },
            visitMode = visitMode,
            scheduledSlot = scheduledSlot,
            status = "pending",
            arrivalOtp = arrivalOtp,
            professionalFeePkr = profFee,
            platformFeePkr = platformFee,
            travelFeePkr = travelFee,
            totalFeePkr = totalFee,
            paymentMethod = paymentMethod,
            paymentStatus = payStatus,
            redFlagChecked = true,
            genderPreference = genderPreference,
            chaperoneRequested = chaperoneRequested,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        val payment = PaymentRecord(
            id = payId,
            userId = uid,
            appointmentId = apptId,
            patientName = record.patientName,
            professionalName = professional.name,
            amountPkr = totalFee,
            platformFeePkr = platformFee,
            method = paymentMethod,
            status = payStatus,
            receiptNo = receiptNo,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        val walletTx = WalletTransactionItem(
            id = wtxId,
            userId = uid,
            title = "${service.title} — ${professional.name}",
            amountPkr = totalFee,
            txType = "simulated_fee",
            method = paymentMethod,
            receiptNo = receiptNo,
            createdAt = Timestamp.now()
        )

        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s ->
                val notif = NotificationItem(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = uid,
                    targetSegment = "single",
                    channel = "WhatsApp + Email (Sim)",
                    title = "Booking Confirmed (Pending Pro Accept)",
                    body = "${service.title} with ${professional.name} ($scheduledSlot). Arrival OTP: $arrivalOtp",
                    read = false,
                    createdAt = Timestamp.now()
                )
                s.copy(
                    appointments = listOf(record) + s.appointments,
                    payments = listOf(payment) + s.payments,
                    notifications = listOf(notif) + s.notifications
                )
            }
            _personalDemoState.update { p ->
                p.copy(walletTransactions = listOf(walletTx) + p.walletTransactions)
            }
            return Result.success(record)
        }

        val writeRes = sharedRepo.executeFirestoreWrite("appointments/$apptId") {
            val batch = db.batch()
            batch.set(
                db.collection("appointments").document(apptId),
                mapOf(
                    "userId" to uid,
                    "patientName" to record.patientName,
                    "patientPhone" to record.patientPhone,
                    "professionalId" to record.professionalId,
                    "professionalUserId" to record.professionalUserId,
                    "professionalName" to record.professionalName,
                    "category" to record.category,
                    "serviceTitle" to record.serviceTitle,
                    "city" to record.city,
                    "area" to record.area,
                    "visitMode" to record.visitMode,
                    "scheduledSlot" to record.scheduledSlot,
                    "status" to "pending",
                    "arrivalOtp" to arrivalOtp,
                    "professionalFeePkr" to profFee,
                    "platformFeePkr" to platformFee,
                    "travelFeePkr" to travelFee,
                    "totalFeePkr" to totalFee,
                    "paymentMethod" to paymentMethod,
                    "paymentStatus" to payStatus,
                    "redFlagChecked" to true,
                    "genderPreference" to genderPreference,
                    "chaperoneRequested" to chaperoneRequested,
                    "reason" to "",
                    "rating" to 0.0,
                    "reviewComment" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("payments").document(payId),
                mapOf(
                    "userId" to uid,
                    "appointmentId" to apptId,
                    "patientName" to record.patientName,
                    "professionalName" to professional.name,
                    "amountPkr" to totalFee,
                    "platformFeePkr" to platformFee,
                    "method" to paymentMethod,
                    "status" to payStatus,
                    "receiptNo" to receiptNo,
                    "refundReason" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("walletTransactions").document(wtxId),
                mapOf(
                    "userId" to uid,
                    "title" to walletTx.title,
                    "amountPkr" to totalFee,
                    "txType" to "simulated_fee",
                    "method" to paymentMethod,
                    "receiptNo" to receiptNo,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
        return writeRes.map { record }
    }

    suspend fun updatePatientAppointment(
        appointmentId: String,
        newStatus: String,
        newSlot: String? = null,
        reason: String = "",
        liveMode: Boolean
    ): Result<Unit> {
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s ->
                s.copy(
                    appointments = s.appointments.map { a ->
                        if (a.id == appointmentId) a.copy(
                            status = newStatus,
                            scheduledSlot = newSlot ?: a.scheduledSlot,
                            reason = reason.ifBlank { a.reason },
                            updatedAt = Timestamp.now()
                        ) else a
                    }
                )
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("appointments/$appointmentId") {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "reason" to reason,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newSlot != null) updates["scheduledSlot"] = newSlot
            db.collection("appointments").document(appointmentId).update(updates).await()
        }
    }

    suspend fun submitPatientReview(
        appointment: AppointmentRecord,
        patientName: String,
        rating: Double,
        comment: String,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid()
        val revId = "rev_${UUID.randomUUID().toString().take(8)}"
        val review = PatientReviewItem(
            id = revId,
            userId = uid,
            appointmentId = appointment.id,
            professionalId = appointment.professionalId,
            patientName = patientName.ifBlank { appointment.patientName },
            rating = rating,
            comment = comment,
            createdAt = Timestamp.now()
        )
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s ->
                s.copy(
                    appointments = s.appointments.map { a ->
                        if (a.id == appointment.id) a.copy(rating = rating, reviewComment = comment) else a
                    }
                )
            }
            _personalDemoState.update { p -> p.copy(reviews = listOf(review) + p.reviews) }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("reviews/$revId") {
            val batch = db.batch()
            batch.set(
                db.collection("reviews").document(revId),
                mapOf(
                    "userId" to uid,
                    "appointmentId" to appointment.id,
                    "professionalId" to appointment.professionalId,
                    "patientName" to review.patientName,
                    "rating" to rating,
                    "comment" to comment,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("appointments").document(appointment.id),
                mapOf(
                    "rating" to rating,
                    "reviewComment" to comment,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
    }

    suspend fun addMedicalRecord(
        title: String,
        recordType: String,
        doctorOrLabName: String,
        recordDate: String,
        notes: String,
        imageUrl: String,
        liveMode: Boolean
    ): Result<Unit> {
        val uid = currentUid()
        val recId = "rec_${UUID.randomUUID().toString().take(8)}"
        val item = MedicalRecordItem(
            id = recId,
            userId = uid,
            title = title,
            recordType = recordType,
            doctorOrLabName = doctorOrLabName,
            recordDate = recordDate,
            notes = notes,
            imageUrl = imageUrl,
            createdAt = Timestamp.now()
        )
        if (!liveMode) {
            _personalDemoState.update { p -> p.copy(medicalRecords = listOf(item) + p.medicalRecords) }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("medicalRecords/$recId") {
            db.collection("medicalRecords").document(recId).set(
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "recordType" to recordType,
                    "doctorOrLabName" to doctorOrLabName,
                    "recordDate" to recordDate,
                    "notes" to notes,
                    "imageUrl" to imageUrl,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteMedicalRecord(recordId: String, liveMode: Boolean): Result<Unit> {
        if (!liveMode) {
            _personalDemoState.update { p -> p.copy(medicalRecords = p.medicalRecords.filterNot { it.id == recordId }) }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("medicalRecords/$recordId") {
            db.collection("medicalRecords").document(recordId).delete().await()
        }
    }

    suspend fun upsertFamilyMember(member: FamilyMemberItem, liveMode: Boolean): Result<Unit> {
        val uid = currentUid()
        val id = if (member.id.isBlank()) "fam_${UUID.randomUUID().toString().take(8)}" else member.id
        val saved = member.copy(id = id, userId = uid, createdAt = member.createdAt ?: Timestamp.now())
        if (!liveMode) {
            _personalDemoState.update { p ->
                val exists = p.familyMembers.any { it.id == id }
                val updated = if (exists) p.familyMembers.map { if (it.id == id) saved else it } else listOf(saved) + p.familyMembers
                p.copy(familyMembers = updated)
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("familyMembers/$id") {
            db.collection("familyMembers").document(id).set(
                mapOf(
                    "userId" to uid,
                    "name" to saved.name,
                    "relation" to saved.relation,
                    "ageYears" to saved.ageYears,
                    "gender" to saved.gender,
                    "bloodGroup" to saved.bloodGroup,
                    "allergies" to saved.allergies,
                    "consentAuthorized" to saved.consentAuthorized,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun removeFamilyMember(memberId: String, liveMode: Boolean): Result<Unit> {
        if (!liveMode) {
            _personalDemoState.update { p -> p.copy(familyMembers = p.familyMembers.filterNot { it.id == memberId }) }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("familyMembers/$memberId") {
            db.collection("familyMembers").document(memberId).delete().await()
        }
    }

    suspend fun submitPatientComplaint(
        reporterName: String,
        subject: String,
        category: String,
        description: String,
        liveMode: Boolean
    ): Result<String> {
        val uid = currentUid()
        val cmpId = "cmp_${UUID.randomUUID().toString().take(8)}"
        val refNo = "HC-CMP-${Random.nextInt(2000, 9999)}"
        val ticket = ComplaintTicket(
            id = cmpId,
            userId = uid,
            referenceNo = refNo,
            reporterName = reporterName,
            reporterRole = "patient",
            subject = subject,
            description = description,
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
                    "reporterRole" to "patient",
                    "subject" to subject,
                    "description" to description,
                    "category" to category,
                    "status" to "open",
                    "assignedTo" to "",
                    "adminReply" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        return res.map { refNo }
    }

    suspend fun markNotificationRead(notificationId: String, liveMode: Boolean): Result<Unit> {
        if (!liveMode) {
            sharedRepo.updateSharedDemoState { s ->
                s.copy(notifications = s.notifications.map { if (it.id == notificationId) it.copy(read = true) else it })
            }
            return Result.success(Unit)
        }
        return sharedRepo.executeFirestoreWrite("notifications/$notificationId") {
            db.collection("notifications").document(notificationId).update("read", true).await()
        }
    }

    fun markAllNotificationsReadLocal() {
        sharedRepo.updateSharedDemoState { s ->
            s.copy(notifications = s.notifications.map { it.copy(read = true) })
        }
    }
}

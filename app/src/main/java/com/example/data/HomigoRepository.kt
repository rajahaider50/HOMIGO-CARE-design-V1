/**
 * HOMIGO CARE — Dual-Mode Repository (Firebase Firestore Live Sync + Offline Demo Pitching Store)
 * Technology: Kotlin / Coroutines / Flow / FirebaseFirestore(R.string.firestore_database_id)
 */
package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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

data class AdminDashboardSnapshot(
    val users: List<UserAccount> = emptyList(),
    val professionals: List<ProfessionalProfile> = emptyList(),
    val documents: List<ProfessionalDocument> = emptyList(),
    val categories: List<ServiceCategory> = emptyList(),
    val services: List<HealthcareService> = emptyList(),
    val appointments: List<AppointmentRecord> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val complaints: List<ComplaintTicket> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val contentPages: List<ContentPage> = emptyList(),
    val auditLogs: List<AuditLog> = emptyList(),
    val settings: AdminIntegrationSettings = DemoSeedData.defaultSettings()
)

class HomigoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        FirebaseAuth.getInstance()
    )

    private val _demoState = MutableStateFlow(
        AdminDashboardSnapshot(
            users = DemoSeedData.users(),
            professionals = DemoSeedData.professionals(),
            documents = DemoSeedData.professionalDocuments(),
            categories = DemoSeedData.categories(),
            services = DemoSeedData.services(),
            appointments = DemoSeedData.appointments(),
            payments = DemoSeedData.payments(),
            complaints = DemoSeedData.complaints(),
            notifications = DemoSeedData.notifications(),
            contentPages = DemoSeedData.contentPages(),
            auditLogs = DemoSeedData.auditLogs(),
            settings = DemoSeedData.defaultSettings()
        )
    )
    val demoState: StateFlow<AdminDashboardSnapshot> = _demoState.asStateFlow()

    internal val dbInstance: FirebaseFirestore get() = db
    internal val authInstance: FirebaseAuth get() = auth
    internal fun updateSharedDemoState(transform: (AdminDashboardSnapshot) -> AdminDashboardSnapshot) {
        _demoState.update(transform)
    }

    fun currentActorEmail(): String = auth.currentUser?.email ?: "admin@homigocare.pk"
    fun currentActorUid(): String = auth.currentUser?.uid ?: "demo_admin_main"

    // --- Live Firestore Observation Flows (require authenticated user) ---
    private fun <T> observeCollection(
        collection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required for live Firestore reads.")
        emit(emptyList())
        db.collection(collection)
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
                    handleFirestoreError(ex, OperationType.LIST, collection)
                }
                throw error
            }
            .collect { emit(it) }
    }

    fun observeUsersLive(): Flow<List<UserAccount>> = observeCollection("users", UserAccount::class.java)
    fun observeProfessionalsLive(): Flow<List<ProfessionalProfile>> = observeCollection("professionals", ProfessionalProfile::class.java)
    fun observeDocumentsLive(): Flow<List<ProfessionalDocument>> = observeCollection("professionalDocuments", ProfessionalDocument::class.java)
    fun observeCategoriesLive(): Flow<List<ServiceCategory>> = observeCollection("categories", ServiceCategory::class.java)
    fun observeServicesLive(): Flow<List<HealthcareService>> = observeCollection("services", HealthcareService::class.java)
    fun observeAppointmentsLive(): Flow<List<AppointmentRecord>> = observeCollection("appointments", AppointmentRecord::class.java)
    fun observePaymentsLive(): Flow<List<PaymentRecord>> = observeCollection("payments", PaymentRecord::class.java)
    fun observeComplaintsLive(): Flow<List<ComplaintTicket>> = observeCollection("complaints", ComplaintTicket::class.java)
    fun observeNotificationsLive(): Flow<List<NotificationItem>> = observeCollection("notifications", NotificationItem::class.java)
    fun observeContentPagesLive(): Flow<List<ContentPage>> = observeCollection("contentPages", ContentPage::class.java)
    fun observeAuditLogsLive(): Flow<List<AuditLog>> = observeCollection("auditLogs", AuditLog::class.java)
    fun observeAppSettingsLive(): Flow<List<AppSetting>> = observeCollection("appSettings", AppSetting::class.java)

    // --- Master PDF v6.0 Section 5: Auto-Seed Empty Collections on First Run ---
    suspend fun seedInitialCollectionsIfEmpty(): Result<Unit> = runFirestoreWrite("seed_collections") {
        val uid = requireLiveUid()
        val email = currentActorEmail()
        val existingCats = db.collection("categories").limit(1).get().await()
        if (!existingCats.isEmpty) return@runFirestoreWrite

        val batch = db.batch()
        DemoSeedData.users().forEach { u ->
            batch.set(
                db.collection("users").document(u.id),
                mapOf(
                    "userId" to u.userId,
                    "name" to u.name,
                    "email" to u.email,
                    "phone" to u.phone,
                    "role" to u.role,
                    "adminSubRole" to u.adminSubRole,
                    "city" to u.city,
                    "status" to u.status,
                    "photoUrl" to u.photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.professionals().forEach { p ->
            batch.set(
                db.collection("professionals").document(p.id),
                mapOf(
                    "userId" to p.userId,
                    "name" to p.name,
                    "category" to p.category,
                    "speciality" to p.speciality,
                    "city" to p.city,
                    "area" to p.area,
                    "gender" to p.gender,
                    "languages" to p.languages,
                    "licenceNo" to p.licenceNo,
                    "maskedCnic" to p.maskedCnic,
                    "experienceYears" to p.experienceYears,
                    "feePkr" to p.feePkr,
                    "rating" to p.rating,
                    "reviewCount" to p.reviewCount,
                    "approvalStatus" to p.approvalStatus,
                    "verificationBadge" to p.verificationBadge,
                    "homeVisitEnabled" to p.homeVisitEnabled,
                    "onlineEnabled" to p.onlineEnabled,
                    "availabilityToday" to p.availabilityToday,
                    "bio" to p.bio,
                    "photoUrl" to p.photoUrl,
                    "rejectionReason" to p.rejectionReason,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.professionalDocuments().forEach { d ->
            batch.set(
                db.collection("professionalDocuments").document(d.id),
                mapOf(
                    "professionalId" to d.professionalId,
                    "userId" to d.userId,
                    "docType" to d.docType,
                    "title" to d.title,
                    "cloudinaryUrl" to d.cloudinaryUrl,
                    "status" to d.status,
                    "reviewNote" to d.reviewNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.categories().forEach { c ->
            batch.set(
                db.collection("categories").document(c.id),
                mapOf(
                    "name" to c.name,
                    "iconKey" to c.iconKey,
                    "description" to c.description,
                    "active" to c.active,
                    "sortOrder" to c.sortOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.services().forEach { s ->
            batch.set(
                db.collection("services").document(s.id),
                mapOf(
                    "categoryId" to s.categoryId,
                    "categoryName" to s.categoryName,
                    "title" to s.title,
                    "description" to s.description,
                    "minFeePkr" to s.minFeePkr,
                    "maxFeePkr" to s.maxFeePkr,
                    "platformFeePkr" to s.platformFeePkr,
                    "travelFeePkr" to s.travelFeePkr,
                    "imageUrl" to s.imageUrl,
                    "active" to s.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.appointments().forEach { a ->
            batch.set(
                db.collection("appointments").document(a.id),
                mapOf(
                    "userId" to a.userId,
                    "patientName" to a.patientName,
                    "patientPhone" to a.patientPhone,
                    "professionalId" to a.professionalId,
                    "professionalUserId" to a.professionalUserId,
                    "professionalName" to a.professionalName,
                    "category" to a.category,
                    "serviceTitle" to a.serviceTitle,
                    "city" to a.city,
                    "area" to a.area,
                    "visitMode" to a.visitMode,
                    "scheduledSlot" to a.scheduledSlot,
                    "status" to a.status,
                    "arrivalOtp" to a.arrivalOtp,
                    "professionalFeePkr" to a.professionalFeePkr,
                    "platformFeePkr" to a.platformFeePkr,
                    "travelFeePkr" to a.travelFeePkr,
                    "totalFeePkr" to a.totalFeePkr,
                    "paymentMethod" to a.paymentMethod,
                    "paymentStatus" to a.paymentStatus,
                    "redFlagChecked" to a.redFlagChecked,
                    "genderPreference" to a.genderPreference,
                    "chaperoneRequested" to a.chaperoneRequested,
                    "reason" to a.reason,
                    "rating" to a.rating,
                    "reviewComment" to a.reviewComment,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.payments().forEach { p ->
            batch.set(
                db.collection("payments").document(p.id),
                mapOf(
                    "userId" to p.userId,
                    "appointmentId" to p.appointmentId,
                    "patientName" to p.patientName,
                    "professionalName" to p.professionalName,
                    "amountPkr" to p.amountPkr,
                    "platformFeePkr" to p.platformFeePkr,
                    "method" to p.method,
                    "status" to p.status,
                    "receiptNo" to p.receiptNo,
                    "refundReason" to p.refundReason,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.complaints().forEach { c ->
            batch.set(
                db.collection("complaints").document(c.id),
                mapOf(
                    "userId" to c.userId,
                    "referenceNo" to c.referenceNo,
                    "reporterName" to c.reporterName,
                    "reporterRole" to c.reporterRole,
                    "subject" to c.subject,
                    "description" to c.description,
                    "category" to c.category,
                    "status" to c.status,
                    "assignedTo" to c.assignedTo,
                    "adminReply" to c.adminReply,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        DemoSeedData.contentPages().forEach { page ->
            batch.set(
                db.collection("contentPages").document(page.id),
                mapOf(
                    "slug" to page.slug,
                    "titleEn" to page.titleEn,
                    "titleUrdu" to page.titleUrdu,
                    "bodyEn" to page.bodyEn,
                    "bodyRomanUrdu" to page.bodyRomanUrdu,
                    "bodyUrdu" to page.bodyUrdu,
                    "updatedBy" to email,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            db.collection("auditLogs").document("audit_seed_initial"),
            mapOf(
                "actorUid" to uid,
                "actorEmail" to email,
                "actorRole" to "super_admin",
                "action" to "AUTO_SEED_COLLECTIONS",
                "targetCollection" to "system",
                "targetId" to "initial_seed",
                "reason" to "First-run auto-collection seed (Section 5)",
                "details" to "Populated demo collections",
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Admin Actions (Each updates Live Firestore OR Demo State AND writes Audit Log) ---

    suspend fun approveOrRejectProfessional(
        professionalId: String,
        approve: Boolean,
        reason: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val newStatus = if (approve) "approved" else "rejected"
        val badge = if (approve) "Verified (demo)" else "Rejected"
        val action = if (approve) "APPROVE_PROFESSIONAL" else "REJECT_PROFESSIONAL"

        if (!liveMode) {
            _demoState.update { state ->
                val updatedPros = state.professionals.map {
                    if (it.id == professionalId) it.copy(
                        approvalStatus = newStatus,
                        verificationBadge = badge,
                        rejectionReason = if (approve) "" else reason,
                        updatedAt = Timestamp.now()
                    ) else it
                }
                val updatedDocs = state.documents.map {
                    if (it.professionalId == professionalId) it.copy(
                        status = if (approve) "approved" else "rejected",
                        reviewNote = reason
                    ) else it
                }
                val autoNotif = NotificationItem(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = professionalId,
                    targetSegment = "single",
                    channel = "WhatsApp + Email",
                    title = if (approve) "Profile Approved" else "Profile Rejected",
                    body = "Reason: $reason",
                    read = false,
                    createdAt = Timestamp.now()
                )
                state.copy(
                    professionals = updatedPros,
                    documents = updatedDocs,
                    notifications = listOf(autoNotif) + state.notifications,
                    auditLogs = listOf(createLocalAudit(action, "professionals", professionalId, reason, role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }

        return runFirestoreWrite("professionals/$professionalId") {
            db.collection("professionals").document(professionalId).update(
                mapOf(
                    "approvalStatus" to newStatus,
                    "verificationBadge" to badge,
                    "rejectionReason" to if (approve) "" else reason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit(action, "professionals", professionalId, reason, role, "Status -> $newStatus")
        }
    }

    suspend fun toggleUserBlock(
        userId: String,
        block: Boolean,
        reason: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val newStatus = if (block) "blocked" else "active"
        val action = if (block) "BLOCK_USER" else "UNBLOCK_USER"

        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    users = state.users.map { if (it.id == userId) it.copy(status = newStatus) else it },
                    auditLogs = listOf(createLocalAudit(action, "users", userId, reason, role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("users/$userId") {
            db.collection("users").document(userId).update(
                mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeLiveAudit(action, "users", userId, reason, role, "Status -> $newStatus")
        }
    }

    suspend fun updateAppointment(
        appointmentId: String,
        newStatus: String,
        newSlot: String,
        reason: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val action = "UPDATE_APPOINTMENT_${newStatus.uppercase()}"

        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    appointments = state.appointments.map {
                        if (it.id == appointmentId) it.copy(status = newStatus, scheduledSlot = newSlot, reason = reason) else it
                    },
                    auditLogs = listOf(createLocalAudit(action, "appointments", appointmentId, reason, role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("appointments/$appointmentId") {
            db.collection("appointments").document(appointmentId).update(
                mapOf(
                    "status" to newStatus,
                    "scheduledSlot" to newSlot,
                    "reason" to reason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit(action, "appointments", appointmentId, reason, role, "Slot: $newSlot")
        }
    }

    suspend fun upsertService(
        service: HealthcareService,
        isNew: Boolean,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val docId = if (isNew || service.id.isBlank()) "srv_${UUID.randomUUID().toString().take(8)}" else service.id
        val saved = service.copy(id = docId)

        if (!liveMode) {
            _demoState.update { state ->
                val list = if (state.services.any { it.id == docId }) {
                    state.services.map { if (it.id == docId) saved else it }
                } else listOf(saved) + state.services
                state.copy(
                    services = list,
                    auditLogs = listOf(createLocalAudit("UPSERT_SERVICE", "services", docId, "Service saved: ${saved.title}", role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }

        return runFirestoreWrite("services/$docId") {
            val payload = mutableMapOf<String, Any>(
                "categoryId" to saved.categoryId,
                "categoryName" to saved.categoryName,
                "title" to saved.title,
                "description" to saved.description,
                "minFeePkr" to saved.minFeePkr,
                "maxFeePkr" to saved.maxFeePkr,
                "platformFeePkr" to saved.platformFeePkr,
                "travelFeePkr" to saved.travelFeePkr,
                "imageUrl" to saved.imageUrl,
                "active" to saved.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                db.collection("services").document(docId).set(payload).await()
            } else {
                db.collection("services").document(docId).update(payload).await()
            }
            writeLiveAudit("UPSERT_SERVICE", "services", docId, "Service saved: ${saved.title}", role)
        }
    }

    suspend fun toggleCategoryActive(
        categoryId: String,
        active: Boolean,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    categories = state.categories.map { if (it.id == categoryId) it.copy(active = active) else it },
                    auditLogs = listOf(createLocalAudit("TOGGLE_CATEGORY", "categories", categoryId, "active=$active", role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("categories/$categoryId") {
            db.collection("categories").document(categoryId).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeLiveAudit("TOGGLE_CATEGORY", "categories", categoryId, "active=$active", role)
        }
    }

    suspend fun refundPayment(
        paymentId: String,
        reason: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    payments = state.payments.map {
                        if (it.id == paymentId) it.copy(status = "refunded", refundReason = reason) else it
                    },
                    auditLogs = listOf(createLocalAudit("REFUND_PAYMENT_SIM", "payments", paymentId, reason, role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("payments/$paymentId") {
            db.collection("payments").document(paymentId).update(
                mapOf(
                    "status" to "refunded",
                    "refundReason" to reason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit("REFUND_PAYMENT_SIM", "payments", paymentId, reason, role)
        }
    }

    suspend fun updateComplaint(
        complaintId: String,
        newStatus: String,
        assignedTo: String,
        reply: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    complaints = state.complaints.map {
                        if (it.id == complaintId) it.copy(status = newStatus, assignedTo = assignedTo, adminReply = reply) else it
                    },
                    auditLogs = listOf(createLocalAudit("UPDATE_COMPLAINT", "complaints", complaintId, "Status -> $newStatus: $reply", role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("complaints/$complaintId") {
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to newStatus,
                    "assignedTo" to assignedTo,
                    "adminReply" to reply,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit("UPDATE_COMPLAINT", "complaints", complaintId, "Status -> $newStatus: $reply", role)
        }
    }

    suspend fun sendNotification(
        targetSegment: String,
        channel: String,
        title: String,
        body: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val docId = "notif_${UUID.randomUUID().toString().take(8)}"
        val item = NotificationItem(
            id = docId,
            userId = if (targetSegment == "all") "all" else targetSegment,
            targetSegment = targetSegment,
            channel = channel,
            title = title,
            body = body,
            read = false,
            createdAt = Timestamp.now()
        )
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    notifications = listOf(item) + state.notifications,
                    auditLogs = listOf(createLocalAudit("SEND_NOTIFICATION", "notifications", docId, "$channel -> $targetSegment: $title", role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("notifications/$docId") {
            db.collection("notifications").document(docId).set(
                mapOf(
                    "userId" to item.userId,
                    "targetSegment" to targetSegment,
                    "channel" to channel,
                    "title" to title,
                    "body" to body,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit("SEND_NOTIFICATION", "notifications", docId, "$channel -> $targetSegment: $title", role)
        }
    }

    suspend fun saveContentPage(
        page: ContentPage,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        if (role != "super_admin") return Result.failure(IllegalStateException("Viewer role is read-only"))
        val actor = currentActorEmail()
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    contentPages = state.contentPages.map {
                        if (it.id == page.id) page.copy(updatedBy = actor, updatedAt = Timestamp.now()) else it
                    },
                    auditLogs = listOf(createLocalAudit("UPDATE_CONTENT_CMS", "contentPages", page.id, "Updated ${page.slug}", role)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }
        return runFirestoreWrite("contentPages/${page.id}") {
            db.collection("contentPages").document(page.id).update(
                mapOf(
                    "titleEn" to page.titleEn,
                    "titleUrdu" to page.titleUrdu,
                    "bodyEn" to page.bodyEn,
                    "bodyRomanUrdu" to page.bodyRomanUrdu,
                    "bodyUrdu" to page.bodyUrdu,
                    "updatedBy" to actor,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeLiveAudit("UPDATE_CONTENT_CMS", "contentPages", page.id, "Updated ${page.slug}", role)
        }
    }

    suspend fun saveIntegrationSettings(
        settings: AdminIntegrationSettings,
        sectionKey: String,
        liveMode: Boolean,
        role: String
    ): Result<Unit> {
        // Role change itself is always allowed for demo testing, other settings require super_admin
        if (sectionKey != "roles" && role != "super_admin") {
            return Result.failure(IllegalStateException("Viewer role is read-only"))
        }
        val actor = currentActorEmail()
        if (!liveMode) {
            _demoState.update { state ->
                state.copy(
                    settings = settings,
                    auditLogs = listOf(createLocalAudit("SAVE_SETTINGS_$sectionKey", "appSettings", sectionKey, "Updated $sectionKey config", settings.activeAdminRole)) + state.auditLogs
                )
            }
            return Result.success(Unit)
        }

        val valuesMap = when (sectionKey) {
            "firebase" -> mapOf(
                "apiKey" to settings.firebaseApiKey,
                "projectId" to settings.firebaseProjectId,
                "authDomain" to settings.firebaseAuthDomain,
                "databaseUrl" to settings.firebaseDatabaseUrl
            )
            "cloudinary" -> mapOf(
                "cloudName" to settings.cloudinaryCloudName,
                "uploadPreset" to settings.cloudinaryUploadPreset,
                "folder" to settings.cloudinaryFolder
            )
            "emailjs" -> mapOf(
                "serviceId" to settings.emailJsServiceId,
                "templateId" to settings.emailJsTemplateId,
                "publicKey" to settings.emailJsPublicKey
            )
            "whatsapp" -> mapOf(
                "apiUrl" to settings.whatsappApiUrl,
                "sendPath" to settings.whatsappSendPath,
                "verifyPath" to settings.whatsappVerifyPath,
                "apiKey" to settings.whatsappApiKey,
                "phoneNumber" to settings.whatsappPhoneNumber,
                "template" to settings.whatsappTemplate,
                "otpLifetimeSec" to settings.whatsappOtpLifetimeSec.toString(),
                "resendCooldownSec" to settings.whatsappResendCooldownSec.toString(),
                "enabled" to settings.whatsappEnabled.toString(),
                "emailFallbackEnabled" to settings.emailFallbackEnabled.toString(),
                "demoOtpEnabled" to settings.demoOtpEnabled.toString()
            )
            "demo_mode" -> mapOf(
                "sampleDataEnabled" to settings.demoSampleDataEnabled.toString(),
                "demoOtpVisibleInUi" to settings.demoOtpVisibleInUi.toString()
            )
            else -> mapOf("activeAdminRole" to settings.activeAdminRole)
        }

        return runFirestoreWrite("appSettings/$sectionKey") {
            val docRef = db.collection("appSettings").document(sectionKey)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "settingKey" to sectionKey,
                        "updatedBy" to actor,
                        "values" to valuesMap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "settingKey" to sectionKey,
                        "updatedBy" to actor,
                        "values" to valuesMap,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeLiveAudit("SAVE_SETTINGS_$sectionKey", "appSettings", sectionKey, "Saved $sectionKey configuration", settings.activeAdminRole)
        }
    }

    fun resetDemoData() {
        _demoState.value = AdminDashboardSnapshot(
            users = DemoSeedData.users(),
            professionals = DemoSeedData.professionals(),
            documents = DemoSeedData.professionalDocuments(),
            categories = DemoSeedData.categories(),
            services = DemoSeedData.services(),
            appointments = DemoSeedData.appointments(),
            payments = DemoSeedData.payments(),
            complaints = DemoSeedData.complaints(),
            notifications = DemoSeedData.notifications(),
            contentPages = DemoSeedData.contentPages(),
            auditLogs = DemoSeedData.auditLogs(),
            settings = DemoSeedData.defaultSettings()
        )
    }

    private fun requireLiveUid(): String = auth.currentUser?.uid
        ?: throw IllegalStateException("Google Sign-In required before writing to Firestore.")

    private suspend fun writeLiveAudit(
        action: String,
        collection: String,
        targetId: String,
        reason: String,
        role: String,
        details: String = ""
    ) {
        val logId = "audit_${UUID.randomUUID().toString().take(10)}"
        db.collection("auditLogs").document(logId).set(
            mapOf(
                "actorUid" to currentActorUid(),
                "actorEmail" to currentActorEmail(),
                "actorRole" to role,
                "action" to action,
                "targetCollection" to collection,
                "targetId" to targetId,
                "reason" to reason,
                "details" to details,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun createLocalAudit(
        action: String,
        collection: String,
        targetId: String,
        reason: String,
        role: String
    ): AuditLog = AuditLog(
        id = "audit_${UUID.randomUUID().toString().take(8)}",
        actorUid = currentActorUid(),
        actorEmail = currentActorEmail(),
        actorRole = role,
        action = action,
        targetCollection = collection,
        targetId = targetId,
        reason = reason,
        details = "Logged in Demo Mode",
        createdAt = Timestamp.now()
    )

    internal suspend fun executeFirestoreWrite(path: String, block: suspend () -> Unit): Result<Unit> =
        runFirestoreWrite(path, block)

    private suspend fun runFirestoreWrite(path: String, block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
}

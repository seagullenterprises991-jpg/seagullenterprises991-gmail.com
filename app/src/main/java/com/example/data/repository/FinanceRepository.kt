package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Agreement
import com.example.data.model.AppNotification
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLog
import com.example.data.model.CompanyConfig
import com.example.data.model.Customer
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.MarketingVisit
import com.example.data.model.NotificationType
import com.example.data.model.Payment
import com.example.data.model.PaymentVerificationStatus
import com.example.data.model.StaffInvite
import com.example.data.model.StaffRole
import com.example.data.model.UserProfile
import com.example.util.DateAndFormat
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.UUID

class FinanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun isBootstrappedOwner(): Boolean {
        val u = auth.currentUser ?: return false
        return u.isEmailVerified && u.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
    }

    // --- Profile Bootstrap & First-Time Setup ---

    suspend fun loadOrClaimCurrentUserProfile(): Result<UserProfile> {
        return try {
            val user = auth.currentUser ?: error("Not authenticated")
            val uid = user.uid
            val email = (user.email ?: "").trim().lowercase()
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) {
                    if (existing.adminAccess) {
                        ensureAdminMarker(uid, existing.staffRole)
                    }
                    return Result.success(existing)
                }
            }

            // Bootstrapped Owner Admin account
            if (isBootstrappedOwner()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "email" to email,
                    "fullName" to "SANTOSH . S. HARCHANDE",
                    "phone" to "9867365562",
                    "role" to StaffRole.ADMIN_OWNER.name,
                    "designation" to "Owner / Admin",
                    "active" to true,
                    "canGenerateAgreement" to true,
                    "canEditVisits" to true,
                    "canViewAllCustomers" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(profilePayload).await()
                ensureAdminMarker(uid, StaffRole.ADMIN_OWNER)
                val created = userRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(
                        id = uid,
                        userId = uid,
                        email = email,
                        fullName = "SANTOSH . S. HARCHANDE",
                        phone = "9867365562",
                        role = StaffRole.ADMIN_OWNER.name,
                        designation = "Owner / Admin",
                        active = true,
                        canGenerateAgreement = true,
                        canEditVisits = true,
                        canViewAllCustomers = true
                    )
                return Result.success(created)
            }

            // Check pre-registered staff invite by verified email
            val matchingInvite = if (user.isEmailVerified && email.isNotBlank()) {
                try {
                    db.collection("staff_invites")
                        .whereEqualTo("email", email)
                        .get()
                        .await()
                        .toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull { it.active }
                } catch (_: Exception) {
                    null
                }
            } else null

            val assignedRole = if (matchingInvite != null && !matchingInvite.staffRole.isAdminRole) {
                matchingInvite.role
            } else {
                StaffRole.EMPLOYEE_OFFICE.name
            }
            val displayName = matchingInvite?.fullName?.ifBlank { user.displayName ?: email }
                ?: (user.displayName?.ifBlank { email } ?: "Staff Member")
            val payload = mapOf(
                "userId" to uid,
                "email" to email,
                "fullName" to displayName.take(140),
                "phone" to (matchingInvite?.phone ?: "").take(30),
                "role" to assignedRole,
                "designation" to (matchingInvite?.designation ?: StaffRole.fromRaw(assignedRole).displayName).take(100),
                "active" to (matchingInvite?.active ?: true),
                "canGenerateAgreement" to (matchingInvite?.canGenerateAgreement ?: false),
                "canEditVisits" to (matchingInvite?.canEditVisits ?: true),
                "canViewAllCustomers" to (matchingInvite?.canViewAllCustomers ?: false),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(payload).await()
            if (matchingInvite != null && matchingInvite.id.isNotBlank() && matchingInvite.claimedUid.isBlank()) {
                try {
                    db.collection("staff_invites").document(matchingInvite.id).update(
                        mapOf("claimedUid" to uid, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } catch (_: Exception) { }
            }
            val created = userRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(
                    id = uid,
                    userId = uid,
                    email = email,
                    fullName = displayName,
                    role = assignedRole,
                    active = true,
                    canEditVisits = true
                )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    private suspend fun ensureAdminMarker(uid: String, role: StaffRole) {
        if (!role.isAdminRole) return
        try {
            val ref = db.collection("admins").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "role" to role.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "admins/$uid")
        }
    }

    fun observeCompanyConfig(): Flow<CompanyConfig?> =
        db.collection("company_config").document("main")
            .snapshots()
            .map { it.toObject(CompanyConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logIfActiveError(error, OperationType.GET, "company_config/main")
                throw error
            }

    suspend fun saveCompanySetupAndRoster(
        companyName: String,
        publicName: String,
        contact: String,
        draftTitle: String,
        draftBody: String,
        invites: List<StaffInvite>
    ): Result<Unit> = runWrite("company_config/main", OperationType.WRITE) { uid, actorName ->
        val configRef = db.collection("company_config").document("main")
        val existing = configRef.get().await()
        if (existing.exists()) {
            configRef.update(
                mapOf(
                    "companyName" to companyName.trim().take(160),
                    "publicName" to publicName.trim().take(160),
                    "contact" to contact.trim().take(40),
                    "setupCompleted" to true,
                    "agreementDraftTitle" to draftTitle.trim().take(200),
                    "agreementDraftBody" to draftBody.take(40000),
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            configRef.set(
                mapOf(
                    "companyName" to companyName.trim().take(160),
                    "publicName" to publicName.trim().take(160),
                    "contact" to contact.trim().take(40),
                    "setupCompleted" to true,
                    "agreementDraftTitle" to draftTitle.trim().take(200),
                    "agreementDraftBody" to draftBody.take(40000),
                    "updatedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        invites.filter { it.email.isNotBlank() && it.fullName.isNotBlank() }.forEach { inv ->
            val docId = inv.id.ifBlank { newId("inv") }
            val ref = db.collection("staff_invites").document(docId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "email" to inv.email.trim().lowercase().take(200),
                        "fullName" to inv.fullName.trim().take(140),
                        "phone" to inv.phone.trim().take(30),
                        "role" to inv.role,
                        "designation" to inv.designation.trim().ifBlank { inv.staffRole.displayName }.take(100),
                        "active" to inv.active,
                        "canGenerateAgreement" to inv.canGenerateAgreement,
                        "canEditVisits" to inv.canEditVisits,
                        "canViewAllCustomers" to inv.canViewAllCustomers,
                        "claimedUid" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        writeAuditLog(uid, actorName, "COMPLETE_SETUP", "COMPANY", "main", "Completed first-time company & staff setup")
    }

    suspend fun saveAgreementMasterDraft(title: String, body: String, actorName: String): Result<Unit> =
        runWrite("company_config/main", OperationType.UPDATE, actorName) { uid, name ->
            val ref = db.collection("company_config").document("main")
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "agreementDraftTitle" to title.trim().take(200),
                        "agreementDraftBody" to body.take(40000),
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "companyName" to "SEAGULL ENTERPRISES PRIVATE FINANCE",
                        "publicName" to "SANTOSH . S. HARCHANDE",
                        "contact" to "9867365562",
                        "setupCompleted" to true,
                        "agreementDraftTitle" to title.trim().take(200),
                        "agreementDraftBody" to body.take(40000),
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog(uid, name, "EDIT_MASTER_DRAFT", "COMPANY", "main", "Updated master agreement draft: $title")
        }

    // --- Users & Staff Invites (Admin Management) ---

    fun observeUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { s -> s.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users")
                throw error
            }

    fun observeStaffInvites(): Flow<List<StaffInvite>> =
        db.collection("staff_invites").snapshots()
            .map { s -> s.toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "staff_invites")
                throw error
            }

    suspend fun saveStaffInvite(invite: StaffInvite, actorName: String): Result<Unit> =
        runWrite("staff_invites", OperationType.WRITE, actorName) { uid, name ->
            val docId = invite.id.ifBlank { newId("inv") }
            val ref = db.collection("staff_invites").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "email" to invite.email.trim().lowercase().take(200),
                        "fullName" to invite.fullName.trim().take(140),
                        "phone" to invite.phone.trim().take(30),
                        "role" to invite.role,
                        "designation" to invite.designation.trim().take(100),
                        "active" to invite.active,
                        "canGenerateAgreement" to invite.canGenerateAgreement,
                        "canEditVisits" to invite.canEditVisits,
                        "canViewAllCustomers" to invite.canViewAllCustomers,
                        "claimedUid" to invite.claimedUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(uid, name, "UPDATE_STAFF", "STAFF", docId, "Updated staff invite for ${invite.fullName}")
            } else {
                ref.set(
                    mapOf(
                        "email" to invite.email.trim().lowercase().take(200),
                        "fullName" to invite.fullName.trim().take(140),
                        "phone" to invite.phone.trim().take(30),
                        "role" to invite.role,
                        "designation" to invite.designation.trim().ifBlank { invite.staffRole.displayName }.take(100),
                        "active" to invite.active,
                        "canGenerateAgreement" to invite.canGenerateAgreement,
                        "canEditVisits" to invite.canEditVisits,
                        "canViewAllCustomers" to invite.canViewAllCustomers,
                        "claimedUid" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(uid, name, "CREATE_STAFF", "STAFF", docId, "Created staff account invite for ${invite.fullName} (${invite.staffRole.displayName})")
            }
        }

    suspend fun updateUserPermissions(user: UserProfile, actorName: String): Result<Unit> =
        runWrite("users/${user.userId}", OperationType.UPDATE, actorName) { uid, name ->
            db.collection("users").document(user.userId).update(
                mapOf(
                    "fullName" to user.fullName.trim().take(140),
                    "phone" to user.phone.trim().take(30),
                    "role" to user.role,
                    "designation" to user.designation.trim().take(100),
                    "active" to user.active,
                    "canGenerateAgreement" to user.canGenerateAgreement,
                    "canEditVisits" to user.canEditVisits,
                    "canViewAllCustomers" to user.canViewAllCustomers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (user.adminAccess) ensureAdminMarker(user.userId, user.staffRole)
            writeAuditLog(uid, name, "UPDATE_PERMISSIONS", "USER", user.userId, "Updated role/permissions for ${user.fullName}")
        }

    suspend fun deleteStaffInvite(inviteId: String, staffName: String, actorName: String): Result<Unit> =
        runWrite("staff_invites/$inviteId", OperationType.DELETE, actorName) { uid, name ->
            db.collection("staff_invites").document(inviteId).delete().await()
            writeAuditLog(uid, name, "DELETE_STAFF_INVITE", "STAFF", inviteId, "Removed invite for $staffName")
        }

    // --- Customers ---

    fun observeCustomers(isAdmin: Boolean, uid: String): Flow<List<Customer>> {
        val query = if (isAdmin) {
            db.collection("customers")
        } else {
            db.collection("customers").whereEqualTo("createdByUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(Customer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "customers")
                throw error
            }
    }

    suspend fun saveCustomer(customer: Customer, actorName: String): Result<String> {
        val isNew = customer.id.isBlank()
        val docId = customer.id.ifBlank { newId("cust") }
        return try {
            val uid = requireUserId()
            require(customer.fullName.isNotBlank()) { "Customer name is required." }
            require(customer.mobile.trim().length >= 5) { "Valid mobile number is required." }
            val ref = db.collection("customers").document(docId)
            if (isNew) {
                ref.set(
                    mapOf(
                        "fullName" to customer.fullName.trim().take(140),
                        "mobile" to customer.mobile.trim().take(25),
                        "address" to customer.address.trim().take(400),
                        "vehicleNumber" to customer.vehicleNumber.trim().uppercase().take(40),
                        "vehicleDetails" to customer.vehicleDetails.trim().take(300),
                        "financeCategory" to customer.financeCategory,
                        "notes" to customer.notes.trim().take(2000),
                        "createdByUid" to uid,
                        "createdByName" to actorName.take(140),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                sendAdminNotification(
                    NotificationType.NEW_CUSTOMER,
                    "New Customer Added",
                    "${customer.fullName} (${customer.categoryEnum.displayName}) added by $actorName",
                    uid, actorName
                )
                writeAuditLog(uid, actorName, "CREATE_CUSTOMER", "CUSTOMER", docId, "Added customer ${customer.fullName}")
            } else {
                ref.update(
                    mapOf(
                        "fullName" to customer.fullName.trim().take(140),
                        "mobile" to customer.mobile.trim().take(25),
                        "address" to customer.address.trim().take(400),
                        "vehicleNumber" to customer.vehicleNumber.trim().uppercase().take(40),
                        "vehicleDetails" to customer.vehicleDetails.trim().take(300),
                        "financeCategory" to customer.financeCategory,
                        "notes" to customer.notes.trim().take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(uid, actorName, "EDIT_CUSTOMER", "CUSTOMER", docId, "Edited customer ${customer.fullName}")
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, "customers/$docId")
            Result.failure(e)
        }
    }

    suspend fun deleteCustomer(customerId: String, customerName: String, actorName: String): Result<Unit> =
        runWrite("customers/$customerId", OperationType.DELETE, actorName) { uid, name ->
            db.collection("customers").document(customerId).delete().await()
            writeAuditLog(uid, name, "DELETE_CUSTOMER", "CUSTOMER", customerId, "Deleted customer $customerName")
        }

    // --- Enquiries ---

    fun observeEnquiries(isAdmin: Boolean, uid: String): Flow<List<Enquiry>> {
        val query = if (isAdmin) {
            db.collection("enquiries")
        } else {
            db.collection("enquiries").whereEqualTo("assignedToUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(Enquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "enquiries")
                throw error
            }
    }

    suspend fun saveEnquiry(enquiry: Enquiry, actorName: String): Result<Unit> =
        runWrite("enquiries", OperationType.WRITE, actorName) { uid, name ->
            val docId = enquiry.id.ifBlank { newId("enq") }
            val ref = db.collection("enquiries").document(docId)
            if (enquiry.id.isBlank()) {
                val assigneeUid = enquiry.assignedToUid.ifBlank { uid }
                val assigneeName = enquiry.assignedToName.ifBlank { name }
                ref.set(
                    mapOf(
                        "customerName" to enquiry.customerName.trim().take(140),
                        "mobile" to enquiry.mobile.trim().take(25),
                        "serviceRequired" to enquiry.serviceRequired,
                        "enquiryDate" to enquiry.enquiryDate.ifBlank { DateAndFormat.todayKey() },
                        "followUpDate" to enquiry.followUpDate.take(20),
                        "notes" to enquiry.notes.trim().take(2000),
                        "status" to enquiry.status,
                        "assignedToUid" to assigneeUid,
                        "assignedToName" to assigneeName.take(140),
                        "createdByUid" to uid,
                        "createdByName" to name.take(140),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                sendAdminNotification(
                    NotificationType.NEW_ENQUIRY,
                    "New Enquiry Submitted",
                    "${enquiry.customerName} interested in ${enquiry.serviceEnum.displayName}",
                    uid, name
                )
                if (assigneeUid != uid) {
                    sendEmployeeNotification(
                        assigneeUid,
                        NotificationType.FOLLOW_UP_DUE,
                        "New Enquiry Assigned",
                        "Follow up with ${enquiry.customerName} (${enquiry.serviceEnum.displayName})",
                        uid, name
                    )
                }
                writeAuditLog(uid, name, "CREATE_ENQUIRY", "ENQUIRY", docId, "Created enquiry for ${enquiry.customerName}")
            } else {
                ref.update(
                    mapOf(
                        "status" to enquiry.status,
                        "followUpDate" to enquiry.followUpDate.take(20),
                        "notes" to enquiry.notes.trim().take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(uid, name, "UPDATE_ENQUIRY", "ENQUIRY", docId, "Updated enquiry status to ${EnquiryStatus.fromRaw(enquiry.status).displayName}")
            }
        }

    suspend fun deleteEnquiry(enquiryId: String, customerName: String, actorName: String): Result<Unit> =
        runWrite("enquiries/$enquiryId", OperationType.DELETE, actorName) { uid, name ->
            db.collection("enquiries").document(enquiryId).delete().await()
            writeAuditLog(uid, name, "DELETE_ENQUIRY", "ENQUIRY", enquiryId, "Deleted enquiry for $customerName")
        }

    // --- Agreements ---

    fun observeAgreements(isAdmin: Boolean, uid: String): Flow<List<Agreement>> {
        val query = if (isAdmin) {
            db.collection("agreements")
        } else {
            db.collection("agreements").whereEqualTo("createdByUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(Agreement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "agreements")
                throw error
            }
    }

    suspend fun saveAgreement(agreement: Agreement, actorName: String): Result<String> {
        val docId = agreement.id.ifBlank { newId("agr") }
        return try {
            val uid = requireUserId()
            require(agreement.generatedContent.isNotBlank()) { "Agreement content cannot be empty." }
            db.collection("agreements").document(docId).set(
                mapOf(
                    "customerId" to agreement.customerId.take(128),
                    "customerName" to agreement.customerName.trim().take(140),
                    "mobile" to agreement.mobile.trim().take(25),
                    "vehicleNumber" to agreement.vehicleNumber.trim().uppercase().take(40),
                    "financeCategory" to agreement.financeCategory,
                    "agreementDate" to agreement.agreementDate.ifBlank { DateAndFormat.todayKey() },
                    "draftTitle" to agreement.draftTitle.trim().take(200),
                    "generatedContent" to agreement.generatedContent.take(50000),
                    "createdByUid" to uid,
                    "createdByName" to actorName.take(140),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendAdminNotification(
                NotificationType.AGREEMENT_GENERATED,
                "Agreement Generated",
                "${agreement.draftTitle} for ${agreement.customerName}",
                uid, actorName
            )
            writeAuditLog(uid, actorName, "GENERATE_AGREEMENT", "AGREEMENT", docId, "Generated agreement for ${agreement.customerName}")
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agreements/$docId")
            Result.failure(e)
        }
    }

    // --- Payments ---

    fun observePayments(isAdmin: Boolean, uid: String): Flow<List<Payment>> {
        val query = if (isAdmin) {
            db.collection("payments")
        } else {
            db.collection("payments").whereEqualTo("createdByUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(Payment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "payments")
                throw error
            }
    }

    suspend fun recordPayment(payment: Payment, isAdmin: Boolean, actorName: String): Result<String> {
        val docId = newId("pay")
        return try {
            val uid = requireUserId()
            require(payment.customerName.isNotBlank()) { "Customer name is required." }
            require(payment.amountReceived > 0.0) { "Amount must be greater than zero." }
            val status = if (isAdmin) PaymentVerificationStatus.VERIFIED.name else PaymentVerificationStatus.PENDING.name
            db.collection("payments").document(docId).set(
                mapOf(
                    "customerId" to payment.customerId.take(128),
                    "customerName" to payment.customerName.trim().take(140),
                    "mobile" to payment.mobile.trim().take(25),
                    "amountReceived" to payment.amountReceived,
                    "paymentDate" to payment.paymentDate.ifBlank { DateAndFormat.todayKey() },
                    "paymentMode" to payment.paymentMode,
                    "referenceNumber" to payment.referenceNumber.trim().take(120),
                    "notes" to payment.notes.trim().take(1000),
                    "verificationStatus" to status,
                    "verifiedByUid" to if (isAdmin) uid else "",
                    "verifiedByName" to if (isAdmin) actorName.take(140) else "",
                    "createdByUid" to uid,
                    "createdByName" to actorName.take(140),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendAdminNotification(
                NotificationType.PAYMENT_SUBMITTED,
                "Payment Entry Submitted",
                "${DateAndFormat.formatInr(payment.amountReceived)} received from ${payment.customerName} (${payment.modeEnum.displayName})",
                uid, actorName
            )
            writeAuditLog(uid, actorName, "CREATE_PAYMENT", "PAYMENT", docId, "Recorded payment of ${DateAndFormat.formatInr(payment.amountReceived)} from ${payment.customerName}")
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "payments/$docId")
            Result.failure(e)
        }
    }

    suspend fun verifyPayment(payment: Payment, actorName: String): Result<Unit> =
        runWrite("payments/${payment.id}", OperationType.UPDATE, actorName) { uid, name ->
            db.collection("payments").document(payment.id).update(
                mapOf(
                    "verificationStatus" to PaymentVerificationStatus.VERIFIED.name,
                    "verifiedByUid" to uid,
                    "verifiedByName" to name.take(140),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(uid, name, "VERIFY_PAYMENT", "PAYMENT", payment.id, "Verified payment of ${DateAndFormat.formatInr(payment.amountReceived)} from ${payment.customerName}")
        }

    // --- Attendance IN / OUT ---

    fun observeAttendance(isAdmin: Boolean, uid: String): Flow<List<AttendanceRecord>> {
        val query = if (isAdmin) {
            db.collection("attendance")
        } else {
            db.collection("attendance").whereEqualTo("employeeUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "attendance")
                throw error
            }
    }

    suspend fun markAttendanceIn(actorName: String): Result<Unit> =
        runWrite("attendance", OperationType.CREATE, actorName) { uid, name ->
            val dateKey = DateAndFormat.todayKey()
            val monthKey = DateAndFormat.currentMonthKey()
            val docId = "${DateAndFormat.safeDocId(uid)}_$dateKey"
            val ref = db.collection("attendance").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) error("Attendance IN is already marked for today.")
            val timeLabel = DateAndFormat.currentTimeLabel()
            val late = DateAndFormat.isLateArrival(Calendar.getInstance())
            ref.set(
                mapOf(
                    "employeeUid" to uid,
                    "employeeName" to name.take(140),
                    "dateKey" to dateKey,
                    "monthKey" to monthKey,
                    "checkInTime" to FieldValue.serverTimestamp(),
                    "checkInLabel" to timeLabel,
                    "checkOutLabel" to "",
                    "workingMinutes" to 0L,
                    "lateArrival" to late,
                    "status" to AttendanceStatus.PRESENT.name,
                    "correctionNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendAdminNotification(
                NotificationType.EMPLOYEE_IN,
                "Employee IN",
                "$name checked IN at $timeLabel" + if (late) " (Late)" else "",
                uid, name
            )
            writeAuditLog(uid, name, "ATTENDANCE_IN", "ATTENDANCE", docId, "$name marked IN at $timeLabel")
        }

    suspend fun markAttendanceOut(todayRecord: AttendanceRecord, actorName: String): Result<Unit> =
        runWrite("attendance/${todayRecord.id}", OperationType.UPDATE, actorName) { uid, name ->
            if (todayRecord.checkOutLabel.isNotBlank()) error("Attendance OUT is already marked for today.")
            val timeLabel = DateAndFormat.currentTimeLabel()
            val inMillis = todayRecord.checkInTime?.toDate()?.time ?: System.currentTimeMillis()
            val minutes = ((System.currentTimeMillis() - inMillis) / 60_000L).coerceIn(0L, 1440L)
            db.collection("attendance").document(todayRecord.id).update(
                mapOf(
                    "checkOutTime" to FieldValue.serverTimestamp(),
                    "checkOutLabel" to timeLabel,
                    "workingMinutes" to minutes,
                    "status" to AttendanceStatus.COMPLETED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendAdminNotification(
                NotificationType.EMPLOYEE_OUT,
                "Employee OUT",
                "$name checked OUT at $timeLabel (${DateAndFormat.formatDuration(minutes)})",
                uid, name
            )
            writeAuditLog(uid, name, "ATTENDANCE_OUT", "ATTENDANCE", todayRecord.id, "$name marked OUT at $timeLabel")
        }

    suspend fun adminCorrectAttendance(
        record: AttendanceRecord,
        newInLabel: String,
        newOutLabel: String,
        newMinutes: Long,
        newLate: Boolean,
        note: String,
        actorName: String
    ): Result<Unit> = runWrite("attendance/${record.id}", OperationType.UPDATE, actorName) { uid, name ->
        require(note.isNotBlank()) { "Correction reason is required for audit log." }
        db.collection("attendance").document(record.id).update(
            mapOf(
                "checkInLabel" to newInLabel.trim().take(30),
                "checkOutLabel" to newOutLabel.trim().take(30),
                "workingMinutes" to newMinutes.coerceIn(0L, 1440L),
                "lateArrival" to newLate,
                "status" to AttendanceStatus.CORRECTED.name,
                "correctionNote" to note.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(uid, name, "ATTENDANCE_CORRECTED", "ATTENDANCE", record.id, "Corrected ${record.employeeName} (${record.dateKey}): $note")
    }

    // --- Marketing Field Visits ---

    fun observeMarketingVisits(isAdmin: Boolean, uid: String): Flow<List<MarketingVisit>> {
        val query = if (isAdmin) {
            db.collection("marketing_visits")
        } else {
            db.collection("marketing_visits").whereEqualTo("employeeUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(MarketingVisit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "marketing_visits")
                throw error
            }
    }

    suspend fun saveMarketingVisit(visit: MarketingVisit, actorName: String): Result<String> {
        val isNew = visit.id.isBlank()
        val docId = visit.id.ifBlank { newId("visit") }
        return try {
            val uid = requireUserId()
            require(visit.shopName.isNotBlank()) { "Shop / Business name is required." }
            require(visit.area.isNotBlank()) { "Area / locality is required." }
            require(visit.photoBase64.length <= 500_000) { "Photo is too large. Please pick a smaller photo." }
            val ref = db.collection("marketing_visits").document(docId)
            val dateKey = visit.visitDate.ifBlank { DateAndFormat.todayKey() }
            val timeLabel = visit.visitTimeLabel.ifBlank { DateAndFormat.currentTimeLabel() }
            if (isNew) {
                ref.set(
                    mapOf(
                        "shopName" to visit.shopName.trim().take(160),
                        "contactPerson" to visit.contactPerson.trim().take(140),
                        "mobile" to (if (visit.mobileConsent) visit.mobile.trim().take(25) else ""),
                        "mobileConsent" to visit.mobileConsent,
                        "area" to visit.area.trim().take(120),
                        "address" to visit.address.trim().take(400),
                        "visitDate" to dateKey,
                        "monthKey" to dateKey.take(7),
                        "visitTimeLabel" to timeLabel,
                        "purpose" to visit.purpose.trim().take(300),
                        "discussionNotes" to visit.discussionNotes.trim().take(2000),
                        "followUpRequired" to visit.followUpRequired,
                        "followUpDate" to (if (visit.followUpRequired) visit.followUpDate.take(20) else ""),
                        "photoBase64" to visit.photoBase64,
                        "optionalLocation" to visit.optionalLocation.trim().take(200),
                        "employeeUid" to uid,
                        "employeeName" to actorName.take(140),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                sendAdminNotification(
                    NotificationType.MARKETING_VISIT,
                    "New Marketing Visit",
                    "$actorName visited ${visit.shopName} (${visit.area}) at $timeLabel",
                    uid, actorName
                )
                if (visit.photoBase64.isNotBlank()) {
                    sendAdminNotification(
                        NotificationType.VISIT_PHOTO,
                        "Visit Photo Uploaded",
                        "Photo uploaded for ${visit.shopName} by $actorName",
                        uid, actorName
                    )
                }
                writeAuditLog(uid, actorName, "CREATE_VISIT", "MARKETING_VISIT", docId, "Logged visit at ${visit.shopName} (${visit.area})")
            } else {
                ref.update(
                    mapOf(
                        "shopName" to visit.shopName.trim().take(160),
                        "contactPerson" to visit.contactPerson.trim().take(140),
                        "mobile" to (if (visit.mobileConsent) visit.mobile.trim().take(25) else ""),
                        "mobileConsent" to visit.mobileConsent,
                        "area" to visit.area.trim().take(120),
                        "address" to visit.address.trim().take(400),
                        "purpose" to visit.purpose.trim().take(300),
                        "discussionNotes" to visit.discussionNotes.trim().take(2000),
                        "followUpRequired" to visit.followUpRequired,
                        "followUpDate" to (if (visit.followUpRequired) visit.followUpDate.take(20) else ""),
                        "photoBase64" to visit.photoBase64,
                        "optionalLocation" to visit.optionalLocation.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog(uid, actorName, "EDIT_VISIT", "MARKETING_VISIT", docId, "Updated visit at ${visit.shopName}")
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, "marketing_visits/$docId")
            Result.failure(e)
        }
    }

    suspend fun deleteMarketingVisit(visitId: String, shopName: String, actorName: String): Result<Unit> =
        runWrite("marketing_visits/$visitId", OperationType.DELETE, actorName) { uid, name ->
            db.collection("marketing_visits").document(visitId).delete().await()
            writeAuditLog(uid, name, "DELETE_VISIT", "MARKETING_VISIT", visitId, "Deleted visit at $shopName")
        }

    // --- Notifications ---

    fun observeNotifications(isAdmin: Boolean, uid: String): Flow<List<AppNotification>> {
        val query = if (isAdmin) {
            db.collection("notifications")
        } else {
            db.collection("notifications").whereEqualTo("recipientUid", uid)
        }
        return query.snapshots()
            .map { s ->
                s.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "notifications")
                throw error
            }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> =
        runWrite("notifications/$notificationId", OperationType.UPDATE) { _, _ ->
            db.collection("notifications").document(notificationId).update(mapOf("read" to true)).await()
        }

    private suspend fun sendAdminNotification(
        type: NotificationType,
        title: String,
        message: String,
        empUid: String,
        empName: String
    ) {
        try {
            val id = newId("ntf")
            db.collection("notifications").document(id).set(
                mapOf(
                    "type" to type.name,
                    "title" to title.take(140),
                    "message" to message.take(500),
                    "employeeUid" to empUid,
                    "employeeName" to empName.take(140),
                    "targetRole" to "ADMIN",
                    "recipientUid" to "ADMIN_BROADCAST",
                    "read" to false,
                    "dateLabel" to DateAndFormat.todayKey(),
                    "timeLabel" to DateAndFormat.currentTimeLabel(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
        }
    }

    private suspend fun sendEmployeeNotification(
        recipientUid: String,
        type: NotificationType,
        title: String,
        message: String,
        actorUid: String,
        actorName: String
    ) {
        try {
            val id = newId("ntf")
            db.collection("notifications").document(id).set(
                mapOf(
                    "type" to type.name,
                    "title" to title.take(140),
                    "message" to message.take(500),
                    "employeeUid" to actorUid,
                    "employeeName" to actorName.take(140),
                    "targetRole" to "EMPLOYEE",
                    "recipientUid" to recipientUid,
                    "read" to false,
                    "dateLabel" to DateAndFormat.todayKey(),
                    "timeLabel" to DateAndFormat.currentTimeLabel(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
        }
    }

    // --- Audit Logs ---

    fun observeAuditLogs(): Flow<List<AuditLog>> =
        db.collection("audit_logs").snapshots()
            .map { s ->
                s.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "audit_logs")
                throw error
            }

    private suspend fun writeAuditLog(
        uid: String,
        actorName: String,
        action: String,
        entityType: String,
        entityId: String,
        summary: String
    ) {
        try {
            val id = newId("log")
            db.collection("audit_logs").document(id).set(
                mapOf(
                    "action" to action.take(100),
                    "entityType" to entityType.take(60),
                    "entityId" to entityId.take(128),
                    "summary" to summary.take(600),
                    "performedByUid" to uid,
                    "performedByName" to actorName.take(140),
                    "dateLabel" to DateAndFormat.todayKey(),
                    "timeLabel" to DateAndFormat.currentTimeLabel(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "audit_logs")
        }
    }

    // --- Helpers ---

    private suspend fun runWrite(
        path: String,
        opType: OperationType,
        actorNameFallback: String = "",
        block: suspend (uid: String, actorName: String) -> Unit
    ): Result<Unit> = try {
        val uid = requireUserId()
        val actorName = actorNameFallback.ifBlank { auth.currentUser?.displayName ?: "Staff" }
        block(uid, actorName)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, opType, path)
        Result.failure(e)
    }

    private fun logIfActiveError(error: Throwable, opType: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        if (auth.currentUser != null) {
            handleFirestoreError(firestoreError ?: error, opType, path)
        }
    }
}

package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class StaffRole(val displayName: String, val marathiLabel: String, val isAdminRole: Boolean) {
    ADMIN_OWNER("Owner / Admin", "मालक / अ‍ॅडमिन", true),
    ADMIN_SIR("Sir / Admin", "सर / अ‍ॅडमिन", true),
    EMPLOYEE_FIELD("Field Marketing", "फील्ड मार्केटिंग", false),
    EMPLOYEE_OFFICE("Office Staff", "ऑफिस कर्मचारी", false);

    companion object {
        fun fromRaw(raw: String): StaffRole = entries.firstOrNull { it.name == raw } ?: EMPLOYEE_OFFICE
    }
}

enum class FinanceCategory(val displayName: String, val marathiLabel: String) {
    VEHICLE_MORTGAGE("Vehicle Mortgage Finance", "वाहन तारण फायनान्स"),
    PROPERTY_LOCK_KEY("Property Lock & Key Finance", "प्रॉपर्टी लॉक अँड की फायनान्स"),
    PERSONAL_FINANCE("Personal Finance", "पर्सनल फायनान्स"),
    PRIVATE_FINANCE("Private Finance", "प्रायव्हेट फायनान्स");

    companion object {
        fun fromRaw(raw: String): FinanceCategory = entries.firstOrNull { it.name == raw } ?: PRIVATE_FINANCE
    }
}

enum class EnquiryStatus(val displayName: String, val marathiLabel: String) {
    NEW("New", "नवीन"),
    FOLLOW_UP("Follow-up", "फॉलो-अप"),
    CONVERTED("Converted", "कन्व्हर्टेड"),
    NOT_INTERESTED("Not Interested", "स्वारस्य नाही");

    companion object {
        fun fromRaw(raw: String): EnquiryStatus = entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class PaymentMode(val displayName: String, val marathiLabel: String) {
    CASH("Cash", "रोख"),
    UPI("UPI", "यूपीआय"),
    BANK_TRANSFER("Bank Transfer", "बँक ट्रान्सफर"),
    OTHER("Other", "इतर");

    companion object {
        fun fromRaw(raw: String): PaymentMode = entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class PaymentVerificationStatus(val displayName: String) {
    PENDING("Pending Verification"),
    VERIFIED("Verified");

    companion object {
        fun fromRaw(raw: String): PaymentVerificationStatus = entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class AttendanceStatus(val displayName: String) {
    PRESENT("Present (IN)"),
    COMPLETED("Completed"),
    CORRECTED("Corrected");

    companion object {
        fun fromRaw(raw: String): AttendanceStatus = entries.firstOrNull { it.name == raw } ?: PRESENT
    }
}

enum class NotificationType(val displayName: String) {
    EMPLOYEE_IN("Employee IN"),
    EMPLOYEE_OUT("Employee OUT"),
    NEW_CUSTOMER("New Customer"),
    NEW_ENQUIRY("New Enquiry"),
    AGREEMENT_GENERATED("Agreement Generated"),
    PAYMENT_SUBMITTED("Payment Entry"),
    MARKETING_VISIT("Marketing Visit"),
    VISIT_PHOTO("Visit Photo Uploaded"),
    FOLLOW_UP_DUE("Follow-up Due");

    companion object {
        fun fromRaw(raw: String): NotificationType = entries.firstOrNull { it.name == raw } ?: NEW_CUSTOMER
    }
}

@Keep
@IgnoreExtraProperties
data class CompanyConfig(
    @DocumentId val id: String = "",
    val companyName: String = "SEAGULL ENTERPRISES PRIVATE FINANCE",
    val publicName: String = "SANTOSH . S. HARCHANDE",
    val contact: String = "9867365562",
    val setupCompleted: Boolean = false,
    val agreementDraftTitle: String = "",
    val agreementDraftBody: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val phone: String = "",
    val role: String = StaffRole.EMPLOYEE_OFFICE.name,
    val designation: String = "",
    val active: Boolean = true,
    val canGenerateAgreement: Boolean = false,
    val canEditVisits: Boolean = true,
    val canViewAllCustomers: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val staffRole: StaffRole get() = StaffRole.fromRaw(role)
    val adminAccess: Boolean get() = active && staffRole.isAdminRole
}

@Keep
@IgnoreExtraProperties
data class StaffInvite(
    @DocumentId val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val phone: String = "",
    val role: String = StaffRole.EMPLOYEE_FIELD.name,
    val designation: String = "",
    val active: Boolean = true,
    val canGenerateAgreement: Boolean = false,
    val canEditVisits: Boolean = true,
    val canViewAllCustomers: Boolean = false,
    val claimedUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val staffRole: StaffRole get() = StaffRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class Customer(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val mobile: String = "",
    val address: String = "",
    val vehicleNumber: String = "",
    val vehicleDetails: String = "",
    val financeCategory: String = FinanceCategory.PRIVATE_FINANCE.name,
    val notes: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: FinanceCategory get() = FinanceCategory.fromRaw(financeCategory)
}

@Keep
@IgnoreExtraProperties
data class Enquiry(
    @DocumentId val id: String = "",
    val customerName: String = "",
    val mobile: String = "",
    val serviceRequired: String = FinanceCategory.PRIVATE_FINANCE.name,
    val enquiryDate: String = "",
    val followUpDate: String = "",
    val notes: String = "",
    val status: String = EnquiryStatus.NEW.name,
    val assignedToUid: String = "",
    val assignedToName: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val serviceEnum: FinanceCategory get() = FinanceCategory.fromRaw(serviceRequired)
    val statusEnum: EnquiryStatus get() = EnquiryStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class Agreement(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val mobile: String = "",
    val vehicleNumber: String = "",
    val financeCategory: String = FinanceCategory.PRIVATE_FINANCE.name,
    val agreementDate: String = "",
    val draftTitle: String = "",
    val generatedContent: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: FinanceCategory get() = FinanceCategory.fromRaw(financeCategory)
}

@Keep
@IgnoreExtraProperties
data class Payment(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val mobile: String = "",
    val amountReceived: Double = 0.0,
    val paymentDate: String = "",
    val paymentMode: String = PaymentMode.CASH.name,
    val referenceNumber: String = "",
    val notes: String = "",
    val verificationStatus: String = PaymentVerificationStatus.PENDING.name,
    val verifiedByUid: String = "",
    val verifiedByName: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: PaymentMode get() = PaymentMode.fromRaw(paymentMode)
    val statusEnum: PaymentVerificationStatus get() = PaymentVerificationStatus.fromRaw(verificationStatus)
}

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val dateKey: String = "",
    val monthKey: String = "",
    @ServerTimestamp val checkInTime: Timestamp? = null,
    val checkOutTime: Timestamp? = null,
    val checkInLabel: String = "",
    val checkOutLabel: String = "",
    val workingMinutes: Long = 0L,
    val lateArrival: Boolean = false,
    val status: String = AttendanceStatus.PRESENT.name,
    val correctionNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class MarketingVisit(
    @DocumentId val id: String = "",
    val shopName: String = "",
    val contactPerson: String = "",
    val mobile: String = "",
    val mobileConsent: Boolean = false,
    val area: String = "",
    val address: String = "",
    val visitDate: String = "",
    val monthKey: String = "",
    val visitTimeLabel: String = "",
    val purpose: String = "",
    val discussionNotes: String = "",
    val followUpRequired: Boolean = false,
    val followUpDate: String = "",
    val photoBase64: String = "",
    val optionalLocation: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val type: String = NotificationType.NEW_CUSTOMER.name,
    val title: String = "",
    val message: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val targetRole: String = "ADMIN",
    val recipientUid: String = "ADMIN_BROADCAST",
    val read: Boolean = false,
    val dateLabel: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val typeEnum: NotificationType get() = NotificationType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val summary: String = "",
    val performedByUid: String = "",
    val performedByName: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

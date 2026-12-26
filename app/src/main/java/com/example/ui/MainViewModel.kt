package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.friendlyFirestoreMessage
import com.example.data.model.Agreement
import com.example.data.model.AppNotification
import com.example.data.model.AttendanceRecord
import com.example.data.model.AuditLog
import com.example.data.model.CompanyConfig
import com.example.data.model.Customer
import com.example.data.model.Enquiry
import com.example.data.model.MarketingVisit
import com.example.data.model.Payment
import com.example.data.model.StaffInvite
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.FinanceRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: FinanceRepository,
    val currentUserId: String
) : ViewModel() {

    private val _profileState = MutableStateFlow<UiState<UserProfile>>(UiState.Loading)
    val profileState: StateFlow<UiState<UserProfile>> = _profileState.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val companyConfig: StateFlow<UiState<CompanyConfig?>> = repository.observeCompanyConfig()
        .asUiStateFlow("Failed to load company configuration")

    val customers: StateFlow<UiState<List<Customer>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeCustomers(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load customers")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val enquiries: StateFlow<UiState<List<Enquiry>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeEnquiries(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load enquiries")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val agreements: StateFlow<UiState<List<Agreement>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeAgreements(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load agreements")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val payments: StateFlow<UiState<List<Payment>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observePayments(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load payments")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val attendance: StateFlow<UiState<List<AttendanceRecord>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeAttendance(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load attendance")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val marketingVisits: StateFlow<UiState<List<MarketingVisit>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeMarketingVisits(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load marketing visits")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notifications: StateFlow<UiState<List<AppNotification>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.active) {
            repository.observeNotifications(state.data.adminAccess, currentUserId)
                .asUiState("Failed to load notifications")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val users: StateFlow<UiState<List<UserProfile>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.adminAccess) {
            repository.observeUsers().asUiState("Failed to load employees")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    val staffInvites: StateFlow<UiState<List<StaffInvite>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.adminAccess) {
            repository.observeStaffInvites().asUiState("Failed to load staff roster")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    val auditLogs: StateFlow<UiState<List<AuditLog>>> = profileState.flatMapLatest { state ->
        if (state is UiState.Success && state.data.adminAccess) {
            repository.observeAuditLogs().asUiState("Failed to load audit logs")
        } else {
            flowOf(UiState.Success(emptyList()))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    init {
        refreshProfile()
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            repository.loadOrClaimCurrentUserProfile()
                .onSuccess { _profileState.value = UiState.Success(it) }
                .onFailure { _profileState.value = UiState.Error(friendlyFirestoreMessage(it)) }
        }
    }

    private fun actorName(): String =
        (_profileState.value as? UiState.Success)?.data?.fullName?.ifBlank { "Staff" } ?: "Staff"

    private fun isAdmin(): Boolean =
        (_profileState.value as? UiState.Success)?.data?.adminAccess == true

    private fun notify(msg: String) {
        _messages.tryEmit(msg)
    }

    fun completeFirstTimeSetup(
        companyName: String,
        publicName: String,
        contact: String,
        draftTitle: String,
        draftBody: String,
        invites: List<StaffInvite>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveCompanySetupAndRoster(companyName, publicName, contact, draftTitle, draftBody, invites)
                .onSuccess {
                    notify("Company & staff setup saved securely.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveAgreementDraft(title: String, body: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveAgreementMasterDraft(title, body, actorName())
                .onSuccess {
                    notify("Master agreement draft saved.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveCustomer(customer: Customer, onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveCustomer(customer, actorName())
                .onSuccess { id ->
                    notify(if (customer.id.isBlank()) "Customer added successfully." else "Customer updated.")
                    onSuccess(id)
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteCustomer(customer.id, customer.fullName, actorName())
                .onSuccess { notify("Customer deleted.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveEnquiry(enquiry: Enquiry, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveEnquiry(enquiry, actorName())
                .onSuccess {
                    notify(if (enquiry.id.isBlank()) "Enquiry submitted." else "Enquiry updated.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun deleteEnquiry(enquiry: Enquiry) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteEnquiry(enquiry.id, enquiry.customerName, actorName())
                .onSuccess { notify("Enquiry deleted.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveAgreement(agreement: Agreement, onSuccess: (Agreement) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveAgreement(agreement, actorName())
                .onSuccess { id ->
                    notify("Agreement saved to customer profile.")
                    onSuccess(agreement.copy(id = id, createdByName = actorName()))
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun recordPayment(payment: Payment, onSuccess: (Payment) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.recordPayment(payment, isAdmin(), actorName())
                .onSuccess { id ->
                    notify("Payment recorded successfully.")
                    onSuccess(payment.copy(id = id, createdByName = actorName()))
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun verifyPayment(payment: Payment) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.verifyPayment(payment, actorName())
                .onSuccess { notify("Payment verified.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun markAttendanceIn() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.markAttendanceIn(actorName())
                .onSuccess { notify("Attendance IN recorded.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun markAttendanceOut(todayRecord: AttendanceRecord) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.markAttendanceOut(todayRecord, actorName())
                .onSuccess { notify("Attendance OUT recorded.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun correctAttendance(
        record: AttendanceRecord,
        newInLabel: String,
        newOutLabel: String,
        newMinutes: Long,
        newLate: Boolean,
        note: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminCorrectAttendance(record, newInLabel, newOutLabel, newMinutes, newLate, note, actorName())
                .onSuccess {
                    notify("Attendance corrected and logged in audit trail.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveMarketingVisit(visit: MarketingVisit, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveMarketingVisit(visit, actorName())
                .onSuccess {
                    notify(if (visit.id.isBlank()) "Marketing visit saved." else "Marketing visit updated.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun deleteMarketingVisit(visit: MarketingVisit, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteMarketingVisit(visit.id, visit.shopName, actorName())
                .onSuccess {
                    notify("Visit deleted.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun saveStaffInvite(invite: StaffInvite, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveStaffInvite(invite, actorName())
                .onSuccess {
                    notify("Staff roster entry saved.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun deleteStaffInvite(invite: StaffInvite) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteStaffInvite(invite.id, invite.fullName, actorName())
                .onSuccess { notify("Staff invite removed.") }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun updateUserPermissions(user: UserProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserPermissions(user, actorName())
                .onSuccess {
                    notify("Staff permissions updated.")
                    onSuccess()
                }
                .onFailure { notify(friendlyFirestoreMessage(it)) }
            _isBusy.value = false
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val msg = if (firestoreError != null) friendlyFirestoreMessage(firestoreError) else (error.message ?: fallbackError)
                emit(UiState.Error(msg))
            }

    private fun <T> Flow<T>.asUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        this.asUiState(fallbackError)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.signOutUser
import com.example.data.model.Agreement
import com.example.data.model.Customer
import com.example.data.model.MarketingVisit
import com.example.data.model.UiState
import com.example.data.repository.FinanceRepository
import com.example.ui.MainViewModel
import com.example.ui.components.CompanyLogoEmblem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AgreementDraftScreen
import com.example.ui.screens.AgreementPreviewScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BackupAndRestoreScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.EmployeeDashboardScreen
import com.example.ui.screens.EmployeeManagementScreen
import com.example.ui.screens.EnquiriesScreen
import com.example.ui.screens.FirstTimeSetupScreen
import com.example.ui.screens.MarketingVisitDetailScreen
import com.example.ui.screens.MarketingVisitsScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PaymentsAndReceiptsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeagullFinanceTheme
import com.example.util.DateAndFormat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    CUSTOMERS("Customers", Icons.Filled.Groups, Icons.Outlined.Groups),
    VISITS("Visits", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    ATTENDANCE("Attendance", Icons.Filled.Schedule, Icons.Outlined.Schedule),
    MORE("More", Icons.Filled.Menu, Icons.Outlined.Menu)
}

private sealed interface SubScreen {
    data object None : SubScreen
    data object Enquiries : SubScreen
    data class AgreementDraft(val preselectedCustomer: Customer? = null) : SubScreen
    data class AgreementPreview(val agreement: Agreement) : SubScreen
    data object Payments : SubScreen
    data class VisitDetail(val visit: MarketingVisit) : SubScreen
    data object Reports : SubScreen
    data object Notifications : SubScreen
    data object Employees : SubScreen
    data object Backup : SubScreen
    data object Settings : SubScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeagullFinanceTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedApp(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(FinanceRepository(db), currentUserId)
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val companyConfigState by vm.companyConfig.collectAsStateWithLifecycle()
    val customersState by vm.customers.collectAsStateWithLifecycle()
    val enquiriesState by vm.enquiries.collectAsStateWithLifecycle()
    val agreementsState by vm.agreements.collectAsStateWithLifecycle()
    val paymentsState by vm.payments.collectAsStateWithLifecycle()
    val attendanceState by vm.attendance.collectAsStateWithLifecycle()
    val visitsState by vm.marketingVisits.collectAsStateWithLifecycle()
    val notificationsState by vm.notifications.collectAsStateWithLifecycle()
    val usersState by vm.users.collectAsStateWithLifecycle()
    val invitesState by vm.staffInvites.collectAsStateWithLifecycle()
    val auditLogsState by vm.auditLogs.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    val doSignOut: () -> Unit = {
        signOutUser(credentialManager, scope)
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CompanyLogoEmblem(size = 76.dp)
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = NavyPrimary)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading Seagull Finance...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStatePanel(
                    title = "Unable to Load Account",
                    description = pState.message,
                    actionLabel = "Retry",
                    onAction = { vm.refreshProfile() }
                )
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (!profile.active) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmptyStatePanel(
                            title = "Account Deactivated",
                            description = "Your access has been disabled by the administrator. Please contact 9867365562."
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = doSignOut, colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)) {
                            Text("Sign Out", color = PureWhite)
                        }
                    }
                }
                return
            }

            val companyConfig = (companyConfigState as? UiState.Success)?.data
            var setupSkipped by remember { mutableStateOf(false) }

            if (profile.adminAccess && companyConfigState is UiState.Success && (companyConfig == null || !companyConfig.setupCompleted) && !setupSkipped) {
                FirstTimeSetupScreen(
                    isBusy = isBusy,
                    onCompleteSetup = { cName, pName, contact, dTitle, dBody, invites ->
                        vm.completeFirstTimeSetup(cName, pName, contact, dTitle, dBody, invites) {
                            setupSkipped = true
                        }
                    },
                    onSkip = { setupSkipped = true }
                )
                return
            }

            val customers = (customersState as? UiState.Success)?.data ?: emptyList()
            val enquiries = (enquiriesState as? UiState.Success)?.data ?: emptyList()
            val agreements = (agreementsState as? UiState.Success)?.data ?: emptyList()
            val payments = (paymentsState as? UiState.Success)?.data ?: emptyList()
            val attendance = (attendanceState as? UiState.Success)?.data ?: emptyList()
            val visits = (visitsState as? UiState.Success)?.data ?: emptyList()
            val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
            val staffUsers = (usersState as? UiState.Success)?.data ?: emptyList()
            val invites = (invitesState as? UiState.Success)?.data ?: emptyList()
            val auditLogs = (auditLogsState as? UiState.Success)?.data ?: emptyList()
            val unreadNotifications = notifications.count { !it.read }
            val today = remember { DateAndFormat.todayKey() }

            var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
            var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }

            // Handle system back cleanly on every secondary/sub-screen
            if (subScreen != SubScreen.None) {
                BackHandler {
                    subScreen = when (subScreen) {
                        is SubScreen.AgreementPreview -> SubScreen.AgreementDraft()
                        else -> SubScreen.None
                    }
                }
            } else if (currentTab != MainTab.DASHBOARD) {
                BackHandler { currentTab = MainTab.DASHBOARD }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (val sub = subScreen) {
                is SubScreen.Enquiries -> EnquiriesScreen(
                    isAdmin = profile.adminAccess,
                    enquiries = enquiries,
                    staffUsers = staffUsers,
                    onBack = { subScreen = SubScreen.None },
                    onSaveEnquiry = { vm.saveEnquiry(it) },
                    onDeleteEnquiry = { vm.deleteEnquiry(it) }
                )

                is SubScreen.AgreementDraft -> AgreementDraftScreen(
                    isAdmin = profile.adminAccess,
                    canGenerate = profile.canGenerateAgreement,
                    companyConfig = companyConfig,
                    customers = customers,
                    agreements = agreements,
                    preselectedCustomer = sub.preselectedCustomer,
                    onBack = { subScreen = SubScreen.None },
                    onSaveMasterDraft = { title, body -> vm.saveAgreementDraft(title, body) },
                    onPreviewAgreement = { agr -> subScreen = SubScreen.AgreementPreview(agr) }
                )

                is SubScreen.AgreementPreview -> AgreementPreviewScreen(
                    agreement = sub.agreement,
                    onBack = { subScreen = SubScreen.AgreementDraft() },
                    onSaveToCustomer = { agr -> vm.saveAgreement(agr) { saved -> subScreen = SubScreen.AgreementPreview(saved) } }
                )

                is SubScreen.Payments -> PaymentsAndReceiptsScreen(
                    isAdmin = profile.adminAccess,
                    payments = payments,
                    customers = customers,
                    onBack = { subScreen = SubScreen.None },
                    onRecordPayment = { vm.recordPayment(it) },
                    onVerifyPayment = { vm.verifyPayment(it) }
                )

                is SubScreen.VisitDetail -> {
                    val liveVisit = visits.firstOrNull { it.id == sub.visit.id } ?: sub.visit
                    MarketingVisitDetailScreen(
                        visit = liveVisit,
                        isAdmin = profile.adminAccess,
                        canEdit = profile.canEditVisits && liveVisit.employeeUid == currentUserId,
                        onBack = { subScreen = SubScreen.None },
                        onSaveVisit = { vm.saveMarketingVisit(it) },
                        onDeleteVisit = { vm.deleteMarketingVisit(it) { subScreen = SubScreen.None } }
                    )
                }

                is SubScreen.Reports -> ReportsScreen(
                    customers = customers,
                    enquiries = enquiries,
                    agreements = agreements,
                    payments = payments,
                    attendance = attendance,
                    visits = visits,
                    onBack = { subScreen = SubScreen.None }
                )

                is SubScreen.Notifications -> NotificationsScreen(
                    notifications = notifications,
                    onBack = { subScreen = SubScreen.None },
                    onMarkRead = { vm.markNotificationRead(it) }
                )

                is SubScreen.Employees -> EmployeeManagementScreen(
                    staffUsers = staffUsers,
                    invites = invites,
                    onBack = { subScreen = SubScreen.None },
                    onSaveInvite = { vm.saveStaffInvite(it) },
                    onDeleteInvite = { vm.deleteStaffInvite(it) },
                    onUpdateUser = { vm.updateUserPermissions(it) }
                )

                is SubScreen.Backup -> BackupAndRestoreScreen(
                    customers = customers,
                    enquiries = enquiries,
                    agreements = agreements,
                    payments = payments,
                    attendance = attendance,
                    visits = visits,
                    auditLogs = auditLogs,
                    onBack = { subScreen = SubScreen.None }
                )

                is SubScreen.Settings -> SettingsScreen(
                    profile = profile,
                    companyConfig = companyConfig,
                    onBack = { subScreen = SubScreen.None },
                    onSignOut = doSignOut
                )

                SubScreen.None -> {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            NavigationBar(
                                containerColor = NavyPrimary,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NavyPrimary,
                                            selectedTextColor = GoldBright,
                                            indicatorColor = GoldBright,
                                            unselectedIconColor = PureWhite.copy(alpha = 0.72f),
                                            unselectedTextColor = PureWhite.copy(alpha = 0.72f)
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                MainTab.DASHBOARD -> {
                                    if (profile.adminAccess) {
                                        AdminDashboardScreen(
                                            profile = profile,
                                            customers = customers,
                                            enquiries = enquiries,
                                            agreements = agreements,
                                            payments = payments,
                                            attendance = attendance,
                                            visits = visits,
                                            notifications = notifications,
                                            staffUsers = staffUsers,
                                            onOpenNotifications = { subScreen = SubScreen.Notifications },
                                            onOpenCustomers = { currentTab = MainTab.CUSTOMERS },
                                            onOpenEnquiries = { subScreen = SubScreen.Enquiries },
                                            onOpenAgreements = { subScreen = SubScreen.AgreementDraft() },
                                            onOpenPayments = { subScreen = SubScreen.Payments },
                                            onOpenAttendance = { currentTab = MainTab.ATTENDANCE },
                                            onOpenVisits = { currentTab = MainTab.VISITS },
                                            onOpenVisitDetail = { v -> subScreen = SubScreen.VisitDetail(v) },
                                            onOpenReports = { subScreen = SubScreen.Reports }
                                        )
                                    } else {
                                        EmployeeDashboardScreen(
                                            profile = profile,
                                            todayAttendance = attendance.firstOrNull { it.employeeUid == currentUserId && it.dateKey == today },
                                            myVisits = visits,
                                            myCustomers = customers,
                                            myEnquiries = enquiries,
                                            notifications = notifications,
                                            onMarkIn = { vm.markAttendanceIn() },
                                            onMarkOut = { vm.markAttendanceOut(it) },
                                            onAddVisit = { currentTab = MainTab.VISITS },
                                            onOpenVisitDetail = { v -> subScreen = SubScreen.VisitDetail(v) },
                                            onAddCustomer = { currentTab = MainTab.CUSTOMERS },
                                            onOpenEnquiries = { subScreen = SubScreen.Enquiries },
                                            onOpenNotifications = { subScreen = SubScreen.Notifications }
                                        )
                                    }
                                }

                                MainTab.CUSTOMERS -> CustomersScreen(
                                    isAdmin = profile.adminAccess,
                                    customers = customers,
                                    agreements = agreements,
                                    payments = payments,
                                    onSaveCustomer = { vm.saveCustomer(it) },
                                    onDeleteCustomer = { vm.deleteCustomer(it) },
                                    onCreateAgreementForCustomer = { cust -> subScreen = SubScreen.AgreementDraft(cust) }
                                )

                                MainTab.VISITS -> MarketingVisitsScreen(
                                    isAdmin = profile.adminAccess,
                                    canEditVisits = profile.canEditVisits,
                                    visits = visits,
                                    onOpenDetail = { v -> subScreen = SubScreen.VisitDetail(v) },
                                    onSaveVisit = { vm.saveMarketingVisit(it) }
                                )

                                MainTab.ATTENDANCE -> AttendanceScreen(
                                    isAdmin = profile.adminAccess,
                                    currentUid = currentUserId,
                                    records = attendance,
                                    onMarkIn = { vm.markAttendanceIn() },
                                    onMarkOut = { vm.markAttendanceOut(it) },
                                    onCorrect = { rec, inL, outL, min, late, note ->
                                        vm.correctAttendance(rec, inL, outL, min, late, note)
                                    }
                                )

                                MainTab.MORE -> MoreMenuScreen(
                                    profile = profile,
                                    unreadNotifications = unreadNotifications,
                                    onOpenEnquiries = { subScreen = SubScreen.Enquiries },
                                    onOpenAgreements = { subScreen = SubScreen.AgreementDraft() },
                                    onOpenPayments = { subScreen = SubScreen.Payments },
                                    onOpenReports = { subScreen = SubScreen.Reports },
                                    onOpenNotifications = { subScreen = SubScreen.Notifications },
                                    onOpenEmployees = { subScreen = SubScreen.Employees },
                                    onOpenBackup = { subScreen = SubScreen.Backup },
                                    onOpenSettings = { subScreen = SubScreen.Settings }
                                )
                            }
                        }
                    }
                }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (subScreen == SubScreen.None) 88.dp else 16.dp)
                )
            }
        }
    }
}

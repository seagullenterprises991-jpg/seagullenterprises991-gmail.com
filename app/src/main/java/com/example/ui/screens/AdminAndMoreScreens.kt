package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Agreement
import com.example.data.model.AppNotification
import com.example.data.model.AttendanceRecord
import com.example.data.model.AuditLog
import com.example.data.model.CompanyConfig
import com.example.data.model.Customer
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.MarketingVisit
import com.example.data.model.Payment
import com.example.data.model.StaffInvite
import com.example.data.model.StaffRole
import com.example.data.model.UserProfile
import com.example.ui.components.CompanyLogoEmblem
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldBullion
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningAmber
import com.example.util.DateAndFormat
import com.example.util.ExportUtils

private data class MenuActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val adminOnly: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun MoreMenuScreen(
    profile: UserProfile,
    unreadNotifications: Int,
    onOpenEnquiries: () -> Unit,
    onOpenAgreements: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenEmployees: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isAdmin = profile.adminAccess
    val itemsList = listOfNotNull(
        MenuActionItem("New Customer Enquiry", "नवीन चौकशी व फॉलो-अप", Icons.Filled.Assignment, false, onOpenEnquiries),
        MenuActionItem("Agreement Draft & Preview", "करार मसुदा व PDF प्रिंट", Icons.Filled.Description, false, onOpenAgreements),
        MenuActionItem("Payments & Receipts", "पेमेंट नोंदी व पावती PDF", Icons.Filled.Payments, false, onOpenPayments),
        MenuActionItem("Reports (PDF & Excel)", "ग्राहक, हजेरी व मार्केटिंग अहवाल", Icons.Filled.Assessment, false, onOpenReports),
        MenuActionItem(
            "Notifications${if (unreadNotifications > 0) " ($unreadNotifications)" else ""}",
            "इन-अ‍ॅप सूचना व अ‍ॅलर्ट्स",
            Icons.Filled.Notifications,
            false,
            onOpenNotifications
        ),
        if (isAdmin) MenuActionItem("Employee Management", "२ अ‍ॅडमिन व ५ कर्मचारी खाती", Icons.Filled.ManageAccounts, true, onOpenEmployees) else null,
        if (isAdmin) MenuActionItem("Backup, Restore & Audit Log", "सुरक्षित क्लाउड बॅकअप व लॉग", Icons.Filled.Backup, true, onOpenBackup) else null,
        MenuActionItem("Settings & Account", "कंपनी माहिती व लॉगआउट", Icons.Filled.Settings, false, onOpenSettings)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text("Operations & Office Tools", style = MaterialTheme.typography.titleLarge, color = PureWhite)
            Text("${profile.fullName} • ${profile.staffRole.displayName}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(itemsList) { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { item.onClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(item.icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.padding(10.dp).size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = GoldBullion, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(
    customers: List<Customer>,
    enquiries: List<Enquiry>,
    agreements: List<Agreement>,
    payments: List<Payment>,
    attendance: List<AttendanceRecord>,
    visits: List<MarketingVisit>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val today = remember { DateAndFormat.todayKey() }
    val monthKey = remember { DateAndFormat.currentMonthKey() }

    val reports = listOf(
        Triple("Customer Report", "Total: ${customers.size} (Today: ${customers.count { it.createdAt != null }})") { asPdf: Boolean ->
            if (asPdf) {
                ExportUtils.generateTextPdf(
                    context, "Customers_$today.pdf", "Customer Report", "Total Records: ${customers.size}",
                    customers.map { "${it.fullName} | ${it.mobile} | ${it.categoryEnum.displayName} | ${it.vehicleNumber.ifBlank { "-" }}" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Customers_$today.csv",
                    listOf("Name", "Mobile", "Category", "Vehicle No", "Address", "Created By"),
                    customers.map { listOf(it.fullName, it.mobile, it.categoryEnum.displayName, it.vehicleNumber, it.address, it.createdByName) }
                )
            }
        },
        Triple("Attendance Report ($monthKey)", "Records: ${attendance.size}") { asPdf: Boolean ->
            if (asPdf) {
                ExportUtils.generateTextPdf(
                    context, "Attendance_$monthKey.pdf", "Employee Attendance Report", "Month: $monthKey",
                    attendance.map { "${it.dateKey} | ${it.employeeName} | IN: ${it.checkInLabel} | OUT: ${it.checkOutLabel} | ${DateAndFormat.formatDuration(it.workingMinutes)}" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Attendance_$monthKey.csv",
                    listOf("Date", "Employee", "IN", "OUT", "DurationMin", "Late", "Status"),
                    attendance.map { listOf(it.dateKey, it.employeeName, it.checkInLabel, it.checkOutLabel, it.workingMinutes.toString(), if (it.lateArrival) "Yes" else "No", it.status) }
                )
            }
        },
        Triple("Employee Marketing Visits", "Total: ${visits.size} | Today: ${visits.count { it.visitDate == today }}") { asPdf: Boolean ->
            if (asPdf) {
                val grouped = visits.groupingBy { it.employeeName }.eachCount().entries.map { "${it.key}: ${it.value} visits" }
                ExportUtils.generateTextPdf(
                    context, "Marketing_Employees_$monthKey.pdf", "Employee-wise Marketing Visits", "Total: ${visits.size}",
                    grouped + listOf("") + visits.map { "${it.visitDate} ${it.visitTimeLabel} | ${it.employeeName} | ${it.shopName} (${it.area})" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Marketing_Employees_$monthKey.csv",
                    listOf("Date", "Time", "Employee", "Shop", "Area", "Purpose", "FollowUp"),
                    visits.map { listOf(it.visitDate, it.visitTimeLabel, it.employeeName, it.shopName, it.area, it.purpose, if (it.followUpRequired) it.followUpDate else "No") }
                )
            }
        },
        Triple("Area-wise Marketing Report", "Areas: ${visits.map { it.area }.distinct().size}") { asPdf: Boolean ->
            val grouped = visits.groupingBy { it.area }.eachCount().entries.sortedByDescending { it.value }
            if (asPdf) {
                ExportUtils.generateTextPdf(
                    context, "Marketing_Areas_$monthKey.pdf", "Area-wise Marketing Report", "Unique Areas: ${grouped.size}",
                    grouped.map { "${it.key}: ${it.value} visits" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Marketing_Areas_$monthKey.csv",
                    listOf("Area", "Visit Count"),
                    grouped.map { listOf(it.key, it.value.toString()) }
                )
            }
        },
        Triple("Follow-up Pending Report", "Open: ${enquiries.count { it.statusEnum == EnquiryStatus.FOLLOW_UP || it.statusEnum == EnquiryStatus.NEW } + visits.count { it.followUpRequired }}") { asPdf: Boolean ->
            val enqRows = enquiries.filter { it.statusEnum == EnquiryStatus.NEW || it.statusEnum == EnquiryStatus.FOLLOW_UP }
            val visRows = visits.filter { it.followUpRequired }
            if (asPdf) {
                val lines = enqRows.map { "Enquiry | ${it.customerName} | ${it.mobile} | ${it.followUpDate.ifBlank { it.status }}" } +
                    visRows.map { "Visit | ${it.shopName} | ${it.area} | ${it.followUpDate}" }
                ExportUtils.generateTextPdf(context, "Followups_$today.pdf", "Pending Follow-up Report", "Enquiries: ${enqRows.size} | Visits: ${visRows.size}", lines)
            } else {
                val rows = enqRows.map { listOf("Enquiry", it.customerName, it.mobile, it.followUpDate, it.assignedToName) } +
                    visRows.map { listOf("Visit", it.shopName, it.area, it.followUpDate, it.employeeName) }
                ExportUtils.generateCsvFile(context, "Followups_$today.csv", listOf("Type", "Name/Shop", "Mobile/Area", "FollowUpDate", "Staff"), rows)
            }
        },
        Triple("Payment Collection Report", "Total: ${DateAndFormat.formatInr(payments.sumOf { it.amountReceived })}") { asPdf: Boolean ->
            if (asPdf) {
                ExportUtils.generateTextPdf(
                    context, "Payments_$monthKey.pdf", "Payment Collection Report", "Total: ${DateAndFormat.formatInr(payments.sumOf { it.amountReceived })}",
                    payments.map { "${it.paymentDate} | ${it.customerName} | ${DateAndFormat.formatInr(it.amountReceived)} | ${it.modeEnum.displayName} | ${it.statusEnum.displayName}" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Payments_$monthKey.csv",
                    listOf("Date", "Customer", "Mobile", "Amount", "Mode", "RefNo", "Status"),
                    payments.map { listOf(it.paymentDate, it.customerName, it.mobile, it.amountReceived.toString(), it.paymentMode, it.referenceNumber, it.verificationStatus) }
                )
            }
        },
        Triple("Agreements Report", "Generated: ${agreements.size}") { asPdf: Boolean ->
            if (asPdf) {
                ExportUtils.generateTextPdf(
                    context, "Agreements_$monthKey.pdf", "Agreements Report", "Total Agreements: ${agreements.size}",
                    agreements.map { "${it.agreementDate} | ${it.customerName} | ${it.mobile} | ${it.draftTitle}" }
                )
            } else {
                ExportUtils.generateCsvFile(
                    context, "Agreements_$monthKey.csv",
                    listOf("Date", "Customer", "Mobile", "Vehicle", "Category", "Title", "Created By"),
                    agreements.map { listOf(it.agreementDate, it.customerName, it.mobile, it.vehicleNumber, it.categoryEnum.displayName, it.draftTitle, it.createdByName) }
                )
            }
        }
    )

    Scaffold(topBar = { SubScreenTopBar("Reports & Exports", "PDF व Excel (CSV) अहवाल", onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(reports) { (title, summary, exporter) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val file = exporter(true)
                                    ExportUtils.shareFile(context, file, "application/pdf", "Export $title PDF")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    val file = exporter(false)
                                    ExportUtils.shareFile(context, file, "text/csv", "Export $title Excel")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Excel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Scaffold(topBar = { SubScreenTopBar("Notifications", "इन-अ‍ॅप सूचना व अ‍ॅलर्ट्स", onBack) }) { padding ->
        if (notifications.isEmpty()) {
            EmptyStatePanel(
                title = "No Notifications",
                description = "Activity alerts for attendance, visits, enquiries, customers, agreements, and payments appear here.",
                icon = Icons.Outlined.Notifications,
                modifier = Modifier.padding(padding).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notifications, key = { it.id }) { n ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (n.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, if (n.read) MaterialTheme.colorScheme.outline else GoldBullion),
                        modifier = Modifier.fillMaxWidth().clickable { if (!n.read) onMarkRead(n.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${n.dateLabel} • ${n.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                            Text("By ${n.employeeName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeManagementScreen(
    staffUsers: List<UserProfile>,
    invites: List<StaffInvite>,
    onBack: () -> Unit,
    onSaveInvite: (StaffInvite) -> Unit,
    onDeleteInvite: (StaffInvite) -> Unit,
    onUpdateUser: (UserProfile) -> Unit
) {
    var showInviteDialog by remember { mutableStateOf(false) }
    var editingInvite by remember { mutableStateOf<StaffInvite?>(null) }
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }
    var deleteInvite by remember { mutableStateOf<StaffInvite?>(null) }

    Scaffold(
        topBar = { SubScreenTopBar("Employee Management", "२ अ‍ॅडमिन व ५ कर्मचारी खाती", onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingInvite = null; showInviteDialog = true },
                containerColor = NavyPrimary,
                contentColor = GoldBright
            ) { Icon(Icons.Filled.Add, contentDescription = "Add Staff Account") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Accounts use secure Google Sign-In authentication (zero hardcoded passwords). Add a staff member's Google email below to assign their role & permissions automatically when they sign in.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            item { SectionHeader("Active Signed-In Accounts (${staffUsers.size})") }
            items(staffUsers, key = { it.userId }) { u ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(u.staffRole.displayName, MaterialTheme.colorScheme.primaryContainer, NavyPrimary)
                                StatusBadge(
                                    if (u.active) "ACTIVE" else "DEACTIVATED",
                                    if (u.active) SuccessContainer else WarningContainer,
                                    if (u.active) SuccessGreen else WarningAmber
                                )
                            }
                        }
                        IconButton(onClick = { editingUser = u }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Permissions", tint = NavyPrimary)
                        }
                    }
                }
            }

            item { SectionHeader("Pre-Registered Staff Roster (${invites.size})") }
            items(invites, key = { it.id }) { inv ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(inv.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${inv.staffRole.displayName} • ${if (inv.claimedUid.isNotBlank()) "Signed In" else "Pending Login"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Row {
                            IconButton(onClick = { editingInvite = inv; showInviteDialog = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Invite", tint = NavyPrimary)
                            }
                            IconButton(onClick = { deleteInvite = inv }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Invite", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInviteDialog) {
        StaffInviteDialog(
            initial = editingInvite,
            onDismiss = { showInviteDialog = false },
            onSave = { onSaveInvite(it); showInviteDialog = false }
        )
    }

    editingUser?.let { u ->
        UserPermissionsDialog(
            user = u,
            onDismiss = { editingUser = null },
            onSave = { onUpdateUser(it); editingUser = null }
        )
    }

    deleteInvite?.let { inv ->
        ConfirmDeleteDialog(
            title = "Remove Staff Roster Entry?",
            message = "Remove invite for ${inv.fullName}?",
            onConfirm = { onDeleteInvite(inv); deleteInvite = null },
            onDismiss = { deleteInvite = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffInviteDialog(
    initial: StaffInvite?,
    onDismiss: () -> Unit,
    onSave: (StaffInvite) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var role by remember { mutableStateOf(initial?.staffRole ?: StaffRole.EMPLOYEE_FIELD) }
    var canAgree by remember { mutableStateOf(initial?.canGenerateAgreement ?: false) }
    var canEditVisits by remember { mutableStateOf(initial?.canEditVisits ?: true) }
    var roleMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Staff Account" else "Edit Staff Account") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Google Email *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(expanded = roleMenu, onExpandedChange = { roleMenu = it }) {
                    OutlinedTextField(
                        value = "${role.displayName} (${role.marathiLabel})",
                        onValueChange = {}, readOnly = true, label = { Text("Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(roleMenu) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = roleMenu, onDismissRequest = { roleMenu = false }) {
                        StaffRole.entries.forEach { r ->
                            DropdownMenuItem(text = { Text("${r.displayName} (${r.marathiLabel})") }, onClick = { role = r; roleMenu = false })
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = canAgree, onCheckedChange = { canAgree = it })
                    Text("Can generate agreements", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = canEditVisits, onCheckedChange = { canEditVisits = it })
                    Text("Can edit own marketing visits", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: StaffInvite()).copy(
                            fullName = name, email = email.trim().lowercase(), phone = phone,
                            role = role.name, designation = role.displayName,
                            canGenerateAgreement = canAgree || role.isAdminRole,
                            canEditVisits = canEditVisits,
                            canViewAllCustomers = role.isAdminRole
                        )
                    )
                },
                enabled = name.isNotBlank() && email.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun UserPermissionsDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var active by remember { mutableStateOf(user.active) }
    var canAgree by remember { mutableStateOf(user.canGenerateAgreement) }
    var canEditVisits by remember { mutableStateOf(user.canEditVisits) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Permissions: ${user.fullName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(user.email, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Account Active")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Allow Agreement Generation")
                    Switch(checked = canAgree, onCheckedChange = { canAgree = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Allow Editing Visits")
                    Switch(checked = canEditVisits, onCheckedChange = { canEditVisits = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(user.copy(active = active, canGenerateAgreement = canAgree, canEditVisits = canEditVisits)) },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun BackupAndRestoreScreen(
    customers: List<Customer>,
    enquiries: List<Enquiry>,
    agreements: List<Agreement>,
    payments: List<Payment>,
    attendance: List<AttendanceRecord>,
    visits: List<MarketingVisit>,
    auditLogs: List<AuditLog>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(topBar = { SubScreenTopBar("Backup & Audit Log", "सुरक्षित बॅकअप व कृती नोंद", onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBullion)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, tint = SuccessGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Cloud Firestore Sync Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "All records sync in real time to your protected Firebase Firestore Enterprise database with zero-trust role-based security rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                val file = ExportUtils.generateBackupJsonFile(
                                    context, customers, enquiries, agreements, payments, attendance, visits
                                )
                                ExportUtils.shareFile(context, file, "application/json", "Export Secure JSON Backup")
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text("Export Secure JSON Backup", color = PureWhite)
                        }
                    }
                }
            }

            item { SectionHeader("Immutable Audit Logs (${auditLogs.size})", "महत्त्वाच्या कृतींचा इतिहास") }
            if (auditLogs.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No Audit Entries Yet",
                        description = "Important edits, agreements, payments, and attendance corrections are automatically logged here.",
                        icon = Icons.Filled.History
                    )
                }
            } else {
                items(auditLogs.take(60), key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.action, style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                                Text("${log.dateLabel} ${log.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                            Text("By ${log.performedByName} • ${log.entityType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    companyConfig: CompanyConfig?,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {
    Scaffold(topBar = { SubScreenTopBar("Settings & Account", "कंपनी व खाते माहिती", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBullion.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CompanyLogoEmblem(size = 76.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(companyConfig?.companyName ?: "SEAGULL ENTERPRISES PRIVATE FINANCE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Public Name: ${companyConfig?.publicName ?: "SANTOSH . S. HARCHANDE"}", style = MaterialTheme.typography.bodySmall)
                    Text("Contact: ${companyConfig?.contact ?: "9867365562"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Signed-in Account", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(profile.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Role: ${profile.staffRole.displayName} (${profile.staffRole.marathiLabel})", style = MaterialTheme.typography.bodySmall)
                    Text("Agreement Generation: ${if (profile.canGenerateAgreement || profile.adminAccess) "Allowed" else "Admin Approval Needed"}", style = MaterialTheme.typography.labelSmall)
                }
            }

            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}

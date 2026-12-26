package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Agreement
import com.example.data.model.AppNotification
import com.example.data.model.AttendanceRecord
import com.example.data.model.Customer
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.MarketingVisit
import com.example.data.model.Payment
import com.example.data.model.StaffRole
import com.example.data.model.UserProfile
import com.example.ui.components.Base64PhotoView
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExecutiveHeroHeader
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldBullion
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.DateAndFormat

@Composable
fun AdminDashboardScreen(
    profile: UserProfile,
    customers: List<Customer>,
    enquiries: List<Enquiry>,
    agreements: List<Agreement>,
    payments: List<Payment>,
    attendance: List<AttendanceRecord>,
    visits: List<MarketingVisit>,
    notifications: List<AppNotification>,
    staffUsers: List<UserProfile>,
    onOpenNotifications: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenEnquiries: () -> Unit,
    onOpenAgreements: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenVisits: () -> Unit,
    onOpenVisitDetail: (MarketingVisit) -> Unit,
    onOpenReports: () -> Unit
) {
    val today = remember { DateAndFormat.todayKey() }
    val monthKey = remember { DateAndFormat.currentMonthKey() }
    val unreadCount = notifications.count { !it.read }
    val todayAttendance = attendance.filter { it.dateKey == today }
    val todayVisitsAll = visits.filter { it.visitDate == today }
    val monthVisits = visits.filter { it.monthKey == monthKey }
    val totalCollected = payments.sumOf { it.amountReceived }
    val todayCollected = payments.filter { it.paymentDate == today }.sumOf { it.amountReceived }
    val pendingFollowUps = enquiries.filter { it.statusEnum == EnquiryStatus.FOLLOW_UP || it.statusEnum == EnquiryStatus.NEW }
    val visitFollowUps = visits.filter { it.followUpRequired && it.followUpDate.isNotBlank() }

    var selectedEmpFilter by remember { mutableStateOf("ALL") }
    var selectedAreaFilter by remember { mutableStateOf("ALL") }
    val areas = remember(todayVisitsAll) { listOf("ALL") + todayVisitsAll.map { it.area }.distinct().sorted() }
    val empNames = remember(todayVisitsAll) { listOf("ALL") + todayVisitsAll.map { it.employeeName }.distinct().sorted() }
    val filteredTodayVisits = todayVisitsAll.filter {
        (selectedEmpFilter == "ALL" || it.employeeName == selectedEmpFilter) &&
            (selectedAreaFilter == "ALL" || it.area == selectedAreaFilter)
    }

    val fieldEmpCounts = remember(todayVisitsAll, staffUsers) {
        val grouped = todayVisitsAll.groupingBy { it.employeeName }.eachCount()
        val fieldNames = staffUsers.filter { it.staffRole == StaffRole.EMPLOYEE_FIELD }.map { it.fullName }
        (fieldNames.associateWith { grouped[it] ?: 0 } + grouped).toList().sortedByDescending { it.second }
    }
    val monthlyEmpCounts = remember(monthVisits) {
        monthVisits.groupingBy { it.employeeName }.eachCount().toList().sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExecutiveHeroHeader(
                title = "SEAGULL ENTERPRISES",
                subtitle = "PRIVATE FINANCE • SANTOSH . S. HARCHANDE",
                badgeText = profile.staffRole.displayName,
                trailing = {
                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("dashboard_notifications_button")
                        ) {
                            Icon(
                                imageVector = if (unreadCount > 0) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = GoldBright
                            )
                        }
                        if (unreadCount > 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.error,
                                shape = CircleShape,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = unreadCount.coerceAtMost(99).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            )
        }

        // Executive KPIs (2x2 grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = "Total Customers",
                        value = customers.size.toString(),
                        subLabel = "एकूण ग्राहक",
                        icon = Icons.Filled.Groups,
                        accentColor = NavyPrimary,
                        onClick = onOpenCustomers,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        label = "New Enquiries",
                        value = enquiries.count { it.statusEnum == EnquiryStatus.NEW }.toString(),
                        subLabel = "${pendingFollowUps.size} open",
                        icon = Icons.Filled.Assignment,
                        accentColor = InfoBlue,
                        onClick = onOpenEnquiries,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = "Agreements Created",
                        value = agreements.size.toString(),
                        subLabel = "करारपत्रे",
                        icon = Icons.Filled.Description,
                        accentColor = GoldBullion,
                        onClick = onOpenAgreements,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        label = "Payments Collected",
                        value = DateAndFormat.formatInr(totalCollected),
                        subLabel = "Today: ${DateAndFormat.formatInr(todayCollected)}",
                        icon = Icons.Filled.Payments,
                        accentColor = SuccessGreen,
                        onClick = onOpenPayments,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Today's Employee Attendance IN/OUT
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(
                        title = "Today's Attendance",
                        marathiSubtitle = "आजची कर्मचारी उपस्थिती (IN / OUT)",
                        actionLabel = "View All",
                        onActionClick = onOpenAttendance
                    )
                    Spacer(Modifier.height(8.dp))
                    if (todayAttendance.isEmpty()) {
                        Text(
                            "No attendance marked yet today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        todayAttendance.take(7).forEach { rec ->
                            val isOut = rec.checkOutLabel.isNotBlank()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.employeeName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "IN: ${rec.checkInLabel}" + if (isOut) " • OUT: ${rec.checkOutLabel}" else " • Working",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(
                                    text = if (isOut) "OUT" else if (rec.lateArrival) "LATE IN" else "IN",
                                    backgroundColor = if (isOut) InfoContainer else if (rec.lateArrival) WarningContainer else SuccessContainer,
                                    contentColor = if (isOut) InfoBlue else if (rec.lateArrival) WarningAmber else SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        // KEY REQUIREMENT: Today's Marketing Visits
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, GoldBullion.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                "Today's Marketing Visits",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "आजच्या फील्ड मार्केटिंग भेटी (${DateAndFormat.formatDisplayDate(today)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = NavyPrimary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${todayVisitsAll.size} Visits",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Employee-wise count strip
                    if (fieldEmpCounts.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(fieldEmpCounts) { (name, count) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Spacer(Modifier.width(6.dp))
                                        Surface(color = NavyPrimary, shape = CircleShape) {
                                            Text(
                                                count.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldBright,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // Filters for employee and area
                    if (empNames.size > 1 || areas.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(empNames) { emp ->
                                FilterChip(
                                    selected = selectedEmpFilter == emp,
                                    onClick = { selectedEmpFilter = emp },
                                    label = { Text(if (emp == "ALL") "All Staff" else emp, maxLines = 1) }
                                )
                            }
                            items(areas.filter { it != "ALL" }) { area ->
                                FilterChip(
                                    selected = selectedAreaFilter == area,
                                    onClick = { selectedAreaFilter = if (selectedAreaFilter == area) "ALL" else area },
                                    label = { Text(area, maxLines = 1) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    if (filteredTodayVisits.isEmpty()) {
                        Text(
                            "No marketing visits submitted for today yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        filteredTodayVisits.forEach { visit ->
                            VisitMiniRow(visit = visit, onClick = { onOpenVisitDetail(visit) })
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    Button(
                        onClick = onOpenVisits,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open All Field Marketing Visits", color = PureWhite)
                    }
                }
            }
        }

        // Monthly Marketing Visit Summary & Employee Performance
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(
                        title = "Monthly Marketing Summary",
                        marathiSubtitle = "${DateAndFormat.formatMonthLabel(monthKey)} • Total: ${monthVisits.size} visits",
                        actionLabel = "Reports",
                        onActionClick = onOpenReports
                    )
                    Spacer(Modifier.height(8.dp))
                    if (monthlyEmpCounts.isEmpty()) {
                        Text("No monthly visits logged yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        monthlyEmpCounts.forEach { (emp, count) ->
                            val custCount = customers.count { it.createdByName == emp }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(emp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "$count visits • $custCount customers",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pending Follow-ups
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(
                        title = "Pending Follow-ups",
                        marathiSubtitle = "प्रलंबित फॉलो-अप यादी (${pendingFollowUps.size + visitFollowUps.size})"
                    )
                    Spacer(Modifier.height(8.dp))
                    if (pendingFollowUps.isEmpty() && visitFollowUps.isEmpty()) {
                        Text("No pending follow-ups.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        pendingFollowUps.take(4).forEach { enq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenEnquiries() }
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(enq.customerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("Enquiry • ${enq.serviceEnum.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(enq.followUpDate.ifBlank { enq.statusEnum.displayName }, WarningContainer, WarningAmber)
                            }
                        }
                        visitFollowUps.take(4).forEach { v ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenVisitDetail(v) }
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.shopName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("Visit • ${v.area} (${v.employeeName})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(v.followUpDate, InfoContainer, InfoBlue)
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity Notifications
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(
                        title = "Recent Activity & Alerts",
                        marathiSubtitle = "ताज्या घडामोडी व सूचना",
                        actionLabel = "See All",
                        onActionClick = onOpenNotifications
                    )
                    Spacer(Modifier.height(8.dp))
                    if (notifications.isEmpty()) {
                        Text("No activity alerts yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        notifications.take(5).forEach { n ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = if (n.read) MaterialTheme.colorScheme.onSurfaceVariant else GoldBullion,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${n.dateLabel} • ${n.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeDashboardScreen(
    profile: UserProfile,
    todayAttendance: AttendanceRecord?,
    myVisits: List<MarketingVisit>,
    myCustomers: List<Customer>,
    myEnquiries: List<Enquiry>,
    notifications: List<AppNotification>,
    onMarkIn: () -> Unit,
    onMarkOut: (AttendanceRecord) -> Unit,
    onAddVisit: () -> Unit,
    onOpenVisitDetail: (MarketingVisit) -> Unit,
    onAddCustomer: () -> Unit,
    onOpenEnquiries: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val today = remember { DateAndFormat.todayKey() }
    val todayVisits = myVisits.filter { it.visitDate == today }
    val unread = notifications.count { !it.read }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExecutiveHeroHeader(
                title = profile.fullName.ifBlank { "Staff Member" },
                subtitle = "SEAGULL ENTERPRISES PRIVATE FINANCE",
                badgeText = "${profile.staffRole.displayName} • ${profile.staffRole.marathiLabel}",
                trailing = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(
                            imageVector = if (unread > 0) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = GoldBright
                        )
                    }
                }
            )
        }

        // Quick Attendance IN / OUT Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBullion.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Today's Attendance • आजची हजेरी", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    val statusText = when {
                        todayAttendance == null -> "Not checked IN yet"
                        todayAttendance.checkOutLabel.isBlank() -> "Checked IN at ${todayAttendance.checkInLabel}"
                        else -> "Completed • IN: ${todayAttendance.checkInLabel} | OUT: ${todayAttendance.checkOutLabel}"
                    }
                    Text(statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onMarkIn,
                            enabled = todayAttendance == null,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("quick_in_button")
                        ) {
                            Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("MARK IN")
                        }
                        Button(
                            onClick = { if (todayAttendance != null) onMarkOut(todayAttendance) },
                            enabled = todayAttendance != null && todayAttendance.checkOutLabel.isBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("quick_out_button")
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("MARK OUT")
                        }
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    label = "Today's Visits",
                    value = todayVisits.size.toString(),
                    subLabel = "Total: ${myVisits.size}",
                    icon = Icons.Filled.Storefront,
                    accentColor = GoldBullion,
                    onClick = onAddVisit,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = "My Customers",
                    value = myCustomers.size.toString(),
                    subLabel = "${myEnquiries.size} enquiries",
                    icon = Icons.Filled.BusinessCenter,
                    accentColor = NavyPrimary,
                    onClick = onAddCustomer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Primary Field Marketing Actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onAddVisit,
                    modifier = Modifier.weight(1f).height(52.dp).testTag("emp_add_visit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Visit", color = PureWhite)
                }
                Button(
                    onClick = onAddCustomer,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldBullion)
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, tint = NavyPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Customer", color = NavyPrimary)
                }
            }
        }

        // My Recent Visits
        item {
            SectionHeader(title = "My Recent Marketing Visits", marathiSubtitle = "माझ्या मार्केटिंग भेटी")
        }
        if (myVisits.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = "No Visits Logged Yet",
                    description = "Tap Add Visit to record shop visits with photos and follow-ups.",
                    icon = Icons.Outlined.PhotoCamera,
                    actionLabel = "Add First Visit",
                    onAction = onAddVisit
                )
            }
        } else {
            items(myVisits.take(8), key = { it.id }) { visit ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        VisitMiniRow(visit = visit, onClick = { onOpenVisitDetail(visit) })
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { onOpenEnquiries() }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = NavyPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Assigned Enquiries (${myEnquiries.size})", style = MaterialTheme.typography.titleSmall)
                        Text("Tap to view and update follow-up status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = GoldBullion)
                }
            }
        }
    }
}

@Composable
fun VisitMiniRow(
    visit: MarketingVisit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (visit.photoBase64.isNotBlank()) {
            Base64PhotoView(
                base64 = visit.photoBase64,
                contentDescription = "Photo of ${visit.shopName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = visit.shopName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${visit.area} • ${visit.visitTimeLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "By ${visit.employeeName} (${visit.visitDate})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (visit.followUpRequired) {
            StatusBadge("Follow-up", WarningContainer, WarningAmber)
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceRecord
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.DateAndFormat
import com.example.util.ExportUtils

@Composable
fun AttendanceScreen(
    isAdmin: Boolean,
    currentUid: String,
    records: List<AttendanceRecord>,
    onMarkIn: () -> Unit,
    onMarkOut: (AttendanceRecord) -> Unit,
    onCorrect: (AttendanceRecord, String, String, Long, Boolean, String) -> Unit
) {
    val context = LocalContext.current
    val today = remember { DateAndFormat.todayKey() }
    val monthKey = remember { DateAndFormat.currentMonthKey() }
    val myToday = records.firstOrNull { it.employeeUid == currentUid && it.dateKey == today }
    val monthRecords = records.filter { it.monthKey == monthKey }
    val myMonth = monthRecords.filter { it.employeeUid == currentUid }
    val lateCount = (if (isAdmin) monthRecords else myMonth).count { it.lateArrival }
    val totalMinutes = (if (isAdmin) monthRecords else myMonth).sumOf { it.workingMinutes }
    var editingRecord by remember { mutableStateOf<AttendanceRecord?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text("Attendance IN / OUT", style = MaterialTheme.typography.titleLarge, color = PureWhite)
            Text(
                "कर्मचारी हजेरी • ${DateAndFormat.formatDisplayDate(today)} • Server Time (No GPS)",
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live IN / OUT Action Panel
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("My Attendance Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        val statusDesc = when {
                            myToday == null -> "Tap IN to start your shift. Server timestamp is recorded automatically."
                            myToday.checkOutLabel.isBlank() -> "Checked IN at ${myToday.checkInLabel}. Tap OUT when finished."
                            else -> "Completed • IN: ${myToday.checkInLabel} | OUT: ${myToday.checkOutLabel} (${DateAndFormat.formatDuration(myToday.workingMinutes)})"
                        }
                        Text(statusDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onMarkIn,
                                enabled = myToday == null,
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1f).height(54.dp).testTag("attendance_in_button")
                            ) {
                                Icon(Icons.Filled.Login, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("IN")
                            }
                            Button(
                                onClick = { if (myToday != null) onMarkOut(myToday) },
                                enabled = myToday != null && myToday.checkOutLabel.isBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                modifier = Modifier.weight(1f).height(54.dp).testTag("attendance_out_button")
                            ) {
                                Icon(Icons.Filled.Logout, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("OUT")
                            }
                        }
                    }
                }
            }

            // Monthly Summary KPIs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        label = "Present Entries",
                        value = (if (isAdmin) monthRecords.size else myMonth.size).toString(),
                        subLabel = DateAndFormat.formatMonthLabel(monthKey),
                        icon = Icons.Filled.Schedule,
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        label = "Late Arrivals",
                        value = lateCount.toString(),
                        subLabel = DateAndFormat.formatDuration(totalMinutes),
                        icon = Icons.Filled.Schedule,
                        accentColor = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Export Buttons
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val lines = monthRecords.map { r ->
                                "${r.dateKey} | ${r.employeeName} | IN: ${r.checkInLabel} | OUT: ${r.checkOutLabel.ifBlank { "-" }} | ${DateAndFormat.formatDuration(r.workingMinutes)} | ${if (r.lateArrival) "LATE" else "ON TIME"} | ${r.status}"
                            }.ifEmpty { listOf("No attendance records found for $monthKey.") }
                            val pdf = ExportUtils.generateTextPdf(
                                context,
                                "Attendance_$monthKey.pdf",
                                "Monthly Attendance Report — ${DateAndFormat.formatMonthLabel(monthKey)}",
                                "Total Entries: ${monthRecords.size} • Late Arrivals: $lateCount",
                                lines
                            )
                            ExportUtils.shareFile(context, pdf, "application/pdf", "Share Attendance PDF")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF Report")
                    }
                    OutlinedButton(
                        onClick = {
                            val headers = listOf("Date", "Employee", "IN Time", "OUT Time", "Duration (Min)", "Late", "Status", "Correction Note")
                            val rows = monthRecords.map {
                                listOf(it.dateKey, it.employeeName, it.checkInLabel, it.checkOutLabel, it.workingMinutes.toString(), if (it.lateArrival) "Yes" else "No", it.status, it.correctionNote)
                            }
                            val csv = ExportUtils.generateCsvFile(context, "Attendance_$monthKey.csv", headers, rows)
                            ExportUtils.shareFile(context, csv, "text/csv", "Share Excel CSV")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Excel (CSV)")
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (isAdmin) "All Staff Attendance Records" else "My Attendance History",
                    marathiSubtitle = "मासिक हजेरी नोंद"
                )
            }

            if (records.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No Attendance Recorded",
                        description = "Press IN above to mark your first shift.",
                        icon = Icons.Outlined.Schedule
                    )
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    val isOut = rec.checkOutLabel.isNotBlank()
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
                                Text(rec.employeeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${rec.dateKey} • IN: ${rec.checkInLabel} • OUT: ${rec.checkOutLabel.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Duration: ${DateAndFormat.formatDuration(rec.workingMinutes)}" + if (rec.lateArrival) " • Late Arrival" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (rec.correctionNote.isNotBlank()) {
                                    Text("Audit Note: ${rec.correctionNote}", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(
                                    text = if (rec.status == "CORRECTED") "CORRECTED" else if (isOut) "DONE" else "IN",
                                    backgroundColor = if (rec.status == "CORRECTED") WarningContainer else if (isOut) InfoContainer else SuccessContainer,
                                    contentColor = if (rec.status == "CORRECTED") WarningAmber else if (isOut) InfoBlue else SuccessGreen
                                )
                                if (isAdmin) {
                                    IconButton(onClick = { editingRecord = rec }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Correct Attendance", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingRecord?.let { rec ->
        var inLabel by remember { mutableStateOf(rec.checkInLabel) }
        var outLabel by remember { mutableStateOf(rec.checkOutLabel) }
        var minutesText by remember { mutableStateOf(rec.workingMinutes.toString()) }
        var late by remember { mutableStateOf(rec.lateArrival) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { editingRecord = null },
            title = { Text("Correct Attendance (Audit Logged)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${rec.employeeName} — ${rec.dateKey}", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(value = inLabel, onValueChange = { inLabel = it }, label = { Text("IN Time Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = outLabel, onValueChange = { outLabel = it }, label = { Text("OUT Time Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = minutesText, onValueChange = { minutesText = it.filter { ch -> ch.isDigit() } }, label = { Text("Working Minutes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = late, onCheckedChange = { late = it })
                        Text("Late Arrival")
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Reason for Correction *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCorrect(rec, inLabel, outLabel, minutesText.toLongOrNull() ?: 0L, late, note)
                        editingRecord = null
                    },
                    enabled = note.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) { Text("Save & Log") }
            },
            dismissButton = { TextButton(onClick = { editingRecord = null }) { Text("Cancel") } }
        )
    }
}

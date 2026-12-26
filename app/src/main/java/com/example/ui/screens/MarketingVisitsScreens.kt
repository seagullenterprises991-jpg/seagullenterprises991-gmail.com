package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.MarketingVisit
import com.example.ui.components.Base64PhotoView
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.DateAndFormat
import com.example.util.ImageUtils

@Composable
fun MarketingVisitsScreen(
    isAdmin: Boolean,
    canEditVisits: Boolean,
    visits: List<MarketingVisit>,
    onOpenDetail: (MarketingVisit) -> Unit,
    onSaveVisit: (MarketingVisit) -> Unit
) {
    var dateFilter by remember { mutableStateOf("ALL") }
    var empFilter by remember { mutableStateOf("ALL") }
    var areaFilter by remember { mutableStateOf("ALL") }
    var showForm by remember { mutableStateOf(false) }

    val today = remember { DateAndFormat.todayKey() }
    val areas = remember(visits) { listOf("ALL") + visits.map { it.area }.distinct().sorted() }
    val emps = remember(visits) { listOf("ALL") + visits.map { it.employeeName }.distinct().sorted() }

    val filtered = visits.filter { v ->
        (dateFilter == "ALL" || (dateFilter == "TODAY" && v.visitDate == today)) &&
            (empFilter == "ALL" || v.employeeName == empFilter) &&
            (areaFilter == "ALL" || v.area == areaFilter)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true },
                containerColor = NavyPrimary,
                contentColor = GoldBright,
                modifier = Modifier.testTag("add_marketing_visit_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Marketing Visit")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("Marketing Field Visits", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                Text(
                    "फील्ड मार्केटिंग भेटी • Today: ${visits.count { it.visitDate == today }} | Total: ${visits.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = dateFilter == "TODAY",
                        onClick = { dateFilter = if (dateFilter == "TODAY") "ALL" else "TODAY" },
                        label = { Text("Today") }
                    )
                }
                if (isAdmin && emps.size > 2) {
                    items(emps.filter { it != "ALL" }) { e ->
                        FilterChip(
                            selected = empFilter == e,
                            onClick = { empFilter = if (empFilter == e) "ALL" else e },
                            label = { Text(e, maxLines = 1) }
                        )
                    }
                }
                items(areas.filter { it != "ALL" }) { area ->
                    FilterChip(
                        selected = areaFilter == area,
                        onClick = { areaFilter = if (areaFilter == area) "ALL" else area },
                        label = { Text(area, maxLines = 1) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStatePanel(
                    title = "No Marketing Visits Found",
                    description = "Record field shop visits with photos, discussion notes, and follow-up dates.",
                    icon = Icons.Outlined.PhotoCamera,
                    actionLabel = "Add Field Visit",
                    onAction = { showForm = true },
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { visit ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenDetail(visit) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (visit.photoBase64.isNotBlank()) {
                                    Base64PhotoView(
                                        base64 = visit.photoBase64,
                                        contentDescription = "Shop photo for ${visit.shopName}",
                                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = NavyPrimary)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(visit.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${visit.area} • ${visit.visitDate} • ${visit.visitTimeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("By ${visit.employeeName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    if (visit.purpose.isNotBlank()) {
                                        Text(visit.purpose, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                    }
                                    if (visit.followUpRequired) {
                                        Spacer(Modifier.height(4.dp))
                                        StatusBadge("Follow-up: ${visit.followUpDate.ifBlank { "Pending" }}", WarningContainer, WarningAmber)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        MarketingVisitFormDialog(
            initial = null,
            onDismiss = { showForm = false },
            onSave = {
                onSaveVisit(it)
                showForm = false
            }
        )
    }
}

@Composable
fun MarketingVisitDetailScreen(
    visit: MarketingVisit,
    isAdmin: Boolean,
    canEdit: Boolean,
    onBack: () -> Unit,
    onSaveVisit: (MarketingVisit) -> Unit,
    onDeleteVisit: (MarketingVisit) -> Unit
) {
    var showFullPhoto by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = visit.shopName,
                subtitle = "${visit.area} • ${visit.visitDate}",
                onBack = onBack,
                actions = {
                    if (isAdmin || canEdit) {
                        IconButton(onClick = { showEdit = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Visit", tint = GoldBright)
                        }
                    }
                    if (isAdmin) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Visit", tint = PureWhite)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (visit.photoBase64.isNotBlank()) {
                Base64PhotoView(
                    base64 = visit.photoBase64,
                    contentDescription = "Tap to view full photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showFullPhoto = true }
                )
                Text("Tap photo to view full screen", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Submitted by: ${visit.employeeName}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${visit.visitDate} at ${visit.visitTimeLabel}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (visit.contactPerson.isNotBlank()) {
                        Text("Contact Person: ${visit.contactPerson}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (visit.mobile.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${visit.mobile} (Consent Recorded)", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${visit.area}\n${visit.address}".trim(), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (visit.optionalLocation.isNotBlank()) {
                        StatusBadge("Location Note: ${visit.optionalLocation}", InfoContainer, InfoBlue)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Visit Purpose", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(visit.purpose.ifBlank { "-" }, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Result / Discussion Notes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(visit.discussionNotes.ifBlank { "-" }, style = MaterialTheme.typography.bodyMedium)
                    if (visit.followUpRequired) {
                        Spacer(Modifier.height(6.dp))
                        StatusBadge("Follow-up Date: ${visit.followUpDate.ifBlank { "To be scheduled" }}", WarningContainer, WarningAmber)
                    }
                }
            }
        }
    }

    if (showFullPhoto) {
        Dialog(
            onDismissRequest = { showFullPhoto = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Base64PhotoView(
                    base64 = visit.photoBase64,
                    contentDescription = "Full screen visit photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showFullPhoto = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Photo", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }

    if (showEdit) {
        MarketingVisitFormDialog(
            initial = visit,
            onDismiss = { showEdit = false },
            onSave = {
                onSaveVisit(it)
                showEdit = false
            }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Delete Marketing Visit?",
            message = "Delete visit record for ${visit.shopName}?",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteVisit(visit)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
fun MarketingVisitFormDialog(
    initial: MarketingVisit?,
    onDismiss: () -> Unit,
    onSave: (MarketingVisit) -> Unit
) {
    val context = LocalContext.current
    var shopName by remember { mutableStateOf(initial?.shopName ?: "") }
    var contactPerson by remember { mutableStateOf(initial?.contactPerson ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var mobileConsent by remember { mutableStateOf(initial?.mobileConsent ?: false) }
    var area by remember { mutableStateOf(initial?.area ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var purpose by remember { mutableStateOf(initial?.purpose ?: "") }
    var discussionNotes by remember { mutableStateOf(initial?.discussionNotes ?: "") }
    var followUpRequired by remember { mutableStateOf(initial?.followUpRequired ?: false) }
    var followUpDate by remember { mutableStateOf(initial?.followUpDate ?: "") }
    var optionalLocation by remember { mutableStateOf(initial?.optionalLocation ?: "") }
    var photoBase64 by remember { mutableStateOf(initial?.photoBase64 ?: "") }
    var photoStatus by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) {
            val encoded = ImageUtils.uriToCompressedBase64(context, uri)
            if (encoded != null) {
                photoBase64 = encoded
                photoStatus = "Camera photo attached."
            } else {
                photoStatus = "Could not compress photo. Please try again."
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = ImageUtils.createCameraOutputUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            photoStatus = "Camera permission denied. You can choose from gallery instead."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val encoded = ImageUtils.uriToCompressedBase64(context, uri)
            if (encoded != null) {
                photoBase64 = encoded
                photoStatus = "Gallery photo attached."
            } else {
                photoStatus = "Selected image is too large or invalid."
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Marketing Visit" else "Edit Marketing Visit") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop / Business Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("visit_shop_input"))
                OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("Owner / Contact Person") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile (Optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = mobileConsent, onCheckedChange = { mobileConsent = it })
                    Text("Contact person gave consent to save mobile", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Locality *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("visit_area_input"))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address / Landmark") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Visit Purpose") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = discussionNotes, onValueChange = { discussionNotes = it }, label = { Text("Result / Discussion Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Follow-up Required?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = followUpRequired, onCheckedChange = { followUpRequired = it })
                }
                if (followUpRequired) {
                    OutlinedTextField(value = followUpDate, onValueChange = { followUpDate = it }, label = { Text("Follow-up Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }

                OutlinedTextField(value = optionalLocation, onValueChange = { optionalLocation = it }, label = { Text("Location Note (Optional, No GPS forced)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Shop-front / Visit Photo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val uri = ImageUtils.createCameraOutputUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery")
                    }
                }
                if (photoStatus.isNotBlank()) {
                    Text(photoStatus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                if (photoBase64.isNotBlank()) {
                    Base64PhotoView(
                        base64 = photoBase64,
                        contentDescription = "Selected visit photo preview",
                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val today = initial?.visitDate?.ifBlank { DateAndFormat.todayKey() } ?: DateAndFormat.todayKey()
                    onSave(
                        (initial ?: MarketingVisit()).copy(
                            shopName = shopName,
                            contactPerson = contactPerson,
                            mobile = mobile,
                            mobileConsent = mobileConsent,
                            area = area,
                            address = address,
                            visitDate = today,
                            monthKey = today.take(7),
                            visitTimeLabel = initial?.visitTimeLabel?.ifBlank { DateAndFormat.currentTimeLabel() } ?: DateAndFormat.currentTimeLabel(),
                            purpose = purpose,
                            discussionNotes = discussionNotes,
                            followUpRequired = followUpRequired,
                            followUpDate = followUpDate,
                            photoBase64 = photoBase64,
                            optionalLocation = optionalLocation
                        )
                    )
                },
                enabled = shopName.isNotBlank() && area.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                modifier = Modifier.testTag("save_visit_button")
            ) { Text("Save Visit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

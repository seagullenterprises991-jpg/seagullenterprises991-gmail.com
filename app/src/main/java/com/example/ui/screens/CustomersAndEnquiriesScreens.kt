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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Agreement
import com.example.data.model.Customer
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.FinanceCategory
import com.example.data.model.Payment
import com.example.data.model.UserProfile
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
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

@Composable
fun CustomersScreen(
    isAdmin: Boolean,
    customers: List<Customer>,
    agreements: List<Agreement>,
    payments: List<Payment>,
    onSaveCustomer: (Customer) -> Unit,
    onDeleteCustomer: (Customer) -> Unit,
    onCreateAgreementForCustomer: (Customer) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FinanceCategory?>(null) }
    var showFormFor by remember { mutableStateOf<Customer?>(null) }
    var isFormVisible by remember { mutableStateOf(false) }
    var detailCustomer by remember { mutableStateOf<Customer?>(null) }
    var deleteCandidate by remember { mutableStateOf<Customer?>(null) }

    val filtered = remember(customers, search, selectedCategory) {
        val q = search.trim().lowercase()
        customers.filter { c ->
            val catOk = selectedCategory == null || c.categoryEnum == selectedCategory
            val qOk = q.isEmpty() ||
                c.fullName.lowercase().contains(q) ||
                c.mobile.lowercase().contains(q) ||
                c.vehicleNumber.lowercase().contains(q)
            catOk && qOk
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showFormFor = null
                    isFormVisible = true
                },
                containerColor = NavyPrimary,
                contentColor = GoldBright,
                modifier = Modifier.testTag("add_customer_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Customer")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("Customers • ग्राहक व्यवस्थापन", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                Text("${customers.size} records", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search name, mobile or vehicle no.") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().background(PureWhite, RoundedCornerShape(12.dp)).testTag("customer_search_input")
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${customers.size})") }
                    )
                }
                items(FinanceCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.displayName.replace(" Finance", "")) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStatePanel(
                    title = "No Customers Found",
                    description = "Tap + to add a new private finance customer.",
                    icon = Icons.Outlined.Groups,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { cust ->
                        val custAgreements = agreements.count { it.customerId == cust.id }
                        val custPaid = payments.filter { it.customerId == cust.id }.sumOf { it.amountReceived }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth().clickable { detailCustomer = cust }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(cust.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    StatusBadge(
                                        cust.categoryEnum.displayName.replace(" Finance", ""),
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(cust.mobile, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (cust.vehicleNumber.isNotBlank()) {
                                        Spacer(Modifier.width(12.dp))
                                        Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(cust.vehicleNumber, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "$custAgreements agreements • ${DateAndFormat.formatInr(custPaid)} paid",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Row {
                                        IconButton(onClick = {
                                            showFormFor = cust
                                            isFormVisible = true
                                        }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit customer", tint = NavyPrimary, modifier = Modifier.size(20.dp))
                                        }
                                        if (isAdmin) {
                                            IconButton(onClick = { deleteCandidate = cust }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete customer", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isFormVisible) {
        CustomerFormDialog(
            initial = showFormFor,
            onDismiss = { isFormVisible = false },
            onSave = {
                onSaveCustomer(it)
                isFormVisible = false
            }
        )
    }

    detailCustomer?.let { cust ->
        val custAgreements = agreements.filter { it.customerId == cust.id }
        val custPayments = payments.filter { it.customerId == cust.id }
        AlertDialog(
            onDismissRequest = { detailCustomer = null },
            title = { Text(cust.fullName, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Mobile: ${cust.mobile}", style = MaterialTheme.typography.bodyMedium)
                    Text("Category: ${cust.categoryEnum.displayName}", style = MaterialTheme.typography.bodySmall)
                    if (cust.address.isNotBlank()) Text("Address: ${cust.address}", style = MaterialTheme.typography.bodySmall)
                    if (cust.vehicleNumber.isNotBlank()) Text("Vehicle: ${cust.vehicleNumber} ${cust.vehicleDetails}", style = MaterialTheme.typography.bodySmall)
                    if (cust.notes.isNotBlank()) Text("Notes: ${cust.notes}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Agreements (${custAgreements.size})", style = MaterialTheme.typography.labelLarge)
                    }
                    custAgreements.forEach { a ->
                        Text("• ${a.draftTitle} (${a.agreementDate})", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Payments (${custPayments.size})", style = MaterialTheme.typography.labelLarge)
                    }
                    custPayments.forEach { p ->
                        Text("• ${DateAndFormat.formatInr(p.amountReceived)} (${p.modeEnum.displayName}, ${p.paymentDate})", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    detailCustomer = null
                    onCreateAgreementForCustomer(cust)
                }, colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)) {
                    Text("New Agreement")
                }
            },
            dismissButton = {
                TextButton(onClick = { detailCustomer = null }) { Text("Close") }
            }
        )
    }

    deleteCandidate?.let { cust ->
        ConfirmDeleteDialog(
            title = "Delete Customer?",
            message = "Are you sure you want to permanently remove ${cust.fullName}?",
            onConfirm = {
                onDeleteCustomer(cust)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerFormDialog(
    initial: Customer?,
    onDismiss: () -> Unit,
    onSave: (Customer) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var vehicleNumber by remember { mutableStateOf(initial?.vehicleNumber ?: "") }
    var vehicleDetails by remember { mutableStateOf(initial?.vehicleDetails ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: FinanceCategory.VEHICLE_MORTGAGE) }
    var menuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Customer • नवीन ग्राहक" else "Edit Customer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("customer_name_input"))
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("customer_mobile_input"))
                ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = it }) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Finance Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuOpen) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        FinanceCategory.entries.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.displayName}\n${c.marathiLabel}") },
                                onClick = { category = c; menuOpen = false }
                            )
                        }
                    }
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vehicleNumber, onValueChange = { vehicleNumber = it.uppercase() }, label = { Text("Vehicle Number (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vehicleDetails, onValueChange = { vehicleDetails = it }, label = { Text("Vehicle Details (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Customer Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: Customer()).copy(
                            fullName = fullName,
                            mobile = mobile,
                            address = address,
                            vehicleNumber = vehicleNumber,
                            vehicleDetails = vehicleDetails,
                            financeCategory = category.name,
                            notes = notes
                        )
                    )
                },
                enabled = fullName.isNotBlank() && mobile.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                modifier = Modifier.testTag("save_customer_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EnquiriesScreen(
    isAdmin: Boolean,
    enquiries: List<Enquiry>,
    staffUsers: List<UserProfile>,
    onBack: () -> Unit,
    onSaveEnquiry: (Enquiry) -> Unit,
    onDeleteEnquiry: (Enquiry) -> Unit
) {
    var statusFilter by remember { mutableStateOf<EnquiryStatus?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Enquiry?>(null) }
    var deleteCandidate by remember { mutableStateOf<Enquiry?>(null) }

    val filtered = enquiries.filter { statusFilter == null || it.statusEnum == statusFilter }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "Customer Enquiries",
                subtitle = "नवीन चौकशी व फॉलो-अप",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = NavyPrimary,
                contentColor = GoldBright,
                modifier = Modifier.testTag("add_enquiry_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New Enquiry")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("All (${enquiries.size})") }
                    )
                }
                items(EnquiryStatus.entries) { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = if (statusFilter == st) null else st },
                        label = { Text("${st.displayName} (${enquiries.count { it.statusEnum == st }})") }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStatePanel(
                    title = "No Enquiries Yet",
                    description = "Track new leads and follow-ups by tapping +.",
                    icon = Icons.Outlined.Assignment,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { enq ->
                        val (bg, fg) = when (enq.statusEnum) {
                            EnquiryStatus.NEW -> InfoContainer to InfoBlue
                            EnquiryStatus.FOLLOW_UP -> WarningContainer to WarningAmber
                            EnquiryStatus.CONVERTED -> SuccessContainer to SuccessGreen
                            EnquiryStatus.NOT_INTERESTED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
                        }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(enq.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    StatusBadge(enq.statusEnum.displayName, bg, fg)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${enq.mobile} • ${enq.serviceEnum.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Enquiry: ${enq.enquiryDate}" + if (enq.followUpDate.isNotBlank()) " • Follow-up: ${enq.followUpDate}" else "", style = MaterialTheme.typography.labelSmall)
                                if (enq.assignedToName.isNotBlank()) {
                                    Text("Assigned to: ${enq.assignedToName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                if (enq.notes.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(enq.notes, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { editing = enq; showForm = true }) {
                                        Text("Update Status")
                                    }
                                    if (isAdmin) {
                                        IconButton(onClick = { deleteCandidate = enq }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete enquiry", tint = MaterialTheme.colorScheme.error)
                                        }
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
        EnquiryFormDialog(
            initial = editing,
            staffUsers = staffUsers,
            isAdmin = isAdmin,
            onDismiss = { showForm = false },
            onSave = { onSaveEnquiry(it); showForm = false }
        )
    }

    deleteCandidate?.let { enq ->
        ConfirmDeleteDialog(
            title = "Delete Enquiry?",
            message = "Remove enquiry for ${enq.customerName}?",
            onConfirm = { onDeleteEnquiry(enq); deleteCandidate = null },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnquiryFormDialog(
    initial: Enquiry?,
    staffUsers: List<UserProfile>,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSave: (Enquiry) -> Unit
) {
    var name by remember { mutableStateOf(initial?.customerName ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var service by remember { mutableStateOf(initial?.serviceEnum ?: FinanceCategory.PRIVATE_FINANCE) }
    var followUpDate by remember { mutableStateOf(initial?.followUpDate ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var status by remember { mutableStateOf(initial?.statusEnum ?: EnquiryStatus.NEW) }
    var selectedAssignee by remember {
        mutableStateOf(staffUsers.firstOrNull { it.userId == initial?.assignedToUid })
    }
    var serviceMenu by remember { mutableStateOf(false) }
    var statusMenu by remember { mutableStateOf(false) }
    var staffMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Enquiry • नवीन चौकशी" else "Update Enquiry") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, enabled = initial == null, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, enabled = initial == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (initial == null) {
                    ExposedDropdownMenuBox(expanded = serviceMenu, onExpandedChange = { serviceMenu = it }) {
                        OutlinedTextField(
                            value = service.displayName, onValueChange = {}, readOnly = true,
                            label = { Text("Service Required") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(serviceMenu) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = serviceMenu, onDismissRequest = { serviceMenu = false }) {
                            FinanceCategory.entries.forEach { c ->
                                DropdownMenuItem(text = { Text(c.displayName) }, onClick = { service = c; serviceMenu = false })
                            }
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = statusMenu, onExpandedChange = { statusMenu = it }) {
                    OutlinedTextField(
                        value = status.displayName, onValueChange = {}, readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusMenu) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                        EnquiryStatus.entries.forEach { s ->
                            DropdownMenuItem(text = { Text("${s.displayName} (${s.marathiLabel})") }, onClick = { status = s; statusMenu = false })
                        }
                    }
                }
                OutlinedTextField(value = followUpDate, onValueChange = { followUpDate = it }, label = { Text("Follow-up Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (isAdmin && staffUsers.isNotEmpty() && initial == null) {
                    ExposedDropdownMenuBox(expanded = staffMenu, onExpandedChange = { staffMenu = it }) {
                        OutlinedTextField(
                            value = selectedAssignee?.fullName ?: "Assign to self",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Assign to Employee") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(staffMenu) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = staffMenu, onDismissRequest = { staffMenu = false }) {
                            staffUsers.filter { it.active }.forEach { u ->
                                DropdownMenuItem(text = { Text("${u.fullName} (${u.staffRole.displayName})") }, onClick = { selectedAssignee = u; staffMenu = false })
                            }
                        }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: Enquiry()).copy(
                            customerName = name,
                            mobile = mobile,
                            serviceRequired = service.name,
                            enquiryDate = initial?.enquiryDate?.ifBlank { DateAndFormat.todayKey() } ?: DateAndFormat.todayKey(),
                            followUpDate = followUpDate,
                            status = status.name,
                            notes = notes,
                            assignedToUid = selectedAssignee?.userId ?: initial?.assignedToUid ?: "",
                            assignedToName = selectedAssignee?.fullName ?: initial?.assignedToName ?: ""
                        )
                    )
                },
                enabled = name.isNotBlank() && mobile.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

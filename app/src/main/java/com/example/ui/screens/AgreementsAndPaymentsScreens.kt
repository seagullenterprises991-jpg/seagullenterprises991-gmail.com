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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Agreement
import com.example.data.model.CompanyConfig
import com.example.data.model.Customer
import com.example.data.model.FinanceCategory
import com.example.data.model.Payment
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentVerificationStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.DateAndFormat
import com.example.util.ExportUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgreementDraftScreen(
    isAdmin: Boolean,
    canGenerate: Boolean,
    companyConfig: CompanyConfig?,
    customers: List<Customer>,
    agreements: List<Agreement>,
    preselectedCustomer: Customer? = null,
    onBack: () -> Unit,
    onSaveMasterDraft: (String, String) -> Unit,
    onPreviewAgreement: (Agreement) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(if (preselectedCustomer != null) 0 else if (isAdmin) 1 else 0) }
    var draftTitle by remember(companyConfig?.agreementDraftTitle) {
        mutableStateOf(companyConfig?.agreementDraftTitle ?: "Private Finance Agreement")
    }
    var draftBody by remember(companyConfig?.agreementDraftBody) {
        mutableStateOf(companyConfig?.agreementDraftBody ?: "")
    }

    var selectedCustomer by remember(preselectedCustomer) { mutableStateOf(preselectedCustomer) }
    var custName by remember(preselectedCustomer) { mutableStateOf(preselectedCustomer?.fullName ?: "") }
    var custMobile by remember(preselectedCustomer) { mutableStateOf(preselectedCustomer?.mobile ?: "") }
    var custVehicle by remember(preselectedCustomer) { mutableStateOf(preselectedCustomer?.vehicleNumber ?: "") }
    var category by remember(preselectedCustomer) { mutableStateOf(preselectedCustomer?.categoryEnum ?: FinanceCategory.VEHICLE_MORTGAGE) }
    var agreementDate by remember { mutableStateOf(DateAndFormat.todayKey()) }
    var customerMenuOpen by remember { mutableStateOf(false) }
    var categoryMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "Agreement Draft",
                subtitle = "करार मसुदा व तयार करणे",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tabIndex, containerColor = PureWhite) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Generate") })
                if (isAdmin) {
                    Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Master Draft") })
                }
                Tab(selected = tabIndex == (if (isAdmin) 2 else 1), onClick = { tabIndex = if (isAdmin) 2 else 1 }, text = { Text("Saved (${agreements.size})") })
            }

            when {
                tabIndex == 0 -> {
                    if (!isAdmin && !canGenerate) {
                        EmptyStatePanel(
                            title = "Admin Permission Required",
                            description = "Only authorized admins or permitted employees can generate customer agreements.",
                            icon = Icons.Outlined.Description,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Only these placeholders are auto-replaced. All remaining legal text stays 100% unchanged:\n{CUSTOMER_NAME}  {MOBILE}  {AGREEMENT_DATE}  {VEHICLE_NUMBER}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            if (customers.isNotEmpty()) {
                                ExposedDropdownMenuBox(expanded = customerMenuOpen, onExpandedChange = { customerMenuOpen = it }) {
                                    OutlinedTextField(
                                        value = selectedCustomer?.fullName ?: "Select saved customer (optional)",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Pick Existing Customer") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(customerMenuOpen) },
                                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(expanded = customerMenuOpen, onDismissRequest = { customerMenuOpen = false }) {
                                        customers.forEach { c ->
                                            DropdownMenuItem(
                                                text = { Text("${c.fullName} (${c.mobile})") },
                                                onClick = {
                                                    selectedCustomer = c
                                                    custName = c.fullName
                                                    custMobile = c.mobile
                                                    custVehicle = c.vehicleNumber
                                                    category = c.categoryEnum
                                                    customerMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(value = custName, onValueChange = { custName = it }, label = { Text("Customer Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("agreement_customer_name"))
                            OutlinedTextField(value = custMobile, onValueChange = { custMobile = it }, label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("agreement_mobile"))
                            OutlinedTextField(value = custVehicle, onValueChange = { custVehicle = it.uppercase() }, label = { Text("Vehicle Number (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = agreementDate, onValueChange = { agreementDate = it }, label = { Text("Agreement Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            ExposedDropdownMenuBox(expanded = categoryMenuOpen, onExpandedChange = { categoryMenuOpen = it }) {
                                OutlinedTextField(
                                    value = category.displayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Finance Category") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryMenuOpen) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = categoryMenuOpen, onDismissRequest = { categoryMenuOpen = false }) {
                                    FinanceCategory.entries.forEach { c ->
                                        DropdownMenuItem(text = { Text(c.displayName) }, onClick = { category = c; categoryMenuOpen = false })
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val rendered = DateAndFormat.applyAgreementPlaceholders(
                                        template = draftBody.ifBlank { "No master draft saved yet. Please ask Admin to paste the agreement text in Master Draft." },
                                        customerName = custName,
                                        mobile = custMobile,
                                        agreementDate = agreementDate,
                                        vehicleNumber = custVehicle
                                    )
                                    onPreviewAgreement(
                                        Agreement(
                                            customerId = selectedCustomer?.id ?: "",
                                            customerName = custName,
                                            mobile = custMobile,
                                            vehicleNumber = custVehicle,
                                            financeCategory = category.name,
                                            agreementDate = agreementDate,
                                            draftTitle = draftTitle.ifBlank { "Private Finance Agreement" },
                                            generatedContent = rendered
                                        )
                                    )
                                },
                                enabled = custName.isNotBlank() && custMobile.trim().length >= 5,
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("preview_agreement_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                            ) {
                                Icon(Icons.Filled.Preview, contentDescription = null, tint = GoldBright)
                                Spacer(Modifier.width(8.dp))
                                Text("Preview Agreement", color = PureWhite)
                            }
                        }
                    }
                }

                isAdmin && tabIndex == 1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Create / Edit Master Draft", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Paste or type your exact company agreement draft here. Use {CUSTOMER_NAME}, {MOBILE}, {AGREEMENT_DATE}, and {VEHICLE_NUMBER} wherever values should auto-fill.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it },
                            label = { Text("Draft Title") },
                            modifier = Modifier.fillMaxWidth().testTag("master_draft_title")
                        )
                        OutlinedTextField(
                            value = draftBody,
                            onValueChange = { draftBody = it },
                            label = { Text("Exact Agreement Draft Text") },
                            minLines = 12,
                            modifier = Modifier.fillMaxWidth().testTag("master_draft_body")
                        )
                        Button(
                            onClick = { onSaveMasterDraft(draftTitle, draftBody) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_master_draft_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Master Draft", color = PureWhite)
                        }
                    }
                }

                else -> {
                    if (agreements.isEmpty()) {
                        EmptyStatePanel(
                            title = "No Agreements Saved",
                            description = "Generate and save an agreement from the Generate tab.",
                            icon = Icons.Outlined.Description,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(agreements, key = { it.id }) { agr ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth().clickable { onPreviewAgreement(agr) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = NavyPrimary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(agr.customerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("${agr.draftTitle} • ${agr.agreementDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${agr.mobile} • ${agr.categoryEnum.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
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

@Composable
fun AgreementPreviewScreen(
    agreement: Agreement,
    onBack: () -> Unit,
    onSaveToCustomer: (Agreement) -> Unit
) {
    val context = LocalContext.current
    var savedOnce by remember(agreement.id) { mutableStateOf(agreement.id.isNotBlank()) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "Agreement Preview",
                subtitle = agreement.customerName,
                onBack = onBack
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
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("SEAGULL ENTERPRISES PRIVATE FINANCE", style = MaterialTheme.typography.titleSmall, color = NavyPrimary, fontWeight = FontWeight.Bold)
                    Text("SANTOSH . S. HARCHANDE • 9867365562", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(10.dp))
                    Text(agreement.draftTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Customer: ${agreement.customerName}  |  Mobile: ${agreement.mobile}\nDate: ${agreement.agreementDate}  |  Vehicle: ${agreement.vehicleNumber.ifBlank { "N/A" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = agreement.generatedContent,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (!savedOnce) {
                Button(
                    onClick = {
                        savedOnce = true
                        onSaveToCustomer(agreement)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_agreement_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Under Customer Profile", color = PureWhite)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val file = ExportUtils.generateAgreementPdf(context, agreement)
                        ExportUtils.shareFile(context, file, "application/pdf", "Share Agreement PDF")
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
                OutlinedButton(
                    onClick = {
                        val file = ExportUtils.generateAgreementPdf(context, agreement)
                        ExportUtils.printPdfFile(context, file, "Seagull_${agreement.customerName}")
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print")
                }
            }
        }
    }
}

@Composable
fun PaymentsAndReceiptsScreen(
    isAdmin: Boolean,
    payments: List<Payment>,
    customers: List<Customer>,
    onBack: () -> Unit,
    onRecordPayment: (Payment) -> Unit,
    onVerifyPayment: (Payment) -> Unit
) {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }
    val totalAmount = payments.sumOf { it.amountReceived }
    val verifiedAmount = payments.filter { it.statusEnum == PaymentVerificationStatus.VERIFIED }.sumOf { it.amountReceived }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "Payments & Receipts",
                subtitle = "पेमेंट नोंदी व पावत्या (No Auto EMI)",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true },
                containerColor = NavyPrimary,
                contentColor = GoldBright,
                modifier = Modifier.testTag("add_payment_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Record Payment")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Recorded", style = MaterialTheme.typography.labelSmall)
                        Text(DateAndFormat.formatInr(totalAmount), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Verified", style = MaterialTheme.typography.labelSmall)
                        Text(DateAndFormat.formatInr(verifiedAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }

            if (payments.isEmpty()) {
                EmptyStatePanel(
                    title = "No Payments Recorded",
                    description = "Record received payments and generate official PDF receipts.",
                    icon = Icons.Outlined.Payments,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(payments, key = { it.id }) { pay ->
                        val verified = pay.statusEnum == PaymentVerificationStatus.VERIFIED
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pay.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(DateAndFormat.formatInr(pay.amountReceived), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                }
                                Text("${pay.mobile} • ${pay.paymentDate} • ${pay.modeEnum.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (pay.referenceNumber.isNotBlank()) {
                                    Text("Ref: ${pay.referenceNumber}", style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        text = if (verified) "VERIFIED" else "PENDING",
                                        backgroundColor = if (verified) SuccessContainer else WarningContainer,
                                        contentColor = if (verified) SuccessGreen else WarningAmber
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (isAdmin && !verified) {
                                            OutlinedButton(onClick = { onVerifyPayment(pay) }) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Verify")
                                            }
                                        }
                                        OutlinedButton(onClick = {
                                            val pdf = ExportUtils.generatePaymentReceiptPdf(context, pay)
                                            ExportUtils.shareFile(context, pdf, "application/pdf", "Share Payment Receipt PDF")
                                        }) {
                                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Receipt")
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
        PaymentFormDialog(
            customers = customers,
            onDismiss = { showForm = false },
            onSave = {
                onRecordPayment(it)
                showForm = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentFormDialog(
    customers: List<Customer>,
    onDismiss: () -> Unit,
    onSave: (Payment) -> Unit
) {
    var selectedCust by remember { mutableStateOf<Customer?>(null) }
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateAndFormat.todayKey()) }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var refNo by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var custMenu by remember { mutableStateOf(false) }
    var modeMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment • पेमेंट नोंद") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (customers.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = custMenu, onExpandedChange = { custMenu = it }) {
                        OutlinedTextField(
                            value = selectedCust?.fullName ?: "Select customer (optional)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Customer") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(custMenu) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = custMenu, onDismissRequest = { custMenu = false }) {
                            customers.forEach { c ->
                                DropdownMenuItem(text = { Text("${c.fullName} (${c.mobile})") }, onClick = {
                                    selectedCust = c; name = c.fullName; mobile = c.mobile; custMenu = false
                                })
                            }
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Amount Received (₹) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Payment Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(expanded = modeMenu, onExpandedChange = { modeMenu = it }) {
                    OutlinedTextField(
                        value = "${mode.displayName} (${mode.marathiLabel})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Payment Mode") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(modeMenu) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = modeMenu, onDismissRequest = { modeMenu = false }) {
                        PaymentMode.entries.forEach { m ->
                            DropdownMenuItem(text = { Text("${m.displayName} (${m.marathiLabel})") }, onClick = { mode = m; modeMenu = false })
                        }
                    }
                }
                OutlinedTextField(value = refNo, onValueChange = { refNo = it }, label = { Text("Reference No. / UTR") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            val amtVal = amount.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onSave(
                        Payment(
                            customerId = selectedCust?.id ?: "",
                            customerName = name,
                            mobile = mobile,
                            amountReceived = amtVal,
                            paymentDate = date,
                            paymentMode = mode.name,
                            referenceNumber = refNo,
                            notes = notes
                        )
                    )
                },
                enabled = name.isNotBlank() && mobile.trim().length >= 5 && amtVal > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) { Text("Save Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

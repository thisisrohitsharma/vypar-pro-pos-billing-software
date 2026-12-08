package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.IndianStates
import com.example.data.model.InvoiceTemplateStyle
import com.example.data.model.ShopSettings
import com.example.ui.components.UpiQrCodeView
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.VyaparRedSoftBg
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: ShopSettings,
    onSaveSettings: (ShopSettings) -> Unit,
    onTestWhatsAppApi: () -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(settings) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var stateDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(settings) {
        draft = settings
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) draft = draft.copy(logoUri = uri.toString())
    }

    // 4 Clean Settings Tabs matching the VyaparPro spec
    val tabs = listOf("Shop & GSTIN", "Bill & Print", "UPI & Bank", "WhatsApp API")
    val accentChoices = listOf("#ED1C24", "#1E293B", "#2563EB", "#059669", "#7C3AED", "#D97706")

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = VyaparBrandRed,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = VyaparBrandRed,
                        height = 3.dp
                    )
                }
            }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    selectedContentColor = VyaparBrandRed,
                    unselectedContentColor = TextMutedSlate,
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }
        HorizontalDivider(color = HairlineBorder)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> { // Tab 1: Shop Profile & GSTIN
                    item {
                        SettingsCard(title = "Shop Profile & GSTIN") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(60.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = VyaparDeepNavy
                                ) {
                                    if (draft.logoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = draft.logoUri,
                                            contentDescription = "Shop Logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload Shop Logo")
                                }
                            }

                            OutlinedTextField(value = draft.shopName, onValueChange = { draft = draft.copy(shopName = it) }, label = { Text("Shop / Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = draft.tagline, onValueChange = { draft = draft.copy(tagline = it) }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.phone, onValueChange = { draft = draft.copy(phone = it) }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = draft.email, onValueChange = { draft = draft.copy(email = it) }, label = { Text("Email") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = draft.address, onValueChange = { draft = draft.copy(address = it) }, label = { Text("Complete Address") }, modifier = Modifier.fillMaxWidth())

                            Box {
                                OutlinedButton(onClick = { stateDropdown = true }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text("Shop State (CGST/SGST vs IGST): ${draft.state}")
                                }
                                DropdownMenu(expanded = stateDropdown, onDismissRequest = { stateDropdown = false }) {
                                    IndianStates.all.forEach { st ->
                                        DropdownMenuItem(text = { Text(st) }, onClick = { draft = draft.copy(state = st); stateDropdown = false })
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.gstin, onValueChange = { draft = draft.copy(gstin = it.uppercase()) }, label = { Text("GSTIN Number") }, singleLine = true, modifier = Modifier.weight(1.2f))
                                OutlinedTextField(value = draft.pan, onValueChange = { draft = draft.copy(pan = it.uppercase()) }, label = { Text("PAN") }, singleLine = true, modifier = Modifier.weight(0.8f))
                            }
                            OutlinedTextField(value = draft.licenseNo, onValueChange = { draft = draft.copy(licenseNo = it) }, label = { Text("FSSAI / License No.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                1 -> { // Tab 2: Bill Design, Print Format & Numbering
                    item {
                        SettingsCard(title = "Default Print Format & Design") {
                            Text("Choose Default Bill Print Style", style = MaterialTheme.typography.labelMedium, color = TextMutedSlate)
                            InvoiceTemplateStyle.entries.forEach { style ->
                                val selected = draft.templateStyle == style
                                Surface(
                                    onClick = { draft = draft.copy(templateStyle = style) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) VyaparRedSoftBg else SubtleSurface,
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) VyaparBrandRed else HairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(style.label, style = MaterialTheme.typography.titleSmall, color = if (selected) VyaparBrandRed else VyaparDeepNavy)
                                            Text(style.subtitle, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                                        }
                                        if (selected) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = VyaparBrandRed)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = HairlineBorder)
                            Text("Invoice Accent Color", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                accentChoices.forEach { hex ->
                                    val c = Color(android.graphics.Color.parseColor(hex))
                                    val isSel = draft.invoiceAccentHex.equals(hex, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .border(if (isSel) 3.dp else 1.dp, if (isSel) VyaparDeepNavy else HairlineBorder, CircleShape)
                                            .clickable { draft = draft.copy(invoiceAccentHex = hex) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSel) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            ToggleRow("Show Dynamic UPI QR Code on Bill", draft.showUpiQrOnBill) { draft = draft.copy(showUpiQrOnBill = it) }
                            ToggleRow("Show Previous Udhaar Balance on Bill", draft.showPrevUdhaarOnBill) { draft = draft.copy(showPrevUdhaarOnBill = it) }
                            ToggleRow("Show GST CGST/SGST/IGST Split", draft.showGstSplitOnBill) { draft = draft.copy(showGstSplitOnBill = it) }
                            ToggleRow("Show Product Thumbnails on Invoice", draft.showThumbnailsOnBill) { draft = draft.copy(showThumbnailsOnBill = it) }
                        }
                    }

                    item {
                        SettingsCard(title = "Invoice Numbering & Footer Terms") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.invoicePrefix, onValueChange = { draft = draft.copy(invoicePrefix = it) }, label = { Text("Invoice Prefix") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(
                                    value = draft.nextInvoiceNumber.toString(),
                                    onValueChange = { draft = draft.copy(nextInvoiceNumber = it.toIntOrNull() ?: draft.nextInvoiceNumber) },
                                    label = { Text("Next Invoice #") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.quotationPrefix, onValueChange = { draft = draft.copy(quotationPrefix = it) }, label = { Text("Quotation Prefix") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(
                                    value = draft.nextQuotationNumber.toString(),
                                    onValueChange = { draft = draft.copy(nextQuotationNumber = it.toIntOrNull() ?: draft.nextQuotationNumber) },
                                    label = { Text("Next Quote #") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text("Default Udhaar Due Days", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(7, 15, 30).forEach { d ->
                                    FilterChip(
                                        selected = draft.defaultDueDays == d,
                                        onClick = { draft = draft.copy(defaultDueDays = d) },
                                        label = { Text("$d Days") }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = draft.footerTerms,
                                onValueChange = { draft = draft.copy(footerTerms = it) },
                                label = { Text("Invoice Terms & Conditions") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = draft.signatoryName,
                                onValueChange = { draft = draft.copy(signatoryName = it) },
                                label = { Text("Authorized Signatory Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                2 -> { // Tab 3: Payment & UPI Auto-Fetch
                    item {
                        SettingsCard(title = "UPI Auto-Fetch & Bank Details") {
                            OutlinedTextField(value = draft.upiId, onValueChange = { draft = draft.copy(upiId = it) }, label = { Text("Primary Merchant UPI ID (e.g. guptakirana@upi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = draft.upiPayeeName, onValueChange = { draft = draft.copy(upiPayeeName = it) }, label = { Text("Merchant Payee Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = draft.bankName, onValueChange = { draft = draft.copy(bankName = it) }, label = { Text("Bank Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.bankAccountNo, onValueChange = { draft = draft.copy(bankAccountNo = it) }, label = { Text("Account Number") }, singleLine = true, modifier = Modifier.weight(1.2f))
                                OutlinedTextField(value = draft.bankIfsc, onValueChange = { draft = draft.copy(bankIfsc = it.uppercase()) }, label = { Text("IFSC") }, singleLine = true, modifier = Modifier.weight(0.8f))
                            }
                            HorizontalDivider(color = HairlineBorder)
                            Text("Gateway Auto-Fetch Polling", style = MaterialTheme.typography.labelMedium, color = ActionBlue)
                            OutlinedTextField(value = draft.gatewayMerchantId, onValueChange = { draft = draft.copy(gatewayMerchantId = it) }, label = { Text("Razorpay / PhonePe Merchant ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = draft.webhookSecret,
                                onValueChange = { draft = draft.copy(webhookSecret = it) },
                                label = { Text("Webhook Secret") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Test Live UPI QR Preview (₹499.00)", style = MaterialTheme.typography.labelMedium)
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                UpiQrCodeView(
                                    upiId = draft.upiId,
                                    payeeName = draft.upiPayeeName.ifBlank { draft.shopName },
                                    amount = 499.0,
                                    note = "Test QR",
                                    size = 152.dp
                                )
                            }
                        }
                    }
                }

                3 -> { // Tab 4: WhatsApp Cloud API + Reset Demo Data
                    item {
                        SettingsCard(title = "Direct WhatsApp Cloud API (v21.0)") {
                            Text(
                                text = "Leave credentials blank to use instant wa.me direct WhatsApp share, or enter Meta Cloud API credentials for automated dispatch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate
                            )
                            OutlinedTextField(value = draft.waPhoneNumberId, onValueChange = { draft = draft.copy(waPhoneNumberId = it) }, label = { Text("Meta Phone Number ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = draft.waWabaId, onValueChange = { draft = draft.copy(waWabaId = it) }, label = { Text("WhatsApp Business Account (WABA) ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = draft.waAccessToken,
                                onValueChange = { draft = draft.copy(waAccessToken = it) },
                                label = { Text("Permanent Access Token") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(value = draft.waTemplateName, onValueChange = { draft = draft.copy(waTemplateName = it) }, label = { Text("Template Name (e.g. invoice_pdf_alert)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                            Button(
                                onClick = {
                                    onSaveSettings(draft)
                                    onTestWhatsAppApi()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_whatsapp_api_button")
                            ) {
                                Icon(Icons.Filled.WifiTethering, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Test WhatsApp API Connection")
                            }

                            HorizontalDivider(color = HairlineBorder)
                            ToggleRow("Auto-send Bill on WhatsApp when saved", draft.autoSendBillWhatsApp) { draft = draft.copy(autoSendBillWhatsApp = it) }
                            ToggleRow("Auto-send Payment Receipt on Jama", draft.autoSendJamaReceipt) { draft = draft.copy(autoSendJamaReceipt = it) }
                            ToggleRow("Send Low-Stock Alert to Owner WhatsApp", draft.lowStockOwnerAlert) { draft = draft.copy(lowStockOwnerAlert = it) }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, AlertCrimsonRed.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Kirana Demo Data & Local Storage", style = MaterialTheme.typography.titleSmall, color = AlertCrimsonRed)
                                Text(
                                    text = "All shop settings, Kirana inventory, Udhaar parties, GST invoices, payments, and expenses are stored offline in your phone database.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedSlate
                                )
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimsonRed),
                                    border = BorderStroke(1.dp, AlertCrimsonRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reset_demo_data_button")
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset Kirana Demo Data")
                                }
                            }
                        }
                    }
                }
            }

            // Save Settings CTA
            item {
                Button(
                    onClick = { onSaveSettings(draft) },
                    colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_settings_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Settings")
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Kirana Demo Data?") },
            text = { Text("This will restore Gupta General & Kirana Store with 8 realistic Kirana products (including 2 low-stock alerts), 5 Indian parties (including Rajesh Traders ₹4,500 due), and 4 sample bills.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetDemoData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed)
                ) { Text("Reset Now") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = VyaparDeepNavy)
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

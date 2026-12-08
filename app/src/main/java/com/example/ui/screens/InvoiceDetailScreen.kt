package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.Invoice
import com.example.data.model.InvoiceTemplateStyle
import com.example.data.model.NumberToWordsInr
import com.example.data.model.ShopSettings
import com.example.data.model.TaxEngine
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.UpiQrCodeView
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.AppCanvasGray
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StrongHairline
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.WhatsAppGreen

@Composable
fun InvoiceDetailScreen(
    invoice: Invoice,
    settings: ShopSettings,
    onBack: () -> Unit,
    onPrint: (InvoiceTemplateStyle) -> Unit,
    onSendWhatsApp: () -> Unit,
    onEditInPos: () -> Unit,
    onDeleteInvoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedFormat by remember(settings.templateStyle) {
        mutableStateOf(
            if (settings.templateStyle == InvoiceTemplateStyle.A4_CLASSIC) {
                InvoiceTemplateStyle.A4_CLASSIC
            } else {
                InvoiceTemplateStyle.THERMAL_80MM
            }
        )
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val taxSummary = remember(invoice, settings.state) {
        TaxEngine.calculateInvoice(
            items = invoice.items,
            invoiceType = invoice.type,
            shopState = settings.state,
            customerState = invoice.partyState
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppCanvasGray)
    ) {
        // Dedicated Page Header Bar
        Surface(
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("invoice_detail_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(invoice.invoiceNumber, style = MaterialTheme.typography.titleMedium, color = VyaparDeepNavy)
                            Text(invoice.partyName, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PaymentStatusBadge(status = invoice.paymentStatus)
                        IconButton(onClick = onEditInPos, modifier = Modifier.testTag("invoice_detail_edit")) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit in POS", tint = ActionBlue)
                        }
                        IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("invoice_detail_delete")) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete invoice", tint = AlertCrimsonRed)
                        }
                    }
                }

                // Dual Print Format Toggle Switch (POS Thermal Machine vs Professional A4 GST)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFormat == InvoiceTemplateStyle.THERMAL_80MM,
                        onClick = { selectedFormat = InvoiceTemplateStyle.THERMAL_80MM },
                        leadingIcon = { Icon(Icons.Filled.Receipt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("POS Thermal (80mm)", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyaparDeepNavy,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_format_thermal")
                    )
                    FilterChip(
                        selected = selectedFormat == InvoiceTemplateStyle.A4_CLASSIC,
                        onClick = { selectedFormat = InvoiceTemplateStyle.A4_CLASSIC },
                        leadingIcon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("A4 GST Invoice", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyaparBrandRed,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_format_a4")
                    )
                }
            }
        }

        // Scrollable Authentic Print Paper Preview
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectedFormat == InvoiceTemplateStyle.THERMAL_80MM) {
                AuthenticThermalReceiptPaper(
                    invoice = invoice,
                    settings = settings,
                    isInterState = taxSummary.isInterState
                )
            } else {
                AuthenticA4GstInvoiceSheet(
                    invoice = invoice,
                    settings = settings,
                    taxSummary = taxSummary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bottom Sticky Print & WhatsApp Action Bar
        Surface(
            color = Color.White,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onPrint(selectedFormat) },
                    colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("print_selected_invoice_button")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedFormat == InvoiceTemplateStyle.THERMAL_80MM) "Print Thermal" else "Print A4 PDF")
                }

                Button(
                    onClick = onSendWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_invoice_whatsapp_button")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp Bill")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Invoice ${invoice.invoiceNumber}?") },
            text = { Text("This permanently removes the bill from history. Are you sure?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteInvoice()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimsonRed)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AuthenticThermalReceiptPaper(
    invoice: Invoice,
    settings: ShopSettings,
    isInterState: Boolean
) {
    val mono = MaterialTheme.typography.bodySmall.copy(
        fontFamily = MonoFontFamily,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        color = Color.Black
    )
    val monoBold = mono.copy(fontWeight = FontWeight.Bold)

    Surface(
        modifier = Modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth()
            .testTag("thermal_receipt_paper"),
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        border = BorderStroke(1.dp, StrongHairline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = settings.shopName.uppercase(),
                style = monoBold.copy(fontSize = 14.sp),
                textAlign = TextAlign.Center
            )
            Text(text = settings.address, style = mono, textAlign = TextAlign.Center)
            Text(text = "Ph: ${settings.phone} | GSTIN: ${settings.gstin}", style = mono, textAlign = TextAlign.Center)

            Text("--------------------------------------", style = mono)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bill: ${invoice.invoiceNumber}", style = monoBold)
                Text(Formatters.dateTimeShort(invoice.dateMillis), style = mono)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cust: ${invoice.partyName.take(22)}", style = mono)
                Text(invoice.paymentStatus.badge, style = monoBold)
            }

            Text("--------------------------------------", style = mono)

            // Aligned Column Header: ITEM | QTY | RATE | AMT
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("ITEM", style = monoBold, modifier = Modifier.weight(1.9f))
                Text("QTY", style = monoBold, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                Text("RATE", style = monoBold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                Text("AMT", style = monoBold, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
            }
            Text("--------------------------------------", style = mono)

            invoice.items.forEach { item ->
                val line = TaxEngine.calculateLine(item, invoice.type, isInterState)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(item.name.take(18), style = mono, modifier = Modifier.weight(1.9f))
                    Text(Formatters.qty(item.quantity), style = mono, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                    Text(Formatters.inr(item.rate), style = mono, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                    Text(Formatters.inr(line.totalAmount), style = mono, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
                }
            }

            Text("--------------------------------------", style = mono)

            ThermalLine("Taxable Value", Formatters.inr(invoice.taxableAmount, true), mono)
            if (settings.showGstSplitOnBill) {
                if (invoice.cgstAmount > 0) {
                    ThermalLine("CGST", Formatters.inr(invoice.cgstAmount, true), mono)
                    ThermalLine("SGST", Formatters.inr(invoice.sgstAmount, true), mono)
                }
                if (invoice.igstAmount > 0) {
                    ThermalLine("IGST", Formatters.inr(invoice.igstAmount, true), mono)
                }
            }
            if (invoice.roundOff != 0.0) {
                ThermalLine("Round Off", Formatters.inr(invoice.roundOff, true), mono)
            }

            // Inverted Bold Grand Total Box
            Surface(
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("GRAND TOTAL", style = monoBold.copy(color = Color.White, fontSize = 13.sp))
                    Text(Formatters.inr(invoice.grandTotal, true), style = monoBold.copy(color = Color.White, fontSize = 13.sp))
                }
            }

            ThermalLine("Paid (${invoice.paymentMode.label})", Formatters.inr(invoice.paidAmount, true), mono)
            if (invoice.udhaarAmount > 0.0) {
                ThermalLine("UDHAAR DUE", Formatters.inr(invoice.udhaarAmount, true), monoBold)
            }

            if (settings.showUpiQrOnBill && settings.upiId.isNotBlank()) {
                Text("--------------------------------------", style = mono)
                Text("SCAN & PAY VIA UPI", style = monoBold)
                UpiQrCodeView(
                    upiId = settings.upiId,
                    payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
                    amount = if (invoice.udhaarAmount > 0.0) invoice.udhaarAmount else invoice.grandTotal,
                    note = invoice.invoiceNumber,
                    size = 132.dp
                )
            }

            Text("--------------------------------------", style = mono)
            Text("Thank You! Visit Again", style = monoBold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ThermalLine(label: String, value: String, style: androidx.compose.ui.text.TextStyle) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style)
        Text(value, style = style)
    }
}

@Composable
private fun AuthenticA4GstInvoiceSheet(
    invoice: Invoice,
    settings: ShopSettings,
    taxSummary: com.example.data.model.InvoiceTaxSummary
) {
    val accent = remember(settings.invoiceAccentHex) {
        runCatching { Color(android.graphics.Color.parseColor(settings.invoiceAccentHex)) }
            .getOrDefault(VyaparBrandRed)
    }
    val shopStateCode = NumberToWordsInr.stateCodeFor(settings.state)
    val partyStateCode = NumberToWordsInr.stateCodeFor(invoice.partyState)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("a4_gst_invoice_sheet"),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, StrongHairline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Business Header with Shop Logo + GSTIN + State Code
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (settings.logoUri.isNotBlank()) {
                        AsyncImage(
                            model = settings.logoUri,
                            contentDescription = "Shop Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.vyaparpro_brand_logo),
                            contentDescription = "Brand Logo",
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Column {
                        Text(settings.shopName, style = MaterialTheme.typography.titleMedium, color = accent)
                        Text(settings.address, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text("GSTIN: ${settings.gstin} • State: ${settings.state} ($shopStateCode)", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Surface(shape = RoundedCornerShape(6.dp), color = accent) {
                        Text(
                            text = invoice.type.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(invoice.invoiceNumber, style = MaterialTheme.typography.titleSmall)
                    Text(Formatters.dateShort(invoice.dateMillis), style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                }
            }

            HorizontalDivider(thickness = 2.dp, color = accent)

            // Bill To Block
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SubtleSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("BILL TO", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                        Text(invoice.partyName, style = MaterialTheme.typography.titleSmall)
                        Text("Ph: ${invoice.partyPhone.ifBlank { "N/A" }} • ${invoice.partyState} ($partyStateCode)", style = MaterialTheme.typography.bodySmall)
                        if (invoice.partyGstin.isNotBlank()) {
                            Text("GSTIN: ${invoice.partyGstin}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (settings.showPrevUdhaarOnBill && invoice.previousUdhaarSnapshot > 0.0) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Prev. Udhaar", style = MaterialTheme.typography.labelSmall, color = AlertCrimsonRed)
                            Text(Formatters.inr(invoice.previousUdhaarSnapshot, true), style = MaterialTheme.typography.titleSmall, color = AlertCrimsonRed)
                        }
                    }
                }
            }

            // Formal Item Table with HSN/SAC
            Surface(
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VyaparDeepNavy)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text("Item", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.weight(1.8f))
                        Text("HSN", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.weight(0.7f))
                        Text("Qty", style = MaterialTheme.typography.labelSmall, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                        Text("GST", style = MaterialTheme.typography.labelSmall, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                        Text("Amount", style = MaterialTheme.typography.labelSmall, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
                    }
                    invoice.items.forEachIndexed { idx, item ->
                        val line = TaxEngine.calculateLine(item, invoice.type, taxSummary.isInterState)
                        if (idx > 0) HorizontalDivider(color = HairlineBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.8f))
                            Text(item.hsnCode.ifBlank { "-" }, style = MaterialTheme.typography.labelSmall, color = TextMutedSlate, modifier = Modifier.weight(0.7f))
                            Text(Formatters.qty(item.quantity), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                            Text("${item.gstRate.toInt()}%", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                            Text(Formatters.inr(line.totalAmount, true), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
                        }
                    }
                }
            }

            // Amount in Words (Indian Rupees)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SubtleSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("AMOUNT IN WORDS", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                    Text(
                        text = NumberToWordsInr.convert(invoice.grandTotal),
                        style = MaterialTheme.typography.titleSmall,
                        color = VyaparDeepNavy
                    )
                }
            }

            // Tax Summary & Grand Total
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                A4SummaryRow("Taxable Value", Formatters.inr(invoice.taxableAmount, true))
                if (invoice.cgstAmount > 0) {
                    A4SummaryRow("CGST", Formatters.inr(invoice.cgstAmount, true))
                    A4SummaryRow("SGST", Formatters.inr(invoice.sgstAmount, true))
                }
                if (invoice.igstAmount > 0) {
                    A4SummaryRow("IGST", Formatters.inr(invoice.igstAmount, true))
                }
                if (invoice.roundOff != 0.0) {
                    A4SummaryRow("Round Off", Formatters.inr(invoice.roundOff, true))
                }
                HorizontalDivider(color = HairlineBorder)
                A4SummaryRow("Grand Total", Formatters.inr(invoice.grandTotal, true), bold = true, color = accent)
                A4SummaryRow("Paid (${invoice.paymentMode.label})", Formatters.inr(invoice.paidAmount, true))
                if (invoice.udhaarAmount > 0.0) {
                    A4SummaryRow("Balance Udhaar Due", Formatters.inr(invoice.udhaarAmount, true), bold = true, color = AlertCrimsonRed)
                }
            }

            // Bank Details + Dynamic UPI QR + Authorized Signatory
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SubtleSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Bank Details & Authorized Signatory", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${settings.bankName} • A/C: ${settings.bankAccountNo} • IFSC: ${settings.bankIfsc}\nUPI: ${settings.upiId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                    if (settings.showUpiQrOnBill && settings.upiId.isNotBlank()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            UpiQrCodeView(
                                upiId = settings.upiId,
                                payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
                                amount = if (invoice.udhaarAmount > 0.0) invoice.udhaarAmount else invoice.grandTotal,
                                note = invoice.invoiceNumber,
                                size = 136.dp
                            )
                        }
                    }
                    HorizontalDivider(color = HairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = settings.footerTerms,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedSlate,
                            modifier = Modifier.weight(1.2f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(0.8f)) {
                            Text("For ${settings.shopName}", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(settings.signatoryName, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun A4SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    color: Color = VyaparDeepNavy
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall, color = if (bold) VyaparDeepNavy else TextMutedSlate)
        Text(value, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium, color = color)
    }
}

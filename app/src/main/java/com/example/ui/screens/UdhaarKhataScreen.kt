package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.IndianStates
import com.example.data.model.Invoice
import com.example.data.model.Party
import com.example.data.model.PartyType
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentRecord
import com.example.data.model.ShopSettings
import com.example.ui.components.UpiQrCodeView
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonSoftBg
import com.example.ui.theme.CrimsonUdhaar
import com.example.ui.theme.DeepSlateNavy
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalFintechBlue
import com.example.ui.theme.SubtleSlateSurface
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.VyaparUiState
import java.util.UUID
import kotlin.math.abs

private enum class KhataFilter(val label: String) {
    ALL("All"),
    DUE("Udhaar Due"),
    SETTLED("Settled"),
    SUPPLIERS("Suppliers")
}

private data class PassbookEntry(
    val id: String,
    val dateMillis: Long,
    val voucher: String,
    val subtitle: String,
    val debit: Double,
    val credit: Double,
    val runningBalance: Double
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UdhaarKhataScreen(
    state: VyaparUiState,
    onSelectParty: (String?) -> Unit,
    onSaveParty: (Party) -> Unit,
    onRecordJama: (Party, Double, PaymentMode, Boolean, String, String) -> Unit,
    onSendReminder: (Party) -> Unit,
    onSendStatement: (Party, Int) -> Unit,
    onSendBulkReminders: () -> Unit,
    customersDirectoryMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val selectedParty = state.parties.firstOrNull { it.id == state.selectedKhataPartyId }
    if (selectedParty != null) {
        PartyPassbookScreen(
            party = selectedParty,
            invoices = state.invoices.filter { it.partyId == selectedParty.id },
            payments = state.payments.filter { it.partyId == selectedParty.id },
            settings = state.settings,
            onBack = { onSelectParty(null) },
            onRecordJama = onRecordJama,
            onSendReminder = { onSendReminder(selectedParty) },
            onSendStatement = { count -> onSendStatement(selectedParty, count) },
            modifier = modifier
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember(customersDirectoryMode) { mutableStateOf(KhataFilter.ALL) }
    var showAddParty by remember { mutableStateOf(false) }

    val baseParties = remember(state.parties, customersDirectoryMode) {
        if (customersDirectoryMode) state.parties.filter { it.type == PartyType.CUSTOMER }
        else state.parties
    }
    val toCollect = baseParties.filter { it.balance > 0.0 }.sumOf { it.balance }
    val toPay = state.parties.filter { it.balance < 0.0 }.sumOf { abs(it.balance) }

    val filteredParties = remember(baseParties, searchQuery, activeFilter) {
        baseParties.filter { p ->
            val matchesText = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.phone.contains(searchQuery)
            val matchesFilter = when (activeFilter) {
                KhataFilter.ALL -> true
                KhataFilter.DUE -> p.balance > 0.0
                KhataFilter.SETTLED -> abs(p.balance) <= 0.01
                KhataFilter.SUPPLIERS -> p.type == PartyType.SUPPLIER
            }
            matchesText && matchesFilter
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Ledger Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (customersDirectoryMode) "Total Customers" else "You Will Get", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text(
                            text = if (customersDirectoryMode) "${baseParties.size} Saved" else Formatters.inr(toCollect, true),
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (customersDirectoryMode) DeepSlateNavy else CrimsonUdhaar
                        )
                        Text(
                            text = if (customersDirectoryMode) "Tap any customer for passbook" else "Total Udhaar Due",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (customersDirectoryMode) TextMutedSlate else CrimsonUdhaar
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (customersDirectoryMode) "Customer Udhaar Due" else "You Will Give", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text(
                            text = if (customersDirectoryMode) Formatters.inr(toCollect, true) else Formatters.inr(toPay, true),
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (customersDirectoryMode) CrimsonUdhaar else EmeraldMoneyIn
                        )
                        Text(
                            text = if (customersDirectoryMode) "${baseParties.count { it.balance > 0 }} accounts due" else "Supplier Payables",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (customersDirectoryMode) CrimsonUdhaar else EmeraldMoneyIn
                        )
                    }
                }
            }
        }

        // Bulk WhatsApp Reminder CTA + Add Party
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSendBulkReminders,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bulk_whatsapp_reminders_button")
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bulk Udhaar Reminders", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { showAddParty = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("khata_add_party_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (customersDirectoryMode) "+ Customer" else "+ Party")
                }
            }
        }

        // Search & Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (customersDirectoryMode) "Search customer name or 10-digit mobile..." else "Search customer or supplier...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val availableFilters = if (customersDirectoryMode) {
                        listOf(KhataFilter.ALL, KhataFilter.DUE, KhataFilter.SETTLED)
                    } else {
                        KhataFilter.entries
                    }
                    availableFilters.forEach { f ->
                        FilterChip(
                            selected = activeFilter == f,
                            onClick = { activeFilter = f },
                            label = { Text(f.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Party Directory List
        items(filteredParties, key = { it.id }) { party ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectParty(party.id) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val initials = party.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (party.balance > 0) CrimsonSoftBg else RoyalBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials.ifBlank { "P" },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (party.balance > 0) CrimsonUdhaar else RoyalFintechBlue
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(party.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${party.phone} • ${party.type.label} • ${Formatters.dateShort(party.lastActivityMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val balColor = when {
                            party.balance > 0.01 -> CrimsonUdhaar
                            party.balance < -0.01 -> EmeraldMoneyIn
                            else -> TextMutedSlate
                        }
                        Text(
                            text = Formatters.inr(abs(party.balance), true),
                            style = MaterialTheme.typography.titleMedium,
                            color = balColor
                        )
                        Text(
                            text = when {
                                party.balance > 0.01 -> "You'll Get"
                                party.balance < -0.01 -> "You'll Give"
                                else -> "Settled"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = balColor
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddParty) {
        AddKhataPartyDialog(
            defaultState = state.settings.state,
            onSave = {
                onSaveParty(it)
                showAddParty = false
            },
            onDismiss = { showAddParty = false }
        )
    }
}

@Composable
private fun PartyPassbookScreen(
    party: Party,
    invoices: List<Invoice>,
    payments: List<PaymentRecord>,
    settings: ShopSettings,
    onBack: () -> Unit,
    onRecordJama: (Party, Double, PaymentMode, Boolean, String, String) -> Unit,
    onSendReminder: () -> Unit,
    onSendStatement: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showJamaDialog by remember { mutableStateOf(false) }

    val entries = remember(invoices, payments) {
        val raw = mutableListOf<PassbookEntry>()
        invoices.forEach { inv ->
            raw.add(
                PassbookEntry(
                    id = "inv_${inv.id}",
                    dateMillis = inv.dateMillis,
                    voucher = inv.invoiceNumber,
                    subtitle = "${inv.type.label} (${inv.paymentStatus.badge})",
                    debit = if (!inv.isPurchase) inv.grandTotal else 0.0,
                    credit = if (inv.isPurchase) inv.grandTotal else 0.0,
                    runningBalance = 0.0
                )
            )
        }
        payments.forEach { pay ->
            raw.add(
                PassbookEntry(
                    id = "pay_${pay.id}",
                    dateMillis = pay.dateMillis,
                    voucher = if (pay.isReceived) "JAMA (${pay.mode.label})" else "PAID (${pay.mode.label})",
                    subtitle = pay.note,
                    debit = if (!pay.isReceived) pay.amount else 0.0,
                    credit = if (pay.isReceived) pay.amount else 0.0,
                    runningBalance = 0.0
                )
            )
        }
        var running = 0.0
        raw.sortedBy { it.dateMillis }.map { entry ->
            running += (entry.debit - entry.credit)
            entry.copy(runningBalance = running)
        }.reversed()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Khata list")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(party.name, style = MaterialTheme.typography.titleLarge)
                    Text("${party.phone} • ${party.state}", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                }
            }
        }

        // Balance Card & Action Buttons
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Net Khata Balance", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                            Text(
                                text = Formatters.inr(abs(party.balance), true),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (party.balance > 0) CrimsonUdhaar else EmeraldMoneyIn
                            )
                            Text(
                                text = when {
                                    party.balance > 0 -> "Udhaar To Collect"
                                    party.balance < 0 -> "Payable To Supplier"
                                    else -> "Account Settled"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (party.balance > 0) CrimsonUdhaar else EmeraldMoneyIn
                            )
                        }
                        Button(
                            onClick = { showJamaDialog = true },
                            modifier = Modifier.testTag("record_jama_button")
                        ) {
                            Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Record Jama")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSendReminder,
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("send_udhaar_reminder_button")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp Reminder", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onSendStatement(entries.size) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Send Statement", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Passbook Header
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SubtleSlateSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Date / Voucher", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.4f))
                    Text("Debit", style = MaterialTheme.typography.labelSmall, color = CrimsonUdhaar, modifier = Modifier.weight(0.8f))
                    Text("Credit", style = MaterialTheme.typography.labelSmall, color = EmeraldMoneyIn, modifier = Modifier.weight(0.8f))
                    Text("Balance", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.9f))
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Text(
                        text = "No transactions yet for this party. Create a bill or record Jama payment.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedSlate,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(entries, key = { it.id }) { row ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text(row.voucher, style = MaterialTheme.typography.labelMedium)
                            Text(Formatters.dateShort(row.dateMillis), style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        }
                        Text(
                            text = if (row.debit > 0) Formatters.inr(row.debit) else "-",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonUdhaar,
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = if (row.credit > 0) Formatters.inr(row.credit) else "-",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldMoneyIn,
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = Formatters.inr(abs(row.runningBalance)),
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepSlateNavy,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }
        }
    }

    if (showJamaDialog) {
        RecordJamaDialog(
            party = party,
            settings = settings,
            onSave = { amount, mode, isReceived, note, ref ->
                onRecordJama(party, amount, mode, isReceived, note, ref)
                showJamaDialog = false
            },
            onDismiss = { showJamaDialog = false }
        )
    }
}

@Composable
fun RecordJamaDialog(
    party: Party,
    settings: ShopSettings,
    onSave: (Double, PaymentMode, Boolean, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf(if (abs(party.balance) > 0) abs(party.balance).toInt().toString() else "") }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var isReceived by remember { mutableStateOf(party.type == PartyType.CUSTOMER) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment (Jama)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Party: ${party.name}", style = MaterialTheme.typography.titleSmall, color = RoyalFintechBlue)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isReceived, onClick = { isReceived = true }, label = { Text("Payment In (Jama)") })
                    FilterChip(selected = !isReceived, onClick = { isReceived = false }, label = { Text("Payment Out") })
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == PaymentMode.CASH, onClick = { mode = PaymentMode.CASH }, label = { Text("Cash") })
                    FilterChip(selected = mode == PaymentMode.UPI, onClick = { mode = PaymentMode.UPI }, label = { Text("UPI QR") })
                }
                if (mode == PaymentMode.UPI && isReceived) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        UpiQrCodeView(
                            upiId = settings.upiId,
                            payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
                            amount = amountText.toDoubleOrNull() ?: 0.0,
                            note = "Khata Jama ${party.name}",
                            size = 136.dp
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        val ref = if (mode == PaymentMode.UPI) "UPI${(4000000000L..4999999999L).random()}" else ""
                        onSave(amt, mode, isReceived, note, ref)
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0
            ) { Text("Save Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddKhataPartyDialog(
    defaultState: String,
    onSave: (Party) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var openingBal by remember { mutableStateOf("0") }
    var type by remember { mutableStateOf(PartyType.CUSTOMER) }
    var state by remember { mutableStateOf(defaultState) }
    var stateExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Customer / Supplier") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PartyType.entries.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Party Name *") }, singleLine = true)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(value = gstin, onValueChange = { gstin = it.uppercase() }, label = { Text("GSTIN") }, singleLine = true)
                OutlinedTextField(
                    value = openingBal,
                    onValueChange = { openingBal = it },
                    label = { Text(if (type == PartyType.CUSTOMER) "Opening Udhaar Due (₹)" else "Opening Payable (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Box {
                    OutlinedButton(onClick = { stateExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("State: $state")
                    }
                    DropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                        IndianStates.all.forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { state = s; stateExpanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bal = openingBal.toDoubleOrNull() ?: 0.0
                    val signedBal = if (type == PartyType.SUPPLIER) -abs(bal) else abs(bal)
                    onSave(
                        Party(
                            id = "party_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            phone = phone.trim(),
                            gstin = gstin.trim(),
                            state = state,
                            type = type,
                            balance = signedBal
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

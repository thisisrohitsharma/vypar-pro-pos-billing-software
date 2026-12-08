package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.Invoice
import com.example.data.model.PaymentStatus
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonUdhaar
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalFintechBlue
import com.example.ui.theme.TextMutedSlate
import com.example.ui.viewmodel.VyaparUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoicesHistoryScreen(
    state: VyaparUiState,
    onViewInvoice: (Invoice) -> Unit,
    onWhatsAppInvoice: (Invoice) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<PaymentStatus?>(null) }

    val filtered = remember(state.invoices, search, statusFilter) {
        state.invoices.filter { inv ->
            val matchText = search.isBlank() ||
                inv.invoiceNumber.contains(search, ignoreCase = true) ||
                inv.partyName.contains(search, ignoreCase = true) ||
                inv.eWayBillNo.contains(search, ignoreCase = true)
            val matchStatus = statusFilter == null || inv.paymentStatus == statusFilter
            matchText && matchStatus
        }
    }

    val totalBilled = filtered.sumOf { it.grandTotal }
    val totalCollected = filtered.sumOf { it.paidAmount }
    val totalDue = filtered.sumOf { it.udhaarAmount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Billed", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text(Formatters.inr(totalBilled), style = MaterialTheme.typography.titleMedium, color = RoyalFintechBlue)
                    }
                    Column {
                        Text("Collected", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text(Formatters.inr(totalCollected), style = MaterialTheme.typography.titleMedium, color = EmeraldMoneyIn)
                    }
                    Column {
                        Text("Pending Udhaar", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Text(Formatters.inr(totalDue), style = MaterialTheme.typography.titleMedium, color = CrimsonUdhaar)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search invoice #, party, or E-Way bill...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("All (${state.invoices.size})") }
                    )
                    PaymentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.badge) }
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { invoice ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RecentInvoiceCard(
                    invoice = invoice,
                    onPrintView = { onViewInvoice(invoice) },
                    onWhatsAppSend = { onWhatsAppInvoice(invoice) }
                )
                if (invoice.eWayBillNo.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RoyalBlueContainer
                    ) {
                        Text(
                            text = "E-Way Bill: ${invoice.eWayBillNo} ${if (invoice.vehicleNo.isNotBlank()) "• ${invoice.vehicleNo}" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalFintechBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

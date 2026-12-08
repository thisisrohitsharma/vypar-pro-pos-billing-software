package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.Invoice
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoftBg
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.AlertRedSoftBg
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.StrongHairline
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.VyaparRedSoftBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.HomeDateFilter
import com.example.ui.viewmodel.VyaparDestination
import com.example.ui.viewmodel.VyaparUiState
import androidx.compose.material.icons.filled.Send

private data class AppTileSpec(
    val label: String,
    val icon: ImageVector,
    val iconTint: Color,
    val tileBg: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: VyaparUiState,
    onSelectDateFilter: (HomeDateFilter, Long?) -> Unit,
    onNewSale: () -> Unit,
    onNavigate: (VyaparDestination, Boolean) -> Unit,
    onOpenInvoiceDetail: (Invoice) -> Unit,
    onWhatsAppInvoice: (Invoice) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val moduleTiles = remember(onNewSale, onNavigate) {
        listOf(
            AppTileSpec("New Bill", Icons.Filled.AddCircle, VyaparBrandRed, VyaparRedSoftBg, "tile_new_bill", onNewSale),
            AppTileSpec("Customers", Icons.Filled.Groups, ActionBlue, ActionBlueSoftBg, "tile_customers") { onNavigate(VyaparDestination.CUSTOMERS, false) },
            AppTileSpec("Inventory", Icons.Filled.Inventory2, AmberWarning, AmberSoftBg, "tile_inventory") { onNavigate(VyaparDestination.INVENTORY, false) },
            AppTileSpec("Sales Bills", Icons.Filled.ReceiptLong, VyaparDeepNavy, Color(0xFFE2E8F0), "tile_sales_bills") { onNavigate(VyaparDestination.INVOICES, false) },
            AppTileSpec("Udhaar Khata", Icons.Filled.AccountBalanceWallet, AlertCrimsonRed, AlertRedSoftBg, "tile_udhaar_khata") { onNavigate(VyaparDestination.UDHAAR, false) },
            AppTileSpec("Reports & GST", Icons.Filled.Assessment, EmeraldMoneyIn, EmeraldSoftBg, "tile_reports_gst") { onNavigate(VyaparDestination.REPORTS, false) },
            AppTileSpec("Shop Settings", Icons.Filled.Settings, Color(0xFF475569), Color(0xFFE2E8F0), "tile_shop_settings") { onNavigate(VyaparDestination.SETTINGS, false) }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Date Filter Pills
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(HomeDateFilter.entries) { filter ->
                    val selected = state.homeDateFilter == filter
                    val labelText = if (filter == HomeDateFilter.CUSTOM_DATE && state.customDateMillis != null) {
                        Formatters.dateShort(state.customDateMillis)
                    } else {
                        filter.label
                    }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (filter == HomeDateFilter.CUSTOM_DATE) {
                                showDatePicker = true
                            } else {
                                onSelectDateFilter(filter, null)
                            }
                        },
                        label = { Text(labelText, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyaparBrandRed,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = VyaparDeepNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = StrongHairline,
                            selectedBorderColor = VyaparBrandRed
                        ),
                        modifier = Modifier.testTag("date_pill_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // 2. Primary KPI Summary Strip (Crisp Flat Cards, 12dp radius, 1dp hairline border)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrispKpiCard(
                        title = "Total Sales",
                        value = Formatters.inr(state.kpis.filteredSalesTotal),
                        meta = "${state.kpis.filteredInvoiceCount} bills (${state.homeDateFilter.label})",
                        valueColor = VyaparDeepNavy,
                        bgTint = Color.White,
                        borderColor = HairlineBorder,
                        modifier = Modifier.weight(1f)
                    )
                    CrispKpiCard(
                        title = "To Collect (Udhaar)",
                        value = Formatters.inr(state.kpis.totalMarketUdhaar),
                        meta = "${state.alerts.udhaarDueParties.size} due parties",
                        valueColor = AlertCrimsonRed,
                        bgTint = AlertRedSoftBg,
                        borderColor = AlertCrimsonRed.copy(alpha = 0.25f),
                        onClick = { onNavigate(VyaparDestination.UDHAAR, false) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrispKpiCard(
                        title = "Cash + Online",
                        value = Formatters.inr(state.kpis.cashAndBankBalance),
                        meta = "Liquid balance",
                        valueColor = EmeraldMoneyIn,
                        bgTint = EmeraldSoftBg,
                        borderColor = EmeraldMoneyIn.copy(alpha = 0.25f),
                        modifier = Modifier.weight(1f)
                    )
                    CrispKpiCard(
                        title = "Low Stock Items",
                        value = "${state.kpis.lowStockCount} Items",
                        meta = if (state.kpis.lowStockCount > 0) "Tap to restock" else "Stock healthy",
                        valueColor = if (state.kpis.lowStockCount > 0) AlertCrimsonRed else EmeraldMoneyIn,
                        bgTint = Color.White,
                        borderColor = if (state.kpis.lowStockCount > 0) AlertCrimsonRed.copy(alpha = 0.35f) else HairlineBorder,
                        leadingAlertIcon = state.kpis.lowStockCount > 0,
                        onClick = { onNavigate(VyaparDestination.INVENTORY, true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_low_stock_card")
                    )
                }
            }
        }

        // 3. Quick-Access App Module Grid (4-col mobile / 6-col desktop Rounded-Square Tiles)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HairlineBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Quick Modules",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyaparDeepNavy
                    )
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 560.dp) 6 else 4
                        val rows = moduleTiles.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { tile ->
                                        AppModuleIconTile(
                                            tile = tile,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Recent Bills List (Clickable Rows -> Full Dedicated Invoice Detail & Print Page)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Recent Bills (${state.filteredHomeInvoices.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyaparDeepNavy
                    )
                    Text(
                        text = "Tap any bill for full detail, Thermal / A4 print & WhatsApp",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }
                TextButton(onClick = { onNavigate(VyaparDestination.INVOICES, false) }) {
                    Text("All Bills", color = VyaparBrandRed)
                }
            }
        }

        if (state.filteredHomeInvoices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No bills found for ${state.homeDateFilter.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = VyaparDeepNavy
                        )
                        Text(
                            text = "Try switching the date pill above or tap + New Bill to create one.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(state.filteredHomeInvoices.take(8), key = { it.id }) { invoice ->
                RecentInvoiceCard(
                    invoice = invoice,
                    onPrintView = { onOpenInvoiceDetail(invoice) },
                    onWhatsAppSend = { onWhatsAppInvoice(invoice) }
                )
            }
        }

        // Extra bottom padding so FAB doesn't obscure the last row
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.customDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectDateFilter(HomeDateFilter.CUSTOM_DATE, pickerState.selectedDateMillis)
                        showDatePicker = false
                    }
                ) { Text("Apply", color = VyaparBrandRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun CrispKpiCard(
    title: String,
    value: String,
    meta: String,
    valueColor: Color,
    bgTint: Color,
    borderColor: Color,
    leadingAlertIcon: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgTint),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (leadingAlertIcon) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = AlertCrimsonRed,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AppModuleIconTile(
    tile: AppTileSpec,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = tile.onClick)
            .padding(vertical = 4.dp)
            .testTag(tile.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(14.dp),
            color = tile.tileBg,
            border = BorderStroke(1.dp, tile.iconTint.copy(alpha = 0.22f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.label,
                    tint = tile.iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = tile.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = VyaparDeepNavy,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RecentInvoiceCard(
    invoice: Invoice,
    onPrintView: () -> Unit,
    onWhatsAppSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPrintView)
            .testTag("invoice_row_${invoice.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, HairlineBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(invoice.invoiceNumber, style = MaterialTheme.typography.labelMedium, color = VyaparDeepNavy)
                    PaymentStatusBadge(status = invoice.paymentStatus)
                }
                Text(
                    text = invoice.partyName,
                    style = MaterialTheme.typography.titleSmall,
                    color = VyaparDeepNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${Formatters.dateTimeShort(invoice.dateMillis)} • ${invoice.paymentMode.label} • ${invoice.items.size} items",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = Formatters.inr(invoice.grandTotal, true),
                    style = MaterialTheme.typography.titleMedium,
                    color = VyaparDeepNavy
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onWhatsAppSend,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = stringResource(R.string.cd_whatsapp_send),
                            tint = WhatsAppGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open full bill detail",
                        tint = TextMutedSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

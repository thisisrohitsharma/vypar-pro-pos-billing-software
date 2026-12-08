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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.InvoiceType
import com.example.data.service.InvoicePrintService
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonUdhaar
import com.example.ui.theme.DeepSlateNavy
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.RoyalFintechBlue
import com.example.ui.theme.TextMutedSlate
import com.example.ui.viewmodel.VyaparUiState
import java.util.concurrent.TimeUnit

private enum class ReportRange(val label: String, val days: Int?) {
    TODAY("Today", 1),
    WEEK("7 Days", 7),
    MONTH("30 Days", 30),
    ALL("All Time", null)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsGstScreen(
    state: VyaparUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var range by remember { mutableStateOf(ReportRange.ALL) }
    val tabs = listOf("Profit & Loss", "GSTR-1", "GSTR-3B", "Day Book", "Stock Value")

    val cutoff = remember(range) {
        range.days?.let { System.currentTimeMillis() - TimeUnit.DAYS.toMillis(it.toLong()) } ?: 0L
    }

    val salesInvoices = remember(state.invoices, cutoff) {
        state.invoices.filter { !it.isPurchase && it.type != InvoiceType.ESTIMATE && it.dateMillis >= cutoff }
    }
    val purchaseInvoices = remember(state.invoices, cutoff) {
        state.invoices.filter { it.isPurchase && it.dateMillis >= cutoff }
    }
    val filteredExpenses = remember(state.expenses, cutoff) {
        state.expenses.filter { it.dateMillis >= cutoff }
    }
    val filteredPayments = remember(state.payments, cutoff) {
        state.payments.filter { it.dateMillis >= cutoff }
    }

    val grossSales = salesInvoices.sumOf { it.taxableAmount }
    val cogs = salesInvoices.sumOf { inv -> inv.items.sumOf { it.purchaseRate * it.quantity } }
    val expensesTotal = filteredExpenses.sumOf { it.amount }
    val netProfit = grossSales - cogs - expensesTotal

    val b2bInvoices = salesInvoices.filter { it.partyGstin.isNotBlank() }
    val b2cInvoices = salesInvoices.filter { it.partyGstin.isBlank() }

    val outputCgst = salesInvoices.sumOf { it.cgstAmount }
    val outputSgst = salesInvoices.sumOf { it.sgstAmount }
    val outputIgst = salesInvoices.sumOf { it.igstAmount }
    val totalOutputTax = outputCgst + outputSgst + outputIgst
    val inputItc = purchaseInvoices.sumOf { it.cgstAmount + it.sgstAmount + it.igstAmount }
    val netGstPayable = (totalOutputTax - inputItc).coerceAtLeast(0.0)

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Range filter + Export CSV / Print buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReportRange.entries.forEach { r ->
                            FilterChip(
                                selected = range == r,
                                onClick = { range = r },
                                label = { Text(r.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val csv = buildCsvForTab(
                                    tabIndex = selectedTab,
                                    salesInvoices = salesInvoices,
                                    products = state.products,
                                    grossSales = grossSales,
                                    cogs = cogs,
                                    expensesTotal = expensesTotal,
                                    netProfit = netProfit,
                                    totalOutputTax = totalOutputTax,
                                    inputItc = inputItc,
                                    netGstPayable = netGstPayable
                                )
                                InvoicePrintService.shareCsvText(context, tabs[selectedTab], csv)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_report_csv_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                        Button(
                            onClick = {
                                val html = buildHtmlForTab(
                                    tabIndex = selectedTab,
                                    grossSales = grossSales,
                                    cogs = cogs,
                                    expensesTotal = expensesTotal,
                                    netProfit = netProfit,
                                    b2bTaxable = b2bInvoices.sumOf { it.taxableAmount },
                                    b2cTaxable = b2cInvoices.sumOf { it.taxableAmount },
                                    outputCgst = outputCgst,
                                    outputSgst = outputSgst,
                                    outputIgst = outputIgst,
                                    inputItc = inputItc,
                                    netGstPayable = netGstPayable
                                )
                                InvoicePrintService.printReportHtml(context, "${state.settings.shopName} — ${tabs[selectedTab]}", html)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("print_report_button")
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Print Report")
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> { // Profit & Loss
                    item {
                        ReportSectionCard(title = "Profit & Loss Statement (${range.label})") {
                            ReportLine("Gross Taxable Sales (${salesInvoices.size} bills)", Formatters.inr(grossSales, true), RoyalFintechBlue)
                            ReportLine("Less: Cost of Goods Sold (COGS)", "-${Formatters.inr(cogs, true)}", CrimsonUdhaar)
                            ReportLine("Gross Margin", Formatters.inr(grossSales - cogs, true), DeepSlateNavy)
                            ReportLine("Less: Operating Expenses (${filteredExpenses.size})", "-${Formatters.inr(expensesTotal, true)}", CrimsonUdhaar)
                            HorizontalDivider(color = BorderSlate)
                            ReportLine(
                                label = "Estimated Net Profit",
                                value = Formatters.inr(netProfit, true),
                                valueColor = if (netProfit >= 0) EmeraldMoneyIn else CrimsonUdhaar,
                                bold = true
                            )
                        }
                    }
                }

                1 -> { // GSTR-1
                    item {
                        ReportSectionCard(title = "GSTR-1 Sales Tax Summary") {
                            ReportLine("B2B Invoices (Registered GSTIN)", "${b2bInvoices.size} bills • ${Formatters.inr(b2bInvoices.sumOf { it.taxableAmount }, true)}", RoyalFintechBlue)
                            ReportLine("B2C Invoices (Unregistered)", "${b2cInvoices.size} bills • ${Formatters.inr(b2cInvoices.sumOf { it.taxableAmount }, true)}", DeepSlateNavy)
                            HorizontalDivider(color = BorderSlate)
                            ReportLine("Total CGST Collected", Formatters.inr(outputCgst, true))
                            ReportLine("Total SGST Collected", Formatters.inr(outputSgst, true))
                            ReportLine("Total IGST Collected", Formatters.inr(outputIgst, true))
                            ReportLine("Total Output Tax", Formatters.inr(totalOutputTax, true), EmeraldMoneyIn, bold = true)
                        }
                    }
                    items(salesInvoices, key = { it.id }) { inv ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${inv.invoiceNumber} • ${if (inv.partyGstin.isNotBlank()) "B2B" else "B2C"}", style = MaterialTheme.typography.labelMedium, color = RoyalFintechBlue)
                                    Text(Formatters.inr(inv.grandTotal, true), style = MaterialTheme.typography.titleSmall)
                                }
                                Text("${inv.partyName} ${if (inv.partyGstin.isNotBlank()) "• ${inv.partyGstin}" else ""}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Taxable: ${Formatters.inr(inv.taxableAmount)} | CGST: ${Formatters.inr(inv.cgstAmount)} | SGST: ${Formatters.inr(inv.sgstAmount)} | IGST: ${Formatters.inr(inv.igstAmount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedSlate
                                )
                            }
                        }
                    }
                }

                2 -> { // GSTR-3B
                    item {
                        ReportSectionCard(title = "GSTR-3B Output vs Input Tax Credit") {
                            ReportLine("3.1 Outward Taxable Supplies", Formatters.inr(grossSales, true))
                            ReportLine("Output CGST", Formatters.inr(outputCgst, true))
                            ReportLine("Output SGST", Formatters.inr(outputSgst, true))
                            ReportLine("Output IGST", Formatters.inr(outputIgst, true))
                            ReportLine("Total Output Liability", Formatters.inr(totalOutputTax, true), RoyalFintechBlue, bold = true)
                            HorizontalDivider(color = BorderSlate)
                            ReportLine("4. Eligible ITC (Purchases)", "-${Formatters.inr(inputItc, true)}", EmeraldMoneyIn)
                            HorizontalDivider(color = BorderSlate)
                            ReportLine("Net GST Payable", Formatters.inr(netGstPayable, true), CrimsonUdhaar, bold = true)
                        }
                    }
                }

                3 -> { // Day Book
                    val totalIn = filteredPayments.filter { it.isReceived }.sumOf { it.amount }
                    val totalOut = filteredPayments.filter { !it.isReceived }.sumOf { it.amount } + expensesTotal
                    item {
                        ReportSectionCard(title = "Day Book Cash / UPI Flow") {
                            ReportLine("Total Inflow (Jama / Sales)", Formatters.inr(totalIn, true), EmeraldMoneyIn)
                            ReportLine("Total Outflow (Expenses / Payouts)", Formatters.inr(totalOut, true), CrimsonUdhaar)
                            HorizontalDivider(color = BorderSlate)
                            ReportLine("Net Cashflow", Formatters.inr(totalIn - totalOut, true), DeepSlateNavy, bold = true)
                        }
                    }
                    items(filteredPayments, key = { it.id }) { p ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.partyName, style = MaterialTheme.typography.titleSmall)
                                    Text("${Formatters.dateShort(p.dateMillis)} • ${p.mode.label} • ${p.note}", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                                }
                                Text(
                                    text = "${if (p.isReceived) "+" else "-"}${Formatters.inr(p.amount, true)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (p.isReceived) EmeraldMoneyIn else CrimsonUdhaar
                                )
                            }
                        }
                    }
                    items(filteredExpenses, key = { it.id }) { exp ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${Formatters.dateShort(exp.dateMillis)} • ${exp.category} • ${exp.mode.label}", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                                }
                                Text("-${Formatters.inr(exp.amount, true)}", style = MaterialTheme.typography.titleSmall, color = CrimsonUdhaar)
                            }
                        }
                    }
                }

                4 -> { // Stock Valuation
                    val totalPurVal = state.products.sumOf { it.purchasePrice * it.stockQty }
                    val totalRetVal = state.products.sumOf { it.salePrice * it.stockQty }
                    item {
                        ReportSectionCard(title = "Inventory Stock Valuation") {
                            ReportLine("Total Purchase Valuation", Formatters.inr(totalPurVal, true), DeepSlateNavy)
                            ReportLine("Total Retail Valuation", Formatters.inr(totalRetVal, true), RoyalFintechBlue)
                            ReportLine("Expected Profit Margin", Formatters.inr(totalRetVal - totalPurVal, true), EmeraldMoneyIn, bold = true)
                        }
                    }
                    items(state.products, key = { it.id }) { prod ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                    Text("Stock: ${Formatters.qty(prod.stockQty)} ${prod.unit} × ${Formatters.inr(prod.purchasePrice)}", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                                }
                                Text(Formatters.inr(prod.stockQty * prod.purchasePrice, true), style = MaterialTheme.typography.titleSmall, color = DeepSlateNavy)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ReportSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun ReportLine(
    label: String,
    value: String,
    valueColor: Color = DeepSlateNavy,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (bold) DeepSlateNavy else TextMutedSlate,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}

private fun buildCsvForTab(
    tabIndex: Int,
    salesInvoices: List<com.example.data.model.Invoice>,
    products: List<com.example.data.model.Product>,
    grossSales: Double,
    cogs: Double,
    expensesTotal: Double,
    netProfit: Double,
    totalOutputTax: Double,
    inputItc: Double,
    netGstPayable: Double
): String = when (tabIndex) {
    0 -> "Metric,Amount\nGross Sales,$grossSales\nCOGS,$cogs\nExpenses,$expensesTotal\nNet Profit,$netProfit"
    1 -> buildString {
        appendLine("Invoice,Date,Customer,GSTIN,Taxable,CGST,SGST,IGST,GrandTotal")
        salesInvoices.forEach {
            appendLine("${it.invoiceNumber},${Formatters.dateShort(it.dateMillis)},\"${it.partyName}\",${it.partyGstin},${it.taxableAmount},${it.cgstAmount},${it.sgstAmount},${it.igstAmount},${it.grandTotal}")
        }
    }
    2 -> "GSTR3B_Section,Amount\nOutput_Tax,$totalOutputTax\nEligible_ITC,$inputItc\nNet_GST_Payable,$netGstPayable"
    4 -> buildString {
        appendLine("SKU,Product,HSN,StockQty,PurchaseRate,Valuation")
        products.forEach {
            appendLine("${it.sku},\"${it.name}\",${it.hsnCode},${it.stockQty},${it.purchasePrice},${it.stockQty * it.purchasePrice}")
        }
    }
    else -> "Report,TotalSales,NetProfit\nDayBook,$grossSales,$netProfit"
}

private fun buildHtmlForTab(
    tabIndex: Int,
    grossSales: Double,
    cogs: Double,
    expensesTotal: Double,
    netProfit: Double,
    b2bTaxable: Double,
    b2cTaxable: Double,
    outputCgst: Double,
    outputSgst: Double,
    outputIgst: Double,
    inputItc: Double,
    netGstPayable: Double
): String = when (tabIndex) {
    0 -> """
        <table>
            <tr><th>Particulars</th><th class="num">Amount (INR)</th></tr>
            <tr><td>Gross Taxable Sales</td><td class="num">${Formatters.inr(grossSales, true)}</td></tr>
            <tr><td>Cost of Goods Sold (COGS)</td><td class="num">-${Formatters.inr(cogs, true)}</td></tr>
            <tr><td>Operating Expenses</td><td class="num">-${Formatters.inr(expensesTotal, true)}</td></tr>
            <tr><td><b>Estimated Net Profit</b></td><td class="num"><b>${Formatters.inr(netProfit, true)}</b></td></tr>
        </table>
    """.trimIndent()
    else -> """
        <table>
            <tr><th>GST / Summary Metric</th><th class="num">Amount (INR)</th></tr>
            <tr><td>B2B Taxable Supplies</td><td class="num">${Formatters.inr(b2bTaxable, true)}</td></tr>
            <tr><td>B2C Taxable Supplies</td><td class="num">${Formatters.inr(b2cTaxable, true)}</td></tr>
            <tr><td>Output CGST</td><td class="num">${Formatters.inr(outputCgst, true)}</td></tr>
            <tr><td>Output SGST</td><td class="num">${Formatters.inr(outputSgst, true)}</td></tr>
            <tr><td>Output IGST</td><td class="num">${Formatters.inr(outputIgst, true)}</td></tr>
            <tr><td>Input Tax Credit (ITC)</td><td class="num">-${Formatters.inr(inputItc, true)}</td></tr>
            <tr><td><b>Net GST Payable</b></td><td class="num"><b>${Formatters.inr(netGstPayable, true)}</b></td></tr>
        </table>
    """.trimIndent()
}

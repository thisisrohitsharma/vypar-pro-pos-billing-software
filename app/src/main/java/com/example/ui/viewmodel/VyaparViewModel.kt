package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.VyaparDatabase
import com.example.data.local.VyaparRepository
import com.example.data.model.DemoDataSeeder
import com.example.data.model.Expense
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceType
import com.example.data.model.Party
import com.example.data.model.PartyType
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.ShopSettings
import com.example.data.model.TaxEngine
import com.example.data.service.SoundEffectsPlayer
import com.example.data.service.WhatsAppService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class VyaparDestination(val label: String) {
    DASHBOARD("Home"),
    POS("Create Bill / POS"),
    CUSTOMERS("Customers"),
    INVENTORY("Inventory"),
    INVOICES("Sales Bills"),
    UDHAAR("Udhaar Khata"),
    REPORTS("Reports & GST"),
    SETTINGS("Shop Settings"),
    INVOICE_DETAIL("Invoice Detail")
}

enum class HomeDateFilter(val label: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    CUSTOM_DATE("Custom Date")
}

data class DailyTrendPoint(
    val label: String,
    val sales: Double,
    val collection: Double
)

data class DashboardKpis(
    val filteredSalesTotal: Double = 0.0,
    val filteredInvoiceCount: Int = 0,
    val todaySales: Double = 0.0,
    val totalMarketUdhaar: Double = 0.0,
    val totalToPaySuppliers: Double = 0.0,
    val cashAndBankBalance: Double = 0.0,
    val estimatedNetProfit: Double = 0.0,
    val lowStockCount: Int = 0
)

data class BusinessAlerts(
    val lowStockProducts: List<Product> = emptyList(),
    val udhaarDueParties: List<Party> = emptyList()
) {
    val totalCount: Int get() = lowStockProducts.size + udhaarDueParties.size
}

data class PosDraftState(
    val invoiceType: InvoiceType = InvoiceType.TAX_INVOICE,
    val isPurchaseMode: Boolean = false,
    val selectedPartyId: String? = null,
    val walkInName: String = "Walk-in Customer (Cash Sale)",
    val walkInPhone: String = "",
    val walkInState: String = "Uttar Pradesh",
    val items: List<InvoiceItem> = emptyList(),
    val enableRoundOff: Boolean = true,
    val eWayBillNo: String = "",
    val vehicleNo: String = "",
    val transporterName: String = "",
    val lrNo: String = ""
)

data class VyaparUiState(
    val destination: VyaparDestination = VyaparDestination.DASHBOARD,
    val previousDestination: VyaparDestination = VyaparDestination.DASHBOARD,
    val settings: ShopSettings = DemoDataSeeder.defaultSettings(),
    val products: List<Product> = emptyList(),
    val parties: List<Party> = emptyList(),
    val invoices: List<Invoice> = emptyList(),
    val filteredHomeInvoices: List<Invoice> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val homeDateFilter: HomeDateFilter = HomeDateFilter.THIS_WEEK,
    val customDateMillis: Long? = null,
    val kpis: DashboardKpis = DashboardKpis(),
    val alerts: BusinessAlerts = BusinessAlerts(),
    val chartDays: Int = 7,
    val trendPoints: List<DailyTrendPoint> = emptyList(),
    val posDraft: PosDraftState = PosDraftState(),
    val activeDetailInvoiceId: String? = null,
    val isScannerOpen: Boolean = false,
    val isAlertsSheetOpen: Boolean = false,
    val isQuickExpenseOpen: Boolean = false,
    val isQuickJamaOpen: Boolean = false,
    val selectedKhataPartyId: String? = null,
    val inventoryLowStockOnly: Boolean = false
) {
    val activeDetailInvoice: Invoice?
        get() = activeDetailInvoiceId?.let { id -> invoices.firstOrNull { it.id == id } }
}

private data class LocalUiOverlay(
    val destination: VyaparDestination = VyaparDestination.DASHBOARD,
    val previousDestination: VyaparDestination = VyaparDestination.DASHBOARD,
    val homeDateFilter: HomeDateFilter = HomeDateFilter.THIS_WEEK,
    val customDateMillis: Long? = null,
    val chartDays: Int = 7,
    val posDraft: PosDraftState = PosDraftState(),
    val activeDetailInvoiceId: String? = null,
    val isScannerOpen: Boolean = false,
    val isAlertsSheetOpen: Boolean = false,
    val isQuickExpenseOpen: Boolean = false,
    val isQuickJamaOpen: Boolean = false,
    val selectedKhataPartyId: String? = null,
    val inventoryLowStockOnly: Boolean = false
)

class VyaparViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VyaparRepository(
        VyaparDatabase.getInstance(application.applicationContext).vyaparDao()
    )

    private val overlay = MutableStateFlow(LocalUiOverlay())

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val dbCombined = combine(
        repository.settings,
        repository.products,
        repository.parties,
        repository.invoices,
        repository.payments
    ) { settings, products, parties, invoices, payments ->
        DbBundle(settings, products, parties, invoices, payments)
    }

    val uiState: StateFlow<VyaparUiState> = combine(
        dbCombined,
        repository.expenses,
        overlay
    ) { db, expenses, ui ->
        val filteredHome = filterInvoicesByRange(db.invoices, ui.homeDateFilter, ui.customDateMillis)
        val kpis = computeKpis(db.settings, db.products, db.parties, db.invoices, filteredHome, db.payments, expenses)
        val alerts = BusinessAlerts(
            lowStockProducts = db.products.filter { it.isLowStock },
            udhaarDueParties = db.parties.filter { it.type == PartyType.CUSTOMER && it.balance > 0.01 }
        )
        val trend = computeTrend(db.invoices, db.payments, ui.chartDays)

        VyaparUiState(
            destination = ui.destination,
            previousDestination = ui.previousDestination,
            settings = db.settings,
            products = db.products,
            parties = db.parties,
            invoices = db.invoices,
            filteredHomeInvoices = filteredHome,
            payments = db.payments,
            expenses = expenses,
            homeDateFilter = ui.homeDateFilter,
            customDateMillis = ui.customDateMillis,
            kpis = kpis,
            alerts = alerts,
            chartDays = ui.chartDays,
            trendPoints = trend,
            posDraft = ui.posDraft,
            activeDetailInvoiceId = ui.activeDetailInvoiceId,
            isScannerOpen = ui.isScannerOpen,
            isAlertsSheetOpen = ui.isAlertsSheetOpen,
            isQuickExpenseOpen = ui.isQuickExpenseOpen,
            isQuickJamaOpen = ui.isQuickJamaOpen,
            selectedKhataPartyId = ui.selectedKhataPartyId,
            inventoryLowStockOnly = ui.inventoryLowStockOnly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VyaparUiState()
    )

    fun navigateTo(destination: VyaparDestination, lowStockOnly: Boolean = false) {
        overlay.update {
            it.copy(
                previousDestination = if (it.destination != VyaparDestination.INVOICE_DETAIL) it.destination else it.previousDestination,
                destination = destination,
                selectedKhataPartyId = if (destination != VyaparDestination.UDHAAR && destination != VyaparDestination.CUSTOMERS) null else it.selectedKhataPartyId,
                inventoryLowStockOnly = if (destination == VyaparDestination.INVENTORY) lowStockOnly else false
            )
        }
    }

    fun setInventoryLowStockOnly(lowOnly: Boolean) {
        overlay.update { it.copy(inventoryLowStockOnly = lowOnly) }
    }

    fun setHomeDateFilter(filter: HomeDateFilter, customMillis: Long? = null) {
        overlay.update {
            it.copy(
                homeDateFilter = filter,
                customDateMillis = customMillis ?: it.customDateMillis
            )
        }
    }

    fun openAlertsSheet(open: Boolean) {
        overlay.update { it.copy(isAlertsSheetOpen = open) }
    }

    fun startNewSale(isPurchase: Boolean = false) {
        overlay.update {
            it.copy(
                previousDestination = it.destination,
                destination = VyaparDestination.POS,
                posDraft = PosDraftState(
                    invoiceType = InvoiceType.TAX_INVOICE,
                    isPurchaseMode = isPurchase,
                    walkInState = uiState.value.settings.state
                )
            )
        }
    }

    fun openInvoiceDetail(invoice: Invoice) {
        overlay.update {
            it.copy(
                previousDestination = if (it.destination != VyaparDestination.INVOICE_DETAIL) it.destination else it.previousDestination,
                destination = VyaparDestination.INVOICE_DETAIL,
                activeDetailInvoiceId = invoice.id
            )
        }
    }

    fun closeInvoiceDetail() {
        overlay.update {
            val target = if (it.previousDestination == VyaparDestination.POS || it.previousDestination == VyaparDestination.INVOICE_DETAIL) {
                VyaparDestination.INVOICES
            } else {
                it.previousDestination
            }
            it.copy(
                destination = target,
                activeDetailInvoiceId = null
            )
        }
    }

    fun duplicateInvoiceToPos(invoice: Invoice) {
        overlay.update {
            it.copy(
                destination = VyaparDestination.POS,
                activeDetailInvoiceId = null,
                posDraft = PosDraftState(
                    invoiceType = invoice.type,
                    isPurchaseMode = invoice.isPurchase,
                    selectedPartyId = invoice.partyId,
                    walkInName = invoice.partyName,
                    walkInPhone = invoice.partyPhone,
                    walkInState = invoice.partyState,
                    items = invoice.items,
                    eWayBillNo = invoice.eWayBillNo,
                    vehicleNo = invoice.vehicleNo,
                    transporterName = invoice.transporterName,
                    lrNo = invoice.lrNo
                )
            )
        }
        emitToast("Loaded ${invoice.invoiceNumber} into POS for editing")
    }

    fun deleteInvoice(invoiceId: String) {
        viewModelScope.launch {
            repository.deleteInvoice(invoiceId)
            closeInvoiceDetail()
            emitToast("Invoice deleted")
        }
    }

    fun setChartDays(days: Int) {
        overlay.update { it.copy(chartDays = days) }
    }

    fun openScanner() {
        overlay.update { it.copy(isScannerOpen = true) }
    }

    fun closeScanner() {
        overlay.update { it.copy(isScannerOpen = false) }
    }

    fun openQuickExpense(open: Boolean) {
        overlay.update { it.copy(isQuickExpenseOpen = open) }
    }

    fun openQuickJama(open: Boolean) {
        overlay.update { it.copy(isQuickJamaOpen = open) }
    }

    fun selectKhataParty(partyId: String?) {
        overlay.update { it.copy(selectedKhataPartyId = partyId) }
    }

    // --- POS Draft Actions ---

    fun updatePosDraft(transform: (PosDraftState) -> PosDraftState) {
        overlay.update { it.copy(posDraft = transform(it.posDraft)) }
    }

    fun addProductToCart(product: Product, playClickSound: Boolean = true) {
        if (playClickSound) {
            SoundEffectsPlayer.playPosPopClick()
        }
        overlay.update { state ->
            val current = state.posDraft.items.toMutableList()
            val idx = current.indexOfFirst { it.productId == product.id }
            if (idx >= 0) {
                val existing = current[idx]
                current[idx] = existing.copy(quantity = existing.quantity + 1.0)
            } else {
                val unitPrice = if (state.posDraft.isPurchaseMode) product.purchasePrice else product.salePrice
                current.add(
                    InvoiceItem(
                        id = "line_${UUID.randomUUID().toString().take(8)}",
                        productId = product.id,
                        name = product.name,
                        hsnCode = product.hsnCode,
                        quantity = 1.0,
                        unit = product.unit,
                        rate = unitPrice,
                        purchaseRate = product.purchasePrice,
                        gstRate = product.gstRate,
                        isTaxInclusive = product.isTaxInclusive,
                        photoUri = product.photoUri
                    )
                )
            }
            state.copy(posDraft = state.posDraft.copy(items = current))
        }
    }

    fun addCustomLineItem(item: InvoiceItem) {
        SoundEffectsPlayer.playPosPopClick()
        overlay.update { state ->
            state.copy(posDraft = state.posDraft.copy(items = state.posDraft.items + item))
        }
    }

    fun updateLineItem(updated: InvoiceItem) {
        overlay.update { state ->
            val list = state.posDraft.items.map { if (it.id == updated.id) updated else it }
            state.copy(posDraft = state.posDraft.copy(items = list))
        }
    }

    fun removeLineItem(itemId: String) {
        overlay.update { state ->
            val list = state.posDraft.items.filterNot { it.id == itemId }
            state.copy(posDraft = state.posDraft.copy(items = list))
        }
    }

    fun handleScannedBarcode(code: String, closeModal: Boolean = true) {
        val clean = code.trim()
        val matched = uiState.value.products.firstOrNull {
            it.barcode.equals(clean, ignoreCase = true) || it.sku.equals(clean, ignoreCase = true)
        }
        if (matched != null) {
            SoundEffectsPlayer.playBarcodeScannerBeep()
            addProductToCart(matched, playClickSound = false)
            if (closeModal) {
                overlay.update {
                    it.copy(
                        isScannerOpen = false,
                        destination = VyaparDestination.POS
                    )
                }
            }
            emitToast("Scanned: ${matched.name} (+1)")
        } else {
            emitToast("No item found for barcode: $clean")
        }
    }

    fun finalizeInvoice(
        context: Context,
        paymentMode: PaymentMode,
        cashPaid: Double,
        upiPaid: Double,
        upiRefId: String,
        dueDays: Int?
    ) {
        val state = uiState.value
        val draft = state.posDraft
        if (draft.items.isEmpty()) {
            emitToast("Add at least one item before generating bill.")
            return
        }
        val selectedParty = state.parties.firstOrNull { it.id == draft.selectedPartyId }
        val customerState = selectedParty?.state ?: draft.walkInState.ifBlank { state.settings.state }
        val tax = TaxEngine.calculateInvoice(
            items = draft.items,
            invoiceType = draft.invoiceType,
            shopState = state.settings.state,
            customerState = customerState,
            enableRoundOff = draft.enableRoundOff
        )

        val totalPaid: Double
        val finalCash: Double
        val finalUpi: Double
        when (paymentMode) {
            PaymentMode.CASH -> {
                finalCash = tax.grandTotal
                finalUpi = 0.0
                totalPaid = tax.grandTotal
            }
            PaymentMode.UPI -> {
                finalCash = 0.0
                finalUpi = tax.grandTotal
                totalPaid = tax.grandTotal
            }
            PaymentMode.UDHAAR -> {
                finalCash = 0.0
                finalUpi = 0.0
                totalPaid = 0.0
            }
            PaymentMode.SPLIT -> {
                finalCash = cashPaid.coerceAtLeast(0.0)
                finalUpi = upiPaid.coerceAtLeast(0.0)
                totalPaid = (finalCash + finalUpi).coerceAtMost(tax.grandTotal)
            }
        }
        val udhaarDue = (tax.grandTotal - totalPaid).coerceAtLeast(0.0)
        val status = when {
            udhaarDue <= 0.01 -> PaymentStatus.PAID
            totalPaid <= 0.01 -> PaymentStatus.UDHAAR
            else -> PaymentStatus.PARTIAL
        }

        val number = when {
            draft.isPurchaseMode -> "PUR-${System.currentTimeMillis().toString().takeLast(4)}"
            draft.invoiceType == InvoiceType.ESTIMATE -> "${state.settings.quotationPrefix}${state.settings.nextQuotationNumber}"
            else -> "${state.settings.invoicePrefix}${state.settings.nextInvoiceNumber}"
        }

        val now = System.currentTimeMillis()
        val invoice = Invoice(
            id = "inv_${UUID.randomUUID().toString().take(8)}",
            invoiceNumber = number,
            type = draft.invoiceType,
            dateMillis = now,
            dueDateMillis = if (udhaarDue > 0.0) {
                now + TimeUnit.DAYS.toMillis((dueDays ?: state.settings.defaultDueDays).toLong())
            } else null,
            partyId = selectedParty?.id,
            partyName = selectedParty?.name ?: draft.walkInName.ifBlank { "Walk-in Customer (Cash Sale)" },
            partyPhone = selectedParty?.phone ?: draft.walkInPhone,
            partyGstin = selectedParty?.gstin ?: "",
            partyState = customerState,
            previousUdhaarSnapshot = selectedParty?.balance?.coerceAtLeast(0.0) ?: 0.0,
            items = draft.items,
            subtotal = tax.subtotal,
            totalDiscount = tax.totalDiscount,
            taxableAmount = tax.taxableAmount,
            cgstAmount = tax.cgstAmount,
            sgstAmount = tax.sgstAmount,
            igstAmount = tax.igstAmount,
            roundOff = tax.roundOff,
            grandTotal = tax.grandTotal,
            paidAmount = totalPaid,
            cashPaid = finalCash,
            upiPaid = finalUpi,
            udhaarAmount = udhaarDue,
            paymentMode = paymentMode,
            paymentStatus = status,
            upiRefId = upiRefId,
            eWayBillNo = draft.eWayBillNo,
            vehicleNo = draft.vehicleNo,
            transporterName = draft.transporterName,
            lrNo = draft.lrNo,
            isPurchase = draft.isPurchaseMode
        )

        // Detect newly low-stock items for immediate alert feedback
        val newlyLow = if (!draft.isPurchaseMode && draft.invoiceType != InvoiceType.ESTIMATE) {
            val map = state.products.associateBy { it.id }
            draft.items.mapNotNull { line ->
                val p = line.productId?.let { map[it] } ?: return@mapNotNull null
                val after = (p.stockQty - line.quantity).coerceAtLeast(0.0)
                if (after <= p.lowStockThreshold) p.name else null
            }
        } else emptyList()

        viewModelScope.launch {
            repository.commitInvoice(
                invoice = invoice,
                currentProducts = state.products,
                selectedParty = selectedParty,
                currentSettings = state.settings
            )
            overlay.update {
                it.copy(
                    posDraft = PosDraftState(walkInState = state.settings.state),
                    previousDestination = VyaparDestination.DASHBOARD,
                    destination = VyaparDestination.INVOICE_DETAIL,
                    activeDetailInvoiceId = invoice.id
                )
            }
            if (newlyLow.isNotEmpty()) {
                emitToast("Bill saved • Low Stock Alert: ${newlyLow.first()}")
            } else {
                emitToast("Saved ${invoice.invoiceNumber} (${invoice.paymentStatus.badge})")
            }
            if (state.settings.autoSendBillWhatsApp && invoice.partyPhone.isNotBlank()) {
                WhatsAppService.sendWhatsAppInvoice(context, invoice, state.settings)
            }
        }
    }

    // --- Inventory Actions ---

    fun saveProduct(product: Product) {
        viewModelScope.launch {
            repository.saveProduct(product)
            emitToast("Saved item: ${product.name}")
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            emitToast("Item deleted")
        }
    }

    fun adjustStock(product: Product, delta: Double) {
        viewModelScope.launch {
            repository.adjustProductStock(product, delta)
            if (delta > 0) {
                emitToast("Restocked ${product.name} (+${delta.toInt()} ${product.unit})")
            }
        }
    }

    fun quickRestock(product: Product) {
        val addAmount = (product.lowStockThreshold * 2.0 - product.stockQty).coerceAtLeast(10.0)
        adjustStock(product, addAmount)
    }

    // --- Party & Khata Actions ---

    fun saveParty(party: Party, selectInPos: Boolean = false) {
        viewModelScope.launch {
            repository.saveParty(party)
            if (selectInPos) {
                overlay.update {
                    it.copy(posDraft = it.posDraft.copy(selectedPartyId = party.id))
                }
            }
            emitToast("Saved ${party.name}")
        }
    }

    fun recordJamaPayment(
        context: Context,
        party: Party,
        amount: Double,
        mode: PaymentMode,
        isReceived: Boolean,
        note: String,
        referenceId: String
    ) {
        if (amount <= 0.0) return
        val record = PaymentRecord(
            id = "pay_${UUID.randomUUID().toString().take(8)}",
            partyId = party.id,
            partyName = party.name,
            amount = amount,
            mode = mode,
            isReceived = isReceived,
            note = note.ifBlank { if (isReceived) "Udhaar Jama Received" else "Supplier Payment" },
            referenceId = referenceId,
            dateMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.recordPayment(party, record)
            emitToast(if (isReceived) "Jama ₹${amount.toInt()} recorded for ${party.name}" else "Paid ₹${amount.toInt()} to ${party.name}")
            val settings = uiState.value.settings
            if (isReceived && settings.autoSendJamaReceipt && party.phone.isNotBlank()) {
                val updatedParty = party.copy(balance = party.balance - amount)
                WhatsAppService.sendLedgerStatement(context, updatedParty, 1, settings)
            }
        }
    }

    // --- Expenses ---

    fun addExpense(title: String, category: String, amount: Double, mode: PaymentMode, note: String) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            repository.saveExpense(
                Expense(
                    id = "exp_${UUID.randomUUID().toString().take(8)}",
                    title = title.trim(),
                    category = category,
                    amount = amount,
                    mode = mode,
                    dateMillis = System.currentTimeMillis(),
                    note = note.trim()
                )
            )
            overlay.update { it.copy(isQuickExpenseOpen = false) }
            emitToast("Expense recorded: $title")
        }
    }

    // --- Settings & WhatsApp ---

    fun saveSettings(updated: ShopSettings) {
        viewModelScope.launch {
            repository.saveSettings(updated)
            emitToast("Settings saved")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            overlay.update { LocalUiOverlay() }
            emitToast("Kirana demo data restored")
        }
    }

    fun sendInvoiceOnWhatsApp(context: Context, invoice: Invoice) {
        viewModelScope.launch {
            val res = WhatsAppService.sendWhatsAppInvoice(context, invoice, uiState.value.settings)
            emitToast(res.message)
        }
    }

    fun sendUdhaarReminderOnWhatsApp(context: Context, party: Party) {
        viewModelScope.launch {
            val res = WhatsAppService.sendUdhaarReminder(context, party, uiState.value.settings)
            emitToast(res.message)
        }
    }

    fun sendLedgerStatementOnWhatsApp(context: Context, party: Party, entryCount: Int) {
        viewModelScope.launch {
            val res = WhatsAppService.sendLedgerStatement(context, party, entryCount, uiState.value.settings)
            emitToast(res.message)
        }
    }

    fun sendBulkUdhaarReminders(context: Context) {
        val overdue = uiState.value.parties.filter { it.type == PartyType.CUSTOMER && it.balance > 0.0 }
        if (overdue.isEmpty()) {
            emitToast("No pending Udhaar customers!")
            return
        }
        viewModelScope.launch {
            val settings = uiState.value.settings
            if (settings.waPhoneNumberId.isNotBlank() && settings.waAccessToken.isNotBlank()) {
                var sent = 0
                overdue.forEach { p ->
                    if (WhatsAppService.sendUdhaarReminder(context, p, settings).success) sent++
                }
                emitToast("Sent WhatsApp reminders to $sent/${overdue.size} customers")
            } else {
                val res = WhatsAppService.sendUdhaarReminder(context, overdue.first(), settings)
                emitToast("${overdue.size} due customers • ${res.message}")
            }
        }
    }

    fun testWhatsAppCloudApi() {
        viewModelScope.launch {
            val res = WhatsAppService.testApiConnection(uiState.value.settings)
            emitToast(res.message)
        }
    }

    private fun emitToast(msg: String) {
        _toastMessages.tryEmit(msg)
    }

    private fun filterInvoicesByRange(
        invoices: List<Invoice>,
        filter: HomeDateFilter,
        customDateMillis: Long?
    ): List<Invoice> {
        val cal = Calendar.getInstance()
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endOfToday = startOfToday + TimeUnit.DAYS.toMillis(1) - 1L

        return when (filter) {
            HomeDateFilter.TODAY -> invoices.filter { it.dateMillis in startOfToday..endOfToday }
            HomeDateFilter.YESTERDAY -> {
                val yStart = startOfToday - TimeUnit.DAYS.toMillis(1)
                val yEnd = startOfToday - 1L
                invoices.filter { it.dateMillis in yStart..yEnd }
            }
            HomeDateFilter.THIS_WEEK -> {
                val wStart = startOfToday - TimeUnit.DAYS.toMillis(6)
                invoices.filter { it.dateMillis >= wStart }
            }
            HomeDateFilter.THIS_MONTH -> {
                val mStart = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                invoices.filter { it.dateMillis >= mStart }
            }
            HomeDateFilter.CUSTOM_DATE -> {
                val target = customDateMillis ?: startOfToday
                cal.timeInMillis = target
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val cStart = cal.timeInMillis
                val cEnd = cStart + TimeUnit.DAYS.toMillis(1) - 1L
                invoices.filter { it.dateMillis in cStart..cEnd }
            }
        }
    }

    private fun computeKpis(
        settings: ShopSettings,
        products: List<Product>,
        parties: List<Party>,
        allInvoices: List<Invoice>,
        filteredHomeInvoices: List<Invoice>,
        payments: List<PaymentRecord>,
        expenses: List<Expense>
    ): DashboardKpis {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val salesAll = allInvoices.filter { !it.isPurchase && it.type != InvoiceType.ESTIMATE }
        val salesFiltered = filteredHomeInvoices.filter { !it.isPurchase && it.type != InvoiceType.ESTIMATE }

        val todaySales = salesAll.filter { it.dateMillis >= startOfToday }.sumOf { it.grandTotal }
        val totalUdhaar = parties.filter { it.balance > 0.0 }.sumOf { it.balance }
        val totalToPay = parties.filter { it.balance < 0.0 }.sumOf { abs(it.balance) }

        val totalCashIn = payments.filter { it.isReceived }.sumOf { it.amount }
        val totalCashOut = payments.filter { !it.isReceived }.sumOf { it.amount } + expenses.sumOf { it.amount }
        val cashAndBank = (settings.openingCashInHand + settings.openingBankBalance + totalCashIn - totalCashOut)
            .coerceAtLeast(0.0)

        val grossRevenue = salesAll.sumOf { it.taxableAmount }
        val cogs = salesAll.sumOf { inv -> inv.items.sumOf { it.purchaseRate * it.quantity } }
        val netProfit = grossRevenue - cogs - expenses.sumOf { it.amount }

        return DashboardKpis(
            filteredSalesTotal = salesFiltered.sumOf { it.grandTotal },
            filteredInvoiceCount = salesFiltered.size,
            todaySales = todaySales,
            totalMarketUdhaar = totalUdhaar,
            totalToPaySuppliers = totalToPay,
            cashAndBankBalance = cashAndBank,
            estimatedNetProfit = netProfit,
            lowStockCount = products.count { it.isLowStock }
        )
    }

    private fun computeTrend(
        invoices: List<Invoice>,
        payments: List<PaymentRecord>,
        days: Int
    ): List<DailyTrendPoint> {
        val bucketCount = if (days <= 7) 7 else 6
        val bucketSpanDays = if (days <= 7) 1 else 5
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val endMillis = cal.timeInMillis
        val salesOnly = invoices.filter { !it.isPurchase && it.type != InvoiceType.ESTIMATE }
        val receivedOnly = payments.filter { it.isReceived }

        return (bucketCount - 1 downTo 0).map { offset ->
            val bucketEnd = endMillis - TimeUnit.DAYS.toMillis((offset * bucketSpanDays).toLong())
            val bucketStart = bucketEnd - TimeUnit.DAYS.toMillis(bucketSpanDays.toLong()) + 1L
            val sales = salesOnly.filter { it.dateMillis in bucketStart..bucketEnd }.sumOf { it.grandTotal }
            val coll = receivedOnly.filter { it.dateMillis in bucketStart..bucketEnd }.sumOf { it.amount }
            DailyTrendPoint(com.example.data.model.Formatters.dayLabel(bucketEnd), sales, coll)
        }
    }

    private data class DbBundle(
        val settings: ShopSettings,
        val products: List<Product>,
        val parties: List<Party>,
        val invoices: List<Invoice>,
        val payments: List<PaymentRecord>
    )
}

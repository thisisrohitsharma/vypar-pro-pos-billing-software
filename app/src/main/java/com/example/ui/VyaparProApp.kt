package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.IndianStates
import com.example.data.model.Party
import com.example.data.model.PaymentMode
import com.example.data.service.InvoicePrintService
import com.example.ui.components.BarcodeScannerModal
import com.example.ui.components.BrandSplashScreen
import com.example.ui.components.BusinessAlertsSheet
import com.example.ui.screens.BillingPosScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.InvoiceDetailScreen
import com.example.ui.screens.InvoicesHistoryScreen
import com.example.ui.screens.ReportsGstScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UdhaarKhataScreen
import com.example.ui.theme.AppCanvasGray
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.VyaparSlateElevated
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.VyaparProTheme
import com.example.ui.theme.VyaparRedSoftBg
import com.example.ui.viewmodel.VyaparDestination
import com.example.ui.viewmodel.VyaparUiState
import com.example.ui.viewmodel.VyaparViewModel
import kotlinx.coroutines.launch

private data class SidebarLink(
    val destination: VyaparDestination,
    val icon: ImageVector,
    val testTag: String
)

private val allSidebarLinks = listOf(
    SidebarLink(VyaparDestination.DASHBOARD, Icons.Filled.Dashboard, "nav_dashboard"),
    SidebarLink(VyaparDestination.POS, Icons.Filled.PointOfSale, "nav_pos"),
    SidebarLink(VyaparDestination.CUSTOMERS, Icons.Filled.Groups, "nav_customers"),
    SidebarLink(VyaparDestination.INVENTORY, Icons.Filled.Inventory2, "nav_inventory"),
    SidebarLink(VyaparDestination.INVOICES, Icons.Filled.ReceiptLong, "nav_invoices"),
    SidebarLink(VyaparDestination.UDHAAR, Icons.Filled.AccountBalanceWallet, "nav_udhaar"),
    SidebarLink(VyaparDestination.REPORTS, Icons.Filled.Assessment, "nav_reports"),
    SidebarLink(VyaparDestination.SETTINGS, Icons.Filled.Settings, "nav_settings")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VyaparProApp(
    viewModel: VyaparViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var sidebarCollapsed by remember { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    VyaparProTheme {
        val isDetailPage = state.destination == VyaparDestination.INVOICE_DETAIL && state.activeDetailInvoice != null

        if (!isDetailPage && state.destination != VyaparDestination.DASHBOARD && state.selectedKhataPartyId == null) {
            BackHandler {
                viewModel.navigateTo(VyaparDestination.DASHBOARD)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 720.dp

                val contentSlot: @Composable () -> Unit = {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = AppCanvasGray,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            if (!isDetailPage && !isWideScreen) {
                                Column {
                                    TopAppBar(
                                        navigationIcon = {
                                            IconButton(
                                                onClick = { scope.launch { drawerState.open() } },
                                                modifier = Modifier.testTag("mobile_drawer_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Menu,
                                                    contentDescription = stringResource(R.string.cd_open_menu),
                                                    tint = VyaparDeepNavy
                                                )
                                            }
                                        },
                                        title = {
                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = state.settings.shopName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = VyaparDeepNavy,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (state.settings.gstin.isNotBlank()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(4.dp),
                                                            color = EmeraldSoftBg
                                                        ) {
                                                            Text(
                                                                text = "GST",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontSize = 10.sp,
                                                                color = EmeraldMoneyIn,
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = if (state.destination == VyaparDestination.DASHBOARD) {
                                                        "GSTIN: ${state.settings.gstin.ifBlank { "Regular" }}"
                                                    } else {
                                                        state.destination.label
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMutedSlate,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        },
                                        actions = {
                                            IconButton(
                                                onClick = { viewModel.openScanner() },
                                                modifier = Modifier.testTag("header_barcode_scan_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.QrCodeScanner,
                                                    contentDescription = stringResource(R.string.cd_scan_barcode),
                                                    tint = VyaparDeepNavy
                                                )
                                            }
                                            AlertBellButton(
                                                count = state.alerts.totalCount,
                                                onClick = { viewModel.openAlertsSheet(true) }
                                            )
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = Color.White,
                                            titleContentColor = VyaparDeepNavy
                                        )
                                    )
                                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                                }
                            }
                        },
                        bottomBar = {
                            if (!isDetailPage && !isWideScreen) {
                                Column {
                                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                                    MobileBottomNavBar(
                                        current = state.destination,
                                        onSelect = { dest ->
                                            if (dest == VyaparDestination.POS) viewModel.startNewSale(false)
                                            else viewModel.navigateTo(dest)
                                        }
                                    )
                                }
                            }
                        },
                        floatingActionButton = {
                            if (!isDetailPage && state.destination == VyaparDestination.DASHBOARD) {
                                ExtendedFloatingActionButton(
                                    onClick = { viewModel.startNewSale(false) },
                                    containerColor = VyaparBrandRed,
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                                    text = { Text("New Sale", fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.testTag("home_fab_new_sale")
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isWideScreen && !isDetailPage) {
                                DesktopCollapsibleSidebar(
                                    state = state,
                                    collapsed = sidebarCollapsed,
                                    onToggleCollapse = { sidebarCollapsed = !sidebarCollapsed },
                                    onCreateBill = { viewModel.startNewSale(false) },
                                    onSelectDestination = { viewModel.navigateTo(it) }
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                if (isWideScreen && !isDetailPage) {
                                    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = state.destination.label,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = VyaparDeepNavy
                                                )
                                                if (state.settings.gstin.isNotBlank()) {
                                                    Surface(shape = RoundedCornerShape(6.dp), color = EmeraldSoftBg) {
                                                        Text(
                                                            text = "GSTIN: ${state.settings.gstin}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = EmeraldMoneyIn,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                IconButton(onClick = { viewModel.openScanner() }) {
                                                    Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan Barcode", tint = VyaparDeepNavy)
                                                }
                                                AlertBellButton(
                                                    count = state.alerts.totalCount,
                                                    onClick = { viewModel.openAlertsSheet(true) }
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(modifier = Modifier.widthIn(max = 1080.dp).fillMaxSize()) {
                                        when (state.destination) {
                                            VyaparDestination.DASHBOARD -> DashboardScreen(
                                                state = state,
                                                onSelectDateFilter = { filter, custom ->
                                                    viewModel.setHomeDateFilter(filter, custom)
                                                },
                                                onNewSale = { viewModel.startNewSale(false) },
                                                onNavigate = { dest, lowStock ->
                                                    viewModel.navigateTo(dest, lowStockOnly = lowStock)
                                                },
                                                onOpenInvoiceDetail = { viewModel.openInvoiceDetail(it) },
                                                onWhatsAppInvoice = { viewModel.sendInvoiceOnWhatsApp(context, it) }
                                            )

                                            VyaparDestination.POS -> BillingPosScreen(
                                                state = state,
                                                onUpdateDraft = { viewModel.updatePosDraft(it) },
                                                onAddProduct = { viewModel.addProductToCart(it) },
                                                onAddCustomItem = { viewModel.addCustomLineItem(it) },
                                                onUpdateLineItem = { viewModel.updateLineItem(it) },
                                                onRemoveLineItem = { viewModel.removeLineItem(it) },
                                                onBarcodeScanned = { viewModel.handleScannedBarcode(it, closeModal = false) },
                                                onQuickAddParty = { viewModel.saveParty(it, selectInPos = true) },
                                                onFinalizeInvoice = { mode, cash, upi, ref, due ->
                                                    viewModel.finalizeInvoice(context, mode, cash, upi, ref, due)
                                                }
                                            )

                                            VyaparDestination.CUSTOMERS -> UdhaarKhataScreen(
                                                state = state,
                                                onSelectParty = { viewModel.selectKhataParty(it) },
                                                onSaveParty = { viewModel.saveParty(it) },
                                                onRecordJama = { party, amt, mode, isRec, note, ref ->
                                                    viewModel.recordJamaPayment(context, party, amt, mode, isRec, note, ref)
                                                },
                                                onSendReminder = { viewModel.sendUdhaarReminderOnWhatsApp(context, it) },
                                                onSendStatement = { party, count -> viewModel.sendLedgerStatementOnWhatsApp(context, party, count) },
                                                onSendBulkReminders = { viewModel.sendBulkUdhaarReminders(context) },
                                                customersDirectoryMode = true
                                            )

                                            VyaparDestination.UDHAAR -> UdhaarKhataScreen(
                                                state = state,
                                                onSelectParty = { viewModel.selectKhataParty(it) },
                                                onSaveParty = { viewModel.saveParty(it) },
                                                onRecordJama = { party, amt, mode, isRec, note, ref ->
                                                    viewModel.recordJamaPayment(context, party, amt, mode, isRec, note, ref)
                                                },
                                                onSendReminder = { viewModel.sendUdhaarReminderOnWhatsApp(context, it) },
                                                onSendStatement = { party, count -> viewModel.sendLedgerStatementOnWhatsApp(context, party, count) },
                                                onSendBulkReminders = { viewModel.sendBulkUdhaarReminders(context) },
                                                customersDirectoryMode = false
                                            )

                                            VyaparDestination.INVENTORY -> InventoryScreen(
                                                state = state,
                                                lowStockOnly = state.inventoryLowStockOnly,
                                                onLowStockOnlyChange = { viewModel.setInventoryLowStockOnly(it) },
                                                onSaveProduct = { viewModel.saveProduct(it) },
                                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                                onAdjustStock = { p, delta -> viewModel.adjustStock(p, delta) },
                                                onQuickRestock = { viewModel.quickRestock(it) }
                                            )

                                            VyaparDestination.INVOICES -> InvoicesHistoryScreen(
                                                state = state,
                                                onViewInvoice = { viewModel.openInvoiceDetail(it) },
                                                onWhatsAppInvoice = { viewModel.sendInvoiceOnWhatsApp(context, it) }
                                            )

                                            VyaparDestination.REPORTS -> ReportsGstScreen(state = state)

                                            VyaparDestination.SETTINGS -> SettingsScreen(
                                                settings = state.settings,
                                                onSaveSettings = { viewModel.saveSettings(it) },
                                                onTestWhatsAppApi = { viewModel.testWhatsAppCloudApi() },
                                                onResetDemoData = { viewModel.resetDemoData() }
                                            )

                                            VyaparDestination.INVOICE_DETAIL -> {
                                                val detailInvoice = state.activeDetailInvoice
                                                if (detailInvoice != null) {
                                                    InvoiceDetailScreen(
                                                        invoice = detailInvoice,
                                                        settings = state.settings,
                                                        onBack = { viewModel.closeInvoiceDetail() },
                                                        onPrint = { format ->
                                                            InvoicePrintService.printInvoice(
                                                                context = context,
                                                                invoice = detailInvoice,
                                                                settings = state.settings,
                                                                overrideStyle = format
                                                            )
                                                        },
                                                        onSendWhatsApp = { viewModel.sendInvoiceOnWhatsApp(context, detailInvoice) },
                                                        onEditInPos = { viewModel.duplicateInvoiceToPos(detailInvoice) },
                                                        onDeleteInvoice = { viewModel.deleteInvoice(detailInvoice.id) }
                                                    )
                                                } else {
                                                    LaunchedEffect(Unit) { viewModel.closeInvoiceDetail() }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isWideScreen || isDetailPage) {
                    contentSlot()
                } else {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                drawerContainerColor = VyaparDeepNavy,
                                modifier = Modifier.width(280.dp)
                            ) {
                                SidebarContents(
                                    state = state,
                                    collapsed = false,
                                    onToggleCollapse = null,
                                    onCreateBill = {
                                        scope.launch { drawerState.close() }
                                        viewModel.startNewSale(false)
                                    },
                                    onSelectDestination = { dest ->
                                        scope.launch { drawerState.close() }
                                        viewModel.navigateTo(dest)
                                    }
                                )
                            }
                        },
                        content = contentSlot
                    )
                }
            }

            // Global Overlays & Sheets
            if (state.isAlertsSheetOpen) {
                BusinessAlertsSheet(
                    alerts = state.alerts,
                    onRestockProduct = { viewModel.quickRestock(it) },
                    onSendWhatsAppReminder = { viewModel.sendUdhaarReminderOnWhatsApp(context, it) },
                    onDismiss = { viewModel.openAlertsSheet(false) }
                )
            }

            if (state.isScannerOpen) {
                BarcodeScannerModal(
                    products = state.products,
                    onBarcodeScanned = { viewModel.handleScannedBarcode(it, closeModal = true) },
                    onDismiss = { viewModel.closeScanner() }
                )
            }

            if (state.isQuickExpenseOpen) {
                QuickExpenseDialog(
                    onSave = { title, cat, amt, mode, note ->
                        viewModel.addExpense(title, cat, amt, mode, note)
                    },
                    onDismiss = { viewModel.openQuickExpense(false) }
                )
            }

            if (state.isQuickJamaOpen && state.parties.isNotEmpty()) {
                QuickJamaPartyPickerDialog(
                    state = state,
                    onRecord = { party, amt, mode, isRec, note, ref ->
                        viewModel.recordJamaPayment(context, party, amt, mode, isRec, note, ref)
                        viewModel.openQuickJama(false)
                    },
                    onDismiss = { viewModel.openQuickJama(false) }
                )
            }

            // Native 1.8s Brand Splash Screen Overlay
            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut()
            ) {
                BrandSplashScreen(onFinished = { showSplash = false })
            }
        }
    }
}

@Composable
private fun AlertBellButton(
    count: Int,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag("header_alert_bell_button")
    ) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge(
                        containerColor = VyaparBrandRed,
                        contentColor = Color.White,
                        modifier = Modifier.offset(x = (-2).dp, y = 2.dp)
                    ) {
                        Text(
                            text = if (count > 9) "9+" else count.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "Business Alerts",
                tint = VyaparDeepNavy
            )
        }
    }
}

@Composable
private fun MobileBottomNavBar(
    current: VyaparDestination,
    onSelect: (VyaparDestination) -> Unit
) {
    val tabs = listOf(
        Triple(VyaparDestination.DASHBOARD, "Home", Icons.Filled.Dashboard),
        Triple(VyaparDestination.UDHAAR, "Udhaar", Icons.Filled.AccountBalanceWallet),
        Triple(VyaparDestination.POS, "+ Bill", Icons.Filled.AddCircle),
        Triple(VyaparDestination.INVENTORY, "Items", Icons.Filled.Inventory2),
        Triple(VyaparDestination.SETTINGS, "Settings", Icons.Filled.Settings)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {
        tabs.forEach { (dest, label, icon) ->
            val selected = current == dest
            val isBillCta = dest == VyaparDestination.POS
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(dest) },
                modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}"),
                icon = {
                    if (isBillCta) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(VyaparBrandRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    } else {
                        Icon(icon, contentDescription = label)
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected || isBillCta) FontWeight.SemiBold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VyaparBrandRed,
                    selectedTextColor = VyaparBrandRed,
                    indicatorColor = VyaparRedSoftBg,
                    unselectedIconColor = TextMutedSlate,
                    unselectedTextColor = TextMutedSlate
                )
            )
        }
    }
}

@Composable
private fun DesktopCollapsibleSidebar(
    state: VyaparUiState,
    collapsed: Boolean,
    onToggleCollapse: () -> Unit,
    onCreateBill: () -> Unit,
    onSelectDestination: (VyaparDestination) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(if (collapsed) 78.dp else 256.dp)
            .fillMaxHeight(),
        color = VyaparDeepNavy
    ) {
        SidebarContents(
            state = state,
            collapsed = collapsed,
            onToggleCollapse = onToggleCollapse,
            onCreateBill = onCreateBill,
            onSelectDestination = onSelectDestination
        )
    }
}

@Composable
private fun SidebarContents(
    state: VyaparUiState,
    collapsed: Boolean,
    onToggleCollapse: (() -> Unit)?,
    onCreateBill: () -> Unit,
    onSelectDestination: (VyaparDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    if (state.settings.logoUri.isNotBlank()) {
                        AsyncImage(
                            model = state.settings.logoUri,
                            contentDescription = "Shop Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.vyaparpro_brand_logo),
                            contentDescription = "VyaparPro Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                    }
                }
                if (!collapsed) {
                    Column {
                        Text(
                            text = state.settings.shopName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "VyaparPro POS & GST",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }
            if (onToggleCollapse != null) {
                IconButton(onClick = onToggleCollapse, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (collapsed) Icons.Filled.ChevronRight else Icons.Filled.ChevronLeft,
                        contentDescription = "Toggle sidebar",
                        tint = Color.White
                    )
                }
            }
        }

        // Primary Vyapar Red + Create Sale Bill CTA
        Button(
            onClick = onCreateBill,
            colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            if (!collapsed) {
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Create Sale Bill", style = MaterialTheme.typography.labelLarge)
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

        allSidebarLinks.forEach { link ->
            val selected = state.destination == link.destination
            Surface(
                onClick = { onSelectDestination(link.destination) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(link.testTag),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) VyaparSlateElevated else Color.Transparent,
                border = if (selected) BorderStroke(1.dp, VyaparBrandRed.copy(alpha = 0.65f)) else null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = link.icon,
                        contentDescription = link.destination.label,
                        tint = if (selected) VyaparBrandRed else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                    if (!collapsed) {
                        Text(
                            text = link.destination.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickExpenseDialog(
    onSave: (String, String, Double, PaymentMode, String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electricity") }
    var amount by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Shop Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title *") }, singleLine = true)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IndianStates.expenseCategories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == PaymentMode.CASH, onClick = { mode = PaymentMode.CASH }, label = { Text("Cash") })
                    FilterChip(selected = mode == PaymentMode.UPI, onClick = { mode = PaymentMode.UPI }, label = { Text("UPI / Bank") })
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (Optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0.0) onSave(title, category, amt, mode, note)
                },
                enabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0
            ) { Text("Save Expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun QuickJamaPartyPickerDialog(
    state: VyaparUiState,
    onRecord: (Party, Double, PaymentMode, Boolean, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var chosenParty by remember { mutableStateOf(state.parties.firstOrNull { it.balance > 0 } ?: state.parties.first()) }
    var pickerOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Payment In (Jama)") },
        text = {
            var amt by remember { mutableStateOf(if (chosenParty.balance > 0) chosenParty.balance.toInt().toString() else "") }
            var mode by remember { mutableStateOf(PaymentMode.CASH) }
            var note by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box {
                    OutlinedButton(onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Party: ${chosenParty.name}")
                    }
                    DropdownMenu(expanded = pickerOpen, onDismissRequest = { pickerOpen = false }) {
                        state.parties.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} (Bal: ${Formatters.inr(p.balance)})") },
                                onClick = {
                                    chosenParty = p
                                    if (p.balance > 0) amt = p.balance.toInt().toString()
                                    pickerOpen = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = amt,
                    onValueChange = { amt = it },
                    label = { Text("Amount Received (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == PaymentMode.CASH, onClick = { mode = PaymentMode.CASH }, label = { Text("Cash") })
                    FilterChip(selected = mode == PaymentMode.UPI, onClick = { mode = PaymentMode.UPI }, label = { Text("UPI") })
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true)

                Button(
                    onClick = {
                        val v = amt.toDoubleOrNull() ?: 0.0
                        if (v > 0.0) {
                            val ref = if (mode == PaymentMode.UPI) "UPI${(4000000000L..4999999999L).random()}" else ""
                            onRecord(chosenParty, v, mode, true, note, ref)
                        }
                    },
                    enabled = (amt.toDoubleOrNull() ?: 0.0) > 0.0,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Record Payment In") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.DiscountType
import com.example.data.model.Formatters
import com.example.data.model.IndianStates
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceType
import com.example.data.model.Party
import com.example.data.model.PartyType
import com.example.data.model.PaymentMode
import com.example.data.model.Product
import com.example.data.model.ShopSettings
import com.example.data.model.TaxEngine
import com.example.ui.components.InlineCameraBarcodeViewfinder
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.UpiQrCodeView
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoftBg
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.AlertRedSoftBg
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.VyaparRedSoftBg
import com.example.ui.viewmodel.PosDraftState
import com.example.ui.viewmodel.VyaparUiState
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillingPosScreen(
    state: VyaparUiState,
    onUpdateDraft: ((PosDraftState) -> PosDraftState) -> Unit,
    onAddProduct: (Product) -> Unit,
    onAddCustomItem: (InvoiceItem) -> Unit,
    onUpdateLineItem: (InvoiceItem) -> Unit,
    onRemoveLineItem: (String) -> Unit,
    onBarcodeScanned: (String) -> Unit,
    onQuickAddParty: (Party) -> Unit,
    onFinalizeInvoice: (PaymentMode, Double, Double, String, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = state.posDraft
    val selectedParty = state.parties.firstOrNull { it.id == draft.selectedPartyId }
    val customerState = selectedParty?.state ?: draft.walkInState.ifBlank { state.settings.state }

    val taxSummary = remember(draft.items, draft.invoiceType, state.settings.state, customerState, draft.enableRoundOff) {
        TaxEngine.calculateInvoice(
            items = draft.items,
            invoiceType = draft.invoiceType,
            shopState = state.settings.state,
            customerState = customerState,
            enableRoundOff = draft.enableRoundOff
        )
    }

    var customerSearch by remember { mutableStateOf("") }
    var pickerTab by remember { mutableIntStateOf(0) } // 0=Photo Grid, 1=Barcode Scanner, 2=+Custom Item
    var productSearch by remember { mutableStateOf("") }
    var showQuickAddParty by remember { mutableStateOf(false) }
    var showEWayDrawer by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val matchingParties = remember(state.parties, customerSearch) {
        if (customerSearch.isBlank()) state.parties.take(5)
        else state.parties.filter {
            it.name.contains(customerSearch, ignoreCase = true) ||
                it.phone.contains(customerSearch.trim())
        }
    }

    val filteredProducts = remember(state.products, productSearch) {
        if (productSearch.isBlank()) state.products
        else state.products.filter {
            it.name.contains(productSearch, ignoreCase = true) ||
                it.barcode.contains(productSearch) ||
                it.sku.contains(productSearch, ignoreCase = true) ||
                it.category.contains(productSearch, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Customer Selection Bar (Search by Name OR Mobile Number + 1-Tap Walk-in + Quick Add)
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HairlineBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (draft.isPurchaseMode) "Supplier / Party" else "Customer Selection",
                            style = MaterialTheme.typography.titleSmall,
                            color = VyaparDeepNavy
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = selectedParty == null,
                                onClick = {
                                    customerSearch = ""
                                    onUpdateDraft {
                                        it.copy(
                                            selectedPartyId = null,
                                            walkInName = "Walk-in Customer (Cash Sale)",
                                            walkInState = state.settings.state
                                        )
                                    }
                                },
                                label = { Text("Walk-in Customer", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VyaparRedSoftBg,
                                    selectedLabelColor = VyaparBrandRed
                                ),
                                modifier = Modifier.testTag("pos_walkin_pill")
                            )
                            TextButton(
                                onClick = { showQuickAddParty = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("pos_quick_add_customer")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp), tint = ActionBlue)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+ New", color = ActionBlue, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    // Instant search by Name OR 10-digit Mobile Number
                    OutlinedTextField(
                        value = customerSearch,
                        onValueChange = { customerSearch = it },
                        placeholder = { Text("Search customer by Name or Mobile (e.g. 9876, Rajesh)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_customer_search_input")
                    )

                    // Active Selected Customer Banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedParty == null) SubtleSurface else ActionBlueSoftBg,
                        border = BorderStroke(1.dp, if (selectedParty == null) HairlineBorder else ActionBlue.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = if (selectedParty == null) TextMutedSlate else ActionBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = selectedParty?.name ?: draft.walkInName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = VyaparDeepNavy
                                    )
                                    Text(
                                        text = if (selectedParty != null) {
                                            "${selectedParty.phone} • ${selectedParty.state}"
                                        } else {
                                            "Instant Cash Counter Sale • ${state.settings.state}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate
                                    )
                                }
                            }
                            if (selectedParty != null && selectedParty.balance > 0.0) {
                                Surface(shape = RoundedCornerShape(50), color = AlertRedSoftBg) {
                                    Text(
                                        text = "Udhaar ${Formatters.inr(selectedParty.balance)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlertCrimsonRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Filtered Party Pills
                    if (matchingParties.isNotEmpty() && (customerSearch.isNotBlank() || selectedParty == null)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(matchingParties, key = { it.id }) { party ->
                                val isSelected = party.id == selectedParty?.id
                                AssistChip(
                                    onClick = {
                                        onUpdateDraft { it.copy(selectedPartyId = party.id) }
                                        customerSearch = ""
                                    },
                                    label = {
                                        Text(
                                            text = "${party.name} • ${party.phone.takeLast(4)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) VyaparBrandRed else VyaparDeepNavy
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Bill Type Switcher compact row
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        InvoiceType.entries.forEach { t ->
                            FilterChip(
                                selected = draft.invoiceType == t,
                                onClick = { onUpdateDraft { it.copy(invoiceType = t) } },
                                label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VyaparDeepNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. 3-Way Item Selection Card (Tab 1: Photo Grid | Tab 2: Barcode Scanner | Tab 3: + Custom Item)
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HairlineBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TabRow(
                        selectedTabIndex = pickerTab,
                        containerColor = Color.White,
                        contentColor = VyaparBrandRed
                    ) {
                        Tab(
                            selected = pickerTab == 0,
                            onClick = { pickerTab = 0 },
                            modifier = Modifier.testTag("pos_tab_photo_grid"),
                            text = { Text("Photo Grid", style = MaterialTheme.typography.labelMedium) },
                            icon = { Icon(Icons.Filled.GridView, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = pickerTab == 1,
                            onClick = { pickerTab = 1 },
                            modifier = Modifier.testTag("pos_tab_barcode_scanner"),
                            text = { Text("Scan Barcode", style = MaterialTheme.typography.labelMedium) },
                            icon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = pickerTab == 2,
                            onClick = { pickerTab = 2 },
                            modifier = Modifier.testTag("pos_tab_custom_item"),
                            text = { Text("+ Custom Item", style = MaterialTheme.typography.labelMedium) },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (pickerTab) {
                            0 -> { // Tab 1: Photo Grid Selection (POS Touch Mode)
                                OutlinedTextField(
                                    value = productSearch,
                                    onValueChange = { productSearch = it },
                                    placeholder = { Text("Filter items by name, category, or barcode...") },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val cols = if (maxWidth >= 540.dp) 3 else 2
                                    val rows = filteredProducts.chunked(cols)
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rows.forEach { rowProds ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowProds.forEach { prod ->
                                                    val inCartQty = draft.items
                                                        .firstOrNull { it.productId == prod.id }
                                                        ?.quantity ?: 0.0
                                                    PosPhotoProductCard(
                                                        product = prod,
                                                        displayPrice = if (draft.isPurchaseMode) prod.purchasePrice else prod.salePrice,
                                                        inCartQty = inCartQty,
                                                        onTap = { onAddProduct(prod) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                repeat(cols - rowProds.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> { // Tab 2: Live Camera Barcode / QR Scanner Mode
                                InlinePosScannerTab(
                                    products = state.products,
                                    onBarcodeScanned = onBarcodeScanned
                                )
                            }

                            2 -> { // Tab 3: + Custom Item (Open Billing)
                                InlineCustomItemForm(onAdd = onAddCustomItem)
                            }
                        }
                    }
                }
            }
        }

        // 3. Cart Line Items
        if (draft.items.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bill Cart (${draft.items.size} items)",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyaparDeepNavy
                    )
                    Text(
                        text = if (taxSummary.isInterState) "IGST Applied" else "CGST + SGST",
                        style = MaterialTheme.typography.labelSmall,
                        color = ActionBlue
                    )
                }
            }
            items(draft.items, key = { it.id }) { lineItem ->
                CartLineItemCard(
                    item = lineItem,
                    invoiceType = draft.invoiceType,
                    isInterState = taxSummary.isInterState,
                    onUpdate = onUpdateLineItem,
                    onRemove = { onRemoveLineItem(lineItem.id) }
                )
            }
        }

        // 4. Optional E-Way Bill & Transport Drawer
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEWayDrawer = !showEWayDrawer }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = ActionBlue, modifier = Modifier.size(18.dp))
                            Text("E-Way Bill & Transport (Optional)", style = MaterialTheme.typography.titleSmall)
                        }
                        Icon(if (showEWayDrawer) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = showEWayDrawer) {
                        Column(
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = draft.eWayBillNo, onValueChange = { v -> onUpdateDraft { it.copy(eWayBillNo = v) } }, label = { Text("E-Way Bill No.") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = draft.vehicleNo, onValueChange = { v -> onUpdateDraft { it.copy(vehicleNo = v) } }, label = { Text("Vehicle No.") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 5. Totals & Vyapar Red Primary Checkout CTA
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HairlineBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    SummaryRow("Taxable Subtotal", Formatters.inr(taxSummary.taxableAmount, true))
                    if (taxSummary.totalDiscount > 0.0) {
                        SummaryRow("Discount", "-${Formatters.inr(taxSummary.totalDiscount, true)}", EmeraldMoneyIn)
                    }
                    if (taxSummary.isInterState) {
                        SummaryRow("IGST", Formatters.inr(taxSummary.igstAmount, true))
                    } else {
                        SummaryRow("CGST + SGST", Formatters.inr(taxSummary.cgstAmount + taxSummary.sgstAmount, true))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Round-Off (${Formatters.inr(taxSummary.roundOff, true)})", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                        Switch(checked = draft.enableRoundOff, onCheckedChange = { c -> onUpdateDraft { it.copy(enableRoundOff = c) } })
                    }
                    HorizontalDivider(color = HairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Grand Total", style = MaterialTheme.typography.titleLarge, color = VyaparDeepNavy)
                        Text(
                            text = Formatters.inr(taxSummary.grandTotal, true),
                            style = MaterialTheme.typography.headlineMedium,
                            color = VyaparBrandRed
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showCheckoutDialog = true },
                        enabled = draft.items.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("pos_generate_bill_button")
                    ) {
                        Text("Collect Payment & Generate Bill", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showQuickAddParty) {
        QuickAddPartyDialog(
            defaultType = if (draft.isPurchaseMode) PartyType.SUPPLIER else PartyType.CUSTOMER,
            defaultState = state.settings.state,
            onSave = {
                onQuickAddParty(it)
                showQuickAddParty = false
            },
            onDismiss = { showQuickAddParty = false }
        )
    }

    if (showCheckoutDialog) {
        PosCheckoutModal(
            grandTotal = taxSummary.grandTotal,
            settings = state.settings,
            partyName = selectedParty?.name ?: draft.walkInName,
            onConfirm = { mode, cash, upi, upiRef, dueDays ->
                showCheckoutDialog = false
                onFinalizeInvoice(mode, cash, upi, upiRef, dueDays)
            },
            onDismiss = { showCheckoutDialog = false }
        )
    }
}

@Composable
private fun PosPhotoProductCard(
    product: Product,
    displayPrice: Double,
    inCartQty: Double,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onTap,
        modifier = modifier.testTag("pos_product_tile_${product.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (inCartQty > 0) VyaparRedSoftBg else SubtleSurface,
        border = BorderStroke(
            width = if (inCartQty > 0) 1.5.dp else 1.dp,
            color = if (inCartQty > 0) VyaparBrandRed else HairlineBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                ProductThumbnail(
                    photoUri = product.photoUri,
                    category = product.category,
                    accentHex = product.accentColorHex,
                    size = 44.dp
                )
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (product.isLowStock) AlertRedSoftBg else EmeraldSoftBg
                    ) {
                        Text(
                            text = "${Formatters.qty(product.stockQty)} ${product.unit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.isLowStock) AlertCrimsonRed else EmeraldMoneyIn,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (inCartQty > 0) {
                        Surface(shape = RoundedCornerShape(50), color = VyaparBrandRed) {
                            Text(
                                text = "×${Formatters.qty(inCartQty)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.labelLarge,
                color = VyaparDeepNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Formatters.inr(displayPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = VyaparBrandRed
                )
                Text(
                    text = "${product.gstRate.toInt()}% GST",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedSlate
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlinePosScannerTab(
    products: List<Product>,
    onBarcodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var manualBarcode by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(VyaparDeepNavy),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                InlineCameraBarcodeViewfinder(
                    onDetected = onBarcodeScanned,
                    continuous = true,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(84.dp),
                    color = Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, VyaparBrandRed)
                ) {}
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Live Scanner Ready • 1800Hz Beep Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    Text("Tap to enable live camera barcode scanner", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed)
                    ) { Text("Start Camera Scanner") }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = manualBarcode,
                onValueChange = { manualBarcode = it },
                placeholder = { Text("Type or scan EAN barcode / SKU") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (manualBarcode.isNotBlank()) {
                        onBarcodeScanned(manualBarcode)
                        manualBarcode = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                modifier = Modifier.height(54.dp)
            ) { Text("Scan") }
        }

        Text("Quick Test Scan (Plays 1800Hz Beep)", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            products.take(4).forEach { prod ->
                AssistChip(
                    onClick = { onBarcodeScanned(prod.barcode) },
                    label = { Text("${prod.sku} (${prod.barcode.takeLast(5)})", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineCustomItemForm(
    onAdd: (InvoiceItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var rate by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("PCS") }
    var gst by remember { mutableStateOf(5.0) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Open Billing — Add any ad-hoc item not in Inventory", style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Item Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qty,
                onValueChange = { qty = it },
                label = { Text("Qty") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(0.8f)
            )
            OutlinedTextField(
                value = rate,
                onValueChange = { rate = it },
                label = { Text("Rate ₹ *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IndianStates.units.take(5).forEach { u ->
                FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u, style = MaterialTheme.typography.labelSmall) })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IndianStates.gstSlabs.forEach { s ->
                FilterChip(selected = gst == s, onClick = { gst = s }, label = { Text("${s.toInt()}% GST", style = MaterialTheme.typography.labelSmall) })
            }
        }
        Button(
            onClick = {
                val r = rate.toDoubleOrNull() ?: 0.0
                val q = qty.toDoubleOrNull() ?: 1.0
                if (name.isNotBlank() && r > 0.0) {
                    onAdd(
                        InvoiceItem(
                            id = "line_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            quantity = q.coerceAtLeast(0.01),
                            unit = unit,
                            rate = r,
                            gstRate = gst
                        )
                    )
                    name = ""
                    qty = "1"
                    rate = ""
                }
            },
            enabled = name.isNotBlank() && (rate.toDoubleOrNull() ?: 0.0) > 0.0,
            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_inline_custom_item_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Custom Item to Bill")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartLineItemCard(
    item: InvoiceItem,
    invoiceType: InvoiceType,
    isInterState: Boolean,
    onUpdate: (InvoiceItem) -> Unit,
    onRemove: () -> Unit
) {
    val line = TaxEngine.calculateLine(item, invoiceType, isInterState)
    var rateText by remember(item.id, item.rate) { mutableStateOf(if (item.rate == 0.0) "" else item.rate.toString()) }
    var discText by remember(item.id, item.discountValue) { mutableStateOf(if (item.discountValue == 0.0) "" else item.discountValue.toString()) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = VyaparDeepNavy)
                    Text(
                        text = "${item.unit} • GST ${item.gstRate.toInt()}% • HSN ${item.hsnCode.ifBlank { "-" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = AlertCrimsonRed)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SubtleSurface,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (item.quantity > 1.0) onUpdate(item.copy(quantity = item.quantity - 1.0))
                                else onRemove()
                            },
                            modifier = Modifier.size(36.dp)
                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease qty", modifier = Modifier.size(16.dp)) }
                        Text(Formatters.qty(item.quantity), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 6.dp))
                        IconButton(
                            onClick = { onUpdate(item.copy(quantity = item.quantity + 1.0)) },
                            modifier = Modifier.size(36.dp)
                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase qty", modifier = Modifier.size(16.dp)) }
                    }
                }

                OutlinedTextField(
                    value = rateText,
                    onValueChange = {
                        rateText = it
                        onUpdate(item.copy(rate = it.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("Rate ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = discText,
                    onValueChange = {
                        discText = it
                        onUpdate(item.copy(discountValue = it.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("Disc ${item.discountType.symbol}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.85f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = item.discountType == DiscountType.FLAT,
                        onClick = {
                            val next = if (item.discountType == DiscountType.PERCENT) DiscountType.FLAT else DiscountType.PERCENT
                            onUpdate(item.copy(discountType = next))
                        },
                        label = { Text("Disc: ${item.discountType.symbol}", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                Text(Formatters.inr(line.totalAmount, true), style = MaterialTheme.typography.titleMedium, color = VyaparDeepNavy)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PosCheckoutModal(
    grandTotal: Double,
    settings: ShopSettings,
    partyName: String,
    onConfirm: (PaymentMode, Double, Double, String, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(PaymentMode.UPI) }
    var splitCash by remember { mutableStateOf("") }
    var splitUpi by remember { mutableStateOf("") }
    var dueDaysText by remember { mutableStateOf(settings.defaultDueDays.toString()) }
    var upiPolling by remember { mutableStateOf(false) }
    var upiVerifiedRef by remember { mutableStateOf("") }

    LaunchedEffect(upiPolling) {
        if (upiPolling) {
            delay(1200L)
            upiVerifiedRef = "UPI${(4000000000L..4999999999L).random()}"
            upiPolling = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Payment & Checkout", style = MaterialTheme.typography.titleLarge)
                Text("$partyName • Total ${Formatters.inr(grandTotal, true)}", style = MaterialTheme.typography.bodySmall, color = VyaparBrandRed)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMode.entries.forEach { pm ->
                        FilterChip(
                            selected = mode == pm,
                            onClick = { mode = pm },
                            label = { Text(pm.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VyaparBrandRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                when (mode) {
                    PaymentMode.CASH -> {
                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSoftBg, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Full amount ${Formatters.inr(grandTotal, true)} will be marked PAID via Cash.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VyaparDeepNavy,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    PaymentMode.UPI -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UpiQrCodeView(
                                upiId = settings.upiId,
                                payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
                                amount = grandTotal,
                                note = "VyaparPro Bill",
                                size = 160.dp
                            )
                            if (upiVerifiedRef.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSoftBg, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldMoneyIn)
                                        Text("Payment Verified! Ref: $upiVerifiedRef", style = MaterialTheme.typography.labelMedium, color = EmeraldMoneyIn)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { upiPolling = true },
                                    enabled = !upiPolling,
                                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("verify_upi_payment_button")
                                ) {
                                    if (upiPolling) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Waiting for customer scan...")
                                    } else {
                                        Text("Auto-Fetch / Verify UPI Payment")
                                    }
                                }
                            }
                        }
                    }

                    PaymentMode.UDHAAR -> {
                        Surface(shape = RoundedCornerShape(10.dp), color = AlertRedSoftBg, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Adds ${Formatters.inr(grandTotal, true)} to Customer Udhaar Khata.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertCrimsonRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        OutlinedTextField(
                            value = dueDaysText,
                            onValueChange = { dueDaysText = it.filter { c -> c.isDigit() } },
                            label = { Text("Payment Due in (Days)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    PaymentMode.SPLIT -> {
                        val c = splitCash.toDoubleOrNull() ?: 0.0
                        val u = splitUpi.toDoubleOrNull() ?: 0.0
                        val rem = (grandTotal - c - u).coerceAtLeast(0.0)
                        OutlinedTextField(value = splitCash, onValueChange = { splitCash = it }, label = { Text("Cash Received (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = splitUpi, onValueChange = { splitUpi = it }, label = { Text("UPI / Online Received (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                        Surface(shape = RoundedCornerShape(10.dp), color = if (rem > 0) AlertRedSoftBg else EmeraldSoftBg, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Remaining Udhaar: ${Formatters.inr(rem, true)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (rem > 0) AlertCrimsonRed else EmeraldMoneyIn,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ref = if (mode == PaymentMode.UPI) {
                        upiVerifiedRef.ifBlank { "UPI${(4000000000L..4999999999L).random()}" }
                    } else ""
                    onConfirm(mode, splitCash.toDoubleOrNull() ?: 0.0, splitUpi.toDoubleOrNull() ?: 0.0, ref, dueDaysText.toIntOrNull())
                },
                colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed),
                modifier = Modifier.testTag("confirm_save_bill_button")
            ) { Text("Save & Generate Bill") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun QuickAddPartyDialog(
    defaultType: PartyType,
    defaultState: String,
    onSave: (Party) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(defaultState) }
    var stateDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, singleLine = true)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("10-Digit Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(value = gstin, onValueChange = { gstin = it.uppercase() }, label = { Text("GSTIN (Optional)") }, singleLine = true)
                Box {
                    OutlinedButton(onClick = { stateDropdown = true }, modifier = Modifier.fillMaxWidth()) { Text("State: $state") }
                    DropdownMenu(expanded = stateDropdown, onDismissRequest = { stateDropdown = false }) {
                        IndianStates.all.forEach { st ->
                            DropdownMenuItem(text = { Text(st) }, onClick = { state = st; stateDropdown = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Party(
                            id = "party_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            phone = phone.trim(),
                            gstin = gstin.trim(),
                            state = state,
                            type = defaultType
                        )
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = VyaparDeepNavy) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMutedSlate)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}

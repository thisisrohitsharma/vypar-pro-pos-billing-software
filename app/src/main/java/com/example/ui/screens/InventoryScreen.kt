package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.IndianStates
import com.example.data.model.Product
import com.example.data.service.QrBarcodeGenerator
import com.example.ui.components.BarcodeVisualStrip
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.AlertRedSoftBg
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.VyaparRedSoftBg
import com.example.ui.viewmodel.VyaparUiState
import java.util.UUID

@Composable
fun InventoryScreen(
    state: VyaparUiState,
    lowStockOnly: Boolean,
    onLowStockOnlyChange: (Boolean) -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onAdjustStock: (Product, Double) -> Unit,
    onQuickRestock: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductModal by remember { mutableStateOf(false) }

    val purchaseValue = state.products.sumOf { it.purchasePrice * it.stockQty }
    val retailValue = state.products.sumOf { it.salePrice * it.stockQty }
    val lowStockCount = state.products.count { it.isLowStock }

    val categories = remember(state.products) {
        val existing = state.products.map { it.category }.distinct()
        listOf("All") + (existing + IndianStates.productCategories).distinct()
    }

    val filtered = remember(state.products, search, lowStockOnly, selectedCategory) {
        state.products.filter { p ->
            val matchText = search.isBlank() ||
                p.name.contains(search, ignoreCase = true) ||
                p.barcode.contains(search) ||
                p.sku.contains(search, ignoreCase = true) ||
                p.hsnCode.contains(search)
            val matchLow = !lowStockOnly || p.isLowStock
            val matchCategory = selectedCategory == "All" || p.category.equals(selectedCategory, ignoreCase = true)
            matchText && matchLow && matchCategory
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Inventory Overview KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InventoryStatCard(
                        title = "Stock Value (Purchase)",
                        value = Formatters.inr(purchaseValue),
                        accent = VyaparDeepNavy,
                        modifier = Modifier.weight(1f)
                    )
                    InventoryStatCard(
                        title = "Retail Stock Value",
                        value = Formatters.inr(retailValue),
                        accent = EmeraldMoneyIn,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InventoryStatCard(
                        title = "Total Items",
                        value = "${state.products.size} SKUs",
                        accent = ActionBlue,
                        modifier = Modifier.weight(1f)
                    )
                    InventoryStatCard(
                        title = "Low Stock Alerts",
                        value = "$lowStockCount Items",
                        accent = AlertCrimsonRed,
                        highlighted = lowStockOnly,
                        onClick = { onLowStockOnlyChange(!lowStockOnly) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search, Low Stock Filter, Categories & Add Product CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search name, barcode, HSN...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            editingProduct = null
                            showProductModal = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VyaparBrandRed, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("add_product_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Item")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !lowStockOnly,
                        onClick = { onLowStockOnlyChange(false) },
                        label = { Text("All (${state.products.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyaparDeepNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = lowStockOnly,
                        onClick = { onLowStockOnlyChange(true) },
                        label = { Text("Low Stock Only ($lowStockCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyaparBrandRed,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("inventory_low_stock_chip")
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val active = selectedCategory == cat
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VyaparRedSoftBg,
                                selectedLabelColor = VyaparBrandRed
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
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
                        Text("No matching inventory items", style = MaterialTheme.typography.titleSmall, color = VyaparDeepNavy)
                        Text(
                            text = if (lowStockOnly) "All items are well stocked above their minimum threshold." else "Try clearing search or category filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { prod ->
            ProductInventoryCard(
                product = prod,
                onAdjust = { delta -> onAdjustStock(prod, delta) },
                onQuickRestock = { onQuickRestock(prod) },
                onEdit = {
                    editingProduct = prod
                    showProductModal = true
                },
                onDelete = { onDeleteProduct(prod.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showProductModal) {
        AddEditProductDialog(
            initial = editingProduct,
            onSave = {
                onSaveProduct(it)
                showProductModal = false
            },
            onDismiss = { showProductModal = false }
        )
    }
}

@Composable
private fun InventoryStatCard(
    title: String,
    value: String,
    accent: Color,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (highlighted) AlertRedSoftBg else Color.White),
        border = BorderStroke(1.dp, if (highlighted) AlertCrimsonRed else HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProductInventoryCard(
    product: Product,
    onAdjust: (Double) -> Unit,
    onQuickRestock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (product.isLowStock) AlertCrimsonRed.copy(alpha = 0.5f) else HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductThumbnail(
                    photoUri = product.photoUri,
                    category = product.category,
                    accentHex = product.accentColorHex,
                    size = 50.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (product.isLowStock) {
                            Surface(shape = RoundedCornerShape(50), color = AlertRedSoftBg) {
                                Text(
                                    text = "LOW STOCK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlertCrimsonRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "SKU: ${product.sku} • HSN: ${product.hsnCode} • GST ${product.gstRate.toInt()}% (${if (product.isTaxInclusive) "Incl" else "Excl"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                    Text(
                        text = "Barcode: ${product.barcode} ${if (product.rackLocation.isNotBlank()) "• ${product.rackLocation}" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedSlate
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sale: ${Formatters.inr(product.salePrice)}  •  MRP: ${Formatters.inr(product.mrp)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ActionBlue
                    )
                    Text(
                        text = "Purchase: ${Formatters.inr(product.purchasePrice)} • Min: ${Formatters.qty(product.lowStockThreshold)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }

                // Quick Stock Adjust (+/-) + Edit/Delete
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SubtleSurface,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onAdjust(-1.0) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "${Formatters.qty(product.stockQty)} ${product.unit}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (product.isLowStock) AlertCrimsonRed else VyaparDeepNavy,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(onClick = { onAdjust(1.0) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase stock", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit product", tint = ActionBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete product", tint = AlertCrimsonRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (product.isLowStock) {
                OutlinedButton(
                    onClick = onQuickRestock,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ActionBlue),
                    border = BorderStroke(1.dp, ActionBlue.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quick Restock (+Add Stock)", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditProductDialog(
    initial: Product?,
    onSave: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: IndianStates.productCategories.first()) }
    var sku by remember { mutableStateOf(initial?.sku ?: "") }
    var barcode by remember { mutableStateOf(initial?.barcode ?: QrBarcodeGenerator.generateRandomEan13()) }
    var hsn by remember { mutableStateOf(initial?.hsnCode ?: "") }
    var salePrice by remember { mutableStateOf(initial?.salePrice?.toString() ?: "") }
    var purchasePrice by remember { mutableStateOf(initial?.purchasePrice?.toString() ?: "") }
    var mrp by remember { mutableStateOf(initial?.mrp?.toString() ?: "") }
    var gstRate by remember { mutableStateOf(initial?.gstRate ?: 18.0) }
    var isTaxInclusive by remember { mutableStateOf(initial?.isTaxInclusive ?: false) }
    var unit by remember { mutableStateOf(initial?.unit ?: "PCS") }
    var stockQty by remember { mutableStateOf(initial?.stockQty?.toString() ?: "10") }
    var lowThreshold by remember { mutableStateOf(initial?.lowStockThreshold?.toString() ?: "5") }
    var batchNo by remember { mutableStateOf(initial?.batchNo ?: "") }
    var expiryDate by remember { mutableStateOf(initial?.expiryDate ?: "") }
    var rackLocation by remember { mutableStateOf(initial?.rackLocation ?: "") }
    var photoUri by remember { mutableStateOf(initial?.photoUri ?: "") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add New Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Product Photo Picker + URL
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductThumbnail(
                        photoUri = photoUri,
                        category = category,
                        accentHex = initial?.accentColorHex ?: "#2563EB",
                        size = 58.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Product Photo")
                        }
                    }
                }
                OutlinedTextField(
                    value = photoUri,
                    onValueChange = { photoUri = it },
                    label = { Text("Or Image URL (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IndianStates.productCategories.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sku, onValueChange = { sku = it.uppercase() }, label = { Text("SKU / Code") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hsn, onValueChange = { hsn = it }, label = { Text("HSN / SAC") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                // Barcode + Auto-Generate + Visual Preview
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Barcode / EAN") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { barcode = QrBarcodeGenerator.generateRandomEan13() },
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = "Auto generate barcode", modifier = Modifier.size(18.dp))
                    }
                }
                if (barcode.isNotBlank()) {
                    BarcodeVisualStrip(code = barcode)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = salePrice,
                        onValueChange = { salePrice = it },
                        label = { Text("Sale Price ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = purchasePrice,
                        onValueChange = { purchasePrice = it },
                        label = { Text("Purchase ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = mrp,
                    onValueChange = { mrp = it },
                    label = { Text("MRP ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("GST Slab & Primary Unit", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IndianStates.gstSlabs.forEach { slab ->
                        FilterChip(selected = gstRate == slab, onClick = { gstRate = slab }, label = { Text("${slab.toInt()}%") })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isTaxInclusive) "Price is Tax Inclusive" else "Price is Tax Exclusive", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isTaxInclusive, onCheckedChange = { isTaxInclusive = it })
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IndianStates.units.forEach { u ->
                        FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockQty,
                        onValueChange = { stockQty = it },
                        label = { Text("Stock Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowThreshold,
                        onValueChange = { lowThreshold = it },
                        label = { Text("Low Alert") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = batchNo, onValueChange = { batchNo = it }, label = { Text("Batch No.") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = expiryDate, onValueChange = { expiryDate = it }, label = { Text("Expiry") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rackLocation, onValueChange = { rackLocation = it }, label = { Text("Storage Rack / Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sp = salePrice.toDoubleOrNull() ?: 0.0
                    val pp = purchasePrice.toDoubleOrNull() ?: (sp * 0.78)
                    val mrpVal = mrp.toDoubleOrNull() ?: (sp * 1.15)
                    onSave(
                        Product(
                            id = initial?.id ?: "prod_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            category = category,
                            sku = sku.ifBlank { "SKU-${(100..999).random()}" },
                            barcode = barcode.trim(),
                            hsnCode = hsn.trim(),
                            salePrice = sp,
                            purchasePrice = pp,
                            mrp = mrpVal,
                            gstRate = gstRate,
                            isTaxInclusive = isTaxInclusive,
                            unit = unit,
                            stockQty = stockQty.toDoubleOrNull() ?: 0.0,
                            lowStockThreshold = lowThreshold.toDoubleOrNull() ?: 5.0,
                            batchNo = batchNo.trim(),
                            expiryDate = expiryDate.trim(),
                            rackLocation = rackLocation.trim(),
                            photoUri = photoUri.trim(),
                            accentColorHex = initial?.accentColorHex ?: "#2563EB"
                        )
                    )
                },
                enabled = name.isNotBlank() && (salePrice.toDoubleOrNull() ?: 0.0) > 0.0
            ) { Text("Save Product") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

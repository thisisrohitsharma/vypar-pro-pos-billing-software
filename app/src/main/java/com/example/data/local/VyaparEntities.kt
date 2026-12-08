package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.DiscountType
import com.example.data.model.Expense
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceTemplateStyle
import com.example.data.model.InvoiceType
import com.example.data.model.Party
import com.example.data.model.PartyType
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.ShopSettings
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "shop_settings")
data class ShopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String,
    val tagline: String,
    val logoUri: String,
    val phone: String,
    val email: String,
    val address: String,
    val state: String,
    val gstin: String,
    val pan: String,
    val licenseNo: String,
    val invoicePrefix: String,
    val nextInvoiceNumber: Int,
    val quotationPrefix: String,
    val nextQuotationNumber: Int,
    val defaultDueDays: Int,
    val footerTerms: String,
    val signatoryName: String,
    val templateStyle: String,
    val showThumbnailsOnBill: Boolean,
    val showUpiQrOnBill: Boolean,
    val showPrevUdhaarOnBill: Boolean,
    val showGstSplitOnBill: Boolean,
    val invoiceAccentHex: String,
    val upiId: String,
    val upiPayeeName: String,
    val bankName: String,
    val bankAccountNo: String,
    val bankIfsc: String,
    val gatewayMerchantId: String,
    val webhookSecret: String,
    val autoFetchIntervalSec: Int,
    val openingCashInHand: Double,
    val openingBankBalance: Double,
    val waPhoneNumberId: String,
    val waWabaId: String,
    val waAccessToken: String,
    val waTemplateName: String,
    val autoSendBillWhatsApp: Boolean,
    val autoSendJamaReceipt: Boolean,
    val lowStockOwnerAlert: Boolean
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val sku: String,
    val barcode: String,
    val hsnCode: String,
    val salePrice: Double,
    val purchasePrice: Double,
    val mrp: Double,
    val gstRate: Double,
    val isTaxInclusive: Boolean,
    val unit: String,
    val stockQty: Double,
    val lowStockThreshold: Double,
    val batchNo: String,
    val expiryDate: String,
    val rackLocation: String,
    val photoUri: String,
    val accentColorHex: String
)

@Entity(tableName = "parties")
data class PartyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val gstin: String,
    val state: String,
    val address: String,
    val type: String,
    val balance: Double,
    val lastActivityMillis: Long
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String,
    val invoiceNumber: String,
    val type: String,
    val dateMillis: Long,
    val dueDateMillis: Long?,
    val partyId: String?,
    val partyName: String,
    val partyPhone: String,
    val partyGstin: String,
    val partyState: String,
    val previousUdhaarSnapshot: Double,
    val itemsJson: String,
    val subtotal: Double,
    val totalDiscount: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val roundOff: Double,
    val grandTotal: Double,
    val paidAmount: Double,
    val cashPaid: Double,
    val upiPaid: Double,
    val udhaarAmount: Double,
    val paymentMode: String,
    val paymentStatus: String,
    val upiRefId: String,
    val eWayBillNo: String,
    val vehicleNo: String,
    val transporterName: String,
    val lrNo: String,
    val isPurchase: Boolean
)

@Entity(tableName = "payments")
data class PaymentRecordEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val partyName: String,
    val amount: Double,
    val mode: String,
    val isReceived: Boolean,
    val note: String,
    val referenceId: String,
    val dateMillis: Long
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val mode: String,
    val dateMillis: Long,
    val note: String
)

// Mappers
fun ShopSettings.toEntity(): ShopSettingsEntity = ShopSettingsEntity(
    id = id, shopName = shopName, tagline = tagline, logoUri = logoUri, phone = phone,
    email = email, address = address, state = state, gstin = gstin, pan = pan,
    licenseNo = licenseNo, invoicePrefix = invoicePrefix, nextInvoiceNumber = nextInvoiceNumber,
    quotationPrefix = quotationPrefix, nextQuotationNumber = nextQuotationNumber,
    defaultDueDays = defaultDueDays, footerTerms = footerTerms, signatoryName = signatoryName,
    templateStyle = templateStyle.name, showThumbnailsOnBill = showThumbnailsOnBill,
    showUpiQrOnBill = showUpiQrOnBill, showPrevUdhaarOnBill = showPrevUdhaarOnBill,
    showGstSplitOnBill = showGstSplitOnBill, invoiceAccentHex = invoiceAccentHex,
    upiId = upiId, upiPayeeName = upiPayeeName, bankName = bankName,
    bankAccountNo = bankAccountNo, bankIfsc = bankIfsc, gatewayMerchantId = gatewayMerchantId,
    webhookSecret = webhookSecret, autoFetchIntervalSec = autoFetchIntervalSec,
    openingCashInHand = openingCashInHand, openingBankBalance = openingBankBalance,
    waPhoneNumberId = waPhoneNumberId, waWabaId = waWabaId, waAccessToken = waAccessToken,
    waTemplateName = waTemplateName, autoSendBillWhatsApp = autoSendBillWhatsApp,
    autoSendJamaReceipt = autoSendJamaReceipt, lowStockOwnerAlert = lowStockOwnerAlert
)

fun ShopSettingsEntity.toDomain(): ShopSettings = ShopSettings(
    id = id, shopName = shopName, tagline = tagline, logoUri = logoUri, phone = phone,
    email = email, address = address, state = state, gstin = gstin, pan = pan,
    licenseNo = licenseNo, invoicePrefix = invoicePrefix, nextInvoiceNumber = nextInvoiceNumber,
    quotationPrefix = quotationPrefix, nextQuotationNumber = nextQuotationNumber,
    defaultDueDays = defaultDueDays, footerTerms = footerTerms, signatoryName = signatoryName,
    templateStyle = runCatching { InvoiceTemplateStyle.valueOf(templateStyle) }.getOrDefault(InvoiceTemplateStyle.A4_CLASSIC),
    showThumbnailsOnBill = showThumbnailsOnBill, showUpiQrOnBill = showUpiQrOnBill,
    showPrevUdhaarOnBill = showPrevUdhaarOnBill, showGstSplitOnBill = showGstSplitOnBill,
    invoiceAccentHex = invoiceAccentHex, upiId = upiId, upiPayeeName = upiPayeeName,
    bankName = bankName, bankAccountNo = bankAccountNo, bankIfsc = bankIfsc,
    gatewayMerchantId = gatewayMerchantId, webhookSecret = webhookSecret,
    autoFetchIntervalSec = autoFetchIntervalSec, openingCashInHand = openingCashInHand,
    openingBankBalance = openingBankBalance, waPhoneNumberId = waPhoneNumberId,
    waWabaId = waWabaId, waAccessToken = waAccessToken, waTemplateName = waTemplateName,
    autoSendBillWhatsApp = autoSendBillWhatsApp, autoSendJamaReceipt = autoSendJamaReceipt,
    lowStockOwnerAlert = lowStockOwnerAlert
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id, name = name, category = category, sku = sku, barcode = barcode, hsnCode = hsnCode,
    salePrice = salePrice, purchasePrice = purchasePrice, mrp = mrp, gstRate = gstRate,
    isTaxInclusive = isTaxInclusive, unit = unit, stockQty = stockQty,
    lowStockThreshold = lowStockThreshold, batchNo = batchNo, expiryDate = expiryDate,
    rackLocation = rackLocation, photoUri = photoUri, accentColorHex = accentColorHex
)

fun ProductEntity.toDomain(): Product = Product(
    id = id, name = name, category = category, sku = sku, barcode = barcode, hsnCode = hsnCode,
    salePrice = salePrice, purchasePrice = purchasePrice, mrp = mrp, gstRate = gstRate,
    isTaxInclusive = isTaxInclusive, unit = unit, stockQty = stockQty,
    lowStockThreshold = lowStockThreshold, batchNo = batchNo, expiryDate = expiryDate,
    rackLocation = rackLocation, photoUri = photoUri, accentColorHex = accentColorHex
)

fun Party.toEntity(): PartyEntity = PartyEntity(
    id = id, name = name, phone = phone, gstin = gstin, state = state, address = address,
    type = type.name, balance = balance, lastActivityMillis = lastActivityMillis
)

fun PartyEntity.toDomain(): Party = Party(
    id = id, name = name, phone = phone, gstin = gstin, state = state, address = address,
    type = runCatching { PartyType.valueOf(type) }.getOrDefault(PartyType.CUSTOMER),
    balance = balance, lastActivityMillis = lastActivityMillis
)

fun Invoice.toEntity(): InvoiceEntity = InvoiceEntity(
    id = id, invoiceNumber = invoiceNumber, type = type.name, dateMillis = dateMillis,
    dueDateMillis = dueDateMillis, partyId = partyId, partyName = partyName,
    partyPhone = partyPhone, partyGstin = partyGstin, partyState = partyState,
    previousUdhaarSnapshot = previousUdhaarSnapshot, itemsJson = encodeItems(items),
    subtotal = subtotal, totalDiscount = totalDiscount, taxableAmount = taxableAmount,
    cgstAmount = cgstAmount, sgstAmount = sgstAmount, igstAmount = igstAmount,
    roundOff = roundOff, grandTotal = grandTotal, paidAmount = paidAmount,
    cashPaid = cashPaid, upiPaid = upiPaid, udhaarAmount = udhaarAmount,
    paymentMode = paymentMode.name, paymentStatus = paymentStatus.name,
    upiRefId = upiRefId, eWayBillNo = eWayBillNo, vehicleNo = vehicleNo,
    transporterName = transporterName, lrNo = lrNo, isPurchase = isPurchase
)

fun InvoiceEntity.toDomain(): Invoice = Invoice(
    id = id, invoiceNumber = invoiceNumber,
    type = runCatching { InvoiceType.valueOf(type) }.getOrDefault(InvoiceType.TAX_INVOICE),
    dateMillis = dateMillis, dueDateMillis = dueDateMillis, partyId = partyId,
    partyName = partyName, partyPhone = partyPhone, partyGstin = partyGstin,
    partyState = partyState, previousUdhaarSnapshot = previousUdhaarSnapshot,
    items = decodeItems(itemsJson), subtotal = subtotal, totalDiscount = totalDiscount,
    taxableAmount = taxableAmount, cgstAmount = cgstAmount, sgstAmount = sgstAmount,
    igstAmount = igstAmount, roundOff = roundOff, grandTotal = grandTotal,
    paidAmount = paidAmount, cashPaid = cashPaid, upiPaid = upiPaid, udhaarAmount = udhaarAmount,
    paymentMode = runCatching { PaymentMode.valueOf(paymentMode) }.getOrDefault(PaymentMode.CASH),
    paymentStatus = runCatching { PaymentStatus.valueOf(paymentStatus) }.getOrDefault(PaymentStatus.PAID),
    upiRefId = upiRefId, eWayBillNo = eWayBillNo, vehicleNo = vehicleNo,
    transporterName = transporterName, lrNo = lrNo, isPurchase = isPurchase
)

fun PaymentRecord.toEntity(): PaymentRecordEntity = PaymentRecordEntity(
    id = id, partyId = partyId, partyName = partyName, amount = amount,
    mode = mode.name, isReceived = isReceived, note = note,
    referenceId = referenceId, dateMillis = dateMillis
)

fun PaymentRecordEntity.toDomain(): PaymentRecord = PaymentRecord(
    id = id, partyId = partyId, partyName = partyName, amount = amount,
    mode = runCatching { PaymentMode.valueOf(mode) }.getOrDefault(PaymentMode.CASH),
    isReceived = isReceived, note = note, referenceId = referenceId, dateMillis = dateMillis
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id, title = title, category = category, amount = amount,
    mode = mode.name, dateMillis = dateMillis, note = note
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id, title = title, category = category, amount = amount,
    mode = runCatching { PaymentMode.valueOf(mode) }.getOrDefault(PaymentMode.CASH),
    dateMillis = dateMillis, note = note
)

private fun encodeItems(items: List<InvoiceItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
        val obj = JSONObject().apply {
            put("id", item.id)
            put("productId", item.productId ?: "")
            put("name", item.name)
            put("hsnCode", item.hsnCode)
            put("quantity", item.quantity)
            put("unit", item.unit)
            put("rate", item.rate)
            put("purchaseRate", item.purchaseRate)
            put("discountValue", item.discountValue)
            put("discountType", item.discountType.name)
            put("gstRate", item.gstRate)
            put("isTaxInclusive", item.isTaxInclusive)
            put("photoUri", item.photoUri)
        }
        arr.put(obj)
    }
    return arr.toString()
}

private fun decodeItems(json: String): List<InvoiceItem> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    InvoiceItem(
                        id = o.optString("id"),
                        productId = o.optString("productId").ifBlank { null },
                        name = o.optString("name"),
                        hsnCode = o.optString("hsnCode"),
                        quantity = o.optDouble("quantity", 1.0),
                        unit = o.optString("unit", "PCS"),
                        rate = o.optDouble("rate", 0.0),
                        purchaseRate = o.optDouble("purchaseRate", 0.0),
                        discountValue = o.optDouble("discountValue", 0.0),
                        discountType = runCatching {
                            DiscountType.valueOf(o.optString("discountType", "PERCENT"))
                        }.getOrDefault(DiscountType.PERCENT),
                        gstRate = o.optDouble("gstRate", 18.0),
                        isTaxInclusive = o.optBoolean("isTaxInclusive", false),
                        photoUri = o.optString("photoUri")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

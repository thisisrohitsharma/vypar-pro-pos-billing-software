package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class InvoiceType(val label: String) {
    TAX_INVOICE("Tax Invoice (GST)"),
    ESTIMATE("Estimate / Quotation"),
    CASH_MEMO("Cash Memo (Non-GST)")
}

enum class PaymentStatus(val badge: String) {
    PAID("PAID"),
    UDHAAR("UDHAAR"),
    PARTIAL("PARTIAL")
}

enum class PaymentMode(val label: String) {
    CASH("Cash"),
    UPI("Online / UPI"),
    UDHAAR("Udhaar (Credit)"),
    SPLIT("Split Payment")
}

enum class PartyType(val label: String) {
    CUSTOMER("Customer"),
    SUPPLIER("Supplier")
}

enum class DiscountType(val symbol: String) {
    PERCENT("%"),
    FLAT("₹")
}

enum class InvoiceTemplateStyle(val label: String, val subtitle: String) {
    A4_CLASSIC("A4 GST Professional", "Full header, HSN tax matrix, Bank + UPI QR"),
    THERMAL_80MM("Thermal 3-Inch (80mm)", "Compact Bluetooth thermal POS receipt"),
    A5_COMPACT("A5 Modern Compact", "Clean half-page minimalist invoice")
}

data class ShopSettings(
    val id: Int = 1,
    // Tab 1: Shop & GST Profile
    val shopName: String = "Sharma Electronics & General Store",
    val tagline: String = "Genuine Electronics, Appliances & Wholesale Mart",
    val logoUri: String = "",
    val phone: String = "9835142890",
    val email: String = "billing@sharmastore.in",
    val address: String = "Shop 14, Fraser Road Market, Patna, Bihar - 800001",
    val state: String = "Bihar",
    val gstin: String = "10AABCS1429B1Z5",
    val pan: String = "AABCS1429B",
    val licenseNo: String = "FSSAI-10424000088123",
    // Tab 2: Invoice Numbering & Terms
    val invoicePrefix: String = "INV-26-",
    val nextInvoiceNumber: Int = 1004,
    val quotationPrefix: String = "QTN-26-",
    val nextQuotationNumber: Int = 201,
    val defaultDueDays: Int = 15,
    val footerTerms: String = "1. Goods once sold will not be taken back.\n2. Subject to Patna Jurisdiction.\n3. Please pay via UPI QR for instant settlement.",
    val signatoryName: String = "Rohit Sharma (Proprietor)",
    // Tab 3: Bill Design Studio
    val templateStyle: InvoiceTemplateStyle = InvoiceTemplateStyle.A4_CLASSIC,
    val showThumbnailsOnBill: Boolean = true,
    val showUpiQrOnBill: Boolean = true,
    val showPrevUdhaarOnBill: Boolean = true,
    val showGstSplitOnBill: Boolean = true,
    val invoiceAccentHex: String = "#2563EB",
    // Tab 4: Payment & UPI Auto-Fetch
    val upiId: String = "sharmastore@upi",
    val upiPayeeName: String = "Sharma Electronics",
    val bankName: String = "State Bank of India",
    val bankAccountNo: String = "30948172654",
    val bankIfsc: String = "SBIN0000152",
    val gatewayMerchantId: String = "RZP_LIVE_SHARMA99",
    val webhookSecret: String = "",
    val autoFetchIntervalSec: Int = 3,
    val openingCashInHand: Double = 24500.0,
    val openingBankBalance: Double = 68200.0,
    // Tab 5: WhatsApp Cloud API
    val waPhoneNumberId: String = "",
    val waWabaId: String = "",
    val waAccessToken: String = "",
    val waTemplateName: String = "invoice_pdf_alert",
    val autoSendBillWhatsApp: Boolean = false,
    val autoSendJamaReceipt: Boolean = false,
    val lowStockOwnerAlert: Boolean = true
)

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val sku: String,
    val barcode: String,
    val hsnCode: String,
    val salePrice: Double,
    val purchasePrice: Double,
    val mrp: Double,
    val gstRate: Double,
    val isTaxInclusive: Boolean = false,
    val unit: String = "PCS",
    val stockQty: Double,
    val lowStockThreshold: Double = 5.0,
    val batchNo: String = "",
    val expiryDate: String = "",
    val rackLocation: String = "",
    val photoUri: String = "",
    val accentColorHex: String = "#2563EB"
) {
    val isLowStock: Boolean get() = stockQty <= lowStockThreshold
}

data class Party(
    val id: String,
    val name: String,
    val phone: String,
    val gstin: String = "",
    val state: String = "Bihar",
    val address: String = "",
    val type: PartyType = PartyType.CUSTOMER,
    /** Positive = You will collect (Customer Udhaar). Negative = You will pay (Supplier Payable). */
    val balance: Double = 0.0,
    val lastActivityMillis: Long = System.currentTimeMillis()
)

data class InvoiceItem(
    val id: String,
    val productId: String? = null,
    val name: String,
    val hsnCode: String = "",
    val quantity: Double = 1.0,
    val unit: String = "PCS",
    val rate: Double = 0.0,
    val purchaseRate: Double = 0.0,
    val discountValue: Double = 0.0,
    val discountType: DiscountType = DiscountType.PERCENT,
    val gstRate: Double = 18.0,
    val isTaxInclusive: Boolean = false,
    val photoUri: String = ""
)

data class Invoice(
    val id: String,
    val invoiceNumber: String,
    val type: InvoiceType = InvoiceType.TAX_INVOICE,
    val dateMillis: Long = System.currentTimeMillis(),
    val dueDateMillis: Long? = null,
    val partyId: String? = null,
    val partyName: String,
    val partyPhone: String = "",
    val partyGstin: String = "",
    val partyState: String = "Bihar",
    val previousUdhaarSnapshot: Double = 0.0,
    val items: List<InvoiceItem> = emptyList(),
    val subtotal: Double = 0.0,
    val totalDiscount: Double = 0.0,
    val taxableAmount: Double = 0.0,
    val cgstAmount: Double = 0.0,
    val sgstAmount: Double = 0.0,
    val igstAmount: Double = 0.0,
    val roundOff: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val cashPaid: Double = 0.0,
    val upiPaid: Double = 0.0,
    val udhaarAmount: Double = 0.0,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val paymentStatus: PaymentStatus = PaymentStatus.PAID,
    val upiRefId: String = "",
    val eWayBillNo: String = "",
    val vehicleNo: String = "",
    val transporterName: String = "",
    val lrNo: String = "",
    val isPurchase: Boolean = false
)

data class PaymentRecord(
    val id: String,
    val partyId: String,
    val partyName: String,
    val amount: Double,
    val mode: PaymentMode,
    val isReceived: Boolean = true, // true = Jama (In), false = Paid to supplier (Out)
    val note: String = "",
    val referenceId: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)

data class Expense(
    val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val mode: PaymentMode = PaymentMode.CASH,
    val dateMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)

object IndianStates {
    val all: List<String> = listOf(
        "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
        "Delhi", "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jammu & Kashmir",
        "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh", "Maharashtra",
        "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
        "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
        "Uttar Pradesh", "Uttarakhand", "West Bengal", "Chandigarh", "Puducherry"
    )

    val units: List<String> = listOf("PCS", "PKT", "KG", "BAG", "LTR", "BOX", "MTR")
    val gstSlabs: List<Double> = listOf(0.0, 5.0, 12.0, 18.0, 28.0)
    val productCategories: List<String> = listOf(
        "Dairy", "Staples", "Oil & Ghee", "Beverages", "Home Care", "Snacks", "Personal Care", "General"
    )
    val expenseCategories: List<String> = listOf(
        "Shop Rent", "Electricity", "Staff Salary", "Transport & Freight", "Tea & Office", "Packaging", "Other"
    )
}

object Formatters {
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    private val inrExactFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    fun inr(amount: Double, showDecimals: Boolean = false): String {
        val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        return if (showDecimals) inrExactFormat.format(safe) else inrFormat.format(safe)
    }

    fun dateShort(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun dateTimeShort(millis: Long): String {
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun dayLabel(millis: Long): String {
        return SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))
    }

    fun qty(value: Double): String {
        return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.2f", value)
    }
}

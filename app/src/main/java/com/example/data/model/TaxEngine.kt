package com.example.data.model

import kotlin.math.round

data class LineTaxResult(
    val grossAmount: Double,
    val discountAmount: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val totalAmount: Double
)

data class HsnSummaryRow(
    val hsnCode: String,
    val gstRate: Double,
    val taxableValue: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val totalTax: Double
)

data class InvoiceTaxSummary(
    val subtotal: Double,
    val totalDiscount: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val totalTax: Double,
    val roundOff: Double,
    val grandTotal: Double,
    val isInterState: Boolean,
    val hsnMatrix: List<HsnSummaryRow>
)

object TaxEngine {

    private fun round2(v: Double): Double = round(v * 100.0) / 100.0

    fun calculateLine(
        item: InvoiceItem,
        invoiceType: InvoiceType,
        isInterState: Boolean
    ): LineTaxResult {
        val rawGross = (item.quantity * item.rate).coerceAtLeast(0.0)
        val discount = when (item.discountType) {
            DiscountType.PERCENT -> rawGross * (item.discountValue.coerceIn(0.0, 100.0) / 100.0)
            DiscountType.FLAT -> item.discountValue.coerceIn(0.0, rawGross)
        }
        val afterDiscount = (rawGross - discount).coerceAtLeast(0.0)
        val effectiveRate = if (invoiceType == InvoiceType.CASH_MEMO) 0.0 else item.gstRate.coerceAtLeast(0.0)

        val taxable: Double
        val taxAmount: Double
        if (effectiveRate <= 0.0) {
            taxable = afterDiscount
            taxAmount = 0.0
        } else if (item.isTaxInclusive) {
            taxable = afterDiscount / (1.0 + effectiveRate / 100.0)
            taxAmount = afterDiscount - taxable
        } else {
            taxable = afterDiscount
            taxAmount = taxable * (effectiveRate / 100.0)
        }

        val cgst = if (!isInterState) taxAmount / 2.0 else 0.0
        val sgst = if (!isInterState) taxAmount / 2.0 else 0.0
        val igst = if (isInterState) taxAmount else 0.0

        return LineTaxResult(
            grossAmount = round2(rawGross),
            discountAmount = round2(discount),
            taxableAmount = round2(taxable),
            cgstAmount = round2(cgst),
            sgstAmount = round2(sgst),
            igstAmount = round2(igst),
            totalAmount = round2(taxable + taxAmount)
        )
    }

    fun calculateInvoice(
        items: List<InvoiceItem>,
        invoiceType: InvoiceType,
        shopState: String,
        customerState: String,
        enableRoundOff: Boolean = true
    ): InvoiceTaxSummary {
        val isInterState = customerState.isNotBlank() &&
            !shopState.equals(customerState, ignoreCase = true)

        var subtotal = 0.0
        var totalDiscount = 0.0
        var taxable = 0.0
        var cgst = 0.0
        var sgst = 0.0
        var igst = 0.0

        val hsnMap = linkedMapOf<Pair<String, Double>, HsnSummaryRow>()

        items.forEach { item ->
            val line = calculateLine(item, invoiceType, isInterState)
            subtotal += line.grossAmount
            totalDiscount += line.discountAmount
            taxable += line.taxableAmount
            cgst += line.cgstAmount
            sgst += line.sgstAmount
            igst += line.igstAmount

            val effectiveRate = if (invoiceType == InvoiceType.CASH_MEMO) 0.0 else item.gstRate
            val key = (item.hsnCode.ifBlank { "N/A" }) to effectiveRate
            val existing = hsnMap[key]
            val lineTax = line.cgstAmount + line.sgstAmount + line.igstAmount
            hsnMap[key] = if (existing == null) {
                HsnSummaryRow(
                    hsnCode = key.first,
                    gstRate = effectiveRate,
                    taxableValue = line.taxableAmount,
                    cgst = line.cgstAmount,
                    sgst = line.sgstAmount,
                    igst = line.igstAmount,
                    totalTax = lineTax
                )
            } else {
                existing.copy(
                    taxableValue = round2(existing.taxableValue + line.taxableAmount),
                    cgst = round2(existing.cgst + line.cgstAmount),
                    sgst = round2(existing.sgst + line.sgstAmount),
                    igst = round2(existing.igst + line.igstAmount),
                    totalTax = round2(existing.totalTax + lineTax)
                )
            }
        }

        val totalTax = round2(cgst + sgst + igst)
        val rawGrand = round2(taxable + totalTax)
        val roundedGrand = if (enableRoundOff) round(rawGrand) else rawGrand
        val roundOff = round2(roundedGrand - rawGrand)

        return InvoiceTaxSummary(
            subtotal = round2(subtotal),
            totalDiscount = round2(totalDiscount),
            taxableAmount = round2(taxable),
            cgstAmount = round2(cgst),
            sgstAmount = round2(sgst),
            igstAmount = round2(igst),
            totalTax = totalTax,
            roundOff = roundOff,
            grandTotal = round2(roundedGrand),
            isInterState = isInterState,
            hsnMatrix = hsnMap.values.toList()
        )
    }
}

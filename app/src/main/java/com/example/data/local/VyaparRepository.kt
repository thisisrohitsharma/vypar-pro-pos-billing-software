package com.example.data.local

import com.example.data.model.DemoDataSeeder
import com.example.data.model.Expense
import com.example.data.model.Invoice
import com.example.data.model.InvoiceType
import com.example.data.model.Party
import com.example.data.model.PaymentRecord
import com.example.data.model.Product
import com.example.data.model.ShopSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class VyaparRepository(private val dao: VyaparDao) {

    val settings: Flow<ShopSettings> = dao.observeSettings().map { it?.toDomain() ?: DemoDataSeeder.defaultSettings() }
    val products: Flow<List<Product>> = dao.observeProducts().map { list -> list.map { it.toDomain() } }
    val parties: Flow<List<Party>> = dao.observeParties().map { list -> list.map { it.toDomain() } }
    val invoices: Flow<List<Invoice>> = dao.observeInvoices().map { list -> list.map { it.toDomain() } }
    val payments: Flow<List<PaymentRecord>> = dao.observePayments().map { list -> list.map { it.toDomain() } }
    val expenses: Flow<List<Expense>> = dao.observeExpenses().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (dao.settingsCount() == 0) {
            seedDemoDataInternal()
        }
    }

    suspend fun resetDemoData() {
        dao.clearExpenses()
        dao.clearPayments()
        dao.clearInvoices()
        dao.clearParties()
        dao.clearProducts()
        dao.clearSettings()
        seedDemoDataInternal()
    }

    private suspend fun seedDemoDataInternal() {
        val now = System.currentTimeMillis()
        dao.upsertSettings(DemoDataSeeder.defaultSettings().toEntity())
        dao.upsertProducts(DemoDataSeeder.defaultProducts().map { it.toEntity() })
        dao.upsertParties(DemoDataSeeder.defaultParties(now).map { it.toEntity() })
        dao.upsertInvoices(DemoDataSeeder.defaultInvoices(now).map { it.toEntity() })
        dao.upsertPayments(DemoDataSeeder.defaultPayments(now).map { it.toEntity() })
        dao.upsertExpenses(DemoDataSeeder.defaultExpenses(now).map { it.toEntity() })
    }

    suspend fun saveSettings(settings: ShopSettings) {
        dao.upsertSettings(settings.toEntity())
    }

    suspend fun saveProduct(product: Product) {
        dao.upsertProduct(product.toEntity())
    }

    suspend fun deleteProduct(id: String) {
        dao.deleteProduct(id)
    }

    suspend fun adjustProductStock(product: Product, delta: Double) {
        val updated = product.copy(stockQty = (product.stockQty + delta).coerceAtLeast(0.0))
        dao.upsertProduct(updated.toEntity())
    }

    suspend fun saveParty(party: Party) {
        dao.upsertParty(party.toEntity())
    }

    suspend fun saveExpense(expense: Expense) {
        dao.upsertExpense(expense.toEntity())
    }

    suspend fun deleteInvoice(id: String) {
        dao.deleteInvoiceById(id)
    }

    suspend fun recordPayment(
        party: Party,
        payment: PaymentRecord
    ) {
        dao.upsertPayment(payment.toEntity())
        val updatedBalance = if (payment.isReceived) {
            // Customer paid Jama -> reduces customer Udhaar (positive balance decreases)
            party.balance - payment.amount
        } else {
            // Paid to supplier -> reduces negative payable (balance moves toward 0)
            party.balance + payment.amount
        }
        dao.upsertParty(
            party.copy(
                balance = updatedBalance,
                lastActivityMillis = payment.dateMillis
            ).toEntity()
        )
    }

    suspend fun commitInvoice(
        invoice: Invoice,
        currentProducts: List<Product>,
        selectedParty: Party?,
        currentSettings: ShopSettings
    ) {
        dao.upsertInvoice(invoice.toEntity())

        // Deduct or add stock unless it's an Estimate / Quotation
        if (invoice.type != InvoiceType.ESTIMATE) {
            val productMap = currentProducts.associateBy { it.id }
            invoice.items.forEach { line ->
                val prod = line.productId?.let { productMap[it] } ?: return@forEach
                val newQty = if (invoice.isPurchase) {
                    prod.stockQty + line.quantity
                } else {
                    (prod.stockQty - line.quantity).coerceAtLeast(0.0)
                }
                dao.upsertProduct(prod.copy(stockQty = newQty).toEntity())
            }

            // Update party Udhaar / Payable ledger
            if (selectedParty != null) {
                val delta = if (invoice.isPurchase) {
                    -invoice.udhaarAmount
                } else {
                    invoice.udhaarAmount
                }
                dao.upsertParty(
                    selectedParty.copy(
                        balance = selectedParty.balance + delta,
                        lastActivityMillis = invoice.dateMillis
                    ).toEntity()
                )
            }

            // Record immediate payment entry if any paidAmount > 0
            if (invoice.paidAmount > 0.0 && selectedParty != null) {
                dao.upsertPayment(
                    PaymentRecord(
                        id = "pay_${UUID.randomUUID().toString().take(8)}",
                        partyId = selectedParty.id,
                        partyName = selectedParty.name,
                        amount = invoice.paidAmount,
                        mode = invoice.paymentMode,
                        isReceived = !invoice.isPurchase,
                        note = if (invoice.isPurchase) {
                            "Purchase payment for ${invoice.invoiceNumber}"
                        } else {
                            "Bill payment for ${invoice.invoiceNumber}"
                        },
                        referenceId = invoice.upiRefId,
                        dateMillis = invoice.dateMillis
                    ).toEntity()
                )
            }
        }

        // Increment invoice or quotation sequence number
        val updatedSettings = when {
            invoice.isPurchase -> currentSettings
            invoice.type == InvoiceType.ESTIMATE ->
                currentSettings.copy(nextQuotationNumber = currentSettings.nextQuotationNumber + 1)
            else ->
                currentSettings.copy(nextInvoiceNumber = currentSettings.nextInvoiceNumber + 1)
        }
        dao.upsertSettings(updatedSettings.toEntity())
    }
}

package com.example.data.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.Formatters
import com.example.data.model.Invoice
import com.example.data.model.Party
import com.example.data.model.ShopSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WhatsAppDispatchResult(
    val usedCloudApi: Boolean,
    val success: Boolean,
    val message: String
)

object WhatsAppService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.startsWith("0") && digits.length == 11 -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    private fun hasCloudCredentials(settings: ShopSettings): Boolean {
        return settings.waPhoneNumberId.isNotBlank() && settings.waAccessToken.isNotBlank()
    }

    suspend fun testApiConnection(settings: ShopSettings): WhatsAppDispatchResult {
        if (!hasCloudCredentials(settings)) {
            return WhatsAppDispatchResult(
                usedCloudApi = false,
                success = false,
                message = "Enter Phone Number ID & Permanent Access Token to test Meta Cloud API (wa.me fallback active)."
            )
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://graph.facebook.com/v21.0/${settings.waPhoneNumberId.trim()}"
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .addHeader("Authorization", "Bearer ${settings.waAccessToken.trim()}")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.isSuccessful) {
                        WhatsAppDispatchResult(true, true, "Connected to Meta WhatsApp Cloud API (HTTP ${resp.code})")
                    } else {
                        WhatsAppDispatchResult(true, false, "Cloud API error HTTP ${resp.code}: Check Token / Phone ID")
                    }
                }
            }.getOrElse { ex ->
                WhatsAppDispatchResult(true, false, "Network error: ${ex.localizedMessage ?: "Check connection"}")
            }
        }
    }

    suspend fun sendWhatsAppInvoice(
        context: Context,
        invoice: Invoice,
        settings: ShopSettings
    ): WhatsAppDispatchResult {
        val upiLink = QrBarcodeGenerator.buildUpiUri(
            upiId = settings.upiId,
            payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
            amount = if (invoice.udhaarAmount > 0.0) invoice.udhaarAmount else invoice.grandTotal,
            note = invoice.invoiceNumber
        )
        val messageText = buildString {
            appendLine("*${settings.shopName}*")
            appendLine("Invoice No: *${invoice.invoiceNumber}* (${invoice.type.label})")
            appendLine("Date: ${Formatters.dateShort(invoice.dateMillis)}")
            appendLine("Customer: ${invoice.partyName}")
            appendLine("Items: ${invoice.items.size} | Total: *${Formatters.inr(invoice.grandTotal, true)}*")
            appendLine("Status: *${invoice.paymentStatus.badge}* (Paid: ${Formatters.inr(invoice.paidAmount, true)})")
            if (invoice.udhaarAmount > 0.0) {
                appendLine("Balance Due: *${Formatters.inr(invoice.udhaarAmount, true)}*")
                appendLine("Pay via UPI: $upiLink")
            }
            appendLine("Thank you for shopping with us!")
        }
        return dispatch(context, invoice.partyPhone, messageText, settings, settings.waTemplateName)
    }

    suspend fun sendUdhaarReminder(
        context: Context,
        party: Party,
        settings: ShopSettings
    ): WhatsAppDispatchResult {
        val due = party.balance.coerceAtLeast(0.0)
        val upiLink = QrBarcodeGenerator.buildUpiUri(
            upiId = settings.upiId,
            payeeName = settings.upiPayeeName.ifBlank { settings.shopName },
            amount = due,
            note = "Udhaar Payment"
        )
        val messageText = buildString {
            appendLine("Namaste *${party.name}*,")
            appendLine("Friendly payment reminder from *${settings.shopName}*.")
            appendLine("Current Udhaar Balance Due: *${Formatters.inr(due, true)}*")
            appendLine("Instant UPI Payment Link: $upiLink")
            appendLine("UPI ID: ${settings.upiId}")
            appendLine("Please ignore if already paid. Thank you!")
        }
        return dispatch(context, party.phone, messageText, settings, "udhaar_reminder")
    }

    suspend fun sendLedgerStatement(
        context: Context,
        party: Party,
        entryCount: Int,
        settings: ShopSettings
    ): WhatsAppDispatchResult {
        val statusLabel = if (party.balance >= 0) "You Owe (Udhaar)" else "Advance / Payable"
        val messageText = buildString {
            appendLine("*Khata Statement — ${settings.shopName}*")
            appendLine("Party: *${party.name}*")
            appendLine("Total Entries: $entryCount")
            appendLine("Net Balance: *${Formatters.inr(kotlin.math.abs(party.balance), true)}* ($statusLabel)")
            if (party.balance > 0) {
                appendLine("UPI ID for quick settlement: ${settings.upiId}")
            }
        }
        return dispatch(context, party.phone, messageText, settings, "ledger_statement")
    }

    private suspend fun dispatch(
        context: Context,
        phone: String,
        bodyText: String,
        settings: ShopSettings,
        templateName: String
    ): WhatsAppDispatchResult {
        val normalized = normalizePhone(phone)
        if (hasCloudCredentials(settings) && normalized.isNotBlank()) {
            val apiResult = withContext(Dispatchers.IO) {
                runCatching {
                    val url = "https://graph.facebook.com/v21.0/${settings.waPhoneNumberId.trim()}/messages"
                    val payload = JSONObject().apply {
                        put("messaging_product", "whatsapp")
                        put("to", normalized)
                        put("type", "text")
                        put("text", JSONObject().apply {
                            put("preview_url", false)
                            put("body", bodyText)
                        })
                        if (templateName.isNotBlank()) {
                            put("metadata_template_ref", templateName)
                        }
                    }
                    val request = Request.Builder()
                        .url(url)
                        .post(payload.toString().toRequestBody(jsonMediaType))
                        .addHeader("Authorization", "Bearer ${settings.waAccessToken.trim()}")
                        .addHeader("Content-Type", "application/json")
                        .build()
                    client.newCall(request).execute().use { resp ->
                        if (resp.isSuccessful) {
                            WhatsAppDispatchResult(true, true, "Sent via WhatsApp Cloud API to +$normalized")
                        } else {
                            WhatsAppDispatchResult(true, false, "Cloud API HTTP ${resp.code}, opening wa.me fallback...")
                        }
                    }
                }.getOrElse {
                    WhatsAppDispatchResult(true, false, "Cloud API unreachable, opening wa.me fallback...")
                }
            }
            if (apiResult.success) return apiResult
        }

        // Open wa.me deep link fallback cleanly on Android phone
        return withContext(Dispatchers.Main) {
            runCatching {
                val encoded = Uri.encode(bodyText)
                val waUrl = if (normalized.isNotBlank()) {
                    "https://wa.me/$normalized?text=$encoded"
                } else {
                    "https://wa.me/?text=$encoded"
                }
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                WhatsAppDispatchResult(false, true, "Opened WhatsApp (wa.me) for ${phone.ifBlank { "contact" }}")
            }.getOrElse {
                WhatsAppDispatchResult(false, false, "WhatsApp app/browser not available on this device")
            }
        }
    }

    @Suppress("unused")
    fun buildCloudDocumentPayload(
        toPhone: String,
        pdfUrl: String,
        filename: String,
        templateName: String
    ): JSONObject {
        return JSONObject().apply {
            put("messaging_product", "whatsapp")
            put("to", normalizePhone(toPhone))
            put("type", "template")
            put("template", JSONObject().apply {
                put("name", templateName)
                put("language", JSONObject().put("code", "en"))
                put("components", JSONArray().put(
                    JSONObject().apply {
                        put("type", "header")
                        put("parameters", JSONArray().put(
                            JSONObject().apply {
                                put("type", "document")
                                put("document", JSONObject().apply {
                                    put("link", pdfUrl)
                                    put("filename", filename)
                                })
                            }
                        ))
                    }
                ))
            })
        }
    }
}

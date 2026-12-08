package com.example.data.service

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import java.io.ByteArrayOutputStream
import java.util.Locale

object QrBarcodeGenerator {

    fun buildUpiUri(
        upiId: String,
        payeeName: String,
        amount: Double,
        note: String = "Invoice Payment"
    ): String {
        val pa = Uri.encode(upiId.trim())
        val pn = Uri.encode(payeeName.trim())
        val tn = Uri.encode(note.trim())
        val am = String.format(Locale.US, "%.2f", amount.coerceAtLeast(0.0))
        return "upi://pay?pa=$pa&pn=$pn&am=$am&cu=INR&tn=$tn"
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.parseColor("#0F172A") else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        }.getOrNull()
    }

    fun generateQrImageBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
        return generateQrBitmap(content, sizePx)?.asImageBitmap()
    }

    fun generateQrBase64Png(content: String, sizePx: Int = 260): String {
        val bmp = generateQrBitmap(content, sizePx) ?: return ""
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun generateBarcodeImageBitmap(code: String, widthPx: Int = 600, heightPx: Int = 160): ImageBitmap? {
        val clean = code.trim()
        if (clean.isBlank()) return null
        return runCatching {
            val bitMatrix = MultiFormatWriter().encode(
                clean,
                BarcodeFormat.CODE_128,
                widthPx,
                heightPx
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.parseColor("#0F172A") else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }.asImageBitmap()
        }.getOrNull()
    }

    fun generateRandomEan13(): String {
        val base12 = "890101" + (100000..999999).random().toString()
        var sum = 0
        base12.forEachIndexed { idx, ch ->
            val digit = ch.digitToInt()
            sum += if (idx % 2 == 0) digit else digit * 3
        }
        val checkDigit = (10 - (sum % 10)) % 10
        return "$base12$checkDigit"
    }
}

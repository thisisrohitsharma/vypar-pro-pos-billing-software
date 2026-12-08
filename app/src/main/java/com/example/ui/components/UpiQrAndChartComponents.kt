package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Formatters
import com.example.data.model.PaymentStatus
import com.example.data.service.QrBarcodeGenerator
import com.example.ui.theme.AmberDarkText
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonDarkText
import com.example.ui.theme.CrimsonSoftBg
import com.example.ui.theme.EmeraldDarkText
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.RoyalFintechBlue
import com.example.ui.theme.TextMutedSlate
import com.example.ui.viewmodel.DailyTrendPoint

@Composable
fun PaymentStatusBadge(
    status: PaymentStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        PaymentStatus.PAID -> EmeraldSoftBg to EmeraldDarkText
        PaymentStatus.UDHAAR -> CrimsonSoftBg to CrimsonDarkText
        PaymentStatus.PARTIAL -> AmberSoftBg to AmberDarkText
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg
    ) {
        Text(
            text = status.badge,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun UpiQrCodeView(
    upiId: String,
    payeeName: String,
    amount: Double,
    note: String,
    size: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    val uri = remember(upiId, payeeName, amount, note) {
        QrBarcodeGenerator.buildUpiUri(upiId, payeeName, amount, note)
    }
    val qrBitmap = remember(uri) {
        QrBarcodeGenerator.generateQrImageBitmap(uri, 480)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap,
                    contentDescription = "UPI Payment QR Code for $upiId",
                    modifier = Modifier.size(size)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(size)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Set UPI ID in Settings", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(
                text = upiId.ifBlank { "No UPI ID configured" },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Exact Amount: ${Formatters.inr(amount, true)}",
                style = MaterialTheme.typography.labelSmall,
                color = RoyalFintechBlue
            )
        }
    }
}

@Composable
fun BarcodeVisualStrip(
    code: String,
    modifier: Modifier = Modifier
) {
    val bmp = remember(code) {
        QrBarcodeGenerator.generateBarcodeImageBitmap(code, 540, 120)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Barcode $code",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentScale = ContentScale.FillBounds
                )
            }
            Text(
                text = code.ifBlank { "No barcode" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ProductThumbnail(
    photoUri: String,
    category: String,
    accentHex: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val tintColor = remember(accentHex) {
        runCatching { Color(android.graphics.Color.parseColor(accentHex)) }.getOrDefault(RoyalFintechBlue)
    }
    val icon = when (category.lowercase()) {
        "dairy", "oil & ghee" -> Icons.Filled.ShoppingBag
        "staples" -> Icons.Filled.Inventory2
        "beverages", "snacks" -> Icons.Filled.ShoppingBag
        "home care", "personal care" -> Icons.Filled.ElectricalServices
        "lighting" -> Icons.Filled.Lightbulb
        "appliances" -> Icons.Filled.Toys
        "cables & wires" -> Icons.Filled.Cable
        "electronics" -> Icons.Filled.Devices
        else -> Icons.Filled.Inventory2
    }

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(10.dp),
        color = tintColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tintColor.copy(alpha = 0.25f))
    ) {
        if (photoUri.isNotBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = category,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(size * 0.52f)
                )
            }
        }
    }
}

@Composable
fun SalesCollectionTrendChart(
    points: List<DailyTrendPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = remember(points) {
        (points.maxOfOrNull { maxOf(it.sales, it.collection) } ?: 0.0).coerceAtLeast(1000.0)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendChip(color = RoyalFintechBlue, label = "Sales (₹)")
            LegendChip(color = EmeraldMoneyIn, label = "Collection (₹)")
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Peak: ${Formatters.inr(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedSlate
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val gridLines = 3
            for (i in 0..gridLines) {
                val y = size.height * (i.toFloat() / gridLines)
                drawLine(
                    color = BorderSlate,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.28f).coerceIn(8.dp.toPx(), 20.dp.toPx())
            val gap = 3.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotWidth + slotWidth / 2f
                val salesH = ((pt.sales / maxVal).toFloat() * (size.height - 8.dp.toPx())).coerceAtLeast(
                    if (pt.sales > 0) 6.dp.toPx() else 2.dp.toPx()
                )
                val collH = ((pt.collection / maxVal).toFloat() * (size.height - 8.dp.toPx())).coerceAtLeast(
                    if (pt.collection > 0) 6.dp.toPx() else 2.dp.toPx()
                )

                drawRoundRect(
                    color = RoyalFintechBlue,
                    topLeft = Offset(centerX - barWidth - gap / 2f, size.height - salesH),
                    size = Size(barWidth, salesH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = EmeraldMoneyIn,
                    topLeft = Offset(centerX + gap / 2f, size.height - collH),
                    size = Size(barWidth, collH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedSlate,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

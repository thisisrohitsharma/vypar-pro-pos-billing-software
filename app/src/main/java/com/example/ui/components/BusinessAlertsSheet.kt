package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.Party
import com.example.data.model.Product
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.AlertCrimsonRed
import com.example.ui.theme.AlertRedSoftBg
import com.example.ui.theme.EmeraldMoneyIn
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.VyaparBrandRed
import com.example.ui.theme.VyaparDeepNavy
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.BusinessAlerts
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessAlertsSheet(
    alerts: BusinessAlerts,
    onRestockProduct: (Product) -> Unit,
    onSendWhatsAppReminder: (Party) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = VyaparBrandRed
                    )
                    Column {
                        Text("Business Alerts", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${alerts.totalCount} active notifications",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close alerts")
                }
            }

            HorizontalDivider(color = HairlineBorder)

            if (alerts.totalCount == 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "All stock levels and customer ledgers are healthy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldMoneyIn,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    if (alerts.lowStockProducts.isNotEmpty()) {
                        item {
                            Text(
                                text = "Low Stock Alerts (${alerts.lowStockProducts.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertCrimsonRed
                            )
                        }
                        items(alerts.lowStockProducts, key = { "ls_${it.id}" }) { prod ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AlertRedSoftBg,
                                border = BorderStroke(1.dp, AlertCrimsonRed.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = AlertCrimsonRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, style = MaterialTheme.typography.titleSmall, color = VyaparDeepNavy)
                                        Text(
                                            text = "Only ${Formatters.qty(prod.stockQty)} ${prod.unit} left (Below min ${Formatters.qty(prod.lowStockThreshold)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AlertCrimsonRed
                                        )
                                    }
                                    Button(
                                        onClick = { onRestockProduct(prod) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ActionBlue, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("alert_restock_${prod.id}")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Restock", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    if (alerts.udhaarDueParties.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Udhaar Due Alerts (${alerts.udhaarDueParties.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertCrimsonRed
                            )
                        }
                        items(alerts.udhaarDueParties, key = { "ud_${it.id}" }) { party ->
                            val daysAgo = TimeUnit.MILLISECONDS.toDays(
                                (System.currentTimeMillis() - party.lastActivityMillis).coerceAtLeast(0L)
                            ).coerceAtLeast(1L)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(party.name, style = MaterialTheme.typography.titleSmall, color = VyaparDeepNavy)
                                        Text(
                                            text = "${Formatters.inr(party.balance)} Udhaar overdue by $daysAgo ${if (daysAgo == 1L) "day" else "days"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AlertCrimsonRed
                                        )
                                    }
                                    Button(
                                        onClick = { onSendWhatsAppReminder(party) },
                                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("alert_remind_${party.id}")
                                    ) {
                                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remind", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderReceiptEntity
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.StoreUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    uiState: StoreUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDefaultVertical: (Boolean) -> Unit,
    onSetShowHalftone: (Boolean) -> Unit,
    onUpdateReaderName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    var showNameDialog by remember { mutableStateOf(false) }
    var selectedReceipt by remember { mutableStateOf<OrderReceiptEntity?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = "READER PROFILE",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Collector Identity Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.outlineSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.preferences.readerName.take(1).uppercase(),
                                fontFamily = BebasNeueFamily,
                                fontSize = 28.sp,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.preferences.readerName,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Free Archive Member • Local Offline Shelf",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showNameDialog = true },
                            modifier = Modifier.testTag("profile_edit_name_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit reader name")
                        }
                    }
                }
            }

            // Live Collector Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "CLAIMED",
                        value = uiState.stats.ownedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "PAGES READ",
                        value = uiState.stats.pagesRead.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "MSRP SAVED",
                        value = String.format(Locale.US, "$%.2f", uiState.stats.totalMsrpSaved),
                        accent = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }

            // Theme & Reader Preferences
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Display & Reader")
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.outlineSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Store Theme", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = uiState.themeMode == mode,
                                        onClick = { onSetThemeMode(mode) },
                                        label = { Text(mode.label, maxLines = 1) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("theme_chip_${mode.name.lowercase()}")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Default Vertical Strip Mode", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Scroll comics continuously instead of horizontal page flips.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.preferences.defaultVerticalScroll,
                                    onCheckedChange = onSetDefaultVertical
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Print Halftone Grain", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Subtle Ben-Day dot overlay inside comic panels for print realism.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.preferences.showHalftoneTexture,
                                    onCheckedChange = onSetShowHalftone
                                )
                            }
                        }
                    }
                }
            }

            // Past Free Order Receipts
            item {
                SectionHeader(title = "Order Receipts (${uiState.orderReceipts.size})")
            }

            if (uiState.orderReceipts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "Claim any free comic to generate your first digital archive receipt.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.orderReceipts, key = { it.orderId }) { receipt ->
                    val dateStr = remember(receipt.createdAt) {
                        SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(receipt.createdAt))
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReceipt = receipt }
                            .testTag("receipt_row_${receipt.orderId}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.outlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = receipt.orderId,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$dateStr • ${receipt.itemCount} comic(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "\$0.00",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.freeGreen
                                )
                                Text(
                                    text = String.format(Locale.US, "Saved $%.2f", receipt.totalMsrpSaved),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(uiState.preferences.readerName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Edit Collector Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateReaderName(nameInput)
                    showNameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    selectedReceipt?.let { receipt ->
        AlertDialog(
            onDismissRequest = { selectedReceipt = null },
            title = { Text("Archive Receipt") },
            text = { DigitalReceiptCard(receipt = receipt) },
            confirmButton = {
                TextButton(onClick = { selectedReceipt = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (accent) ext.freeGreenContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (accent) ext.freeGreen.copy(alpha = 0.25f) else ext.outlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = BebasNeueFamily,
                fontSize = 26.sp,
                lineHeight = 26.sp,
                color = if (accent) ext.onFreeGreenContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (accent) ext.onFreeGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderReceiptEntity
import com.example.data.repository.StoreRepository
import com.example.ui.components.ComicCoverArt
import com.example.ui.components.EmptyShelfState
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.viewmodel.StoreUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BagScreen(
    uiState: StoreUiState,
    onBack: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearBag: () -> Unit,
    onBrowseStore: () -> Unit,
    onGoToLibrary: () -> Unit,
    onComicClick: (String) -> Unit,
    onCheckout: (String, (OrderReceiptEntity) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    var supportNote by remember { mutableStateOf("") }
    var confirmedReceipt by remember { mutableStateOf<OrderReceiptEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("bag_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = if (confirmedReceipt != null) "ORDER RECEIPT" else "CLAIM BAG (${uiState.bagComics.size})",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                if (confirmedReceipt == null && uiState.bagComics.isNotEmpty()) {
                    TextButton(
                        onClick = onClearBag,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Clear")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val receipt = confirmedReceipt
            if (receipt != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ext.freeGreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Order Confirmed",
                                tint = ext.freeGreen,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "CLAIMED FOR \$0.00",
                                fontFamily = BebasNeueFamily,
                                fontSize = 34.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Added instantly to your Library & offline shelf.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        DigitalReceiptCard(receipt = receipt)
                    }
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onGoToLibrary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("receipt_go_library_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.freeGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Open My Library", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onBrowseStore,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Continue Browsing Store")
                            }
                        }
                    }
                }
            } else if (uiState.bagComics.isEmpty()) {
                EmptyShelfState(
                    title = "Your claim bag is empty",
                    subtitle = "Browse free graphic novels and add any edition to claim them together with one digital receipt.",
                    icon = Icons.Filled.ShoppingBag,
                    ctaLabel = "Explore Free Store",
                    onCtaClick = onBrowseStore,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.bagComics, key = { it.id }) { comic ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onComicClick(comic.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.outlineSubtle)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ComicCoverArt(
                                    comic = comic,
                                    showFreeStamp = false,
                                    showTitleOverlay = false,
                                    cornerRadius = 6.dp,
                                    elevation = 3.dp,
                                    modifier = Modifier.width(56.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(comic.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${comic.publisher} • ${comic.issueLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = String.format(Locale.US, "$%.2f", comic.originalMsrp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                        Text(
                                            text = "\$0.00 FREE",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ext.freeGreen
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveItem(comic.id) },
                                    modifier = Modifier.testTag("bag_remove_${comic.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove ${comic.title}"
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = supportNote,
                            onValueChange = { supportNote = it },
                            label = { Text("Optional memo for receipt (e.g. Weekend reading)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Order Summary Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.outlineSubtle)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("ORDER SUMMARY", style = MaterialTheme.typography.headlineLarge)
                                SummaryLine(
                                    label = "Retail Value (${uiState.bagComics.size} items)",
                                    value = String.format(Locale.US, "$%.2f", uiState.bagOriginalTotal)
                                )
                                SummaryLine(
                                    label = "Free Archive Store Discount",
                                    value = String.format(Locale.US, "-$%.2f", uiState.bagOriginalTotal),
                                    valueColor = ext.freeGreen
                                )
                                SummaryLine(label = "Digital Delivery / Tax", value = "\$0.00")
                                HorizontalDivider(color = ext.outlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Total Due", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = "\$0.00",
                                        fontFamily = BebasNeueFamily,
                                        fontSize = 30.sp,
                                        color = ext.freeGreen
                                    )
                                }
                                Text(
                                    text = "No payment card required. Instant permanent digital license added to your device library.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                onCheckout(supportNote) { receipt ->
                                    confirmedReceipt = receipt
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("checkout_claim_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Claim Free Order • \$0.00", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun DigitalReceiptCard(
    receipt: OrderReceiptEntity,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    val items = remember(receipt.itemsPayload) {
        StoreRepository.deserializeReceiptItems(receipt.itemsPayload)
    }
    val dateLabel = remember(receipt.createdAt) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US).format(Date(receipt.createdAt))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("INKPANEL ARCHIVE RECEIPT", fontFamily = BebasNeueFamily, fontSize = 22.sp)
                    Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = receipt.orderId,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = ext.outlineSubtle)

            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${item.sku} • ${item.licenseShort}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format(Locale.US, "$%.2f", item.originalMsrp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Text(
                            text = "\$0.00",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.freeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (receipt.supportNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "Note: ${receipt.supportNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(color = ext.outlineSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL SAVED (MSRP)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(
                    String.format(Locale.US, "$%.2f", receipt.totalMsrpSaved),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.freeGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("AMOUNT PAID", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("\$0.00 USD", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            // Crisp realistic barcode drawn on Canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(38.dp)
                ) {
                    val code = receipt.barcodeValue
                    var x = 0f
                    var i = 0
                    val ink = Color(0xFF141418)
                    val whiteBg = Color(0xFFFBF6EA)
                    drawRect(color = whiteBg)
                    while (x < size.width - 8f) {
                        val digit = code[i % code.length].digitToIntOrNull() ?: 3
                        val barW = 2.5f + (digit % 3) * 2.2f
                        val gapW = 2.2f + ((digit + i) % 3) * 2f
                        drawRect(
                            color = ink,
                            topLeft = Offset(x + 4f, 4f),
                            size = Size(barW.coerceAtMost(size.width - x - 8f), size.height - 8f)
                        )
                        x += barW + gapW
                        i++
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = receipt.barcodeValue,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

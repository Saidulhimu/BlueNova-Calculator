package com.example.calculator.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.data.CalculationEntity
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val historyItems by viewModel.historyItems.collectAsState()
    val searchQuery by viewModel.historySearchQuery.collectAsState()
    val categoryFilter by viewModel.historyCategoryFilter.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language
    val context = LocalContext.current

    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val categories = listOf("ALL", "PINNED", "STANDARD", "SCIENTIFIC", "FINANCIAL")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // TOP CONTROLS: SEARCH & ACTIONS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.get("tab_history", lang),
                color = TextWhite,
                fontSize = 20.sp,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold
            )

            Row {
                // Export CSV / Text
                IconButton(
                    onClick = {
                        if (historyItems.isNotEmpty()) {
                            val csvContent = buildString {
                                append("ID,Expression,Result,Category,Date\n")
                                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                historyItems.forEach { item ->
                                    val dateStr = sdf.format(Date(item.timestamp))
                                    append("${item.id},\"${item.expression.replace("\"", "\"\"")}\",\"${item.result.replace("\"", "\"\"")}\",${item.category},$dateStr\n")
                                }
                            }
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, csvContent)
                                type = "text/csv"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Calculations CSV"))
                        }
                    },
                    enabled = historyItems.isNotEmpty()
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Export History", tint = CyanAccent)
                }

                // Clear History
                IconButton(
                    onClick = { showClearConfirmDialog = true },
                    enabled = historyItems.isNotEmpty()
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear History", tint = DangerRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // SEARCH BAR
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setHistorySearchQuery(it) },
            placeholder = { Text(AppStrings.get("search_history", lang), color = TextMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IceBlue) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setHistorySearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextMuted)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = DarkBlueBorder,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedContainerColor = DarkNavy.copy(alpha = 0.8f),
                unfocusedContainerColor = DarkNavy.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // FILTER CHIPS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = categoryFilter == cat,
                    onClick = { viewModel.setHistoryCategoryFilter(cat) },
                    label = {
                        Text(
                            text = if (cat == "PINNED") "⭐ Pinned" else cat,
                            fontSize = 11.sp,
                            fontWeight = if (categoryFilter == cat) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // HISTORY LIST
        if (historyItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.HistoryToggleOff,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = AppStrings.get("history_empty", lang),
                        color = TextMuted,
                        fontSize = 15.sp,
                        fontFamily = OutfitFontFamily
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historyItems, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onPin = { viewModel.togglePinHistory(item) },
                        onCopy = { viewModel.copyToClipboard(item.result, "Calculation Result") },
                        onUseInCalculator = {
                            viewModel.setExpressionDirectly(item.expression)
                            viewModel.selectTab(0) // Switch to Calculator
                        },
                        onDelete = { viewModel.deleteHistoryItem(item) }
                    )
                }
            }
        }
    }

    // Clear confirmation dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = DarkNavy,
            title = { Text(AppStrings.get("clear_history", lang), color = TextWhite) },
            text = { Text(AppStrings.get("clear_history_confirm", lang), color = IceBlue) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllHistory(preservePinned = true)
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(AppStrings.get("delete_item", lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(AppStrings.get("cancel", lang), color = TextWhite)
                }
            }
        )
    }
}

@Composable
private fun HistoryItemCard(
    item: CalculationEntity,
    onPin: () -> Unit,
    onCopy: () -> Unit,
    onUseInCalculator: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val dateStr = remember(item.timestamp) { sdf.format(Date(item.timestamp)) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)),
        color = DarkBlueCard.copy(alpha = 0.65f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (item.isPinned) NeonCyan.copy(alpha = 0.6f) else DarkBlueBorder.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header: Category, Date, Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = DarkBlueSurface,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.category,
                            color = IceBlue,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = dateStr, color = TextMuted, fontSize = 11.sp)
                }

                Row {
                    IconButton(onClick = onPin, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (item.isPinned) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Pin",
                            tint = if (item.isPinned) OperatorOrange else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Expression
            Text(
                text = item.expression,
                color = TextWhite.copy(alpha = 0.9f),
                fontSize = 15.sp,
                fontFamily = JetBrainsMonoFontFamily
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Result + Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "= ${item.result}",
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onUseInCalculator,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlueDark),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Use", fontSize = 11.sp, color = TextWhite)
                    }

                    IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = IceBlue, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

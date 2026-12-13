package com.example.calculator.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.currency.CurrencyInfo
import com.example.calculator.currency.SupportedCurrencies
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val conversionState by viewModel.conversionState.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var isSelectingBase by remember { mutableStateOf(false) }
    var isSelectingTarget by remember { mutableStateOf(false) }
    var amountInputText by remember { mutableStateOf("100") }
    var swapRotation by remember { mutableStateOf(0f) }
    val animatedRotation by animateFloatAsState(targetValue = swapRotation, label = "swap_rotation")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // TOP HEADER BAR WITH REFRESH
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = AppStrings.get("live_currency", lang),
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                )
                // Rate status badge (Live vs Offline Cached)
                val statusText = when {
                    conversionState.isLoading -> "Updating rates..."
                    conversionState.isLive -> AppStrings.get("rate_live", lang)
                    conversionState.isOfflineCached -> AppStrings.get("rate_offline", lang)
                    conversionState.errorMessage != null -> "Rates unavailable"
                    else -> "Ready"
                }
                val statusColor = when {
                    conversionState.isLive -> SuccessGreen
                    conversionState.isOfflineCached -> OperatorOrange
                    conversionState.errorMessage != null -> DangerRed
                    else -> IceBlue
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = statusText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            IconButton(
                onClick = { viewModel.loadCurrencyRates(forceRefresh = true) },
                enabled = !conversionState.isLoading
            ) {
                if (conversionState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = CyanAccent)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh rates", tint = CyanAccent)
                }
            }
        }

        // CONVERTED RESULT HERO CARD
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.75f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${viewModel.formatNumber(conversionState.inputAmount)} ${conversionState.baseCurrency.code} =",
                    color = IceBlue,
                    fontSize = 14.sp
                )
                val convertedText = if (conversionState.convertedAmount != null) {
                    "${conversionState.targetCurrency.symbol} ${viewModel.formatNumber(conversionState.convertedAmount!!)}"
                } else if (conversionState.isLoading) {
                    "Calculating..."
                } else {
                    "Unavailable"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = convertedText,
                        color = NeonCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OutfitFontFamily
                    )
                    IconButton(
                        onClick = {
                            if (conversionState.convertedAmount != null) {
                                viewModel.copyToClipboard(conversionState.convertedAmount.toString(), "Converted Currency")
                            }
                        }
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = IceBlue)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(8.dp))

                // Exchange Rate formula: 1 BASE = X TARGET
                if (conversionState.exchangeRate != null) {
                    Text(
                        text = "1 ${conversionState.baseCurrency.code} = ${String.format(Locale.US, "%.4f", conversionState.exchangeRate)} ${conversionState.targetCurrency.code}",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (conversionState.lastUpdatedTimestamp != null) {
                    val dateFormatted = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                        .format(Date(conversionState.lastUpdatedTimestamp!!))
                    Text(
                        text = "${AppStrings.get("last_updated", lang)}: $dateFormatted",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // AMOUNT INPUT FIELD
        OutlinedTextField(
            value = amountInputText,
            onValueChange = {
                amountInputText = it
                val parsed = it.toDoubleOrNull() ?: 0.0
                viewModel.setCurrencyInputAmount(parsed)
            },
            label = { Text("Amount to Convert", color = IceBlue) },
            leadingIcon = {
                Text(
                    text = conversionState.baseCurrency.symbol,
                    color = NeonCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = DarkBlueBorder,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedContainerColor = DarkBlueSurface.copy(alpha = 0.6f),
                unfocusedContainerColor = DarkBlueSurface.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // QUICK AMOUNT PRESETS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("100" to 100.0, "500" to 500.0, "1,000" to 1000.0, "10,000" to 10000.0, "1 Lakh (100K)" to 100000.0, "1 Crore (10M)" to 10000000.0).forEach { (label, amt) ->
                SuggestionChip(
                    onClick = {
                        amountInputText = amt.toInt().toString()
                        viewModel.setCurrencyInputAmount(amt)
                    },
                    label = { Text(label, fontSize = 11.sp, color = IceBlue) }
                )
            }
        }

        // CURRENCY SELECTORS & SWAPPER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Source Currency Card
            CurrencyPickerCard(
                currency = conversionState.baseCurrency,
                label = "From",
                onClick = { isSelectingBase = true },
                modifier = Modifier.weight(1f)
            )

            // Swap Button
            IconButton(
                onClick = {
                    swapRotation += 180f
                    viewModel.swapCurrencies()
                },
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .clip(CircleShape)
                    .background(ElectricBlueDark)
                    .rotate(animatedRotation)
                    .size(44.dp)
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Swap currencies", tint = TextWhite)
            }

            // Target Currency Card
            CurrencyPickerCard(
                currency = conversionState.targetCurrency,
                label = "To",
                onClick = { isSelectingTarget = true },
                modifier = Modifier.weight(1f)
            )
        }

        // DISCLAIMER NOTICE
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkNavy.copy(alpha = 0.7f),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = IceBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.get("indicative_notice", lang),
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }

    // SEARCHABLE CURRENCY SELECTOR MODAL BOTTOM SHEET
    if (isSelectingBase || isSelectingTarget) {
        CurrencySelectorBottomSheet(
            title = if (isSelectingBase) "Select Source Currency" else "Select Target Currency",
            onDismiss = {
                isSelectingBase = false
                isSelectingTarget = false
            },
            onSelect = { selected ->
                if (isSelectingBase) {
                    viewModel.setBaseCurrency(selected)
                    isSelectingBase = false
                } else {
                    viewModel.setTargetCurrency(selected)
                    isSelectingTarget = false
                }
            }
        )
    }
}

@Composable
private fun CurrencyPickerCard(
    currency: CurrencyInfo,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = DarkBlueSurface.copy(alpha = 0.8f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, color = TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = currency.flag, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = currency.code,
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currency.name,
                        color = IceBlue,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySelectorBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    onSelect: (CurrencyInfo) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery) {
        SupportedCurrencies.ALL.filter { c ->
            searchQuery.isBlank() ||
                    c.code.contains(searchQuery, ignoreCase = true) ||
                    c.name.contains(searchQuery, ignoreCase = true) ||
                    c.country.contains(searchQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkNavy,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(text = title, color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search currency or country...", color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IceBlue) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = DarkBlueBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(item) },
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.flag, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.code} - ${item.name}",
                                    color = TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(text = item.country, color = TextMuted, fontSize = 12.sp)
                            }
                            Text(text = item.symbol, color = NeonCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Divider(color = DarkBlueBorder.copy(alpha = 0.25f))
                }
            }
        }
    }
}

package com.example.calculator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.MathEngine
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.components.CalculatorButtonType
import com.example.calculator.ui.components.GlassCalculatorButton
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*

@Composable
fun CalculatorScreen(
    viewModel: MainViewModel,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsState()
    val livePreview by viewModel.livePreviewResult.collectAsState()
    val finalResult by viewModel.finalResult.collectAsState()
    val error by viewModel.calculatorError.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()

    var showLargeNumberShortcuts by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP CONTROL BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Angle mode badge
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.toggleAngleMode() },
                color = DarkBlueSurface.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = userPrefs.angleMode.name,
                    color = CyanAccent,
                    fontSize = 12.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Number system badge
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        viewModel.preferencesManager.setSouthAsianGrouping(!userPrefs.useSouthAsianGrouping)
                    },
                color = DarkBlueSurface.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (userPrefs.useSouthAsianGrouping) "Lakh/Crore" else "Million/Billion",
                    color = IceBlue,
                    fontSize = 12.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        val toCopy = finalResult.ifEmpty { livePreview.ifEmpty { expression } }
                        viewModel.copyToClipboard(toCopy)
                    },
                    modifier = Modifier.testTag("btn_copy")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy result",
                        tint = IceBlue
                    )
                }

                IconButton(
                    onClick = { viewModel.pasteFromClipboard() },
                    modifier = Modifier.testTag("btn_paste")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPaste,
                        contentDescription = "Paste",
                        tint = IceBlue
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("btn_settings")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = CyanAccent
                    )
                }
            }
        }

        // CALCULATION DISPLAY (APPLE STYLE WITH FUTURISTIC GLASS)
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(vertical = 8.dp),
            backgroundColor = DarkBlueCard.copy(alpha = 0.45f),
            borderColor = DarkBlueBorder.copy(alpha = 0.6f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Expression Row
                val exprScroll = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(exprScroll, reverseScrolling = true),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = expression.ifEmpty { "0" },
                        color = if (expression.isEmpty()) TextMuted else TextWhite.copy(alpha = 0.85f),
                        fontSize = if (expression.length > 18) 22.sp else 28.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.testTag("display_expression")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Result Row
                val displayResult = when {
                    error != null -> error!!
                    finalResult.isNotEmpty() -> finalResult
                    livePreview.isNotEmpty() -> "= $livePreview"
                    else -> ""
                }

                val resultScroll = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(resultScroll, reverseScrolling = true),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = displayResult,
                        color = if (error != null) DangerRed else NeonCyan,
                        fontSize = if (displayResult.length > 12) 38.sp else 48.sp,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.testTag("display_result")
                    )
                }
            }
        }

        // QUICK FINANCIAL / LARGE NUMBER SHORTCUTS ROW
        AnimatedVisibility(visible = showLargeNumberShortcuts) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "00" to "00",
                    "000" to "000",
                    "Lakh (10⁵)" to "*100000",
                    "Crore (10⁷)" to "*10000000",
                    "Million (10⁶)" to "*1000000",
                    "Billion (10⁹)" to "*1000000000",
                    "15% VAT" to "*0.15",
                    "5% VAT" to "*0.05"
                ).forEach { (label, value) ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.onKeypadInput(value)
                            },
                        color = DarkBlueSurface.copy(alpha = 0.8f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = label,
                            color = IceBlue,
                            fontSize = 12.sp,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // KEYPAD (4x5 GRID)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: AC, (), %, ÷
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCalculatorButton(
                    text = "AC",
                    onClick = { viewModel.onKeypadInput("AC") },
                    type = CalculatorButtonType.ACTION,
                    hapticEnabled = userPrefs.hapticEnabled,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_ac"
                )
                GlassCalculatorButton(
                    text = "( )",
                    onClick = { viewModel.onKeypadInput("()") },
                    type = CalculatorButtonType.ACTION,
                    hapticEnabled = userPrefs.hapticEnabled,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_paren"
                )
                GlassCalculatorButton(
                    text = "%",
                    onClick = { viewModel.onKeypadInput("%") },
                    type = CalculatorButtonType.ACTION,
                    hapticEnabled = userPrefs.hapticEnabled,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_percent"
                )
                GlassCalculatorButton(
                    text = "÷",
                    onClick = { viewModel.onKeypadInput("÷") },
                    type = CalculatorButtonType.OPERATOR,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_div"
                )
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("7", "8", "9").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(64.dp),
                        testTag = "btn_$num"
                    )
                }
                GlassCalculatorButton(
                    text = "×",
                    onClick = { viewModel.onKeypadInput("×") },
                    type = CalculatorButtonType.OPERATOR,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_mul"
                )
            }

            // Row 3: 4, 5, 6, -
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("4", "5", "6").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(64.dp),
                        testTag = "btn_$num"
                    )
                }
                GlassCalculatorButton(
                    text = "−",
                    onClick = { viewModel.onKeypadInput("-") },
                    type = CalculatorButtonType.OPERATOR,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_sub"
                )
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("1", "2", "3").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(64.dp),
                        testTag = "btn_$num"
                    )
                }
                GlassCalculatorButton(
                    text = "+",
                    onClick = { viewModel.onKeypadInput("+") },
                    type = CalculatorButtonType.OPERATOR,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_add"
                )
            }

            // Row 5: DEL / ±, 0, ., =
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCalculatorButton(
                    text = "DEL",
                    onClick = { viewModel.onKeypadInput("DEL") },
                    type = CalculatorButtonType.ACTION,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_del"
                )
                GlassCalculatorButton(
                    text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits("0") else "0",
                    onClick = { viewModel.onKeypadInput("0") },
                    type = CalculatorButtonType.NUMBER,
                    hapticEnabled = userPrefs.hapticEnabled,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_0"
                )
                GlassCalculatorButton(
                    text = ".",
                    onClick = { viewModel.onKeypadInput(".") },
                    type = CalculatorButtonType.NUMBER,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_dot"
                )
                GlassCalculatorButton(
                    text = "=",
                    onClick = { viewModel.onEqualsPressed(category = "STANDARD") },
                    type = CalculatorButtonType.EQUALS,
                    hapticEnabled = userPrefs.hapticEnabled,
                    fontSize = 32.sp,
                    modifier = Modifier.weight(1f).height(64.dp),
                    testTag = "btn_equals"
                )
            }
        }
    }
}

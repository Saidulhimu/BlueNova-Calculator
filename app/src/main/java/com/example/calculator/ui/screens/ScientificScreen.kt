package com.example.calculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.MathEngine
import com.example.calculator.ui.components.CalculatorButtonType
import com.example.calculator.ui.components.GlassCalculatorButton
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*

@Composable
fun ScientificScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsState()
    val livePreview by viewModel.livePreviewResult.collectAsState()
    val finalResult by viewModel.finalResult.collectAsState()
    val error by viewModel.calculatorError.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()
    val is2nd by viewModel.isSecondFunctionActive.collectAsState()
    val memoryVal by viewModel.memoryValue.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP CONTROLS & MEMORY BAR
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Angle Mode Badge (DEG / RAD)
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.toggleAngleMode() },
                    color = DarkBlueSurface.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = userPrefs.angleMode.name,
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // 2nd Function Toggle Badge
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.toggleSecondFunction() },
                    color = if (is2nd) ElectricBlue else DarkBlueSurface.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (is2nd) IceBlue else DarkBlueBorder)
                ) {
                    Text(
                        text = "2nd",
                        color = if (is2nd) TextWhite else IceBlue,
                        fontSize = 12.sp,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Copy result
                IconButton(
                    onClick = {
                        val toCopy = finalResult.ifEmpty { livePreview.ifEmpty { expression } }
                        viewModel.copyToClipboard(toCopy)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy result",
                        tint = IceBlue
                    )
                }
            }

            // Memory Operations Bar: MC, MR, M+, M-, MS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "MC" to { viewModel.memoryClear() },
                    "MR" to { viewModel.memoryRecall() },
                    "M+" to { viewModel.memoryAdd() },
                    "M-" to { viewModel.memorySubtract() },
                    "MS" to { viewModel.memoryStore() }
                ).forEach { (label, action) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { action() },
                        color = if (label == "MR" && memoryVal != 0.0) ElectricBlueDark else DarkBlueCard.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = label,
                            color = if (label == "MR" && memoryVal != 0.0) NeonCyan else IceBlue,
                            fontSize = 12.sp,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // DISPLAY CARD
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(vertical = 4.dp),
            backgroundColor = DarkBlueCard.copy(alpha = 0.45f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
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
                        fontSize = 20.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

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
                        fontSize = if (displayResult.length > 12) 32.sp else 38.sp,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }
        }

        // SCIENTIFIC FUNCTIONS (5x7 Compact Dense Grid)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Row 1: sin/asin, cos/acos, tan/atan, ln, log
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val sinLabel = if (is2nd) "asin" else "sin"
                val cosLabel = if (is2nd) "acos" else "cos"
                val tanLabel = if (is2nd) "atan" else "tan"

                listOf(sinLabel, cosLabel, tanLabel, "ln", "log").forEach { fn ->
                    GlassCalculatorButton(
                        text = fn,
                        onClick = { viewModel.onScientificKeypadInput(fn) },
                        type = CalculatorButtonType.SCIENTIFIC,
                        fontSize = 15.sp,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(46.dp)
                    )
                }
            }

            // Row 2: sinh/asinh, cosh/acosh, tanh/atanh, e^x, 10^x
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val sinhLabel = if (is2nd) "asinh" else "sinh"
                val coshLabel = if (is2nd) "acosh" else "cosh"
                val tanhLabel = if (is2nd) "atanh" else "tanh"

                listOf(sinhLabel, coshLabel, tanhLabel, "e^x", "1/x").forEach { fn ->
                    GlassCalculatorButton(
                        text = fn,
                        onClick = { viewModel.onScientificKeypadInput(fn) },
                        type = CalculatorButtonType.SCIENTIFIC,
                        fontSize = 14.sp,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(46.dp)
                    )
                }
            }

            // Row 3: x^2, x^y, sqrt, cbrt, x!
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("x²" to "x^2", "xʸ" to "x^y", "√" to "sqrt", "∛" to "cbrt", "x!" to "x!").forEach { (label, code) ->
                    GlassCalculatorButton(
                        text = label,
                        onClick = { viewModel.onScientificKeypadInput(code) },
                        type = CalculatorButtonType.SCIENTIFIC,
                        fontSize = 16.sp,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(46.dp)
                    )
                }
            }

            // Row 4: π, e, |x|, nPr, nCr
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("π" to "pi", "e" to "e", "|x|" to "|x|", "nPr" to "nPr", "nCr" to "nCr").forEach { (label, code) ->
                    GlassCalculatorButton(
                        text = label,
                        onClick = { viewModel.onScientificKeypadInput(code) },
                        type = CalculatorButtonType.SCIENTIFIC,
                        fontSize = 15.sp,
                        hapticEnabled = userPrefs.hapticEnabled,
                        modifier = Modifier.weight(1f).height(46.dp)
                    )
                }
            }

            // Row 5: AC, (, ), %, ÷
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassCalculatorButton("AC", { viewModel.onKeypadInput("AC") }, type = CalculatorButtonType.ACTION, fontSize = 16.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton("(", { viewModel.onKeypadInput("(") }, type = CalculatorButtonType.ACTION, fontSize = 18.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton(")", { viewModel.onKeypadInput(")") }, type = CalculatorButtonType.ACTION, fontSize = 18.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton("%", { viewModel.onKeypadInput("%") }, type = CalculatorButtonType.ACTION, fontSize = 18.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton("÷", { viewModel.onKeypadInput("÷") }, type = CalculatorButtonType.OPERATOR, fontSize = 22.sp, modifier = Modifier.weight(1f).height(48.dp))
            }

            // Row 6: 7, 8, 9, DEL, ×
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("7", "8", "9").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }
                GlassCalculatorButton("DEL", { viewModel.onKeypadInput("DEL") }, type = CalculatorButtonType.ACTION, fontSize = 15.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton("×", { viewModel.onKeypadInput("×") }, type = CalculatorButtonType.OPERATOR, fontSize = 22.sp, modifier = Modifier.weight(1f).height(48.dp))
            }

            // Row 7: 4, 5, 6, -, +
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("4", "5", "6").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }
                GlassCalculatorButton("−", { viewModel.onKeypadInput("-") }, type = CalculatorButtonType.OPERATOR, fontSize = 22.sp, modifier = Modifier.weight(1f).height(48.dp))
                GlassCalculatorButton("+", { viewModel.onKeypadInput("+") }, type = CalculatorButtonType.OPERATOR, fontSize = 22.sp, modifier = Modifier.weight(1f).height(48.dp))
            }

            // Row 8: 1, 2, 3, 0, =
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("1", "2", "3", "0").forEach { num ->
                    GlassCalculatorButton(
                        text = if (userPrefs.useBengaliNumerals) MathEngine.toBengaliDigits(num) else num,
                        onClick = { viewModel.onKeypadInput(num) },
                        type = CalculatorButtonType.NUMBER,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }
                GlassCalculatorButton("=", { viewModel.onEqualsPressed(category = "SCIENTIFIC") }, type = CalculatorButtonType.EQUALS, fontSize = 24.sp, modifier = Modifier.weight(1f).height(48.dp))
            }
        }
    }
}

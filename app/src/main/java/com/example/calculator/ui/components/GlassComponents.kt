package com.example.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class CalculatorButtonType {
    NUMBER,
    OPERATOR,
    ACTION,
    EQUALS,
    SCIENTIFIC
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = DarkBlueSurface.copy(alpha = 0.75f),
    borderColor: Color = DarkBlueBorder.copy(alpha = 0.5f),
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                borderColor,
                                borderColor.copy(alpha = 0.15f)
                            )
                        ),
                        shape = shape
                    )
                } else Modifier
            )
            .padding(1.dp) // inner border simulation
            .clip(shape)
            .background(backgroundColor)
    ) {
        content()
    }
}

@Composable
fun GlassCalculatorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: CalculatorButtonType = CalculatorButtonType.NUMBER,
    hapticEnabled: Boolean = true,
    fontSize: TextUnit = 24.sp,
    onLongClick: (() -> Unit)? = null,
    testTag: String = ""
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.93f else 1.0f, label = "button_scale")

    val bgGradient = when (type) {
        CalculatorButtonType.NUMBER -> Brush.verticalGradient(
            listOf(
                Color(0xFF132A4A).copy(alpha = 0.85f),
                Color(0xFF0D1E36).copy(alpha = 0.95f)
            )
        )
        CalculatorButtonType.OPERATOR -> Brush.verticalGradient(
            listOf(
                ElectricBlue,
                ElectricBlueDark
            )
        )
        CalculatorButtonType.ACTION -> Brush.verticalGradient(
            listOf(
                Color(0xFF1E3A5F).copy(alpha = 0.9f),
                Color(0xFF10233D).copy(alpha = 0.95f)
            )
        )
        CalculatorButtonType.EQUALS -> Brush.verticalGradient(
            listOf(
                CyanAccent,
                ElectricBlue
            )
        )
        CalculatorButtonType.SCIENTIFIC -> Brush.verticalGradient(
            listOf(
                Color(0xFF0F243E).copy(alpha = 0.85f),
                Color(0xFF081424).copy(alpha = 0.95f)
            )
        )
    }

    val textColor = when (type) {
        CalculatorButtonType.NUMBER -> TextWhite
        CalculatorButtonType.OPERATOR -> TextWhite
        CalculatorButtonType.ACTION -> CyanAccent
        CalculatorButtonType.EQUALS -> DeepNavy
        CalculatorButtonType.SCIENTIFIC -> IceBlue
    }

    val borderColor = when (type) {
        CalculatorButtonType.EQUALS -> NeonCyan.copy(alpha = 0.6f)
        CalculatorButtonType.OPERATOR -> IceBlue.copy(alpha = 0.4f)
        CalculatorButtonType.ACTION -> CyanAccent.copy(alpha = 0.3f)
        else -> DarkBlueBorder.copy(alpha = 0.4f)
    }

    Surface(
        modifier = modifier
            .scale(scale)
            .testTag(if (testTag.isNotEmpty()) testTag else "btn_$text")
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (hapticEnabled) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    onClick()
                }
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontFamily = OutfitFontFamily,
                fontWeight = if (type == CalculatorButtonType.EQUALS || type == CalculatorButtonType.OPERATOR) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

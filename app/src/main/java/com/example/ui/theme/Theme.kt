package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextWhite,
    primaryContainer = DarkBlueCard,
    onPrimaryContainer = IceBlue,
    secondary = IceBlue,
    onSecondary = DeepNavy,
    secondaryContainer = DarkBlueSurface,
    onSecondaryContainer = IceBlue,
    tertiary = CyanAccent,
    onTertiary = DeepNavy,
    background = DeepNavy,
    onBackground = TextWhite,
    surface = DarkNavy,
    onSurface = TextWhite,
    surfaceVariant = DarkBlueSurface,
    onSurfaceVariant = TextMuted,
    outline = DarkBlueBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = TextWhite,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = ElectricBlueDark,
    secondary = ElectricBlue,
    onSecondary = TextWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = DarkNavy,
    tertiary = CyanAccent,
    onTertiary = DeepNavy,
    background = LightBg,
    onBackground = TextDark,
    surface = LightSurface,
    onSurface = TextDark,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextDark,
    outline = LightBorder
)

@Composable
fun BlueNovaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep signature BlueNova palette by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BlueNovaTypography,
        content = content
    )
}

package com.example.calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.data.AppThemeMode
import com.example.calculator.engine.AngleMode
import com.example.calculator.i18n.AppLanguage
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkNavy,
        tonalElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.get("settings", lang),
                    color = TextWhite,
                    fontSize = 20.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = IceBlue)
                }
            }

            // 1. Language Toggle (English vs বাংলা)
            SettingsSection(title = AppStrings.get("language", lang)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = userPrefs.language == AppLanguage.ENGLISH,
                        onClick = { viewModel.preferencesManager.setLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = userPrefs.language == AppLanguage.BENGALI,
                        onClick = { viewModel.preferencesManager.setLanguage(AppLanguage.BENGALI) },
                        label = { Text("বাংলা (Bengali)", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Theme Mode
            SettingsSection(title = AppStrings.get("theme", lang)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        AppThemeMode.DARK to AppStrings.get("theme_dark", lang),
                        AppThemeMode.LIGHT to AppStrings.get("theme_light", lang),
                        AppThemeMode.SYSTEM to AppStrings.get("theme_system", lang)
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = userPrefs.themeMode == mode,
                            onClick = { viewModel.preferencesManager.setThemeMode(mode) },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Number Grouping System
            SettingsSection(title = AppStrings.get("number_grouping", lang)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = userPrefs.useSouthAsianGrouping,
                        onClick = { viewModel.preferencesManager.setSouthAsianGrouping(true) },
                        label = { Text(AppStrings.get("grouping_south_asian", lang), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !userPrefs.useSouthAsianGrouping,
                        onClick = { viewModel.preferencesManager.setSouthAsianGrouping(false) },
                        label = { Text(AppStrings.get("grouping_international", lang), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Bengali Numerals Toggle
            SettingsSwitchRow(
                title = AppStrings.get("bengali_numerals", lang),
                checked = userPrefs.useBengaliNumerals,
                onCheckedChange = { viewModel.preferencesManager.setBengaliNumerals(it) }
            )

            // 5. Haptic Feedback Toggle
            SettingsSwitchRow(
                title = AppStrings.get("haptic_feedback", lang),
                checked = userPrefs.hapticEnabled,
                onCheckedChange = { viewModel.preferencesManager.setHapticEnabled(it) }
            )

            // 6. Decimal Precision
            SettingsSection(title = "${AppStrings.get("decimal_precision", lang)}: ${userPrefs.decimalPrecision} places") {
                Slider(
                    value = userPrefs.decimalPrecision.toFloat(),
                    onValueChange = { viewModel.preferencesManager.setDecimalPrecision(it.toInt()) },
                    valueRange = 2f..12f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = ElectricBlue,
                        inactiveTrackColor = DarkBlueBorder
                    )
                )
            }

            // 7. Default Angle Mode
            SettingsSection(title = AppStrings.get("angle_unit", lang)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = userPrefs.angleMode == AngleMode.DEGREE,
                        onClick = { viewModel.preferencesManager.setAngleMode(AngleMode.DEGREE) },
                        label = { Text(AppStrings.get("degree", lang), fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = userPrefs.angleMode == AngleMode.RADIAN,
                        onClick = { viewModel.preferencesManager.setAngleMode(AngleMode.RADIAN) },
                        label = { Text(AppStrings.get("radian", lang), fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Reset Defaults Button
            Button(
                onClick = {
                    viewModel.preferencesManager.resetToDefaults()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkBlueSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(AppStrings.get("reset_defaults", lang), color = DangerRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(text = title, color = IceBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = IceBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextWhite,
                checkedTrackColor = ElectricBlue,
                uncheckedTrackColor = DarkBlueSurface
            )
        )
    }
}

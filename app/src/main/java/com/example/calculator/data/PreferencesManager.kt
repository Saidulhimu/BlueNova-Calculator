package com.example.calculator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.calculator.engine.AngleMode
import com.example.calculator.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode {
    SYSTEM, DARK, LIGHT
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val useSouthAsianGrouping: Boolean = true, // Default to true as app specializes in South Asian + International
    val useBengaliNumerals: Boolean = false,
    val decimalPrecision: Int = 8,
    val angleMode: AngleMode = AngleMode.DEGREE,
    val hasCompletedOnboarding: Boolean = false
)

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("bluenova_settings", Context.MODE_PRIVATE)

    private val _userPreferences = MutableStateFlow(loadPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        val langStr = prefs.getString("language", AppLanguage.ENGLISH.name) ?: AppLanguage.ENGLISH.name
        val themeStr = prefs.getString("theme", AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name
        val haptic = prefs.getBoolean("haptic", true)
        val sound = prefs.getBoolean("sound", false)
        val southAsian = prefs.getBoolean("south_asian", true)
        val bengaliDigits = prefs.getBoolean("bengali_digits", false)
        val precision = prefs.getInt("precision", 8)
        val angleStr = prefs.getString("angle_mode", AngleMode.DEGREE.name) ?: AngleMode.DEGREE.name
        val onboarding = prefs.getBoolean("onboarding_done", false)

        return UserPreferences(
            language = try { AppLanguage.valueOf(langStr) } catch (e: Exception) { AppLanguage.ENGLISH },
            themeMode = try { AppThemeMode.valueOf(themeStr) } catch (e: Exception) { AppThemeMode.DARK },
            hapticEnabled = haptic,
            soundEnabled = sound,
            useSouthAsianGrouping = southAsian,
            useBengaliNumerals = bengaliDigits,
            decimalPrecision = precision,
            angleMode = try { AngleMode.valueOf(angleStr) } catch (e: Exception) { AngleMode.DEGREE },
            hasCompletedOnboarding = onboarding
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString("language", language.name).apply()
        _userPreferences.value = _userPreferences.value.copy(language = language)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("theme", mode.name).apply()
        _userPreferences.value = _userPreferences.value.copy(themeMode = mode)
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("haptic", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(hapticEnabled = enabled)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(soundEnabled = enabled)
    }

    fun setSouthAsianGrouping(enabled: Boolean) {
        prefs.edit().putBoolean("south_asian", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(useSouthAsianGrouping = enabled)
    }

    fun setBengaliNumerals(enabled: Boolean) {
        prefs.edit().putBoolean("bengali_digits", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(useBengaliNumerals = enabled)
    }

    fun setDecimalPrecision(precision: Int) {
        prefs.edit().putInt("precision", precision).apply()
        _userPreferences.value = _userPreferences.value.copy(decimalPrecision = precision)
    }

    fun setAngleMode(mode: AngleMode) {
        prefs.edit().putString("angle_mode", mode.name).apply()
        _userPreferences.value = _userPreferences.value.copy(angleMode = mode)
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean("onboarding_done", completed).apply()
        _userPreferences.value = _userPreferences.value.copy(hasCompletedOnboarding = completed)
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        _userPreferences.value = UserPreferences()
    }
}

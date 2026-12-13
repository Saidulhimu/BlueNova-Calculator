package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.data.AppThemeMode
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.screens.*
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val userPrefs by mainViewModel.userPreferences.collectAsState()

            val isDarkTheme = when (userPrefs.themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            BlueNovaTheme(darkTheme = isDarkTheme) {
                BlueNovaMainApp(viewModel = mainViewModel)
            }
        }
    }
}

@Composable
fun BlueNovaMainApp(viewModel: MainViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val context = LocalContext.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(!userPrefs.hasCompletedOnboarding) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val lang = userPrefs.language

    val navItems = listOf(
        Triple(0, AppStrings.get("tab_calculator", lang), Icons.Default.Calculate),
        Triple(1, AppStrings.get("tab_scientific", lang), Icons.Default.Science),
        Triple(2, AppStrings.get("tab_financial", lang), Icons.Default.AccountBalance),
        Triple(3, AppStrings.get("tab_formula_lab", lang), Icons.Default.Functions),
        Triple(4, AppStrings.get("tab_currency", lang), Icons.Default.CurrencyExchange),
        Triple(5, AppStrings.get("tab_history", lang), Icons.Default.History)
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = DeepNavy,
        bottomBar = {
            NavigationBar(
                containerColor = DarkNavy.copy(alpha = 0.95f),
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                navItems.forEach { (index, title, icon) ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = { viewModel.selectTab(index) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (currentTab == index) NeonCyan else IceBlue.copy(alpha = 0.7f)
                            )
                        },
                        label = {
                            Text(
                                text = title,
                                fontSize = 10.sp,
                                fontFamily = OutfitFontFamily,
                                color = if (currentTab == index) NeonCyan else IceBlue.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = ElectricBlueDark.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_item_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DeepNavy,
                            DarkBlueSurface.copy(alpha = 0.5f),
                            DeepNavy
                        )
                    )
                )
        ) {
            when (currentTab) {
                0 -> CalculatorScreen(
                    viewModel = viewModel,
                    onOpenSettings = { showSettingsSheet = true }
                )
                1 -> ScientificScreen(viewModel = viewModel)
                2 -> FinancialScreen(viewModel = viewModel)
                3 -> FormulaLabScreen(viewModel = viewModel)
                4 -> CurrencyScreen(viewModel = viewModel)
                5 -> HistoryScreen(viewModel = viewModel)
            }
        }
    }

    // Settings Modal Bottom Sheet
    if (showSettingsSheet) {
        SettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsSheet = false }
        )
    }

    // First launch onboarding dialog
    if (showOnboarding) {
        OnboardingDialog(
            viewModel = viewModel,
            onDismiss = {
                viewModel.preferencesManager.setOnboardingCompleted(true)
                showOnboarding = false
            }
        )
    }
}

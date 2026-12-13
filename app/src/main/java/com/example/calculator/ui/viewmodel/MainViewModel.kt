package com.example.calculator.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.currency.*
import com.example.calculator.data.*
import com.example.calculator.engine.AngleMode
import com.example.calculator.engine.EvalResult
import com.example.calculator.engine.MathEngine
import com.example.calculator.financial.*
import com.example.calculator.formula.FormulaEngine
import com.example.calculator.formula.FormulaResult
import com.example.calculator.i18n.AppLanguage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val calculationRepository = CalculationRepository(database)
    val preferencesManager = PreferencesManager(application)
    private val currencyRepository = CurrencyRepository(application)
    private val clipboard = application.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    val userPreferences: StateFlow<UserPreferences> = preferencesManager.userPreferences

    // Navigation Tab
    private val _currentTab = MutableStateFlow(0)
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    fun selectTab(index: Int) {
        _currentTab.value = index
    }

    // -------------------------------------------------------------
    // CALCULATOR STATE (Basic & Scientific)
    // -------------------------------------------------------------
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _livePreviewResult = MutableStateFlow("")
    val livePreviewResult: StateFlow<String> = _livePreviewResult.asStateFlow()

    private val _finalResult = MutableStateFlow("")
    val finalResult: StateFlow<String> = _finalResult.asStateFlow()

    private val _calculatorError = MutableStateFlow<String?>(null)
    val calculatorError: StateFlow<String?> = _calculatorError.asStateFlow()

    // Scientific specific
    private val _isSecondFunctionActive = MutableStateFlow(false)
    val isSecondFunctionActive: StateFlow<Boolean> = _isSecondFunctionActive.asStateFlow()

    private val _memoryValue = MutableStateFlow(0.0)
    val memoryValue: StateFlow<Double> = _memoryValue.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun onKeypadInput(input: String) {
        _calculatorError.value = null
        val current = _expression.value

        val newExpr = when (input) {
            "AC" -> {
                _finalResult.value = ""
                _livePreviewResult.value = ""
                ""
            }
            "DEL" -> {
                if (current.isNotEmpty()) current.dropLast(1) else ""
            }
            "+/-" -> {
                toggleSign(current)
            }
            "()" -> {
                insertParentheses(current)
            }
            else -> {
                current + input
            }
        }

        _expression.value = newExpr
        updateLivePreview(newExpr)
    }

    fun onScientificKeypadInput(token: String) {
        _calculatorError.value = null
        val current = _expression.value

        val toAppend = when (token) {
            "sin" -> if (_isSecondFunctionActive.value) "asin(" else "sin("
            "cos" -> if (_isSecondFunctionActive.value) "acos(" else "cos("
            "tan" -> if (_isSecondFunctionActive.value) "atan(" else "tan("
            "sinh" -> if (_isSecondFunctionActive.value) "asinh(" else "sinh("
            "cosh" -> if (_isSecondFunctionActive.value) "acosh(" else "cosh("
            "tanh" -> if (_isSecondFunctionActive.value) "atanh(" else "tanh("
            "log" -> "log("
            "ln" -> "ln("
            "sqrt" -> "sqrt("
            "cbrt" -> "cbrt("
            "x^2" -> "^2"
            "x^3" -> "^3"
            "x^y" -> "^"
            "1/x" -> "recip("
            "|x|" -> "abs("
            "e^x" -> "exp("
            "x!" -> "!"
            "pi" -> "π"
            "e" -> "e"
            "nPr" -> "npr("
            "nCr" -> "ncr("
            "root" -> "root("
            else -> token
        }

        val updated = current + toAppend
        _expression.value = updated
        updateLivePreview(updated)
    }

    fun toggleSecondFunction() {
        _isSecondFunctionActive.value = !_isSecondFunctionActive.value
    }

    fun toggleAngleMode() {
        val currentMode = userPreferences.value.angleMode
        val newMode = if (currentMode == AngleMode.DEGREE) AngleMode.RADIAN else AngleMode.DEGREE
        preferencesManager.setAngleMode(newMode)
        updateLivePreview(_expression.value)
    }

    private fun updateLivePreview(expr: String) {
        if (expr.isBlank()) {
            _livePreviewResult.value = ""
            return
        }
        val angleMode = userPreferences.value.angleMode
        when (val res = MathEngine.evaluate(expr, angleMode = angleMode)) {
            is EvalResult.Success -> {
                _livePreviewResult.value = formatNumber(res.value)
            }
            is EvalResult.Error -> {
                _livePreviewResult.value = ""
            }
        }
    }

    fun onEqualsPressed(category: String = "STANDARD") {
        val expr = _expression.value
        if (expr.isBlank()) return

        val angleMode = userPreferences.value.angleMode
        when (val res = MathEngine.evaluate(expr, angleMode = angleMode)) {
            is EvalResult.Success -> {
                val formatted = formatNumber(res.value)
                _finalResult.value = formatted
                _calculatorError.value = null

                // Save to history
                viewModelScope.launch {
                    calculationRepository.saveCalculation(expr, formatted, category)
                }
            }
            is EvalResult.Error -> {
                _calculatorError.value = res.message
                _finalResult.value = res.message
            }
        }
    }

    fun setExpressionDirectly(newExpr: String) {
        _expression.value = newExpr
        _calculatorError.value = null
        updateLivePreview(newExpr)
    }

    fun copyToClipboard(text: String, label: String = "Calculation") {
        if (text.isBlank()) return
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        _toastMessage.value = "Copied to clipboard"
    }

    fun pasteFromClipboard() {
        val item = clipboard.primaryClip?.getItemAt(0)
        val pasted = item?.text?.toString() ?: return
        val clean = pasted.filter { it.isDigit() || "+-*/^.()%!πe".contains(it) }
        if (clean.isNotEmpty()) {
            _expression.value += clean
            updateLivePreview(_expression.value)
        }
    }

    // Memory operations
    fun memoryClear() {
        _memoryValue.value = 0.0
        _toastMessage.value = "Memory cleared"
    }

    fun memoryRecall() {
        val formatted = formatNumber(_memoryValue.value)
        _expression.value += formatted
        updateLivePreview(_expression.value)
        _toastMessage.value = "Memory recalled: $formatted"
    }

    fun memoryAdd() {
        val currentVal = getCurrentNumericValue() ?: return
        _memoryValue.value += currentVal
        _toastMessage.value = "M+ added"
    }

    fun memorySubtract() {
        val currentVal = getCurrentNumericValue() ?: return
        _memoryValue.value -= currentVal
        _toastMessage.value = "M- subtracted"
    }

    fun memoryStore() {
        val currentVal = getCurrentNumericValue() ?: return
        _memoryValue.value = currentVal
        _toastMessage.value = "Stored in memory: ${formatNumber(currentVal)}"
    }

    private fun getCurrentNumericValue(): Double? {
        val preview = _livePreviewResult.value
        if (preview.isNotBlank()) {
            MathEngine.normalizeBengaliDigits(preview).replace(",", "").toDoubleOrNull()?.let { return it }
        }
        val finalRes = _finalResult.value
        if (finalRes.isNotBlank()) {
            MathEngine.normalizeBengaliDigits(finalRes).replace(",", "").toDoubleOrNull()?.let { return it }
        }
        return MathEngine.evaluate(_expression.value, angleMode = userPreferences.value.angleMode).let {
            if (it is EvalResult.Success) it.value else null
        }
    }

    private fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "-"
        return if (expr.startsWith("-(")) {
            expr.removePrefix("-(").removeSuffix(")")
        } else if (expr.startsWith("-")) {
            expr.removePrefix("-")
        } else {
            "-($expr)"
        }
    }

    private fun insertParentheses(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        return if (openCount > closeCount) {
            val last = expr.lastOrNull()
            if (last != null && (last.isDigit() || last == ')')) {
                "$expr)"
            } else {
                "$expr("
            }
        } else {
            val last = expr.lastOrNull()
            if (last != null && (last.isDigit() || last == ')')) {
                "$expr*("
            } else {
                "$expr("
            }
        }
    }

    fun formatNumber(value: Double): String {
        val prefs = userPreferences.value
        return MathEngine.formatNumber(
            value = value,
            useSouthAsianSystem = prefs.useSouthAsianGrouping,
            useBengaliDigits = prefs.useBengaliNumerals,
            maxDecimals = prefs.decimalPrecision
        )
    }

    // -------------------------------------------------------------
    // FINANCIAL STATE
    // -------------------------------------------------------------
    private val _financialTab = MutableStateFlow(0)
    val financialTab: StateFlow<Int> = _financialTab.asStateFlow()

    fun selectFinancialTab(index: Int) {
        _financialTab.value = index
    }

    // -------------------------------------------------------------
    // FORMULA LAB STATE
    // -------------------------------------------------------------
    private val _formulaInput = MutableStateFlow("=SUM(10000000, 25000000, 5000000)")
    val formulaInput: StateFlow<String> = _formulaInput.asStateFlow()

    private val _formulaResult = MutableStateFlow<FormulaResult>(FormulaResult.TextResult(""))
    val formulaResult: StateFlow<FormulaResult> = _formulaResult.asStateFlow()

    // Mini worksheet 3 columns (A, B, C) x 10 rows (1..10)
    private val _worksheetData = MutableStateFlow<Map<String, String>>(
        mapOf(
            "A1" to "10000",
            "A2" to "25000",
            "A3" to "50000",
            "B1" to "1200",
            "B2" to "3400",
            "B3" to "5600"
        )
    )
    val worksheetData: StateFlow<Map<String, String>> = _worksheetData.asStateFlow()



    fun setFormulaInput(input: String) {
        _formulaInput.value = input
        evaluateCurrentFormula()
    }

    fun updateWorksheetCell(cell: String, value: String) {
        val updated = _worksheetData.value.toMutableMap()
        updated[cell.uppercase()] = value
        _worksheetData.value = updated
        evaluateCurrentFormula()
    }

    fun evaluateCurrentFormula() {
        val input = _formulaInput.value
        val res = FormulaEngine.evaluate(
            input = input,
            cellLookup = { cell ->
                _worksheetData.value[cell]?.toDoubleOrNull()
            },
            rangeLookup = { start, end ->
                parseWorksheetRange(start, end)
            }
        )
        _formulaResult.value = res
    }

    private fun parseWorksheetRange(start: String, end: String): List<Double> {
        val s = start.uppercase()
        val e = end.uppercase()
        if (s.isEmpty() || e.isEmpty()) return emptyList()

        val startCol = s[0]
        val startRow = s.substring(1).toIntOrNull() ?: 1
        val endCol = e[0]
        val endRow = e.substring(1).toIntOrNull() ?: 1

        val list = mutableListOf<Double>()
        for (c in minOf(startCol, endCol)..maxOf(startCol, endCol)) {
            for (r in minOf(startRow, endRow)..maxOf(startRow, endRow)) {
                val cell = "$c$r"
                val v = _worksheetData.value[cell]?.toDoubleOrNull()
                if (v != null) list.add(v)
            }
        }
        return list
    }

    fun saveCurrentFormula(name: String, description: String = "") {
        viewModelScope.launch {
            calculationRepository.saveFormula(name, _formulaInput.value, description)
            _toastMessage.value = "Formula saved to library"
        }
    }

    fun deleteSavedFormula(item: SavedFormulaEntity) {
        viewModelScope.launch {
            calculationRepository.deleteSavedFormula(item)
        }
    }

    // -------------------------------------------------------------
    // CURRENCY STATE
    // -------------------------------------------------------------
    private val _conversionState = MutableStateFlow(
        ConversionState(
            baseCurrency = SupportedCurrencies.find("USD"),
            targetCurrency = SupportedCurrencies.find("BDT"),
            inputAmount = 100.0
        )
    )
    val conversionState: StateFlow<ConversionState> = _conversionState.asStateFlow()

    private var currentRates: Map<String, Double> = emptyMap()

    fun loadCurrencyRates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _conversionState.value = _conversionState.value.copy(isLoading = true, errorMessage = null)
            when (val result = currencyRepository.getExchangeRates(forceRefresh)) {
                is RatesFetchResult.Success -> {
                    currentRates = result.rates
                    val rate = currencyRepository.getPairRate(
                        _conversionState.value.baseCurrency.code,
                        _conversionState.value.targetCurrency.code,
                        currentRates
                    )
                    val converted = currencyRepository.calculateConversion(
                        _conversionState.value.inputAmount,
                        _conversionState.value.baseCurrency.code,
                        _conversionState.value.targetCurrency.code,
                        currentRates
                    )
                    _conversionState.value = _conversionState.value.copy(
                        exchangeRate = rate,
                        convertedAmount = converted,
                        lastUpdatedTimestamp = result.timestamp,
                        isLive = true,
                        isOfflineCached = false,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                is RatesFetchResult.Cached -> {
                    currentRates = result.rates
                    val rate = currencyRepository.getPairRate(
                        _conversionState.value.baseCurrency.code,
                        _conversionState.value.targetCurrency.code,
                        currentRates
                    )
                    val converted = currencyRepository.calculateConversion(
                        _conversionState.value.inputAmount,
                        _conversionState.value.baseCurrency.code,
                        _conversionState.value.targetCurrency.code,
                        currentRates
                    )
                    _conversionState.value = _conversionState.value.copy(
                        exchangeRate = rate,
                        convertedAmount = converted,
                        lastUpdatedTimestamp = result.timestamp,
                        isLive = false,
                        isOfflineCached = true,
                        isLoading = false,
                        errorMessage = result.warning
                    )
                }
                is RatesFetchResult.Error -> {
                    _conversionState.value = _conversionState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun setCurrencyInputAmount(amount: Double) {
        val converted = if (currentRates.isNotEmpty()) {
            currencyRepository.calculateConversion(
                amount,
                _conversionState.value.baseCurrency.code,
                _conversionState.value.targetCurrency.code,
                currentRates
            )
        } else null

        _conversionState.value = _conversionState.value.copy(
            inputAmount = amount,
            convertedAmount = converted
        )
    }

    fun setBaseCurrency(currency: CurrencyInfo) {
        val rate = currencyRepository.getPairRate(currency.code, _conversionState.value.targetCurrency.code, currentRates)
        val converted = currencyRepository.calculateConversion(_conversionState.value.inputAmount, currency.code, _conversionState.value.targetCurrency.code, currentRates)
        _conversionState.value = _conversionState.value.copy(
            baseCurrency = currency,
            exchangeRate = rate,
            convertedAmount = converted
        )
    }

    fun setTargetCurrency(currency: CurrencyInfo) {
        val rate = currencyRepository.getPairRate(_conversionState.value.baseCurrency.code, currency.code, currentRates)
        val converted = currencyRepository.calculateConversion(_conversionState.value.inputAmount, _conversionState.value.baseCurrency.code, currency.code, currentRates)
        _conversionState.value = _conversionState.value.copy(
            targetCurrency = currency,
            exchangeRate = rate,
            convertedAmount = converted
        )
    }

    fun swapCurrencies() {
        val oldBase = _conversionState.value.baseCurrency
        val oldTarget = _conversionState.value.targetCurrency
        setBaseCurrency(oldTarget)
        setTargetCurrency(oldBase)
    }

    // -------------------------------------------------------------
    // HISTORY
    // -------------------------------------------------------------
    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    private val _historyCategoryFilter = MutableStateFlow("ALL")
    val historyCategoryFilter: StateFlow<String> = _historyCategoryFilter.asStateFlow()

    val historyItems: StateFlow<List<CalculationEntity>> = combine(
        calculationRepository.allHistory,
        _historySearchQuery,
        _historyCategoryFilter
    ) { all, query, category ->
        all.filter { item ->
            val matchesQuery = query.isBlank() || item.expression.contains(query, ignoreCase = true) || item.result.contains(query, ignoreCase = true)
            val matchesCategory = category == "ALL" || (category == "PINNED" && item.isPinned) || item.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        evaluateCurrentFormula()
        loadCurrencyRates()
    }

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun setHistoryCategoryFilter(cat: String) {
        _historyCategoryFilter.value = cat
    }

    fun togglePinHistory(item: CalculationEntity) {
        viewModelScope.launch {
            calculationRepository.togglePin(item)
        }
    }

    fun deleteHistoryItem(item: CalculationEntity) {
        viewModelScope.launch {
            calculationRepository.deleteHistory(item)
        }
    }

    fun clearAllHistory(preservePinned: Boolean = true) {
        viewModelScope.launch {
            calculationRepository.clearHistory(preservePinned)
            _toastMessage.value = "History cleared"
        }
    }
}

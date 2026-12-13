package com.example.calculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.MathEngine
import com.example.calculator.financial.FinancialCalculator
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    val tabs = listOf(
        AppStrings.get("fin_loan_emi", lang),
        AppStrings.get("fin_tax_vat", lang),
        AppStrings.get("fin_profit_margin", lang),
        AppStrings.get("fin_interest", lang),
        AppStrings.get("fin_sip_savings", lang),
        AppStrings.get("fin_unit_convert", lang),
        AppStrings.get("fin_split_bill", lang)
    )

    var selectedTabIndex by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Scrollable Tab Header
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            contentColor = NeonCyan,
            edgePadding = 0.dp,
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTabIndex == index) NeonCyan else IceBlue,
                            fontSize = 13.sp,
                            fontFamily = OutfitFontFamily,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tool Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTabIndex) {
                0 -> LoanEmiTool(viewModel)
                1 -> TaxVatTool(viewModel)
                2 -> ProfitMarginTool(viewModel)
                3 -> InterestTool(viewModel)
                4 -> SipSavingsTool(viewModel)
                5 -> UnitConverterTool(viewModel)
                6 -> BillSplitTool(viewModel)
            }
        }
    }
}

// -------------------------------------------------------------
// 1. LOAN EMI TOOL
// -------------------------------------------------------------
@Composable
private fun LoanEmiTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var principalText by remember { mutableStateOf("1000000") } // 10 Lakh default
    var rateText by remember { mutableStateOf("9.5") }
    var tenureText by remember { mutableStateOf("60") } // 60 months (5 years)
    var isTenureInYears by remember { mutableStateOf(false) }

    val principal = principalText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rate = rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val tenureMonths = (tenureText.toIntOrNull() ?: 1) * (if (isTenureInYears) 12 else 1)

    val result = remember(principal, rate, tenureMonths) {
        FinancialCalculator.calculateEmi(principal, rate, tenureMonths)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Result Summary Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = AppStrings.get("monthly_emi", lang),
                    color = IceBlue,
                    fontSize = 13.sp,
                    fontFamily = OutfitFontFamily
                )
                Text(
                    text = "৳ ${viewModel.formatNumber(result.monthlyEmi.toDouble())}",
                    color = NeonCyan,
                    fontSize = 32.sp,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = AppStrings.get("total_interest", lang), color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.totalInterest.toDouble())}",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = AppStrings.get("total_payment", lang), color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.totalPayment.toDouble())}",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Inputs
        FinancialInputField(
            label = AppStrings.get("principal_amount", lang) + " (৳)",
            value = principalText,
            onValueChange = { principalText = it }
        )

        FinancialInputField(
            label = AppStrings.get("interest_rate", lang),
            value = rateText,
            onValueChange = { rateText = it }
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                FinancialInputField(
                    label = if (isTenureInYears) AppStrings.get("tenure_years", lang) else AppStrings.get("tenure_months", lang),
                    value = tenureText,
                    onValueChange = { tenureText = it }
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.Bottom)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isTenureInYears = !isTenureInYears },
                color = ElectricBlueDark,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isTenureInYears) "Years" else "Months",
                    color = TextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }
        }

        // Quick Presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1 Lakh" to "100000", "5 Lakh" to "500000", "10 Lakh" to "1000000", "25 Lakh" to "2500000", "1 Crore" to "10000000").forEach { (name, amt) ->
                SuggestionChip(
                    onClick = { principalText = amt },
                    label = { Text(name, color = IceBlue, fontSize = 12.sp) }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 2. TAX & VAT TOOL
// -------------------------------------------------------------
@Composable
private fun TaxVatTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var amountText by remember { mutableStateOf("10000") }
    var taxRateText by remember { mutableStateOf("15") } // 15% standard Bangladesh VAT
    var isInclusive by remember { mutableStateOf(false) }

    val amount = amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val taxRate = taxRateText.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val result = remember(amount, taxRate, isInclusive) {
        FinancialCalculator.calculateTax(amount, taxRate, isInclusive)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Result Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isInclusive) AppStrings.get("base_amount", lang) else AppStrings.get("total_with_tax", lang),
                    color = IceBlue,
                    fontSize = 13.sp
                )
                Text(
                    text = "৳ ${viewModel.formatNumber(if (isInclusive) result.baseAmount.toDouble() else result.totalAmount.toDouble())}",
                    color = NeonCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = AppStrings.get("tax_amount", lang), color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.taxAmount.toDouble())}",
                            color = OperatorOrange,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Effective Rate", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "$taxRateText%",
                            color = TextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Inclusive / Exclusive Selector
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !isInclusive,
                onClick = { isInclusive = false },
                label = { Text("Tax Exclusive (+VAT)", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = isInclusive,
                onClick = { isInclusive = true },
                label = { Text("Tax Inclusive (-VAT)", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
        }

        FinancialInputField(
            label = AppStrings.get("amount", lang) + " (৳)",
            value = amountText,
            onValueChange = { amountText = it }
        )

        FinancialInputField(
            label = AppStrings.get("tax_rate", lang),
            value = taxRateText,
            onValueChange = { taxRateText = it }
        )

        // Presets for VAT
        Text(text = "Common VAT Presets:", color = IceBlue, fontSize = 12.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("BD Standard (15%)" to "15", "BD Reduced (7.5%)" to "7.5", "BD Basic (5%)" to "5", "India GST (18%)" to "18", "UK VAT (20%)" to "20").forEach { (title, r) ->
                SuggestionChip(
                    onClick = { taxRateText = r },
                    label = { Text(title, fontSize = 11.sp, color = IceBlue) }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 3. PROFIT & MARGIN TOOL
// -------------------------------------------------------------
@Composable
private fun ProfitMarginTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var cpText by remember { mutableStateOf("800") }
    var spText by remember { mutableStateOf("1000") }

    val cp = cpText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val sp = spText.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val result = remember(cp, sp) {
        FinancialCalculator.calculateProfitLoss(cp, sp)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = if (result.isProfit) SuccessGreen.copy(alpha = 0.6f) else DangerRed.copy(alpha = 0.6f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (result.isProfit) "Net Profit" else "Net Loss",
                    color = if (result.isProfit) SuccessGreen else DangerRed,
                    fontSize = 13.sp
                )
                Text(
                    text = "৳ ${viewModel.formatNumber(result.profitOrLossAmount.toDouble())}",
                    color = if (result.isProfit) SuccessGreen else DangerRed,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = AppStrings.get("profit_margin", lang), color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "${result.profitMarginPercent}%",
                            color = TextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = AppStrings.get("markup_percent", lang), color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "${result.markupPercent}%",
                            color = TextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        FinancialInputField(
            label = AppStrings.get("cost_price", lang) + " (৳)",
            value = cpText,
            onValueChange = { cpText = it }
        )

        FinancialInputField(
            label = AppStrings.get("selling_price", lang) + " (৳)",
            value = spText,
            onValueChange = { spText = it }
        )
    }
}

// -------------------------------------------------------------
// 4. INTEREST TOOL (Simple & Compound)
// -------------------------------------------------------------
@Composable
private fun InterestTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var principalText by remember { mutableStateOf("500000") }
    var rateText by remember { mutableStateOf("8.5") }
    var timeYearsText by remember { mutableStateOf("3") }
    var isCompound by remember { mutableStateOf(true) }

    val principal = principalText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rate = rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val years = timeYearsText.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val result = remember(principal, rate, years, isCompound) {
        if (isCompound) {
            FinancialCalculator.calculateCompoundInterest(principal, rate, years)
        } else {
            FinancialCalculator.calculateSimpleInterest(principal, rate, years)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total Maturity Amount",
                    color = IceBlue,
                    fontSize = 13.sp
                )
                Text(
                    text = "৳ ${viewModel.formatNumber(result.totalAmount.toDouble())}",
                    color = NeonCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Total Interest Earned", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.totalInterest.toDouble())}",
                            color = OperatorOrange,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Principal", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.principal.toDouble())}",
                            color = TextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isCompound,
                onClick = { isCompound = true },
                label = { Text("Compound Interest", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = !isCompound,
                onClick = { isCompound = false },
                label = { Text("Simple Interest", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
        }

        FinancialInputField(label = "Principal (৳)", value = principalText, onValueChange = { principalText = it })
        FinancialInputField(label = "Annual Rate (%)", value = rateText, onValueChange = { rateText = it })
        FinancialInputField(label = "Duration (Years)", value = timeYearsText, onValueChange = { timeYearsText = it })
    }
}

// -------------------------------------------------------------
// 5. SIP / SAVINGS TOOL
// -------------------------------------------------------------
@Composable
private fun SipSavingsTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var depositText by remember { mutableStateOf("10000") }
    var rateText by remember { mutableStateOf("10") }
    var yearsText by remember { mutableStateOf("5") }

    val deposit = depositText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rate = rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val years = yearsText.toIntOrNull() ?: 1

    val result = remember(deposit, rate, years) {
        FinancialCalculator.calculateSip(deposit, rate, years)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Estimated Future Corpus", color = IceBlue, fontSize = 13.sp)
                Text(
                    text = "৳ ${viewModel.formatNumber(result.totalValue.toDouble())}",
                    color = NeonCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Total Invested", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.totalInvested.toDouble())}",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Wealth Gain", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.estimatedReturns.toDouble())}",
                            color = SuccessGreen,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        FinancialInputField(label = "Monthly Deposit (৳)", value = depositText, onValueChange = { depositText = it })
        FinancialInputField(label = "Expected Annual Return (%)", value = rateText, onValueChange = { rateText = it })
        FinancialInputField(label = "Investment Period (Years)", value = yearsText, onValueChange = { yearsText = it })
    }
}

// -------------------------------------------------------------
// 6. UNIT CONVERTER TOOL (LAKH, CRORE, MILLION, BILLION)
// -------------------------------------------------------------
@Composable
private fun UnitConverterTool(viewModel: MainViewModel) {
    var amountText by remember { mutableStateOf("1") }
    val units = listOf(
        "Unit (1)",
        "Thousand (1K)",
        "Lakh (100K)",
        "Million (1M)",
        "Crore (10M)",
        "Billion (1B)",
        "Trillion (1T)"
    )

    var fromUnit by remember { mutableStateOf("Crore (10M)") }
    var toUnit by remember { mutableStateOf("Lakh (100K)") }

    val amount = amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val converted = remember(amount, fromUnit, toUnit) {
        FinancialCalculator.convertLargeNumberUnit(amount, fromUnit, toUnit)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "$amountText $fromUnit equals:", color = IceBlue, fontSize = 13.sp)
                Text(
                    text = "${viewModel.formatNumber(converted.toDouble())} $toUnit",
                    color = NeonCyan,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                // Breakdown table
                Text(text = "Quick Scale Equivalence:", color = TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "• 1 Crore = 100 Lakhs = 10 Million = 10,000,000", color = TextWhite, fontSize = 13.sp)
                Text(text = "• 1 Lakh = 100 Thousands = 100,000", color = TextWhite, fontSize = 13.sp)
                Text(text = "• 1 Billion = 100 Crores = 1,000 Million", color = TextWhite, fontSize = 13.sp)
            }
        }

        FinancialInputField(label = "Amount", value = amountText, onValueChange = { amountText = it })

        Text(text = "Convert From:", color = IceBlue, fontSize = 13.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            units.forEach { u ->
                FilterChip(
                    selected = fromUnit == u,
                    onClick = { fromUnit = u },
                    label = { Text(u, fontSize = 11.sp) }
                )
            }
        }

        Text(text = "Convert To:", color = IceBlue, fontSize = 13.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            units.forEach { u ->
                FilterChip(
                    selected = toUnit == u,
                    onClick = { toUnit = u },
                    label = { Text(u, fontSize = 11.sp) }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 7. BILL SPLIT TOOL
// -------------------------------------------------------------
@Composable
private fun BillSplitTool(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var billText by remember { mutableStateOf("3500") }
    var tipText by remember { mutableStateOf("10") }
    var peopleText by remember { mutableStateOf("4") }

    val bill = billText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val tip = tipText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val people = peopleText.toIntOrNull() ?: 1

    val result = remember(bill, tip, people) {
        FinancialCalculator.calculateBillSplit(bill, tip, people)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.7f),
            borderColor = ElectricBlue.copy(alpha = 0.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = AppStrings.get("each_person_pays", lang), color = IceBlue, fontSize = 13.sp)
                Text(
                    text = "৳ ${viewModel.formatNumber(result.sharePerPerson.toDouble())}",
                    color = NeonCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkBlueBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Tip Amount", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.tipAmount.toDouble())}",
                            color = OperatorOrange,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Total With Tip", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "৳ ${viewModel.formatNumber(result.totalAmount.toDouble())}",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        FinancialInputField(label = "Bill Subtotal (৳)", value = billText, onValueChange = { billText = it })
        FinancialInputField(label = "Tip (%)", value = tipText, onValueChange = { tipText = it })
        FinancialInputField(label = "Number of People", value = peopleText, onValueChange = { peopleText = it })
    }
}

@Composable
private fun FinancialInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = IceBlue, fontSize = 13.sp) },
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
}

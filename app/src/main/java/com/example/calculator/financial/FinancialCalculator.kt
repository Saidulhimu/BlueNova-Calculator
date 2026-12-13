package com.example.calculator.financial

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.pow

data class EmiResult(
    val monthlyEmi: BigDecimal,
    val totalInterest: BigDecimal,
    val totalPayment: BigDecimal,
    val schedule: List<PaymentScheduleItem>
)

data class PaymentScheduleItem(
    val period: Int,
    val emi: BigDecimal,
    val principalPaid: BigDecimal,
    val interestPaid: BigDecimal,
    val balance: BigDecimal
)

data class InterestResult(
    val principal: BigDecimal,
    val totalInterest: BigDecimal,
    val totalAmount: BigDecimal
)

data class ProfitLossResult(
    val profitOrLossAmount: BigDecimal,
    val isProfit: Boolean,
    val profitMarginPercent: BigDecimal,
    val markupPercent: BigDecimal
)

data class TaxResult(
    val baseAmount: BigDecimal,
    val taxAmount: BigDecimal,
    val totalAmount: BigDecimal
)

data class SipResult(
    val totalInvested: BigDecimal,
    val estimatedReturns: BigDecimal,
    val totalValue: BigDecimal
)

data class BillSplitResult(
    val subtotal: BigDecimal,
    val tipAmount: BigDecimal,
    val totalAmount: BigDecimal,
    val sharePerPerson: BigDecimal
)

object FinancialCalculator {

    private val MC = MathContext(16, RoundingMode.HALF_UP)

    /**
     * Loan EMI Calculation:
     * EMI = [P x R x (1+R)^N]/[(1+R)^N-1]
     */
    fun calculateEmi(
        principal: BigDecimal,
        annualRatePercent: BigDecimal,
        tenureMonths: Int
    ): EmiResult {
        if (principal <= BigDecimal.ZERO || tenureMonths <= 0) {
            return EmiResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, emptyList())
        }
        if (annualRatePercent <= BigDecimal.ZERO) {
            val emi = principal.divide(BigDecimal(tenureMonths), 2, RoundingMode.HALF_UP)
            return EmiResult(emi, BigDecimal.ZERO, principal, emptyList())
        }

        val monthlyRate = annualRatePercent.divide(BigDecimal("1200"), 10, RoundingMode.HALF_UP).toDouble()
        val p = principal.toDouble()
        val n = tenureMonths

        val factor = (1 + monthlyRate).pow(n.toDouble())
        val emiDouble = if (factor.isFinite() && factor > 1.0) {
            (p * monthlyRate * factor) / (factor - 1)
        } else {
            p * monthlyRate
        }
        if (!emiDouble.isFinite()) {
            return EmiResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, emptyList())
        }
        val emi = BigDecimal.valueOf(emiDouble).setScale(2, RoundingMode.HALF_UP)

        val totalPayment = emi.multiply(BigDecimal(tenureMonths)).setScale(2, RoundingMode.HALF_UP)
        val totalInterest = totalPayment.subtract(principal).setScale(2, RoundingMode.HALF_UP)

        // Generate up to first 12 months for preview schedule
        val schedule = mutableListOf<PaymentScheduleItem>()
        var balance = principal
        val monthsToGen = minOf(tenureMonths, 12)

        for (m in 1..monthsToGen) {
            val interestPart = balance.multiply(BigDecimal.valueOf(monthlyRate)).setScale(2, RoundingMode.HALF_UP)
            val principalPart = emi.subtract(interestPart).setScale(2, RoundingMode.HALF_UP)
            balance = balance.subtract(principalPart).coerceAtLeast(BigDecimal.ZERO)

            schedule.add(
                PaymentScheduleItem(
                    period = m,
                    emi = emi,
                    principalPaid = principalPart,
                    interestPaid = interestPart,
                    balance = balance
                )
            )
        }

        return EmiResult(emi, totalInterest, totalPayment, schedule)
    }

    /**
     * Compound Interest: A = P(1 + r/n)^(nt)
     */
    fun calculateCompoundInterest(
        principal: BigDecimal,
        ratePercent: BigDecimal,
        years: BigDecimal,
        compoundsPerYear: Int = 12
    ): InterestResult {
        if (principal <= BigDecimal.ZERO) return InterestResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        val r = ratePercent.divide(BigDecimal("100"), 10, RoundingMode.HALF_UP).toDouble()
        val p = principal.toDouble()
        val t = years.toDouble()
        val n = compoundsPerYear.toDouble()

        val amountDouble = p * (1 + r / n).pow(n * t)
        if (!amountDouble.isFinite()) {
            return InterestResult(principal, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        val totalAmount = BigDecimal.valueOf(amountDouble).setScale(2, RoundingMode.HALF_UP)
        val interest = totalAmount.subtract(principal).setScale(2, RoundingMode.HALF_UP)

        return InterestResult(principal, interest, totalAmount)
    }

    /**
     * Simple Interest: I = P * R * T / 100
     */
    fun calculateSimpleInterest(
        principal: BigDecimal,
        ratePercent: BigDecimal,
        years: BigDecimal
    ): InterestResult {
        if (principal <= BigDecimal.ZERO) return InterestResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        val interest = principal.multiply(ratePercent).multiply(years)
            .divide(BigDecimal("100"), 2, RoundingMode.HALF_UP)
        val total = principal.add(interest)
        return InterestResult(principal, interest, total)
    }

    /**
     * Profit, Loss, Margin, Markup
     */
    fun calculateProfitLoss(costPrice: BigDecimal, sellingPrice: BigDecimal): ProfitLossResult {
        val diff = sellingPrice.subtract(costPrice)
        val isProfit = diff >= BigDecimal.ZERO

        val margin = if (sellingPrice > BigDecimal.ZERO) {
            diff.multiply(BigDecimal("100")).divide(sellingPrice, 2, RoundingMode.HALF_UP)
        } else BigDecimal.ZERO

        val markup = if (costPrice > BigDecimal.ZERO) {
            diff.multiply(BigDecimal("100")).divide(costPrice, 2, RoundingMode.HALF_UP)
        } else BigDecimal.ZERO

        return ProfitLossResult(
            profitOrLossAmount = diff.abs().setScale(2, RoundingMode.HALF_UP),
            isProfit = isProfit,
            profitMarginPercent = margin,
            markupPercent = markup
        )
    }

    /**
     * VAT / Tax calculation (Inclusive vs Exclusive)
     */
    fun calculateTax(
        amount: BigDecimal,
        taxPercent: BigDecimal,
        isTaxInclusive: Boolean
    ): TaxResult {
        if (amount <= BigDecimal.ZERO || taxPercent <= BigDecimal.ZERO) {
            return TaxResult(amount, BigDecimal.ZERO, amount)
        }

        return if (isTaxInclusive) {
            // Amount = Base * (1 + taxPercent/100)
            val factor = BigDecimal.ONE.add(taxPercent.divide(BigDecimal("100"), 6, RoundingMode.HALF_UP))
            val base = amount.divide(factor, 2, RoundingMode.HALF_UP)
            val tax = amount.subtract(base).setScale(2, RoundingMode.HALF_UP)
            TaxResult(base, tax, amount)
        } else {
            val tax = amount.multiply(taxPercent).divide(BigDecimal("100"), 2, RoundingMode.HALF_UP)
            val total = amount.add(tax).setScale(2, RoundingMode.HALF_UP)
            TaxResult(amount, tax, total)
        }
    }

    /**
     * SIP / Recurring Monthly Savings Investment:
     * FV = P * [((1 + i)^n - 1) / i] * (1 + i)
     */
    fun calculateSip(
        monthlyDeposit: BigDecimal,
        expectedReturnRateAnnual: BigDecimal,
        tenureYears: Int
    ): SipResult {
        if (monthlyDeposit <= BigDecimal.ZERO || tenureYears <= 0) {
            return SipResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }

        val months = tenureYears * 12
        val i = expectedReturnRateAnnual.divide(BigDecimal("1200"), 10, RoundingMode.HALF_UP).toDouble()
        val p = monthlyDeposit.toDouble()

        val fvDouble = if (i > 0) {
            p * (((1 + i).pow(months.toDouble()) - 1) / i) * (1 + i)
        } else {
            p * months
        }

        val totalInvested = monthlyDeposit.multiply(BigDecimal(months)).setScale(2, RoundingMode.HALF_UP)
        if (!fvDouble.isFinite()) {
            return SipResult(totalInvested, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        val totalValue = BigDecimal.valueOf(fvDouble).setScale(2, RoundingMode.HALF_UP)
        val estimatedReturns = totalValue.subtract(totalInvested).setScale(2, RoundingMode.HALF_UP)

        return SipResult(totalInvested, estimatedReturns, totalValue)
    }

    /**
     * Bill Split with tip
     */
    fun calculateBillSplit(
        subtotal: BigDecimal,
        tipPercent: BigDecimal,
        peopleCount: Int
    ): BillSplitResult {
        val people = if (peopleCount > 0) peopleCount else 1
        val tip = subtotal.multiply(tipPercent).divide(BigDecimal("100"), 2, RoundingMode.HALF_UP)
        val total = subtotal.add(tip).setScale(2, RoundingMode.HALF_UP)
        val share = total.divide(BigDecimal(people), 2, RoundingMode.HALF_UP)

        return BillSplitResult(subtotal, tip, total, share)
    }

    /**
     * Unit Conversion: BDT/INR Base amount <-> Lakh, Crore, Million, Billion
     */
    fun convertLargeNumberUnit(amount: BigDecimal, fromUnit: String, toUnit: String): BigDecimal {
        val multipliers = mapOf(
            "Unit (1)" to BigDecimal("1"),
            "Thousand (1K)" to BigDecimal("1000"),
            "Lakh (100K)" to BigDecimal("100000"),
            "Million (1M)" to BigDecimal("1000000"),
            "Crore (10M)" to BigDecimal("10000000"),
            "Billion (1B)" to BigDecimal("1000000000"),
            "Trillion (1T)" to BigDecimal("1000000000000")
        )

        val fromMult = multipliers[fromUnit] ?: BigDecimal.ONE
        val toMult = multipliers[toUnit] ?: BigDecimal.ONE

        val baseValue = amount.multiply(fromMult)
        return baseValue.divide(toMult, 6, RoundingMode.HALF_UP).stripTrailingZeros()
    }
}

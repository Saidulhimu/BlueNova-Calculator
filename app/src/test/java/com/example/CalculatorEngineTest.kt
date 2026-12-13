package com.example

import com.example.calculator.currency.CurrencyRepository
import com.example.calculator.engine.AngleMode
import com.example.calculator.engine.EvalResult
import com.example.calculator.engine.MathEngine
import com.example.calculator.financial.FinancialCalculator
import com.example.calculator.formula.FormulaEngine
import com.example.calculator.formula.FormulaResult
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class CalculatorEngineTest {

    @Test
    fun testBasicArithmetic() {
        // 1. 2 + 2 = 4
        val res1 = MathEngine.evaluate("2 + 2")
        assertTrue(res1 is EvalResult.Success)
        assertEquals(4.0, (res1 as EvalResult.Success).value, 1e-9)

        // 2. 25 × 40 = 1000
        val res2 = MathEngine.evaluate("25 * 40")
        assertTrue(res2 is EvalResult.Success)
        assertEquals(1000.0, (res2 as EvalResult.Success).value, 1e-9)

        // 3. 10000000 + 25000000 = 35000000
        val res3 = MathEngine.evaluate("10000000 + 25000000")
        assertTrue(res3 is EvalResult.Success)
        assertEquals(35000000.0, (res3 as EvalResult.Success).value, 1e-9)

        // 4. 15% of 200000 = 30000 (200000 * 15%)
        val res4 = MathEngine.evaluate("200000 * 15%")
        assertTrue(res4 is EvalResult.Success)
        assertEquals(30000.0, (res4 as EvalResult.Success).value, 1e-9)

        // 5. (2 + 3) × 4 = 20
        val res5 = MathEngine.evaluate("(2 + 3) * 4")
        assertTrue(res5 is EvalResult.Success)
        assertEquals(20.0, (res5 as EvalResult.Success).value, 1e-9)
    }

    @Test
    fun testScientificFunctions() {
        // 6. sqrt(144) = 12
        val res6 = MathEngine.evaluate("sqrt(144)")
        assertTrue(res6 is EvalResult.Success)
        assertEquals(12.0, (res6 as EvalResult.Success).value, 1e-9)

        // 7. sin(30°) = 0.5 within appropriate tolerance
        val res7 = MathEngine.evaluate("sin(30)", angleMode = AngleMode.DEGREE)
        assertTrue(res7 is EvalResult.Success)
        assertEquals(0.5, (res7 as EvalResult.Success).value, 1e-6)

        // 8. log10(1000) = 3
        val res8 = MathEngine.evaluate("log(1000)")
        assertTrue(res8 is EvalResult.Success)
        assertEquals(3.0, (res8 as EvalResult.Success).value, 1e-9)

        // 9. Factorial of 5 = 120
        val res9 = MathEngine.evaluate("5!")
        assertTrue(res9 is EvalResult.Success)
        assertEquals(120.0, (res9 as EvalResult.Success).value, 1e-9)

        // 10. exp(), recip(), constant e, and scientific notation
        val resExp = MathEngine.evaluate("exp(1)")
        assertTrue(resExp is EvalResult.Success)
        assertEquals(Math.E, (resExp as EvalResult.Success).value, 1e-9)

        val resRecip = MathEngine.evaluate("recip(4)")
        assertTrue(resRecip is EvalResult.Success)
        assertEquals(0.25, (resRecip as EvalResult.Success).value, 1e-9)

        val resTwoE = MathEngine.evaluate("2e")
        assertTrue(resTwoE is EvalResult.Success)
        assertEquals(2 * Math.E, (resTwoE as EvalResult.Success).value, 1e-9)

        val resSci = MathEngine.evaluate("1e5 + 2.5e-2")
        assertTrue(resSci is EvalResult.Success)
        assertEquals(100000.025, (resSci as EvalResult.Success).value, 1e-9)

        val resBengali = MathEngine.evaluate("১২ + ৮")
        assertTrue(resBengali is EvalResult.Success)
        assertEquals(20.0, (resBengali as EvalResult.Success).value, 1e-9)
    }

    @Test
    fun testSouthAsianNumberFormatting() {
        // 1 crore = 1,00,00,000
        val formatted = MathEngine.formatSouthAsianGrouping("10000000")
        assertEquals("1,00,00,000", formatted)

        // 1234567 = 12,34,567
        val formatted2 = MathEngine.formatSouthAsianGrouping("1234567")
        assertEquals("12,34,567", formatted2)

        // Bengali digits conversion
        val bengali = MathEngine.toBengaliDigits("12345")
        assertEquals("১২৩৪৫", bengali)
    }

    @Test
    fun testSpreadsheetFormulas() {
        // =SUM(10000000, 25000000, 5000000)
        val sumRes = FormulaEngine.evaluate("=SUM(10000000, 25000000, 5000000)")
        assertTrue(sumRes is FormulaResult.NumberResult)
        assertEquals(40000000.0, (sumRes as FormulaResult.NumberResult).value, 1e-9)

        // =AVERAGE(100, 200, 300)
        val avgRes = FormulaEngine.evaluate("=AVERAGE(100, 200, 300)")
        assertTrue(avgRes is FormulaResult.NumberResult)
        assertEquals(200.0, (avgRes as FormulaResult.NumberResult).value, 1e-9)

        // =ROUND(12345.678, 2)
        val roundRes = FormulaEngine.evaluate("=ROUND(12345.678, 2)")
        assertTrue(roundRes is FormulaResult.NumberResult)
        assertEquals(12345.68, (roundRes as FormulaResult.NumberResult).value, 1e-9)

        // =IF(500000 > 300000, 500000, 300000)
        val ifRes = FormulaEngine.evaluate("=IF(500000 > 300000, 500000, 300000)")
        assertTrue(ifRes is FormulaResult.NumberResult)
        assertEquals(500000.0, (ifRes as FormulaResult.NumberResult).value, 1e-9)

        // =SQRT(144)
        val sqrtRes = FormulaEngine.evaluate("=SQRT(144)")
        assertTrue(sqrtRes is FormulaResult.NumberResult)
        assertEquals(12.0, (sqrtRes as FormulaResult.NumberResult).value, 1e-9)
    }

    @Test
    fun testFinancialCalculations() {
        // 1 Crore to Lakh conversion: 1 Crore = 100 Lakh
        val converted = FinancialCalculator.convertLargeNumberUnit(
            BigDecimal("1"),
            "Crore (10M)",
            "Lakh (100K)"
        )
        assertEquals(0, BigDecimal("100").compareTo(converted))

        // VAT 15% on 10,000 Exclusive: Tax = 1500, Total = 11500
        val taxRes = FinancialCalculator.calculateTax(BigDecimal("10000"), BigDecimal("15"), isTaxInclusive = false)
        assertEquals(BigDecimal("1500.00"), taxRes.taxAmount)
        assertEquals(BigDecimal("11500.00"), taxRes.totalAmount)

        // Profit: CP 800, SP 1000 -> Profit 200, Margin 20%, Markup 25%
        val profitRes = FinancialCalculator.calculateProfitLoss(BigDecimal("800"), BigDecimal("1000"))
        assertTrue(profitRes.isProfit)
        assertEquals(BigDecimal("200.00"), profitRes.profitOrLossAmount)
        assertEquals(BigDecimal("20.00"), profitRes.profitMarginPercent)
        assertEquals(BigDecimal("25.00"), profitRes.markupPercent)

        // Large-input overflow guard should not throw NumberFormatException
        val hugeInterest = FinancialCalculator.calculateCompoundInterest(
            BigDecimal("1000"),
            BigDecimal("100"),
            BigDecimal("10000")
        )
        assertEquals(BigDecimal.ZERO, hugeInterest.totalAmount)
    }

    @Test
    fun testErrorHandlingGraceful() {
        // Division by zero
        val divZero = MathEngine.evaluate("10 / 0")
        assertTrue(divZero is EvalResult.Error)

        // Sqrt negative
        val negSqrt = MathEngine.evaluate("sqrt(-25)")
        assertTrue(negSqrt is EvalResult.Error)

        // Invalid syntax
        val syntaxErr = MathEngine.evaluate("5 + * 3")
        assertTrue(syntaxErr is EvalResult.Error)
    }
}

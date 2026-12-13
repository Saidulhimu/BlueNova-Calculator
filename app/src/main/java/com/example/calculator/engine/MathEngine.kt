package com.example.calculator.engine

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.*

enum class AngleMode {
    DEGREE, RADIAN
}

sealed class EvalResult {
    data class Success(val value: Double, val bigDecimalValue: BigDecimal? = null) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

object MathEngine {

    private val MATH_CONTEXT = MathContext(34, RoundingMode.HALF_UP)

    /**
     * Evaluates a mathematical expression string.
     * Supports basic arithmetic, operator precedence, parentheses,
     * functions (sin, cos, tan, asin, acos, atan, sinh, cosh, tanh,
     * log, ln, sqrt, cbrt, fact/!, abs, exp, 1/x), powers (^),
     * percentages (%), constants (π, e), and permutations/combinations (nPr, nCr).
     */
    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEGREE,
        precision: Int = 10
    ): EvalResult {
        val sanitized = sanitize(expression)
        if (sanitized.isEmpty()) {
            return EvalResult.Success(0.0)
        }

        return try {
            val parser = ExpressionParser(sanitized, angleMode)
            val value = parser.parse()
            if (value.isNaN()) {
                EvalResult.Error("Undefined")
            } else if (value.isInfinite()) {
                if (value > 0) EvalResult.Error("Overflow (∞)") else EvalResult.Error("Underflow (-∞)")
            } else {
                EvalResult.Success(value)
            }
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Invalid expression")
        } catch (e: Exception) {
            EvalResult.Error("Syntax error")
        }
    }

    private val STANDALONE_E_REGEX = Regex("(?<![a-zA-Z_])e(?![a-zA-Z_])")
    private val BENGALI_TO_ASCII = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )

    fun normalizeBengaliDigits(input: String): String {
        return buildString(input.length) {
            for (ch in input) {
                append(BENGALI_TO_ASCII[ch] ?: ch)
            }
        }
    }

    private fun sanitize(expr: String): String {
        val normalizedDigits = normalizeBengaliDigits(expr)
        val replacedOperators = normalizedDigits
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "PI")
            .replace(",", "")
            .trim()

        // Replace standalone Euler's constant 'e' without corrupting functions (exp, recip) or scientific notation (1e5, 2.5e-3)
        return STANDALONE_E_REGEX.replace(replacedOperators) { match ->
            val idx = match.range.first
            val prevIsDigitOrDot = idx > 0 && (replacedOperators[idx - 1].isDigit() || replacedOperators[idx - 1] == '.')
            val nextIdx = idx + 1
            val isSciNotation = prevIsDigitOrDot && nextIdx < replacedOperators.length && (
                replacedOperators[nextIdx].isDigit() ||
                    ((replacedOperators[nextIdx] == '+' || replacedOperators[nextIdx] == '-') &&
                        nextIdx + 1 < replacedOperators.length && replacedOperators[nextIdx + 1].isDigit())
                )
            if (isSciNotation) "e" else "E_CONST"
        }
    }

    /**
     * Formats a numeric string or double into readable format
     * with choice of standard grouping (1,000,000) or South Asian (10,00,000 - Lakh/Crore).
     */
    fun formatNumber(
        value: Double,
        useSouthAsianSystem: Boolean = false,
        useBengaliDigits: Boolean = false,
        maxDecimals: Int = 8
    ): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        // Handle very large numbers or small numbers with scientific notation
        val absVal = abs(value)
        val formatted = if (absVal >= 1e15 || (absVal > 0 && absVal < 1e-6)) {
            val df = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            df.format(value)
        } else {
            val bd = BigDecimal.valueOf(value).setScale(maxDecimals, RoundingMode.HALF_UP).stripTrailingZeros()
            val plain = bd.toPlainString()
            val parts = plain.split(".")
            val integerPart = parts[0]
            val decimalPart = if (parts.size > 1) parts[1] else ""

            val groupedInt = if (useSouthAsianSystem) {
                formatSouthAsianGrouping(integerPart)
            } else {
                formatStandardGrouping(integerPart)
            }

            if (decimalPart.isNotEmpty()) {
                "$groupedInt.$decimalPart"
            } else {
                groupedInt
            }
        }

        return if (useBengaliDigits) toBengaliDigits(formatted) else formatted
    }

    private fun formatStandardGrouping(numStr: String): String {
        val isNegative = numStr.startsWith("-")
        val digits = if (isNegative) numStr.substring(1) else numStr
        val sb = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            sb.append(digits[i])
            count++
            if (count % 3 == 0 && i > 0) {
                sb.append(',')
            }
        }
        val res = sb.reverse().toString()
        return if (isNegative) "-$res" else res
    }

    /**
     * South Asian number system: 3 digits for first group (hundreds), then groups of 2 (thousands, lakhs, crores).
     * e.g. 10000000 -> 1,00,00,000 (1 crore)
     */
    fun formatSouthAsianGrouping(numStr: String): String {
        val isNegative = numStr.startsWith("-")
        val digits = if (isNegative) numStr.substring(1) else numStr
        if (digits.length <= 3) return numStr

        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            sb.append(rest[i])
            count++
            if (count % 2 == 0 && i > 0) {
                sb.append(',')
            }
        }
        val groupedRest = sb.reverse().toString()
        val combined = "$groupedRest,$lastThree"
        return if (isNegative) "-$combined" else combined
    }

    fun toBengaliDigits(input: String): String {
        val englishToBengali = mapOf(
            '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
            '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
        )
        val sb = StringBuilder()
        for (ch in input) {
            sb.append(englishToBengali[ch] ?: ch)
        }
        return sb.toString()
    }

    fun factorial(n: Double): Double {
        if (n < 0 || n != floor(n)) {
            throw ArithmeticException("Factorial requires non-negative integer")
        }
        if (n > 170) {
            throw ArithmeticException("Factorial overflow (>170!)")
        }
        var result = 1.0
        val count = n.toInt()
        for (i in 2..count) {
            result *= i
        }
        return result
    }

    fun permutations(n: Double, r: Double): Double {
        if (n < 0 || r < 0 || r > n || n != floor(n) || r != floor(r)) {
            throw ArithmeticException("Invalid nPr arguments")
        }
        var res = 1.0
        val nInt = n.toInt()
        val rInt = r.toInt()
        for (i in (nInt - rInt + 1)..nInt) {
            res *= i
        }
        return res
    }

    fun combinations(n: Double, r: Double): Double {
        if (n < 0 || r < 0 || r > n || n != floor(n) || r != floor(r)) {
            throw ArithmeticException("Invalid nCr arguments")
        }
        val p = permutations(n, r)
        val f = factorial(r)
        return p / f
    }
}

private class ExpressionParser(
    private val expr: String,
    private val angleMode: AngleMode
) {
    private var pos = -1
    private var ch = ' '

    private fun nextChar() {
        pos++
        ch = if (pos < expr.length) expr[pos] else '\u0000'
    }

    private fun eat(charToEat: Char): Boolean {
        while (ch == ' ') nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < expr.length) {
            throw IllegalArgumentException("Unexpected character: $ch")
        }
        return x
    }

    // Expression: Term + Term, Term - Term
    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            when {
                eat('+') -> x += parseTerm()
                eat('-') -> x -= parseTerm()
                else -> return x
            }
        }
    }

    // Term: Factor * Factor, Factor / Factor, Factor % Factor
    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            when {
                eat('*') -> x *= parseFactor()
                eat('/') -> {
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Cannot divide by zero")
                    x /= divisor
                }
                eat('%') -> {
                    // Modulo or percentage
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Cannot divide by zero")
                    x %= divisor
                }
                else -> return x
            }
        }
    }

    // Factor: Unary +, -, Base ^ Exponent, and postfix ! (factorial) or % (percent)
    private fun parseFactor(): Double {
        while (ch == ' ') nextChar()
        if (eat('+')) return +parseFactor()
        if (eat('-')) return -parseFactor()

        var x: Double
        val startPos = pos

        if (eat('(')) {
            x = parseExpression()
            if (!eat(')')) throw IllegalArgumentException("Missing closing parenthesis")
        } else if ((ch in '0'..'9') || ch == '.') {
            while ((ch in '0'..'9') || ch == '.') nextChar()
            // Optional scientific notation (e.g. 1e5, 2.5E-3); only consume E/e if followed by [+-]?digit
            if (ch == 'E' || ch == 'e') {
                val next1 = if (pos + 1 < expr.length) expr[pos + 1] else '\u0000'
                val next2 = if (pos + 2 < expr.length) expr[pos + 2] else '\u0000'
                val hasExponentDigits = next1 in '0'..'9' ||
                    ((next1 == '+' || next1 == '-') && next2 in '0'..'9')
                if (hasExponentDigits) {
                    nextChar()
                    if (ch == '+' || ch == '-') nextChar()
                    while (ch in '0'..'9') nextChar()
                }
            }
            val numStr = expr.substring(startPos, pos)
            x = numStr.toDouble()
        } else if (ch in 'a'..'z' || ch in 'A'..'Z' || ch == '_') {
            while (ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '_') nextChar()
            val func = expr.substring(startPos, pos)

            // Handle constants
            x = when (func) {
                "PI" -> Math.PI
                "E_CONST" -> Math.E
                else -> {
                    // Must be followed by arguments, usually in parentheses: func(arg) or func(arg1, arg2)
                    if (!eat('(')) {
                        throw IllegalArgumentException("Expected '(' after function $func")
                    }
                    val arg1 = parseExpression()
                    val arg2 = if (eat(',')) parseExpression() else null
                    if (!eat(')')) throw IllegalArgumentException("Missing closing parenthesis after $func")

                    evaluateFunction(func, arg1, arg2)
                }
            }
        } else {
            throw IllegalArgumentException("Unexpected character: $ch at position $pos")
        }

        // Postfix operations: factorial (!), percentage (%)
        while (true) {
            when {
                eat('!') -> x = MathEngine.factorial(x)
                eat('%') -> x /= 100.0
                eat('^') -> {
                    val exp = parseFactor()
                    x = x.pow(exp)
                }
                else -> break
            }
        }

        // Implicit multiplication check (e.g., 2(3) -> 6, 2PI -> 2*PI, 2exp(1) -> 2*exp(1), (2)(3) -> 6)
        while (ch == ' ' ) nextChar()
        if (ch == '(' || (ch in 'a'..'z') || (ch in 'A'..'Z')) {
            x *= parseFactor()
        }

        return x
    }

    private fun evaluateFunction(func: String, arg1: Double, arg2: Double?): Double {
        return when (func.lowercase(Locale.ROOT)) {
            "sin" -> {
                val rad = if (angleMode == AngleMode.DEGREE) Math.toRadians(arg1) else arg1
                // Clean up sin(180°) which has slight floating point inaccuracy
                val s = sin(rad)
                if (abs(s) < 1e-15) 0.0 else s
            }
            "cos" -> {
                val rad = if (angleMode == AngleMode.DEGREE) Math.toRadians(arg1) else arg1
                val c = cos(rad)
                if (abs(c) < 1e-15) 0.0 else c
            }
            "tan" -> {
                if (angleMode == AngleMode.DEGREE) {
                    val mod = (abs(arg1) % 180)
                    if (abs(mod - 90) < 1e-9) throw ArithmeticException("Undefined (tan 90°)")
                    tan(Math.toRadians(arg1))
                } else {
                    tan(arg1)
                }
            }
            "asin" -> {
                if (arg1 < -1.0 || arg1 > 1.0) throw ArithmeticException("Domain error for asin: [-1, 1]")
                val res = asin(arg1)
                if (angleMode == AngleMode.DEGREE) Math.toDegrees(res) else res
            }
            "acos" -> {
                if (arg1 < -1.0 || arg1 > 1.0) throw ArithmeticException("Domain error for acos: [-1, 1]")
                val res = acos(arg1)
                if (angleMode == AngleMode.DEGREE) Math.toDegrees(res) else res
            }
            "atan" -> {
                val res = atan(arg1)
                if (angleMode == AngleMode.DEGREE) Math.toDegrees(res) else res
            }
            "sinh" -> sinh(arg1)
            "cosh" -> cosh(arg1)
            "tanh" -> tanh(arg1)
            "asinh" -> ln(arg1 + sqrt(arg1 * arg1 + 1.0))
            "acosh" -> {
                if (arg1 < 1.0) throw ArithmeticException("Domain error for acosh: x >= 1")
                ln(arg1 + sqrt(arg1 * arg1 - 1.0))
            }
            "atanh" -> {
                if (arg1 <= -1.0 || arg1 >= 1.0) throw ArithmeticException("Domain error for atanh: (-1, 1)")
                0.5 * ln((1.0 + arg1) / (1.0 - arg1))
            }
            "log", "log10" -> {
                if (arg1 <= 0) throw ArithmeticException("Domain error for log: x > 0")
                log10(arg1)
            }
            "ln" -> {
                if (arg1 <= 0) throw ArithmeticException("Domain error for ln: x > 0")
                ln(arg1)
            }
            "log2" -> {
                if (arg1 <= 0) throw ArithmeticException("Domain error for log2: x > 0")
                log2(arg1)
            }
            "logn" -> {
                val base = arg2 ?: 10.0
                if (arg1 <= 0 || base <= 0 || base == 1.0) throw ArithmeticException("Invalid logn arguments")
                ln(arg1) / ln(base)
            }
            "sqrt" -> {
                if (arg1 < 0) throw ArithmeticException("Domain error: negative sqrt")
                sqrt(arg1)
            }
            "cbrt" -> cbrt(arg1)
            "root" -> {
                val n = arg2 ?: 2.0
                if (n == 0.0) throw ArithmeticException("Cannot take 0th root")
                if (arg1 < 0 && (n.toInt() % 2 == 0)) throw ArithmeticException("Domain error: even root of negative")
                if (arg1 < 0) -(-arg1).pow(1.0 / n) else arg1.pow(1.0 / n)
            }
            "abs" -> abs(arg1)
            "exp" -> exp(arg1)
            "recip" -> {
                if (arg1 == 0.0) throw ArithmeticException("Cannot divide by zero")
                1.0 / arg1
            }
            "fact" -> MathEngine.factorial(arg1)
            "npr" -> {
                val r = arg2 ?: throw IllegalArgumentException("nPr requires 2 arguments: nPr(n, r)")
                MathEngine.permutations(arg1, r)
            }
            "ncr" -> {
                val r = arg2 ?: throw IllegalArgumentException("nCr requires 2 arguments: nCr(n, r)")
                MathEngine.combinations(arg1, r)
            }
            else -> throw IllegalArgumentException("Unknown function: $func")
        }
    }
}

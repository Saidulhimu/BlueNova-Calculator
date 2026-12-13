package com.example.calculator.formula

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.*

sealed class FormulaResult {
    data class NumberResult(val value: Double) : FormulaResult()
    data class BooleanResult(val value: Boolean) : FormulaResult()
    data class TextResult(val value: String) : FormulaResult()
    data class ErrorResult(val message: String) : FormulaResult()
}

data class FormulaDoc(
    val name: String,
    val syntax: String,
    val description: String,
    val category: String,
    val example: String
)

object FormulaEngine {

    val DOCUMENTED_FORMULAS = listOf(
        FormulaDoc("SUM", "=SUM(number1, [number2], ...)", "Adds all numbers in the arguments or cell range.", "Math", "=SUM(10000000, 25000000, 5000000)"),
        FormulaDoc("AVERAGE", "=AVERAGE(number1, [number2], ...)", "Returns the average (arithmetic mean) of arguments.", "Statistical", "=AVERAGE(100, 200, 300)"),
        FormulaDoc("MIN", "=MIN(number1, [number2], ...)", "Returns the smallest number in a set of values.", "Statistical", "=MIN(150, 45, 890, 23)"),
        FormulaDoc("MAX", "=MAX(number1, [number2], ...)", "Returns the largest number in a set of values.", "Statistical", "=MAX(150, 45, 890, 23)"),
        FormulaDoc("COUNT", "=COUNT(val1, [val2], ...)", "Counts how many numbers are in the arguments.", "Statistical", "=COUNT(10, 20, \"text\", 30)"),
        FormulaDoc("COUNTA", "=COUNTA(val1, [val2], ...)", "Counts non-empty values in the arguments.", "Statistical", "=COUNTA(10, 20, \"text\", 30)"),
        FormulaDoc("ABS", "=ABS(number)", "Returns the absolute value of a number.", "Math", "=ABS(-125.75)"),
        FormulaDoc("ROUND", "=ROUND(number, num_digits)", "Rounds a number to a specified number of digits.", "Math", "=ROUND(12345.678, 2)"),
        FormulaDoc("ROUNDUP", "=ROUNDUP(number, num_digits)", "Rounds a number up, away from 0.", "Math", "=ROUNDUP(3.14159, 2)"),
        FormulaDoc("ROUNDDOWN", "=ROUNDDOWN(number, num_digits)", "Rounds a number down, toward 0.", "Math", "=ROUNDDOWN(3.14159, 2)"),
        FormulaDoc("CEILING", "=CEILING(number, significance)", "Rounds a number up to nearest multiple.", "Math", "=CEILING(24.3, 5)"),
        FormulaDoc("FLOOR", "=FLOOR(number, significance)", "Rounds a number down to nearest multiple.", "Math", "=FLOOR(24.3, 5)"),
        FormulaDoc("POWER", "=POWER(base, power)", "Returns the result of a number raised to a power.", "Math", "=POWER(5, 3)"),
        FormulaDoc("SQRT", "=SQRT(number)", "Returns the positive square root of a number.", "Math", "=SQRT(144)"),
        FormulaDoc("MOD", "=MOD(number, divisor)", "Returns the remainder after number is divided by divisor.", "Math", "=MOD(10, 3)"),
        FormulaDoc("PRODUCT", "=PRODUCT(number1, [number2], ...)", "Multiplies all the numbers given as arguments.", "Math", "=PRODUCT(5, 10, 20)"),
        FormulaDoc("IF", "=IF(condition, value_if_true, value_if_false)", "Returns one value if condition is TRUE, and another if FALSE.", "Logical", "=IF(500000 > 300000, 500000, 300000)"),
        FormulaDoc("AND", "=AND(logical1, [logical2], ...)", "Returns TRUE if all arguments are TRUE.", "Logical", "=AND(5 > 2, 10 < 20)"),
        FormulaDoc("OR", "=OR(logical1, [logical2], ...)", "Returns TRUE if any argument is TRUE.", "Logical", "=OR(5 > 10, 10 < 20)"),
        FormulaDoc("SUMPRODUCT", "=SUMPRODUCT(array1, array2, ...)", "Multiplies corresponding components in arrays and returns the sum.", "Math", "=SUMPRODUCT(100, 250, 10)"),
        FormulaDoc("PERCENTAGE", "=PERCENTAGE(part, total)", "Calculates what percentage 'part' is of 'total'.", "Financial", "=PERCENTAGE(30000, 200000)"),
        FormulaDoc("SUMIF", "=SUMIF(range, condition, [sum_range])", "Adds cells specified by a given condition or criteria.", "Statistical", "=SUMIF(A1:A5, \">100\")"),
        FormulaDoc("COUNTIF", "=COUNTIF(range, condition)", "Counts cells that meet a specified condition.", "Statistical", "=COUNTIF(A1:A5, \">50\")"),
        FormulaDoc("PMT", "=PMT(rate, nper, pv)", "Calculates payment for a loan based on constant payments and interest.", "Financial", "=PMT(0.08/12, 60, -1000000)"),
        FormulaDoc("FV", "=FV(rate, nper, pmt, [pv])", "Returns the future value of an investment.", "Financial", "=FV(0.07/12, 120, -5000, 0)")
    )

    fun evaluate(
        input: String,
        cellLookup: (String) -> Double? = { null },
        rangeLookup: (String, String) -> List<Double> = { _, _ -> emptyList() }
    ): FormulaResult {
        var trimmed = input.trim()
        if (trimmed.startsWith("=")) {
            trimmed = trimmed.substring(1).trim()
        }
        if (trimmed.isEmpty()) {
            return FormulaResult.TextResult("")
        }

        return try {
            val parenIndex = trimmed.indexOf('(')
            if (parenIndex == -1) {
                // Could be a cell reference or simple arithmetic expression
                val cellVal = cellLookup(trimmed.uppercase(Locale.ROOT))
                if (cellVal != null) {
                    return FormulaResult.NumberResult(cellVal)
                }
                // Try evaluating as math expression
                val mathRes = com.example.calculator.engine.MathEngine.evaluate(trimmed)
                return when (mathRes) {
                    is com.example.calculator.engine.EvalResult.Success -> FormulaResult.NumberResult(mathRes.value)
                    is com.example.calculator.engine.EvalResult.Error -> FormulaResult.ErrorResult(mathRes.message)
                }
            }

            val funcName = trimmed.substring(0, parenIndex).trim().uppercase(Locale.ROOT)
            val argsRaw = trimmed.substring(parenIndex + 1).let {
                if (it.endsWith(")")) it.dropLast(1) else it
            }

            val args = splitTopLevelArgs(argsRaw)
            executeFormula(funcName, args, cellLookup, rangeLookup)
        } catch (e: Exception) {
            FormulaResult.ErrorResult(e.message ?: "Evaluation error")
        }
    }

    private fun executeFormula(
        funcName: String,
        args: List<String>,
        cellLookup: (String) -> Double?,
        rangeLookup: (String, String) -> List<Double>
    ): FormulaResult {
        when (funcName) {
            "SUM" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                return FormulaResult.NumberResult(numbers.sum())
            }
            "AVERAGE" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                if (numbers.isEmpty()) return FormulaResult.ErrorResult("#DIV/0!")
                return FormulaResult.NumberResult(numbers.average())
            }
            "MIN" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                if (numbers.isEmpty()) return FormulaResult.ErrorResult("No numbers in arguments")
                return FormulaResult.NumberResult(numbers.minOrNull() ?: 0.0)
            }
            "MAX" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                if (numbers.isEmpty()) return FormulaResult.ErrorResult("No numbers in arguments")
                return FormulaResult.NumberResult(numbers.maxOrNull() ?: 0.0)
            }
            "COUNT" -> {
                var count = 0
                for (arg in args) {
                    if (arg.contains(":")) {
                        val parts = arg.split(":")
                        count += rangeLookup(parts[0].trim(), parts[1].trim()).size
                    } else {
                        val num = evalToDoubleOrNull(arg, cellLookup)
                        if (num != null) count++
                    }
                }
                return FormulaResult.NumberResult(count.toDouble())
            }
            "COUNTA" -> {
                var count = 0
                for (arg in args) {
                    if (arg.contains(":")) {
                        val parts = arg.split(":")
                        count += rangeLookup(parts[0].trim(), parts[1].trim()).size
                    } else {
                        val trimmed = arg.trim()
                        if (trimmed.isNotEmpty() && trimmed != "\"\"") count++
                    }
                }
                return FormulaResult.NumberResult(count.toDouble())
            }
            "ABS" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("ABS requires 1 argument")
                val n = evalToDouble(args[0], cellLookup)
                return FormulaResult.NumberResult(abs(n))
            }
            "ROUND" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("ROUND requires arguments: (number, digits)")
                val n = evalToDouble(args[0], cellLookup)
                val digits = if (args.size > 1) evalToDouble(args[1], cellLookup).toInt() else 0
                val bd = BigDecimal.valueOf(n).setScale(digits, RoundingMode.HALF_UP)
                return FormulaResult.NumberResult(bd.toDouble())
            }
            "ROUNDUP" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("ROUNDUP requires arguments")
                val n = evalToDouble(args[0], cellLookup)
                val digits = if (args.size > 1) evalToDouble(args[1], cellLookup).toInt() else 0
                val bd = BigDecimal.valueOf(n).setScale(digits, RoundingMode.UP)
                return FormulaResult.NumberResult(bd.toDouble())
            }
            "ROUNDDOWN" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("ROUNDDOWN requires arguments")
                val n = evalToDouble(args[0], cellLookup)
                val digits = if (args.size > 1) evalToDouble(args[1], cellLookup).toInt() else 0
                val bd = BigDecimal.valueOf(n).setScale(digits, RoundingMode.DOWN)
                return FormulaResult.NumberResult(bd.toDouble())
            }
            "CEILING" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("CEILING requires (number, significance)")
                val n = evalToDouble(args[0], cellLookup)
                val sig = if (args.size > 1) evalToDouble(args[1], cellLookup) else 1.0
                if (sig == 0.0) return FormulaResult.NumberResult(0.0)
                val res = ceil(n / sig) * sig
                return FormulaResult.NumberResult(res)
            }
            "FLOOR" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("FLOOR requires (number, significance)")
                val n = evalToDouble(args[0], cellLookup)
                val sig = if (args.size > 1) evalToDouble(args[1], cellLookup) else 1.0
                if (sig == 0.0) return FormulaResult.NumberResult(0.0)
                val res = floor(n / sig) * sig
                return FormulaResult.NumberResult(res)
            }
            "POWER" -> {
                if (args.size < 2) return FormulaResult.ErrorResult("POWER requires (base, exponent)")
                val base = evalToDouble(args[0], cellLookup)
                val exp = evalToDouble(args[1], cellLookup)
                return FormulaResult.NumberResult(base.pow(exp))
            }
            "SQRT" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("SQRT requires 1 argument")
                val n = evalToDouble(args[0], cellLookup)
                if (n < 0) return FormulaResult.ErrorResult("#NUM! (Negative root)")
                return FormulaResult.NumberResult(sqrt(n))
            }
            "MOD" -> {
                if (args.size < 2) return FormulaResult.ErrorResult("MOD requires (number, divisor)")
                val n = evalToDouble(args[0], cellLookup)
                val d = evalToDouble(args[1], cellLookup)
                if (d == 0.0) return FormulaResult.ErrorResult("#DIV/0!")
                return FormulaResult.NumberResult(n % d)
            }
            "PRODUCT" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                if (numbers.isEmpty()) return FormulaResult.NumberResult(0.0)
                var p = 1.0
                for (num in numbers) p *= num
                return FormulaResult.NumberResult(p)
            }
            "IF" -> {
                if (args.size < 2) return FormulaResult.ErrorResult("IF requires at least 2 arguments: (condition, true_val, [false_val])")
                val condStr = args[0]
                val condResult = evalCondition(condStr, cellLookup)
                return if (condResult) {
                    evalExpressionOrLiteral(args[1], cellLookup)
                } else {
                    if (args.size > 2) evalExpressionOrLiteral(args[2], cellLookup) else FormulaResult.BooleanResult(false)
                }
            }
            "AND" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("AND requires arguments")
                for (arg in args) {
                    if (!evalCondition(arg, cellLookup)) {
                        return FormulaResult.BooleanResult(false)
                    }
                }
                return FormulaResult.BooleanResult(true)
            }
            "OR" -> {
                if (args.isEmpty()) return FormulaResult.ErrorResult("OR requires arguments")
                for (arg in args) {
                    if (evalCondition(arg, cellLookup)) {
                        return FormulaResult.BooleanResult(true)
                    }
                }
                return FormulaResult.BooleanResult(false)
            }
            "SUMPRODUCT" -> {
                val numbers = resolveNumericArgs(args, cellLookup, rangeLookup)
                var product = 1.0
                for (n in numbers) product *= n
                return FormulaResult.NumberResult(product)
            }
            "PERCENTAGE" -> {
                if (args.size < 2) return FormulaResult.ErrorResult("PERCENTAGE requires (part, total)")
                val part = evalToDouble(args[0], cellLookup)
                val total = evalToDouble(args[1], cellLookup)
                if (total == 0.0) return FormulaResult.ErrorResult("#DIV/0!")
                return FormulaResult.NumberResult((part / total) * 100.0)
            }
            "PMT" -> {
                // PMT(rate, nper, pv)
                if (args.size < 3) return FormulaResult.ErrorResult("PMT requires (rate, nper, pv)")
                val rate = evalToDouble(args[0], cellLookup)
                val nper = evalToDouble(args[1], cellLookup)
                val pv = evalToDouble(args[2], cellLookup)
                if (rate == 0.0) return FormulaResult.NumberResult(-pv / nper)
                val pmt = (rate * pv * (1 + rate).pow(nper)) / ((1 + rate).pow(nper) - 1)
                return FormulaResult.NumberResult(-pmt)
            }
            "FV" -> {
                // FV(rate, nper, pmt, [pv])
                if (args.size < 3) return FormulaResult.ErrorResult("FV requires (rate, nper, pmt, [pv])")
                val rate = evalToDouble(args[0], cellLookup)
                val nper = evalToDouble(args[1], cellLookup)
                val pmt = evalToDouble(args[2], cellLookup)
                val pv = if (args.size > 3) evalToDouble(args[3], cellLookup) else 0.0
                if (rate == 0.0) return FormulaResult.NumberResult(-(pv + pmt * nper))
                val fv = -(pv * (1 + rate).pow(nper) + pmt * ((1 + rate).pow(nper) - 1) / rate)
                return FormulaResult.NumberResult(fv)
            }
            "SUMIF" -> {
                // SUMIF(range, condition)
                if (args.size < 2) return FormulaResult.ErrorResult("SUMIF requires (range, condition)")
                val rangeArg = args[0]
                val condArg = args[1].trim().trim('"')
                if (!rangeArg.contains(":")) return FormulaResult.ErrorResult("SUMIF range expected (e.g. A1:A5)")
                val parts = rangeArg.split(":")
                val numbers = rangeLookup(parts[0].trim(), parts[1].trim())
                var sum = 0.0
                for (n in numbers) {
                    if (checkNumberCondition(n, condArg)) sum += n
                }
                return FormulaResult.NumberResult(sum)
            }
            "COUNTIF" -> {
                if (args.size < 2) return FormulaResult.ErrorResult("COUNTIF requires (range, condition)")
                val rangeArg = args[0]
                val condArg = args[1].trim().trim('"')
                if (!rangeArg.contains(":")) return FormulaResult.ErrorResult("COUNTIF range expected (e.g. A1:A5)")
                val parts = rangeArg.split(":")
                val numbers = rangeLookup(parts[0].trim(), parts[1].trim())
                var count = 0
                for (n in numbers) {
                    if (checkNumberCondition(n, condArg)) count++
                }
                return FormulaResult.NumberResult(count.toDouble())
            }
            else -> return FormulaResult.ErrorResult("Unknown function: $funcName")
        }
    }

    private fun checkNumberCondition(num: Double, cond: String): Boolean {
        return try {
            when {
                cond.startsWith(">=") -> num >= cond.substring(2).toDouble()
                cond.startsWith("<=") -> num <= cond.substring(2).toDouble()
                cond.startsWith(">") -> num > cond.substring(1).toDouble()
                cond.startsWith("<") -> num < cond.substring(1).toDouble()
                cond.startsWith("=") -> num == cond.substring(1).toDouble()
                cond.startsWith("<>") -> num != cond.substring(2).toDouble()
                else -> num == cond.toDouble()
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun evalCondition(condStr: String, cellLookup: (String) -> Double?): Boolean {
        val s = condStr.trim()
        val ops = listOf(">=", "<=", "<>", ">", "<", "=")
        for (op in ops) {
            val idx = s.indexOf(op)
            if (idx != -1) {
                val leftStr = s.substring(0, idx).trim()
                val rightStr = s.substring(idx + op.length).trim()
                val left = evalToDouble(leftStr, cellLookup)
                val right = evalToDouble(rightStr, cellLookup)
                return when (op) {
                    ">=" -> left >= right
                    "<=" -> left <= right
                    "<>" -> left != right
                    ">" -> left > right
                    "<" -> left < right
                    "=" -> left == right
                    else -> false
                }
            }
        }
        val d = evalToDoubleOrNull(s, cellLookup)
        return (d != null && d != 0.0)
    }

    private fun evalExpressionOrLiteral(str: String, cellLookup: (String) -> Double?): FormulaResult {
        val trimmed = str.trim()
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return FormulaResult.TextResult(trimmed.substring(1, trimmed.length - 1))
        }
        val num = evalToDoubleOrNull(trimmed, cellLookup)
        return if (num != null) FormulaResult.NumberResult(num) else FormulaResult.TextResult(trimmed)
    }

    private fun evalToDouble(str: String, cellLookup: (String) -> Double?): Double {
        return evalToDoubleOrNull(str, cellLookup) ?: throw IllegalArgumentException("Cannot parse number: $str")
    }

    private fun evalToDoubleOrNull(str: String, cellLookup: (String) -> Double?): Double? {
        val trimmed = str.trim()
        val cell = cellLookup(trimmed.uppercase(Locale.ROOT))
        if (cell != null) return cell

        return when (val res = com.example.calculator.engine.MathEngine.evaluate(trimmed)) {
            is com.example.calculator.engine.EvalResult.Success -> res.value
            is com.example.calculator.engine.EvalResult.Error -> trimmed.toDoubleOrNull()
        }
    }

    private fun resolveNumericArgs(
        args: List<String>,
        cellLookup: (String) -> Double?,
        rangeLookup: (String, String) -> List<Double>
    ): List<Double> {
        val list = mutableListOf<Double>()
        for (arg in args) {
            val trimmed = arg.trim()
            if (trimmed.contains(":")) {
                val parts = trimmed.split(":")
                val start = parts[0].trim()
                val end = parts[1].trim()
                list.addAll(rangeLookup(start, end))
            } else {
                val num = evalToDoubleOrNull(trimmed, cellLookup)
                if (num != null) list.add(num)
            }
        }
        return list
    }

    private fun splitTopLevelArgs(str: String): List<String> {
        val list = mutableListOf<String>()
        var depth = 0
        var inQuotes = false
        val current = StringBuilder()

        for (ch in str) {
            when (ch) {
                '"' -> {
                    inQuotes = !inQuotes
                    current.append(ch)
                }
                '(' -> {
                    if (!inQuotes) depth++
                    current.append(ch)
                }
                ')' -> {
                    if (!inQuotes) depth--
                    current.append(ch)
                }
                ',' -> {
                    if (depth == 0 && !inQuotes) {
                        list.add(current.toString().trim())
                        current.clear()
                    } else {
                        current.append(ch)
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            list.add(current.toString().trim())
        }
        return list
    }
}

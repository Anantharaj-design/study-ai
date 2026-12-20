package com.example.domain.ai

import kotlin.math.abs
import kotlin.math.roundToInt

data class MathSolutionResult(
    val expression: String,
    val hints: List<String>,
    val steps: List<String>,
    val finalAnswer: String
)

object MathStepSolver {

    private val linearRegex = Regex("""^\s*([+-]?\d*)\s*x\s*([+-]\s*\d+)?\s*=\s*([+-]?\d+)\s*$""", RegexOption.IGNORE_CASE)
    private val binaryOpRegex = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*([+\-*/×÷])\s*(-?\d+(?:\.\d+)?)\s*$""")
    private val percentRegex = Regex("""^\s*(\d+(?:\.\d+)?)\s*%\s*of\s*(\d+(?:\.\d+)?)\s*$""", RegexOption.IGNORE_CASE)
    private val fractionRegex = Regex("""^\s*(\d+)\s*/\s*(\d+)\s*([+-])\s*(\d+)\s*/\s*(\d+)\s*$""")

    fun trySolve(rawQuery: String): MathSolutionResult? {
        val cleaned = rawQuery
            .replace("what is", "", ignoreCase = true)
            .replace("solve", "", ignoreCase = true)
            .replace("calculate", "", ignoreCase = true)
            .replace("?", "")
            .trim()

        // 1. Linear equation ax + b = c
        linearRegex.matchEntire(cleaned)?.let { match ->
            val aStr = match.groupValues[1]
            val bStr = match.groupValues[2].replace(" ", "")
            val cStr = match.groupValues[3]
            val a = when (aStr) {
                "", "+" -> 1.0
                "-" -> -1.0
                else -> aStr.toDoubleOrNull() ?: return null
            }
            if (a == 0.0) return null
            val b = if (bStr.isBlank()) 0.0 else (bStr.toDoubleOrNull() ?: return null)
            val c = cStr.toDoubleOrNull() ?: return null
            val rhsAfterMove = c - b
            val x = rhsAfterMove / a
            val xDisplay = formatNumber(x)
            val opMove = if (b >= 0) "Subtract ${formatNumber(b)} from both sides" else "Add ${formatNumber(abs(b))} to both sides"
            return MathSolutionResult(
                expression = cleaned,
                hints = listOf(
                    "Hint 1: Keep the term with 'x' alone on the left side.",
                    "Hint 2: $opMove, then divide both sides by ${formatNumber(a)}."
                ),
                steps = listOf(
                    "Start with: $cleaned",
                    "$opMove -> ${formatNumber(a)}x = ${formatNumber(rhsAfterMove)}",
                    "Divide both sides by ${formatNumber(a)} -> x = ${formatNumber(rhsAfterMove)} / ${formatNumber(a)}",
                    "Final result: x = $xDisplay"
                ),
                finalAnswer = "x = $xDisplay"
            )
        }

        // 2. Percentage: P% of N
        percentRegex.matchEntire(cleaned)?.let { match ->
            val p = match.groupValues[1].toDoubleOrNull() ?: return null
            val n = match.groupValues[2].toDoubleOrNull() ?: return null
            val result = (p / 100.0) * n
            val ans = formatNumber(result)
            return MathSolutionResult(
                expression = "${formatNumber(p)}% of ${formatNumber(n)}",
                hints = listOf(
                    "Hint 1: Percent means 'out of 100', so ${formatNumber(p)}% = ${formatNumber(p)}/100.",
                    "Hint 2: Multiply (${formatNumber(p)} / 100) × ${formatNumber(n)}."
                ),
                steps = listOf(
                    "Convert percentage to fraction: ${formatNumber(p)}% = ${formatNumber(p)} / 100",
                    "Multiply by the number: (${formatNumber(p)} / 100) × ${formatNumber(n)}",
                    "Compute: ${formatNumber(p * n)} / 100 = $ans"
                ),
                finalAnswer = ans
            )
        }

        // 3. Fraction addition / subtraction: a/b +/- c/d
        fractionRegex.matchEntire(cleaned)?.let { match ->
            val a = match.groupValues[1].toLongOrNull() ?: return null
            val b = match.groupValues[2].toLongOrNull() ?: return null
            val op = match.groupValues[3]
            val c = match.groupValues[4].toLongOrNull() ?: return null
            val d = match.groupValues[5].toLongOrNull() ?: return null
            if (b == 0L || d == 0L) return null
            val lcm = lcm(b, d)
            val num1 = a * (lcm / b)
            val num2 = c * (lcm / d)
            val resNum = if (op == "+") num1 + num2 else num1 - num2
            val g = gcd(abs(resNum), lcm)
            val simpNum = resNum / g
            val simpDen = lcm / g
            val ans = if (simpDen == 1L) "$simpNum" else "$simpNum/$simpDen"
            return MathSolutionResult(
                expression = "$a/$b $op $c/$d",
                hints = listOf(
                    "Hint 1: Find a common denominator (LCM of $b and $d is $lcm).",
                    "Hint 2: Convert both fractions to denominator $lcm before combining numerators."
                ),
                steps = listOf(
                    "Find LCM of denominators $b and $d = $lcm",
                    "Convert fractions: $a/$b = $num1/$lcm and $c/$d = $num2/$lcm",
                    "Combine numerators: ($num1 $op $num2) / $lcm = $resNum/$lcm",
                    "Simplify by dividing by GCD ($g): $ans"
                ),
                finalAnswer = ans
            )
        }

        // 4. Basic binary arithmetic
        binaryOpRegex.matchEntire(cleaned)?.let { match ->
            val left = match.groupValues[1].toDoubleOrNull() ?: return null
            val op = match.groupValues[2]
            val right = match.groupValues[3].toDoubleOrNull() ?: return null
            val (opName, res) = when (op) {
                "+" -> "Add" to (left + right)
                "-" -> "Subtract" to (left - right)
                "*", "×" -> "Multiply" to (left * right)
                "/", "÷" -> {
                    if (right == 0.0) {
                        return MathSolutionResult(
                            expression = cleaned,
                            hints = listOf("Division by zero is undefined in mathematics."),
                            steps = listOf("We cannot divide ${formatNumber(left)} by 0 because no number multiplied by 0 gives ${formatNumber(left)}."),
                            finalAnswer = "Undefined"
                        )
                    }
                    "Divide" to (left / right)
                }
                else -> return null
            }
            val ans = formatNumber(res)
            return MathSolutionResult(
                expression = "${formatNumber(left)} $op ${formatNumber(right)}",
                hints = listOf(
                    "Hint 1: Identify the operation: $opName ${formatNumber(left)} and ${formatNumber(right)}.",
                    "Hint 2: Break numbers into tens and ones to check your mental estimate."
                ),
                steps = listOf(
                    "Expression: ${formatNumber(left)} $op ${formatNumber(right)}",
                    "Apply operation ($opName) carefully",
                    "Verified answer: $ans"
                ),
                finalAnswer = ans
            )
        }

        return null
    }

    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a.coerceAtLeast(1L) else gcd(b, a % b)
    private fun lcm(a: Long, b: Long): Long = (a / gcd(a, b)) * b

    private fun formatNumber(value: Double): String {
        val rounded = (value * 1000.0).roundToInt() / 1000.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}

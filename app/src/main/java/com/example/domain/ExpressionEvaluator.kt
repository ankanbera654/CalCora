package com.example.domain

import com.example.data.AngleMode
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

sealed class EvalResult {
  data class Success(val value: Double, val formatted: String) : EvalResult()
  data class Error(val message: String) : EvalResult()
  data object Empty : EvalResult()
}

object NumberFormatter {
  fun format(
    value: Double,
    decimalPrecision: Int = 6,
    useGrouping: Boolean = true,
  ): String {
    if (value.isNaN()) return "Error"
    if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
    val clean = if (abs(value) < 1e-14) 0.0 else value

    // Use scientific notation for very large or very small non-zero numbers
    if (clean != 0.0 && (abs(clean) >= 1e12 || abs(clean) < 1e-9)) {
      val sciPattern = "0." + "#".repeat(decimalPrecision.coerceIn(1, 8)) + "E0"
      val df = DecimalFormat(sciPattern, DecimalFormatSymbols(Locale.US))
      return df.format(clean)
    }

    val rounded = try {
      BigDecimal.valueOf(clean)
        .setScale(decimalPrecision.coerceIn(0, 10), RoundingMode.HALF_UP)
        .stripTrailingZeros()
    } catch (_: NumberFormatException) {
      return clean.toString()
    }

    val finalDouble = rounded.toDouble()
    if (finalDouble == 0.0) return "0"

    val symbols = DecimalFormatSymbols(Locale.US)
    val pattern = if (useGrouping) {
      "#,##0" + if (decimalPrecision > 0) "." + "#".repeat(decimalPrecision.coerceIn(0, 10)) else ""
    } else {
      "0" + if (decimalPrecision > 0) "." + "#".repeat(decimalPrecision.coerceIn(0, 10)) else ""
    }
    val df = DecimalFormat(pattern, symbols)
    return df.format(rounded)
  }

  fun formatPlain(value: Double, decimalPrecision: Int = 6): String =
    format(value, decimalPrecision, useGrouping = false)
}

object ExpressionEvaluator {
  fun evaluate(
    rawExpression: String,
    angleMode: AngleMode = AngleMode.DEG,
    decimalPrecision: Int = 6,
    useGrouping: Boolean = true,
    autoCloseBrackets: Boolean = true,
  ): EvalResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return EvalResult.Empty

    val normalized = preprocess(trimmed, autoCloseBrackets)
    if (normalized.isEmpty()) return EvalResult.Empty

    return try {
      val tokens = tokenize(normalized)
      if (tokens.isEmpty()) return EvalResult.Empty
      val parser = Parser(tokens, angleMode)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error("Invalid syntax")
      }
      if (value.isNaN()) return EvalResult.Error("Math error")
      if (value.isInfinite()) return EvalResult.Error("Cannot divide by zero")
      EvalResult.Success(value, NumberFormatter.format(value, decimalPrecision, useGrouping))
    } catch (e: ArithmeticException) {
      EvalResult.Error(e.message ?: "Math error")
    } catch (e: IllegalArgumentException) {
      EvalResult.Error(e.message ?: "Invalid expression")
    } catch (_: Exception) {
      EvalResult.Error("Invalid expression")
    }
  }

  fun evaluatePreview(
    rawExpression: String,
    angleMode: AngleMode = AngleMode.DEG,
    decimalPrecision: Int = 6,
    useGrouping: Boolean = true,
  ): EvalResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return EvalResult.Empty
    // Avoid showing error while user is mid-expression ending with an operator or open paren
    val lastChar = trimmed.last()
    if (lastChar in listOf('+', '-', '−', '*', '×', '/', '÷', '^', '(', '.')) {
      return EvalResult.Empty
    }
    if (trimmed.endsWith("mod")) return EvalResult.Empty
    return when (val res = evaluate(trimmed, angleMode, decimalPrecision, useGrouping, autoCloseBrackets = true)) {
      is EvalResult.Success -> res
      else -> EvalResult.Empty
    }
  }

  private fun preprocess(input: String, autoCloseBrackets: Boolean): String {
    var s = input
      .replace("×", "*")
      .replace("÷", "/")
      .replace("−", "-")
      .replace(",", "")
      .replace("π", "pi")
      .replace("√(", "sqrt(")
      .replace("√", "sqrt(")
      .replace("∛(", "cbrt(")
      .replace("∛", "cbrt(")
      .replace("sin⁻¹(", "asin(")
      .replace("cos⁻¹(", "acos(")
      .replace("tan⁻¹(", "atan(")
      .replace("sinh⁻¹(", "asinh(")
      .replace("cosh⁻¹(", "acosh(")
      .replace("tanh⁻¹(", "atanh(")
      .replace("²", "^2")
      .replace("³", "^3")

    if (autoCloseBrackets) {
      val openCount = s.count { it == '(' }
      val closeCount = s.count { it == ')' }
      if (openCount > closeCount) {
        s += ")".repeat(openCount - closeCount)
      }
    }
    return s
  }

  private sealed class Token {
    data class Number(val value: Double) : Token()
    data class Ident(val name: String) : Token()
    data class Op(val symbol: String) : Token()
    data object LParen : Token()
    data object RParen : Token()
    data object Factorial : Token()
    data object Percent : Token()
  }

  private fun tokenize(input: String): List<Token> {
    val rawTokens = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var dotSeen = ch == '.'
          i++
          while (i < input.length) {
            val c = input[i]
            if (c.isDigit()) {
              i++
            } else if (c == '.' && !dotSeen) {
              dotSeen = true
              i++
            } else if ((c == 'E' || c == 'e') && i + 1 < input.length &&
              (input[i + 1].isDigit() || ((input[i + 1] == '+' || input[i + 1] == '-') && i + 2 < input.length && input[i + 2].isDigit()))
            ) {
              // Scientific notation like 1.5E-3
              i++
              if (input[i] == '+' || input[i] == '-') i++
              while (i < input.length && input[i].isDigit()) i++
            } else {
              break
            }
          }
          val numStr = input.substring(start, i)
          val num = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number: $numStr")
          rawTokens.add(Token.Number(num))
        }
        ch.isLetter() -> {
          val start = i
          while (i < input.length && (input[i].isLetterOrDigit())) i++
          val ident = input.substring(start, i).lowercase(Locale.US)
          if (ident == "mod") {
            rawTokens.add(Token.Op("mod"))
          } else {
            rawTokens.add(Token.Ident(ident))
          }
        }
        ch == '(' -> {
          rawTokens.add(Token.LParen)
          i++
        }
        ch == ')' -> {
          rawTokens.add(Token.RParen)
          i++
        }
        ch == '!' -> {
          rawTokens.add(Token.Factorial)
          i++
        }
        ch == '%' -> {
          rawTokens.add(Token.Percent)
          i++
        }
        ch in listOf('+', '-', '*', '/', '^') -> {
          rawTokens.add(Token.Op(ch.toString()))
          i++
        }
        else -> throw IllegalArgumentException("Unexpected character: $ch")
      }
    }

    // Insert implicit multiplication tokens where appropriate
    val tokens = mutableListOf<Token>()
    for (idx in rawTokens.indices) {
      val curr = rawTokens[idx]
      if (tokens.isNotEmpty()) {
        val prev = tokens.last()
        val prevIsValue = prev is Token.Number ||
          prev is Token.RParen ||
          prev is Token.Factorial ||
          prev is Token.Percent ||
          (prev is Token.Ident && isConstant(prev.name))
        val currStartsValue = curr is Token.LParen ||
          curr is Token.Ident ||
          curr is Token.Number
        if (prevIsValue && currStartsValue) {
          tokens.add(Token.Op("*"))
        }
      }
      tokens.add(curr)
    }
    return tokens
  }

  private fun isConstant(name: String): Boolean = name == "pi" || name == "e"

  private class Parser(
    private val tokens: List<Token>,
    private val angleMode: AngleMode,
  ) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size
    private fun peek(): Token? = tokens.getOrNull(pos)
    private fun advance(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val op = (peek() as? Token.Op)?.symbol ?: break
        if (op != "+" && op != "-") break
        advance()
        val rightTerm = parseTermWithOptionalPercent(left)
        left = if (op == "+") left + rightTerm else left - rightTerm
      }
      return left
    }

    // Handle A + B% => A + (A * B / 100), and A - B% => A - (A * B / 100)
    private fun parseTermWithOptionalPercent(base: Double): Double {
      // Look ahead if term is simply a factor ending in %
      val savedPos = pos
      val term = parseTerm()
      // Check if previous consumed token was Token.Percent on a single factor
      if (pos > savedPos && tokens.getOrNull(pos - 1) is Token.Percent) {
        // Check if only one factor was consumed (no * / mod between savedPos and pos)
        val hasMulDiv = (savedPos until pos).any { idx ->
          val t = tokens[idx]
          t is Token.Op && (t.symbol == "*" || t.symbol == "/" || t.symbol == "mod")
        }
        if (!hasMulDiv) {
          return base * term
        }
      }
      return term
    }

    private fun parseTerm(): Double {
      var left = parsePower()
      while (true) {
        val op = (peek() as? Token.Op)?.symbol ?: break
        if (op != "*" && op != "/" && op != "mod") break
        advance()
        val right = parsePower()
        left = when (op) {
          "*" -> left * right
          "/" -> {
            if (right == 0.0) throw ArithmeticException("Cannot divide by zero")
            left / right
          }
          "mod" -> {
            if (right == 0.0) throw ArithmeticException("Cannot divide by zero")
            left % right
          }
          else -> left
        }
      }
      return left
    }

    private fun parsePower(): Double {
      val base = parseUnary()
      val op = (peek() as? Token.Op)?.symbol
      return if (op == "^") {
        advance()
        val exponent = parsePower() // Right-associative
        base.pow(exponent)
      } else {
        base
      }
    }

    private fun parseUnary(): Double {
      val op = (peek() as? Token.Op)?.symbol
      return when (op) {
        "+" -> {
          advance()
          parseUnary()
        }
        "-" -> {
          advance()
          -parseUnary()
        }
        else -> parsePostfix()
      }
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          is Token.Factorial -> {
            advance()
            value = factorial(value)
          }
          is Token.Percent -> {
            advance()
            value /= 100.0
          }
          else -> break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val token = peek() ?: throw IllegalArgumentException("Unexpected end of expression")
      return when (token) {
        is Token.Number -> {
          advance()
          token.value
        }
        is Token.LParen -> {
          advance()
          val inner = parseExpression()
          if (peek() !is Token.RParen) throw IllegalArgumentException("Missing closing parenthesis")
          advance()
          inner
        }
        is Token.Ident -> {
          advance()
          when (token.name) {
            "pi" -> PI
            "e" -> E
            else -> {
              val arg = if (peek() is Token.LParen) {
                advance()
                val inner = parseExpression()
                if (peek() !is Token.RParen) throw IllegalArgumentException("Missing closing parenthesis")
                advance()
                inner
              } else {
                parseUnary()
              }
              applyFunction(token.name, arg)
            }
          }
        }
        else -> throw IllegalArgumentException("Invalid syntax")
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      fun toRad(x: Double) = if (angleMode == AngleMode.DEG) Math.toRadians(x) else x
      fun fromRad(x: Double) = if (angleMode == AngleMode.DEG) Math.toDegrees(x) else x

      return when (name) {
        "sin" -> {
          val rad = toRad(arg)
          val res = sin(rad)
          if (abs(res) < 1e-14) 0.0 else res
        }
        "cos" -> {
          val rad = toRad(arg)
          val res = cos(rad)
          if (abs(res) < 1e-14) 0.0 else res
        }
        "tan" -> {
          val rad = toRad(arg)
          val c = cos(rad)
          if (abs(c) < 1e-14) throw ArithmeticException("Undefined (tan 90°)")
          val res = tan(rad)
          if (abs(res) < 1e-14) 0.0 else res
        }
        "asin" -> {
          if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error for sin⁻¹")
          fromRad(asin(arg))
        }
        "acos" -> {
          if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error for cos⁻¹")
          fromRad(acos(arg))
        }
        "atan" -> fromRad(atan(arg))
        "sinh" -> sinh(arg)
        "cosh" -> cosh(arg)
        "tanh" -> tanh(arg)
        "asinh" -> asinh(arg)
        "acosh" -> {
          if (arg < 1.0) throw ArithmeticException("Domain error for cosh⁻¹")
          acosh(arg)
        }
        "atanh" -> {
          if (arg <= -1.0 || arg >= 1.0) throw ArithmeticException("Domain error for tanh⁻¹")
          atanh(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw ArithmeticException("log undefined for ≤ 0")
          log10(arg)
        }
        "ln" -> {
          if (arg <= 0.0) throw ArithmeticException("ln undefined for ≤ 0")
          ln(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw ArithmeticException("Negative square root")
          sqrt(arg)
        }
        "cbrt" -> cbrt(arg)
        "abs" -> abs(arg)
        "exp" -> exp(arg)
        "tenpow" -> 10.0.pow(arg)
        "inv" -> {
          if (arg == 0.0) throw ArithmeticException("Cannot divide by zero")
          1.0 / arg
        }
        else -> throw IllegalArgumentException("Unknown function: $name")
      }
    }

    private fun factorial(x: Double): Double {
      if (x < 0.0 || floor(x) != x) throw ArithmeticException("Factorial requires non-negative integer")
      if (x > 170.0) throw ArithmeticException("Result too large")
      var result = 1.0
      for (k in 2..x.toInt()) {
        result *= k
      }
      return result
    }
  }
}

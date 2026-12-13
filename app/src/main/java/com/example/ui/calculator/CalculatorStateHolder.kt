package com.example.ui.calculator

import com.example.data.AngleMode
import com.example.data.UserSettings
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.NumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalculatorUiState(
  val expression: String = "",
  val evaluatedExpression: String = "",
  val livePreview: String = "",
  val errorMessage: String? = null,
  val justEvaluated: Boolean = false,
  val evaluationTrigger: Int = 0,
  val isScientific: Boolean = false,
  val isSecondPage: Boolean = false,
  val memoryValue: Double = 0.0,
  val hasMemory: Boolean = false,
  val clearedUpToHistoryId: Long = 0L,
)

class CalculatorStateHolder {
  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  fun setScientificMode(enabled: Boolean) {
    _uiState.update { it.copy(isScientific = enabled) }
  }

  fun toggleSecondPage() {
    _uiState.update { it.copy(isSecondPage = !it.isSecondPage) }
  }

  fun loadExpression(expr: String, settings: UserSettings) {
    _uiState.update {
      val preview = computePreview(expr, settings)
      it.copy(
        expression = expr,
        evaluatedExpression = "",
        livePreview = preview,
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun appendDigitOrDot(token: String, settings: UserSettings) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      // Prevent multiple dots in the current number segment
      if (token == ".") {
        val lastNumberSegment = base.takeLastWhile { it.isDigit() || it == '.' }
        if (lastNumberSegment.contains('.')) return@update state
        val prefix = if (lastNumberSegment.isEmpty()) "0." else "."
        val next = base + prefix
        return@update state.copy(
          expression = next,
          evaluatedExpression = "",
          livePreview = computePreview(next, settings),
          errorMessage = null,
          justEvaluated = false,
        )
      }
      val next = base + token
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun appendOperator(op: String, settings: UserSettings) {
    _uiState.update { state ->
      var base = state.expression
      if (base.isEmpty()) {
        if (op == "−" || op == "-") {
          base = "−"
          return@update state.copy(
            expression = base,
            evaluatedExpression = "",
            livePreview = "",
            errorMessage = null,
            justEvaluated = false,
          )
        }
        return@update state
      }
      val binaryOps = setOf("+", "−", "×", "÷", "^")
      val lastChar = base.last().toString()
      val next = when {
        base.endsWith("mod") && op in binaryOps -> base.dropLast(3) + op
        lastChar in binaryOps && op in binaryOps -> base.dropLast(1) + op
        else -> base + op
      }
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun appendFunctionOrToken(token: String, settings: UserSettings) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val next = base + token
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun appendSmartParenthesis(settings: UserSettings) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val openCount = base.count { it == '(' }
      val closeCount = base.count { it == ')' }
      val last = base.lastOrNull()
      val token = if (openCount > closeCount && last != null && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%' || last == '²' || last == '³')) {
        ")"
      } else {
        "("
      }
      val next = base + token
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun togglePlusMinus(settings: UserSettings) {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) {
        return@update state.copy(expression = "−", evaluatedExpression = "", errorMessage = null, justEvaluated = false)
      }
      val next = if (expr.startsWith("−(") && expr.endsWith(")")) {
        expr.drop(2).dropLast(1)
      } else if (expr.all { it.isDigit() || it == '.' }) {
        "−$expr"
      } else if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
        expr.drop(1)
      } else {
        "−($expr)"
      }
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun backspace(settings: UserSettings) {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) return@update state
      val multiTokens = listOf(
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(",
        "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(",
        "log(", "ln(", "abs(", "exp(", "mod", "√(", "∛(", "1/(", "10^(", "e^("
      )
      val matched = multiTokens.firstOrNull { expr.endsWith(it) }
      val next = if (matched != null) expr.dropLast(matched.length) else expr.dropLast(1)
      state.copy(
        expression = next,
        evaluatedExpression = "",
        livePreview = computePreview(next, settings),
        errorMessage = null,
        justEvaluated = false,
      )
    }
  }

  fun clearAll(latestHistoryId: Long = 0L) {
    _uiState.update {
      it.copy(
        expression = "",
        evaluatedExpression = "",
        livePreview = "",
        errorMessage = null,
        justEvaluated = false,
        clearedUpToHistoryId = maxOf(it.clearedUpToHistoryId, latestHistoryId),
      )
    }
  }

  fun evaluateAndCommit(
    settings: UserSettings,
    onCommitHistory: (expression: String, result: String, category: String) -> Unit,
  ) {
    val state = _uiState.value
    if (state.expression.isBlank()) return
    when (
      val res = ExpressionEvaluator.evaluate(
        rawExpression = state.expression,
        angleMode = settings.angleMode,
        decimalPrecision = settings.decimalPrecision,
        useGrouping = settings.useGroupingSeparator,
      )
    ) {
      is EvalResult.Success -> {
        val plainResult = NumberFormatter.formatPlain(res.value, settings.decimalPrecision)
        if (state.expression != plainResult) {
          val cat = if (state.isScientific) "Scientific" else "Calculator"
          onCommitHistory(state.expression, res.formatted, cat)
        }
        _uiState.update {
          it.copy(
            evaluatedExpression = if (state.justEvaluated && state.evaluatedExpression.isNotEmpty()) state.evaluatedExpression else state.expression,
            expression = plainResult,
            livePreview = res.formatted,
            errorMessage = null,
            justEvaluated = true,
            evaluationTrigger = state.evaluationTrigger + 1,
          )
        }
      }
      is EvalResult.Error -> {
        _uiState.update {
          it.copy(errorMessage = res.message, livePreview = "")
        }
      }
      EvalResult.Empty -> Unit
    }
  }

  fun memoryAdd(settings: UserSettings) {
    val value = currentEvaluatedValue(settings) ?: return
    _uiState.update { it.copy(memoryValue = it.memoryValue + value, hasMemory = true) }
  }

  fun memorySubtract(settings: UserSettings) {
    val value = currentEvaluatedValue(settings) ?: return
    _uiState.update { it.copy(memoryValue = it.memoryValue - value, hasMemory = true) }
  }

  fun memoryRecall(settings: UserSettings) {
    val state = _uiState.value
    if (!state.hasMemory) return
    val formatted = NumberFormatter.formatPlain(state.memoryValue, settings.decimalPrecision)
    appendFunctionOrToken(formatted, settings)
  }

  fun memoryClear() {
    _uiState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
  }

  fun refreshPreview(settings: UserSettings) {
    _uiState.update { state ->
      state.copy(livePreview = computePreview(state.expression, settings))
    }
  }

  private fun currentEvaluatedValue(settings: UserSettings): Double? {
    val expr = _uiState.value.expression
    if (expr.isBlank()) return null
    return when (
      val res = ExpressionEvaluator.evaluate(
        expr,
        settings.angleMode,
        settings.decimalPrecision,
        settings.useGroupingSeparator,
      )
    ) {
      is EvalResult.Success -> res.value
      else -> null
    }
  }

  private fun computePreview(expr: String, settings: UserSettings): String {
    return when (
      val res = ExpressionEvaluator.evaluatePreview(
        expr,
        settings.angleMode,
        settings.decimalPrecision,
        settings.useGroupingSeparator,
      )
    ) {
      is EvalResult.Success -> res.formatted
      else -> ""
    }
  }
}

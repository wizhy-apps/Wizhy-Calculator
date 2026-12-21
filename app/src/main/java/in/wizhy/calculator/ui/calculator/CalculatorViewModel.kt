package `in`.wizhy.calculator.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.repository.HistoryRepository
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.domain.math.EvalResult
import `in`.wizhy.calculator.domain.math.MathEngine
import `in`.wizhy.calculator.domain.math.NumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

class CalculatorViewModel(
  private val historyRepository: HistoryRepository? = null,
  private val preferencesRepository: PreferencesRepository? = null,
) : ViewModel() {
  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val binaryOps = setOf('+', '−', '×', '÷', '^')
  private val funcPrefixes =
    listOf(
      "asin(", "acos(", "atan(", "sqrt(", "root(", "sin(", "cos(", "tan(", "log(", "abs(", "ln(",
      "10^(", "e^(",
    )
  private var initializedFromPrefs = false

  init {
    preferencesRepository?.let { repo ->
      viewModelScope.launch {
        repo.preferences.collect { prefs ->
          _uiState.update { current ->
            val angle = if (!initializedFromPrefs) prefs.defaultAngleMode else current.angleMode
            initializedFromPrefs = true
            val updated =
              current.copy(
                memoryValue = prefs.memoryValue,
                precision = prefs.precision,
                thousandsSeparators = prefs.thousandsSeparators,
                hapticEnabled = prefs.hapticEnabled,
                keyGlowEnabled = prefs.keyGlowEnabled,
                angleMode = angle,
              )
            if (updated.expression.isNotBlank() && updated.errorMessage == null) {
              when (
                val res =
                  MathEngine.evaluate(
                    updated.expression,
                    angleMode = updated.angleMode,
                    precision = updated.precision,
                    useGrouping = updated.thousandsSeparators,
                  )
              ) {
                is EvalResult.Success ->
                  updated.copy(
                    resultDisplay = res.formatted,
                    previewResult = if (updated.isJustEvaluated) "" else res.formatted,
                  )
                is EvalResult.Error -> updated
              }
            } else {
              updated
            }
          }
        }
      }
    }
  }

  fun onToggleScientificMode() {
    _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
  }

  fun onToggleInverse() {
    _uiState.update { it.copy(isInverseSci = !it.isInverseSci) }
  }

  fun onSetAngleMode(mode: AngleMode) {
    _uiState.update { state ->
      if (state.angleMode == mode) return@update state
      if (state.expression.isBlank()) {
        state.copy(angleMode = mode)
      } else {
        updateWithPreview(state, state.expression, state.isJustEvaluated, mode)
      }
    }
  }

  fun onToggleAngleMode() {
    _uiState.update { state ->
      val nextMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
      if (state.expression.isBlank()) {
        state.copy(angleMode = nextMode)
      } else {
        updateWithPreview(state, state.expression, state.isJustEvaluated, nextMode)
      }
    }
  }

  fun onDigit(digit: String) {
    if (digit.length != 1 || !digit[0].isDigit()) return
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        if (baseExpr == "0") {
          digit
        } else if (baseExpr.endsWith("0") && isStandaloneZeroAtEnd(baseExpr)) {
          baseExpr.dropLast(1) + digit
        } else {
          baseExpr + digit
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onDoubleZero() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        when {
          baseExpr.isEmpty() -> "0"
          baseExpr == "0" -> "0"
          baseExpr.endsWith("0") && isStandaloneZeroAtEnd(baseExpr) -> baseExpr
          baseExpr.last() in binaryOps || baseExpr.last() == '(' || baseExpr.last() == ',' ->
            baseExpr + "0"
          else -> baseExpr + "00"
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val currentNumber = extractTrailingNumberToken(baseExpr)
      if (currentNumber.contains('.')) {
        return@update state
      }
      val nextExpr =
        when {
          baseExpr.isEmpty() -> "0."
          baseExpr.last() in binaryOps || baseExpr.last() == '(' || baseExpr.last() == ',' ->
            baseExpr + "0."
          baseExpr.last() == ')' || baseExpr.last() == '%' || baseExpr.last() == '!' ||
            baseExpr.last() == 'π' || baseExpr.last() == 'e' -> baseExpr + "×0."
          else -> baseExpr + "."
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onOperator(op: String) {
    if (op.length != 1 || op[0] !in binaryOps) return
    val opChar = op[0]
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }

      if (baseExpr.isEmpty()) {
        return@update if (opChar == '−') {
          updateWithPreview(state, "−", isJustEvaluated = false)
        } else {
          state
        }
      }

      val last = baseExpr.last()
      val nextExpr =
        when {
          last == '(' || last == ',' -> if (opChar == '−') baseExpr + "−" else baseExpr
          last in binaryOps -> {
            if (baseExpr.length == 1 || baseExpr[baseExpr.length - 2] == '(' ||
              baseExpr[baseExpr.length - 2] == ',' || baseExpr[baseExpr.length - 2] == '^'
            ) {
              baseExpr
            } else if (opChar == '−' && last == '^') {
              baseExpr + "−"
            } else {
              baseExpr.dropLast(1) + opChar
            }
          }
          last == '.' -> baseExpr.dropLast(1) + opChar
          else -> baseExpr + opChar
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onFunction(name: String) {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        if (baseExpr.isNotEmpty() && baseExpr.last() == '.') {
          baseExpr.dropLast(1) + "$name("
        } else {
          baseExpr + "$name("
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onTenPowerX() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        if (baseExpr.isNotEmpty() && baseExpr.last() == '.') {
          baseExpr.dropLast(1) + "10^("
        } else {
          baseExpr + "10^("
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onEPowerX() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        if (baseExpr.isNotEmpty() && baseExpr.last() == '.') {
          baseExpr.dropLast(1) + "e^("
        } else {
          baseExpr + "e^("
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onConstant(symbol: String) {
    if (symbol != "π" && symbol != "e") return
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val nextExpr =
        if (baseExpr.isNotEmpty() && baseExpr.last() == '.') {
          baseExpr.dropLast(1) + symbol
        } else {
          baseExpr + symbol
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onPowerSquare() {
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }
      val last = baseExpr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
        updateWithPreview(state, baseExpr + "^2", isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onPowerY() {
    onOperator("^")
  }

  fun onReciprocal() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      updateWithPreview(state, baseExpr + "1÷(", isJustEvaluated = false)
    }
  }

  fun onFactorial() {
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }
      val last = baseExpr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')') {
        updateWithPreview(state, baseExpr + "!", isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onSciNotation() {
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }
      val last = baseExpr.lastOrNull() ?: return@update state
      if (last.isDigit()) {
        updateWithPreview(state, baseExpr + "E", isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onComma() {
    _uiState.update { state ->
      val expr = state.expression
      val last = expr.lastOrNull() ?: return@update state
      if (expr.count { it == '(' } > expr.count { it == ')' } &&
        (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!')
      ) {
        updateWithPreview(state, expr + ",", isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onParenthesis(paren: String) {
    if (paren != "(" && paren != ")") return
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      if (paren == "(") {
        val nextExpr =
          if (baseExpr.isNotEmpty() && baseExpr.last() == '.') {
            baseExpr.dropLast(1) + "("
          } else {
            baseExpr + "("
          }
        updateWithPreview(state, nextExpr, isJustEvaluated = false)
      } else {
        val openCount = baseExpr.count { it == '(' }
        val closeCount = baseExpr.count { it == ')' }
        val last = baseExpr.lastOrNull()
        if (openCount > closeCount && last != null && last != '(' && last != ',' && last !in binaryOps) {
          updateWithPreview(state, baseExpr + ")", isJustEvaluated = false)
        } else {
          state
        }
      }
    }
  }

  /**
   * Smart single-key bracket toggle: inserts ")" when there is an unclosed "("
   * after a value token, otherwise inserts "(".
   */
  fun onSmartParenthesis() {
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val openCount = baseExpr.count { it == '(' }
      val closeCount = baseExpr.count { it == ')' }
      val last = baseExpr.lastOrNull()
      val canClose =
        openCount > closeCount &&
          last != null &&
          (last.isDigit() || last == ')' || last == '%' || last == '!' || last == 'π' || last == 'e')
      val nextExpr =
        when {
          canClose -> baseExpr + ")"
          baseExpr.isNotEmpty() && baseExpr.last() == '.' -> baseExpr.dropLast(1) + "("
          else -> baseExpr + "("
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }
      val last = baseExpr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')') {
        updateWithPreview(state, baseExpr + "%", isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      val baseExpr =
        if (state.isJustEvaluated && state.errorMessage == null) {
          state.lastExactResult ?: state.resultDisplay.replace(",", "")
        } else {
          state.expression
        }
      if (baseExpr.isEmpty()) {
        return@update updateWithPreview(state, "−", isJustEvaluated = false)
      }
      if (baseExpr == "−") {
        return@update updateWithPreview(state, "", isJustEvaluated = false)
      }

      val wrappedRegex = Regex("""\(−(\d+(?:\.\d+)?)\)$""")
      val wrappedMatch = wrappedRegex.find(baseExpr)
      if (wrappedMatch != null) {
        val num = wrappedMatch.groupValues[1]
        val nextExpr = baseExpr.removeRange(wrappedMatch.range) + num
        return@update updateWithPreview(state, nextExpr, isJustEvaluated = false)
      }

      if (baseExpr.startsWith("−") && baseExpr.drop(1).all { it.isDigit() || it == '.' }) {
        return@update updateWithPreview(state, baseExpr.drop(1), isJustEvaluated = false)
      }

      val trailingNum = extractTrailingNumberToken(baseExpr)
      if (trailingNum.isNotEmpty()) {
        val prefix = baseExpr.dropLast(trailingNum.length)
        val nextExpr =
          if (prefix.isEmpty()) "−$trailingNum" else "$prefix(−$trailingNum)"
        return@update updateWithPreview(state, nextExpr, isJustEvaluated = false)
      }

      state
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      if (state.expression.isEmpty()) {
        return@update state.copy(
          resultDisplay = "0",
          previewResult = "",
          errorMessage = null,
          isJustEvaluated = false,
        )
      }
      val matchedFunc = funcPrefixes.firstOrNull { state.expression.endsWith(it) }
      val nextExpr =
        if (matchedFunc != null) {
          state.expression.dropLast(matchedFunc.length)
        } else {
          state.expression.dropLast(1)
        }
      updateWithPreview(state, nextExpr, isJustEvaluated = false)
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "",
        resultDisplay = "0",
        previewResult = "",
        errorMessage = null,
        isJustEvaluated = false,
      )
    }
  }

  fun onEquals() {
    val current = _uiState.value
    val expr = current.expression
    if (expr.isBlank()) return
    when (
      val res =
        MathEngine.evaluate(
          expr,
          angleMode = current.angleMode,
          precision = current.precision,
          useGrouping = current.thousandsSeparators,
        )
    ) {
      is EvalResult.Success -> {
        val exactPlain = res.value.stripTrailingZeros().toPlainString()
        _uiState.update {
          it.copy(
            resultDisplay = res.formatted,
            previewResult = "",
            errorMessage = null,
            isJustEvaluated = true,
            lastExactResult = exactPlain,
          )
        }
        val calcType =
          if (current.isScientificExpanded || expr.any { it.isLetter() || it == 'π' || it == '√' || it == '^' || it == '!' }) {
            CalculationType.SCIENTIFIC
          } else {
            CalculationType.BASIC
          }
        historyRepository?.let { repo ->
          viewModelScope.launch {
            repo.record(
              type = calcType,
              expression = expr,
              result = res.formatted,
              metadata = current.angleMode.label,
            )
          }
        }
      }
      is EvalResult.Error -> {
        _uiState.update {
          it.copy(
            errorMessage = res.message,
            isJustEvaluated = false,
          )
        }
      }
    }
  }

  // Memory Operations (MC, MR, M+, M−, MS)
  fun onMemoryClear() {
    persistMemory(null)
  }

  fun onMemoryRecall() {
    val mem = _uiState.value.memoryValue ?: return
    _uiState.update { state ->
      val baseExpr = if (state.isJustEvaluated) "" else state.expression
      val formattedMem = if (mem.startsWith("-")) "(−${mem.drop(1)})" else mem
      updateWithPreview(state, baseExpr + formattedMem, isJustEvaluated = false)
    }
  }

  fun onMemoryStore() {
    val currentVal = resolveCurrentNumericValue() ?: return
    val formatted = NumberFormatter.format(currentVal)
    persistMemory(formatted)
  }

  fun onMemoryAdd() {
    val currentVal = resolveCurrentNumericValue() ?: return
    val existing = _uiState.value.memoryValue?.toBigDecimalOrNull() ?: BigDecimal.ZERO
    persistMemory(NumberFormatter.format(existing.add(currentVal)))
  }

  fun onMemorySubtract() {
    val currentVal = resolveCurrentNumericValue() ?: return
    val existing = _uiState.value.memoryValue?.toBigDecimalOrNull() ?: BigDecimal.ZERO
    persistMemory(NumberFormatter.format(existing.subtract(currentVal)))
  }

  fun reuseExpression(expression: String) {
    _uiState.update { state ->
      updateWithPreview(state, expression, isJustEvaluated = false)
    }
  }

  fun getCopyableResult(): String {
    val state = _uiState.value
    return when {
      state.errorMessage != null -> state.resultDisplay
      state.isJustEvaluated -> state.resultDisplay
      state.previewResult.isNotBlank() -> state.previewResult
      state.expression.isNotBlank() -> state.expression
      else -> state.resultDisplay
    }
  }

  private fun resolveCurrentNumericValue(): BigDecimal? {
    val state = _uiState.value
    if (state.expression.isNotBlank()) {
      val res = MathEngine.evaluate(state.expression, angleMode = state.angleMode)
      if (res is EvalResult.Success) return res.value
    }
    return state.resultDisplay.replace(",", "").toBigDecimalOrNull()
  }

  private fun persistMemory(value: String?) {
    _uiState.update { it.copy(memoryValue = value) }
    preferencesRepository?.let { repo ->
      viewModelScope.launch { repo.setMemoryValue(value) }
    }
  }

  private fun updateWithPreview(
    state: CalculatorUiState,
    expr: String,
    isJustEvaluated: Boolean,
    angleMode: AngleMode = state.angleMode,
  ): CalculatorUiState {
    if (expr.isBlank()) {
      return state.copy(
        expression = "",
        resultDisplay = "0",
        previewResult = "",
        errorMessage = null,
        isJustEvaluated = false,
        angleMode = angleMode,
      )
    }
    val preview =
      when (
        val res =
          MathEngine.evaluate(
            expr,
            angleMode = angleMode,
            precision = state.precision,
            useGrouping = state.thousandsSeparators,
          )
      ) {
        is EvalResult.Success -> res.formatted
        is EvalResult.Error -> ""
      }
    return state.copy(
      expression = expr,
      resultDisplay = if (preview.isNotEmpty()) preview else state.resultDisplay,
      previewResult = preview,
      errorMessage = null,
      isJustEvaluated = isJustEvaluated,
      angleMode = angleMode,
    )
  }

  private fun extractTrailingNumberToken(expr: String): String {
    var i = expr.length - 1
    while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
      i--
    }
    return expr.substring(i + 1)
  }

  private fun isStandaloneZeroAtEnd(expr: String): Boolean {
    if (!expr.endsWith("0")) return false
    if (expr.length == 1) return true
    val prev = expr[expr.length - 2]
    return prev in binaryOps || prev == '(' || prev == ','
  }

  companion object {
    fun provideFactory(
      historyRepository: HistoryRepository,
      preferencesRepository: PreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return CalculatorViewModel(historyRepository, preferencesRepository) as T
        }
      }
  }
}

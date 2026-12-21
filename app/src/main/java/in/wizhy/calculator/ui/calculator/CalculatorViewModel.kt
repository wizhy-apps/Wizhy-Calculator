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

  /**
   * Moves the editable orange cursor anywhere inside the expression.
   * Tapping inside the expression after '=' automatically returns to edit mode.
   */
  fun onCursorPositionChange(position: Int) {
    _uiState.update { state ->
      val clamped = position.coerceIn(0, state.expression.length)
      state.copy(
        cursorPosition = clamped,
        isJustEvaluated = false,
      )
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
        updateWithPreview(state, state.expression, state.cursorPosition, state.isJustEvaluated, mode)
      }
    }
  }

  fun onToggleAngleMode() {
    _uiState.update { state ->
      val nextMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
      if (state.expression.isBlank()) {
        state.copy(angleMode = nextMode)
      } else {
        updateWithPreview(state, state.expression, state.cursorPosition, state.isJustEvaluated, nextMode)
      }
    }
  }

  fun onDigit(digit: String) {
    if (digit.length != 1 || !digit[0].isDigit()) return
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      val (newLeft, inserted) =
        if (left == "0") {
          "" to digit
        } else if (left.endsWith("0") && isStandaloneZeroAtEnd(left)) {
          left.dropLast(1) to digit
        } else {
          left to digit
        }
      val nextExpr = newLeft + inserted + right
      updateWithPreview(state, nextExpr, newLeft.length + inserted.length, isJustEvaluated = false)
    }
  }

  fun onDoubleZero() {
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      val insertion =
        when {
          left.isEmpty() && right.isEmpty() -> "0"
          left == "0" -> ""
          left.endsWith("0") && isStandaloneZeroAtEnd(left) -> ""
          left.isNotEmpty() && (left.last() in binaryOps || left.last() == '(' || left.last() == ',') -> "0"
          else -> "00"
        }
      if (insertion.isEmpty()) return@update state
      val nextExpr = left + insertion + right
      updateWithPreview(state, nextExpr, left.length + insertion.length, isJustEvaluated = false)
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      val tokenAroundCursor = extractNumberTokenAroundCursor(left, right)
      if (tokenAroundCursor.contains('.')) {
        return@update state
      }
      val insertion =
        when {
          left.isEmpty() -> "0."
          left.last() in binaryOps || left.last() == '(' || left.last() == ',' -> "0."
          left.last() == ')' || left.last() == '%' || left.last() == '!' ||
            left.last() == 'π' || left.last() == 'e' -> "×0."
          else -> "."
        }
      val nextExpr = left + insertion + right
      updateWithPreview(state, nextExpr, left.length + insertion.length, isJustEvaluated = false)
    }
  }

  fun onOperator(op: String) {
    if (op.length != 1 || op[0] !in binaryOps) return
    val opChar = op[0]
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }

      if (left.isEmpty()) {
        return@update if (opChar == '−') {
          val nextExpr = "−$right"
          updateWithPreview(state, nextExpr, 1, isJustEvaluated = false)
        } else {
          state
        }
      }

      val last = left.last()
      val newLeft =
        when {
          last == '(' || last == ',' -> if (opChar == '−') "$left−" else left
          last in binaryOps -> {
            if (left.length == 1 || left[left.length - 2] == '(' ||
              left[left.length - 2] == ',' || left[left.length - 2] == '^'
            ) {
              left
            } else if (opChar == '−' && last == '^') {
              "$left−"
            } else {
              left.dropLast(1) + opChar
            }
          }
          last == '.' -> left.dropLast(1) + opChar
          else -> left + opChar
        }
      val nextExpr = newLeft + right
      updateWithPreview(state, nextExpr, newLeft.length, isJustEvaluated = false)
    }
  }

  fun onFunction(name: String) {
    insertTokenAtCursor("$name(")
  }

  fun onTenPowerX() {
    insertTokenAtCursor("10^(")
  }

  fun onEPowerX() {
    insertTokenAtCursor("e^(")
  }

  fun onConstant(symbol: String) {
    if (symbol != "π" && symbol != "e") return
    insertTokenAtCursor(symbol)
  }

  fun onPowerSquare() {
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }
      val last = left.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
        val nextExpr = "$left^2$right"
        updateWithPreview(state, nextExpr, left.length + 2, isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onPowerY() {
    onOperator("^")
  }

  fun onReciprocal() {
    insertTokenAtCursor("1÷(")
  }

  fun onFactorial() {
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }
      val last = left.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')') {
        val nextExpr = "$left!$right"
        updateWithPreview(state, nextExpr, left.length + 1, isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onSciNotation() {
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }
      val last = left.lastOrNull() ?: return@update state
      if (last.isDigit()) {
        val nextExpr = "${left}E$right"
        updateWithPreview(state, nextExpr, left.length + 1, isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onComma() {
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = false)
      val last = left.lastOrNull() ?: return@update state
      if (left.count { it == '(' } > left.count { it == ')' } &&
        (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!')
      ) {
        val nextExpr = "$left,$right"
        updateWithPreview(state, nextExpr, left.length + 1, isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onParenthesis(paren: String) {
    if (paren != "(" && paren != ")") return
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      if (paren == "(") {
        val newLeft = if (left.isNotEmpty() && left.last() == '.') left.dropLast(1) + "(" else "$left("
        updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
      } else {
        val openCount = left.count { it == '(' }
        val closeCount = left.count { it == ')' }
        val last = left.lastOrNull()
        if (openCount > closeCount && last != null && last != '(' && last != ',' && last !in binaryOps) {
          val newLeft = "$left)"
          updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
        } else {
          state
        }
      }
    }
  }

  /**
   * Smart single-key bracket toggle: inserts ")" when there is an unclosed "("
   * before the cursor after a value token, otherwise inserts "(".
   */
  fun onSmartParenthesis() {
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      val openCount = left.count { it == '(' }
      val closeCount = left.count { it == ')' }
      val last = left.lastOrNull()
      val canClose =
        openCount > closeCount &&
          last != null &&
          (last.isDigit() || last == ')' || last == '%' || last == '!' || last == 'π' || last == 'e')
      val newLeft =
        when {
          canClose -> "$left)"
          left.isNotEmpty() && left.last() == '.' -> left.dropLast(1) + "("
          else -> "$left("
        }
      updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }
      val last = left.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')') {
        val nextExpr = "$left%$right"
        updateWithPreview(state, nextExpr, left.length + 1, isJustEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      val (left, right) =
        if (state.isJustEvaluated && state.errorMessage == null) {
          (state.lastExactResult ?: state.resultDisplay.replace(",", "")) to ""
        } else {
          splitAtCursor(state, freshIfEvaluated = false)
        }

      if (left.isEmpty()) {
        return@update updateWithPreview(state, "−$right", 1, isJustEvaluated = false)
      }
      if (left == "−") {
        return@update updateWithPreview(state, right, 0, isJustEvaluated = false)
      }

      val wrappedRegex = Regex("""\(−(\d+(?:\.\d+)?)\)$""")
      val wrappedMatch = wrappedRegex.find(left)
      if (wrappedMatch != null) {
        val num = wrappedMatch.groupValues[1]
        val newLeft = left.removeRange(wrappedMatch.range) + num
        return@update updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
      }

      val positiveParenRegex = Regex("""\((\d+(?:\.\d+)?)\)$""")
      val positiveParenMatch = positiveParenRegex.find(left)
      if (positiveParenMatch != null) {
        val num = positiveParenMatch.groupValues[1]
        val newLeft = left.removeRange(positiveParenMatch.range) + "(−$num)"
        return@update updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
      }

      if (left.startsWith("−") && left.drop(1).all { it.isDigit() || it == '.' }) {
        val newLeft = left.drop(1)
        return@update updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
      }

      val trailingNum = extractTrailingNumberToken(left)
      if (trailingNum.isNotEmpty()) {
        val prefix = left.dropLast(trailingNum.length)
        val newLeft =
          if (prefix.isEmpty()) "−$trailingNum" else "$prefix(−$trailingNum)"
        return@update updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
      }

      state
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      if (state.expression.isEmpty()) {
        return@update state.copy(
          cursorPosition = 0,
          resultDisplay = "0",
          previewResult = "",
          errorMessage = null,
          isJustEvaluated = false,
        )
      }
      val cursor = state.cursorPosition.coerceIn(0, state.expression.length)
      if (cursor == 0) {
        return@update state.copy(isJustEvaluated = false)
      }
      val left = state.expression.substring(0, cursor)
      val right = state.expression.substring(cursor)
      val matchedFunc = funcPrefixes.firstOrNull { left.endsWith(it) }
      val newLeft =
        if (matchedFunc != null) left.dropLast(matchedFunc.length)
        else left.dropLast(1)
      updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "",
        cursorPosition = 0,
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
            cursorPosition = expr.length,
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
    val formattedMem = if (mem.startsWith("-")) "(−${mem.drop(1)})" else mem
    insertTokenAtCursor(formattedMem)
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
      updateWithPreview(state, expression, expression.length, isJustEvaluated = false)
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

  private fun insertTokenAtCursor(token: String) {
    _uiState.update { state ->
      val (left, right) = splitAtCursor(state, freshIfEvaluated = true)
      val newLeft =
        if (left.isNotEmpty() && left.last() == '.') left.dropLast(1) + token
        else left + token
      updateWithPreview(state, newLeft + right, newLeft.length, isJustEvaluated = false)
    }
  }

  private fun splitAtCursor(
    state: CalculatorUiState,
    freshIfEvaluated: Boolean,
  ): Pair<String, String> {
    if (state.isJustEvaluated && freshIfEvaluated) return "" to ""
    val expr = state.expression
    val cursor = state.cursorPosition.coerceIn(0, expr.length)
    return expr.substring(0, cursor) to expr.substring(cursor)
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
    cursorPosition: Int,
    isJustEvaluated: Boolean,
    angleMode: AngleMode = state.angleMode,
  ): CalculatorUiState {
    if (expr.isBlank()) {
      return state.copy(
        expression = "",
        cursorPosition = 0,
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
      cursorPosition = cursorPosition.coerceIn(0, expr.length),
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

  private fun extractNumberTokenAroundCursor(left: String, right: String): String {
    var l = left.length - 1
    while (l >= 0 && (left[l].isDigit() || left[l] == '.')) l--
    var r = 0
    while (r < right.length && (right[r].isDigit() || right[r] == '.')) r++
    return left.substring(l + 1) + right.substring(0, r)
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

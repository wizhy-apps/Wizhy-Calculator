package `in`.wizhy.calculator.ui.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.repository.HistoryRepository
import `in`.wizhy.calculator.domain.converter.ConversionResult
import `in`.wizhy.calculator.domain.converter.CurrencyEngine
import `in`.wizhy.calculator.domain.converter.CurrencyItem
import `in`.wizhy.calculator.domain.converter.NumberBase
import `in`.wizhy.calculator.domain.converter.NumberSystemEngine
import `in`.wizhy.calculator.domain.converter.NumberSystemResult
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.domain.converter.UnitConverterEngine
import `in`.wizhy.calculator.domain.converter.UnitDef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConverterViewModel(
  private val historyRepository: HistoryRepository? = null,
  private val preferencesRepository: PreferencesRepository? = null,
) : ViewModel() {
  private val _uiState = MutableStateFlow(recalculate(ConverterUiState()))
  val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

  init {
    preferencesRepository?.let { repo ->
      viewModelScope.launch {
        repo.preferences.collect { prefs ->
          _uiState.update { state ->
            recalculate(
              state.copy(
                thousandsSeparators = prefs.thousandsSeparators,
                keyGlowEnabled = prefs.keyGlowEnabled,
                hapticEnabled = prefs.hapticEnabled,
              ),
            )
          }
        }
      }
    }
  }

  fun openCurrency() {
    _uiState.update {
      recalculate(it.copy(mode = ConverterMode.CURRENCY, inputText = "100", isSourceActive = true))
    }
  }

  fun openNumberSystem() {
    _uiState.update {
      recalculate(
        it.copy(
          mode = ConverterMode.NUMBER_SYSTEM,
          baseFrom = NumberBase.BIN,
          baseTo = NumberBase.DEC,
          inputText = "1",
          isSourceActive = true,
        ),
      )
    }
  }

  fun selectCategory(category: UnitCategory) {
    val units = UnitConverterEngine.unitsFor(category)
    val defaultSource =
      when (category) {
        UnitCategory.LENGTH -> units.firstOrNull { it.id == "m" }
        UnitCategory.WEIGHT -> units.firstOrNull { it.id == "kg" }
        UnitCategory.TEMPERATURE -> units.firstOrNull { it.id == "c" }
        UnitCategory.AREA -> units.firstOrNull { it.id == "sqm" }
        UnitCategory.VOLUME -> units.firstOrNull { it.id == "m3" }
        UnitCategory.SPEED -> units.firstOrNull { it.id == "mps" }
        UnitCategory.PRESSURE -> units.firstOrNull { it.id == "hpa" }
        UnitCategory.POWER -> units.firstOrNull { it.id == "w" }
        else -> units.firstOrNull()
      } ?: units.first()
    val defaultTarget =
      when (category) {
        UnitCategory.LENGTH -> units.firstOrNull { it.id == "mi" }
        UnitCategory.WEIGHT -> units.firstOrNull { it.id == "oz" }
        UnitCategory.TEMPERATURE -> units.firstOrNull { it.id == "f" }
        UnitCategory.AREA -> units.firstOrNull { it.id == "ha" }
        UnitCategory.VOLUME -> units.firstOrNull { it.id == "hl" }
        UnitCategory.SPEED -> units.firstOrNull { it.id == "kmh" }
        UnitCategory.PRESSURE -> units.firstOrNull { it.id == "atm" }
        UnitCategory.POWER -> units.firstOrNull { it.id == "kw" }
        else -> units.getOrElse(1) { units.first() }
      } ?: units.first()

    _uiState.update {
      recalculate(
        it.copy(
          mode = ConverterMode.UNITS,
          category = category,
          availableUnits = units,
          sourceUnit = defaultSource,
          targetUnit = defaultTarget,
          inputText = "1",
          isSourceActive = true,
        ),
      )
    }
  }

  fun setActiveSide(sourceActive: Boolean) {
    _uiState.update { state ->
      if (state.isSourceActive == sourceActive) state
      else {
        val nextInput =
          if (state.errorMessage == null && state.resultText != "—") {
            state.resultText.replace(",", "")
          } else {
            state.inputText
          }
        recalculate(state.copy(isSourceActive = sourceActive, inputText = nextInput))
      }
    }
  }

  fun appendKeypadToken(token: String) {
    _uiState.update { state ->
      val current = state.inputText
      if (state.mode == ConverterMode.NUMBER_SYSTEM) {
        val activeBase = if (state.isSourceActive) state.baseFrom else state.baseTo
        if (token == "." || token.any { !NumberSystemEngine.isCharAllowed(it, activeBase) }) {
          return@update state
        }
      }
      val next =
        when (token) {
          "." -> {
            if (current.contains('.')) current
            else if (current.isEmpty() || current == "-") "${current}0."
            else "$current."
          }
          "00" -> {
            if (current == "0" || current.isEmpty()) "0"
            else current + "00"
          }
          else -> {
            if (current == "0") token
            else if (current == "-0") "-$token"
            else current + token
          }
        }
      recalculate(state.copy(inputText = next))
    }
  }

  fun backspace() {
    _uiState.update { state ->
      val next = if (state.inputText.length <= 1) "" else state.inputText.dropLast(1)
      recalculate(state.copy(inputText = next))
    }
  }

  fun toggleSign() {
    _uiState.update { state ->
      val cur = state.inputText
      val next =
        when {
          cur.isEmpty() -> "-"
          cur.startsWith("-") -> cur.drop(1)
          else -> "-$cur"
        }
      recalculate(state.copy(inputText = next))
    }
  }

  fun updateInput(text: String) {
    _uiState.update { recalculate(it.copy(inputText = text)) }
  }

  fun clearInput() {
    _uiState.update { recalculate(it.copy(inputText = "")) }
  }

  fun selectSourceUnit(unit: UnitDef) {
    _uiState.update { recalculate(it.copy(sourceUnit = unit)) }
  }

  fun selectTargetUnit(unit: UnitDef) {
    _uiState.update { recalculate(it.copy(targetUnit = unit)) }
  }

  fun selectSourceCurrency(item: CurrencyItem) {
    _uiState.update { recalculate(it.copy(currencyFrom = item)) }
  }

  fun selectTargetCurrency(item: CurrencyItem) {
    _uiState.update { recalculate(it.copy(currencyTo = item)) }
  }

  fun selectSourceBase(base: NumberBase) {
    _uiState.update { state ->
      val sanitized =
        if (state.isSourceActive) {
          state.inputText.filter { NumberSystemEngine.isCharAllowed(it, base) }.ifEmpty { "0" }
        } else {
          state.inputText
        }
      recalculate(state.copy(baseFrom = base, inputText = sanitized))
    }
  }

  fun selectTargetBase(base: NumberBase) {
    _uiState.update { state ->
      val sanitized =
        if (!state.isSourceActive) {
          state.inputText.filter { NumberSystemEngine.isCharAllowed(it, base) }.ifEmpty { "0" }
        } else {
          state.inputText
        }
      recalculate(state.copy(baseTo = base, inputText = sanitized))
    }
  }

  fun swapUnits() {
    _uiState.update { state ->
      when (state.mode) {
        ConverterMode.UNITS ->
          recalculate(state.copy(sourceUnit = state.targetUnit, targetUnit = state.sourceUnit))
        ConverterMode.CURRENCY ->
          recalculate(state.copy(currencyFrom = state.currencyTo, currencyTo = state.currencyFrom))
        ConverterMode.NUMBER_SYSTEM ->
          recalculate(state.copy(baseFrom = state.baseTo, baseTo = state.baseFrom))
      }
    }
  }

  fun setPrecision(precision: Int?) {
    _uiState.update { recalculate(it.copy(precision = precision)) }
  }

  fun saveToHistory(): Boolean {
    val state = _uiState.value
    if (state.errorMessage != null || state.summaryText.isBlank()) return false
    historyRepository?.let { repo ->
      viewModelScope.launch {
        repo.record(
          type = CalculationType.CONVERTER,
          expression = state.summaryText.substringBefore(" = ").trim(),
          result = state.resultText,
          metadata = state.mode.name,
        )
      }
      return true
    }
    return false
  }

  private fun recalculate(state: ConverterUiState): ConverterUiState {
    val trimmed = state.inputText.trim()
    if (trimmed.isEmpty() || trimmed == "-") {
      return state.copy(resultText = "0", summaryText = "", errorMessage = null)
    }

    return when (state.mode) {
      ConverterMode.NUMBER_SYSTEM -> {
        val from = if (state.isSourceActive) state.baseFrom else state.baseTo
        val to = if (state.isSourceActive) state.baseTo else state.baseFrom
        when (val res = NumberSystemEngine.convert(trimmed, from, to)) {
          is NumberSystemResult.Success ->
            state.copy(
              resultText = res.formatted,
              summaryText = "$trimmed ${from.shortCode} = ${res.formatted} ${to.shortCode}",
              errorMessage = null,
            )
          is NumberSystemResult.Error ->
            state.copy(resultText = "—", summaryText = "", errorMessage = res.message)
        }
      }

      ConverterMode.CURRENCY -> {
        val value = trimmed.toBigDecimalOrNull()
        if (value == null) {
          return state.copy(resultText = "—", summaryText = "", errorMessage = "Enter a valid number")
        }
        val from = if (state.isSourceActive) state.currencyFrom else state.currencyTo
        val to = if (state.isSourceActive) state.currencyTo else state.currencyFrom
        val formatted =
          CurrencyEngine.convert(
            amount = value,
            from = from,
            to = to,
            precision = state.precision ?: 4,
            useGrouping = state.thousandsSeparators,
          )
        state.copy(
          resultText = formatted,
          summaryText = "$trimmed ${from.code} = $formatted ${to.code}",
          errorMessage = null,
        )
      }

      ConverterMode.UNITS -> {
        val value = trimmed.toBigDecimalOrNull()
        if (value == null) {
          return state.copy(resultText = "—", summaryText = "", errorMessage = "Enter a valid number")
        }
        val from = if (state.isSourceActive) state.sourceUnit else state.targetUnit
        val to = if (state.isSourceActive) state.targetUnit else state.sourceUnit
        when (
          val res =
            UnitConverterEngine.convert(
              value = value,
              from = from,
              to = to,
              precision = state.precision,
              useGrouping = state.thousandsSeparators,
            )
        ) {
          is ConversionResult.Success ->
            state.copy(
              resultText = res.formatted,
              summaryText = res.summary,
              errorMessage = null,
            )
          is ConversionResult.Error ->
            state.copy(resultText = "—", summaryText = "", errorMessage = res.message)
        }
      }
    }
  }

  companion object {
    fun provideFactory(
      historyRepository: HistoryRepository,
      preferencesRepository: PreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ConverterViewModel(historyRepository, preferencesRepository) as T
        }
      }
  }
}

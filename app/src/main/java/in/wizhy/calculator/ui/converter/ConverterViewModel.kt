package `in`.wizhy.calculator.ui.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.repository.HistoryRepository
import `in`.wizhy.calculator.domain.converter.ConversionResult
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
            recalculate(state.copy(thousandsSeparators = prefs.thousandsSeparators))
          }
        }
      }
    }
  }

  fun selectCategory(category: UnitCategory) {
    val units = UnitConverterEngine.unitsFor(category)
    val defaultSource = units.first()
    val defaultTarget = units.getOrElse(1) { units.first() }
    _uiState.update {
      recalculate(
        it.copy(
          category = category,
          availableUnits = units,
          sourceUnit = defaultSource,
          targetUnit = defaultTarget,
        ),
      )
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

  fun swapUnits() {
    _uiState.update {
      recalculate(it.copy(sourceUnit = it.targetUnit, targetUnit = it.sourceUnit))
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
          expression = "${state.inputText.trim()} ${state.sourceUnit.symbol} → ${state.targetUnit.symbol}",
          result = "${state.resultText} ${state.targetUnit.symbol}",
          metadata = state.category.displayName,
        )
      }
      return true
    }
    return false
  }

  private fun recalculate(state: ConverterUiState): ConverterUiState {
    val trimmed = state.inputText.trim()
    if (trimmed.isEmpty()) {
      return state.copy(resultText = "0", summaryText = "", errorMessage = null)
    }
    val value = trimmed.toBigDecimalOrNull()
    if (value == null) {
      return state.copy(resultText = "—", summaryText = "", errorMessage = "Enter a valid number")
    }
    return when (
      val res =
        UnitConverterEngine.convert(
          value = value,
          from = state.sourceUnit,
          to = state.targetUnit,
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
        state.copy(
          resultText = "—",
          summaryText = "",
          errorMessage = res.message,
        )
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

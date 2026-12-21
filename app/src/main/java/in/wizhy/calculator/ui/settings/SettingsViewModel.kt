package `in`.wizhy.calculator.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.preferences.UserPreferences
import `in`.wizhy.calculator.data.repository.HistoryRepository
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.LightThemePalette
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyAccentTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
  private val preferencesRepository: PreferencesRepository,
  private val historyRepository: HistoryRepository,
) : ViewModel() {
  val preferences: StateFlow<UserPreferences> =
    preferencesRepository.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferences(),
    )

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setLightPalette(palette: LightThemePalette) {
    viewModelScope.launch { preferencesRepository.setLightPalette(palette) }
  }

  fun setAccentTheme(accent: WizhyAccentTheme) {
    viewModelScope.launch { preferencesRepository.setAccentTheme(accent) }
  }

  fun setPrecision(precision: Int?) {
    viewModelScope.launch { preferencesRepository.setPrecision(precision) }
  }

  fun setHapticEnabled(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setHapticEnabled(enabled) }
  }

  fun setKeyGlowEnabled(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setKeyGlowEnabled(enabled) }
  }

  fun setDefaultAngleMode(mode: AngleMode) {
    viewModelScope.launch { preferencesRepository.setDefaultAngleMode(mode) }
  }

  fun setThousandsSeparators(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setThousandsSeparators(enabled) }
  }

  fun setCurrency(currency: CurrencyOption) {
    viewModelScope.launch { preferencesRepository.setCurrency(currency) }
  }

  fun clearHistory() {
    viewModelScope.launch { historyRepository.clearAll() }
  }

  companion object {
    fun provideFactory(
      preferencesRepository: PreferencesRepository,
      historyRepository: HistoryRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return SettingsViewModel(preferencesRepository, historyRepository) as T
        }
      }
  }
}

package `in`.wizhy.calculator.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.LightThemePalette
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyAccentTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wizhy_settings")

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LIGHT_PALETTE = stringPreferencesKey("light_palette")
    val ACCENT_THEME = stringPreferencesKey("accent_theme")
    val PRECISION = intPreferencesKey("precision") // -1 means Automatic
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val KEY_GLOW_ENABLED = booleanPreferencesKey("key_glow_enabled")
    val DEFAULT_ANGLE_MODE = stringPreferencesKey("default_angle_mode")
    val THOUSANDS_SEPARATORS = booleanPreferencesKey("thousands_separators")
    val CURRENCY = stringPreferencesKey("currency")
    val MEMORY_VALUE = stringPreferencesKey("memory_value")
  }

  val preferences: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val theme =
        prefs[Keys.THEME_MODE]?.let { name -> ThemeMode.entries.find { it.name == name } }
          ?: ThemeMode.DARK
      val lightPalette =
        prefs[Keys.LIGHT_PALETTE]?.let { name -> LightThemePalette.entries.find { it.name == name } }
          ?: LightThemePalette.WARM_GRAY
      val accent =
        prefs[Keys.ACCENT_THEME]?.let { name -> WizhyAccentTheme.entries.find { it.name == name } }
          ?: WizhyAccentTheme.SUNSET_ORANGE
      val rawPrecision = prefs[Keys.PRECISION]
      val precision =
        when (rawPrecision) {
          null -> null
          -1 -> null
          else -> rawPrecision
        }
      val haptic = prefs[Keys.HAPTIC_ENABLED] ?: true
      val keyGlow = prefs[Keys.KEY_GLOW_ENABLED] ?: true
      val angle =
        prefs[Keys.DEFAULT_ANGLE_MODE]?.let { name -> AngleMode.entries.find { it.name == name } }
          ?: AngleMode.DEG
      val grouping = prefs[Keys.THOUSANDS_SEPARATORS] ?: false
      val currency =
        prefs[Keys.CURRENCY]?.let { code -> CurrencyOption.entries.find { it.code == code } }
          ?: CurrencyOption.INR
      val memory = prefs[Keys.MEMORY_VALUE]

      UserPreferences(
        themeMode = theme,
        lightPalette = lightPalette,
        accentTheme = accent,
        precision = precision,
        hapticEnabled = haptic,
        keyGlowEnabled = keyGlow,
        defaultAngleMode = angle,
        thousandsSeparators = grouping,
        currency = currency,
        memoryValue = memory,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLightPalette(palette: LightThemePalette) {
    context.dataStore.edit { it[Keys.LIGHT_PALETTE] = palette.name }
  }

  suspend fun setAccentTheme(accent: WizhyAccentTheme) {
    context.dataStore.edit { it[Keys.ACCENT_THEME] = accent.name }
  }

  suspend fun setPrecision(precision: Int?) {
    context.dataStore.edit { it[Keys.PRECISION] = precision ?: -1 }
  }

  suspend fun setHapticEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
  }

  suspend fun setKeyGlowEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.KEY_GLOW_ENABLED] = enabled }
  }

  suspend fun setDefaultAngleMode(mode: AngleMode) {
    context.dataStore.edit { it[Keys.DEFAULT_ANGLE_MODE] = mode.name }
  }

  suspend fun setThousandsSeparators(enabled: Boolean) {
    context.dataStore.edit { it[Keys.THOUSANDS_SEPARATORS] = enabled }
  }

  suspend fun setCurrency(currency: CurrencyOption) {
    context.dataStore.edit { it[Keys.CURRENCY] = currency.code }
  }

  suspend fun setMemoryValue(value: String?) {
    context.dataStore.edit { prefs ->
      if (value == null) {
        prefs.remove(Keys.MEMORY_VALUE)
      } else {
        prefs[Keys.MEMORY_VALUE] = value
      }
    }
  }
}

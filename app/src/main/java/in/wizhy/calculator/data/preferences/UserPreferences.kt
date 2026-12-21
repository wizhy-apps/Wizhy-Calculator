package `in`.wizhy.calculator.data.preferences

import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.LightThemePalette
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyAccentTheme

/**
 * Immutable user preferences model:
 * Obsidian Dark theme default, Sunset Orange accent, INR currency, DEG angle mode,
 * Haptics On, Backlight Glow On, automatic precision default (no forced .00).
 */
data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val lightPalette: LightThemePalette = LightThemePalette.WARM_GRAY,
  val accentTheme: WizhyAccentTheme = WizhyAccentTheme.SUNSET_ORANGE,
  val precision: Int? = null, // null = Automatic
  val hapticEnabled: Boolean = true,
  val keyGlowEnabled: Boolean = true,
  val defaultAngleMode: AngleMode = AngleMode.DEG,
  val thousandsSeparators: Boolean = false,
  val currency: CurrencyOption = CurrencyOption.INR,
  val memoryValue: String? = null,
)

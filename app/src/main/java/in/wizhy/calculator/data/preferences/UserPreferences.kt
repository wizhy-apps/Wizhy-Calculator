package `in`.wizhy.calculator.data.preferences

import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.ThemeMode

/**
 * Immutable user preferences model with approved V1 defaults:
 * Light theme, INR currency, DEG angle mode, Haptics On, automatic precision default.
 */
data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val precision: Int? = null, // null = Automatic
  val hapticEnabled: Boolean = true,
  val defaultAngleMode: AngleMode = AngleMode.DEG,
  val thousandsSeparators: Boolean = false,
  val currency: CurrencyOption = CurrencyOption.INR,
  val memoryValue: String? = null,
)

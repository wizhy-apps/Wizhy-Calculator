package `in`.wizhy.calculator.ads

/**
 * Approved non-obstructive ad placement slots across Wizhy Calculator.
 * Per PROJECT_COMMON_RULES.md Section 7, never place ads over interactive keypad controls.
 */
enum class AdPlacement {
  UNIT_GRID_BOTTOM,
  CONVERTER_BOTTOM,
  HISTORY_BOTTOM,
  SETTINGS_BOTTOM,
  INTERSTITIAL_POST_CONVERSION,
}

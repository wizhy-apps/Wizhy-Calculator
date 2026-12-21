package `in`.wizhy.calculator.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Extensible accent color pack registry.
 * V1 ships with SUNSET_ORANGE (matching the reference calculator).
 * Adding future color options requires only adding an enum entry here.
 */
enum class WizhyAccentTheme(
  val label: String,
  val primary: Color,
  val primaryHighlight: Color,
  val onPrimary: Color = Color.White,
  val lightGlowTint: Color = primary.copy(alpha = 0.28f),
) {
  SUNSET_ORANGE(
    label = "Sunset Orange",
    primary = Color(0xFFF08F3A),
    primaryHighlight = Color(0xFFF59A4B),
    onPrimary = Color.White,
    lightGlowTint = Color(0x47F08F3A),
  ),
}

/**
 * Selectable Light theme surface palettes so users can pick their preferred look.
 * Option A (WARM_GRAY) & Option B (PURE_CREAM) are included now; more palettes can drop in here later.
 */
enum class LightThemePalette(
  val label: String,
  val topAreaBg: Color,
  val keypadBg: Color,
  val keyCenter: Color,
  val keyRim: Color,
  val operatorFill: Color,
  val mainText: Color,
  val secondaryText: Color,
  val border: Color,
) {
  WARM_GRAY(
    label = "Warm Gray",
    topAreaBg = Color(0xFFEFEFF2),
    keypadBg = Color(0xFFFFFFFF),
    keyCenter = Color(0xFFF6F6F8),
    keyRim = Color(0xFFE2E2E8),
    operatorFill = Color(0xFFEBEBEF),
    mainText = Color(0xFF18181B),
    secondaryText = Color(0xFF6E6E75),
    border = Color(0xFFE2E2E8),
  ),
  PURE_CREAM(
    label = "Pure Cream",
    topAreaBg = Color(0xFFF5F2EC),
    keypadBg = Color(0xFFFFFDF9),
    keyCenter = Color(0xFFF7F4EE),
    keyRim = Color(0xFFE5DFD3),
    operatorFill = Color(0xFFECE6DA),
    mainText = Color(0xFF1F1D1A),
    secondaryText = Color(0xFF746E64),
    border = Color(0xFFE5DFD3),
  ),
}

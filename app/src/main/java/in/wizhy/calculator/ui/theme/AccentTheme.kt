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

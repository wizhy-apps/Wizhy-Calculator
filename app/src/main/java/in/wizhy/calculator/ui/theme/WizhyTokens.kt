package `in`.wizhy.calculator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Application appearance mode. Dark (Obsidian Black) is the reference-matched default.
 */
enum class ThemeMode(val label: String) {
  LIGHT("Light"),
  DARK("Dark"),
  SYSTEM("System"),
}

/**
 * Extended Wizhy design tokens supporting backlit keycaps, frameless dark/light surfaces,
 * and pluggable accent color packs.
 */
@Immutable
data class WizhyExtendedColors(
  val softSurface: Color,
  val elevatedSurface: Color,
  val cardSurface: Color,
  val cardPressed: Color,
  val border: Color,
  val operatorKey: Color,
  val operatorKeyContent: Color,
  val equalsKey: Color,
  val equalsKeyHighlight: Color,
  val equalsKeyContent: Color,
  val numberKey: Color,
  val numberKeyContent: Color,
  val keyCenter: Color,
  val keyRim: Color,
  val keyAmbientRim: Color,
  val keyActiveGlow: Color,
  val accent: Color,
  val cursorColor: Color,
  val success: Color,
  val glassSurface: Color,
  val glassBorder: Color,
  val menuSurface: Color,
  val utilityStripBg: Color,
  val scrim: Color,
)

fun buildLightWizhyExtendedColors(
  accentTheme: WizhyAccentTheme = WizhyAccentTheme.SUNSET_ORANGE,
  lightPalette: LightThemePalette = LightThemePalette.WARM_GRAY,
): WizhyExtendedColors =
  WizhyExtendedColors(
    softSurface = lightPalette.operatorFill,
    elevatedSurface = lightPalette.keypadBg,
    cardSurface = lightPalette.topAreaBg,
    cardPressed = lightPalette.operatorFill,
    border = lightPalette.border,
    operatorKey = lightPalette.operatorFill,
    operatorKeyContent = lightPalette.mainText,
    equalsKey = accentTheme.primary,
    equalsKeyHighlight = accentTheme.primaryHighlight,
    equalsKeyContent = accentTheme.onPrimary,
    numberKey = lightPalette.keyCenter,
    numberKeyContent = lightPalette.mainText,
    keyCenter = lightPalette.keyCenter,
    keyRim = lightPalette.keyRim,
    keyAmbientRim = WizhyLightKeyRimGlow,
    keyActiveGlow = accentTheme.lightGlowTint,
    accent = accentTheme.primary,
    cursorColor = accentTheme.primary,
    success = WizhyLightSuccess,
    glassSurface = lightPalette.keypadBg,
    glassBorder = lightPalette.border,
    menuSurface = lightPalette.keypadBg,
    utilityStripBg = lightPalette.topAreaBg,
    scrim = Color(0x66000000),
  )

fun buildDarkWizhyExtendedColors(
  accentTheme: WizhyAccentTheme = WizhyAccentTheme.SUNSET_ORANGE,
): WizhyExtendedColors =
  WizhyExtendedColors(
    softSurface = WizhyDarkElevatedSurface,
    elevatedSurface = WizhyDarkElevatedSurface,
    cardSurface = WizhyDarkSurface,
    cardPressed = WizhyDarkElevatedSurface,
    border = WizhyDarkBorder,
    operatorKey = WizhyDarkOperator,
    operatorKeyContent = WizhyDarkMainText,
    equalsKey = accentTheme.primary,
    equalsKeyHighlight = accentTheme.primaryHighlight,
    equalsKeyContent = accentTheme.onPrimary,
    numberKey = WizhyDarkSurface,
    numberKeyContent = WizhyDarkMainText,
    keyCenter = WizhyDarkKeyCenter,
    keyRim = WizhyDarkKeyRim,
    keyAmbientRim = WizhyDarkKeyRimGlow,
    keyActiveGlow = WizhyDarkKeyGlow,
    accent = accentTheme.primary,
    cursorColor = accentTheme.primary,
    success = WizhyDarkSuccess,
    glassSurface = WizhyDarkSurface,
    glassBorder = WizhyDarkBorder,
    menuSurface = Color(0xFF2C2B2E),
    utilityStripBg = WizhyDarkUtilityStrip,
    scrim = Color(0x99000000),
  )

val LightWizhyExtendedColors = buildLightWizhyExtendedColors()
val DarkWizhyExtendedColors = buildDarkWizhyExtendedColors()

val LocalWizhyColors = staticCompositionLocalOf { DarkWizhyExtendedColors }

/**
 * Spacing and geometry tokens for consistent layout across phones and tablets.
 */
object WizhyDimens {
  val SpaceXs: Dp = 4.dp
  val SpaceSm: Dp = 8.dp
  val SpaceMd: Dp = 12.dp
  val SpaceLg: Dp = 16.dp
  val SpaceXl: Dp = 24.dp
  val CardRadius: Dp = 16.dp
  val KeyRadius: Dp = 16.dp
  val MinTouchTarget: Dp = 48.dp
  val KeyMinHeight: Dp = 56.dp
}

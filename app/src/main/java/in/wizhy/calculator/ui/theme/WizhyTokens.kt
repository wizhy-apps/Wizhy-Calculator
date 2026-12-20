package `in`.wizhy.calculator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Application appearance mode. Light is the approved V1 first-launch default.
 */
enum class ThemeMode(val label: String) {
  LIGHT("Light"),
  DARK("Dark"),
  SYSTEM("System"),
}

/**
 * Extended Wizhy design tokens beyond standard Material 3 ColorScheme roles.
 */
@Immutable
data class WizhyExtendedColors(
  val softSurface: Color,
  val elevatedSurface: Color,
  val border: Color,
  val operatorKey: Color,
  val operatorKeyContent: Color,
  val equalsKey: Color,
  val equalsKeyContent: Color,
  val numberKey: Color,
  val numberKeyContent: Color,
  val success: Color,
  val glassSurface: Color,
  val glassBorder: Color,
)

val LightWizhyExtendedColors =
  WizhyExtendedColors(
    softSurface = WizhyLightSoftSurface,
    elevatedSurface = WizhyLightSurface,
    border = WizhyLightBorder,
    operatorKey = WizhyLightOperator,
    operatorKeyContent = WizhyLightPrimary,
    equalsKey = WizhyLightEquals,
    equalsKeyContent = Color.White,
    numberKey = WizhyLightSurface,
    numberKeyContent = WizhyLightMainText,
    success = WizhyLightSuccess,
    glassSurface = WizhyLightSurface.copy(alpha = 0.84f),
    glassBorder = WizhyLightBorder.copy(alpha = 0.90f),
  )

val DarkWizhyExtendedColors =
  WizhyExtendedColors(
    softSurface = WizhyDarkElevatedSurface,
    elevatedSurface = WizhyDarkElevatedSurface,
    border = WizhyDarkBorder,
    operatorKey = WizhyDarkOperator,
    operatorKeyContent = WizhyDarkMainText,
    equalsKey = WizhyDarkEquals,
    equalsKeyContent = WizhyDarkBackground,
    numberKey = WizhyDarkSurface,
    numberKeyContent = WizhyDarkMainText,
    success = WizhyDarkSuccess,
    glassSurface = WizhyDarkSurface.copy(alpha = 0.86f),
    glassBorder = WizhyDarkBorder.copy(alpha = 0.80f),
  )

val LocalWizhyColors = staticCompositionLocalOf { LightWizhyExtendedColors }

/**
 * Spacing and geometry tokens for consistent layout across phones and tablets.
 */
object WizhyDimens {
  val SpaceXs: Dp = 4.dp
  val SpaceSm: Dp = 8.dp
  val SpaceMd: Dp = 12.dp
  val SpaceLg: Dp = 16.dp
  val SpaceXl: Dp = 24.dp
  val CardRadius: Dp = 20.dp
  val KeyRadius: Dp = 16.dp
  val MinTouchTarget: Dp = 48.dp
  val KeyMinHeight: Dp = 56.dp
}

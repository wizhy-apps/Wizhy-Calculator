package `in`.wizhy.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val WizhyLightColorScheme =
  lightColorScheme(
    primary = WizhyLightPrimary,
    onPrimary = Color.White,
    primaryContainer = WizhyLightOperator,
    onPrimaryContainer = WizhyLightPrimary,
    secondary = WizhyLightSecondary,
    onSecondary = WizhyLightMainText,
    secondaryContainer = WizhyLightSoftSurface,
    onSecondaryContainer = WizhyLightMainText,
    background = WizhyLightBackground,
    onBackground = WizhyLightMainText,
    surface = WizhyLightSurface,
    onSurface = WizhyLightMainText,
    surfaceVariant = WizhyLightSoftSurface,
    onSurfaceVariant = WizhyLightSecondaryText,
    outline = WizhyLightBorder,
    error = WizhyLightError,
    onError = Color.White,
  )

private val WizhyDarkColorScheme =
  darkColorScheme(
    primary = WizhyDarkPrimary,
    onPrimary = WizhyDarkBackground,
    primaryContainer = WizhyDarkOperator,
    onPrimaryContainer = WizhyDarkMainText,
    secondary = WizhyDarkSecondary,
    onSecondary = WizhyDarkBackground,
    secondaryContainer = WizhyDarkElevatedSurface,
    onSecondaryContainer = WizhyDarkMainText,
    background = WizhyDarkBackground,
    onBackground = WizhyDarkMainText,
    surface = WizhyDarkSurface,
    onSurface = WizhyDarkMainText,
    surfaceVariant = WizhyDarkElevatedSurface,
    onSurfaceVariant = WizhyDarkSecondaryText,
    outline = WizhyDarkBorder,
    error = WizhyDarkError,
    onError = WizhyDarkBackground,
  )

/**
 * Convenience accessor for Wizhy extended design tokens inside composables.
 */
object WizhyTheme {
  val colors: WizhyExtendedColors
    @Composable @ReadOnlyComposable get() = LocalWizhyColors.current
}

/**
 * Root theme for Wizhy Calculator. Preserves the approved blue brand identity
 * without Android dynamic color overrides.
 */
@Composable
fun WizhyTheme(
  themeMode: ThemeMode = ThemeMode.LIGHT,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (useDarkTheme) WizhyDarkColorScheme else WizhyLightColorScheme
  val extendedColors = if (useDarkTheme) DarkWizhyExtendedColors else LightWizhyExtendedColors

  CompositionLocalProvider(LocalWizhyColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = WizhyTypography,
      content = content,
    )
  }
}

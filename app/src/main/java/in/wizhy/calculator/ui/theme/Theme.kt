package `in`.wizhy.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private fun buildLightColorScheme(accentTheme: WizhyAccentTheme) =
  lightColorScheme(
    primary = accentTheme.primary,
    onPrimary = accentTheme.onPrimary,
    primaryContainer = WizhyLightOperator,
    onPrimaryContainer = WizhyLightMainText,
    secondary = accentTheme.primaryHighlight,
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

private fun buildDarkColorScheme(accentTheme: WizhyAccentTheme) =
  darkColorScheme(
    primary = accentTheme.primary,
    onPrimary = accentTheme.onPrimary,
    primaryContainer = WizhyDarkOperator,
    onPrimaryContainer = WizhyDarkMainText,
    secondary = accentTheme.primaryHighlight,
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
 * Root theme for Wizhy Calculator.
 * Defaults to obsidian Dark mode with Sunset Orange accent, supporting future color packs.
 */
@Composable
fun WizhyTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  accentTheme: WizhyAccentTheme = WizhyAccentTheme.SUNSET_ORANGE,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme =
    if (useDarkTheme) buildDarkColorScheme(accentTheme) else buildLightColorScheme(accentTheme)
  val extendedColors =
    if (useDarkTheme) buildDarkWizhyExtendedColors(accentTheme)
    else buildLightWizhyExtendedColors(accentTheme)

  CompositionLocalProvider(LocalWizhyColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = WizhyTypography,
      content = content,
    )
  }
}

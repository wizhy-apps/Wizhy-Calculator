package `in`.wizhy.calculator.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun buildLightColorScheme(
  accentTheme: WizhyAccentTheme,
  lightPalette: LightThemePalette,
) =
  lightColorScheme(
    primary = accentTheme.primary,
    onPrimary = accentTheme.onPrimary,
    primaryContainer = lightPalette.operatorFill,
    onPrimaryContainer = lightPalette.mainText,
    secondary = accentTheme.primaryHighlight,
    onSecondary = lightPalette.mainText,
    secondaryContainer = lightPalette.operatorFill,
    onSecondaryContainer = lightPalette.mainText,
    background = lightPalette.keypadBg,
    onBackground = lightPalette.mainText,
    surface = lightPalette.keypadBg,
    onSurface = lightPalette.mainText,
    surfaceVariant = lightPalette.topAreaBg,
    onSurfaceVariant = lightPalette.secondaryText,
    outline = lightPalette.border,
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
  lightPalette: LightThemePalette = LightThemePalette.WARM_GRAY,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme =
    if (useDarkTheme) buildDarkColorScheme(accentTheme)
    else buildLightColorScheme(accentTheme, lightPalette)
  val extendedColors =
    if (useDarkTheme) buildDarkWizhyExtendedColors(accentTheme)
    else buildLightWizhyExtendedColors(accentTheme, lightPalette)

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
      WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !useDarkTheme
    }
  }

  CompositionLocalProvider(LocalWizhyColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = WizhyTypography,
      content = content,
    )
  }
}

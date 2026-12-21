package `in`.wizhy.calculator.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WizhyDesignSystemTest {
  @Test
  fun darkPaletteMatchesReferenceTokens() {
    assertEquals(Color(0xFF161518), WizhyDarkBackground)
    assertEquals(Color(0xFF262528), WizhyDarkSurface)
    assertEquals(Color(0xFF313035), WizhyDarkElevatedSurface)
    assertEquals(Color(0xFFF2F2F4), WizhyDarkMainText)
    assertEquals(Color(0xFF8E8E93), WizhyDarkSecondaryText)
    assertEquals(Color(0xFFF08F3A), WizhyDarkPrimary)
    assertEquals(Color(0xFFF08F3A), WizhyDarkEquals)
    assertEquals(Color(0xFFFF6B6B), WizhyDarkError)
  }

  @Test
  fun lightPaletteMatchesCleanWhiteTokens() {
    assertEquals(Color(0xFFF6F6F8), WizhyLightBackground)
    assertEquals(Color(0xFFFFFFFF), WizhyLightSurface)
    assertEquals(Color(0xFFECECF0), WizhyLightSoftSurface)
    assertEquals(Color(0xFF18181B), WizhyLightMainText)
    assertEquals(Color(0xFF6E6E75), WizhyLightSecondaryText)
    assertEquals(Color(0xFFF08F3A), WizhyLightPrimary)
    assertEquals(Color(0xFFF08F3A), WizhyLightEquals)
    assertEquals(Color(0xFFD32F2F), WizhyLightError)
  }

  @Test
  fun accentThemeRegistryAndTouchTargetsMeetSpec() {
    assertEquals(WizhyAccentTheme.SUNSET_ORANGE, WizhyAccentTheme.entries.first())
    assertEquals(Color(0xFFF08F3A), WizhyAccentTheme.SUNSET_ORANGE.primary)
    assertEquals(listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM), ThemeMode.entries)
    assertTrue(WizhyDimens.MinTouchTarget >= 48.dp)
    assertTrue(WizhyDimens.KeyMinHeight >= WizhyDimens.MinTouchTarget)
  }
}

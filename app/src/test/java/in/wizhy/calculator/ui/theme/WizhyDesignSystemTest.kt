package `in`.wizhy.calculator.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WizhyDesignSystemTest {
  @Test
  fun lightPaletteMatchesApprovedTokens() {
    assertEquals(Color(0xFF08127E), WizhyLightPrimary)
    assertEquals(Color(0xFF93A6FD), WizhyLightSecondary)
    assertEquals(Color(0xFFF6F8FE), WizhyLightBackground)
    assertEquals(Color(0xFFFFFFFF), WizhyLightSurface)
    assertEquals(Color(0xFFEEF1FF), WizhyLightSoftSurface)
    assertEquals(Color(0xFFE0E5F5), WizhyLightBorder)
    assertEquals(Color(0xFF171C35), WizhyLightMainText)
    assertEquals(Color(0xFF68708A), WizhyLightSecondaryText)
    assertEquals(Color(0xFFDCE4FF), WizhyLightOperator)
    assertEquals(Color(0xFF08127E), WizhyLightEquals)
    assertEquals(Color(0xFFC62828), WizhyLightError)
    assertEquals(Color(0xFF247A54), WizhyLightSuccess)
  }

  @Test
  fun darkPaletteMatchesApprovedTokens() {
    assertEquals(Color(0xFF93A6FD), WizhyDarkPrimary)
    assertEquals(Color(0xFFB4C0F6), WizhyDarkSecondary)
    assertEquals(Color(0xFF111522), WizhyDarkBackground)
    assertEquals(Color(0xFF1C2438), WizhyDarkSurface)
    assertEquals(Color(0xFF252F49), WizhyDarkElevatedSurface)
    assertEquals(Color(0xFFF4F6FF), WizhyDarkMainText)
    assertEquals(Color(0xFFA8B1CA), WizhyDarkSecondaryText)
    assertEquals(Color(0xFF303D62), WizhyDarkOperator)
    assertEquals(Color(0xFF93A6FD), WizhyDarkEquals)
    assertEquals(Color(0xFFFF7777), WizhyDarkError)
  }

  @Test
  fun themeModesAndTouchTargetsMeetSpec() {
    assertEquals(listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM), ThemeMode.entries)
    assertTrue(WizhyDimens.MinTouchTarget >= 48.dp)
    assertTrue(WizhyDimens.KeyMinHeight >= WizhyDimens.MinTouchTarget)
  }
}

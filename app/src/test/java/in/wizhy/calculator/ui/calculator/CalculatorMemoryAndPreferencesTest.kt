package `in`.wizhy.calculator.ui.calculator

import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.preferences.UserPreferences
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyAccentTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorMemoryAndPreferencesTest {
  @Test
  fun memoryOperationsStoreRecallAddSubtractAndClear() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDigit("0")
    vm.onEquals()
    vm.onMemoryStore()
    assertEquals("10", vm.uiState.value.memoryValue)

    vm.onClear()
    vm.onDigit("5")
    vm.onEquals()
    vm.onMemoryAdd()
    assertEquals("15", vm.uiState.value.memoryValue)

    vm.onClear()
    vm.onDigit("3")
    vm.onEquals()
    vm.onMemorySubtract()
    assertEquals("12", vm.uiState.value.memoryValue)

    vm.onClear()
    vm.onMemoryRecall()
    assertEquals("12", vm.uiState.value.expression)

    vm.onMemoryClear()
    assertNull(vm.uiState.value.memoryValue)
  }

  @Test
  fun userPreferencesDefaultsMatchApprovedSpec() {
    val defaults = UserPreferences()
    assertEquals(ThemeMode.DARK, defaults.themeMode)
    assertEquals(WizhyAccentTheme.SUNSET_ORANGE, defaults.accentTheme)
    assertEquals(CurrencyOption.INR, defaults.currency)
    assertEquals(AngleMode.DEG, defaults.defaultAngleMode)
    assertTrue(defaults.hapticEnabled)
    assertTrue(defaults.keyGlowEnabled)
    assertNull(defaults.precision)
    assertNull(defaults.memoryValue)
    assertEquals(5, CalculationType.entries.size)
  }
}

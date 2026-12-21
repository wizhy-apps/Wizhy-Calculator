package `in`.wizhy.calculator.ui.calculator

import `in`.wizhy.calculator.ui.theme.LightThemePalette
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorCursorEditingTest {
  @Test
  fun insertDigitAndBackspaceAtMiddleCursorPosition() {
    val vm = CalculatorViewModel()
    "658+89".forEach { ch ->
      if (ch == '+') vm.onOperator("+") else vm.onDigit(ch.toString())
    }
    assertEquals("658+89", vm.uiState.value.expression)
    assertEquals(6, vm.uiState.value.cursorPosition)

    // Move cursor right between '8' and '9' (index 5) and insert '0' -> 658+809
    vm.onCursorPositionChange(5)
    vm.onDigit("0")
    assertEquals("658+809", vm.uiState.value.expression)
    assertEquals(6, vm.uiState.value.cursorPosition)
    assertEquals("1467", vm.uiState.value.previewResult)

    // Backspace deletes the '0' right before the cursor -> 658+89
    vm.onBackspace()
    assertEquals("658+89", vm.uiState.value.expression)
    assertEquals(5, vm.uiState.value.cursorPosition)
    assertEquals("747", vm.uiState.value.previewResult)
  }

  @Test
  fun cursorAtStartDoesNotBackspaceAndCanPrependDigits() {
    val vm = CalculatorViewModel()
    vm.onDigit("5")
    vm.onCursorPositionChange(0)
    vm.onBackspace()
    assertEquals("5", vm.uiState.value.expression)
    vm.onDigit("2")
    assertEquals("25", vm.uiState.value.expression)
    assertEquals(1, vm.uiState.value.cursorPosition)
  }

  @Test
  fun lightThemePalettesIncludeWarmGrayAndPureCream() {
    assertEquals(
      listOf(LightThemePalette.WARM_GRAY, LightThemePalette.PURE_CREAM),
      LightThemePalette.entries,
    )
  }
}

package `in`.wizhy.calculator.ui.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorViewModelTest {
  @Test
  fun operatorPrecedenceAndEqualsFlow() {
    val vm = CalculatorViewModel()
    "25".forEach { vm.onDigit(it.toString()) }
    vm.onOperator("+")
    "35".forEach { vm.onDigit(it.toString()) }
    vm.onOperator("×")
    vm.onDigit("2")
    vm.onEquals()

    assertEquals("95", vm.uiState.value.resultDisplay)
    assertNull(vm.uiState.value.errorMessage)
  }

  @Test
  fun multipleDecimalsInSameTokenArePrevented() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDecimal()
    vm.onDigit("2")
    vm.onDecimal()
    vm.onDigit("3")
    assertEquals("1.23", vm.uiState.value.expression)
  }

  @Test
  fun divisionByZeroShowsControlledError() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDigit("0")
    vm.onOperator("÷")
    vm.onDigit("0")
    vm.onEquals()
    assertEquals("Cannot divide by zero", vm.uiState.value.errorMessage)
  }

  @Test
  fun toggleSignBackspaceAndClearWork() {
    val vm = CalculatorViewModel()
    vm.onDigit("5")
    vm.onToggleSign()
    assertEquals("−5", vm.uiState.value.expression)
    vm.onToggleSign()
    assertEquals("5", vm.uiState.value.expression)
    vm.onBackspace()
    assertEquals("", vm.uiState.value.expression)
    vm.onDigit("9")
    vm.onClear()
    assertEquals("0", vm.uiState.value.resultDisplay)
    assertEquals("", vm.uiState.value.expression)
  }

  @Test
  fun togglingScientificModePreservesExpressionAndAngleModeRecalculates() {
    val vm = CalculatorViewModel()
    vm.onFunction("sin")
    vm.onDigit("3")
    vm.onDigit("0")
    vm.onParenthesis(")")
    assertEquals("0.5", vm.uiState.value.resultDisplay)

    vm.onToggleScientificMode()
    assertEquals("sin(30)", vm.uiState.value.expression)
    assertEquals("0.5", vm.uiState.value.resultDisplay)

    vm.onToggleAngleMode()
    assertEquals(`in`.wizhy.calculator.domain.math.AngleMode.RAD, vm.uiState.value.angleMode)
    assertEquals("sin(30)", vm.uiState.value.expression)
  }
}

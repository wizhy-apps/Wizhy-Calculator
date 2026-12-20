package `in`.wizhy.calculator.domain.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineTest {
  private fun assertEval(expected: String, expr: String) {
    val result = MathEngine.evaluate(expr)
    assertTrue("Expected Success for '$expr' but got $result", result is EvalResult.Success)
    assertEquals(expected, (result as EvalResult.Success).formatted)
  }

  private fun assertError(expr: String) {
    val result = MathEngine.evaluate(expr)
    assertTrue("Expected Error for '$expr' but got $result", result is EvalResult.Error)
  }

  @Test
  fun mandatoryBasicQaCases() {
    assertEval("95", "25 + 35 × 2")
    assertEval("120", "(25 + 35) × 2")
    assertEval("25", "100 ÷ 4")
    assertEval("-10", "10 − 20")
    assertEval("25", "5 × 5")
    assertError("10 ÷ 0")
    assertEval("0.3", "0.1 + 0.2")
    assertError("1.2.3 + 4")
    assertError("(25 + 35")
    assertError("25 + 35)")
    assertError("()")
    val large = MathEngine.evaluate("999999999999 × 999999999999")
    assertTrue(large is EvalResult.Success)
  }

  @Test
  fun percentageSemanticsAreConsistent() {
    assertEval("110", "100 + 10%")
    assertEval("90", "100 − 10%")
    assertEval("10", "100 × 10%")
    assertEval("1000", "100 ÷ 10%")
    assertEval("0.5", "50%")
    assertEval("220", "(100 + 10%) × 2")
  }

  @Test
  fun implicitMultiplicationAndUnaryOperatorsWork() {
    assertEval("14", "2(3 + 4)")
    assertEval("35", "(2 + 3)(4 + 3)")
    assertEval("-15", "−5 × 3")
    assertEval("15", "−5 × −3")
  }

  @Test
  fun mandatoryScientificQaCases() {
    assertEval("12", "sqrt(144)")
    assertEval("25", "5^2")
    assertEval("0.5", "sin(30)")
    assertEval("0.5", "cos(60)")
    assertEval("1", "tan(45)")
    assertEval("2", "log(100)")
    assertEval("1", "ln(e)")
    assertEval("120", "5!")
    assertEval("8", "2^3")
    assertError("1 ÷ 0")
  }

  @Test
  fun inverseTrigRadModeRootsAbsAndSciNotation() {
    assertEval("30", "asin(0.5)")
    assertEval("60", "acos(0.5)")
    assertEval("45", "atan(1)")
    assertEval("42", "abs(−42)")
    assertEval("3", "root(3, 27)")
    assertEval("1500", "1.5E3")
    assertEval("512", "2^3^2")

    val radSin = MathEngine.evaluate("sin(π ÷ 6)", angleMode = AngleMode.RAD)
    assertTrue(radSin is EvalResult.Success)
    assertEquals("0.5", (radSin as EvalResult.Success).formatted)

    assertError("sqrt(−1)")
    assertError("log(0)")
    assertError("asin(2)")
    assertError("tan(90)")
    assertError("(−5)!")

    // Regression: small non-trig values must not be snapped to zero
    val tinySqrt = MathEngine.evaluate("sqrt(1E-26)")
    assertTrue(tinySqrt is EvalResult.Success)
    assertEquals("1E-13", (tinySqrt as EvalResult.Success).formatted)
  }
}

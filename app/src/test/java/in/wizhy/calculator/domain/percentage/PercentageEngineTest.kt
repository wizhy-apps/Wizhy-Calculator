package `in`.wizhy.calculator.domain.percentage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class PercentageEngineTest {
  @Test
  fun mandatoryPercentageQaCases() {
    val p1 = PercentageEngine.calculate(PercentageMode.PERCENT_OF, BigDecimal("20"), BigDecimal("500"))
    assertTrue(p1 is PercentageResult.Success)
    assertEquals("100", (p1 as PercentageResult.Success).formatted)

    val p2 = PercentageEngine.calculate(PercentageMode.WHAT_PERCENT, BigDecimal("10"), BigDecimal("50"))
    assertTrue(p2 is PercentageResult.Success)
    assertEquals("20%", (p2 as PercentageResult.Success).formatted)

    val p3 = PercentageEngine.calculate(PercentageMode.INCREASE, BigDecimal("100"), BigDecimal("10"))
    assertTrue(p3 is PercentageResult.Success)
    assertEquals("110", (p3 as PercentageResult.Success).formatted)

    val p4 = PercentageEngine.calculate(PercentageMode.DECREASE, BigDecimal("100"), BigDecimal("10"))
    assertTrue(p4 is PercentageResult.Success)
    assertEquals("90", (p4 as PercentageResult.Success).formatted)
  }

  @Test
  fun zeroDenominatorReturnsControlledError() {
    val res = PercentageEngine.calculate(PercentageMode.WHAT_PERCENT, BigDecimal("10"), BigDecimal.ZERO)
    assertTrue(res is PercentageResult.Error)
  }
}

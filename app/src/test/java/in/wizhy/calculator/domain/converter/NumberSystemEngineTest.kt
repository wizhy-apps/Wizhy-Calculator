package `in`.wizhy.calculator.domain.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberSystemEngineTest {
  @Test
  fun convertsBetweenBinaryOctalDecimalAndHex() {
    assertEquals(
      NumberSystemResult.Success("FF"),
      NumberSystemEngine.convert("255", NumberBase.DEC, NumberBase.HEX),
    )
    assertEquals(
      NumberSystemResult.Success("11111111"),
      NumberSystemEngine.convert("FF", NumberBase.HEX, NumberBase.BIN),
    )
    assertEquals(
      NumberSystemResult.Success("377"),
      NumberSystemEngine.convert("255", NumberBase.DEC, NumberBase.OCT),
    )
    assertEquals(
      NumberSystemResult.Success("10"),
      NumberSystemEngine.convert("1010", NumberBase.BIN, NumberBase.DEC),
    )
  }

  @Test
  fun validatesAllowedDigitsPerBase() {
    assertTrue(NumberSystemEngine.isCharAllowed('1', NumberBase.BIN))
    assertFalse(NumberSystemEngine.isCharAllowed('2', NumberBase.BIN))
    assertTrue(NumberSystemEngine.isCharAllowed('7', NumberBase.OCT))
    assertFalse(NumberSystemEngine.isCharAllowed('8', NumberBase.OCT))
    assertTrue(NumberSystemEngine.isCharAllowed('9', NumberBase.DEC))
    assertFalse(NumberSystemEngine.isCharAllowed('A', NumberBase.DEC))
    assertTrue(NumberSystemEngine.isCharAllowed('f', NumberBase.HEX))
    assertFalse(NumberSystemEngine.isCharAllowed('G', NumberBase.HEX))
  }
}

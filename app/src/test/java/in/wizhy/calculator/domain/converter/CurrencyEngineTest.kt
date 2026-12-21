package `in`.wizhy.calculator.domain.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CurrencyEngineTest {
  @Test
  fun currenciesAreSortedAlphabeticallyForIndexRail() {
    val names = CurrencyEngine.currencies.map { it.name }
    assertEquals(names.sorted(), names)
    assertTrue(CurrencyEngine.currencies.size >= 40)
  }

  @Test
  fun convertsOfflineCurrenciesAccurately() {
    val usd = CurrencyEngine.findByCode("USD")
    val inr = CurrencyEngine.findByCode("INR")
    assertEquals("85", CurrencyEngine.convert(BigDecimal("1"), usd, inr, precision = null))
    assertEquals("100", CurrencyEngine.convert(BigDecimal("100"), usd, usd, precision = null))
  }
}

package `in`.wizhy.calculator.domain.financial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class FinancialEngineTest {
  @Test
  fun mandatoryDiscountTipProfitLossAndSimpleInterestQaCases() {
    // Discount: ₹1,000 at 20% = ₹800
    val disc = FinancialEngine.calculateDiscount(BigDecimal("1000"), BigDecimal("20"))
    assertTrue(disc is FinancialResult.Success)
    assertEquals("₹200", (disc as FinancialResult.Success).data.formattedDiscount)
    assertEquals("₹800", disc.data.formattedFinalPrice)

    // Tip: ₹1,000 bill with 10% tip = ₹100
    val tip = FinancialEngine.calculateTip(BigDecimal("1000"), BigDecimal("10"), peopleCount = 2)
    assertTrue(tip is FinancialResult.Success)
    assertEquals("₹100", (tip as FinancialResult.Success).data.formattedTip)
    assertEquals("₹1,100", tip.data.formattedTotal)
    assertEquals("₹550", tip.data.formattedPerPerson)

    // Profit/Loss: CP ₹500, SP ₹650 = ₹150 profit, 30%
    val pl = FinancialEngine.calculateProfitLoss(BigDecimal("500"), BigDecimal("650"))
    assertTrue(pl is FinancialResult.Success)
    assertTrue((pl as FinancialResult.Success).data.isProfit)
    assertEquals("₹150", pl.data.formattedAmount)
    assertEquals("30%", pl.data.formattedPercentage)

    // Simple Interest: ₹10,000 at 10% for 2 years = ₹2,000
    val si =
      FinancialEngine.calculateSimpleInterest(
        BigDecimal("10000"),
        BigDecimal("10"),
        BigDecimal("2"),
        DurationUnit.YEARS,
      )
    assertTrue(si is FinancialResult.Success)
    assertEquals("₹2,000", (si as FinancialResult.Success).data.formattedInterest)
    assertEquals("₹12,000", si.data.formattedTotal)
  }

  @Test
  fun emiReducingBalanceAndZeroInterestFallback() {
    // ₹1,00,000 at 12% p.a. for 12 months: r = 0.01, EMI = 8884.88
    val emi =
      FinancialEngine.calculateEmi(
        BigDecimal("100000"),
        BigDecimal("12"),
        tenure = 12,
        unit = DurationUnit.MONTHS,
      )
    assertTrue(emi is FinancialResult.Success)
    assertEquals("₹8,884.88", (emi as FinancialResult.Success).data.formattedEmi)

    // Zero interest: ₹12,000 over 12 months = ₹1,000/month, ₹0 interest
    val zeroEmi =
      FinancialEngine.calculateEmi(
        BigDecimal("12000"),
        BigDecimal.ZERO,
        tenure = 1,
        unit = DurationUnit.YEARS,
      )
    assertTrue(zeroEmi is FinancialResult.Success)
    assertEquals("₹1,000", (zeroEmi as FinancialResult.Success).data.formattedEmi)
    assertEquals("₹0", zeroEmi.data.formattedTotalInterest)
    assertEquals("₹12,000", zeroEmi.data.formattedTotalRepayment)
  }

  @Test
  fun indianGroupingAndValidationErrorsWork() {
    assertEquals("₹12,34,567", CurrencyFormatter.format(BigDecimal("1234567"), CurrencyOption.INR))
    assertTrue(FinancialEngine.calculateProfitLoss(BigDecimal.ZERO, BigDecimal("100")) is FinancialResult.Error)
    assertTrue(FinancialEngine.calculateDiscount(BigDecimal("100"), BigDecimal("150")) is FinancialResult.Error)
    assertTrue(FinancialEngine.calculateTip(BigDecimal("100"), BigDecimal("10"), 0) is FinancialResult.Error)
    val loss = FinancialEngine.calculateProfitLoss(BigDecimal("500"), BigDecimal("400")) as FinancialResult.Success
    assertFalse(loss.data.isProfit)
    assertEquals("20%", loss.data.formattedPercentage)

    // Regression: extreme EMI tenure/rate returns controlled Error instead of throwing
    val extremeEmi =
      FinancialEngine.calculateEmi(
        BigDecimal("100000"),
        BigDecimal("50"),
        tenure = 1000,
        unit = DurationUnit.YEARS,
      )
    assertTrue(extremeEmi is FinancialResult.Error)
  }
}

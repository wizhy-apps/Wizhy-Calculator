package `in`.wizhy.calculator.domain.financial

import `in`.wizhy.calculator.domain.math.NumberFormatter
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.pow

enum class DurationUnit(val label: String) {
  YEARS("Years"),
  MONTHS("Months"),
}

sealed interface FinancialResult<out T> {
  data class Success<T>(val data: T) : FinancialResult<T>

  data class Error(val message: String) : FinancialResult<Nothing>
}

data class DiscountOutput(
  val discountAmount: BigDecimal,
  val finalPrice: BigDecimal,
  val formattedDiscount: String,
  val formattedFinalPrice: String,
)

data class TipOutput(
  val tipAmount: BigDecimal,
  val totalBill: BigDecimal,
  val perPersonAmount: BigDecimal,
  val formattedTip: String,
  val formattedTotal: String,
  val formattedPerPerson: String,
)

data class ProfitLossOutput(
  val amount: BigDecimal,
  val percentage: BigDecimal,
  val isProfit: Boolean,
  val isBreakEven: Boolean,
  val formattedAmount: String,
  val formattedPercentage: String,
)

data class SimpleInterestOutput(
  val interest: BigDecimal,
  val totalAmount: BigDecimal,
  val formattedInterest: String,
  val formattedTotal: String,
)

data class EmiOutput(
  val monthlyEmi: BigDecimal,
  val totalRepayment: BigDecimal,
  val totalInterest: BigDecimal,
  val formattedEmi: String,
  val formattedTotalRepayment: String,
  val formattedTotalInterest: String,
)

/**
 * Pure-Kotlin financial calculation engine for V1 tools:
 * Discount, Tip, Profit/Loss, Simple Interest, and reducing-balance EMI.
 */
object FinancialEngine {
  private val MC = MathContext.DECIMAL128
  private val HUNDRED = BigDecimal(100)
  private val TWELVE = BigDecimal(12)

  fun calculateDiscount(
    originalPrice: BigDecimal,
    discountPercent: BigDecimal,
    currency: CurrencyOption = CurrencyOption.INR,
    useGrouping: Boolean = true,
  ): FinancialResult<DiscountOutput> {
    if (originalPrice < BigDecimal.ZERO) {
      return FinancialResult.Error("Original price cannot be negative")
    }
    if (discountPercent < BigDecimal.ZERO || discountPercent > HUNDRED) {
      return FinancialResult.Error("Discount percentage must be between 0 and 100")
    }
    val discount = originalPrice.multiply(discountPercent, MC).divide(HUNDRED, MC)
    val finalPrice = originalPrice.subtract(discount, MC)
    return FinancialResult.Success(
      DiscountOutput(
        discountAmount = discount,
        finalPrice = finalPrice,
        formattedDiscount = CurrencyFormatter.format(discount, currency, useGrouping = useGrouping),
        formattedFinalPrice = CurrencyFormatter.format(finalPrice, currency, useGrouping = useGrouping),
      ),
    )
  }

  fun calculateTip(
    billAmount: BigDecimal,
    tipPercent: BigDecimal,
    peopleCount: Int,
    currency: CurrencyOption = CurrencyOption.INR,
    useGrouping: Boolean = true,
  ): FinancialResult<TipOutput> {
    if (billAmount < BigDecimal.ZERO) {
      return FinancialResult.Error("Bill amount cannot be negative")
    }
    if (tipPercent < BigDecimal.ZERO) {
      return FinancialResult.Error("Tip percentage cannot be negative")
    }
    if (peopleCount < 1) {
      return FinancialResult.Error("Number of people must be at least 1")
    }
    val tip = billAmount.multiply(tipPercent, MC).divide(HUNDRED, MC)
    val total = billAmount.add(tip, MC)
    val perPerson = total.divide(BigDecimal(peopleCount), MC)
    return FinancialResult.Success(
      TipOutput(
        tipAmount = tip,
        totalBill = total,
        perPersonAmount = perPerson,
        formattedTip = CurrencyFormatter.format(tip, currency, useGrouping = useGrouping),
        formattedTotal = CurrencyFormatter.format(total, currency, useGrouping = useGrouping),
        formattedPerPerson = CurrencyFormatter.format(perPerson, currency, useGrouping = useGrouping),
      ),
    )
  }

  fun calculateProfitLoss(
    costPrice: BigDecimal,
    sellingPrice: BigDecimal,
    currency: CurrencyOption = CurrencyOption.INR,
    useGrouping: Boolean = true,
  ): FinancialResult<ProfitLossOutput> {
    if (costPrice <= BigDecimal.ZERO) {
      return FinancialResult.Error("Cost price must be greater than zero")
    }
    if (sellingPrice < BigDecimal.ZERO) {
      return FinancialResult.Error("Selling price cannot be negative")
    }
    val diff = sellingPrice.subtract(costPrice, MC)
    val absDiff = diff.abs()
    val pct = absDiff.divide(costPrice, MC).multiply(HUNDRED, MC)
    val isBreakEven = diff.compareTo(BigDecimal.ZERO) == 0
    val isProfit = diff > BigDecimal.ZERO
    return FinancialResult.Success(
      ProfitLossOutput(
        amount = absDiff,
        percentage = pct,
        isProfit = isProfit,
        isBreakEven = isBreakEven,
        formattedAmount = CurrencyFormatter.format(absDiff, currency, useGrouping = useGrouping),
        formattedPercentage = NumberFormatter.format(pct, precision = 2) + "%",
      ),
    )
  }

  fun calculateSimpleInterest(
    principal: BigDecimal,
    annualRate: BigDecimal,
    duration: BigDecimal,
    unit: DurationUnit,
    currency: CurrencyOption = CurrencyOption.INR,
    useGrouping: Boolean = true,
  ): FinancialResult<SimpleInterestOutput> {
    if (principal < BigDecimal.ZERO) {
      return FinancialResult.Error("Principal cannot be negative")
    }
    if (annualRate < BigDecimal.ZERO) {
      return FinancialResult.Error("Interest rate cannot be negative")
    }
    if (duration < BigDecimal.ZERO) {
      return FinancialResult.Error("Duration cannot be negative")
    }
    val years =
      if (unit == DurationUnit.YEARS) duration else duration.divide(TWELVE, MC)
    val interest = principal.multiply(annualRate, MC).multiply(years, MC).divide(HUNDRED, MC)
    val total = principal.add(interest, MC)
    return FinancialResult.Success(
      SimpleInterestOutput(
        interest = interest,
        totalAmount = total,
        formattedInterest = CurrencyFormatter.format(interest, currency, useGrouping = useGrouping),
        formattedTotal = CurrencyFormatter.format(total, currency, useGrouping = useGrouping),
      ),
    )
  }

  fun calculateEmi(
    loanAmount: BigDecimal,
    annualRate: BigDecimal,
    tenure: Int,
    unit: DurationUnit,
    currency: CurrencyOption = CurrencyOption.INR,
    useGrouping: Boolean = true,
  ): FinancialResult<EmiOutput> {
    if (loanAmount <= BigDecimal.ZERO) {
      return FinancialResult.Error("Loan amount must be greater than zero")
    }
    if (annualRate < BigDecimal.ZERO) {
      return FinancialResult.Error("Interest rate cannot be negative")
    }
    if (tenure <= 0) {
      return FinancialResult.Error("Tenure must be greater than zero")
    }

    val months = if (unit == DurationUnit.YEARS) tenure * 12 else tenure
    if (months <= 0) {
      return FinancialResult.Error("Tenure must be at least 1 month")
    }

    val n = BigDecimal(months)
    val emi: BigDecimal
    val totalRepayment: BigDecimal
    val totalInterest: BigDecimal

    if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
      emi = loanAmount.divide(n, MC)
      totalRepayment = loanAmount
      totalInterest = BigDecimal.ZERO
    } else {
      val r = annualRate.toDouble() / 12.0 / 100.0
      val factor = (1.0 + r).pow(months)
      if (factor.isNaN() || factor.isInfinite() || factor == 1.0) {
        return FinancialResult.Error("Loan tenure or interest rate is out of range")
      }
      val emiDouble = loanAmount.toDouble() * r * factor / (factor - 1.0)
      if (emiDouble.isNaN() || emiDouble.isInfinite()) {
        return FinancialResult.Error("Loan calculation result is out of range")
      }
      emi = BigDecimal.valueOf(emiDouble)
      totalRepayment = emi.multiply(n, MC)
      totalInterest = totalRepayment.subtract(loanAmount, MC)
    }

    return FinancialResult.Success(
      EmiOutput(
        monthlyEmi = emi,
        totalRepayment = totalRepayment,
        totalInterest = totalInterest,
        formattedEmi = CurrencyFormatter.format(emi, currency, useGrouping = useGrouping),
        formattedTotalRepayment =
          CurrencyFormatter.format(totalRepayment, currency, useGrouping = useGrouping),
        formattedTotalInterest =
          CurrencyFormatter.format(totalInterest, currency, useGrouping = useGrouping),
      ),
    )
  }
}

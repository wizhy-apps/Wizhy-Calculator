package `in`.wizhy.calculator.domain.percentage

import `in`.wizhy.calculator.domain.math.NumberFormatter
import java.math.BigDecimal
import java.math.MathContext

enum class PercentageMode(val title: String, val xLabel: String, val yLabel: String) {
  PERCENT_OF("X% of Y", "Percentage (X%)", "Value (Y)"),
  WHAT_PERCENT("X is what % of Y", "Part (X)", "Whole (Y)"),
  INCREASE("Percentage Increase", "Base Value (Y)", "Increase by (X%)"),
  DECREASE("Percentage Decrease", "Base Value (Y)", "Decrease by (X%)"),
}

sealed interface PercentageResult {
  data class Success(
    val value: BigDecimal,
    val formatted: String,
    val summary: String,
  ) : PercentageResult

  data class Error(val message: String) : PercentageResult
}

/**
 * Pure-Kotlin percentage calculation engine covering all 4 approved modes.
 */
object PercentageEngine {
  private val MC = MathContext.DECIMAL128
  private val HUNDRED = BigDecimal(100)

  fun calculate(
    mode: PercentageMode,
    inputA: BigDecimal,
    inputB: BigDecimal,
    precision: Int? = null,
  ): PercentageResult {
    return when (mode) {
      PercentageMode.PERCENT_OF -> {
        val result = inputA.divide(HUNDRED, MC).multiply(inputB, MC)
        val formatted = NumberFormatter.format(result, precision = precision)
        PercentageResult.Success(
          value = result,
          formatted = formatted,
          summary = "${NumberFormatter.format(inputA)}% of ${NumberFormatter.format(inputB)} = $formatted",
        )
      }
      PercentageMode.WHAT_PERCENT -> {
        if (inputB.compareTo(BigDecimal.ZERO) == 0) {
          return PercentageResult.Error("Denominator (Y) cannot be zero")
        }
        val result = inputA.divide(inputB, MC).multiply(HUNDRED, MC)
        val formatted = NumberFormatter.format(result, precision = precision) + "%"
        PercentageResult.Success(
          value = result,
          formatted = formatted,
          summary = "${NumberFormatter.format(inputA)} is $formatted of ${NumberFormatter.format(inputB)}",
        )
      }
      PercentageMode.INCREASE -> {
        val result = inputA.multiply(BigDecimal.ONE.add(inputB.divide(HUNDRED, MC), MC), MC)
        val formatted = NumberFormatter.format(result, precision = precision)
        PercentageResult.Success(
          value = result,
          formatted = formatted,
          summary = "${NumberFormatter.format(inputA)} + ${NumberFormatter.format(inputB)}% = $formatted",
        )
      }
      PercentageMode.DECREASE -> {
        val result = inputA.multiply(BigDecimal.ONE.subtract(inputB.divide(HUNDRED, MC), MC), MC)
        val formatted = NumberFormatter.format(result, precision = precision)
        PercentageResult.Success(
          value = result,
          formatted = formatted,
          summary = "${NumberFormatter.format(inputA)} − ${NumberFormatter.format(inputB)}% = $formatted",
        )
      }
    }
  }
}

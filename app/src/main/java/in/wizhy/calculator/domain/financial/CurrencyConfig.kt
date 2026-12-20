package `in`.wizhy.calculator.domain.financial

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Display-only currency configuration for V1 (live exchange rates excluded).
 * INR (₹) is the approved default currency with Indian number grouping.
 */
enum class CurrencyOption(
  val code: String,
  val symbol: String,
  val useIndianGrouping: Boolean,
) {
  INR("INR", "₹", true),
  USD("USD", "$", false),
  EUR("EUR", "€", false),
  GBP("GBP", "£", false),
}

object CurrencyFormatter {
  fun format(
    amount: BigDecimal,
    currency: CurrencyOption = CurrencyOption.INR,
    decimalPlaces: Int = 2,
    useGrouping: Boolean = true,
  ): String {
    val scaled = amount.setScale(decimalPlaces, RoundingMode.HALF_UP)
    val isNegative = scaled < BigDecimal.ZERO
    val absVal = scaled.abs()
    val plain = absVal.toPlainString()
    val parts = plain.split('.')
    val intPart = parts[0]
    val fracPart = parts.getOrNull(1)

    val groupedInt =
      if (!useGrouping) {
        intPart
      } else if (currency.useIndianGrouping) {
        groupIndian(intPart)
      } else {
        groupWestern(intPart)
      }

    // Omit trailing .00 for clean whole currency amounts when decimalPlaces == 2
    val formattedNumber =
      if (fracPart != null && fracPart.any { it != '0' }) {
        "$groupedInt.$fracPart"
      } else {
        groupedInt
      }

    return if (isNegative) "-${currency.symbol}$formattedNumber" else "${currency.symbol}$formattedNumber"
  }

  private fun groupIndian(digits: String): String {
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)
    val pairs = remaining.reversed().chunked(2).joinToString(",").reversed()
    return "$pairs,$lastThree"
  }

  private fun groupWestern(digits: String): String {
    if (digits.length <= 3) return digits
    return digits.reversed().chunked(3).joinToString(",").reversed()
  }
}

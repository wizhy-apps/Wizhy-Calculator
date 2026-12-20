package `in`.wizhy.calculator.domain.math

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Pure-Kotlin number formatter preserving full internal precision while
 * formatting display output cleanly (stripping trailing zeros, handling -0,
 * and switching to scientific notation for extreme magnitudes).
 */
object NumberFormatter {
  private const val MAX_PLAIN_INTEGER_DIGITS = 12
  private const val MIN_PLAIN_THRESHOLD = "0.00000001"
  private const val DEFAULT_AUTO_SCALE = 10

  fun format(
    value: BigDecimal,
    precision: Int? = null,
    useGrouping: Boolean = false,
  ): String {
    val normalized =
      if (value.compareTo(BigDecimal.ZERO) == 0) {
        BigDecimal.ZERO
      } else {
        value.stripTrailingZeros()
      }

    if (normalized.compareTo(BigDecimal.ZERO) == 0) {
      return if (precision != null && precision > 0) {
        "0." + "0".repeat(precision)
      } else {
        "0"
      }
    }

    val absVal = normalized.abs()
    val integerDigits = normalized.precision() - normalized.scale()
    val useScientific =
      integerDigits > MAX_PLAIN_INTEGER_DIGITS ||
        absVal < BigDecimal(MIN_PLAIN_THRESHOLD)

    if (useScientific) {
      val sciPattern =
        if (precision != null && precision >= 0) {
          "0." + "#".repeat(precision.coerceAtMost(10)) + "E0"
        } else {
          "0.########E0"
        }
      val df = DecimalFormat(sciPattern, DecimalFormatSymbols(Locale.US))
      return df.format(normalized)
    }

    val rounded =
      if (precision != null && precision >= 0) {
        normalized.setScale(precision, RoundingMode.HALF_UP)
      } else {
        normalized.setScale(DEFAULT_AUTO_SCALE, RoundingMode.HALF_UP).stripTrailingZeros()
      }

    val finalVal = if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded

    if (!useGrouping) {
      return finalVal.toPlainString()
    }

    val symbols = DecimalFormatSymbols(Locale.US)
    val pattern =
      if (precision != null && precision > 0) {
        "#,##0." + "0".repeat(precision)
      } else {
        "#,##0." + "#".repeat(DEFAULT_AUTO_SCALE)
      }
    return DecimalFormat(pattern, symbols).format(finalVal)
  }
}

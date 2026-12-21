package `in`.wizhy.calculator.domain.converter

import java.math.BigInteger

enum class NumberBase(
  val radix: Int,
  val displayName: String,
  val shortCode: String,
) {
  BIN(2, "Binary", "BIN"),
  OCT(8, "Octal", "OCT"),
  DEC(10, "Decimal", "DEC"),
  HEX(16, "Hexadecimal", "HEX"),
}

sealed interface NumberSystemResult {
  data class Success(val formatted: String) : NumberSystemResult

  data class Error(val message: String) : NumberSystemResult
}

/**
 * Pure-Kotlin exact arbitrary-precision integer base converter (BIN, OCT, DEC, HEX).
 */
object NumberSystemEngine {
  fun isCharAllowed(ch: Char, base: NumberBase): Boolean {
    val upper = ch.uppercaseChar()
    return when (base) {
      NumberBase.BIN -> upper == '0' || upper == '1'
      NumberBase.OCT -> upper in '0'..'7'
      NumberBase.DEC -> upper in '0'..'9'
      NumberBase.HEX -> upper in '0'..'9' || upper in 'A'..'F'
    }
  }

  fun convert(
    rawInput: String,
    from: NumberBase,
    to: NumberBase,
  ): NumberSystemResult {
    val cleaned = rawInput.trim().uppercase()
    if (cleaned.isEmpty()) return NumberSystemResult.Success("0")
    if (cleaned == "-") return NumberSystemResult.Success("-")

    return try {
      val value = BigInteger(cleaned, from.radix)
      NumberSystemResult.Success(value.toString(to.radix).uppercase())
    } catch (_: NumberFormatException) {
      NumberSystemResult.Error("Invalid ${from.shortCode} value")
    }
  }
}

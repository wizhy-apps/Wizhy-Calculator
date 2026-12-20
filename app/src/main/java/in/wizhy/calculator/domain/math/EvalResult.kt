package `in`.wizhy.calculator.domain.math

import java.math.BigDecimal

/**
 * Deterministic evaluation outcome from the Wizhy MathEngine.
 */
sealed interface EvalResult {
  data class Success(val value: BigDecimal, val formatted: String) : EvalResult

  data class Error(val message: String) : EvalResult
}

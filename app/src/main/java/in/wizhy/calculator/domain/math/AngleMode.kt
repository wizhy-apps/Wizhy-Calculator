package `in`.wizhy.calculator.domain.math

/**
 * Angle unit for trigonometric and inverse trigonometric functions.
 * DEG is the approved V1 default.
 */
enum class AngleMode(val label: String) {
  DEG("DEG"),
  RAD("RAD"),
}

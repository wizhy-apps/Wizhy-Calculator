package `in`.wizhy.calculator.ui.calculator

import androidx.compose.runtime.Immutable
import `in`.wizhy.calculator.domain.math.AngleMode

@Immutable
data class CalculatorUiState(
  val expression: String = "",
  val cursorPosition: Int = 0,
  val resultDisplay: String = "0",
  val previewResult: String = "",
  val errorMessage: String? = null,
  val isJustEvaluated: Boolean = false,
  val lastExactResult: String? = null,
  val isScientificExpanded: Boolean = false,
  val isInverseSci: Boolean = false,
  val angleMode: AngleMode = AngleMode.DEG,
  val memoryValue: String? = null,
  val precision: Int? = null,
  val thousandsSeparators: Boolean = false,
  val hapticEnabled: Boolean = true,
  val keyGlowEnabled: Boolean = true,
)

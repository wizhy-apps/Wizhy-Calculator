package `in`.wizhy.calculator.ui.converter

import androidx.compose.runtime.Immutable
import `in`.wizhy.calculator.domain.converter.CurrencyEngine
import `in`.wizhy.calculator.domain.converter.CurrencyItem
import `in`.wizhy.calculator.domain.converter.NumberBase
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.domain.converter.UnitConverterEngine
import `in`.wizhy.calculator.domain.converter.UnitDef

enum class ConverterMode {
  UNITS,
  CURRENCY,
  NUMBER_SYSTEM,
}

@Immutable
data class ConverterUiState(
  val mode: ConverterMode = ConverterMode.UNITS,
  val category: UnitCategory = UnitCategory.LENGTH,
  val availableUnits: List<UnitDef> = UnitConverterEngine.unitsFor(UnitCategory.LENGTH),
  val sourceUnit: UnitDef = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "m" },
  val targetUnit: UnitDef = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "mi" },
  val currencyFrom: CurrencyItem = CurrencyEngine.findByCode("USD"),
  val currencyTo: CurrencyItem = CurrencyEngine.findByCode("INR"),
  val baseFrom: NumberBase = NumberBase.BIN,
  val baseTo: NumberBase = NumberBase.DEC,
  val isSourceActive: Boolean = true,
  val inputText: String = "1",
  val precision: Int? = null, // null = Automatic
  val thousandsSeparators: Boolean = false,
  val keyGlowEnabled: Boolean = true,
  val hapticEnabled: Boolean = true,
  val resultText: String = "0.0006213712",
  val summaryText: String = "1 m = 0.0006213712 mi",
  val errorMessage: String? = null,
)

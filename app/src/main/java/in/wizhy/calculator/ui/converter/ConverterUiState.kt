package `in`.wizhy.calculator.ui.converter

import androidx.compose.runtime.Immutable
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.domain.converter.UnitConverterEngine
import `in`.wizhy.calculator.domain.converter.UnitDef

@Immutable
data class ConverterUiState(
  val category: UnitCategory = UnitCategory.LENGTH,
  val availableUnits: List<UnitDef> = UnitConverterEngine.unitsFor(UnitCategory.LENGTH),
  val sourceUnit: UnitDef = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)[3], // km
  val targetUnit: UnitDef = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)[2], // m
  val inputText: String = "1",
  val precision: Int? = null, // null = Automatic
  val thousandsSeparators: Boolean = false,
  val resultText: String = "1000",
  val summaryText: String = "1 km = 1000 m",
  val errorMessage: String? = null,
)

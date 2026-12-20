package `in`.wizhy.calculator.ui.tools

import androidx.compose.runtime.Immutable
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.financial.DurationUnit
import `in`.wizhy.calculator.domain.percentage.PercentageMode

enum class ToolTab(val label: String) {
  PERCENTAGE("Percentage"),
  DISCOUNT("Discount"),
  TIP("Tip & Split"),
  PROFIT_LOSS("Profit / Loss"),
  SIMPLE_INTEREST("Simple Interest"),
  EMI("EMI"),
}

@Immutable
data class ToolResultLine(
  val label: String,
  val value: String,
  val isHighlight: Boolean = false,
)

@Immutable
data class ToolsUiState(
  val selectedTab: ToolTab = ToolTab.PERCENTAGE,
  val currency: CurrencyOption = CurrencyOption.INR,
  val thousandsSeparators: Boolean = true,
  // Percentage
  val percentageMode: PercentageMode = PercentageMode.PERCENT_OF,
  val pctInputA: String = "20",
  val pctInputB: String = "500",
  // Discount
  val discountPrice: String = "1000",
  val discountPercent: String = "20",
  // Tip
  val tipBill: String = "1000",
  val tipPercent: String = "10",
  val tipPeople: String = "1",
  // Profit / Loss
  val costPrice: String = "500",
  val sellingPrice: String = "650",
  // Simple Interest
  val siPrincipal: String = "10000",
  val siRate: String = "10",
  val siDuration: String = "2",
  val siUnit: DurationUnit = DurationUnit.YEARS,
  // EMI
  val emiPrincipal: String = "500000",
  val emiRate: String = "8.5",
  val emiTenure: String = "5",
  val emiUnit: DurationUnit = DurationUnit.YEARS,
  // Computed Output
  val resultLines: List<ToolResultLine> = emptyList(),
  val summaryText: String = "",
  val errorMessage: String? = null,
)

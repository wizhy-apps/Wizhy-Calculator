package `in`.wizhy.calculator.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.repository.HistoryRepository
import `in`.wizhy.calculator.domain.financial.DurationUnit
import `in`.wizhy.calculator.domain.financial.FinancialEngine
import `in`.wizhy.calculator.domain.financial.FinancialResult
import `in`.wizhy.calculator.domain.percentage.PercentageEngine
import `in`.wizhy.calculator.domain.percentage.PercentageMode
import `in`.wizhy.calculator.domain.percentage.PercentageResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

class ToolsViewModel(
  private val historyRepository: HistoryRepository? = null,
  private val preferencesRepository: PreferencesRepository? = null,
) : ViewModel() {
  private val _uiState = MutableStateFlow(recalculate(ToolsUiState()))
  val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

  init {
    preferencesRepository?.let { repo ->
      viewModelScope.launch {
        repo.preferences.collect { prefs ->
          _uiState.update { state ->
            recalculate(state.copy(currency = prefs.currency))
          }
        }
      }
    }
  }

  fun selectTab(tab: ToolTab) {
    _uiState.update { recalculate(it.copy(selectedTab = tab)) }
  }

  fun selectPercentageMode(mode: PercentageMode) {
    _uiState.update { recalculate(it.copy(percentageMode = mode)) }
  }

  fun updatePctInputs(a: String, b: String) {
    _uiState.update { recalculate(it.copy(pctInputA = a, pctInputB = b)) }
  }

  fun updateDiscountInputs(price: String, percent: String) {
    _uiState.update { recalculate(it.copy(discountPrice = price, discountPercent = percent)) }
  }

  fun updateTipInputs(bill: String, percent: String, people: String) {
    _uiState.update {
      recalculate(it.copy(tipBill = bill, tipPercent = percent, tipPeople = people))
    }
  }

  fun updateProfitLossInputs(cp: String, sp: String) {
    _uiState.update { recalculate(it.copy(costPrice = cp, sellingPrice = sp)) }
  }

  fun updateSimpleInterestInputs(
    principal: String,
    rate: String,
    duration: String,
    unit: DurationUnit,
  ) {
    _uiState.update {
      recalculate(
        it.copy(siPrincipal = principal, siRate = rate, siDuration = duration, siUnit = unit),
      )
    }
  }

  fun updateEmiInputs(
    principal: String,
    rate: String,
    tenure: String,
    unit: DurationUnit,
  ) {
    _uiState.update {
      recalculate(
        it.copy(emiPrincipal = principal, emiRate = rate, emiTenure = tenure, emiUnit = unit),
      )
    }
  }

  fun saveToHistory(): Boolean {
    val state = _uiState.value
    if (state.errorMessage != null || state.summaryText.isBlank() || state.resultLines.isEmpty()) {
      return false
    }
    val type =
      if (state.selectedTab == ToolTab.PERCENTAGE) CalculationType.PERCENTAGE
      else CalculationType.FINANCIAL
    val highlight = state.resultLines.firstOrNull { it.isHighlight }?.value ?: state.summaryText
    historyRepository?.let { repo ->
      viewModelScope.launch {
        repo.record(
          type = type,
          expression = "${state.selectedTab.label}: ${state.summaryText}",
          result = highlight,
          metadata = state.currency.code,
        )
      }
      return true
    }
    return false
  }

  private fun parseBD(raw: String): BigDecimal? = raw.trim().toBigDecimalOrNull()

  private fun recalculate(state: ToolsUiState): ToolsUiState {
    return when (state.selectedTab) {
      ToolTab.PERCENTAGE -> {
        val a = parseBD(state.pctInputA)
        val b = parseBD(state.pctInputB)
        if (a == null || b == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = PercentageEngine.calculate(state.percentageMode, a, b)) {
          is PercentageResult.Success ->
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine("Result", res.formatted, isHighlight = true),
                  ToolResultLine("Calculation", res.summary),
                ),
              summaryText = res.summary,
              errorMessage = null,
            )
          is PercentageResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }

      ToolTab.DISCOUNT -> {
        val price = parseBD(state.discountPrice)
        val pct = parseBD(state.discountPercent)
        if (price == null || pct == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = FinancialEngine.calculateDiscount(price, pct, state.currency)) {
          is FinancialResult.Success ->
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine("Final Price", res.data.formattedFinalPrice, isHighlight = true),
                  ToolResultLine("You Save", res.data.formattedDiscount),
                ),
              summaryText =
                "Discount: Final Price ${res.data.formattedFinalPrice} (Saved ${res.data.formattedDiscount})",
              errorMessage = null,
            )
          is FinancialResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }

      ToolTab.TIP -> {
        val bill = parseBD(state.tipBill)
        val pct = parseBD(state.tipPercent)
        val people = state.tipPeople.trim().toIntOrNull()
        if (bill == null || pct == null || people == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = FinancialEngine.calculateTip(bill, pct, people, state.currency)) {
          is FinancialResult.Success ->
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine("Per Person", res.data.formattedPerPerson, isHighlight = true),
                  ToolResultLine("Tip Amount", res.data.formattedTip),
                  ToolResultLine("Total Bill", res.data.formattedTotal),
                ),
              summaryText =
                "Tip: ${res.data.formattedTip}, Total: ${res.data.formattedTotal}, Per Person: ${res.data.formattedPerPerson}",
              errorMessage = null,
            )
          is FinancialResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }

      ToolTab.PROFIT_LOSS -> {
        val cp = parseBD(state.costPrice)
        val sp = parseBD(state.sellingPrice)
        if (cp == null || sp == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = FinancialEngine.calculateProfitLoss(cp, sp, state.currency)) {
          is FinancialResult.Success -> {
            val statusLabel =
              when {
                res.data.isBreakEven -> "Break-even"
                res.data.isProfit -> "Profit"
                else -> "Loss"
              }
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine(statusLabel, res.data.formattedAmount, isHighlight = true),
                  ToolResultLine("$statusLabel %", res.data.formattedPercentage),
                ),
              summaryText = "$statusLabel: ${res.data.formattedAmount} (${res.data.formattedPercentage})",
              errorMessage = null,
            )
          }
          is FinancialResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }

      ToolTab.SIMPLE_INTEREST -> {
        val p = parseBD(state.siPrincipal)
        val r = parseBD(state.siRate)
        val d = parseBD(state.siDuration)
        if (p == null || r == null || d == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = FinancialEngine.calculateSimpleInterest(p, r, d, state.siUnit, state.currency)) {
          is FinancialResult.Success ->
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine("Simple Interest", res.data.formattedInterest, isHighlight = true),
                  ToolResultLine("Total Amount", res.data.formattedTotal),
                ),
              summaryText =
                "Simple Interest: ${res.data.formattedInterest}, Total: ${res.data.formattedTotal}",
              errorMessage = null,
            )
          is FinancialResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }

      ToolTab.EMI -> {
        val p = parseBD(state.emiPrincipal)
        val r = parseBD(state.emiRate)
        val t = state.emiTenure.trim().toIntOrNull()
        if (p == null || r == null || t == null) {
          return state.copy(resultLines = emptyList(), summaryText = "", errorMessage = "Enter valid numbers")
        }
        when (val res = FinancialEngine.calculateEmi(p, r, t, state.emiUnit, state.currency)) {
          is FinancialResult.Success ->
            state.copy(
              resultLines =
                listOf(
                  ToolResultLine("Monthly EMI", res.data.formattedEmi, isHighlight = true),
                  ToolResultLine("Total Interest", res.data.formattedTotalInterest),
                  ToolResultLine("Total Repayment", res.data.formattedTotalRepayment),
                ),
              summaryText =
                "Monthly EMI: ${res.data.formattedEmi}, Total Interest: ${res.data.formattedTotalInterest}, Total Repayment: ${res.data.formattedTotalRepayment}",
              errorMessage = null,
            )
          is FinancialResult.Error ->
            state.copy(resultLines = emptyList(), summaryText = "", errorMessage = res.message)
        }
      }
    }
  }

  companion object {
    fun provideFactory(
      historyRepository: HistoryRepository,
      preferencesRepository: PreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ToolsViewModel(historyRepository, preferencesRepository) as T
        }
      }
  }
}

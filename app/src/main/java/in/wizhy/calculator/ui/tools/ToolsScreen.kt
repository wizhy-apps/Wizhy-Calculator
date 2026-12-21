package `in`.wizhy.calculator.ui.tools

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.ads.AdBannerSlot
import `in`.wizhy.calculator.ads.AdPlacement
import `in`.wizhy.calculator.domain.financial.DurationUnit
import `in`.wizhy.calculator.domain.percentage.PercentageMode
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

@Composable
fun ToolsScreen(
  viewModel: ToolsViewModel,
  onBack: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun copySummary() {
    if (state.summaryText.isBlank()) return
    clipboardManager.setText(AnnotatedString(state.summaryText))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar("Copied summary")
    }
  }

  fun shareSummary() {
    if (state.summaryText.isBlank()) return
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, state.summaryText)
      }
    context.startActivity(Intent.createChooser(intent, "Share Calculation"))
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      // Top Bar: ← Tool title
      Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Text(
          text = state.selectedTab.label,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(start = 4.dp),
        )
      }

      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ToolTab.entries.forEach { tab ->
            FilterChip(
              selected = state.selectedTab == tab,
              onClick = { viewModel.selectTab(tab) },
              border = null,
              label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = WizhyTheme.colors.cardSurface,
                  labelColor = MaterialTheme.colorScheme.onSurface,
                  selectedContainerColor = WizhyTheme.colors.accent,
                  selectedLabelColor = WizhyTheme.colors.equalsKeyContent,
                ),
            )
          }
        }

        when (state.selectedTab) {
          ToolTab.PERCENTAGE -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PercentageMode.entries.forEach { mode ->
                FilterChip(
                  selected = state.percentageMode == mode,
                  onClick = { viewModel.selectPercentageMode(mode) },
                  border = null,
                  label = { Text(mode.title, style = MaterialTheme.typography.labelMedium) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = WizhyTheme.colors.cardSurface,
                      labelColor = MaterialTheme.colorScheme.onSurface,
                      selectedContainerColor = WizhyTheme.colors.accent,
                      selectedLabelColor = WizhyTheme.colors.equalsKeyContent,
                    ),
                )
              }
            }
            ToolNumberField(
              value = state.pctInputA,
              onValueChange = { viewModel.updatePctInputs(it, state.pctInputB) },
              label = state.percentageMode.xLabel,
            )
            ToolNumberField(
              value = state.pctInputB,
              onValueChange = { viewModel.updatePctInputs(state.pctInputA, it) },
              label = state.percentageMode.yLabel,
            )
          }

          ToolTab.DISCOUNT -> {
            ToolNumberField(
              value = state.discountPrice,
              onValueChange = { viewModel.updateDiscountInputs(it, state.discountPercent) },
              label = "Original Price (${state.currency.symbol})",
            )
            ToolNumberField(
              value = state.discountPercent,
              onValueChange = { viewModel.updateDiscountInputs(state.discountPrice, it) },
              label = "Discount (%)",
            )
          }

          ToolTab.TIP -> {
            ToolNumberField(
              value = state.tipBill,
              onValueChange = { viewModel.updateTipInputs(it, state.tipPercent, state.tipPeople) },
              label = "Bill Amount (${state.currency.symbol})",
            )
            ToolNumberField(
              value = state.tipPercent,
              onValueChange = { viewModel.updateTipInputs(state.tipBill, it, state.tipPeople) },
              label = "Tip (%)",
            )
            ToolNumberField(
              value = state.tipPeople,
              onValueChange = { viewModel.updateTipInputs(state.tipBill, state.tipPercent, it) },
              label = "Number of People",
              isInteger = true,
            )
          }

          ToolTab.PROFIT_LOSS -> {
            ToolNumberField(
              value = state.costPrice,
              onValueChange = { viewModel.updateProfitLossInputs(it, state.sellingPrice) },
              label = "Cost Price (${state.currency.symbol})",
            )
            ToolNumberField(
              value = state.sellingPrice,
              onValueChange = { viewModel.updateProfitLossInputs(state.costPrice, it) },
              label = "Selling Price (${state.currency.symbol})",
            )
          }

          ToolTab.SIMPLE_INTEREST -> {
            ToolNumberField(
              value = state.siPrincipal,
              onValueChange = {
                viewModel.updateSimpleInterestInputs(it, state.siRate, state.siDuration, state.siUnit)
              },
              label = "Principal (${state.currency.symbol})",
            )
            ToolNumberField(
              value = state.siRate,
              onValueChange = {
                viewModel.updateSimpleInterestInputs(state.siPrincipal, it, state.siDuration, state.siUnit)
              },
              label = "Annual Rate (%)",
            )
            ToolNumberField(
              value = state.siDuration,
              onValueChange = {
                viewModel.updateSimpleInterestInputs(state.siPrincipal, state.siRate, it, state.siUnit)
              },
              label = "Duration (${state.siUnit.label})",
            )
            DurationUnitSelector(
              selected = state.siUnit,
              onSelect = {
                viewModel.updateSimpleInterestInputs(state.siPrincipal, state.siRate, state.siDuration, it)
              },
            )
          }

          ToolTab.EMI -> {
            ToolNumberField(
              value = state.emiPrincipal,
              onValueChange = {
                viewModel.updateEmiInputs(it, state.emiRate, state.emiTenure, state.emiUnit)
              },
              label = "Loan Amount (${state.currency.symbol})",
            )
            ToolNumberField(
              value = state.emiRate,
              onValueChange = {
                viewModel.updateEmiInputs(state.emiPrincipal, it, state.emiTenure, state.emiUnit)
              },
              label = "Annual Interest Rate (%)",
            )
            ToolNumberField(
              value = state.emiTenure,
              onValueChange = {
                viewModel.updateEmiInputs(state.emiPrincipal, state.emiRate, it, state.emiUnit)
              },
              label = "Tenure (${state.emiUnit.label})",
              isInteger = true,
            )
            DurationUnitSelector(
              selected = state.emiUnit,
              onSelect = {
                viewModel.updateEmiInputs(state.emiPrincipal, state.emiRate, state.emiTenure, it)
              },
            )
          }
        }

        if (state.errorMessage != null) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WizhyTheme.colors.cardSurface)
                .padding(16.dp),
          ) {
            Text(
              text = state.errorMessage!!,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
            )
          }
        } else if (state.resultLines.isNotEmpty()) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WizhyTheme.colors.cardSurface)
                .padding(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Summary",
                style = MaterialTheme.typography.titleMedium,
                color = WizhyTheme.colors.accent,
              )
              Row {
                IconButton(
                  onClick = {
                    if (viewModel.saveToHistory()) {
                      scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("Saved to history")
                      }
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save to history",
                    tint = WizhyTheme.colors.accent,
                  )
                }
                IconButton(onClick = ::copySummary) {
                  Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy summary",
                    tint = WizhyTheme.colors.accent,
                  )
                }
                IconButton(onClick = ::shareSummary) {
                  Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share summary",
                    tint = WizhyTheme.colors.accent,
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            state.resultLines.forEachIndexed { index, line ->
              if (index > 0) {
                HorizontalDivider(
                  modifier = Modifier.padding(vertical = 8.dp),
                  color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = line.label,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = line.value,
                  style =
                    if (line.isHighlight) MaterialTheme.typography.headlineMedium
                    else MaterialTheme.typography.titleMedium,
                  fontWeight = if (line.isHighlight) FontWeight.Bold else FontWeight.SemiBold,
                  color =
                    if (line.isHighlight) WizhyTheme.colors.accent
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      AdBannerSlot(placement = AdPlacement.CONVERTER_BOTTOM)
    }
  }
}

@Composable
private fun ToolNumberField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  isInteger: Boolean = false,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    shape = RoundedCornerShape(14.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = WizhyTheme.colors.cardSurface,
        unfocusedContainerColor = WizhyTheme.colors.cardSurface,
        focusedBorderColor = WizhyTheme.colors.accent,
        unfocusedBorderColor = WizhyTheme.colors.cardSurface,
        focusedLabelColor = WizhyTheme.colors.accent,
        cursorColor = WizhyTheme.colors.accent,
      ),
    keyboardOptions =
      KeyboardOptions(
        keyboardType = if (isInteger) KeyboardType.Number else KeyboardType.Decimal,
      ),
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun DurationUnitSelector(
  selected: DurationUnit,
  onSelect: (DurationUnit) -> Unit,
) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    DurationUnit.entries.forEach { unit ->
      FilterChip(
        selected = selected == unit,
        onClick = { onSelect(unit) },
        border = null,
        label = { Text(unit.label) },
        colors =
          FilterChipDefaults.filterChipColors(
            containerColor = WizhyTheme.colors.cardSurface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = WizhyTheme.colors.accent,
            selectedLabelColor = WizhyTheme.colors.equalsKeyContent,
          ),
      )
    }
  }
}

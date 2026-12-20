package `in`.wizhy.calculator.ui.converter

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.domain.converter.UnitDef
import `in`.wizhy.calculator.ui.components.WizhyGlassCard
import `in`.wizhy.calculator.ui.components.WizhyScreenHeader
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

private enum class UnitPickerTarget {
  SOURCE,
  TARGET,
}

@Composable
fun ConverterScreen(
  viewModel: ConverterViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var pickerTarget by remember { mutableStateOf<UnitPickerTarget?>(null) }

  fun copyResult() {
    if (state.summaryText.isBlank()) return
    clipboardManager.setText(AnnotatedString(state.resultText))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar("Copied: ${state.resultText}")
    }
  }

  fun shareResult() {
    if (state.summaryText.isBlank()) return
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, state.summaryText)
      }
    context.startActivity(Intent.createChooser(intent, "Share Conversion"))
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(WizhyDimens.SpaceLg),
      verticalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceMd),
    ) {
      WizhyScreenHeader(
        title = "Unit Converter",
        subtitle = "13 offline categories • ${state.category.displayName}",
      )

      // 13-Category Selector
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm),
      ) {
        UnitCategory.entries.forEach { category ->
          FilterChip(
            selected = state.category == category,
            onClick = { viewModel.selectCategory(category) },
            label = { Text(category.displayName, style = MaterialTheme.typography.labelLarge) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
          )
        }
      }

      // Source Value Input
      OutlinedTextField(
        value = state.inputText,
        onValueChange = viewModel::updateInput,
        label = { Text("Value (${state.sourceUnit.symbol})") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        trailingIcon = {
          Row {
            if (state.category == UnitCategory.TEMPERATURE) {
              TextButton(
                onClick = {
                  val cur = state.inputText
                  val toggled =
                    if (cur.startsWith("-")) cur.drop(1)
                    else if (cur.isEmpty()) "-"
                    else "-$cur"
                  viewModel.updateInput(toggled)
                },
              ) {
                Text("±", style = MaterialTheme.typography.titleMedium)
              }
            }
            if (state.inputText.isNotEmpty()) {
              IconButton(onClick = viewModel::clearInput) {
                Icon(Icons.Outlined.Clear, contentDescription = "Clear input")
              }
            }
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )

      // Source & Target Unit Selectors + Swap
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm),
      ) {
        OutlinedButton(
          onClick = { pickerTarget = UnitPickerTarget.SOURCE },
          modifier = Modifier.weight(1f).heightIn(min = WizhyDimens.MinTouchTarget),
        ) {
          Text("${state.sourceUnit.name} (${state.sourceUnit.symbol})", maxLines = 1)
        }

        FilledTonalIconButton(onClick = viewModel::swapUnits) {
          Icon(Icons.Outlined.SwapVert, contentDescription = "Swap units")
        }

        OutlinedButton(
          onClick = { pickerTarget = UnitPickerTarget.TARGET },
          modifier = Modifier.weight(1f).heightIn(min = WizhyDimens.MinTouchTarget),
        ) {
          Text("${state.targetUnit.name} (${state.targetUnit.symbol})", maxLines = 1)
        }
      }

      // Precision Selector
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Precision:",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(end = WizhyDimens.SpaceXs),
        )
        listOf(null to "Auto", 2 to "2", 4 to "4", 6 to "6", 8 to "8").forEach { (prec, label) ->
          FilterChip(
            selected = state.precision == prec,
            onClick = { viewModel.setPrecision(prec) },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      // Result Card
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${state.targetUnit.name} (${state.targetUnit.symbol})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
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
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            IconButton(onClick = ::copyResult) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy conversion result",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            IconButton(onClick = ::shareResult) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = "Share conversion result",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        if (state.errorMessage != null) {
          Text(
            text = state.errorMessage!!,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
          )
        } else {
          Text(
            text = state.resultText,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (state.summaryText.isNotBlank()) {
            Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
            Text(
              text = state.summaryText,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (pickerTarget != null) {
    UnitPickerDialog(
      title =
        if (pickerTarget == UnitPickerTarget.SOURCE) "Select Source Unit" else "Select Target Unit",
      units = state.availableUnits,
      onSelect = { selected ->
        if (pickerTarget == UnitPickerTarget.SOURCE) {
          viewModel.selectSourceUnit(selected)
        } else {
          viewModel.selectTargetUnit(selected)
        }
        pickerTarget = null
      },
      onDismiss = { pickerTarget = null },
    )
  }
}

@Composable
private fun UnitPickerDialog(
  title: String,
  units: List<UnitDef>,
  onSelect: (UnitDef) -> Unit,
  onDismiss: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(query, units) {
      if (query.isBlank()) units
      else units.filter {
        it.name.contains(query, ignoreCase = true) || it.symbol.contains(query, ignoreCase = true)
      }
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Search unit") },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceSm))
        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
          items(filtered, key = { it.id }) { unit ->
            ListItem(
              headlineContent = { Text(unit.name) },
              trailingContent = {
                Text(
                  text = unit.symbol,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              },
              modifier = Modifier.clickable { onSelect(unit) },
            )
            HorizontalDivider(color = WizhyTheme.colors.border)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

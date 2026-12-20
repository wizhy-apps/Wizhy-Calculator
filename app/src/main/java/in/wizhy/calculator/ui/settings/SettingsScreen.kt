package `in`.wizhy.calculator.ui.settings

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.BuildConfig
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.components.WizhyGlassCard
import `in`.wizhy.calculator.ui.components.WizhyScreenHeader
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  modifier: Modifier = Modifier,
) {
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showClearHistoryDialog by remember { mutableStateOf(false) }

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
        title = "Settings",
        subtitle = "Appearance, precision, and offline preferences",
      )

      // Appearance
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm),
        ) {
          ThemeMode.entries.forEach { mode ->
            FilterChip(
              selected = prefs.themeMode == mode,
              onClick = { viewModel.setThemeMode(mode) },
              label = { Text(mode.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
          }
        }
      }

      // Display Precision
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Display Precision", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        Text(
          text = "Internal calculation precision is always preserved.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceSm))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs),
        ) {
          listOf(null to "Auto", 2 to "2", 4 to "4", 6 to "6", 8 to "8", 10 to "10").forEach {
            (prec, label) ->
            FilterChip(
              selected = prefs.precision == prec,
              onClick = { viewModel.setPrecision(prec) },
              label = { Text(label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
          }
        }
      }

      // Default Angle Mode
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Default Scientific Angle Mode", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        Row(horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm)) {
          AngleMode.entries.forEach { mode ->
            FilterChip(
              selected = prefs.defaultAngleMode == mode,
              onClick = { viewModel.setDefaultAngleMode(mode) },
              label = { Text(mode.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
          }
        }
      }

      // Financial Display Currency
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Financial Display Currency", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        Text(
          text = "Display & grouping format only (offline V1; no live FX).",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceSm))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs),
        ) {
          CurrencyOption.entries.forEach { currency ->
            FilterChip(
              selected = prefs.currency == currency,
              onClick = { viewModel.setCurrency(currency) },
              label = { Text("${currency.code} (${currency.symbol})") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
          }
        }
      }

      // Toggles: Haptics & Thousands Separators
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Haptic Feedback", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Subtle tactile response on keypad taps",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(checked = prefs.hapticEnabled, onCheckedChange = viewModel::setHapticEnabled)
        }
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceMd))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Thousands Separators", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Format large calculator results with commas",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = prefs.thousandsSeparators,
            onCheckedChange = viewModel::setThousandsSeparators,
          )
        }
      }

      // Clear History
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Calculation History", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        OutlinedButton(
          onClick = { showClearHistoryDialog = true },
          colors =
            ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Clear All History")
        }
      }

      // About & Privacy
      WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("About & Privacy", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
        Text(
          text =
            "Wizhy Calculator v${BuildConfig.VERSION_NAME} by Wizhy Studio\n" +
              "• 100% offline-first (no Internet permission, no accounts, no ads, no tracking)\n" +
              "• All calculation history and preferences remain strictly on this device.\n" +
              "• Default currency: INR (₹) • Default angle: DEG",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }

  if (showClearHistoryDialog) {
    AlertDialog(
      onDismissRequest = { showClearHistoryDialog = false },
      title = { Text("Clear all history?") },
      text = { Text("All saved calculations will be permanently deleted from this device.") },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearHistory()
            showClearHistoryDialog = false
            scope.launch { snackbarHostState.showSnackbar("History cleared") }
          },
        ) {
          Text("Clear All", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
      },
    )
  }
}

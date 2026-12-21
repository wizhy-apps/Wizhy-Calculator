package `in`.wizhy.calculator.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.BuildConfig
import `in`.wizhy.calculator.ads.AdBannerSlot
import `in`.wizhy.calculator.ads.AdPlacement
import `in`.wizhy.calculator.domain.financial.CurrencyOption
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.theme.LightThemePalette
import `in`.wizhy.calculator.ui.theme.ThemeMode
import `in`.wizhy.calculator.ui.theme.WizhyAccentTheme
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

/**
 * Reference-matched frameless Settings screen matching the dark obsidian aesthetic.
 */
@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  onBack: () -> Unit = {},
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
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      // Top bar: ← Settings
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
          text = "Settings",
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
        // Appearance + Extensible Color Pack slot
        SettingsSectionCard {
          Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
          Spacer(modifier = Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
              SettingsChip(
                label = mode.label,
                selected = prefs.themeMode == mode,
                onClick = { viewModel.setThemeMode(mode) },
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Light Theme Style",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LightThemePalette.entries.forEach { palette ->
              val selected = prefs.lightPalette == palette
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(20.dp))
                    .background(
                      if (selected) WizhyTheme.colors.accent.copy(alpha = 0.16f)
                      else WizhyTheme.colors.cardPressed,
                    )
                    .clickable {
                      viewModel.setLightPalette(palette)
                      if (prefs.themeMode == ThemeMode.DARK) {
                        viewModel.setThemeMode(ThemeMode.LIGHT)
                      }
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier.size(14.dp).clip(CircleShape).background(palette.topAreaBg),
                )
                Text(
                  text = palette.label,
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (selected) WizhyTheme.colors.accent
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Accent Color",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WizhyAccentTheme.entries.forEach { accent ->
              val selected = prefs.accentTheme == accent
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(20.dp))
                    .background(
                      if (selected) accent.primary.copy(alpha = 0.16f)
                      else WizhyTheme.colors.cardPressed,
                    )
                    .clickable { viewModel.setAccentTheme(accent) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier.size(14.dp).clip(CircleShape).background(accent.primary),
                )
                Text(
                  text = accent.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) accent.primary else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            Text(
              text = "More colors coming soon",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
          }
        }

        // Display Precision
        SettingsSectionCard {
          Text("Display Precision", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
          Text(
            text = "Auto keeps typed integers clean (no forced .00).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(null to "Auto", 2 to "2", 4 to "4", 6 to "6", 8 to "8", 10 to "10").forEach {
              (prec, label) ->
              SettingsChip(
                label = label,
                selected = prefs.precision == prec,
                onClick = { viewModel.setPrecision(prec) },
              )
            }
          }
        }

        // Default Angle Mode
        SettingsSectionCard {
          Text("Default Angle Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
          Spacer(modifier = Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AngleMode.entries.forEach { mode ->
              SettingsChip(
                label = mode.label,
                selected = prefs.defaultAngleMode == mode,
                onClick = { viewModel.setDefaultAngleMode(mode) },
              )
            }
          }
        }

        // Keypad & Feedback Toggles
        SettingsSectionCard {
          SettingsToggleRow(
            title = "Key Backlight Glow",
            subtitle = "Soft glowing trail when pressing keys",
            checked = prefs.keyGlowEnabled,
            onCheckedChange = viewModel::setKeyGlowEnabled,
          )
          SettingsDivider()
          SettingsToggleRow(
            title = "Haptic Feedback",
            subtitle = "Subtle vibration on keypad taps",
            checked = prefs.hapticEnabled,
            onCheckedChange = viewModel::setHapticEnabled,
          )
          SettingsDivider()
          SettingsToggleRow(
            title = "Thousands Separators",
            subtitle = "Format large results with commas",
            checked = prefs.thousandsSeparators,
            onCheckedChange = viewModel::setThousandsSeparators,
          )
        }

        // Financial Display Currency
        SettingsSectionCard {
          Text("Financial Currency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
          Text(
            text = "Offline display format for financial calculators.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CurrencyOption.entries.forEach { currency ->
              SettingsChip(
                label = "${currency.code} (${currency.symbol})",
                selected = prefs.currency == currency,
                onClick = { viewModel.setCurrency(currency) },
              )
            }
          }
        }

        // History Data Action
        SettingsSectionCard {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { showClearHistoryDialog = true }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Clear All History",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
              )
              Text(
                text = "Remove all saved calculations from this device",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // About & Privacy
        SettingsSectionCard {
          Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              "Wizhy Calculator v${BuildConfig.VERSION_NAME} by Wizhy Studio\n" +
                "All calculations and history stay strictly on your device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }

      // AdMob-ready bottom banner slot (0dp when disabled)
      AdBannerSlot(placement = AdPlacement.SETTINGS_BOTTOM)
    }
  }

  if (showClearHistoryDialog) {
    AlertDialog(
      onDismissRequest = { showClearHistoryDialog = false },
      containerColor = WizhyTheme.colors.cardSurface,
      title = { Text("Clear all history?", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Text(
          "All saved calculations will be permanently deleted from this device.",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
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
        TextButton(onClick = { showClearHistoryDialog = false }) {
          Text("Cancel", color = WizhyTheme.colors.accent)
        }
      },
    )
  }
}

@Composable
private fun SettingsSectionCard(content: @Composable ColumnScope.() -> Unit) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(WizhyTheme.colors.cardSurface)
        .padding(16.dp),
    content = content,
  )
}

@Composable
private fun SettingsChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    border = null,
    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
    colors =
      FilterChipDefaults.filterChipColors(
        containerColor = WizhyTheme.colors.cardPressed,
        labelColor = MaterialTheme.colorScheme.onSurface,
        selectedContainerColor = WizhyTheme.colors.accent,
        selectedLabelColor = WizhyTheme.colors.equalsKeyContent,
      ),
  )
}

@Composable
private fun SettingsToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = WizhyTheme.colors.equalsKeyContent,
          checkedTrackColor = WizhyTheme.colors.accent,
        ),
    )
  }
}

@Composable
private fun SettingsDivider() {
  HorizontalDivider(
    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    modifier = Modifier.padding(vertical = 8.dp),
  )
}

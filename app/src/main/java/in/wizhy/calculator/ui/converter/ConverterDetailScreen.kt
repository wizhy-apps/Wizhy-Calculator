package `in`.wizhy.calculator.ui.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.ads.AdBannerSlot
import `in`.wizhy.calculator.ads.AdPlacement
import `in`.wizhy.calculator.domain.converter.CurrencyEngine
import `in`.wizhy.calculator.domain.converter.NumberBase
import `in`.wizhy.calculator.domain.converter.NumberSystemEngine
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.ui.components.GlowingKeyCap
import `in`.wizhy.calculator.ui.components.GlowingKeyVariant
import `in`.wizhy.calculator.ui.components.PillKeyShape
import `in`.wizhy.calculator.ui.components.rememberKeypadGlowController
import `in`.wizhy.calculator.ui.theme.WizhyTheme

private enum class ActiveSheetSide {
  SOURCE,
  TARGET,
}

/**
 * Reference-matched Converter Detail Screen handling:
 * - Standard Units (Length, Area, Volume, Weight, Temperature, Speed, Pressure, Power, Time, Data, Energy, Angle, Fuel)
 * - Currency Converter (offline bundled A–Z rates + Swap pill + searchable A–Z index rail sheet)
 * - Number System Converter (BIN/OCT/DEC/HEX with base-aware hex keypad)
 *
 * Uses a built-in glowing keypad (no system keyboard popup) and animated slide-up/down bottom sheets.
 */
@Composable
fun ConverterDetailScreen(
  viewModel: ConverterViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val haptics = LocalHapticFeedback.current
  var sheetSide by remember { mutableStateOf<ActiveSheetSide?>(null) }
  val glowController = rememberKeypadGlowController(enabled = state.keyGlowEnabled)

  fun tap(action: () -> Unit) {
    if (state.hapticEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    action()
  }

  val screenTitle =
    when (state.mode) {
      ConverterMode.CURRENCY -> "Currency converter"
      ConverterMode.NUMBER_SYSTEM -> "Number system conversion"
      ConverterMode.UNITS -> "${state.category.displayName} conversion"
    }

  val sourceTitle =
    when (state.mode) {
      ConverterMode.CURRENCY -> state.currencyFrom.displayLabel
      ConverterMode.NUMBER_SYSTEM -> "${state.baseFrom.displayName} ${state.baseFrom.shortCode}"
      ConverterMode.UNITS -> "${state.sourceUnit.name} (${state.sourceUnit.symbol})"
    }

  val targetTitle =
    when (state.mode) {
      ConverterMode.CURRENCY -> state.currencyTo.displayLabel
      ConverterMode.NUMBER_SYSTEM -> "${state.baseTo.displayName} ${state.baseTo.shortCode}"
      ConverterMode.UNITS -> "${state.targetUnit.name} (${state.targetUnit.symbol})"
    }

  val sourceValue = if (state.isSourceActive) state.inputText.ifEmpty { "0" } else state.resultText
  val targetValue = if (!state.isSourceActive) state.inputText.ifEmpty { "0" } else state.resultText

  val activeBase =
    if (state.mode == ConverterMode.NUMBER_SYSTEM) {
      if (state.isSourceActive) state.baseFrom else state.baseTo
    } else {
      null
    }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
      Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        // Top Bar: ← <Title>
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
            text = screenTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp),
          )
        }

        // Stacked Source / Target cards (+ vertical Swap pill for Currency)
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ConverterValueCard(
              unitLabel = sourceTitle,
              valueText = sourceValue,
              isActive = state.isSourceActive,
              onCardClick = { viewModel.setActiveSide(true) },
              onPickerClick = { sheetSide = ActiveSheetSide.SOURCE },
            )
            ConverterValueCard(
              unitLabel = targetTitle,
              valueText = targetValue,
              isActive = !state.isSourceActive,
              onCardClick = { viewModel.setActiveSide(false) },
              onPickerClick = { sheetSide = ActiveSheetSide.TARGET },
            )
          }

          if (state.mode == ConverterMode.CURRENCY) {
            Box(
              modifier =
                Modifier.width(68.dp)
                  .height(198.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(WizhyTheme.colors.cardSurface)
                  .clickable { tap(viewModel::swapUnits) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.SwapVert,
                contentDescription = "Swap currencies",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        }

        if (state.mode == ConverterMode.CURRENCY) {
          Text(
            text = CurrencyEngine.OFFLINE_RATE_LABEL,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
          )
        } else if (state.errorMessage != null) {
          Text(
            text = state.errorMessage!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Built-in Glowing Keypad (matching reference video!)
        if (state.mode == ConverterMode.NUMBER_SYSTEM && activeBase != null) {
          NumberSystemKeypad(
            activeBase = activeBase,
            glowController = glowController,
            glowEnabled = state.keyGlowEnabled,
            onToken = { tok -> tap { viewModel.appendKeypadToken(tok) } },
            onClear = { tap(viewModel::clearInput) },
            onBackspace = { tap(viewModel::backspace) },
            modifier =
              Modifier.fillMaxWidth()
                .height(370.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          StandardConverterKeypad(
            showSignToggle =
              state.mode == ConverterMode.UNITS && state.category == UnitCategory.TEMPERATURE,
            glowController = glowController,
            glowEnabled = state.keyGlowEnabled,
            onToken = { tok -> tap { viewModel.appendKeypadToken(tok) } },
            onClear = { tap(viewModel::clearInput) },
            onBackspace = { tap(viewModel::backspace) },
            onToggleSign = { tap(viewModel::toggleSign) },
            modifier =
              Modifier.fillMaxWidth()
                .height(360.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
          )
        }

        AdBannerSlot(placement = AdPlacement.CONVERTER_BOTTOM)
      }
    }

    // Animated Slide-Up / Slide-Down Bottom Picker Sheet
    val pickerOptions =
      remember(state, sheetSide) {
        when (state.mode) {
          ConverterMode.CURRENCY -> {
            val activeCode =
              if (sheetSide == ActiveSheetSide.SOURCE) state.currencyFrom.code
              else state.currencyTo.code
            CurrencyEngine.currencies.map { c ->
              PickerOption(id = c.code, label = c.displayLabel, isSelected = c.code == activeCode)
            }
          }
          ConverterMode.NUMBER_SYSTEM -> {
            val active =
              if (sheetSide == ActiveSheetSide.SOURCE) state.baseFrom else state.baseTo
            NumberBase.entries.map { b ->
              PickerOption(
                id = b.name,
                label = "${b.displayName} ${b.shortCode}",
                isSelected = b == active,
              )
            }
          }
          ConverterMode.UNITS -> {
            val activeId =
              if (sheetSide == ActiveSheetSide.SOURCE) state.sourceUnit.id
              else state.targetUnit.id
            state.availableUnits.map { u ->
              PickerOption(
                id = u.id,
                label = "${u.name} (${u.symbol})",
                isSelected = u.id == activeId,
              )
            }
          }
        }
      }

    val sheetTitle =
      when (state.mode) {
        ConverterMode.CURRENCY -> "Select currency"
        ConverterMode.NUMBER_SYSTEM -> "Choose number system"
        ConverterMode.UNITS -> "Select unit"
      }

    AnimatedBottomPickerSheet(
      visible = sheetSide != null,
      title = sheetTitle,
      options = pickerOptions,
      showSearch = state.mode == ConverterMode.CURRENCY,
      showAlphaIndex = state.mode == ConverterMode.CURRENCY,
      onSelect = { selected ->
        when (state.mode) {
          ConverterMode.CURRENCY -> {
            val item = CurrencyEngine.findByCode(selected.id)
            if (sheetSide == ActiveSheetSide.SOURCE) viewModel.selectSourceCurrency(item)
            else viewModel.selectTargetCurrency(item)
          }
          ConverterMode.NUMBER_SYSTEM -> {
            val base = NumberBase.valueOf(selected.id)
            if (sheetSide == ActiveSheetSide.SOURCE) viewModel.selectSourceBase(base)
            else viewModel.selectTargetBase(base)
          }
          ConverterMode.UNITS -> {
            val unit = state.availableUnits.firstOrNull { it.id == selected.id }
            if (unit != null) {
              if (sheetSide == ActiveSheetSide.SOURCE) viewModel.selectSourceUnit(unit)
              else viewModel.selectTargetUnit(unit)
            }
          }
        }
        sheetSide = null
      },
      onDismiss = { sheetSide = null },
    )
  }
}

@Composable
private fun ConverterValueCard(
  unitLabel: String,
  valueText: String,
  isActive: Boolean,
  onCardClick: () -> Unit,
  onPickerClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .height(94.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(WizhyTheme.colors.cardSurface)
        .clickable(onClick = onCardClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier.clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onPickerClick)
          .padding(end = 6.dp, top = 2.dp, bottom = 2.dp),
    ) {
      Text(
        text = unitLabel,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
        contentDescription = "Choose unit",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }

    Text(
      text = valueText,
      style = MaterialTheme.typography.headlineMedium,
      fontSize = 26.sp,
      fontWeight = FontWeight.Normal,
      color = if (isActive) WizhyTheme.colors.accent else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), reverseScrolling = true),
    )
  }
}

@Composable
private fun StandardConverterKeypad(
  showSignToggle: Boolean,
  glowController: `in`.wizhy.calculator.ui.components.KeypadGlowController,
  glowEnabled: Boolean,
  onToken: (String) -> Unit,
  onClear: () -> Unit,
  onBackspace: () -> Unit,
  onToggleSign: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gap = 10.dp
  Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(gap)) {
    // Left 3 columns × 4 rows
    Column(
      modifier = Modifier.weight(3f).fillMaxHeight(),
      verticalArrangement = Arrangement.spacedBy(gap),
    ) {
      listOf(
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf("00", "0", "."),
      ).forEach { row ->
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
          row.forEach { key ->
            GlowingKeyCap(
              label = key,
              onClick = { onToken(key) },
              variant = GlowingKeyVariant.NUMBER,
              fontSize = if (key == "00") 22.sp else 26.sp,
              glowController = glowController,
              glowEnabled = glowEnabled,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
      }
    }

    // Right column: Tall AC & Backspace pills (+ optional +/- for Temperature)
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      verticalArrangement = Arrangement.spacedBy(gap),
    ) {
      GlowingKeyCap(
        label = "AC",
        onClick = onClear,
        variant = GlowingKeyVariant.OPERATOR,
        fontSize = 20.sp,
        shape = PillKeyShape,
        isPill = true,
        glowController = glowController,
        glowEnabled = glowEnabled,
        modifier = Modifier.weight(if (showSignToggle) 1f else 2f).fillMaxWidth(),
      )
      GlowingKeyCap(
        label = "⌫",
        onClick = onBackspace,
        variant = GlowingKeyVariant.OPERATOR,
        contentDescriptionText = "Backspace",
        shape = PillKeyShape,
        isPill = true,
        glowController = glowController,
        glowEnabled = glowEnabled,
        modifier = Modifier.weight(2f).fillMaxWidth(),
        iconContent = { tint ->
          Icon(
            imageVector = Icons.Outlined.Backspace,
            contentDescription = "Backspace",
            tint = tint,
            modifier = Modifier.size(24.dp),
          )
        },
      )
      if (showSignToggle) {
        GlowingKeyCap(
          label = "+/−",
          onClick = onToggleSign,
          variant = GlowingKeyVariant.OPERATOR,
          fontSize = 20.sp,
          contentDescriptionText = "Toggle sign",
          glowController = glowController,
          glowEnabled = glowEnabled,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun NumberSystemKeypad(
  activeBase: NumberBase,
  glowController: `in`.wizhy.calculator.ui.components.KeypadGlowController,
  glowEnabled: Boolean,
  onToken: (String) -> Unit,
  onClear: () -> Unit,
  onBackspace: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gap = 8.dp
  val rows =
    listOf(
      listOf("7", "8", "9", "AC"),
      listOf("4", "5", "6", "⌫"),
      listOf("1", "2", "3", "F"),
      listOf("00", "0", ".", "E"),
      listOf("A", "B", "C", "D"),
    )

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
    rows.forEach { row ->
      Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
      ) {
        row.forEach { key ->
          val isAction = key == "AC" || key == "⌫"
          val enabled =
            when {
              isAction -> true
              key == "." -> false
              else -> key.all { NumberSystemEngine.isCharAllowed(it, activeBase) }
            }
          GlowingKeyCap(
            label = key,
            onClick = {
              when (key) {
                "AC" -> onClear()
                "⌫" -> onBackspace()
                else -> onToken(key)
              }
            },
            variant = if (isAction) GlowingKeyVariant.OPERATOR else GlowingKeyVariant.NUMBER,
            enabled = enabled,
            fontSize = if (key == "AC" || key == "00") 19.sp else 23.sp,
            glowController = glowController,
            glowEnabled = glowEnabled,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            iconContent =
              if (key == "⌫") {
                { tint ->
                  Icon(
                    imageVector = Icons.Outlined.Backspace,
                    contentDescription = "Backspace",
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                  )
                }
              } else {
                null
              },
          )
        }
      }
    }
  }
}

package `in`.wizhy.calculator.ui.calculator

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.components.CalculatorKeyButton
import `in`.wizhy.calculator.ui.components.KeyVariant
import `in`.wizhy.calculator.ui.components.WizhyScreenHeader
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun tap(action: () -> Unit) {
    if (state.hapticEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    action()
  }

  fun copyResult() {
    val text = viewModel.getCopyableResult()
    clipboardManager.setText(AnnotatedString(text))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar("Copied: $text")
    }
  }

  fun shareResult() {
    val text =
      if (state.expression.isNotBlank()) "${state.expression} = ${viewModel.getCopyableResult()}"
      else viewModel.getCopyableResult()
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
      }
    context.startActivity(Intent.createChooser(intent, "Share Calculation"))
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(
            horizontal = WizhyDimens.SpaceMd,
            vertical = if (state.isScientificExpanded) WizhyDimens.SpaceXs else WizhyDimens.SpaceSm,
          ),
    ) {
      val isWideLayout = maxWidth >= 600.dp || maxHeight < 520.dp
      val isSci = state.isScientificExpanded

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceLg),
        ) {
          Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            CalculatorTopHeader(
              isScientificExpanded = isSci,
              angleMode = state.angleMode,
              onToggleScientific = { tap(viewModel::onToggleScientificMode) },
              onToggleAngle = { tap(viewModel::onToggleAngleMode) },
            )
            CalculatorDisplayArea(
              state = state,
              compact = isSci,
              onCopyClick = ::copyResult,
              onShareClick = ::shareResult,
            )
          }
          Column(
            modifier = Modifier.weight(1.3f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs),
          ) {
            MemoryRow(
              hasMemory = state.memoryValue != null,
              compact = true,
              onMc = { tap(viewModel::onMemoryClear) },
              onMr = { tap(viewModel::onMemoryRecall) },
              onMPlus = { tap(viewModel::onMemoryAdd) },
              onMMinus = { tap(viewModel::onMemorySubtract) },
              onMs = { tap(viewModel::onMemoryStore) },
              modifier = Modifier.weight(0.85f).fillMaxWidth(),
            )
            if (isSci) {
              ScientificKeypad(
                angleMode = state.angleMode,
                viewModel = viewModel,
                onTap = ::tap,
                compact = true,
                modifier = Modifier.weight(4f).fillMaxWidth(),
              )
            }
            CalculatorKeypad(
              viewModel = viewModel,
              onTap = ::tap,
              compact = true,
              modifier = Modifier.weight(6f).fillMaxWidth(),
            )
          }
        }
      } else {
        // Non-scrolling single-screen portrait layout: display + all keys always visible
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement =
            Arrangement.spacedBy(if (isSci) WizhyDimens.SpaceXs else WizhyDimens.SpaceSm),
        ) {
          CalculatorTopHeader(
            isScientificExpanded = isSci,
            angleMode = state.angleMode,
            onToggleScientific = { tap(viewModel::onToggleScientificMode) },
            onToggleAngle = { tap(viewModel::onToggleAngleMode) },
          )
          CalculatorDisplayArea(
            state = state,
            compact = isSci,
            onCopyClick = ::copyResult,
            onShareClick = ::shareResult,
            modifier =
              Modifier.fillMaxWidth().padding(vertical = if (isSci) 2.dp else WizhyDimens.SpaceSm),
          )
          Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement =
              Arrangement.spacedBy(if (isSci) WizhyDimens.SpaceXs else WizhyDimens.SpaceSm),
          ) {
            MemoryRow(
              hasMemory = state.memoryValue != null,
              compact = isSci,
              onMc = { tap(viewModel::onMemoryClear) },
              onMr = { tap(viewModel::onMemoryRecall) },
              onMPlus = { tap(viewModel::onMemoryAdd) },
              onMMinus = { tap(viewModel::onMemorySubtract) },
              onMs = { tap(viewModel::onMemoryStore) },
              modifier = Modifier.weight(if (isSci) 0.85f else 0.72f).fillMaxWidth(),
            )
            if (isSci) {
              ScientificKeypad(
                angleMode = state.angleMode,
                viewModel = viewModel,
                onTap = ::tap,
                compact = true,
                modifier = Modifier.weight(4f).fillMaxWidth(),
              )
            }
            CalculatorKeypad(
              viewModel = viewModel,
              onTap = ::tap,
              compact = isSci,
              modifier = Modifier.weight(6f).fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorTopHeader(
  isScientificExpanded: Boolean,
  angleMode: AngleMode,
  onToggleScientific: () -> Unit,
  onToggleAngle: () -> Unit,
) {
  WizhyScreenHeader(
    title = "Wizhy Calculator",
    subtitle = if (isScientificExpanded) "Scientific Mode" else "Basic Mode",
    trailingContent = {
      Row(horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs)) {
        AssistChip(
          onClick = onToggleAngle,
          border = null,
          colors =
            AssistChipDefaults.assistChipColors(
              containerColor = WizhyTheme.colors.softSurface,
              labelColor = MaterialTheme.colorScheme.onSurface,
            ),
          label = { Text(angleMode.label, style = MaterialTheme.typography.labelMedium) },
        )
        FilterChip(
          selected = isScientificExpanded,
          onClick = onToggleScientific,
          border = null,
          label = {
            Text(
              text = if (isScientificExpanded) "Basic" else "Sci",
              style = MaterialTheme.typography.labelMedium,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              containerColor = WizhyTheme.colors.softSurface,
              labelColor = MaterialTheme.colorScheme.onSurface,
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
      }
    },
  )
}

/**
 * Clean, frameless calculation display directly on the background surface.
 */
@Composable
private fun CalculatorDisplayArea(
  state: CalculatorUiState,
  compact: Boolean,
  onCopyClick: () -> Unit,
  onShareClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onCopyClick,
          modifier = Modifier.semantics { contentDescription = "Copy result" },
        ) {
          Icon(
            imageVector = Icons.Outlined.ContentCopy,
            contentDescription = "Copy result",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = onShareClick,
          modifier = Modifier.semantics { contentDescription = "Share result" },
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Share result",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        if (state.memoryValue != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = WizhyTheme.colors.operatorKey,
          ) {
            Text(
              text = "M ${state.memoryValue}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }
      Text(
        text = state.expression.ifBlank { " " },
        style =
          if (compact) MaterialTheme.typography.titleSmall
          else MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
      )
    }

    if (!compact) {
      Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
    }

    Text(
      text = state.resultDisplay,
      style =
        if (compact) MaterialTheme.typography.displayMedium
        else MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    )

    if (state.errorMessage != null) {
      Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
      Text(
        text = state.errorMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun MemoryRow(
  hasMemory: Boolean,
  compact: Boolean,
  onMc: () -> Unit,
  onMr: () -> Unit,
  onMPlus: () -> Unit,
  onMMinus: () -> Unit,
  onMs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gap = WizhyDimens.SpaceXs
  Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
    SciKey("MC", onMc, Modifier.weight(1f).fillMaxHeight(), enabled = hasMemory, compact = compact)
    SciKey("MR", onMr, Modifier.weight(1f).fillMaxHeight(), enabled = hasMemory, compact = compact)
    SciKey("M+", onMPlus, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    SciKey("M−", onMMinus, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    SciKey("MS", onMs, Modifier.weight(1f).fillMaxHeight(), compact = compact)
  }
}

@Composable
private fun ScientificKeypad(
  angleMode: AngleMode,
  viewModel: CalculatorViewModel,
  onTap: (() -> Unit) -> Unit,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val gap = WizhyDimens.SpaceXs
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(gap),
  ) {
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
      SciKey("sin", { onTap { viewModel.onFunction("sin") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("cos", { onTap { viewModel.onFunction("cos") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("tan", { onTap { viewModel.onFunction("tan") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("log", { onTap { viewModel.onFunction("log") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("ln", { onTap { viewModel.onFunction("ln") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    }
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
      SciKey("asin", { onTap { viewModel.onFunction("asin") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("acos", { onTap { viewModel.onFunction("acos") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("atan", { onTap { viewModel.onFunction("atan") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("√x", { onTap { viewModel.onFunction("sqrt") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("ⁿ√x", { onTap { viewModel.onFunction("root") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    }
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
      SciKey("x²", { onTap(viewModel::onPowerSquare) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("xʸ", { onTap(viewModel::onPowerY) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("1/x", { onTap(viewModel::onReciprocal) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("x!", { onTap(viewModel::onFactorial) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("|x|", { onTap { viewModel.onFunction("abs") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    }
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
      SciKey("π", { onTap { viewModel.onConstant("π") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("e", { onTap { viewModel.onConstant("e") } }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey("EE", { onTap(viewModel::onSciNotation) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey(",", { onTap(viewModel::onComma) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
      SciKey(angleMode.label, { onTap(viewModel::onToggleAngleMode) }, Modifier.weight(1f).fillMaxHeight(), compact = compact)
    }
  }
}

@Composable
private fun SciKey(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  compact: Boolean = false,
) {
  val extended = WizhyTheme.colors
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier.defaultMinSize(
        minWidth = if (compact) 40.dp else 48.dp,
        minHeight = if (compact) 0.dp else 44.dp,
      ),
    shape = RoundedCornerShape(10.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = extended.softSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    contentPadding = PaddingValues(horizontal = 2.dp, vertical = if (compact) 0.dp else 4.dp),
  ) {
    Text(
      text = label,
      style =
        if (compact) MaterialTheme.typography.labelMedium
        else MaterialTheme.typography.labelLarge,
      maxLines = 1,
    )
  }
}

@Composable
private fun CalculatorKeypad(
  viewModel: CalculatorViewModel,
  onTap: (() -> Unit) -> Unit,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val keyGap = if (compact) WizhyDimens.SpaceXs else WizhyDimens.SpaceSm
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(keyGap),
  ) {
    // Row 1: ( ) ± ⌫
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "(",
        onClick = { onTap { viewModel.onParenthesis("(") } },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Open parenthesis",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = ")",
        onClick = { onTap { viewModel.onParenthesis(")") } },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Close parenthesis",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "±",
        onClick = { onTap(viewModel::onToggleSign) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Toggle sign",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "⌫",
        onClick = { onTap(viewModel::onBackspace) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Backspace",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }

    // Row 2: AC % ÷ ×
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "AC",
        onClick = { onTap(viewModel::onClear) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "All clear",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "%",
        onClick = { onTap(viewModel::onPercent) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Percent",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "÷",
        onClick = { onTap { viewModel.onOperator("÷") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Divide",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "×",
        onClick = { onTap { viewModel.onOperator("×") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Multiply",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }

    // Row 3: 7 8 9 −
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      listOf("7", "8", "9").forEach { d ->
        CalculatorKeyButton(
          label = d,
          onClick = { onTap { viewModel.onDigit(d) } },
          variant = KeyVariant.NUMBER,
          compact = compact,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
      CalculatorKeyButton(
        label = "−",
        onClick = { onTap { viewModel.onOperator("−") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Subtract",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }

    // Rows 4 & 5: (4 5 6 / 1 2 3) + classic double-height bold "+" key
    Row(
      modifier = Modifier.weight(2f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      Column(
        modifier = Modifier.weight(3f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(keyGap),
      ) {
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(keyGap),
        ) {
          listOf("4", "5", "6").forEach { d ->
            CalculatorKeyButton(
              label = d,
              onClick = { onTap { viewModel.onDigit(d) } },
              variant = KeyVariant.NUMBER,
              compact = compact,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(keyGap),
        ) {
          listOf("1", "2", "3").forEach { d ->
            CalculatorKeyButton(
              label = d,
              onClick = { onTap { viewModel.onDigit(d) } },
              variant = KeyVariant.NUMBER,
              compact = compact,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
      }
      CalculatorKeyButton(
        label = "+",
        onClick = { onTap { viewModel.onOperator("+") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Add",
        compact = compact,
        labelFontSize = if (compact) 30.sp else 36.sp,
        boldLabel = true,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }

    // Row 6: 0 . =
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "0",
        onClick = { onTap { viewModel.onDigit("0") } },
        variant = KeyVariant.NUMBER,
        compact = compact,
        modifier = Modifier.weight(2f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = ".",
        onClick = { onTap(viewModel::onDecimal) },
        variant = KeyVariant.NUMBER,
        contentDescriptionText = "Decimal point",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "=",
        onClick = { onTap(viewModel::onEquals) },
        variant = KeyVariant.EQUALS,
        contentDescriptionText = "Equals",
        compact = compact,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }
  }
}

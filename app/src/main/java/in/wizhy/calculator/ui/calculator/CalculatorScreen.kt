package `in`.wizhy.calculator.ui.calculator

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.components.CalculatorKeyButton
import `in`.wizhy.calculator.ui.components.KeyVariant
import `in`.wizhy.calculator.ui.components.WizhyGlassCard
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
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(WizhyDimens.SpaceLg),
    ) {
      val isWideLayout = maxWidth >= 600.dp || maxHeight < 520.dp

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
              isScientificExpanded = state.isScientificExpanded,
              angleMode = state.angleMode,
              onToggleScientific = { tap(viewModel::onToggleScientificMode) },
              onToggleAngle = { tap(viewModel::onToggleAngleMode) },
            )
            CalculatorDisplayCard(
              state = state,
              onCopyClick = ::copyResult,
              onShareClick = ::shareResult,
            )
          }
          Column(
            modifier =
              Modifier.weight(1.2f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Bottom,
          ) {
            MemoryRow(
              hasMemory = state.memoryValue != null,
              onMc = { tap(viewModel::onMemoryClear) },
              onMr = { tap(viewModel::onMemoryRecall) },
              onMPlus = { tap(viewModel::onMemoryAdd) },
              onMMinus = { tap(viewModel::onMemorySubtract) },
              onMs = { tap(viewModel::onMemoryStore) },
              modifier = Modifier.padding(bottom = WizhyDimens.SpaceXs),
            )
            AnimatedVisibility(
              visible = state.isScientificExpanded,
              enter = expandVertically() + fadeIn(),
              exit = shrinkVertically() + fadeOut(),
            ) {
              ScientificKeypad(
                angleMode = state.angleMode,
                viewModel = viewModel,
                onTap = ::tap,
                modifier = Modifier.padding(bottom = WizhyDimens.SpaceSm),
              )
            }
            CalculatorKeypad(viewModel = viewModel, onTap = ::tap)
          }
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm),
        ) {
          CalculatorTopHeader(
            isScientificExpanded = state.isScientificExpanded,
            angleMode = state.angleMode,
            onToggleScientific = { tap(viewModel::onToggleScientificMode) },
            onToggleAngle = { tap(viewModel::onToggleAngleMode) },
          )
          CalculatorDisplayCard(
            state = state,
            onCopyClick = ::copyResult,
            onShareClick = ::shareResult,
          )
          MemoryRow(
            hasMemory = state.memoryValue != null,
            onMc = { tap(viewModel::onMemoryClear) },
            onMr = { tap(viewModel::onMemoryRecall) },
            onMPlus = { tap(viewModel::onMemoryAdd) },
            onMMinus = { tap(viewModel::onMemorySubtract) },
            onMs = { tap(viewModel::onMemoryStore) },
          )
          AnimatedVisibility(
            visible = state.isScientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
          ) {
            ScientificKeypad(
              angleMode = state.angleMode,
              viewModel = viewModel,
              onTap = ::tap,
            )
          }
          CalculatorKeypad(viewModel = viewModel, onTap = ::tap)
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
          label = { Text(angleMode.label, style = MaterialTheme.typography.labelMedium) },
        )
        FilterChip(
          selected = isScientificExpanded,
          onClick = onToggleScientific,
          label = {
            Text(
              text = if (isScientificExpanded) "Basic" else "Sci",
              style = MaterialTheme.typography.labelMedium,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
      }
    },
  )
}

@Composable
private fun CalculatorDisplayCard(
  state: CalculatorUiState,
  onCopyClick: () -> Unit,
  onShareClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  WizhyGlassCard(modifier = modifier.fillMaxWidth()) {
    Column(modifier = Modifier.fillMaxWidth()) {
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
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.End,
          maxLines = 1,
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        )
      }

      Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))

      Text(
        text = state.resultDisplay,
        style = MaterialTheme.typography.displayLarge,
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
}

@Composable
private fun MemoryRow(
  hasMemory: Boolean,
  onMc: () -> Unit,
  onMr: () -> Unit,
  onMPlus: () -> Unit,
  onMMinus: () -> Unit,
  onMs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gap = WizhyDimens.SpaceXs
  Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
    SciKey("MC", onMc, Modifier.weight(1f), enabled = hasMemory)
    SciKey("MR", onMr, Modifier.weight(1f), enabled = hasMemory)
    SciKey("M+", onMPlus, Modifier.weight(1f))
    SciKey("M−", onMMinus, Modifier.weight(1f))
    SciKey("MS", onMs, Modifier.weight(1f))
  }
}

@Composable
private fun ScientificKeypad(
  angleMode: AngleMode,
  viewModel: CalculatorViewModel,
  onTap: (() -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val gap = WizhyDimens.SpaceXs
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(gap),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
      SciKey("sin", { onTap { viewModel.onFunction("sin") } }, Modifier.weight(1f))
      SciKey("cos", { onTap { viewModel.onFunction("cos") } }, Modifier.weight(1f))
      SciKey("tan", { onTap { viewModel.onFunction("tan") } }, Modifier.weight(1f))
      SciKey("log", { onTap { viewModel.onFunction("log") } }, Modifier.weight(1f))
      SciKey("ln", { onTap { viewModel.onFunction("ln") } }, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
      SciKey("asin", { onTap { viewModel.onFunction("asin") } }, Modifier.weight(1f))
      SciKey("acos", { onTap { viewModel.onFunction("acos") } }, Modifier.weight(1f))
      SciKey("atan", { onTap { viewModel.onFunction("atan") } }, Modifier.weight(1f))
      SciKey("√x", { onTap { viewModel.onFunction("sqrt") } }, Modifier.weight(1f))
      SciKey("ⁿ√x", { onTap { viewModel.onFunction("root") } }, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
      SciKey("x²", { onTap(viewModel::onPowerSquare) }, Modifier.weight(1f))
      SciKey("xʸ", { onTap(viewModel::onPowerY) }, Modifier.weight(1f))
      SciKey("1/x", { onTap(viewModel::onReciprocal) }, Modifier.weight(1f))
      SciKey("x!", { onTap(viewModel::onFactorial) }, Modifier.weight(1f))
      SciKey("|x|", { onTap { viewModel.onFunction("abs") } }, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
      SciKey("π", { onTap { viewModel.onConstant("π") } }, Modifier.weight(1f))
      SciKey("e", { onTap { viewModel.onConstant("e") } }, Modifier.weight(1f))
      SciKey("EE", { onTap(viewModel::onSciNotation) }, Modifier.weight(1f))
      SciKey(",", { onTap(viewModel::onComma) }, Modifier.weight(1f))
      SciKey(angleMode.label, { onTap(viewModel::onToggleAngleMode) }, Modifier.weight(1f))
    }
  }
}

@Composable
private fun SciKey(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val extended = WizhyTheme.colors
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    shape = RoundedCornerShape(12.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = extended.softSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    border = BorderStroke(1.dp, extended.border),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
    )
  }
}

@Composable
private fun CalculatorKeypad(
  viewModel: CalculatorViewModel,
  onTap: (() -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyGap = WizhyDimens.SpaceSm
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(keyGap),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "(",
        onClick = { onTap { viewModel.onParenthesis("(") } },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Open parenthesis",
        modifier = Modifier.weight(1f),
      )
      CalculatorKeyButton(
        label = ")",
        onClick = { onTap { viewModel.onParenthesis(")") } },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Close parenthesis",
        modifier = Modifier.weight(1f),
      )
      CalculatorKeyButton(
        label = "±",
        onClick = { onTap(viewModel::onToggleSign) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Toggle sign",
        modifier = Modifier.weight(1f),
      )
      CalculatorKeyButton(
        label = "⌫",
        onClick = { onTap(viewModel::onBackspace) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Backspace",
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "AC",
        onClick = { onTap(viewModel::onClear) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "All clear",
        modifier = Modifier.weight(2f),
      )
      CalculatorKeyButton(
        label = "%",
        onClick = { onTap(viewModel::onPercent) },
        variant = KeyVariant.UTILITY,
        contentDescriptionText = "Percent",
        modifier = Modifier.weight(1f),
      )
      CalculatorKeyButton(
        label = "÷",
        onClick = { onTap { viewModel.onOperator("÷") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Divide",
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      listOf("7", "8", "9").forEach { d ->
        CalculatorKeyButton(
          label = d,
          onClick = { onTap { viewModel.onDigit(d) } },
          variant = KeyVariant.NUMBER,
          modifier = Modifier.weight(1f),
        )
      }
      CalculatorKeyButton(
        label = "×",
        onClick = { onTap { viewModel.onOperator("×") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Multiply",
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      listOf("4", "5", "6").forEach { d ->
        CalculatorKeyButton(
          label = d,
          onClick = { onTap { viewModel.onDigit(d) } },
          variant = KeyVariant.NUMBER,
          modifier = Modifier.weight(1f),
        )
      }
      CalculatorKeyButton(
        label = "−",
        onClick = { onTap { viewModel.onOperator("−") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Subtract",
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      listOf("1", "2", "3").forEach { d ->
        CalculatorKeyButton(
          label = d,
          onClick = { onTap { viewModel.onDigit(d) } },
          variant = KeyVariant.NUMBER,
          modifier = Modifier.weight(1f),
        )
      }
      CalculatorKeyButton(
        label = "+",
        onClick = { onTap { viewModel.onOperator("+") } },
        variant = KeyVariant.OPERATOR,
        contentDescriptionText = "Add",
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(keyGap),
    ) {
      CalculatorKeyButton(
        label = "0",
        onClick = { onTap { viewModel.onDigit("0") } },
        variant = KeyVariant.NUMBER,
        modifier = Modifier.weight(2f),
      )
      CalculatorKeyButton(
        label = ".",
        onClick = { onTap(viewModel::onDecimal) },
        variant = KeyVariant.NUMBER,
        contentDescriptionText = "Decimal point",
        modifier = Modifier.weight(1f),
      )
      CalculatorKeyButton(
        label = "=",
        onClick = { onTap(viewModel::onEquals) },
        variant = KeyVariant.EQUALS,
        contentDescriptionText = "Equals",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

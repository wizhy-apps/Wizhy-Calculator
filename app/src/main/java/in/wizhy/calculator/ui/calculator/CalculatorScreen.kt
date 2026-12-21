package `in`.wizhy.calculator.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.components.GlowingKeyCap
import `in`.wizhy.calculator.ui.components.GlowingKeyVariant
import `in`.wizhy.calculator.ui.components.rememberKeypadGlowController
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class MorphKeySpec(
  val id: String,
  val label: String,
  val variant: GlowingKeyVariant,
  val sciRow: Int,
  val sciCol: Int,
  val basicRow: Int? = null,
  val basicCol: Int? = null,
  val isAccentText: Boolean = false,
  val isBackspaceIcon: Boolean = false,
  val isPlusKey: Boolean = false,
  val contentDescription: String = label,
  val onClick: () -> Unit,
)

@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  onOpenConverterGrid: () -> Unit = {},
  onOpenHistory: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val haptics = LocalHapticFeedback.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var menuExpanded by remember { mutableStateOf(false) }

  val glowController = rememberKeypadGlowController(enabled = state.keyGlowEnabled)

  fun tap(action: () -> Unit) {
    if (state.hapticEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    action()
  }

  fun copyResult() {
    val text = viewModel.getCopyableResult()
    if (text.isBlank()) return
    clipboardManager.setText(AnnotatedString(text))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar("Copied: $text")
    }
  }

  val sciProgress by
    animateFloatAsState(
      targetValue = if (state.isScientificExpanded) 1f else 0f,
      animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
      label = "basicToSciMorph",
    )

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
      // Clean top bar (Option 1: no mini-window icon)
      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { tap(viewModel::onToggleScientificMode) },
          modifier = Modifier.semantics { contentDescription = "Toggle scientific mode" },
        ) {
          Text(
            text = if (state.isScientificExpanded) "+−\n×=" else "√π\ne=",
            style = MaterialTheme.typography.labelSmall,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )
        }
        IconButton(
          onClick = { tap(onOpenConverterGrid) },
          modifier = Modifier.semantics { contentDescription = "Open unit converter" },
        ) {
          Icon(
            imageVector = Icons.Outlined.GridView,
            contentDescription = "Unit converter",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.semantics { contentDescription = "More options" },
          ) {
            Icon(
              imageVector = Icons.Outlined.MoreVert,
              contentDescription = "More options",
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = WizhyTheme.colors.menuSurface,
          ) {
            DropdownMenuItem(
              text = {
                Text(
                  text = "History",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              },
              onClick = {
                menuExpanded = false
                onOpenHistory()
              },
            )
            HorizontalDivider(
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
              modifier = Modifier.padding(horizontal = 12.dp),
            )
            DropdownMenuItem(
              text = {
                Text(
                  text = "Settings",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Settings,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              },
              onClick = {
                menuExpanded = false
                onOpenSettings()
              },
            )
          }
        }
      }

      // Frameless Display Area with blinking orange cursor + promote-on-equals animation
      val displayWeight = lerp(0.38f, 0.25f, sciProgress)
      CalculatorDisplay(
        state = state,
        onCopy = ::copyResult,
        modifier = Modifier.fillMaxWidth().weight(displayWeight),
      )

      Spacer(modifier = Modifier.height(6.dp))

      // Morphing 4×5 Basic ↔ 5×7 Scientific Backlit Keypad (zero scroll in either mode!)
      val isInv = state.isInverseSci
      val keys =
        remember(state.angleMode, isInv) {
          buildMorphKeys(
            angleMode = state.angleMode,
            isInverse = isInv,
            viewModel = viewModel,
            tap = ::tap,
          )
        }

      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().weight(1f - displayWeight).padding(bottom = 8.dp),
      ) {
        val density = LocalDensity.current
        val gapPx = with(density) { lerp(10f, 7f, sciProgress).dp.toPx() }
        val areaW = constraints.maxWidth.toFloat()
        val areaH = constraints.maxHeight.toFloat()

        // Compute target cell size for Basic (4×5) and Scientific (5×7)
        val basicGap = with(density) { 10.dp.toPx() }
        val sciGap = with(density) { 7.dp.toPx() }

        val basicCellW = (areaW - basicGap * 3f) / 4f
        val basicCellH = (areaH - basicGap * 4f) / 5f
        val basicSize = minOf(basicCellW, basicCellH)
        val basicTotalW = basicSize * 4f + basicGap * 3f
        val basicTotalH = basicSize * 5f + basicGap * 4f
        val basicOriginX = (areaW - basicTotalW) / 2f
        val basicOriginY = areaH - basicTotalH

        val sciCellW = (areaW - sciGap * 4f) / 5f
        val sciCellH = (areaH - sciGap * 6f) / 7f
        val sciSize = minOf(sciCellW, sciCellH)
        val sciTotalW = sciSize * 5f + sciGap * 4f
        val sciTotalH = sciSize * 7f + sciGap * 6f
        val sciOriginX = (areaW - sciTotalW) / 2f
        val sciOriginY = areaH - sciTotalH

        Layout(
          content = {
            keys.forEach { spec ->
              val isShared = spec.basicRow != null && spec.basicCol != null
              val sciX = sciOriginX + spec.sciCol * (sciSize + sciGap)
              val sciY = sciOriginY + spec.sciRow * (sciSize + sciGap)

              val (curX, curY, curSize) =
                if (isShared) {
                  val bX = basicOriginX + spec.basicCol!! * (basicSize + basicGap)
                  val bY = basicOriginY + spec.basicRow!! * (basicSize + basicGap)
                  Triple(
                    lerp(bX, sciX, sciProgress),
                    lerp(bY, sciY, sciProgress),
                    lerp(basicSize, sciSize, sciProgress),
                  )
                } else {
                  val offsetX = if (spec.sciCol == 0) -sciSize * 0.45f else 0f
                  val offsetY = if (spec.sciRow < 2) -sciSize * 0.45f else 0f
                  Triple(
                    lerp(sciX + offsetX, sciX, sciProgress),
                    lerp(sciY + offsetY, sciY, sciProgress),
                    sciSize,
                  )
                }

              val keyAlpha = if (isShared) 1f else sciProgress
              val baseFontSp =
                when {
                  spec.isPlusKey -> lerp(34f, 26f, sciProgress).sp
                  spec.variant == GlowingKeyVariant.SCIENTIFIC ->
                    if (spec.label.length >= 4) 13.sp else 16.sp
                  spec.label == "AC" -> lerp(21f, 16f, sciProgress).sp
                  spec.label == "00" -> lerp(23f, 17f, sciProgress).sp
                  spec.label == "÷" || spec.label == "×" || spec.label == "−" || spec.label == "=" ->
                    lerp(29f, 22f, sciProgress).sp
                  else -> lerp(26f, 20f, sciProgress).sp
                }

              GlowingKeyCap(
                label = spec.label,
                onClick = spec.onClick,
                variant = spec.variant,
                contentDescriptionText = spec.contentDescription,
                enabled = isShared || sciProgress > 0.2f,
                isAccentText = spec.isAccentText,
                fontSize = baseFontSp,
                fontWeight = if (spec.isPlusKey) FontWeight.SemiBold else null,
                glowController = glowController,
                glowEnabled = state.keyGlowEnabled,
                keyCenterInKeypad = Offset(curX + curSize / 2f, curY + curSize / 2f),
                modifier =
                  Modifier.graphicsLayer {
                    alpha = keyAlpha
                  },
                iconContent =
                  if (spec.isBackspaceIcon) {
                    { tint ->
                      Icon(
                        imageVector = Icons.Outlined.Backspace,
                        contentDescription = "Backspace",
                        tint = tint,
                        modifier = Modifier.size(lerp(24f, 19f, sciProgress).dp),
                      )
                    }
                  } else {
                    null
                  },
              )
            }
          },
          modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
          val placeables =
            measurables.mapIndexed { idx, measurable ->
              val spec = keys[idx]
              val isShared = spec.basicRow != null && spec.basicCol != null
              val targetSize =
                if (isShared) lerp(basicSize, sciSize, sciProgress) else sciSize
              val px = targetSize.roundToInt().coerceAtLeast(1)
              measurable.measure(Constraints.fixed(px, px))
            }

          layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEachIndexed { idx, placeable ->
              val spec = keys[idx]
              val isShared = spec.basicRow != null && spec.basicCol != null
              val sciX = sciOriginX + spec.sciCol * (sciSize + sciGap)
              val sciY = sciOriginY + spec.sciRow * (sciSize + sciGap)
              val (curX, curY) =
                if (isShared) {
                  val bX = basicOriginX + spec.basicCol!! * (basicSize + basicGap)
                  val bY = basicOriginY + spec.basicRow!! * (basicSize + basicGap)
                  lerp(bX, sciX, sciProgress) to lerp(bY, sciY, sciProgress)
                } else {
                  val offsetX = if (spec.sciCol == 0) -sciSize * 0.45f else 0f
                  val offsetY = if (spec.sciRow < 2) -sciSize * 0.45f else 0f
                  lerp(sciX + offsetX, sciX, sciProgress) to lerp(sciY + offsetY, sciY, sciProgress)
                }
              placeable.place(curX.roundToInt(), curY.roundToInt())
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorDisplay(
  state: CalculatorUiState,
  onCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = WizhyTheme.colors
  val exprText = state.expression
  val isEvaluated = state.isJustEvaluated

  // Blinking orange vertical cursor
  val infiniteTransition = rememberInfiniteTransition(label = "cursorBlink")
  val cursorAlpha by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = 0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 550),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "cursorAlpha",
    )

  // Promote-on-equals color & size transitions
  val exprColor by
    animateColorAsState(
      targetValue =
        if (isEvaluated) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onBackground,
      animationSpec = tween(durationMillis = 220),
      label = "exprColor",
    )
  val resultColor by
    animateColorAsState(
      targetValue =
        if (isEvaluated) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 220),
      label = "resultColor",
    )

  val exprBaseSp =
    when {
      isEvaluated -> 22f
      exprText.length > 16 -> 26f
      exprText.length > 12 -> 34f
      exprText.length > 9 -> 42f
      else -> 52f
    }
  val exprFontSize by
    animateFloatAsState(
      targetValue = exprBaseSp,
      animationSpec = tween(durationMillis = 180),
      label = "exprFontSize",
    )

  val resultFontSize by
    animateFloatAsState(
      targetValue = if (isEvaluated) 44f else 24f,
      animationSpec = tween(durationMillis = 220),
      label = "resultFontSize",
    )

  Column(
    modifier =
      modifier
        .clickable { onCopy() }
        .padding(horizontal = 8.dp, vertical = 4.dp),
    verticalArrangement = Arrangement.Bottom,
    horizontalAlignment = Alignment.End,
  ) {
    // Expression line + blinking orange cursor
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End,
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), reverseScrolling = true),
    ) {
      if (exprText.isNotEmpty()) {
        Text(
          text = exprText,
          style = MaterialTheme.typography.displayLarge,
          fontSize = exprFontSize.sp,
          lineHeight = (exprFontSize + 6f).sp,
          fontWeight = FontWeight.Normal,
          color = exprColor,
          maxLines = 1,
          softWrap = false,
        )
      }
      if (!isEvaluated) {
        Spacer(modifier = Modifier.width(2.dp))
        Box(
          modifier =
            Modifier.width(2.dp)
              .height((exprFontSize * 0.92f).dp)
              .graphicsLayer { alpha = cursorAlpha }
              .background(extended.cursorColor),
        )
      }
    }

    // Live preview or promoted final result
    val showResultLine =
      state.errorMessage != null ||
        isEvaluated ||
        (state.previewResult.isNotBlank() && state.previewResult != exprText)

    if (showResultLine) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = state.errorMessage ?: if (isEvaluated) state.resultDisplay else state.previewResult,
        style = MaterialTheme.typography.displayMedium,
        fontSize = resultFontSize.sp,
        lineHeight = (resultFontSize + 6f).sp,
        fontWeight = if (isEvaluated) FontWeight.Normal else FontWeight.Normal,
        color = if (state.errorMessage != null) MaterialTheme.colorScheme.error else resultColor,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), reverseScrolling = true),
      )
    }
  }
}

private fun buildMorphKeys(
  angleMode: AngleMode,
  isInverse: Boolean,
  viewModel: CalculatorViewModel,
  tap: (() -> Unit) -> Unit,
): List<MorphKeySpec> =
  listOf(
    // Scientific Row 0
    MorphKeySpec(
      id = "sin",
      label = if (isInverse) "sin⁻¹" else "sin",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 0,
      sciCol = 0,
      onClick = { tap { viewModel.onFunction(if (isInverse) "asin" else "sin") } },
    ),
    MorphKeySpec(
      id = "cos",
      label = if (isInverse) "cos⁻¹" else "cos",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 0,
      sciCol = 1,
      onClick = { tap { viewModel.onFunction(if (isInverse) "acos" else "cos") } },
    ),
    MorphKeySpec(
      id = "tan",
      label = if (isInverse) "tan⁻¹" else "tan",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 0,
      sciCol = 2,
      onClick = { tap { viewModel.onFunction(if (isInverse) "atan" else "tan") } },
    ),
    MorphKeySpec(
      id = "rad",
      label = "rad",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 0,
      sciCol = 3,
      isAccentText = angleMode == AngleMode.RAD,
      onClick = { tap { viewModel.onSetAngleMode(AngleMode.RAD) } },
    ),
    MorphKeySpec(
      id = "deg",
      label = "deg",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 0,
      sciCol = 4,
      isAccentText = angleMode == AngleMode.DEG,
      onClick = { tap { viewModel.onSetAngleMode(AngleMode.DEG) } },
    ),
    // Scientific Row 1
    MorphKeySpec(
      id = "log",
      label = if (isInverse) "10ˣ" else "log",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 1,
      sciCol = 0,
      onClick = {
        tap {
          if (isInverse) viewModel.onTenPowerX() else viewModel.onFunction("log")
        }
      },
    ),
    MorphKeySpec(
      id = "ln",
      label = if (isInverse) "eˣ" else "ln",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 1,
      sciCol = 1,
      onClick = {
        tap {
          if (isInverse) viewModel.onEPowerX() else viewModel.onFunction("ln")
        }
      },
    ),
    MorphKeySpec(
      id = "lparen",
      label = "(",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 1,
      sciCol = 2,
      contentDescription = "Open parenthesis",
      onClick = { tap { viewModel.onParenthesis("(") } },
    ),
    MorphKeySpec(
      id = "rparen",
      label = ")",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 1,
      sciCol = 3,
      contentDescription = "Close parenthesis",
      onClick = { tap { viewModel.onParenthesis(")") } },
    ),
    MorphKeySpec(
      id = "inv",
      label = "inv",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 1,
      sciCol = 4,
      isAccentText = isInverse,
      contentDescription = "Inverse functions",
      onClick = { tap(viewModel::onToggleInverse) },
    ),
    // Scientific Left Column (Rows 2..6, Col 0)
    MorphKeySpec(
      id = "fact",
      label = "!",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 2,
      sciCol = 0,
      contentDescription = "Factorial",
      onClick = { tap(viewModel::onFactorial) },
    ),
    MorphKeySpec(
      id = "pow",
      label = "^",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 3,
      sciCol = 0,
      contentDescription = "Power",
      onClick = { tap(viewModel::onPowerY) },
    ),
    MorphKeySpec(
      id = "sqrt",
      label = "√",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 4,
      sciCol = 0,
      contentDescription = "Square root",
      onClick = { tap { viewModel.onFunction("sqrt") } },
    ),
    MorphKeySpec(
      id = "pi",
      label = "π",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 5,
      sciCol = 0,
      contentDescription = "Pi",
      onClick = { tap { viewModel.onConstant("π") } },
    ),
    MorphKeySpec(
      id = "euler",
      label = "e",
      variant = GlowingKeyVariant.SCIENTIFIC,
      sciRow = 6,
      sciCol = 0,
      contentDescription = "Euler's number",
      onClick = { tap { viewModel.onConstant("e") } },
    ),
    // Shared Basic 4×5 Keys (morphing seamlessly to Sci cols 1..4, rows 2..6)
    MorphKeySpec("ac", "AC", GlowingKeyVariant.OPERATOR, 2, 1, 0, 0, contentDescription = "All clear") {
      tap(viewModel::onClear)
    },
    MorphKeySpec("pct", "%", GlowingKeyVariant.OPERATOR, 2, 2, 0, 1, contentDescription = "Percent") {
      tap(viewModel::onPercent)
    },
    MorphKeySpec(
      "bksp",
      "⌫",
      GlowingKeyVariant.OPERATOR,
      2,
      3,
      0,
      2,
      isBackspaceIcon = true,
      contentDescription = "Backspace",
    ) {
      tap(viewModel::onBackspace)
    },
    MorphKeySpec("div", "÷", GlowingKeyVariant.OPERATOR, 2, 4, 0, 3, contentDescription = "Divide") {
      tap { viewModel.onOperator("÷") }
    },
    MorphKeySpec("7", "7", GlowingKeyVariant.NUMBER, 3, 1, 1, 0) { tap { viewModel.onDigit("7") } },
    MorphKeySpec("8", "8", GlowingKeyVariant.NUMBER, 3, 2, 1, 1) { tap { viewModel.onDigit("8") } },
    MorphKeySpec("9", "9", GlowingKeyVariant.NUMBER, 3, 3, 1, 2) { tap { viewModel.onDigit("9") } },
    MorphKeySpec("mul", "×", GlowingKeyVariant.OPERATOR, 3, 4, 1, 3, contentDescription = "Multiply") {
      tap { viewModel.onOperator("×") }
    },
    MorphKeySpec("4", "4", GlowingKeyVariant.NUMBER, 4, 1, 2, 0) { tap { viewModel.onDigit("4") } },
    MorphKeySpec("5", "5", GlowingKeyVariant.NUMBER, 4, 2, 2, 1) { tap { viewModel.onDigit("5") } },
    MorphKeySpec("6", "6", GlowingKeyVariant.NUMBER, 4, 3, 2, 2) { tap { viewModel.onDigit("6") } },
    MorphKeySpec("sub", "−", GlowingKeyVariant.OPERATOR, 4, 4, 2, 3, contentDescription = "Subtract") {
      tap { viewModel.onOperator("−") }
    },
    MorphKeySpec("1", "1", GlowingKeyVariant.NUMBER, 5, 1, 3, 0) { tap { viewModel.onDigit("1") } },
    MorphKeySpec("2", "2", GlowingKeyVariant.NUMBER, 5, 2, 3, 1) { tap { viewModel.onDigit("2") } },
    MorphKeySpec("3", "3", GlowingKeyVariant.NUMBER, 5, 3, 3, 2) { tap { viewModel.onDigit("3") } },
    MorphKeySpec(
      "add",
      "+",
      GlowingKeyVariant.OPERATOR,
      5,
      4,
      3,
      3,
      isPlusKey = true,
      contentDescription = "Add",
    ) {
      tap { viewModel.onOperator("+") }
    },
    MorphKeySpec("00", "00", GlowingKeyVariant.NUMBER, 6, 1, 4, 0, contentDescription = "Double zero") {
      tap(viewModel::onDoubleZero)
    },
    MorphKeySpec("0", "0", GlowingKeyVariant.NUMBER, 6, 2, 4, 1) { tap { viewModel.onDigit("0") } },
    MorphKeySpec("dot", ".", GlowingKeyVariant.NUMBER, 6, 3, 4, 2, contentDescription = "Decimal point") {
      tap(viewModel::onDecimal)
    },
    MorphKeySpec("eq", "=", GlowingKeyVariant.EQUALS, 6, 4, 4, 3, contentDescription = "Equals") {
      tap(viewModel::onEquals)
    },
  )

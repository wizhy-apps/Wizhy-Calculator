package `in`.wizhy.calculator.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.BuildConfig
import `in`.wizhy.calculator.domain.math.AngleMode
import `in`.wizhy.calculator.ui.components.GlowingKeyCap
import `in`.wizhy.calculator.ui.components.GlowingKeyVariant
import `in`.wizhy.calculator.ui.components.rememberKeypadGlowController
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.delay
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
  var showAboutDialog by remember { mutableStateOf(false) }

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

  val sciProgressState =
    animateFloatAsState(
      targetValue = if (state.isScientificExpanded) 1f else 0f,
      animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
      label = "basicToSciMorph",
    )

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { _ ->
    Column(
      modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
      // Full-width tinted top bar (matches Dribbble reference: entire upper area shares tint)
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(WizhyTheme.colors.utilityStripBg)
            .statusBarsPadding()
            .padding(horizontal = 8.dp)
            .height(48.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { tap(viewModel::onToggleScientificMode) },
          modifier = Modifier.semantics { contentDescription = "Toggle scientific mode" },
        ) {
          Text(
            text = if (state.isScientificExpanded) "123" else "ƒ(x)",
            style = MaterialTheme.typography.titleMedium,
            fontSize = if (state.isScientificExpanded) 14.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
        }
        IconButton(
          onClick = { tap(onOpenConverterGrid) },
          modifier = Modifier.semantics { contentDescription = "Open unit converter" },
        ) {
          Icon(
            imageVector = Icons.Outlined.SwapHoriz,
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
            HorizontalDivider(
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
              modifier = Modifier.padding(horizontal = 12.dp),
            )
            DropdownMenuItem(
              text = {
                Text(
                  text = "About",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Info,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              },
              onClick = {
                menuExpanded = false
                showAboutDialog = true
              },
            )
          }
        }
      }

      // Single fixed-constraint container: Display glides smoothly on GPU above the bottom-anchored keypad
      val isInv = state.isInverseSci
      val currentTap by rememberUpdatedState<(action: () -> Unit) -> Unit>(::tap)
      val keys =
        remember(state.angleMode, isInv) {
          buildMorphKeys(
            angleMode = state.angleMode,
            isInverse = isInv,
            viewModel = viewModel,
            tap = { action -> currentTap(action) },
          )
        }

      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().weight(1f).clipToBounds(),
      ) {
        val density = LocalDensity.current
        val areaW = constraints.maxWidth.toFloat()
        val areaH = constraints.maxHeight.toFloat()
        val sidePadPx = with(density) { 12.dp.toPx() }
        val bottomPadPx = with(density) { 12.dp.toPx() }
        val keypadAreaW = (areaW - sidePadPx * 2f).coerceAtLeast(1f)

        val minDisplayH = with(density) { 104.dp.toPx() }
        val utilityToKeypadGapPx = with(density) { 12.dp.toPx() }
        val availableH = (areaH - bottomPadPx - minDisplayH - utilityToKeypadGapPx).coerceAtLeast(with(density) { 260.dp.toPx() })

        val basicGap = with(density) { 10.dp.toPx() }
        val sciGap = with(density) { 7.dp.toPx() }

        // Basic (4×5) geometry + 75%-height utility buttons
        val basicCellW = (keypadAreaW - basicGap * 3f) / 4f
        val basicCellH = (availableH - basicGap * 4f) / 5.75f
        val basicSize = minOf(basicCellW, basicCellH)
        val basicUtilityH = basicSize * 0.75f
        val basicTotalW = basicSize * 4f + basicGap * 3f
        val basicTotalH = basicSize * 5f + basicGap * 4f
        val basicOriginX = (areaW - basicTotalW) / 2f
        val basicOriginY = areaH - bottomPadPx - basicTotalH
        val basicTopAreaBottomY = basicOriginY - utilityToKeypadGapPx

        // Scientific (5×7) geometry + 75%-height utility buttons
        val sciCellW = (keypadAreaW - sciGap * 4f) / 5f
        val sciCellH = (availableH - sciGap * 6f) / 7.75f
        val sciSize = minOf(sciCellW, sciCellH)
        val sciUtilityH = sciSize * 0.75f
        val sciTotalW = sciSize * 5f + sciGap * 4f
        val sciTotalH = sciSize * 7f + sciGap * 6f
        val sciOriginX = (areaW - sciTotalW) / 2f
        val sciOriginY = areaH - bottomPadPx - sciTotalH
        val sciTopAreaBottomY = sciOriginY - utilityToKeypadGapPx

        val sharedTargetScale = if (basicSize > 0f) sciSize / basicSize else 1f
        val displayHeightDp =
          with(density) { (sciTopAreaBottomY - sciUtilityH - 4f).coerceAtLeast(minDisplayH).toDp() }
        val topAreaShiftPx = (sciTopAreaBottomY - basicTopAreaBottomY).coerceAtMost(0f) // negative = slides up for Sci
        val basicUtilityTopPx = basicTopAreaBottomY - basicUtilityH
        val sciUtilityTopPx = sciTopAreaBottomY - sciUtilityH
        val utilityTopAreaHeightDp = with(density) { basicTopAreaBottomY.coerceAtLeast(1f).toDp() }

        // Full-width tinted upper backdrop (gray in Dark mode, Warm Gray / Pure Cream in Light mode)
        // Covers the ENTIRE area from top edge down to right below the 4 utility buttons.
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(utilityTopAreaHeightDp)
              .align(Alignment.TopCenter)
              .zIndex(0f)
              .offset { IntOffset(0, (sciProgressState.value * topAreaShiftPx).roundToInt()) }
              .background(WizhyTheme.colors.utilityStripBg),
        )

        // Zero-recomposition GPU morph Layout (zIndex 1f — strictly BELOW display & utility row!)
        Layout(
          content = {
            keys.forEach { spec ->
              val isShared = spec.basicRow != null && spec.basicCol != null
              val targetRow = spec.basicRow ?: spec.sciRow
              val targetCol = spec.basicCol ?: spec.sciCol
              val staticCenter =
                if (isShared) {
                  Offset(
                    basicOriginX + targetCol * (basicSize + basicGap) + basicSize / 2f,
                    basicOriginY + targetRow * (basicSize + basicGap) + basicSize / 2f,
                  )
                } else {
                  Offset(
                    sciOriginX + spec.sciCol * (sciSize + sciGap) + sciSize / 2f,
                    sciOriginY + spec.sciRow * (sciSize + sciGap) + sciSize / 2f,
                  )
                }
              val fixedFontSp =
                when {
                  spec.isPlusKey -> 34.sp
                  spec.variant == GlowingKeyVariant.SCIENTIFIC ->
                    if (spec.label.length >= 4) 13.sp else 16.sp
                  spec.label == "AC" -> 21.sp
                  spec.label == "00" -> 23.sp
                  spec.label == "÷" || spec.label == "×" || spec.label == "−" || spec.label == "=" -> 29.sp
                  else -> 26.sp
                }

              GlowingKeyCap(
                label = spec.label,
                onClick = spec.onClick,
                variant = spec.variant,
                contentDescriptionText = spec.contentDescription,
                enabled = isShared || state.isScientificExpanded,
                isAccentText = spec.isAccentText,
                fontSize = fixedFontSp,
                fontWeight = if (spec.isPlusKey) FontWeight.SemiBold else null,
                glowController = glowController,
                glowEnabled = state.keyGlowEnabled,
                keyCenterInKeypad = staticCenter,
                iconContent =
                  if (spec.isBackspaceIcon) {
                    { tint ->
                      Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = "Backspace",
                        tint = tint,
                        modifier = Modifier.size(24.dp),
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
          val basicPx = basicSize.roundToInt().coerceAtLeast(1)
          val sciPx = sciSize.roundToInt().coerceAtLeast(1)

          val placeables =
            measurables.mapIndexed { idx, measurable ->
              val spec = keys[idx]
              val isShared = spec.basicRow != null && spec.basicCol != null
              val px = if (isShared) basicPx else sciPx
              measurable.measure(Constraints.fixed(px, px))
            }

          layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEachIndexed { idx, placeable ->
              val spec = keys[idx]
              val bRow = spec.basicRow
              val bCol = spec.basicCol
              val sciX = sciOriginX + spec.sciCol * (sciSize + sciGap)
              val sciY = sciOriginY + spec.sciRow * (sciSize + sciGap)

              if (bRow != null && bCol != null) {
                val bX = basicOriginX + bCol * (basicSize + basicGap)
                val bY = basicOriginY + bRow * (basicSize + basicGap)
                placeable.placeWithLayer(0, 0) {
                  val p = sciProgressState.value
                  transformOrigin = TransformOrigin(0f, 0f)
                  val s = lerp(1f, sharedTargetScale, p)
                  scaleX = s
                  scaleY = s
                  translationX = lerp(bX, sciX, p)
                  translationY = lerp(bY, sciY, p)
                }
              } else {
                val offsetX = if (spec.sciCol == 0) -sciSize * 0.4f else 0f
                val offsetY = if (spec.sciRow < 2) -sciSize * 0.4f else 0f
                placeable.placeWithLayer(0, 0) {
                  val p = sciProgressState.value
                  alpha = p
                  translationX = lerp(sciX + offsetX, sciX, p)
                  translationY = lerp(sciY + offsetY, sciY, p)
                }
              }
            }
          }
        }

        // Frameless Display inside the tinted upper area (placed AFTER keypad Layout for reliable taps!)
        CalculatorDisplay(
          state = state,
          onCopy = ::copyResult,
          onCursorPositionChange = viewModel::onCursorPositionChange,
          modifier =
            Modifier.fillMaxWidth()
              .height(displayHeightDp)
              .align(Alignment.TopEnd)
              .zIndex(2f)
              .padding(horizontal = 12.dp)
              .offset {
                val dy = (1f - sciProgressState.value) * (sciUtilityTopPx - basicUtilityTopPx) * -1f
                IntOffset(0, dy.roundToInt())
              },
        )

        // 4-Key Utility Row sitting directly inside the tinted upper area (no separate boxes).
        // Uses Modifier.offset + zIndex(3f) so every single tap hits immediately on the first click!
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .height(with(density) { basicUtilityH.coerceAtLeast(44f).toDp() })
              .align(Alignment.TopCenter)
              .zIndex(3f)
              .padding(horizontal = 12.dp)
              .offset {
                val p = sciProgressState.value
                val y = lerp(basicUtilityTopPx, sciUtilityTopPx + (sciUtilityH - basicUtilityH), p)
                IntOffset(0, y.roundToInt())
              }
              .graphicsLayer {
                val p = sciProgressState.value
                val targetScale = if (basicUtilityH > 0f) sciUtilityH / basicUtilityH else 1f
                transformOrigin = TransformOrigin(0.5f, 1f)
                val s = lerp(1f, targetScale, p)
                scaleX = s
                scaleY = s
              },
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          UtilityStripAction(
            contentDescription = "History",
            onClick = { tap(onOpenHistory) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          ) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = "History",
              tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
              modifier = Modifier.size(26.dp),
            )
          }
          UtilityStripAction(
            contentDescription = "Toggle sign",
            onClick = { tap(viewModel::onToggleSign) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          ) {
            Text(
              text = "±",
              fontSize = 25.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
            )
          }
          UtilityStripAction(
            contentDescription = "Smart brackets",
            onClick = { tap(viewModel::onSmartParenthesis) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          ) {
            Text(
              text = "( )",
              fontSize = 22.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
            )
          }
          UtilityStripAction(
            contentDescription = "Copy result",
            onClick = { tap(::copyResult) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = "Copy result",
              tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
              modifier = Modifier.size(24.dp),
            )
          }
        }
      }
    }
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      containerColor = WizhyTheme.colors.cardSurface,
      title = {
        Text(
          text = "Wizhy Calculator",
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
        )
      },
      text = {
        Text(
          text =
            "Version ${BuildConfig.VERSION_NAME}\n" +
              "Built by Wizhy Studio\n\n" +
              "Fast, clean, offline-first calculator with scientific mode, unit & currency converters, number systems, and financial tools.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(onClick = { showAboutDialog = false }) {
          Text("OK", color = WizhyTheme.colors.accent)
        }
      },
    )
  }
}

@Composable
private fun UtilityStripAction(
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun CalculatorDisplay(
  state: CalculatorUiState,
  onCopy: () -> Unit,
  onCursorPositionChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = WizhyTheme.colors
  val exprText = state.expression
  val isEvaluated = state.isJustEvaluated
  val clampedCursor = state.cursorPosition.coerceIn(0, exprText.length)
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current
  var exprTextLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
  var isDraggingCursor by remember { mutableStateOf(false) }
  var dragPointerX by remember { mutableFloatStateOf(0f) }

  // Lightweight blinking orange vertical cursor (avoids spinning Choreographer every frame at idle)
  var cursorVisible by remember { mutableStateOf(true) }
  LaunchedEffect(isEvaluated, isDraggingCursor) {
    if (isEvaluated || isDraggingCursor) {
      cursorVisible = true
      return@LaunchedEffect
    }
    while (true) {
      cursorVisible = true
      delay(550L)
      cursorVisible = false
      delay(550L)
    }
  }
  val cursorAlpha = if (cursorVisible) 1f else 0f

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
    modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    verticalArrangement = Arrangement.Bottom,
    horizontalAlignment = Alignment.End,
  ) {
    // Tappable expression line with exact movable orange cursor (never opens system keyboard)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End,
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState(), reverseScrolling = true),
    ) {
      if (exprText.isEmpty()) {
        if (!isEvaluated) {
          Box(
            modifier =
              Modifier.width(2.dp)
                .height((exprFontSize * 0.92f).dp)
                .graphicsLayer { alpha = cursorAlpha }
                .background(extended.cursorColor),
          )
        }
      } else {
        Box(
          modifier =
            Modifier.pointerInput(exprText) {
              detectTapGestures { offset ->
                val layout = exprTextLayout ?: return@detectTapGestures
                val tappedOffset = layout.getOffsetForPosition(offset)
                onCursorPositionChange(tappedOffset.coerceIn(0, exprText.length))
              }
            }.pointerInput(exprText, state.hapticEnabled) {
              detectHorizontalDragGestures(
                onDragStart = { startOffset ->
                  val layout = exprTextLayout ?: return@detectHorizontalDragGestures
                  isDraggingCursor = true
                  val maxW = layout.size.width.toFloat().coerceAtLeast(0f)
                  dragPointerX = startOffset.x.coerceIn(0f, maxW)
                  val idx =
                    layout.getOffsetForPosition(Offset(dragPointerX, startOffset.y))
                      .coerceIn(0, exprText.length)
                  if (idx != state.cursorPosition) {
                    onCursorPositionChange(idx)
                    if (state.hapticEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                  }
                },
                onDragEnd = { isDraggingCursor = false },
                onDragCancel = { isDraggingCursor = false },
                onHorizontalDrag = { change, dragAmount ->
                  val layout = exprTextLayout ?: return@detectHorizontalDragGestures
                  change.consume()
                  val maxW = layout.size.width.toFloat().coerceAtLeast(0f)
                  dragPointerX = (change.position.x).coerceIn(0f, maxW)
                  val idx =
                    layout.getOffsetForPosition(Offset(dragPointerX, change.position.y))
                      .coerceIn(0, exprText.length)
                  if (idx != state.cursorPosition) {
                    onCursorPositionChange(idx)
                    if (state.hapticEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                  }
                },
              )
            },
        ) {
          Text(
            text = exprText,
            style = MaterialTheme.typography.displayLarge,
            fontSize = exprFontSize.sp,
            lineHeight = (exprFontSize + 6f).sp,
            fontWeight = FontWeight.Normal,
            color = exprColor,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { exprTextLayout = it },
          )
          if (!isEvaluated) {
            val layout = exprTextLayout
            val targetCursorX =
              if (layout != null) {
                val safeIndex = clampedCursor.coerceIn(0, layout.layoutInput.text.length)
                layout.getCursorRect(safeIndex).left
              } else {
                0f
              }
            val displayCursorX by
              animateFloatAsState(
                targetValue = if (isDraggingCursor) dragPointerX else targetCursorX,
                animationSpec = tween(durationMillis = if (isDraggingCursor) 0 else 75),
                label = "cursorSlideX",
              )
            val cursorHeightDp = (exprFontSize * 0.92f).dp
            val lineCenterOffsetY =
              with(density) {
                val boxH = exprTextLayout?.size?.height?.toFloat() ?: 0f
                val cH = cursorHeightDp.toPx()
                ((boxH - cH) / 2f).coerceAtLeast(0f)
              }
            val handleSizePx = with(density) { 10.dp.toPx() }
            val cursorWidthPx = with(density) { 2.5.dp.toPx() }
            val activeAlpha = if (isDraggingCursor) 1f else cursorAlpha

            // Vertical orange cursor line (stays solid while dragging)
            Box(
              modifier =
                Modifier.width(if (isDraggingCursor) 2.5.dp else 2.dp)
                  .height(cursorHeightDp)
                  .graphicsLayer {
                    translationX = displayCursorX
                    translationY = lineCenterOffsetY
                    alpha = activeAlpha
                  }
                  .background(extended.cursorColor),
            )
            // Subtle teardrop handle dot at bottom tip so dragging is visually obvious
            Box(
              modifier =
                Modifier.size(10.dp)
                  .graphicsLayer {
                    translationX = displayCursorX - (handleSizePx - cursorWidthPx) / 2f
                    translationY =
                      lineCenterOffsetY + with(density) { cursorHeightDp.toPx() } - (handleSizePx * 0.25f)
                    scaleX = if (isDraggingCursor) 1.3f else 1f
                    scaleY = if (isDraggingCursor) 1.3f else 1f
                    alpha = if (isDraggingCursor) 1f else 0.72f
                  }
                  .background(extended.cursorColor, CircleShape),
            )
          }
        }
      }
    }

    // Live preview or promoted final result (tap to copy)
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
        fontWeight = FontWeight.Normal,
        color = if (state.errorMessage != null) MaterialTheme.colorScheme.error else resultColor,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onCopy() }
            .horizontalScroll(rememberScrollState(), reverseScrolling = true),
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

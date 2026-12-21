package `in`.wizhy.calculator.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.ads.AdBannerSlot
import `in`.wizhy.calculator.ads.AdPlacement
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.local.HistoryEntity
import `in`.wizhy.calculator.ui.components.EmptyStateView
import `in`.wizhy.calculator.ui.components.GlowingKeyCap
import `in`.wizhy.calculator.ui.components.GlowingKeyVariant
import `in`.wizhy.calculator.ui.components.rememberKeypadGlowController
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reference-matched History screen featuring scrollable dark rounded cards on the left
 * and a vertical mini operator rail (⌫, ÷, ×, −, +, =) on the right.
 */
@Composable
fun HistoryScreen(
  viewModel: HistoryViewModel,
  onReuseExpression: (String) -> Unit,
  onBack: () -> Unit = {},
  onOperatorAction: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showClearConfirm by remember { mutableStateOf(false) }
  val glowController = rememberKeypadGlowController(enabled = true)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      // Top bar: ← History | Trash icon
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
          text = "History",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        if (state.items.isNotEmpty()) {
          IconButton(onClick = { showClearConfirm = true }) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Clear all history",
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      // Main two-column body: History cards (left) + Mini operator rail (right)
      Row(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Left scrollable history list with subtle top fade
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (state.items.isEmpty()) {
            EmptyStateView(
              icon = Icons.Outlined.History,
              title = "No history yet",
              description = "Completed calculations will appear here.",
            )
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              reverseLayout = false,
              contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(state.items, key = { it.id }) { item ->
                ReferenceHistoryCard(
                  item = item,
                  onClick = {
                    val canReuse =
                      item.type == CalculationType.BASIC.name ||
                        item.type == CalculationType.SCIENTIFIC.name
                    if (canReuse) {
                      onReuseExpression(item.expression)
                    } else {
                      clipboardManager.setText(AnnotatedString(item.result))
                      scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("Copied: ${item.result}")
                      }
                    }
                  },
                )
              }
            }
            // Subtle top fade edge matching the reference video
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(24.dp)
                  .align(Alignment.TopCenter)
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          MaterialTheme.colorScheme.background,
                          Color.Transparent,
                        ),
                    ),
                  ),
            )
          }
        }

        // Right vertical mini operator rail (⌫, ÷, ×, −, +, =)
        Column(
          modifier = Modifier.width(62.dp).fillMaxHeight().padding(bottom = 6.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val ops = listOf("⌫", "÷", "×", "−", "+", "=")
          ops.forEach { symbol ->
            val isEquals = symbol == "="
            GlowingKeyCap(
              label = symbol,
              onClick = { onOperatorAction(symbol) },
              variant = if (isEquals) GlowingKeyVariant.EQUALS else GlowingKeyVariant.OPERATOR,
              contentDescriptionText =
                when (symbol) {
                  "⌫" -> "Backspace"
                  "÷" -> "Divide"
                  "×" -> "Multiply"
                  "−" -> "Subtract"
                  "+" -> "Add"
                  else -> "Equals"
                },
              fontSize = if (symbol == "+") 28.sp else 24.sp,
              glowController = glowController,
              glowEnabled = true,
              modifier = Modifier.fillMaxWidth().aspectRatio(1f),
              iconContent =
                if (symbol == "⌫") {
                  { tint ->
                    Icon(
                      imageVector = Icons.Outlined.Backspace,
                      contentDescription = "Backspace",
                      tint = tint,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                } else {
                  null
                },
            )
          }
        }
      }

      // AdMob-ready bottom banner slot (0dp when disabled)
      AdBannerSlot(placement = AdPlacement.HISTORY_BOTTOM)
    }
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      containerColor = WizhyTheme.colors.cardSurface,
      title = { Text("Clear all history?", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Text(
          "This will permanently remove all saved calculations from this device.",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearAll()
            showClearConfirm = false
          },
        ) {
          Text("Clear All", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text("Cancel", color = WizhyTheme.colors.accent)
        }
      },
    )
  }
}

@Composable
private fun ReferenceHistoryCard(
  item: HistoryEntity,
  onClick: () -> Unit,
) {
  val dateText =
    remember(item.timestampMillis) {
      SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(item.timestampMillis))
    }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(WizhyTheme.colors.cardSurface)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Text(
      text = item.expression,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = item.result,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = dateText,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
    )
  }
}

package `in`.wizhy.calculator.ui.history

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.local.HistoryEntity
import `in`.wizhy.calculator.ui.components.EmptyStateView
import `in`.wizhy.calculator.ui.components.WizhyGlassCard
import `in`.wizhy.calculator.ui.components.WizhyScreenHeader
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(
  viewModel: HistoryViewModel,
  onReuseExpression: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showClearConfirm by remember { mutableStateOf(false) }

  fun copyItem(item: HistoryEntity) {
    clipboardManager.setText(AnnotatedString(item.result))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar("Copied: ${item.result}")
    }
  }

  fun shareItem(item: HistoryEntity) {
    val text = "${item.expression} = ${item.result}"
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
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(WizhyDimens.SpaceLg),
      verticalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceMd),
    ) {
      WizhyScreenHeader(
        title = "History",
        subtitle = "Persistent offline calculation log",
        trailingContent = {
          if (state.items.isNotEmpty()) {
            IconButton(onClick = { showClearConfirm = true }) {
              Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = "Clear all history",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceXs),
      ) {
        FilterChip(
          selected = state.selectedFilter == null,
          onClick = { viewModel.setFilter(null) },
          label = { Text("All") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
        CalculationType.entries.forEach { type ->
          FilterChip(
            selected = state.selectedFilter == type,
            onClick = { viewModel.setFilter(type) },
            label = { Text(type.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
          )
        }
      }

      if (state.items.isEmpty()) {
        EmptyStateView(
          icon = Icons.Outlined.History,
          title = "No calculations yet",
          description =
            "Evaluated calculations from Basic & Scientific modes (and saved Tools/Converter items) will appear here.",
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(WizhyDimens.SpaceSm),
        ) {
          items(state.items, key = { it.id }) { item ->
            HistoryItemCard(
              item = item,
              canReuse =
                item.type == CalculationType.BASIC.name ||
                  item.type == CalculationType.SCIENTIFIC.name,
              onReuse = { onReuseExpression(item.expression) },
              onCopy = { copyItem(item) },
              onShare = { shareItem(item) },
              onDelete = { viewModel.deleteItem(item.id) },
            )
          }
        }
      }
    }
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Clear all history?") },
      text = { Text("This will permanently remove all saved calculations from this device.") },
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
        TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun HistoryItemCard(
  item: HistoryEntity,
  canReuse: Boolean,
  onReuse: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val dateText =
    remember(item.timestampMillis) {
      DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(item.timestampMillis))
    }

  WizhyGlassCard(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AssistChip(
        onClick = {},
        label = { Text(item.type, style = MaterialTheme.typography.labelSmall) },
      )
      Text(
        text = dateText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.height(WizhyDimens.SpaceXs))
    Text(
      text = item.expression,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = "= ${item.result}",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
    ) {
      if (canReuse) {
        IconButton(onClick = onReuse) {
          Icon(
            imageVector = Icons.Outlined.Replay,
            contentDescription = "Reuse calculation",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
      IconButton(onClick = onCopy) {
        Icon(
          imageVector = Icons.Outlined.ContentCopy,
          contentDescription = "Copy result",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
      IconButton(onClick = onShare) {
        Icon(
          imageVector = Icons.Outlined.Share,
          contentDescription = "Share calculation",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.Delete,
          contentDescription = "Delete entry",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

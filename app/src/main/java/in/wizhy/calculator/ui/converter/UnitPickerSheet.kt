package `in`.wizhy.calculator.ui.converter

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

data class PickerOption(
  val id: String,
  val label: String,
  val isSelected: Boolean = false,
)

/**
 * Reference-matched bottom sheet picker that smoothly slides UP from the bottom
 * and slides back DOWN on orange "Cancel", scrim tap, Back gesture, or selection.
 */
@Composable
fun AnimatedBottomPickerSheet(
  visible: Boolean,
  title: String,
  options: List<PickerOption>,
  showSearch: Boolean = false,
  showAlphaIndex: Boolean = false,
  onSelect: (PickerOption) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(enabled = visible) { onDismiss() }

  var query by remember(visible) { mutableStateOf("") }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  val filtered =
    remember(options, query) {
      if (query.isBlank()) options
      else options.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

  val availableLetters =
    remember(filtered) {
      filtered.mapNotNull { it.label.firstOrNull()?.uppercaseChar() }.distinct().sorted()
    }

  Box(modifier = Modifier.fillMaxSize()) {
    // Dimmed backdrop scrim
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(tween(220)),
      exit = fadeOut(tween(200)),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(WizhyTheme.colors.scrim)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onDismiss,
            ),
      )
    }

    // Bottom sheet sliding smoothly UP from bottom and DOWN on dismiss
    AnimatedVisibility(
      visible = visible,
      enter =
        slideInVertically(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          initialOffsetY = { it },
        ),
      exit =
        slideOutVertically(
          animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
          targetOffsetY = { it },
        ),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 240.dp, max = 640.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(WizhyTheme.colors.cardSurface)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            )
            .padding(top = 16.dp, bottom = 20.dp),
      ) {
        // Header: orange Cancel | Centered bold Title
        Box(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        ) {
          Text(
            text = "Cancel",
            style = MaterialTheme.typography.titleMedium,
            color = WizhyTheme.colors.accent,
            modifier =
              Modifier.align(Alignment.CenterStart)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onDismiss)
                .padding(vertical = 4.dp, horizontal = 4.dp),
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
          )
        }

        if (showSearch) {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(WizhyTheme.colors.cardPressed)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (query.isEmpty()) {
                Text(
                  text = "Search",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                  ),
                cursorBrush = SolidColor(WizhyTheme.colors.accent),
                modifier = Modifier.fillMaxWidth(),
              )
            }
            if (query.isNotEmpty()) {
              Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = "Clear search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { query = "" },
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
        ) {
          LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
          ) {
            itemsIndexed(filtered, key = { _, item -> item.id }) { index, item ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onSelect(item) }
                    .padding(horizontal = 20.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = item.label,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  color =
                    if (item.isSelected) WizhyTheme.colors.accent
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
              if (index < filtered.lastIndex) {
                HorizontalDivider(
                  color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                  modifier = Modifier.padding(horizontal = 20.dp),
                )
              }
            }
          }

          // Vertical A–Z quick-jump index rail (shown for Currency picker)
          if (showAlphaIndex && availableLetters.isNotEmpty() && query.isBlank()) {
            Column(
              modifier =
                Modifier.width(24.dp)
                  .fillMaxHeight()
                  .padding(end = 4.dp, top = 4.dp, bottom = 4.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              availableLetters.forEach { letter ->
                Text(
                  text = letter.toString(),
                  fontSize = 10.sp,
                  lineHeight = 13.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier =
                    Modifier.fillMaxWidth()
                      .clickable {
                        val targetIndex =
                          filtered.indexOfFirst {
                            it.label.firstOrNull()?.uppercaseChar() == letter
                          }
                        if (targetIndex >= 0) {
                          scope.launch { listState.animateScrollToItem(targetIndex) }
                        }
                      },
                )
              }
            }
          }
        }
      }
    }
  }
}

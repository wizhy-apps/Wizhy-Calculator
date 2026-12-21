package `in`.wizhy.calculator.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import `in`.wizhy.calculator.ui.theme.WizhyTheme

/**
 * Clean borderless surface for non-keypad cards and panels.
 * Frames and heavy shadows are intentionally omitted for a cleaner look.
 */
@Composable
fun WizhyGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = WizhyDimens.CardRadius,
  contentPadding: PaddingValues = PaddingValues(WizhyDimens.SpaceLg),
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(cornerRadius),
    color = WizhyTheme.colors.glassSurface,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

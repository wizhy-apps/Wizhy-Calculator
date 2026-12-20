package `in`.wizhy.calculator.ui.components

import androidx.compose.foundation.BorderStroke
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
 * Selective subtle glassmorphism surface for calculation displays, floating panels,
 * and non-keypad cards. Never used for calculator keypad buttons or dense forms.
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
    border = BorderStroke(1.dp, WizhyTheme.colors.glassBorder),
    tonalElevation = 0.dp,
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

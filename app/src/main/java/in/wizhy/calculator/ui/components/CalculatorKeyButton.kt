package `in`.wizhy.calculator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.wizhy.calculator.ui.theme.WizhyDimens
import `in`.wizhy.calculator.ui.theme.WizhyTheme

enum class KeyVariant {
  NUMBER,
  OPERATOR,
  EQUALS,
  UTILITY,
}

/**
 * Solid, high-contrast calculator key with a minimum 48dp+ touch target.
 * Glassmorphism is intentionally excluded from interactive keypad keys.
 */
@Composable
fun CalculatorKeyButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  variant: KeyVariant = KeyVariant.NUMBER,
  contentDescriptionText: String = label,
  enabled: Boolean = true,
) {
  val extended = WizhyTheme.colors
  val containerColor =
    when (variant) {
      KeyVariant.NUMBER -> extended.numberKey
      KeyVariant.OPERATOR -> extended.operatorKey
      KeyVariant.EQUALS -> extended.equalsKey
      KeyVariant.UTILITY -> extended.softSurface
    }
  val contentColor =
    when (variant) {
      KeyVariant.NUMBER -> extended.numberKeyContent
      KeyVariant.OPERATOR -> extended.operatorKeyContent
      KeyVariant.EQUALS -> extended.equalsKeyContent
      KeyVariant.UTILITY -> MaterialTheme.colorScheme.onSurfaceVariant
    }
  val border =
    if (variant == KeyVariant.NUMBER) {
      BorderStroke(1.dp, extended.border)
    } else {
      null
    }

  Button(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier
        .defaultMinSize(minWidth = WizhyDimens.MinTouchTarget, minHeight = WizhyDimens.KeyMinHeight)
        .semantics { contentDescription = contentDescriptionText },
    shape = RoundedCornerShape(WizhyDimens.KeyRadius),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
      ),
    border = border,
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    contentPadding = PaddingValues(horizontal = WizhyDimens.SpaceSm, vertical = WizhyDimens.SpaceMd),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = if (variant == KeyVariant.EQUALS) FontWeight.Bold else FontWeight.SemiBold,
    )
  }
}

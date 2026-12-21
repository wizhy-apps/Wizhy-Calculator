package `in`.wizhy.calculator.ui.components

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
import androidx.compose.ui.unit.TextUnit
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
 * Clean, borderless, high-contrast calculator key.
 * Supports compact sizing so Scientific mode fits on a single screen without scrolling.
 */
@Composable
fun CalculatorKeyButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  variant: KeyVariant = KeyVariant.NUMBER,
  contentDescriptionText: String = label,
  enabled: Boolean = true,
  compact: Boolean = false,
  labelFontSize: TextUnit = TextUnit.Unspecified,
  boldLabel: Boolean = (variant == KeyVariant.EQUALS),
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

  val baseStyle =
    if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge

  Button(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier
        .defaultMinSize(
          minWidth = if (compact) 40.dp else WizhyDimens.MinTouchTarget,
          minHeight = if (compact) 0.dp else WizhyDimens.KeyMinHeight,
        )
        .semantics { contentDescription = contentDescriptionText },
    shape = RoundedCornerShape(if (compact) 12.dp else WizhyDimens.KeyRadius),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
      ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    contentPadding =
      if (compact) {
        PaddingValues(horizontal = 2.dp, vertical = 2.dp)
      } else {
        PaddingValues(horizontal = WizhyDimens.SpaceSm, vertical = WizhyDimens.SpaceSm)
      },
  ) {
    Text(
      text = label,
      style = baseStyle,
      fontSize = if (labelFontSize != TextUnit.Unspecified) labelFontSize else baseStyle.fontSize,
      fontWeight = if (boldLabel) FontWeight.Bold else FontWeight.SemiBold,
      maxLines = 1,
    )
  }
}

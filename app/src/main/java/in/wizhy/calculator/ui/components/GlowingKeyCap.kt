package `in`.wizhy.calculator.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import `in`.wizhy.calculator.ui.theme.WizhyTheme

enum class GlowingKeyVariant {
  NUMBER,
  OPERATOR,
  SCIENTIFIC,
  EQUALS,
}

/**
 * Reference-matched backlit glass keycap.
 * Draws a radial dark/light disc with a subtle ambient rim sheen that blooms brightly on press
 * and catches gentle proximity spillover from neighboring tapped keys via KeypadGlowController.
 */
@Composable
fun GlowingKeyCap(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  variant: GlowingKeyVariant = GlowingKeyVariant.NUMBER,
  contentDescriptionText: String = label,
  enabled: Boolean = true,
  isAccentText: Boolean = false,
  fontSize: TextUnit = TextUnit.Unspecified,
  fontWeight: FontWeight? = null,
  shape: Shape = CircleShape,
  isPill: Boolean = false,
  glowController: KeypadGlowController? = null,
  glowEnabled: Boolean = true,
  keyCenterInKeypad: Offset? = null,
  iconContent: (@Composable (tint: Color) -> Unit)? = null,
) {
  val extended = WizhyTheme.colors
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.94f else 1f,
      animationSpec = tween(durationMillis = 90),
      label = "keyPressScale",
    )

  var localCenter by remember { mutableStateOf(Offset.Zero) }

  LaunchedEffect(isPressed) {
    if (isPressed && enabled && glowEnabled && glowController != null) {
      glowController.emitPulse(keyCenterInKeypad ?: localCenter)
    }
  }

  val textColor =
    when {
      !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
      variant == GlowingKeyVariant.EQUALS -> extended.equalsKeyContent
      isAccentText -> extended.accent
      variant == GlowingKeyVariant.SCIENTIFIC -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
      else -> extended.numberKeyContent
    }

  val baseFontStyle =
    when (variant) {
      GlowingKeyVariant.SCIENTIFIC -> MaterialTheme.typography.titleMedium
      else -> MaterialTheme.typography.headlineMedium
    }

  val resolvedWeight =
    fontWeight
      ?: when (variant) {
        GlowingKeyVariant.EQUALS -> FontWeight.SemiBold
        GlowingKeyVariant.OPERATOR -> FontWeight.Medium
        else -> FontWeight.Normal
      }

  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
          alpha = if (enabled) 1f else 0.48f
        }
        .onGloballyPositioned { coords ->
          val pos = coords.positionInParent()
          val w = coords.size.width.toFloat()
          val h = coords.size.height.toFloat()
          localCenter = Offset(pos.x + w / 2f, pos.y + h / 2f)
        }
        .clip(shape)
        .drawWithCache {
          val w = size.width
          val h = size.height
          val center = Offset(w / 2f, h / 2f)
          val radius = minOf(w, h) / 2f
          val corner = CornerRadius(radius, radius)
          val baseStrokePx = 1.dp.toPx()
          val glowStrokeBoostPx = 0.9.dp.toPx()

          val equalsBgBrush =
            if (variant == GlowingKeyVariant.EQUALS) {
              Brush.verticalGradient(
                colors = listOf(extended.equalsKeyHighlight, extended.equalsKey),
                startY = 0f,
                endY = h,
              )
            } else null

          val keyFillBrush =
            if (variant != GlowingKeyVariant.EQUALS) {
              Brush.radialGradient(
                colors = listOf(extended.keyCenter, extended.keyRim),
                center = center,
                radius = maxOf(w, h) * 0.62f,
              )
            } else null

          onDrawBehind {
            val glowAmount =
              if (glowEnabled && glowController != null) {
                val queryCenter = keyCenterInKeypad ?: localCenter
                maxOf(
                  if (isPressed) 1f else 0f,
                  glowController.intensityAt(queryCenter, radius),
                )
              } else {
                if (isPressed) 0.65f else 0f
              }

            if (variant == GlowingKeyVariant.EQUALS && equalsBgBrush != null) {
              drawRoundRect(
                brush = equalsBgBrush,
                cornerRadius = corner,
              )
              if (glowAmount > 0.01f) {
                drawRoundRect(
                  brush =
                    Brush.radialGradient(
                      colors =
                        listOf(
                          Color.White.copy(alpha = 0.34f * glowAmount),
                          Color.Transparent,
                        ),
                      center = center,
                      radius = radius * 1.15f,
                    ),
                  cornerRadius = corner,
                )
              }
            } else if (keyFillBrush != null) {
              // Subtle radial disc fill (darker center → softly lit backlit rim)
              drawRoundRect(
                brush = keyFillBrush,
                cornerRadius = corner,
              )

              // Active touch & neighbor spillover radial backlight bloom
              if (glowAmount > 0.01f) {
                drawRoundRect(
                  brush =
                    Brush.radialGradient(
                      colors =
                        listOf(
                          extended.keyActiveGlow.copy(alpha = 0.08f * glowAmount),
                          extended.keyActiveGlow.copy(alpha = 0.42f * glowAmount),
                        ),
                      center = center,
                      radius = maxOf(w, h) * 0.56f,
                    ),
                  cornerRadius = corner,
                )
              }

              // Crisp luminous glass rim sheen (ambient + bright boost on active glow)
              val rimAlphaBoost = glowAmount * 0.62f
              drawRoundRect(
                brush =
                  Brush.radialGradient(
                    colors =
                      listOf(
                        Color.Transparent,
                        extended.keyAmbientRim.copy(
                          alpha = (extended.keyAmbientRim.alpha + rimAlphaBoost).coerceAtMost(0.85f),
                        ),
                      ),
                    center = center,
                    radius = maxOf(w, h) * 0.65f,
                  ),
                cornerRadius = corner,
                style = Stroke(width = (baseStrokePx + glowAmount * glowStrokeBoostPx)),
              )
            }
          }
        }
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          enabled = enabled,
          role = Role.Button,
          onClick = {
            if (enabled && glowEnabled && glowController != null) {
              glowController.emitPulse(keyCenterInKeypad ?: localCenter)
            }
            onClick()
          },
        )
        .semantics { contentDescription = contentDescriptionText },
    contentAlignment = Alignment.Center,
  ) {
    if (iconContent != null) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        iconContent(textColor)
      }
    } else {
      Text(
        text = label,
        style = baseFontStyle,
        color = textColor,
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize else baseFontStyle.fontSize,
        fontWeight = resolvedWeight,
        maxLines = 1,
      )
    }
  }
}

val PillKeyShape: Shape = RoundedCornerShape(percent = 50)

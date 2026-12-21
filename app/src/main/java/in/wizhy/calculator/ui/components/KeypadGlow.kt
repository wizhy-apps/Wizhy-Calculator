package `in`.wizhy.calculator.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Represents a single decaying backlight pulse emitted when a key is pressed.
 */
class GlowPulse(
  val center: Offset,
  val startNanos: Long,
  val durationNanos: Long = GLOW_DURATION_NANOS,
) {
  companion object {
    const val GLOW_DURATION_NANOS: Long = 420_000_000L // ~420ms smooth backlit trail
  }
}

/**
 * Tracks active and recently released touch glow pulses across a keypad container.
 * Enables both bright pressed-key backlight AND subtle ambient spillover onto adjacent key rims,
 * closely matching the OnePlus/OxygenOS calculator backlight effect.
 */
class KeypadGlowController {
  private val pulses = mutableStateListOf<GlowPulse>()
  var frameNanos by mutableLongStateOf(0L)
    private set

  val hasActivePulses: Boolean
    get() = pulses.isNotEmpty()

  fun emitPulse(centerInKeypad: Offset) {
    val now = if (frameNanos > 0L) frameNanos else System.nanoTime()
    pulses.add(GlowPulse(center = centerInKeypad, startNanos = now))
    // Keep pulse buffer bounded during ultra-fast multi-key typing
    if (pulses.size > 10) {
      pulses.removeAt(0)
    }
  }

  /**
   * Computes combined glow intensity [0f..1f] at a given key center using smooth cubic-out decay
   * and radial proximity falloff so adjacent key rims catch a soft ambient bleed.
   */
  fun intensityAt(
    keyCenter: Offset,
    keyRadiusPx: Float,
    maxBleedMultiplier: Float = 2.6f,
  ): Float {
    val now = frameNanos
    if (pulses.isEmpty() || now == 0L) return 0f
    var maxGlow = 0f
    val maxDist = (keyRadiusPx * maxBleedMultiplier).coerceAtLeast(1f)
    for (pulse in pulses) {
      val elapsed = now - pulse.startNanos
      if (elapsed < 0L || elapsed >= pulse.durationNanos) continue
      val t = (elapsed.toFloat() / pulse.durationNanos.toFloat()).coerceIn(0f, 1f)
      // Smooth exponential-like fade out
      val timeAlpha = (1f - t).pow(1.85f)
      val dx = keyCenter.x - pulse.center.x
      val dy = keyCenter.y - pulse.center.y
      val dist = sqrt(dx * dx + dy * dy)
      val spatialAlpha =
        when {
          dist <= keyRadiusPx * 0.55f -> 1f
          dist >= maxDist -> 0f
          else -> {
            val norm = (dist - keyRadiusPx * 0.55f) / (maxDist - keyRadiusPx * 0.55f)
            ((1f - norm).pow(2.2f)) * 0.42f // soft ambient bleed onto neighbor rims
          }
        }
      val contribution = timeAlpha * spatialAlpha
      if (contribution > maxGlow) maxGlow = contribution
    }
    return maxGlow.coerceIn(0f, 1f)
  }

  fun pruneExpired(nowNanos: Long) {
    frameNanos = nowNanos
    pulses.removeAll { (nowNanos - it.startNanos) >= it.durationNanos }
  }
}

@Composable
fun rememberKeypadGlowController(enabled: Boolean): KeypadGlowController {
  val controller = remember { KeypadGlowController() }
  LaunchedEffect(enabled, controller.hasActivePulses) {
    if (!enabled) return@LaunchedEffect
    while (controller.hasActivePulses) {
      withFrameNanos { now ->
        controller.pruneExpired(now)
      }
    }
  }
  return controller
}

package `in`.wizhy.calculator.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Reusable ad banner slot that collapses cleanly to 0dp when ads are disabled.
 * When AdMob is enabled later, render the adaptive AndroidView(AdView) inside this composable
 * without modifying any screen layout.
 */
@Composable
fun AdBannerSlot(
  placement: AdPlacement,
  modifier: Modifier = Modifier,
  enabled: Boolean = AdConfig.adsEnabled,
) {
  if (!enabled) return
  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.Center,
  ) {
    // Future AdMob Adaptive Banner AndroidView mounts here using AdConfig.bannerUnitIdFor(placement).
  }
}

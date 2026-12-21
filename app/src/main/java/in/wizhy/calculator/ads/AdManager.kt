package `in`.wizhy.calculator.ads

import android.app.Activity

/**
 * Abstraction layer for future Google AdMob integration.
 * Swap NoOpAdManager with AdMobManager inside AppContainer when enabling monetization.
 */
interface AdManager {
  val isAdsEnabled: Boolean

  fun initialize()

  fun isConsentRequired(): Boolean = false

  fun loadInterstitial(placement: AdPlacement) {}

  fun showInterstitialIfEligible(
    activity: Activity?,
    placement: AdPlacement,
    onDismissed: () -> Unit = {},
  ) {
    onDismissed()
  }
}

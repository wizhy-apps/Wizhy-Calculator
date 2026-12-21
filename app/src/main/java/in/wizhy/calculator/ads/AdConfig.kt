package `in`.wizhy.calculator.ads

/**
 * Centralized monetization configuration.
 * Keep adsEnabled = false until the Google AdMob integration phase.
 * Never commit live production AdMob unit IDs to public repositories.
 */
object AdConfig {
  const val adsEnabled: Boolean = false
  const val useTestAds: Boolean = true

  // Placeholder unit IDs (replace via BuildConfig / local config during AdMob integration)
  const val testBannerUnitId: String = "ca-app-pub-3940256099942544/9214589741"
  const val testInterstitialUnitId: String = "ca-app-pub-3940256099942544/1033173712"

  fun bannerUnitIdFor(placement: AdPlacement): String =
    if (useTestAds) testBannerUnitId else ""
}

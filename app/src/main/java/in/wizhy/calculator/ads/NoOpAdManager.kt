package `in`.wizhy.calculator.ads

/**
 * Default zero-dependency AdManager used while offline / ads are disabled.
 */
class NoOpAdManager : AdManager {
  override val isAdsEnabled: Boolean = false

  override fun initialize() {
    // No-op until AdMob SDK is integrated.
  }
}

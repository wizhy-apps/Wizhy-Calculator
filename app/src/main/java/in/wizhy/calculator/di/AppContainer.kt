package `in`.wizhy.calculator.di

import android.content.Context
import `in`.wizhy.calculator.ads.AdManager
import `in`.wizhy.calculator.ads.NoOpAdManager
import `in`.wizhy.calculator.data.local.WizhyDatabase
import `in`.wizhy.calculator.data.preferences.PreferencesRepository
import `in`.wizhy.calculator.data.repository.HistoryRepository

class AppContainer(context: Context) {
  private val database: WizhyDatabase by lazy { WizhyDatabase.getInstance(context) }
  val historyRepository: HistoryRepository by lazy { HistoryRepository(database.historyDao()) }
  val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(context) }
  val adManager: AdManager by lazy { NoOpAdManager() }
}

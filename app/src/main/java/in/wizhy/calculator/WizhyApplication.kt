package `in`.wizhy.calculator

import android.app.Application
import `in`.wizhy.calculator.di.AppContainer

class WizhyApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}

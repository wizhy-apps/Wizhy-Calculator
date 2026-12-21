package `in`.wizhy.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calculator.data.preferences.UserPreferences
import `in`.wizhy.calculator.ui.navigation.WizhyAppShell
import `in`.wizhy.calculator.ui.theme.WizhyTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as WizhyApplication).container
    container.adManager.initialize()

    setContent {
      val prefs by
        container.preferencesRepository.preferences.collectAsStateWithLifecycle(
          initialValue = UserPreferences(),
        )
      WizhyTheme(
        themeMode = prefs.themeMode,
        accentTheme = prefs.accentTheme,
        lightPalette = prefs.lightPalette,
      ) {
        WizhyAppShell(appContainer = container)
      }
    }
  }
}

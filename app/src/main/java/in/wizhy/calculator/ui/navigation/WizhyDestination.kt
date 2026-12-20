package `in`.wizhy.calculator.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Five primary destinations in Wizhy Calculator V1.
 */
enum class WizhyDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  CALCULATE(
    route = "calculate",
    label = "Calculate",
    selectedIcon = Icons.Rounded.Calculate,
    unselectedIcon = Icons.Outlined.Calculate,
  ),
  CONVERT(
    route = "convert",
    label = "Convert",
    selectedIcon = Icons.Rounded.SwapHoriz,
    unselectedIcon = Icons.Outlined.SwapHoriz,
  ),
  TOOLS(
    route = "tools",
    label = "Tools",
    selectedIcon = Icons.Rounded.Build,
    unselectedIcon = Icons.Outlined.Build,
  ),
  HISTORY(
    route = "history",
    label = "History",
    selectedIcon = Icons.Rounded.History,
    unselectedIcon = Icons.Outlined.History,
  ),
  SETTINGS(
    route = "settings",
    label = "Settings",
    selectedIcon = Icons.Rounded.Settings,
    unselectedIcon = Icons.Outlined.Settings,
  ),
}

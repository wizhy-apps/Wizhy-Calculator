package `in`.wizhy.calculator.ui.navigation

/**
 * Five primary destinations in Wizhy Calculator V1.
 */
enum class WizhyDestination(
  val route: String,
  val label: String,
) {
  CALCULATE(
    route = "calculate",
    label = "Calculate",
  ),
  CONVERT(
    route = "convert",
    label = "Convert",
  ),
  TOOLS(
    route = "tools",
    label = "Tools",
  ),
  HISTORY(
    route = "history",
    label = "History",
  ),
  SETTINGS(
    route = "settings",
    label = "Settings",
  ),
}

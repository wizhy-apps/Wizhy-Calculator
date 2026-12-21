package `in`.wizhy.calculator.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.wizhy.calculator.di.AppContainer
import `in`.wizhy.calculator.ui.calculator.CalculatorScreen
import `in`.wizhy.calculator.ui.calculator.CalculatorViewModel
import `in`.wizhy.calculator.ui.converter.ConverterDetailScreen
import `in`.wizhy.calculator.ui.converter.ConverterViewModel
import `in`.wizhy.calculator.ui.converter.UnitConverterGridScreen
import `in`.wizhy.calculator.ui.history.HistoryScreen
import `in`.wizhy.calculator.ui.history.HistoryViewModel
import `in`.wizhy.calculator.ui.settings.SettingsScreen
import `in`.wizhy.calculator.ui.settings.SettingsViewModel
import `in`.wizhy.calculator.ui.tools.ToolsScreen
import `in`.wizhy.calculator.ui.tools.ToolsViewModel

private const val ROUTE_CONVERT_DETAIL = "convert_detail"

/**
 * Full-screen reference-matched navigation shell (no bottom bar).
 * Uses smooth horizontal slide transitions matching the reference calculator video.
 */
@Composable
fun WizhyAppShell(
  appContainer: AppContainer,
  modifier: Modifier = Modifier,
  navController: NavHostController = rememberNavController(),
) {
  val calculatorViewModel: CalculatorViewModel =
    viewModel(
      factory =
        CalculatorViewModel.provideFactory(
          historyRepository = appContainer.historyRepository,
          preferencesRepository = appContainer.preferencesRepository,
        ),
    )
  val converterViewModel: ConverterViewModel =
    viewModel(
      factory =
        ConverterViewModel.provideFactory(
          historyRepository = appContainer.historyRepository,
          preferencesRepository = appContainer.preferencesRepository,
        ),
    )
  val toolsViewModel: ToolsViewModel =
    viewModel(
      factory =
        ToolsViewModel.provideFactory(
          historyRepository = appContainer.historyRepository,
          preferencesRepository = appContainer.preferencesRepository,
        ),
    )
  val historyViewModel: HistoryViewModel =
    viewModel(factory = HistoryViewModel.provideFactory(appContainer.historyRepository))
  val settingsViewModel: SettingsViewModel =
    viewModel(
      factory =
        SettingsViewModel.provideFactory(
          preferencesRepository = appContainer.preferencesRepository,
          historyRepository = appContainer.historyRepository,
        ),
    )

  val slideSpec = tween<IntOffset>(durationMillis = 260, easing = FastOutSlowInEasing)
  val fadeSpec = tween<Float>(durationMillis = 200)

  NavHost(
    navController = navController,
    startDestination = WizhyDestination.CALCULATE.route,
    modifier = modifier.fillMaxSize(),
    enterTransition = {
      slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = slideSpec,
      ) + fadeIn(animationSpec = fadeSpec)
    },
    exitTransition = {
      slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = slideSpec,
        targetOffset = { it / 4 },
      ) + fadeOut(animationSpec = fadeSpec)
    },
    popEnterTransition = {
      slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = slideSpec,
        initialOffset = { it / 4 },
      ) + fadeIn(animationSpec = fadeSpec)
    },
    popExitTransition = {
      slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = slideSpec,
      ) + fadeOut(animationSpec = fadeSpec)
    },
  ) {
    composable(WizhyDestination.CALCULATE.route) {
      CalculatorScreen(
        viewModel = calculatorViewModel,
        onOpenConverterGrid = {
          navController.navigate(WizhyDestination.CONVERT.route) { launchSingleTop = true }
        },
        onOpenHistory = {
          navController.navigate(WizhyDestination.HISTORY.route) { launchSingleTop = true }
        },
        onOpenSettings = {
          navController.navigate(WizhyDestination.SETTINGS.route) { launchSingleTop = true }
        },
      )
    }

    composable(WizhyDestination.CONVERT.route) {
      UnitConverterGridScreen(
        onBack = { navController.popBackStack() },
        onOpenCurrency = {
          converterViewModel.openCurrency()
          navController.navigate(ROUTE_CONVERT_DETAIL) { launchSingleTop = true }
        },
        onOpenNumberSystem = {
          converterViewModel.openNumberSystem()
          navController.navigate(ROUTE_CONVERT_DETAIL) { launchSingleTop = true }
        },
        onOpenUnitCategory = { category ->
          converterViewModel.selectCategory(category)
          navController.navigate(ROUTE_CONVERT_DETAIL) { launchSingleTop = true }
        },
        onOpenTool = { tab ->
          toolsViewModel.selectTab(tab)
          navController.navigate(WizhyDestination.TOOLS.route) { launchSingleTop = true }
        },
      )
    }

    composable(ROUTE_CONVERT_DETAIL) {
      ConverterDetailScreen(
        viewModel = converterViewModel,
        onBack = { navController.popBackStack() },
      )
    }

    composable(WizhyDestination.TOOLS.route) {
      ToolsScreen(
        viewModel = toolsViewModel,
        onBack = { navController.popBackStack() },
      )
    }

    composable(WizhyDestination.HISTORY.route) {
      HistoryScreen(
        viewModel = historyViewModel,
        onBack = { navController.popBackStack() },
        onReuseExpression = { expr ->
          calculatorViewModel.reuseExpression(expr)
          navController.popBackStack()
        },
        onOperatorAction = { symbol ->
          when (symbol) {
            "⌫" -> calculatorViewModel.onBackspace()
            "=" -> calculatorViewModel.onEquals()
            else -> calculatorViewModel.onOperator(symbol)
          }
          navController.popBackStack()
        },
      )
    }

    composable(WizhyDestination.SETTINGS.route) {
      SettingsScreen(
        viewModel = settingsViewModel,
        onBack = { navController.popBackStack() },
      )
    }
  }
}

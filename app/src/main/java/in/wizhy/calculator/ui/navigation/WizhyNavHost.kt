package `in`.wizhy.calculator.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import `in`.wizhy.calculator.di.AppContainer
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.ui.calculator.CalculatorScreen
import `in`.wizhy.calculator.ui.calculator.CalculatorViewModel
import `in`.wizhy.calculator.ui.converter.ConverterDetailScreen
import `in`.wizhy.calculator.ui.converter.ConverterViewModel
import `in`.wizhy.calculator.ui.converter.UnitConverterGridScreen
import `in`.wizhy.calculator.ui.history.HistoryScreen
import `in`.wizhy.calculator.ui.history.HistoryViewModel
import `in`.wizhy.calculator.ui.settings.SettingsScreen
import `in`.wizhy.calculator.ui.settings.SettingsViewModel
import `in`.wizhy.calculator.ui.tools.ToolTab
import `in`.wizhy.calculator.ui.tools.ToolsScreen
import `in`.wizhy.calculator.ui.tools.ToolsViewModel

private const val ARG_MODE = "mode"
private const val ARG_CATEGORY = "category"
private const val ARG_TAB = "tab"
private const val MODE_CURRENCY = "currency"
private const val MODE_NUMBER_SYSTEM = "number_system"
private const val MODE_UNITS = "units"
private const val ROUTE_CONVERT_DETAIL = "convert_detail?$ARG_MODE={$ARG_MODE}&$ARG_CATEGORY={$ARG_CATEGORY}"
private const val ROUTE_TOOLS_WITH_TAB = "tools?$ARG_TAB={$ARG_TAB}"

/**
 * Full-screen reference-matched navigation shell (no bottom bar).
 * Secondary ViewModels are scoped to their destinations so cold start only creates CalculatorViewModel.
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
          navController.navigate("convert_detail?$ARG_MODE=$MODE_CURRENCY") { launchSingleTop = true }
        },
        onOpenNumberSystem = {
          navController.navigate("convert_detail?$ARG_MODE=$MODE_NUMBER_SYSTEM") { launchSingleTop = true }
        },
        onOpenUnitCategory = { category ->
          navController.navigate("convert_detail?$ARG_MODE=$MODE_UNITS&$ARG_CATEGORY=${category.name}") {
            launchSingleTop = true
          }
        },
        onOpenTool = { tab ->
          navController.navigate("tools?$ARG_TAB=${tab.name}") { launchSingleTop = true }
        },
      )
    }

    composable(
      route = ROUTE_CONVERT_DETAIL,
      arguments =
        listOf(
          navArgument(ARG_MODE) {
            type = NavType.StringType
            defaultValue = MODE_UNITS
          },
          navArgument(ARG_CATEGORY) {
            type = NavType.StringType
            defaultValue = UnitCategory.LENGTH.name
          },
        ),
    ) { backStackEntry ->
      val converterViewModel: ConverterViewModel =
        viewModel(
          factory =
            ConverterViewModel.provideFactory(
              historyRepository = appContainer.historyRepository,
              preferencesRepository = appContainer.preferencesRepository,
            ),
        )
      val mode = backStackEntry.arguments?.getString(ARG_MODE)
      val categoryName = backStackEntry.arguments?.getString(ARG_CATEGORY)
      var initialized by rememberSaveable { mutableStateOf(false) }
      LaunchedEffect(initialized) {
        if (!initialized) {
          when (mode) {
            MODE_CURRENCY -> converterViewModel.openCurrency()
            MODE_NUMBER_SYSTEM -> converterViewModel.openNumberSystem()
            else -> {
              val category =
                categoryName?.let { runCatching { UnitCategory.valueOf(it) }.getOrNull() }
                  ?: UnitCategory.LENGTH
              converterViewModel.selectCategory(category)
            }
          }
          initialized = true
        }
      }
      ConverterDetailScreen(
        viewModel = converterViewModel,
        onBack = { navController.popBackStack() },
      )
    }

    composable(
      route = ROUTE_TOOLS_WITH_TAB,
      arguments =
        listOf(
          navArgument(ARG_TAB) {
            type = NavType.StringType
            nullable = true
            defaultValue = null
          },
        ),
    ) { backStackEntry ->
      val toolsViewModel: ToolsViewModel =
        viewModel(
          factory =
            ToolsViewModel.provideFactory(
              historyRepository = appContainer.historyRepository,
              preferencesRepository = appContainer.preferencesRepository,
            ),
        )
      val tabName = backStackEntry.arguments?.getString(ARG_TAB)
      var initialized by rememberSaveable { mutableStateOf(false) }
      LaunchedEffect(initialized) {
        if (!initialized) {
          tabName?.let { runCatching { ToolTab.valueOf(it) }.getOrNull() }?.let { tab ->
            toolsViewModel.selectTab(tab)
          }
          initialized = true
        }
      }
      ToolsScreen(
        viewModel = toolsViewModel,
        onBack = { navController.popBackStack() },
      )
    }

    composable(WizhyDestination.HISTORY.route) {
      val historyViewModel: HistoryViewModel =
        viewModel(factory = HistoryViewModel.provideFactory(appContainer.historyRepository))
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
      val settingsViewModel: SettingsViewModel =
        viewModel(
          factory =
            SettingsViewModel.provideFactory(
              preferencesRepository = appContainer.preferencesRepository,
              historyRepository = appContainer.historyRepository,
            ),
        )
      SettingsScreen(
        viewModel = settingsViewModel,
        onBack = { navController.popBackStack() },
      )
    }
  }
}

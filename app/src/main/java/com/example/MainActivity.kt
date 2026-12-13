package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.MainViewModel
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.calculator.CalculatorStateHolder
import com.example.ui.converter.UnitConverterScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.date.DateToolsScreen
import com.example.ui.financial.FinancialToolsScreen
import com.example.ui.health.HealthToolsScreen
import com.example.ui.history.HistoryScreen
import com.example.ui.math.MathToolsScreen
import com.example.ui.navigation.CalculatorRoute
import com.example.ui.navigation.DateRoute
import com.example.ui.navigation.FinancialRoute
import com.example.ui.navigation.HealthRoute
import com.example.ui.navigation.HistoryRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.MathToolsRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.UnitConverterRoute
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.CalcHubTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CalcHubApp()
    }
  }
}

private data class BottomNavTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val route: Any,
  val testTag: String,
)

@Composable
fun CalcHubApp(mainViewModel: MainViewModel = viewModel()) {
  val settings by mainViewModel.settings.collectAsStateWithLifecycle()
  val history by mainViewModel.history.collectAsStateWithLifecycle()
  val calculatorStateHolder = remember { CalculatorStateHolder() }

  CalcHubTheme(
    themeMode = settings.themeMode,
    accentColor = settings.accentColor,
  ) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val topTabs = remember {
      listOf(
        BottomNavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home, HomeRoute, "nav_home"),
        BottomNavTab("Calc", Icons.Rounded.Calculate, Icons.Outlined.Calculate, CalculatorRoute(), "nav_calc"),
        BottomNavTab("Convert", Icons.Rounded.Straighten, Icons.Outlined.Straighten, UnitConverterRoute(), "nav_convert"),
        BottomNavTab("History", Icons.Rounded.History, Icons.Outlined.History, HistoryRoute, "nav_history"),
        BottomNavTab("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, SettingsRoute, "nav_settings"),
      )
    }

    fun navigateTopTab(route: Any) {
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }

    fun openToolById(toolId: String) {
      mainViewModel.recordRecentTool(toolId)
      when {
        toolId == "normal_calc" -> {
          calculatorStateHolder.setScientificMode(false)
          navController.navigate(CalculatorRoute(initialScientific = false)) { launchSingleTop = true }
        }
        toolId == "scientific_calc" -> {
          calculatorStateHolder.setScientificMode(true)
          navController.navigate(CalculatorRoute(initialScientific = true)) { launchSingleTop = true }
        }
        toolId == "unit_converter" -> {
          navController.navigate(UnitConverterRoute(null)) { launchSingleTop = true }
        }
        toolId.startsWith("unit_") -> {
          navController.navigate(UnitConverterRoute(toolId.removePrefix("unit_"))) { launchSingleTop = true }
        }
        toolId in setOf("bmi", "bmr_calories", "ideal_weight", "body_fat", "water_intake", "waist_height") -> {
          navController.navigate(HealthRoute(toolId)) { launchSingleTop = true }
        }
        toolId in setOf("date_diff", "date_add_sub", "age_calc", "countdown", "time_duration", "working_days") -> {
          navController.navigate(DateRoute(toolId)) { launchSingleTop = true }
        }
        toolId in setOf("simple_interest", "compound_interest", "emi", "loan_repayment", "gst", "discount", "profit_loss", "percent_change", "tip_split", "savings") -> {
          navController.navigate(FinancialRoute(toolId)) { launchSingleTop = true }
        }
        toolId.startsWith("math_") -> {
          navController.navigate(MathToolsRoute(toolId)) { launchSingleTop = true }
        }
        toolId == "history" -> {
          navigateTopTab(HistoryRoute)
        }
      }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useNavRail) {
            NavigationBar {
              topTabs.forEach { tab ->
                val selected = when (tab.route) {
                  is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                  is CalculatorRoute -> currentDestination?.hasRoute<CalculatorRoute>() == true
                  is UnitConverterRoute -> currentDestination?.hasRoute<UnitConverterRoute>() == true
                  is HistoryRoute -> currentDestination?.hasRoute<HistoryRoute>() == true
                  is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                  else -> false
                }
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label, maxLines = 1) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useNavRail) {
            NavigationRail(modifier = Modifier.fillMaxHeight()) {
              topTabs.forEach { tab ->
                val selected = when (tab.route) {
                  is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                  is CalculatorRoute -> currentDestination?.hasRoute<CalculatorRoute>() == true
                  is UnitConverterRoute -> currentDestination?.hasRoute<UnitConverterRoute>() == true
                  is HistoryRoute -> currentDestination?.hasRoute<HistoryRoute>() == true
                  is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                  else -> false
                }
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTopTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label, maxLines = 1) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            NavHost(
              navController = navController,
              startDestination = HomeRoute,
            ) {
              composable<HomeRoute> {
                DashboardScreen(
                  settings = settings,
                  historyCount = history.size,
                  onOpenTool = ::openToolById,
                  onToggleFavorite = mainViewModel::toggleFavoriteTool,
                  onTogglePin = mainViewModel::togglePinnedTool,
                  onOpenSettings = { navigateTopTab(SettingsRoute) },
                )
              }

              composable<CalculatorRoute> { entry ->
                val route = entry.toRoute<CalculatorRoute>()
                LaunchedEffect(route.initialScientific) {
                  calculatorStateHolder.setScientificMode(route.initialScientific)
                }
                CalculatorScreen(
                  stateHolder = calculatorStateHolder,
                  settings = settings,
                  recentHistory = history,
                  onToggleAngleMode = mainViewModel::setAngleMode,
                  onCommitHistory = mainViewModel::saveHistory,
                  onOpenHistory = { navigateTopTab(HistoryRoute) },
                )
              }

              composable<UnitConverterRoute> { entry ->
                val route = entry.toRoute<UnitConverterRoute>()
                UnitConverterScreen(
                  initialCategoryId = route.initialCategoryId,
                  settings = settings,
                  isFavorite = "unit_converter" in settings.favoriteToolIds,
                  onToggleFavorite = { mainViewModel.toggleFavoriteTool("unit_converter") },
                  isPinned = "unit_converter" in settings.pinnedToolIds,
                  onTogglePin = { mainViewModel.togglePinnedTool("unit_converter") },
                  onSaveHistory = mainViewModel::saveHistory,
                  onBack = if (navController.previousBackStackEntry != null) { { navController.popBackStack() } } else null,
                )
              }

              composable<HealthRoute> { entry ->
                val route = entry.toRoute<HealthRoute>()
                val toolKey = route.initialToolId ?: "bmi"
                HealthToolsScreen(
                  initialToolId = route.initialToolId,
                  settings = settings,
                  isFavorite = toolKey in settings.favoriteToolIds,
                  onToggleFavorite = { mainViewModel.toggleFavoriteTool(toolKey) },
                  isPinned = toolKey in settings.pinnedToolIds,
                  onTogglePin = { mainViewModel.togglePinnedTool(toolKey) },
                  onSaveHistory = mainViewModel::saveHistory,
                  onBack = { navController.popBackStack() },
                )
              }

              composable<DateRoute> { entry ->
                val route = entry.toRoute<DateRoute>()
                val toolKey = route.initialToolId ?: "date_diff"
                DateToolsScreen(
                  initialToolId = route.initialToolId,
                  isFavorite = toolKey in settings.favoriteToolIds,
                  onToggleFavorite = { mainViewModel.toggleFavoriteTool(toolKey) },
                  isPinned = toolKey in settings.pinnedToolIds,
                  onTogglePin = { mainViewModel.togglePinnedTool(toolKey) },
                  onSaveHistory = mainViewModel::saveHistory,
                  onBack = { navController.popBackStack() },
                )
              }

              composable<FinancialRoute> { entry ->
                val route = entry.toRoute<FinancialRoute>()
                val toolKey = route.initialToolId ?: "emi"
                FinancialToolsScreen(
                  initialToolId = route.initialToolId,
                  settings = settings,
                  isFavorite = toolKey in settings.favoriteToolIds,
                  onToggleFavorite = { mainViewModel.toggleFavoriteTool(toolKey) },
                  isPinned = toolKey in settings.pinnedToolIds,
                  onTogglePin = { mainViewModel.togglePinnedTool(toolKey) },
                  onSaveHistory = mainViewModel::saveHistory,
                  onBack = { navController.popBackStack() },
                )
              }

              composable<MathToolsRoute> { entry ->
                val route = entry.toRoute<MathToolsRoute>()
                val toolKey = route.initialToolId ?: "math_percentage"
                MathToolsScreen(
                  initialToolId = route.initialToolId,
                  settings = settings,
                  isFavorite = toolKey in settings.favoriteToolIds,
                  onToggleFavorite = { mainViewModel.toggleFavoriteTool(toolKey) },
                  isPinned = toolKey in settings.pinnedToolIds,
                  onTogglePin = { mainViewModel.togglePinnedTool(toolKey) },
                  onSaveHistory = mainViewModel::saveHistory,
                  onBack = { navController.popBackStack() },
                )
              }

              composable<HistoryRoute> {
                HistoryScreen(
                  history = history,
                  onToggleFavorite = mainViewModel::toggleHistoryFavorite,
                  onDelete = mainViewModel::deleteHistoryItem,
                  onClearAll = mainViewModel::clearHistory,
                  onUseExpression = { expr ->
                    calculatorStateHolder.loadExpression(expr, settings)
                    navigateTopTab(CalculatorRoute())
                  },
                )
              }

              composable<SettingsRoute> {
                SettingsScreen(
                  settings = settings,
                  onSetThemeMode = mainViewModel::setThemeMode,
                  onSetAccentColor = mainViewModel::setAccentColor,
                  onSetDecimalPrecision = mainViewModel::setDecimalPrecision,
                  onSetUseGrouping = mainViewModel::setUseGrouping,
                  onSetHaptic = mainViewModel::setHapticFeedback,
                  onSetSound = mainViewModel::setSoundEffects,
                  onSetAngleMode = mainViewModel::setAngleMode,
                  onClearHistory = mainViewModel::clearHistory,
                  onResetSettings = mainViewModel::resetSettings,
                )
              }
            }
          }
        }
      }
    }
  }
}

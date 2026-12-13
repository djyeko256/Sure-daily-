package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.ApexViewModel
import com.example.ui.components.TipDetailBottomSheet
import com.example.ui.navigation.ApexRoutes
import com.example.ui.screens.DailyTipsScreen
import com.example.ui.screens.PackagesScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.ApexOddsTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      ApexOddsTheme(darkTheme = true) {
        ApexOddsApp()
      }
    }
  }
}

private data class NavTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navTabs =
  listOf(
    NavTab(
      route = ApexRoutes.ROUTE_TIPS,
      labelRes = R.string.nav_daily_tips,
      selectedIcon = Icons.Rounded.Bolt,
      unselectedIcon = Icons.Outlined.Bolt,
      testTag = "nav_tab_tips",
    ),
    NavTab(
      route = ApexRoutes.ROUTE_PACKAGES,
      labelRes = R.string.nav_packages,
      selectedIcon = Icons.Rounded.Layers,
      unselectedIcon = Icons.Outlined.Layers,
      testTag = "nav_tab_packages",
    ),
    NavTab(
      route = ApexRoutes.ROUTE_STATS,
      labelRes = R.string.nav_success_rates,
      selectedIcon = Icons.Rounded.Analytics,
      unselectedIcon = Icons.Outlined.Analytics,
      testTag = "nav_tab_stats",
    ),
  )

@Composable
fun ApexOddsApp(viewModel: ApexViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ApexRoutes.ROUTE_TIPS

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    viewModel.checkDailyTipsRollover()
  }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            navTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        Box(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = ApexRoutes.ROUTE_TIPS,
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
          ) {
            composable(ApexRoutes.ROUTE_TIPS) {
              DailyTipsScreen(
                uiState = uiState,
                onSelectDateFilter = viewModel::selectDateFilter,
                onSelectPackageFilter = viewModel::selectPackageFilter,
                onOpenTipDetail = { tip -> viewModel.openTipDetail(tip.id) },
                onToggleBookmark = viewModel::toggleBookmark,
                onRefreshDailyTips = viewModel::regenerateDailyAiTips,
              )
            }
            composable(ApexRoutes.ROUTE_PACKAGES) {
              PackagesScreen(
                packageStats = uiState.packageStats,
                onOpenPackageTips = { pkg ->
                  viewModel.jumpToPackageTips(pkg)
                  navigateToTab(ApexRoutes.ROUTE_TIPS)
                },
              )
            }
            composable(ApexRoutes.ROUTE_STATS) {
              StatsScreen(
                uiState = uiState,
                onSelectStatsPackage = viewModel::selectStatsPackageFilter,
                onSelectStatsOutcome = viewModel::selectStatsOutcomeFilter,
                onOpenTipDetail = { tip -> viewModel.openTipDetail(tip.id) },
              )
            }
          }
        }
      }
    }
  }

  val activeDetail = uiState.selectedTipDetail
  if (activeDetail != null) {
    TipDetailBottomSheet(
      tip = activeDetail,
      onDismiss = viewModel::closeTipDetail,
      onStatusChange = { newStatus -> viewModel.updateTipStatus(activeDetail.id, newStatus) },
      onToggleBookmark = { viewModel.toggleBookmark(activeDetail) },
      onDeleteCustomTip = { viewModel.deleteTip(activeDetail.id) },
    )
  }
}

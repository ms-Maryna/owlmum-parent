package ie.dkit.owlmum.ui.navigation

import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ie.dkit.owlmum.ui.home.HomeScreen
import ie.dkit.owlmum.ui.nights.NightDetailScreen
import ie.dkit.owlmum.ui.nights.NightsScreen
import ie.dkit.owlmum.ui.settings.SettingsScreen
import ie.dkit.owlmum.ui.tips.TipsScreen
import java.time.LocalDate

enum class OwlMumDestination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Filled.Home),
    NIGHTS("nights", "History", Icons.Filled.CalendarMonth),
    TIPS("tips", "Tips", Icons.Filled.Lightbulb),
    SETTINGS("settings", "Settings", Icons.Filled.Settings)
}

private const val NIGHT_DETAIL_ROUTE = "night/{date}"
private const val TAG = "OwlMumNavigation"

/**
 * Root composable. Adapts navigation to the window size:
 * Compact -> bottom NavigationBar, Medium/Expanded -> side NavigationRail.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwlMumApp(
    windowWidth: WindowWidthSizeClass,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentDestination = when {
        currentRoute == NIGHT_DETAIL_ROUTE -> OwlMumDestination.NIGHTS
        else -> OwlMumDestination.entries.firstOrNull { it.route == currentRoute } ?: OwlMumDestination.HOME
    }

    val navigateTo: (OwlMumDestination) -> Unit = { destination ->
        Log.d(TAG, "Navigate to ${destination.route}")
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openNight: (LocalDate) -> Unit = { date ->
        Log.d(TAG, "Open night $date")
        navController.navigate("night/$date")
    }

    if (windowWidth == WindowWidthSizeClass.Compact) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    OwlMumDestination.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = dest == currentDestination,
                            onClick = { navigateTo(dest) },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        ) { padding ->
            OwlMumNavHost(
                navController, windowWidth, openNight,
                Modifier
                    .padding(padding)
                    .consumeWindowInsets(padding)
            )
        }
    } else {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                OwlMumDestination.entries.forEach { dest ->
                    NavigationRailItem(
                        selected = dest == currentDestination,
                        onClick = { navigateTo(dest) },
                        icon = { Icon(dest.icon, contentDescription = null) },
                        label = { Text(dest.label) }
                    )
                }
            }
            OwlMumNavHost(navController, windowWidth, openNight, Modifier.weight(1f))
        }
    }
}

@Composable
private fun OwlMumNavHost(
    navController: NavHostController,
    windowWidth: WindowWidthSizeClass,
    openNight: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = OwlMumDestination.HOME.route,
        modifier = modifier
    ) {
        composable(OwlMumDestination.HOME.route) {
            HomeScreen(onOpenNight = openNight)
        }
        composable(OwlMumDestination.NIGHTS.route) {
            NightsScreen(windowWidth = windowWidth, onNightClick = openNight)
        }
        composable(
            route = NIGHT_DETAIL_ROUTE,
            arguments = listOf(navArgument("date") { type = NavType.StringType }),
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start) },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End) }
        ) { entry ->
            val date = LocalDate.parse(entry.arguments?.getString("date") ?: LocalDate.now().toString())
            NightDetailScreen(night = date, onBack = { navController.navigateUp() })
        }
        composable(OwlMumDestination.TIPS.route) {
            TipsScreen()
        }
        composable(OwlMumDestination.SETTINGS.route) {
            SettingsScreen()
        }
    }
}

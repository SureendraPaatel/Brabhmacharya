package com.brabhmacharya.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.presentation.analytics.AnalyticsScreen
import com.presentation.dashboard.DashboardScreen
import com.presentation.goals.GoalsScreen
import com.presentation.journal.JournalListScreen
import com.presentation.resources.ResourceDetailScreen
import com.presentation.resources.ResourcesScreen
import com.presentation.settings.SettingsScreen
import com.presentation.tracker.TrackerScreen

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToTracker = { navController.navigate(Screen.Tracker.route) },
                onNavigateToJournal = { navController.navigate(Screen.Journal.route) },
                onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToResources = { navController.navigate(Screen.Resources.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        
        composable(Screen.Tracker.route) {
            TrackerScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Journal.route) {
            JournalListScreen(
                onJournalClick = { journalId ->
                    navController.navigate(Screen.JournalDetail.createRoute(journalId))
                },
                onNavigateBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Goals.route) {
            GoalsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Resources.route) {
            ResourcesScreen(
                onNavigateBack = { navController.navigateUp() },
                onResourceClick = { resourceId ->
                    navController.navigate(Screen.ResourceDetail.createRoute(resourceId))
                }
            )
        }
        
        composable(
            route = Screen.ResourceDetail.route,
            arguments = listOf(navArgument("resourceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val resourceId = backStackEntry.arguments?.getString("resourceId") ?: return@composable
            ResourceDetailScreen(
                resourceId = resourceId,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}

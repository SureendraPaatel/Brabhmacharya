package com.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.presentation.screen.achievements.AchievementsScreen
import com.presentation.screen.analytics.AnalyticsScreen
import com.presentation.screen.dashboard.DashboardScreen
import com.presentation.screen.goals.GoalsScreen
import com.presentation.screen.journal.CreateEditJournalScreen
import com.presentation.screen.journal.JournalDetailScreen
import com.presentation.screen.journal.JournalListScreen
import com.presentation.screen.milestone.MilestoneCelebrationScreen
import com.presentation.screen.onboarding.OnboardingScreen
import com.presentation.screen.profile.ProfileScreen
import com.presentation.screen.resources.ResourceDetailScreen
import com.presentation.screen.resources.ResourcesScreen
import com.presentation.screen.settings.SettingsScreen
import com.presentation.screen.tracker.TrackerScreen

@Composable
fun AppNavHost(
    startDestination: String = Screen.Dashboard.route,
    navController: NavHostController = rememberNavController()
) {
    val screensWithBottomBar = setOf(
        Screen.Dashboard.route,
        Screen.Tracker.route,
        Screen.JournalList.route,
        Screen.Goals.route,
        Screen.Analytics.route,
        Screen.Achievements.route,
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = screensWithBottomBar.any { route ->
        currentDestination?.hierarchy?.any { it.route == route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onOnboardingComplete = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToTracker = { navController.navigate(Screen.Tracker.route) },
                    onNavigateToJournal = { navController.navigate(Screen.JournalList.route) },
                    onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                    onNavigateToResources = { navController.navigate(Screen.Resources.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.Tracker.route) {
                TrackerScreen()
            }
            composable(Screen.JournalList.route) {
                JournalListScreen(
                    onNavigateToDetail = { id -> navController.navigate(Screen.JournalDetail.createRoute(id)) },
                    onNavigateToCreate = { navController.navigate(Screen.JournalCreate.route) }
                )
            }
            composable(
                route = Screen.JournalDetail.route,
                arguments = listOf(navArgument("journalId") { type = NavType.LongType })
            ) { backStackEntry ->
                val journalId = backStackEntry.arguments?.getLong("journalId") ?: -1L
                JournalDetailScreen(
                    journalId = journalId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { id -> navController.navigate(Screen.JournalEdit.createRoute(id)) }
                )
            }
            composable(Screen.JournalCreate.route) {
                CreateEditJournalScreen(
                    journalId = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.JournalEdit.route,
                arguments = listOf(navArgument("journalId") { type = NavType.LongType })
            ) { backStackEntry ->
                val journalId = backStackEntry.arguments?.getLong("journalId") ?: -1L
                CreateEditJournalScreen(
                    journalId = journalId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Goals.route) {
                GoalsScreen()
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    onNavigateToMilestoneCelebration = { days ->
                        navController.navigate(Screen.MilestoneCelebration.createRoute(days))
                    }
                )
            }
            composable(Screen.Resources.route) {
                ResourcesScreen(
                    onNavigateToDetail = { id -> navController.navigate(Screen.ResourceDetail.createRoute(id)) }
                )
            }
            composable(
                route = Screen.ResourceDetail.route,
                arguments = listOf(navArgument("resourceId") { type = NavType.StringType })
            ) { backStackEntry ->
                val resourceId = backStackEntry.arguments?.getString("resourceId") ?: ""
                ResourceDetailScreen(
                    resourceId = resourceId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onNavigateToAchievements = { navController.navigate(Screen.Achievements.route) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Achievements.route) {
                AchievementsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.MilestoneCelebration.route,
                arguments = listOf(navArgument("days") { type = NavType.IntType })
            ) { backStackEntry ->
                val days = backStackEntry.arguments?.getInt("days") ?: 0
                MilestoneCelebrationScreen(
                    days = days,
                    onDismiss = { navController.popBackStack() }
                )
            }
        }
    }
}

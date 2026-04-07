package com.presentation.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object Tracker : Screen("tracker")
    object JournalList : Screen("journal_list")
    object JournalDetail : Screen("journal_detail/{journalId}") {
        fun createRoute(journalId: Long) = "journal_detail/$journalId"
    }
    object JournalCreate : Screen("journal_create")
    object JournalEdit : Screen("journal_edit/{journalId}") {
        fun createRoute(journalId: Long) = "journal_edit/$journalId"
    }
    object Goals : Screen("goals")
    object Analytics : Screen("analytics")
    object Resources : Screen("resources")
    object ResourceDetail : Screen("resource_detail/{resourceId}") {
        fun createRoute(resourceId: String) = "resource_detail/$resourceId"
    }
    object Settings : Screen("settings")
    object Profile : Screen("profile")
    object Achievements : Screen("achievements")
    object MilestoneCelebration : Screen("milestone_celebration/{days}") {
        fun createRoute(days: Int) = "milestone_celebration/$days"
    }
}

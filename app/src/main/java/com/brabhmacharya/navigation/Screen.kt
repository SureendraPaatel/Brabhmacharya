package com.brabhmacharya.navigation
sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Tracker : Screen("tracker")
    data object Journal : Screen("journal")
    data object JournalDetail : Screen("journal/{journalId}") {
        fun createRoute(journalId: Long) = "journal/$journalId"
    }
    data object Goals : Screen("goals")
    data object Analytics : Screen("analytics")
    data object Resources : Screen("resources")
    data object ResourceDetail : Screen("resource/{resourceId}") {
        fun createRoute(resourceId: String) = "resource/$resourceId"
    }
    data object Settings : Screen("settings")
}
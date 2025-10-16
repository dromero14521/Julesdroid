package com.jules.app.navigation

sealed class Screen(val route: String) {
    object SourceSelection : Screen("source_selection")
    object SessionList : Screen("session_list/{sourceName}") {
        fun createRoute(sourceName: String) = "session_list/$sourceName"
    }
    object SessionDetail : Screen("session_detail/{sessionId}") {
        fun createRoute(sessionId: String) = "session_detail/$sessionId"
    }
    object Settings : Screen("settings")
}
package com.weathersnap.ui.navigation

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report/{weatherJson}") {
        fun createRoute(weatherJson: String): String {
            val encoded = java.net.URLEncoder.encode(weatherJson, "UTF-8")
            return "create_report/$encoded"
        }
    }
    object Camera : Screen("camera")
    object Reports : Screen("reports")
}

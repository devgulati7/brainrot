package com.antibrainrot.app.ui.navigation

import java.net.URLEncoder

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Browser : Screen("browser/{platformId}?url={url}") {
        fun createRoute(platformId: String, url: String? = null): String {
            return if (url != null) {
                "browser/$platformId?url=${URLEncoder.encode(url, "UTF-8")}"
            } else {
                "browser/$platformId?url="
            }
        }
    }
    object Focus : Screen("focus")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
    object PermissionsSetup : Screen("permissions_setup")
}

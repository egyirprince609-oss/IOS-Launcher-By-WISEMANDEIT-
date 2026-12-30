package com.example.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val PERMISSIONS = "permissions"

    // Main bottom tabs
    const val HOME = "home"
    const val CUSTOMIZE = "customize"
    const val STORAGE = "storage"
    const val PREMIUM = "premium"
    const val SETTINGS = "settings"

    // Dedicated sub-features
    const val NOTIFICATION_POPUP = "notification_popup"
    const val NOTIFICATION_CENTER = "notification_center"
    const val HOME_INDICATOR = "home_indicator"
    const val APP_SWITCHER = "app_switcher"
    const val HOME_SCREEN_CUSTOMIZER = "home_screen_customizer"
    const val EDITIONS = "editions"
    const val CLOUD_BACKUP = "cloud_backup"
    const val HELP_CENTER = "help_center"
    const val PRIVACY_POLICY = "privacy_policy"
    const val TERMS = "terms"
    const val PER_APP_NOTIFICATIONS = "per_app_notifications"
    const val PRICING_RESEARCH = "pricing_research"

    val bottomTabRoutes = setOf(HOME, CUSTOMIZE, STORAGE, PREMIUM, SETTINGS)
}

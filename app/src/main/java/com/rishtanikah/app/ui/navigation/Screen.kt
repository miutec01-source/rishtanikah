package com.rishtanikah.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object AddProfile : Screen("add_profile?profileId={profileId}") {
        fun createRoute(profileId: String? = null) = 
            if (profileId != null) "add_profile?profileId=$profileId" else "add_profile"
    }
    object Register : Screen("register")
    object ContactHistory : Screen("contact_history")
    object ProfileDetails : Screen("profile_details/{profileId}") {
        fun createRoute(profileId: String) = "profile_details/$profileId"
    }
    object Matching : Screen("matching/{profileId}") {
        fun createRoute(profileId: String) = "matching/$profileId"
    }
    object PendingApplications : Screen("pending_applications")
}

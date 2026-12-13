package com.rishtanikah.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rishtanikah.app.ui.auth.LoginScreen
import com.rishtanikah.app.ui.dashboard.DashboardScreen
import com.rishtanikah.app.ui.profile.ProfileFormScreen
import com.rishtanikah.app.ui.register.RegisterScreen
import com.rishtanikah.app.ui.details.ProfileDetailsScreen
import com.rishtanikah.app.ui.matching.MatchingScreen
import com.rishtanikah.app.ui.history.ContactHistoryScreen
import com.rishtanikah.app.ui.splash.SplashScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateNext = { isLoggedIn ->
                    val nextRoute = if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToAddProfile = { navController.navigate(Screen.AddProfile.createRoute(null)) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToMatching = { navController.navigate(Screen.Register.route) },
                onNavigateToPending = { navController.navigate(Screen.PendingApplications.route) },
                onNavigateToHistory = { navController.navigate(Screen.ContactHistory.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.AddProfile.route,
            arguments = listOf(navArgument("profileId") { 
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId")
            ProfileFormScreen(
                profileId = profileId,
                onBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onProfileClick = { profileId: String ->
                    navController.navigate(Screen.ProfileDetails.createRoute(profileId))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.ProfileDetails.route,
            arguments = listOf(navArgument("profileId") { type = NavType.StringType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId") ?: return@composable
            ProfileDetailsScreen(
                profileId = profileId,
                onBack = { navController.popBackStack() },
                onNavigateToMatching = { id: String ->
                    navController.navigate(Screen.Matching.createRoute(id))
                },
                onNavigateToEdit = { id: String ->
                    navController.navigate(Screen.AddProfile.createRoute(id))
                },
                onDeleteSuccess = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.Matching.route,
            arguments = listOf(navArgument("profileId") { type = NavType.StringType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId") ?: return@composable
            MatchingScreen(
                profileId = profileId,
                onBack = { navController.popBackStack() },
                onProfileClick = { matchedId: String ->
                    navController.navigate(Screen.ProfileDetails.createRoute(matchedId))
                }
            )
        }
        composable(Screen.PendingApplications.route) {
            RegisterScreen(
                statusFilter = "pending",
                onProfileClick = { profileId: String ->
                    navController.navigate(Screen.ProfileDetails.createRoute(profileId))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ContactHistory.route) {
            ContactHistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

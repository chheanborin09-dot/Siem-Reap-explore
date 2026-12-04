package com.group2.exploresiemreap.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group2.exploresiemreap.data.seed.SeedData
import com.group2.exploresiemreap.ui.admin.AdminReviewScreen
import com.group2.exploresiemreap.ui.admin.AdminViewModel
import com.group2.exploresiemreap.ui.admin.SuggestPlaceScreen
import com.group2.exploresiemreap.ui.auth.AuthViewModel
import com.group2.exploresiemreap.ui.auth.SignInScreen
import com.group2.exploresiemreap.ui.home.HomeScreen
import com.group2.exploresiemreap.ui.places.PlaceDetailScreen
import com.group2.exploresiemreap.ui.saved.SavedViewModel
import com.group2.exploresiemreap.ui.settings.SettingsViewModel

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = viewModel(),
    savedViewModel: SavedViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.currentUser != null) "home" else "signin"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("signin") {
            SignInScreen(
                authViewModel = authViewModel,
                onNavigateToHome = {
                    savedViewModel.reloadForCurrentUser()
                    adminViewModel.checkAdminRole()
                    navController.navigate("home") {
                        popUpTo("signin") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                authViewModel = authViewModel,
                savedViewModel = savedViewModel,
                settingsViewModel = settingsViewModel,
                onSignOut = {
                    authViewModel.signOut {
                        savedViewModel.reloadForCurrentUser()
                        adminViewModel.checkAdminRole()
                        navController.navigate("signin") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                onPlaceClick = { place ->
                    navController.navigate("detail/${place.id}")
                },
                onSuggestPlace = { navController.navigate("suggest") },
                isAdmin = adminViewModel.isAdmin,
                onOpenAdmin = { navController.navigate("admin") }
            )
        }

        composable("suggest") {
            SuggestPlaceScreen(
                adminViewModel = adminViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("admin") {
            AdminReviewScreen(
                adminViewModel = adminViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "detail/{placeId}",
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId")
            val place = SeedData.places.find { it.id == placeId }
            if (place != null) {
                PlaceDetailScreen(
                    place = place,
                    isSaved = savedViewModel.isSaved(place.id),
                    formattedDistance = settingsViewModel.formatDistance(place.distanceKm),
                    onToggleSave = { savedViewModel.toggleSave(place.id) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
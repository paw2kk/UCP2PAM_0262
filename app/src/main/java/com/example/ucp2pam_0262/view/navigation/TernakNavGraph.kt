package com.example.ucp2pam_0262.view.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ucp2pam_0262.view.screen.DetailHewanScreen
import com.example.ucp2pam_0262.view.screen.FormHewanScreen
import com.example.ucp2pam_0262.view.screen.HomeScreen
import com.example.ucp2pam_0262.view.screen.LoginScreen
import com.example.ucp2pam_0262.view.screen.RegisterScreen
import com.example.ucp2pam_0262.viewmodel.AuthViewModel
import com.example.ucp2pam_0262.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    hewanViewModel: HewanViewModel = viewModel()
) {
    val startDestination = if (authViewModel.isLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.DetailHewan.createRoute(hewanId))
                },
                onNavigateToAdd = {
                    hewanViewModel.clearSelectedHewan()
                    navController.navigate(Screen.FormHewan.createRoute(null))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            DetailHewanScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.FormHewan.createRoute(id))
                },
                onSessionExpired = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.FormHewan.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId > 0) rawId else null
            FormHewanScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

package com.example.uno.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uno.feature.auth.presentation.login.LoginRoute
import com.example.uno.feature.auth.presentation.startup.StartupRoute
import com.example.uno.feature.dashboard.presentation.DashboardRoute
import com.example.uno.feature.movements.presentation.detail.MovementDetailRoute
import com.example.uno.feature.movements.presentation.list.MovementsRoute
import com.example.uno.feature.security.presentation.SecurityCenterRoute

@Composable
fun BankNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = BankDestination.Startup.route,
        modifier = modifier,
    ) {
        composable(BankDestination.Startup.route) {
            StartupRoute(
                viewModel = hiltViewModel(),
                onNavigateToLogin = {
                    navController.navigate(BankDestination.Login.route) {
                        popUpTo(BankDestination.Startup.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(BankDestination.Dashboard.route) {
                        popUpTo(BankDestination.Startup.route) { inclusive = true }
                    }
                },
            )
        }

        composable(BankDestination.Login.route) {
            LoginRoute(
                viewModel = hiltViewModel(),
                onLoginSuccess = {
                    navController.navigate(BankDestination.Dashboard.route) {
                        popUpTo(BankDestination.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(BankDestination.Dashboard.route) {
            DashboardRoute(
                viewModel = hiltViewModel(),
                onOpenMovements = { navController.navigate(BankDestination.Movements.route) },
                onOpenSecurity = { navController.navigate(BankDestination.SecurityCenter.route) },
            )
        }

        composable(BankDestination.Movements.route) {
            MovementsRoute(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onOpenDetail = { movementId ->
                    navController.navigate(BankDestination.MovementDetail.createRoute(movementId))
                },
            )
        }

        composable(
            route = BankDestination.MovementDetail.route,
            arguments = listOf(navArgument("movementId") { type = NavType.StringType }),
        ) {
            MovementDetailRoute(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(BankDestination.SecurityCenter.route) {
            SecurityCenterRoute(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(BankDestination.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }
    }
}

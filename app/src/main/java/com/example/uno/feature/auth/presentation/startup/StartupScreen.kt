package com.example.uno.feature.auth.presentation.startup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uno.core.designsystem.BankLoadingState

@Composable
fun StartupRoute(
    viewModel: StartupViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit,
) {
    val destination = viewModel.destination.collectAsStateWithLifecycle().value

    LaunchedEffect(destination) {
        when (destination) {
            StartupDestination.Dashboard -> onNavigateToDashboard()
            StartupDestination.Login -> onNavigateToLogin()
            StartupDestination.Loading -> Unit
        }
    }

    BankLoadingState(message = "Preparando sesión segura...")
}

package com.example.uno.core.navigation

sealed class BankDestination(val route: String) {
    data object Startup : BankDestination("startup")
    data object Login : BankDestination("login")
    data object Dashboard : BankDestination("dashboard")
    data object Movements : BankDestination("movements")
    data object SecurityCenter : BankDestination("security-center")
    data object MovementDetail : BankDestination("movement/{movementId}") {
        fun createRoute(movementId: String): String = "movement/$movementId"
    }
}

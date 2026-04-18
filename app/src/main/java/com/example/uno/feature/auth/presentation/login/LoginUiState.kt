package com.example.uno.feature.auth.presentation.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val isFormValid: Boolean
        get() = email.contains("@") && email.contains(".") && password.length >= 6
}

sealed interface LoginEvent {
    data object NavigateToDashboard : LoginEvent
}

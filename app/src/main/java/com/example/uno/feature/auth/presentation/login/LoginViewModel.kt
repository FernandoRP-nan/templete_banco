package com.example.uno.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uno.feature.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = mutableUiState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<LoginEvent>()
    val events: SharedFlow<LoginEvent> = mutableEvents.asSharedFlow()

    fun onEmailChanged(value: String) {
        mutableUiState.update { current ->
            current.copy(email = value, errorMessage = null)
        }
    }

    fun onPasswordChanged(value: String) {
        mutableUiState.update { current ->
            current.copy(password = value, errorMessage = null)
        }
    }

    fun submit() {
        val snapshot = uiState.value
        if (!snapshot.isFormValid || snapshot.isLoading) return

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            loginUseCase(snapshot.email.trim(), snapshot.password)
                .onSuccess {
                    mutableUiState.update { it.copy(isLoading = false) }
                    mutableEvents.emit(LoginEvent.NavigateToDashboard)
                }
                .onFailure { throwable ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "No se pudo iniciar sesión.",
                        )
                    }
                }
        }
    }
}

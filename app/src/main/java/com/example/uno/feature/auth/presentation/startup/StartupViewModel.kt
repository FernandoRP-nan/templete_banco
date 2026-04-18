package com.example.uno.feature.auth.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uno.feature.auth.domain.usecase.BootstrapSessionUseCase
import com.example.uno.feature.auth.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val bootstrapSessionUseCase: BootstrapSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val mutableDestination = MutableStateFlow<StartupDestination>(StartupDestination.Loading)
    val destination: StateFlow<StartupDestination> = mutableDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val session = bootstrapSessionUseCase()
            if (session?.isExpired == true) {
                logoutUseCase()
                mutableDestination.value = StartupDestination.Login
            } else {
                mutableDestination.value =
                    if (session == null) StartupDestination.Login else StartupDestination.Dashboard
            }
        }
    }
}

sealed interface StartupDestination {
    data object Loading : StartupDestination
    data object Login : StartupDestination
    data object Dashboard : StartupDestination
}

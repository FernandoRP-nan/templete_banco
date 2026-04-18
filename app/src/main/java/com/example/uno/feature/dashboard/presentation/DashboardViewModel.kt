package com.example.uno.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uno.feature.auth.domain.usecase.ObserveSessionUseCase
import com.example.uno.feature.dashboard.domain.model.AccountSummary
import com.example.uno.feature.dashboard.domain.usecase.GetDashboardSummaryUseCase
import com.example.uno.core.telemetry.PerformanceTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val performanceTracker: PerformanceTracker,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeSessionUseCase().collect { session ->
                mutableUiState.update {
                    it.copy(
                        userName = session?.userName.orEmpty(),
                        tokenExpiryMillis = session?.expiresAtMillis,
                    )
                }
            }
        }
        loadSummary()
    }

    fun loadSummary() {
        val trace = performanceTracker.start("dashboard_load")
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            getDashboardSummaryUseCase()
                .onSuccess { summary ->
                    performanceTracker.stop("dashboard_load", trace)
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            summary = summary,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "No se pudo cargar el resumen.",
                        )
                    }
                }
        }
    }
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val summary: AccountSummary? = null,
    val tokenExpiryMillis: Long? = null,
    val errorMessage: String? = null,
)

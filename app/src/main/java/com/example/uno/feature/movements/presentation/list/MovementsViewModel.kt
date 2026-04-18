package com.example.uno.feature.movements.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.uno.feature.movements.domain.usecase.GetPagedMovementsUseCase
import com.example.uno.feature.movements.domain.usecase.RefreshMovementsUseCase
import com.example.uno.core.telemetry.PerformanceTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MovementsViewModel @Inject constructor(
    getPagedMovementsUseCase: GetPagedMovementsUseCase,
    private val refreshMovementsUseCase: RefreshMovementsUseCase,
    private val performanceTracker: PerformanceTracker,
) : ViewModel() {

    val movements = getPagedMovementsUseCase().cachedIn(viewModelScope)

    private val mutableUiState = MutableStateFlow(MovementsUiState())
    val uiState: StateFlow<MovementsUiState> = mutableUiState.asStateFlow()

    private val firstPaintTrace = performanceTracker.start("movements_first_paint")
    private var tracedFirstPaint = false

    fun refresh() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            refreshMovementsUseCase()
                .onSuccess {
                    mutableUiState.update { it.copy(isRefreshing = false, errorMessage = null) }
                }
                .onFailure { throwable ->
                    mutableUiState.update {
                        it.copy(
                            isRefreshing = false,
                            errorMessage = throwable.message ?: "No fue posible actualizar movimientos.",
                        )
                    }
                }
        }
    }

    fun onFirstContentShown() {
        if (tracedFirstPaint) return
        tracedFirstPaint = true
        performanceTracker.stop("movements_first_paint", firstPaintTrace)
    }

    fun dismissMessage() {
        mutableUiState.update { it.copy(errorMessage = null) }
    }
}

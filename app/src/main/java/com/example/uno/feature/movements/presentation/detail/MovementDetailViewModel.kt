package com.example.uno.feature.movements.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uno.feature.movements.domain.model.Movement
import com.example.uno.feature.movements.domain.usecase.GetMovementDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MovementDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getMovementDetailUseCase: GetMovementDetailUseCase,
) : ViewModel() {

    private val movementId: String = checkNotNull(savedStateHandle.get<String>("movementId"))

    val uiState: StateFlow<MovementDetailUiState> =
        getMovementDetailUseCase(movementId)
            .map { movement ->
                MovementDetailUiState(
                    isLoading = false,
                    movement = movement,
                    errorMessage = if (movement == null) "No se encontro el movimiento." else null,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MovementDetailUiState(isLoading = true),
            )
}

data class MovementDetailUiState(
    val isLoading: Boolean = false,
    val movement: Movement? = null,
    val errorMessage: String? = null,
)

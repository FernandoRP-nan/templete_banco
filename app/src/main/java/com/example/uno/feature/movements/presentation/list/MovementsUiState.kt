package com.example.uno.feature.movements.presentation.list

data class MovementsUiState(
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)

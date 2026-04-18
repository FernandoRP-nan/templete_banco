package com.example.uno.feature.movements.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uno.core.common.CurrencyFormatter
import com.example.uno.core.common.DateFormatter
import com.example.uno.core.designsystem.BankLoadingState
import com.example.uno.core.designsystem.BankSectionCard

@Composable
fun MovementDetailRoute(
    viewModel: MovementDetailViewModel,
    onBack: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    MovementDetailScreen(state = state, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovementDetailScreen(
    state: MovementDetailUiState,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle del movimiento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Regresar")
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> BankLoadingState("Cargando detalle...")
            state.movement == null -> BankLoadingState(state.errorMessage ?: "Sin datos")
            else -> {
                val movement = checkNotNull(state.movement)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    BankSectionCard(title = movement.title) {
                        Text(
                            text = CurrencyFormatter.format(movement.amount),
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (movement.amount >= 0.0) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        )
                        Text("Descripcion: ${movement.description}")
                        Text("Fecha: ${DateFormatter.fullDate(movement.bookedAtMillis)}")
                        Text("Tipo: ${movement.type}")
                    }

                    BankSectionCard(title = "Saldo posterior") {
                        Text(
                            text = CurrencyFormatter.format(movement.balanceAfter),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
        }
    }
}

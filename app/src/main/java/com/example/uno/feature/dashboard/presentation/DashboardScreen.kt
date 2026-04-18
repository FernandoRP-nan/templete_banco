package com.example.uno.feature.dashboard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uno.core.common.CurrencyFormatter
import com.example.uno.core.common.DateFormatter
import com.example.uno.core.designsystem.BankLoadingState
import com.example.uno.core.designsystem.BankSectionCard

@Composable
fun DashboardRoute(
    viewModel: DashboardViewModel,
    onOpenMovements: () -> Unit,
    onOpenSecurity: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    DashboardScreen(
        state = state,
        onRefresh = viewModel::loadSummary,
        onOpenMovements = onOpenMovements,
        onOpenSecurity = onOpenSecurity,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(
    state: DashboardUiState,
    onRefresh: () -> Unit,
    onOpenMovements: () -> Unit,
    onOpenSecurity: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel principal") },
            )
        },
    ) { innerPadding ->
        if (state.isLoading && state.summary == null) {
            BankLoadingState(message = "Cargando resumen de la cuenta...")
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Hola, ${state.userName.ifBlank { "cliente" }}",
                    style = MaterialTheme.typography.headlineLarge,
                )
            }

            item {
                Text(
                    text = "Esta maqueta replica el flujo de una app bancaria moderna con capas, cache local y seguridad en cliente.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            state.summary?.let { summary ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = summary.accountAlias,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                            Text(
                                text = CurrencyFormatter.format(summary.availableBalance),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = "Saldo actual ${CurrencyFormatter.format(summary.currentBalance)}",
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                        }
                    }
                }

                item {
                    BankSectionCard(title = "Actividad del mes") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("Ingresos")
                                Text(
                                    text = CurrencyFormatter.format(summary.monthIncome),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            Column {
                                Text("Egresos")
                                Text(
                                    text = CurrencyFormatter.format(summary.monthExpenses),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ultima sincronizacion: ${DateFormatter.fullDate(summary.lastSyncMillis)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            state.errorMessage?.let { error ->
                item {
                    BankSectionCard(title = "Estado del resumen") {
                        Text(text = error, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRefresh) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            item {
                FeatureActionCard(
                    title = "Movimientos",
                    description = "Lista paginada, offline-first con Room, Paging 3 y pull-to-refresh.",
                    icon = {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                    },
                    onClick = onOpenMovements,
                )
            }

            item {
                FeatureActionCard(
                    title = "Centro de seguridad",
                    description = "Keystore, JWT, interceptores, correlation ID, pinning y release con R8.",
                    icon = {
                        Icon(Icons.Outlined.Lock, contentDescription = null)
                    },
                    onClick = onOpenSecurity,
                )
            }

            state.tokenExpiryMillis?.let { expiresAt ->
                item {
                    BankSectionCard(title = "Sesion") {
                        Text("Tu token demo expira en: ${DateFormatter.fullDate(expiresAt)}")
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            icon()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

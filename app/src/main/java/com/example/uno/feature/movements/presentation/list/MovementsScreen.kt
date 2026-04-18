package com.example.uno.feature.movements.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.uno.core.common.CurrencyFormatter
import com.example.uno.core.common.DateFormatter
import com.example.uno.core.designsystem.BankEmptyState
import com.example.uno.core.designsystem.BankLoadingState
import com.example.uno.feature.movements.domain.model.Movement

@Composable
fun MovementsRoute(
    viewModel: MovementsViewModel,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val pagingItems = viewModel.movements.collectAsLazyPagingItems()

    LaunchedEffect(pagingItems.itemCount, pagingItems.loadState.refresh) {
        if (pagingItems.itemCount > 0 && pagingItems.loadState.refresh is LoadState.NotLoading) {
            viewModel.onFirstContentShown()
        }
    }

    MovementsScreen(
        uiState = uiState,
        pagingItems = pagingItems,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onDismissMessage = viewModel::dismissMessage,
        onOpenDetail = onOpenDetail,
    )
}

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun MovementsScreen(
    uiState: MovementsUiState,
    pagingItems: LazyPagingItems<Movement>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDismissMessage: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val pullRefreshState = rememberPullRefreshState(
        refreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Movimientos de cuenta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Regresar")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState),
        ) {
            when {
                pagingItems.loadState.refresh is LoadState.Loading && pagingItems.itemCount == 0 -> {
                    BankLoadingState(message = "Sincronizando movimientos...")
                }

                pagingItems.loadState.refresh is LoadState.Error && pagingItems.itemCount == 0 -> {
                    val message =
                        (pagingItems.loadState.refresh as LoadState.Error).error.message
                            ?: "No se pudieron cargar movimientos."
                    FullScreenError(message = message, onRetry = pagingItems::retry)
                }

                pagingItems.itemCount == 0 -> {
                    BankEmptyState(
                        title = "Sin movimientos",
                        message = "Todavia no hay actividad para esta cuenta.",
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        uiState.errorMessage?.let { message ->
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = message,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                        Button(onClick = onDismissMessage) {
                                            Text("Ocultar mensaje")
                                        }
                                    }
                                }
                            }
                        }

                        items(
                            count = pagingItems.itemCount,
                            key = pagingItems.itemKey { it.id },
                        ) { index ->
                            pagingItems[index]?.let { movement ->
                                MovementRow(
                                    movement = movement,
                                    onClick = { onOpenDetail(movement.id) },
                                )
                            }
                        }

                        if (pagingItems.loadState.append is LoadState.Loading) {
                            item {
                                Text(
                                    text = "Cargando mas movimientos...",
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        if (pagingItems.loadState.append is LoadState.Error) {
                            item {
                                FullScreenError(
                                    message = "No se pudo cargar la siguiente pagina.",
                                    onRetry = pagingItems::retry,
                                )
                            }
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = uiState.isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun MovementRow(
    movement: Movement,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = movement.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = movement.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = DateFormatter.shortDate(movement.bookedAtMillis),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = CurrencyFormatter.format(movement.amount),
                style = MaterialTheme.typography.titleLarge,
                color = if (movement.amount >= 0.0) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
    }
}

@Composable
private fun FullScreenError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text("Reintentar")
        }
    }
}

package com.example.uno.feature.auth.presentation.login

import com.example.uno.MainDispatcherRule
import com.example.uno.feature.auth.domain.model.SessionTokens
import com.example.uno.feature.auth.domain.repository.AuthRepository
import com.example.uno.feature.auth.domain.usecase.LoginUseCase
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun submit_updatesLoadingAndEmitsNavigationOnSuccess() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = LoginViewModel(LoginUseCase(repository))
        val receivedEvents = mutableListOf<LoginEvent>()

        val eventJob = launch {
            viewModel.events.collect { receivedEvents += it }
        }

        viewModel.onEmailChanged("demo@unobank.com")
        viewModel.onPasswordChanged("Bank123!")

        viewModel.submit()
        repository.loginStarted.await()

        assertTrue(viewModel.uiState.value.isLoading)

        repository.loginResult.complete(Result.success(Unit))
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(receivedEvents.contains(LoginEvent.NavigateToDashboard))

        eventJob.cancel()
    }

    private class FakeAuthRepository : AuthRepository {
        override val sessionFlow: StateFlow<SessionTokens?> = MutableStateFlow(null)

        val loginStarted = CompletableDeferred<Unit>()
        val loginResult = CompletableDeferred<Result<Unit>>()

        override suspend fun bootstrap(): SessionTokens? = null

        override suspend fun login(email: String, password: String): Result<Unit> {
            loginStarted.complete(Unit)
            return loginResult.await()
        }

        override suspend fun refreshSession(refreshToken: String): Result<SessionTokens> {
            error("Not needed in this test")
        }

        override suspend fun logout() = Unit
    }
}

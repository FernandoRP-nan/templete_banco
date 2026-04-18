package com.example.uno.feature.auth.presentation.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginButton_isEnabledOnlyWhenFormIsValid() {
        composeRule.setContent {
            var state by mutableStateOf(LoginUiState())

            LoginScreen(
                state = state,
                onEmailChanged = { email ->
                    state = state.copy(email = email)
                },
                onPasswordChanged = { password ->
                    state = state.copy(password = password)
                },
                onSubmit = {},
                onAutofillDemo = {},
            )
        }

        composeRule.onNodeWithTag("loginButton").assertIsNotEnabled()
        composeRule.onNodeWithTag("emailField").performTextInput("demo@unobank.com")
        composeRule.onNodeWithTag("passwordField").performTextInput("Bank123!")
        composeRule.onNodeWithTag("loginButton").assertIsEnabled()
    }
}

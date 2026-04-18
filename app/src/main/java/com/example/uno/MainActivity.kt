package com.example.uno

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uno.core.designsystem.UnoBankTheme
import com.example.uno.core.navigation.BankNavHost
import com.example.uno.core.security.AppLockManager
import com.example.uno.core.security.BiometricAuthManager
import com.example.uno.core.security.SessionStateHolder
import com.example.uno.feature.security.presentation.SecurityGateOverlay
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.fragment.app.FragmentActivity

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var appLockManager: AppLockManager

    @Inject
    lateinit var biometricAuthManager: BiometricAuthManager

    @Inject
    lateinit var sessionStateHolder: SessionStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // FLAG_SECURE evita screenshots y screen recording en pantallas sensibles.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        enableEdgeToEdge()
        setContent {
            UnoBankRoot(
                activity = this,
                appLockManager = appLockManager,
                biometricAuthManager = biometricAuthManager,
                sessionStateHolder = sessionStateHolder,
            )
        }
    }
}

@Composable
private fun UnoBankRoot(
    activity: FragmentActivity,
    appLockManager: AppLockManager,
    biometricAuthManager: BiometricAuthManager,
    sessionStateHolder: SessionStateHolder,
) {
    val lockState by appLockManager.state.collectAsStateWithLifecycle()
    val session by sessionStateHolder.sessionFlow.collectAsStateWithLifecycle()
    var gateMessage by remember { mutableStateOf<String?>(null) }
    var promptWasRequested by remember(lockState.requiresUnlock) { mutableStateOf(false) }

    LaunchedEffect(lockState.requiresUnlock) {
        if (!lockState.requiresUnlock) {
            gateMessage = null
        }
    }

    UnoBankTheme {
        Surface(modifier = Modifier) {
            BankNavHost()
            if (session != null && lockState.requiresUnlock) {
                val requestUnlock = {
                    biometricAuthManager.showPrompt(
                        activity = activity,
                        onSuccess = {
                            gateMessage = null
                            appLockManager.onUnlockSucceeded()
                        },
                        onFailure = { message ->
                            gateMessage = message
                        },
                    )
                }

                LaunchedEffect(lockState.requiresUnlock, session?.accessToken) {
                    if (!promptWasRequested && biometricAuthManager.canAuthenticate()) {
                        promptWasRequested = true
                        requestUnlock()
                    }
                }

                SecurityGateOverlay(
                    isBiometricAvailable = biometricAuthManager.canAuthenticate(),
                    timeoutMillis = lockState.timeoutMillis,
                    message = gateMessage,
                    onUnlockClick = requestUnlock,
                )
            }
        }
    }
}

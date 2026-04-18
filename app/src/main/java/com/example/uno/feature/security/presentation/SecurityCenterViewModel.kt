package com.example.uno.feature.security.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uno.BuildConfig
import com.example.uno.feature.auth.domain.usecase.LogoutUseCase
import com.example.uno.feature.auth.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SecurityCenterViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    val uiState = observeSessionUseCase()
        .map { session ->
            SecurityCenterUiState(
                userName = session?.userName.orEmpty(),
                tokenExpiryMillis = session?.expiresAtMillis,
                capabilities = buildList {
                    add(
                        SecurityCapability(
                            title = "JWT en sesion",
                            description = "La app adjunta el access token en cada request via OkHttp Interceptor.",
                            isEnabled = session != null,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Keystore + DataStore cifrado",
                            description = "Los tokens se guardan cifrados con AES/GCM y llave resguardada por Android Keystore.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Biometria y credencial",
                            description = "Al volver despues del timeout, la app pide biometria o credencial del dispositivo para reabrir la sesion.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Timeout por inactividad",
                            description = "Si la app queda en segundo plano mas de 30 segundos, se bloquea la sesion en memoria.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Certificate pinning",
                            description = if (BuildConfig.CERT_PIN.isBlank()) {
                                "La estructura esta lista. Falta registrar el pin del backend real."
                            } else {
                                "El cliente exige la huella configurada del servidor."
                            },
                            isEnabled = BuildConfig.CERT_PIN.isNotBlank(),
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "FLAG_SECURE",
                            description = "Se bloquean screenshots para simular una app bancaria mas restrictiva.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Cleartext bloqueado",
                            description = "La app rechaza trafico HTTP plano mediante network security config.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "R8 y shrinkResources",
                            description = "La variante release ofusca y reduce el binario.",
                            isEnabled = true,
                        ),
                    )
                    add(
                        SecurityCapability(
                            title = "Correlation ID",
                            description = "Cada request viaja con un identificador unico para observabilidad end-to-end.",
                            isEnabled = true,
                        ),
                    )
                },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SecurityCenterUiState(),
        )

    private val mutableEvents = MutableSharedFlow<SecurityCenterEvent>()
    val events: SharedFlow<SecurityCenterEvent> = mutableEvents.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            mutableEvents.emit(SecurityCenterEvent.LoggedOut)
        }
    }
}

data class SecurityCenterUiState(
    val userName: String = "",
    val tokenExpiryMillis: Long? = null,
    val capabilities: List<SecurityCapability> = emptyList(),
)

data class SecurityCapability(
    val title: String,
    val description: String,
    val isEnabled: Boolean,
)

sealed interface SecurityCenterEvent {
    data object LoggedOut : SecurityCenterEvent
}

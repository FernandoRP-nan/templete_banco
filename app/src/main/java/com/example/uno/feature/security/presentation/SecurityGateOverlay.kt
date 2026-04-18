package com.example.uno.feature.security.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SecurityGateOverlay(
    isBiometricAvailable: Boolean,
    timeoutMillis: Long,
    message: String?,
    onUnlockClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(28.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Sesion protegida",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "La app se bloqueo por inactividad. Este timeout esta puesto para estudiar como se revalida una sesion sensible.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Tiempo de inactividad: ${timeoutMillis / 1000} segundos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!isBiometricAvailable) {
                    Text(
                        text = "No hay biometria ni credencial del dispositivo disponible en este equipo.",
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                message?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = onUnlockClick,
                    enabled = isBiometricAvailable,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Desbloquear")
                }
            }
        }
    }
}

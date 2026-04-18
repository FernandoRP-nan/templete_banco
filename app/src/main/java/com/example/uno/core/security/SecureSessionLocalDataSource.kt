package com.example.uno.core.security

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.uno.feature.auth.domain.model.SessionTokens
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first

private val Context.secureSessionDataStore by preferencesDataStore(name = "secure_session_store")

@Singleton
class SecureSessionLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cryptoManager: CryptoManager,
) {

    suspend fun save(session: SessionTokens) {
        // DataStore no cifra por si solo; por eso ciframos antes de persistir.
        context.secureSessionDataStore.edit { preferences ->
            putEncrypted(preferences, accessTokenCipherKey, accessTokenIvKey, session.accessToken)
            putEncrypted(preferences, refreshTokenCipherKey, refreshTokenIvKey, session.refreshToken)
            putEncrypted(preferences, userNameCipherKey, userNameIvKey, session.userName)
            preferences[expiresAtKey] = session.expiresAtMillis
        }
    }

    suspend fun load(): SessionTokens? {
        val preferences = context.secureSessionDataStore.data
            .catch { throwable ->
                if (throwable is IOException) emit(emptyPreferences()) else throw throwable
            }
            .first()

        val accessCipher = preferences[accessTokenCipherKey] ?: return null
        val accessIv = preferences[accessTokenIvKey] ?: return null
        val refreshCipher = preferences[refreshTokenCipherKey] ?: return null
        val refreshIv = preferences[refreshTokenIvKey] ?: return null
        val userCipher = preferences[userNameCipherKey] ?: return null
        val userIv = preferences[userNameIvKey] ?: return null
        val expiresAt = preferences[expiresAtKey] ?: return null

        return runCatching {
            SessionTokens(
                accessToken = cryptoManager.decrypt(EncryptedValue(accessCipher, accessIv)),
                refreshToken = cryptoManager.decrypt(EncryptedValue(refreshCipher, refreshIv)),
                userName = cryptoManager.decrypt(EncryptedValue(userCipher, userIv)),
                expiresAtMillis = expiresAt,
            )
        }.getOrElse {
            // Si el cifrado falla, limpiamos la sesion para no seguir con datos inconsistentes.
            clear()
            null
        }
    }

    suspend fun clear() {
        context.secureSessionDataStore.edit { it.clear() }
    }

    private fun putEncrypted(
        preferences: MutablePreferences,
        cipherKey: Preferences.Key<String>,
        ivKey: Preferences.Key<String>,
        rawValue: String,
    ) {
        val encryptedValue = cryptoManager.encrypt(rawValue)
        preferences[cipherKey] = encryptedValue.ciphertext
        preferences[ivKey] = encryptedValue.iv
    }

    private companion object {
        val accessTokenCipherKey = stringPreferencesKey("access_cipher")
        val accessTokenIvKey = stringPreferencesKey("access_iv")
        val refreshTokenCipherKey = stringPreferencesKey("refresh_cipher")
        val refreshTokenIvKey = stringPreferencesKey("refresh_iv")
        val userNameCipherKey = stringPreferencesKey("user_name_cipher")
        val userNameIvKey = stringPreferencesKey("user_name_iv")
        val expiresAtKey = longPreferencesKey("expires_at")
    }
}

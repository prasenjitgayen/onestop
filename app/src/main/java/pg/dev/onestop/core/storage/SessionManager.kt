package pg.dev.onestop.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pg.dev.onestop.core.network.AuthResponse
import pg.dev.onestop.core.network.UserDto

private val Context.sessionDataStore by preferencesDataStore(name = "onestop_session")

@Serializable
data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
) {
    val isAdmin: Boolean get() = user.role.equals("ADMIN", ignoreCase = true)
}

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class Authenticated(val session: UserSession) : SessionState
}

class SessionManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val encryptedSessionKey = stringPreferencesKey("encrypted_session_v1")

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    @Volatile
    private var cachedSession: UserSession? = null

    init {
        scope.launch {
            val loaded = loadFromDisk()
            cachedSession = loaded
            _state.value = if (loaded != null) {
                SessionState.Authenticated(loaded)
            } else {
                SessionState.SignedOut
            }
        }
    }

    fun currentSession(): UserSession? = cachedSession

    suspend fun saveAuthResponse(response: AuthResponse) {
        val session = UserSession(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            user = response.user
        )
        cachedSession = session
        _state.value = SessionState.Authenticated(session)
        val payload = json.encodeToString(session)
        val encrypted = TokenCrypto.encrypt(payload)
        context.sessionDataStore.edit { prefs ->
            prefs[encryptedSessionKey] = encrypted
        }
    }

    suspend fun clearSession() {
        cachedSession = null
        _state.value = SessionState.SignedOut
        context.sessionDataStore.edit { prefs ->
            prefs.remove(encryptedSessionKey)
        }
    }

    private suspend fun loadFromDisk(): UserSession? {
        val prefs = context.sessionDataStore.data.first()
        val encrypted = prefs[encryptedSessionKey] ?: return null
        val decrypted = TokenCrypto.decrypt(encrypted) ?: return null
        return runCatching { json.decodeFromString<UserSession>(decrypted) }.getOrNull()
    }
}

package pg.dev.onestop.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.LoginRequest
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.network.RegisterFamilyRequest
import pg.dev.onestop.core.network.RegisterInvitedRequest
import pg.dev.onestop.core.storage.SessionManager

enum class AuthMode { LOGIN, CREATE_FAMILY, JOIN_FAMILY }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val api: OneStopApi,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setMode(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun login(mobileNumber: String, password: String) {
        if (mobileNumber.isBlank() || password.length < 4) {
            _uiState.update { it.copy(error = "Enter a valid mobile number and password (min 4 characters).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val res = api.login(LoginRequest(mobileNumber.trim(), password))
                sessionManager.saveAuthResponse(res)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun registerFamily(
        familyName: String,
        fullName: String,
        mobileNumber: String,
        password: String,
        currencyCode: String
    ) {
        if (familyName.trim().length < 2 || fullName.trim().length < 2 || mobileNumber.isBlank() || password.length < 4) {
            _uiState.update { it.copy(error = "Please complete all fields (password min 4 characters).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val res = api.registerFamily(
                    RegisterFamilyRequest(
                        familyName = familyName.trim(),
                        fullName = fullName.trim(),
                        mobileNumber = mobileNumber.trim(),
                        password = password,
                        currencyCode = currencyCode.trim().uppercase().ifBlank { "INR" }
                    )
                )
                sessionManager.saveAuthResponse(res)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun registerInvited(
        mobileNumber: String,
        inviteCode: String,
        fullName: String,
        password: String
    ) {
        if (mobileNumber.isBlank() || inviteCode.trim().length < 4 || fullName.trim().length < 2 || password.length < 4) {
            _uiState.update { it.copy(error = "Enter your invited mobile number, invite code, name, and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val res = api.registerInvited(
                    RegisterInvitedRequest(
                        mobileNumber = mobileNumber.trim(),
                        inviteCode = inviteCode.trim().uppercase(),
                        fullName = fullName.trim(),
                        password = password
                    )
                )
                sessionManager.saveAuthResponse(res)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    class Factory(
        private val api: OneStopApi,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(api, sessionManager) as T
    }
}

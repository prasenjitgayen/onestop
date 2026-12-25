package pg.dev.onestop.feature.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.ChangePasswordRequest
import pg.dev.onestop.core.network.CreateInviteRequest
import pg.dev.onestop.core.network.FamilyInfoDto
import pg.dev.onestop.core.network.FamilyInviteDto
import pg.dev.onestop.core.network.FamilyMemberDto
import pg.dev.onestop.core.network.LogoutRequest
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.storage.SessionManager

data class FamilyUiState(
    val isLoading: Boolean = true,
    val family: FamilyInfoDto? = null,
    val members: List<FamilyMemberDto> = emptyList(),
    val invites: List<FamilyInviteDto> = emptyList(),
    val latestCreatedInvite: FamilyInviteDto? = null,
    val message: String? = null,
    val error: String? = null
)

class FamilyViewModel(
    private val api: OneStopApi,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyUiState())
    val uiState: StateFlow<FamilyUiState> = _uiState.asStateFlow()

    val isAdmin: Boolean
        get() = sessionManager.currentSession()?.isAdmin == true

    val currentUserId: String
        get() = sessionManager.currentSession()?.user?.id.orEmpty()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val membersRes = api.listFamilyMembers()
                val invites = if (isAdmin) api.listFamilyInvites().invites else emptyList()
                membersRes to invites
            }.onSuccess { (membersRes, invites) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        family = membersRes.family,
                        members = membersRes.members,
                        invites = invites
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun inviteMember(mobileNumber: String, inviteeName: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null, message = null) }
            runCatching {
                api.createFamilyInvite(
                    CreateInviteRequest(
                        mobileNumber = mobileNumber.trim(),
                        inviteeName = inviteeName?.trim()?.ifBlank { null }
                    )
                ).invite
            }.onSuccess { invite ->
                _uiState.update {
                    it.copy(
                        latestCreatedInvite = invite,
                        message = "Invite code ${invite.inviteCode} created for ${invite.mobileNumber}"
                    )
                }
                refresh()
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun revokeInvite(inviteId: String) {
        viewModelScope.launch {
            runCatching { api.revokeFamilyInvite(inviteId) }
                .onSuccess { refresh() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun removeMember(memberId: String) {
        viewModelScope.launch {
            runCatching { api.removeFamilyMember(memberId) }
                .onSuccess {
                    _uiState.update { it.copy(message = "Family member removed") }
                    refresh()
                }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null, message = null) }
            runCatching {
                val res = api.changePassword(ChangePasswordRequest(currentPassword, newPassword))
                sessionManager.saveAuthResponse(res)
            }.onSuccess {
                _uiState.update { it.copy(message = "Password updated successfully") }
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun logout(allDevices: Boolean = false) {
        viewModelScope.launch {
            val refreshToken = sessionManager.currentSession()?.refreshToken
            runCatching {
                api.logout(LogoutRequest(refreshToken = refreshToken, allDevices = allDevices))
            }
            sessionManager.clearSession()
        }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(error = null, message = null) }
    }

    class Factory(
        private val api: OneStopApi,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FamilyViewModel(api, sessionManager) as T
    }
}

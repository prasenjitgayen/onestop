package pg.dev.onestop.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.CreateFeverLogRequest
import pg.dev.onestop.core.network.CreateHealthProfileRequest
import pg.dev.onestop.core.network.CreateMeasurementRequest
import pg.dev.onestop.core.network.FeverLogDto
import pg.dev.onestop.core.network.HealthMeasurementDto
import pg.dev.onestop.core.network.HealthProfileDto
import pg.dev.onestop.core.network.OneStopApi

enum class HealthTab(val label: String) {
    RECORDS("Health Record"),
    FEVER("Fever Manager")
}

data class HealthUiState(
    val selectedTab: HealthTab = HealthTab.RECORDS,
    val isLoading: Boolean = true,
    val profiles: List<HealthProfileDto> = emptyList(),
    val selectedProfileId: String? = null,
    val measurements: List<HealthMeasurementDto> = emptyList(),
    val feverLogs: List<FeverLogDto> = emptyList(),
    val error: String? = null
) {
    val selectedProfile: HealthProfileDto?
        get() = profiles.firstOrNull { it.id == selectedProfileId } ?: profiles.firstOrNull()
}

class HealthViewModel(private val api: OneStopApi) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    init {
        refreshProfiles()
    }

    fun selectTab(tab: HealthTab) {
        _uiState.update { it.copy(selectedTab = tab, error = null) }
    }

    fun selectProfile(profileId: String) {
        _uiState.update { it.copy(selectedProfileId = profileId) }
        loadProfileDetails(profileId)
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun refreshProfiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { api.listHealthProfiles().profiles }
                .onSuccess { profiles ->
                    val currentId = _uiState.value.selectedProfileId
                    val targetId = profiles.firstOrNull { it.id == currentId }?.id
                        ?: profiles.firstOrNull()?.id
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profiles = profiles,
                            selectedProfileId = targetId
                        )
                    }
                    if (targetId != null) {
                        loadProfileDetails(targetId)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
                }
        }
    }

    private fun loadProfileDetails(profileId: String) {
        viewModelScope.launch {
            runCatching {
                val measDef = async { api.listHealthMeasurements(profileId).measurements }
                val feverDef = async { api.listFeverLogs(profileId).feverLogs }
                measDef.await() to feverDef.await()
            }.onSuccess { result ->
                _uiState.update {
                    it.copy(
                        measurements = result.first,
                        feverLogs = result.second
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun addProfile(memberName: String, relation: String?, dob: String?, bloodGroup: String?, allergies: String?) {
        viewModelScope.launch {
            runCatching {
                api.createHealthProfile(
                    CreateHealthProfileRequest(
                        memberName = memberName.trim(),
                        relation = relation?.trim()?.ifBlank { null },
                        dateOfBirth = dob?.trim()?.takeIf { it.length == 10 },
                        bloodGroup = bloodGroup?.trim()?.ifBlank { null },
                        allergies = allergies?.trim()?.ifBlank { null }
                    )
                ).profile
            }.onSuccess { created ->
                _uiState.update { it.copy(selectedProfileId = created.id) }
                refreshProfiles()
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun addMeasurement(heightCm: Double?, weightKg: Double?, notes: String?) {
        val profileId = _uiState.value.selectedProfile?.id ?: return
        viewModelScope.launch {
            runCatching {
                api.createHealthMeasurement(
                    profileId,
                    CreateMeasurementRequest(
                        heightCm = heightCm,
                        weightKg = weightKg,
                        notes = notes?.trim()?.ifBlank { null }
                    )
                )
            }.onSuccess { refreshProfiles() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteMeasurement(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteHealthMeasurement(id) }
                .onSuccess { refreshProfiles() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addFeverLog(
        temperature: Double,
        unit: String,
        medicineGiven: String?,
        dosage: String?,
        symptoms: String?,
        notes: String?
    ) {
        val profileId = _uiState.value.selectedProfile?.id ?: return
        viewModelScope.launch {
            runCatching {
                api.createFeverLog(
                    profileId,
                    CreateFeverLogRequest(
                        temperature = temperature,
                        temperatureUnit = unit,
                        medicineGiven = medicineGiven?.trim()?.ifBlank { null },
                        dosage = dosage?.trim()?.ifBlank { null },
                        symptoms = symptoms?.trim()?.ifBlank { null },
                        notes = notes?.trim()?.ifBlank { null }
                    )
                )
            }.onSuccess { refreshProfiles() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteFeverLog(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteFeverLog(id) }
                .onSuccess { refreshProfiles() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    class Factory(private val api: OneStopApi) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HealthViewModel(api) as T
    }
}

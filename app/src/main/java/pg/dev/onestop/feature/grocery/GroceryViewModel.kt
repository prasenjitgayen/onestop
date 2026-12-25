package pg.dev.onestop.feature.grocery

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
import pg.dev.onestop.core.network.CreateGroceryRequirementRequest
import pg.dev.onestop.core.network.CreateMasterItemRequest
import pg.dev.onestop.core.network.GroceryMasterItemDto
import pg.dev.onestop.core.network.GroceryRequirementDto
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.ui.components.Formatters

enum class GroceryTab(val label: String) {
    REQUIREMENTS("Requirement List"),
    MASTER("Master List")
}

data class GroceryUiState(
    val selectedTab: GroceryTab = GroceryTab.REQUIREMENTS,
    val month: String = Formatters.currentYearMonth(),
    val isLoading: Boolean = true,
    val requirements: List<GroceryRequirementDto> = emptyList(),
    val masterItems: List<GroceryMasterItemDto> = emptyList(),
    val infoMessage: String? = null,
    val error: String? = null
)

class GroceryViewModel(private val api: OneStopApi) : ViewModel() {

    private val _uiState = MutableStateFlow(GroceryUiState())
    val uiState: StateFlow<GroceryUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun selectTab(tab: GroceryTab) {
        _uiState.update { it.copy(selectedTab = tab, error = null) }
    }

    fun shiftMonth(delta: Long) {
        val next = Formatters.shiftYearMonth(_uiState.value.month, delta)
        _uiState.update { it.copy(month = next) }
        refresh()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, infoMessage = null) }
    }

    fun refresh() {
        val month = _uiState.value.month
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val reqDef = async { api.listGroceryRequirements(month) }
                val masterDef = async { api.listMasterGroceryItems() }
                val reqs = reqDef.await().items
                val masters = masterDef.await().items
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        requirements = reqs,
                        masterItems = masters
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun addMasterItem(name: String, category: String, defaultQuantity: Double, defaultUnit: String) {
        viewModelScope.launch {
            runCatching {
                api.createMasterGroceryItem(
                    CreateMasterItemRequest(
                        name = name.trim(),
                        category = category.trim().ifBlank { "General" },
                        defaultQuantity = defaultQuantity,
                        defaultUnit = defaultUnit.trim().ifBlank { "pcs" }
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(infoMessage = "Added \"$name\" to Master List") }
                refresh()
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun deleteMasterItem(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteMasterGroceryItem(id) }
                .onSuccess { refresh() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addRequirementFromMaster(master: GroceryMasterItemDto) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching {
                api.createGroceryRequirement(
                    CreateGroceryRequirementRequest(
                        masterItemId = master.id,
                        month = month
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(infoMessage = "Added \"${master.name}\" to ${Formatters.formatMonthLabel(month)} list") }
                refresh()
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun addCustomRequirement(itemName: String, category: String, quantity: Double, unit: String, notes: String?) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching {
                api.createGroceryRequirement(
                    CreateGroceryRequirementRequest(
                        itemName = itemName.trim(),
                        category = category.trim().ifBlank { "General" },
                        quantity = quantity,
                        unit = unit.trim().ifBlank { "pcs" },
                        month = month,
                        notes = notes?.trim()?.ifBlank { null }
                    )
                )
            }.onSuccess { refresh() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun toggleDone(item: GroceryRequirementDto) {
        viewModelScope.launch {
            runCatching {
                if (item.status == "DONE") {
                    api.reopenGroceryRequirement(item.id)
                } else {
                    api.markGroceryDone(item.id)
                }
            }.onSuccess { refresh() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteRequirement(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteGroceryRequirement(id) }
                .onSuccess { refresh() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    class Factory(private val api: OneStopApi) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GroceryViewModel(api) as T
    }
}

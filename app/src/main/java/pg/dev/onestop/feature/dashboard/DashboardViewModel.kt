package pg.dev.onestop.feature.dashboard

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
import pg.dev.onestop.core.network.FinanceSummaryResponse
import pg.dev.onestop.core.network.GroceryRequirementsResponse
import pg.dev.onestop.core.network.HealthProfileDto
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.network.TourDto
import pg.dev.onestop.core.ui.components.Formatters

data class DashboardUiState(
    val isLoading: Boolean = true,
    val month: String = Formatters.currentYearMonth(),
    val financeSummary: FinanceSummaryResponse? = null,
    val grocery: GroceryRequirementsResponse? = null,
    val healthProfiles: List<HealthProfileDto> = emptyList(),
    val tours: List<TourDto> = emptyList(),
    val error: String? = null
)

class DashboardViewModel(private val api: OneStopApi) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val month = _uiState.value.month
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val financeDef = async { api.getFinanceSummary(month) }
                val groceryDef = async { api.listGroceryRequirements(month) }
                val healthDef = async { api.listHealthProfiles().profiles }
                val toursDef = async { api.listTours().tours }
                DashboardUiState(
                    isLoading = false,
                    month = month,
                    financeSummary = financeDef.await(),
                    grocery = groceryDef.await(),
                    healthProfiles = healthDef.await(),
                    tours = toursDef.await(),
                    error = null
                )
            }.onSuccess { loaded ->
                _uiState.value = loaded
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    class Factory(private val api: OneStopApi) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(api) as T
    }
}

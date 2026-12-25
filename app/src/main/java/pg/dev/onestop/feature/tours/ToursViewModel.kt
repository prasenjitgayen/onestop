package pg.dev.onestop.feature.tours

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pg.dev.onestop.core.network.AddParticipantRequest
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.CreateTourExpenseRequest
import pg.dev.onestop.core.network.CreateTourParticipantInput
import pg.dev.onestop.core.network.CreateTourRequest
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.network.TourDto
import pg.dev.onestop.core.network.TourExpenseDto
import pg.dev.onestop.core.network.TourExpensePayerInput
import pg.dev.onestop.core.network.TourParticipantDto
import pg.dev.onestop.core.network.TourSettlementResponse

data class ToursUiState(
    val isLoading: Boolean = true,
    val tours: List<TourDto> = emptyList(),
    val selectedTour: TourDto? = null,
    val participants: List<TourParticipantDto> = emptyList(),
    val expenses: List<TourExpenseDto> = emptyList(),
    val settlement: TourSettlementResponse? = null,
    val error: String? = null
)

class ToursViewModel(private val api: OneStopApi) : ViewModel() {

    private val _uiState = MutableStateFlow(ToursUiState())
    val uiState: StateFlow<ToursUiState> = _uiState.asStateFlow()

    init {
        refreshTours()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun refreshTours() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { api.listTours().tours }
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, tours = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
                }
        }
    }

    fun openTour(tourId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val detailDef = async { api.getTourDetail(tourId) }
                val settleDef = async { api.getTourSettlement(tourId) }
                detailDef.await() to settleDef.await()
            }.onSuccess { result ->
                val detail = result.first
                val settlement = result.second
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedTour = detail.tour,
                        participants = detail.participants,
                        expenses = detail.expenses,
                        settlement = settlement
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun closeTourDetail() {
        _uiState.update {
            it.copy(
                selectedTour = null,
                participants = emptyList(),
                expenses = emptyList(),
                settlement = null,
                error = null
            )
        }
        refreshTours()
    }

    fun createTour(
        title: String?,
        destination: String,
        startDate: String,
        endDate: String,
        modeOfJourney: String,
        participantNames: List<String>,
        notes: String?
    ) {
        viewModelScope.launch {
            runCatching {
                api.createTour(
                    CreateTourRequest(
                        title = title?.trim()?.ifBlank { null },
                        destination = destination.trim(),
                        startDate = startDate.trim(),
                        endDate = endDate.trim(),
                        modeOfJourney = modeOfJourney.trim(),
                        notes = notes?.trim()?.ifBlank { null },
                        participants = participantNames
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .map { CreateTourParticipantInput(participantName = it) }
                    )
                )
            }.onSuccess { created ->
                refreshTours()
                openTour(created.tour.id)
            }.onFailure { err ->
                _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun deleteTour(tourId: String) {
        viewModelScope.launch {
            runCatching { api.deleteTour(tourId) }
                .onSuccess {
                    if (_uiState.value.selectedTour?.id == tourId) {
                        closeTourDetail()
                    } else {
                        refreshTours()
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addParticipant(name: String) {
        val tourId = _uiState.value.selectedTour?.id ?: return
        viewModelScope.launch {
            runCatching {
                api.addTourParticipant(tourId, AddParticipantRequest(participantName = name.trim()))
            }.onSuccess { openTour(tourId) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addExpense(
        item: String,
        totalAmount: Double,
        category: String?,
        expenseDate: String,
        notes: String?,
        payers: List<TourExpensePayerInput>
    ) {
        val tourId = _uiState.value.selectedTour?.id ?: return
        viewModelScope.launch {
            runCatching {
                api.createTourExpense(
                    tourId,
                    CreateTourExpenseRequest(
                        item = item.trim(),
                        totalAmount = totalAmount,
                        category = category?.trim()?.ifBlank { null },
                        expenseDate = expenseDate.trim(),
                        notes = notes?.trim()?.ifBlank { null },
                        payers = payers
                    )
                )
            }.onSuccess { openTour(tourId) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteExpense(expenseId: String) {
        val tourId = _uiState.value.selectedTour?.id ?: return
        viewModelScope.launch {
            runCatching { api.deleteTourExpense(tourId, expenseId) }
                .onSuccess { openTour(tourId) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    class Factory(private val api: OneStopApi) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ToursViewModel(api) as T
    }
}

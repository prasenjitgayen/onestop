package pg.dev.onestop.feature.finance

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
import pg.dev.onestop.core.network.BudgetDto
import pg.dev.onestop.core.network.CreateExpenseRequest
import pg.dev.onestop.core.network.CreateInsuranceRequest
import pg.dev.onestop.core.network.CreateInvestmentRequest
import pg.dev.onestop.core.network.CreateLoanRequest
import pg.dev.onestop.core.network.ExpenseDto
import pg.dev.onestop.core.network.InsuranceDto
import pg.dev.onestop.core.network.InvestmentDto
import pg.dev.onestop.core.network.LoanDto
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.network.UpsertBudgetRequest
import pg.dev.onestop.core.ui.components.Formatters

enum class FinanceTab(val label: String) {
    BUDGET("Budget"),
    EXPENSES("Expenses"),
    LOANS("Loans"),
    INSURANCE("Insurance"),
    INVESTMENTS("Investments")
}

data class FinanceUiState(
    val selectedTab: FinanceTab = FinanceTab.BUDGET,
    val month: String = Formatters.currentYearMonth(),
    val isLoading: Boolean = true,
    val budgets: List<BudgetDto> = emptyList(),
    val totalPlanned: Double = 0.0,
    val totalMonthSpent: Double = 0.0,
    val expenses: List<ExpenseDto> = emptyList(),
    val loans: List<LoanDto> = emptyList(),
    val totalMonthlyEmi: Double = 0.0,
    val totalLoanDue: Double = 0.0,
    val insurances: List<InsuranceDto> = emptyList(),
    val totalCoverage: Double = 0.0,
    val totalAnnualPremium: Double = 0.0,
    val investments: List<InvestmentDto> = emptyList(),
    val totalInvested: Double = 0.0,
    val totalCurrentValue: Double = 0.0,
    val selectedInvestmentFilter: String? = null,
    val error: String? = null
)

class FinanceViewModel(private val api: OneStopApi) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun selectTab(tab: FinanceTab) {
        _uiState.update { it.copy(selectedTab = tab, error = null) }
    }

    fun shiftMonth(delta: Long) {
        val next = Formatters.shiftYearMonth(_uiState.value.month, delta)
        _uiState.update { it.copy(month = next) }
        refreshMonthData(next)
    }

    fun setInvestmentFilter(type: String?) {
        _uiState.update { it.copy(selectedInvestmentFilter = type) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun refreshAll() {
        val month = _uiState.value.month
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val budgetsDef = async { api.listBudgets(month) }
                val expensesDef = async { api.listExpenses(month = month) }
                val loansDef = async { api.listLoans() }
                val insDef = async { api.listInsurances() }
                val invDef = async { api.listInvestments() }

                val b = budgetsDef.await()
                val e = expensesDef.await()
                val l = loansDef.await()
                val ins = insDef.await()
                val inv = invDef.await()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        budgets = b.budgets,
                        totalPlanned = b.totalPlanned,
                        totalMonthSpent = b.totalSpent,
                        expenses = e.expenses,
                        loans = l.loans,
                        totalMonthlyEmi = l.totalMonthlyEmi,
                        totalLoanDue = l.totalCurrentDue,
                        insurances = ins.insurances,
                        totalCoverage = ins.totalCoverage,
                        totalAnnualPremium = ins.totalAnnualPremium,
                        investments = inv.investments,
                        totalInvested = inv.totalInvested,
                        totalCurrentValue = inv.totalCurrentValue
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    private fun refreshMonthData(month: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val b = async { api.listBudgets(month) }.await()
                val e = async { api.listExpenses(month = month) }.await()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        budgets = b.budgets,
                        totalPlanned = b.totalPlanned,
                        totalMonthSpent = b.totalSpent,
                        expenses = e.expenses
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = ApiClient.extractErrorMessage(err)) }
            }
        }
    }

    fun upsertBudget(category: String, plannedAmount: Double, notes: String?) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching {
                api.upsertBudget(UpsertBudgetRequest(month, category.trim(), plannedAmount, notes?.ifBlank { null }))
            }.onSuccess { refreshMonthData(month) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteBudget(id: String) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching { api.deleteBudget(id) }
                .onSuccess { refreshMonthData(month) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addExpense(request: CreateExpenseRequest) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching { api.createExpense(request) }
                .onSuccess { refreshMonthData(month) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteExpense(id: String) {
        val month = _uiState.value.month
        viewModelScope.launch {
            runCatching { api.deleteExpense(id) }
                .onSuccess { refreshMonthData(month) }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addLoan(request: CreateLoanRequest) {
        viewModelScope.launch {
            runCatching { api.createLoan(request) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteLoan(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteLoan(id) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addInsurance(request: CreateInsuranceRequest) {
        viewModelScope.launch {
            runCatching { api.createInsurance(request) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteInsurance(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteInsurance(id) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun addInvestment(request: CreateInvestmentRequest) {
        viewModelScope.launch {
            runCatching { api.createInvestment(request) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    fun deleteInvestment(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteInvestment(id) }
                .onSuccess { refreshAll() }
                .onFailure { err -> _uiState.update { it.copy(error = ApiClient.extractErrorMessage(err)) } }
        }
    }

    class Factory(private val api: OneStopApi) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = FinanceViewModel(api) as T
    }
}

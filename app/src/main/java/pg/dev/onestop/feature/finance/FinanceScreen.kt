package pg.dev.onestop.feature.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.MonthSelectorBar
import pg.dev.onestop.core.ui.components.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    currencyCode: String,
    viewModel: FinanceViewModel
) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Financial Information", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = viewModel::refreshAll) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add ${state.selectedTab.label}")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = FinanceTab.entries.indexOf(state.selectedTab),
                edgePadding = 12.dp
            ) {
                FinanceTab.entries.forEach { tab ->
                    Tab(
                        selected = state.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = { Text(tab.label) }
                    )
                }
            }

            if (state.error != null) {
                ErrorBanner(
                    message = state.error!!,
                    onDismiss = viewModel::clearError,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (state.isLoading && state.budgets.isEmpty() && state.expenses.isEmpty() &&
                state.loans.isEmpty() && state.insurances.isEmpty() && state.investments.isEmpty()
            ) {
                LoadingView()
            } else {
                when (state.selectedTab) {
                    FinanceTab.BUDGET -> BudgetTabContent(state, currencyCode, viewModel)
                    FinanceTab.EXPENSES -> ExpensesTabContent(state, currencyCode, viewModel)
                    FinanceTab.LOANS -> LoansTabContent(state, currencyCode, viewModel)
                    FinanceTab.INSURANCE -> InsuranceTabContent(state, currencyCode, viewModel)
                    FinanceTab.INVESTMENTS -> InvestmentsTabContent(state, currencyCode, viewModel)
                }
            }
        }
    }

    if (showAddDialog) {
        when (state.selectedTab) {
            FinanceTab.BUDGET -> AddBudgetDialog(
                month = state.month,
                onDismiss = { showAddDialog = false },
                onSubmit = { cat, amt, notes ->
                    showAddDialog = false
                    viewModel.upsertBudget(cat, amt, notes)
                }
            )
            FinanceTab.EXPENSES -> AddExpenseDialog(
                onDismiss = { showAddDialog = false },
                onSubmit = { req ->
                    showAddDialog = false
                    viewModel.addExpense(req)
                }
            )
            FinanceTab.LOANS -> AddLoanDialog(
                onDismiss = { showAddDialog = false },
                onSubmit = { req ->
                    showAddDialog = false
                    viewModel.addLoan(req)
                }
            )
            FinanceTab.INSURANCE -> AddInsuranceDialog(
                onDismiss = { showAddDialog = false },
                onSubmit = { req ->
                    showAddDialog = false
                    viewModel.addInsurance(req)
                }
            )
            FinanceTab.INVESTMENTS -> AddInvestmentDialog(
                onDismiss = { showAddDialog = false },
                onSubmit = { req ->
                    showAddDialog = false
                    viewModel.addInvestment(req)
                }
            )
        }
    }
}

@Composable
private fun BudgetTabContent(
    state: FinanceUiState,
    currency: String,
    viewModel: FinanceViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthSelectorBar(
                month = state.month,
                onPrevious = { viewModel.shiftMonth(-1) },
                onNext = { viewModel.shiftMonth(1) }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Planned Budget",
                    value = Formatters.formatMoney(state.totalPlanned, currency),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Actual Spent",
                    value = Formatters.formatMoney(state.totalMonthSpent, currency),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.budgets.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No monthly budgets set",
                    subtitle = "Tap + to add category budgets for ${Formatters.formatMonthLabel(state.month)}."
                )
            }
        } else {
            items(state.budgets, key = { it.id }) { budget ->
                val spent = budget.spentAmount ?: 0.0
                val ratio = if (budget.plannedAmount > 0) (spent / budget.plannedAmount).toFloat().coerceIn(0f, 1f) else 0f
                val overBudget = spent > budget.plannedAmount && budget.plannedAmount > 0
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(budget.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { viewModel.deleteBudget(budget.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete budget")
                            }
                        }
                        Text(
                            text = "${Formatters.formatMoney(spent, currency)} / ${Formatters.formatMoney(budget.plannedAmount, currency)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (overBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = if (overBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        if (!budget.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(budget.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun ExpensesTabContent(
    state: FinanceUiState,
    currency: String,
    viewModel: FinanceViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthSelectorBar(
                month = state.month,
                onPrevious = { viewModel.shiftMonth(-1) },
                onNext = { viewModel.shiftMonth(1) }
            )
        }
        item {
            StatCard(
                title = "Total Expenses (${Formatters.formatMonthLabel(state.month)})",
                value = Formatters.formatMoney(state.totalMonthSpent, currency),
                subtitle = "${state.expenses.size} transactions",
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (state.expenses.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No expenses recorded",
                    subtitle = "Tap + to log a family expense."
                )
            }
        } else {
            items(state.expenses, key = { it.id }) { exp ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = listOfNotNull(exp.category, exp.expenseDate, exp.paymentMode).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!exp.createdByName.isNullOrBlank()) {
                                Text(
                                    text = "Added by ${exp.createdByName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = Formatters.formatMoney(exp.amount, currency),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete expense")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun LoansTabContent(
    state: FinanceUiState,
    currency: String,
    viewModel: FinanceViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Total Monthly EMI",
                    value = Formatters.formatMoney(state.totalMonthlyEmi, currency),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Current Due",
                    value = Formatters.formatMoney(state.totalLoanDue, currency),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.loans.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No loans tracked",
                    subtitle = "Tap + to record lender, EMI, current due, and interest rate."
                )
            }
        } else {
            items(state.loans, key = { it.id }) { loan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loan.lender, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (!loan.loanType.isNullOrBlank()) {
                                    Text(loan.loanType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            AssistChip(onClick = {}, label = { Text("${loan.interestRate}% p.a.") })
                            IconButton(onClick = { viewModel.deleteLoan(loan.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete loan")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("EMI: ${Formatters.formatMoney(loan.emiAmount, currency)}", fontWeight = FontWeight.SemiBold)
                            Text("Current Due: ${Formatters.formatMoney(loan.currentDue, currency)}", fontWeight = FontWeight.SemiBold)
                        }
                        if (loan.emiDueDay != null) {
                            Text(
                                text = "Due on day ${loan.emiDueDay} of each month",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun InsuranceTabContent(
    state: FinanceUiState,
    currency: String,
    viewModel: FinanceViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Total Coverage",
                    value = Formatters.formatMoney(state.totalCoverage, currency),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Premium",
                    value = Formatters.formatMoney(state.totalAnnualPremium, currency),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.insurances.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No insurance policies",
                    subtitle = "Tap + to track renewal dates, premiums, and coverage."
                )
            }
        } else {
            items(state.insurances, key = { it.id }) { policy ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(policy.policyName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = listOfNotNull(policy.provider, policy.policyType, policy.insuredMemberName).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deleteInsurance(policy.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete policy")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Renewal: ${policy.renewalDate}  •  Premium: ${Formatters.formatMoney(policy.premiumAmount, currency)} (${policy.premiumFrequency})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Coverage: ${Formatters.formatMoney(policy.coverageAmount, currency)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun InvestmentsTabContent(
    state: FinanceUiState,
    currency: String,
    viewModel: FinanceViewModel
) {
    val filtered = remember(state.investments, state.selectedInvestmentFilter) {
        val f = state.selectedInvestmentFilter
        if (f == null) state.investments else state.investments.filter { it.investmentType == f }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Total Invested",
                    value = Formatters.formatMoney(state.totalInvested, currency),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Current Value",
                    value = Formatters.formatMoney(state.totalCurrentValue, currency),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedInvestmentFilter == null,
                        onClick = { viewModel.setInvestmentFilter(null) },
                        label = { Text("All") }
                    )
                }
                items(INVESTMENT_TYPES) { (code, label) ->
                    FilterChip(
                        selected = state.selectedInvestmentFilter == code,
                        onClick = { viewModel.setInvestmentFilter(code) },
                        label = { Text(label) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No investments tracked",
                    subtitle = "Tap + to add FD, Mutual Funds, Stocks, PPF, Gold, SIPs, and maturity dates."
                )
            }
        } else {
            items(filtered, key = { it.id }) { inv ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inv.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = listOfNotNull(
                                        inv.investmentType.replace("_", " "),
                                        inv.institution,
                                        inv.accountOrFolioNo?.let { "Ref: $it" }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deleteInvestment(inv.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete investment")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Invested: ${Formatters.formatMoney(inv.investedAmount, currency)}", fontWeight = FontWeight.SemiBold)
                            val cur = inv.currentValue ?: inv.investedAmount
                            Text(
                                "Current: ${Formatters.formatMoney(cur, currency)}",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val details = buildList {
                            if (inv.expectedReturnRate != null) add("Exp. Return: ${inv.expectedReturnRate}%")
                            if (inv.isSip && inv.sipAmount != null) add("SIP: ${Formatters.formatMoney(inv.sipAmount, currency)}/${inv.sipFrequency ?: "MO"}")
                            if (!inv.startDate.isNullOrBlank()) add("Start: ${inv.startDate}")
                            if (!inv.maturityDate.isNullOrBlank()) add("Maturity: ${inv.maturityDate}")
                            if (!inv.ownerName.isNullOrBlank()) add("Owner: ${inv.ownerName}")
                        }
                        if (details.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = details.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

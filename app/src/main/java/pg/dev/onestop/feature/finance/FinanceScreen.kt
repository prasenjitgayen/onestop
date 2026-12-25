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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveWavyProgress
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.MonthSelectorBar
import pg.dev.onestop.core.ui.components.StatCard
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape
import java.util.Locale
import kotlin.math.roundToInt

private fun FinanceTab.icon(): ImageVector = when (this) {
    FinanceTab.BUDGET -> Icons.Rounded.AccountBalanceWallet
    FinanceTab.EXPENSES -> Icons.AutoMirrored.Rounded.ReceiptLong
    FinanceTab.LOANS -> Icons.Rounded.AccountBalance
    FinanceTab.INSURANCE -> Icons.Rounded.HealthAndSafety
    FinanceTab.INVESTMENTS -> Icons.AutoMirrored.Rounded.TrendingUp
}

private fun FinanceTab.fabLabel(): String = when (this) {
    FinanceTab.BUDGET -> "Set Budget"
    FinanceTab.EXPENSES -> "Add Expense"
    FinanceTab.LOANS -> "Add Loan"
    FinanceTab.INSURANCE -> "Add Policy"
    FinanceTab.INVESTMENTS -> "Add Investment"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FinanceScreen(
    currencyCode: String,
    viewModel: FinanceViewModel
) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        "Financial Hub",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = viewModel::refreshAll,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(state.selectedTab.fabLabel()) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FinanceTab.entries) { tab ->
                    FilledTonalToggleButton(
                        checked = state.selectedTab == tab,
                        onCheckedChange = { if (it) viewModel.selectTab(tab) },
                        icon = { Icon(tab.icon(), contentDescription = null) }
                    ) {
                        Text(tab.label)
                    }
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
                LoadingView(label = "Loading finances…")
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                    icon = Icons.Rounded.AccountBalanceWallet,
                    badgePolygon = MaterialShapes.Cookie9Sided,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Actual Spent",
                    value = Formatters.formatMoney(state.totalMonthSpent, currency),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    badgePolygon = MaterialShapes.SoftBurst,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.budgets.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No monthly budgets set",
                    subtitle = "Tap Set Budget to plan category limits for ${Formatters.formatMonthLabel(state.month)}.",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    polygon = MaterialShapes.Cookie9Sided
                )
            }
        } else {
            item {
                ExpressiveSectionHeader(title = "Category Budgets", count = state.budgets.size)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    state.budgets.forEachIndexed { index, budget ->
                        val spent = budget.spentAmount ?: 0.0
                        val ratio = if (budget.plannedAmount > 0) (spent / budget.plannedAmount).toFloat().coerceIn(0f, 1f) else 0f
                        val pct = (ratio * 100f).roundToInt()
                        val overBudget = spent > budget.plannedAmount && budget.plannedAmount > 0

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = expressiveGroupedItemShape(index, state.budgets.size),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = budget.category,
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = if (overBudget) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (overBudget) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        Text(
                                            text = if (overBudget) "Over" else "$pct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteBudget(budget.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete budget")
                                    }
                                }
                                Text(
                                    text = "${Formatters.formatMoney(spent, currency)} of ${Formatters.formatMoney(budget.plannedAmount, currency)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (overBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ExpressiveWavyProgress(
                                    progress = ratio,
                                    color = if (overBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                if (!budget.notes.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        budget.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                subtitle = "${state.expenses.size} family transactions",
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                badgePolygon = MaterialShapes.SoftBurst,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (state.expenses.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No expenses recorded",
                    subtitle = "Tap Add Expense to track spending for this month.",
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    polygon = MaterialShapes.SoftBurst
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Transactions", count = state.expenses.size) }
            itemsIndexed(state.expenses, key = { _, e -> e.id }) { index, exp ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.expenses.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, style = MaterialTheme.typography.titleMediumEmphasized)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ) {
                                    Text(
                                        text = exp.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = listOfNotNull(exp.expenseDate, exp.paymentMode).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!exp.createdByName.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Logged by ${exp.createdByName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Formatters.formatMoney(exp.amount, currency),
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete expense")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                    icon = Icons.Rounded.AccountBalance,
                    badgePolygon = MaterialShapes.Clover4Leaf,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Current Due",
                    value = Formatters.formatMoney(state.totalLoanDue, currency),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    badgePolygon = MaterialShapes.Cookie9Sided,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.loans.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No loans tracked",
                    subtitle = "Tap Add Loan to record lender, EMI, current due, and interest rate.",
                    icon = Icons.Rounded.AccountBalance,
                    polygon = MaterialShapes.Clover4Leaf
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Active Loans", count = state.loans.size) }
            itemsIndexed(state.loans, key = { _, l -> l.id }) { index, loan ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.loans.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loan.lender, style = MaterialTheme.typography.titleMediumEmphasized)
                                if (!loan.loanType.isNullOrBlank()) {
                                    Text(
                                        loan.loanType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ) {
                                Text(
                                    text = "${loan.interestRate}% p.a.",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteLoan(loan.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete loan")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text("Monthly EMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatMoney(loan.emiAmount, currency), style = MaterialTheme.typography.titleMediumEmphasized)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text("Current Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        Formatters.formatMoney(loan.currentDue, currency),
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        if (loan.emiDueDay != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "EMI due on day ${loan.emiDueDay} of each month",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                    icon = Icons.Rounded.HealthAndSafety,
                    badgePolygon = MaterialShapes.Flower,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Premium",
                    value = Formatters.formatMoney(state.totalAnnualPremium, currency),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    badgePolygon = MaterialShapes.Cookie9Sided,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.insurances.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No insurance policies",
                    subtitle = "Tap Add Policy to track renewal dates, premiums, and coverage.",
                    icon = Icons.Rounded.HealthAndSafety,
                    polygon = MaterialShapes.Flower
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Policies", count = state.insurances.size) }
            itemsIndexed(state.insurances, key = { _, p -> p.id }) { index, policy ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.insurances.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(policy.policyName, style = MaterialTheme.typography.titleMediumEmphasized)
                                Text(
                                    text = listOfNotNull(policy.provider, policy.policyType, policy.insuredMemberName).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deleteInsurance(policy.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete policy")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ) {
                                Text(
                                    text = "Renewal ${policy.renewalDate}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Text(
                                    text = "Cover ${Formatters.formatMoney(policy.coverageAmount, currency)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Premium: ${Formatters.formatMoney(policy.premiumAmount, currency)} (${policy.premiumFrequency.replace("_", " ")})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                    icon = Icons.Rounded.AccountBalanceWallet,
                    badgePolygon = MaterialShapes.Cookie9Sided,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Current Value",
                    value = Formatters.formatMoney(state.totalCurrentValue, currency),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    badgePolygon = MaterialShapes.Sunny,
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
                        shape = CircleShape,
                        label = { Text("All") }
                    )
                }
                items(INVESTMENT_TYPES) { (code, label) ->
                    FilterChip(
                        selected = state.selectedInvestmentFilter == code,
                        onClick = { viewModel.setInvestmentFilter(code) },
                        shape = CircleShape,
                        label = { Text(label) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No investments tracked",
                    subtitle = "Tap Add Investment to log FDs, Mutual Funds, Stocks, PPF, Gold, SIPs, and maturity dates.",
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    polygon = MaterialShapes.Sunny
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Holdings", count = filtered.size) }
            itemsIndexed(filtered, key = { _, inv -> inv.id }) { index, inv ->
                val cur = inv.currentValue ?: inv.investedAmount
                val gainPct = if (inv.investedAmount > 0) ((cur - inv.investedAmount) / inv.investedAmount) * 100.0 else null

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, filtered.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inv.name, style = MaterialTheme.typography.titleMediumEmphasized)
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
                            if (gainPct != null && inv.currentValue != null) {
                                val positive = gainPct >= 0.0
                                Surface(
                                    shape = CircleShape,
                                    color = if (positive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    contentColor = if (positive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                ) {
                                    val sign = if (positive) "+" else ""
                                    Text(
                                        text = "$sign${String.format(Locale.US, "%.1f", gainPct)}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteInvestment(inv.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete investment")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text("Invested", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatMoney(inv.investedAmount, currency), style = MaterialTheme.typography.titleMediumEmphasized)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text("Current Value", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        Formatters.formatMoney(cur, currency),
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        val details = buildList {
                            if (inv.expectedReturnRate != null) add("Exp. Return: ${inv.expectedReturnRate}%")
                            if (inv.isSip && inv.sipAmount != null) add("SIP: ${Formatters.formatMoney(inv.sipAmount, currency)}/${inv.sipFrequency ?: "MO"}")
                            if (!inv.startDate.isNullOrBlank()) add("Start: ${inv.startDate}")
                            if (!inv.maturityDate.isNullOrBlank()) add("Maturity: ${inv.maturityDate}")
                            if (!inv.ownerName.isNullOrBlank()) add("Owner: ${inv.ownerName}")
                        }
                        if (details.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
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
        item { Spacer(Modifier.height(84.dp)) }
    }
}

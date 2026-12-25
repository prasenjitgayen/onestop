package pg.dev.onestop.feature.dashboard

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.storage.UserSession
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    session: UserSession,
    viewModel: DashboardViewModel,
    onOpenFamily: () -> Unit,
    onNavigateTab: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val currency = session.user.currencyCode

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(session.user.familyName, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Hello, ${session.user.fullName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onOpenFamily) {
                        Icon(Icons.Default.Group, contentDescription = "Family & Invites")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading && state.financeSummary == null) {
            LoadingView(Modifier.padding(innerPadding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.error != null) {
                item { ErrorBanner(message = state.error!!) }
            }

            // Monthly Budget Overview Card
            state.financeSummary?.let { fin ->
                item {
                    val ratio = if (fin.monthlyBudgetPlanned > 0) {
                        (fin.monthlyExpenseTotal / fin.monthlyBudgetPlanned).toFloat().coerceIn(0f, 1f)
                    } else 0f

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateTab("finance") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${Formatters.formatMonthLabel(fin.month)} Budget",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Icon(
                                    Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${Formatters.formatMoney(fin.monthlyExpenseTotal, currency)} spent of ${Formatters.formatMoney(fin.monthlyBudgetPlanned, currency)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "EMI: ${Formatters.formatMoney(fin.totalMonthlyEmi, currency)}/mo  •  Investments: ${Formatters.formatMoney(fin.totalInvestmentCurrentValue, currency)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (fin.upcomingInsuranceRenewals.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateTab("finance") },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Upcoming Insurance Renewals (60 days)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                fin.upcomingInsuranceRenewals.take(3).forEach { policy ->
                                    Text(
                                        text = "• ${policy.policyName} (${policy.provider}) — Due ${policy.renewalDate} • ${Formatters.formatMoney(policy.premiumAmount, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Snapshot Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val pendingGroc = state.grocery?.pendingCount ?: 0
                    val doneGroc = state.grocery?.doneCount ?: 0
                    StatCard(
                        title = "Grocery To Buy",
                        value = "$pendingGroc items",
                        subtitle = "$doneGroc done this month",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab("grocery") }
                    )

                    val activeTours = state.tours.size
                    val latestTour = state.tours.firstOrNull()?.destination ?: "Plan a trip"
                    StatCard(
                        title = "Family Tours",
                        value = "$activeTours trips",
                        subtitle = latestTour,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab("tours") }
                    )
                }
            }

            // Module Shortcuts
            item {
                Text(
                    text = "Family Modules",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModuleRowCard(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "Financial Information",
                        subtitle = "Monthly Budget, Expenses, Loans, Insurance & Investments",
                        onClick = { onNavigateTab("finance") }
                    )
                    ModuleRowCard(
                        icon = Icons.Default.ShoppingCart,
                        title = "Monthly Grocery List",
                        subtitle = "Master List & Requirement List with member & timestamp tracking",
                        onClick = { onNavigateTab("grocery") }
                    )
                    ModuleRowCard(
                        icon = Icons.Default.MedicalServices,
                        title = "Family Health & Fever Manager",
                        subtitle = "${state.healthProfiles.size} family health profiles • Height, Weight & Fever logs",
                        onClick = { onNavigateTab("health") }
                    )
                    ModuleRowCard(
                        icon = Icons.Default.FlightTakeoff,
                        title = "Tour Expense Details",
                        subtitle = "Trips, participants, multi-payer expenses & settlements",
                        onClick = { onNavigateTab("tours") }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

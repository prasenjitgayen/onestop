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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import pg.dev.onestop.core.storage.UserSession
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.ExpressiveWavyProgress
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.OneStopFamilyLogo
import pg.dev.onestop.core.ui.components.StatCard
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape
import kotlin.math.roundToInt

private data class ModuleShortcut(
    val route: String,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val polygon: RoundedPolygon,
    val containerColor: Color,
    val contentColor: Color
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    session: UserSession,
    viewModel: DashboardViewModel,
    onOpenFamily: () -> Unit,
    onNavigateTab: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val currency = session.user.currencyCode
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeTopAppBar(
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OneStopFamilyLogo(size = 44.dp)
                        Column {
                            Text(
                                text = session.user.familyName,
                                style = MaterialTheme.typography.headlineMediumEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Welcome back, ${session.user.fullName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = viewModel::refresh,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalIconButton(
                        onClick = onOpenFamily,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = "Family & Invites")
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading && state.financeSummary == null) {
            LoadingView(Modifier.padding(innerPadding), label = "Loading family hub…")
            return@Scaffold
        }

        val modules = listOf(
            ModuleShortcut(
                route = "finance",
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "Financial Information",
                subtitle = "Budget, Expenses, Loans, Insurance & Investments",
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            ModuleShortcut(
                route = "grocery",
                icon = Icons.Rounded.ShoppingCart,
                title = "Monthly Grocery List",
                subtitle = "Master List & Requirement List with member tracking",
                polygon = MaterialShapes.SoftBurst,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ),
            ModuleShortcut(
                route = "health",
                icon = Icons.Rounded.MedicalServices,
                title = "Family Health & Fever Manager",
                subtitle = "${state.healthProfiles.size} family profiles • Vitals & Fever logs",
                polygon = MaterialShapes.Flower,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            ),
            ModuleShortcut(
                route = "tours",
                icon = Icons.Rounded.FlightTakeoff,
                title = "Tour Expense Details",
                subtitle = "Trips, participants, multi-payer splits & settlements",
                polygon = MaterialShapes.Sunny,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.error != null) {
                item { ErrorBanner(message = state.error!!) }
            }

            // Expressive Monthly Budget Hero Card
            state.financeSummary?.let { fin ->
                item {
                    val ratio = if (fin.monthlyBudgetPlanned > 0) {
                        (fin.monthlyExpenseTotal / fin.monthlyBudgetPlanned).toFloat().coerceIn(0f, 1f)
                    } else 0f
                    val pct = (ratio * 100f).roundToInt()
                    val isOverBudget = fin.monthlyBudgetPlanned > 0 && fin.monthlyExpenseTotal > fin.monthlyBudgetPlanned

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.extraLarge)
                            .clickable { onNavigateTab("finance") },
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ExpressiveShapeIconBadge(
                                        icon = Icons.Rounded.AccountBalanceWallet,
                                        polygon = MaterialShapes.Cookie9Sided,
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        size = 44.dp,
                                        iconSize = 22.dp
                                    )
                                    Column {
                                        Text(
                                            text = Formatters.formatMonthLabel(fin.month),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = "Monthly Budget",
                                            style = MaterialTheme.typography.titleMediumEmphasized
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    contentColor = if (isOverBudget) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text(
                                        text = if (isOverBudget) "Over" else "$pct%",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = Formatters.formatMoney(fin.monthlyExpenseTotal, currency),
                                style = MaterialTheme.typography.displaySmallEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "spent of ${Formatters.formatMoney(fin.monthlyBudgetPlanned, currency)} planned",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            ExpressiveWavyProgress(
                                progress = ratio,
                                color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Text(
                                            text = "Monthly EMI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = Formatters.formatMoney(fin.totalMonthlyEmi, currency),
                                            style = MaterialTheme.typography.titleMediumEmphasized,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Text(
                                            text = "Investments",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = Formatters.formatMoney(fin.totalInvestmentCurrentValue, currency),
                                            style = MaterialTheme.typography.titleMediumEmphasized,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (fin.upcomingInsuranceRenewals.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .clickable { onNavigateTab("finance") },
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ExpressiveShapeIconBadge(
                                        icon = Icons.Rounded.HealthAndSafety,
                                        polygon = MaterialShapes.Clover4Leaf,
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                        size = 38.dp,
                                        iconSize = 20.dp
                                    )
                                    Text(
                                        text = "Upcoming Insurance Renewals",
                                        style = MaterialTheme.typography.titleMediumEmphasized
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                fin.upcomingInsuranceRenewals.take(3).forEach { policy ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = policy.policyName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${policy.provider} • Due ${policy.renewalDate}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = Formatters.formatMoney(policy.premiumAmount, currency),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Expressive Bento Snapshot Grid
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
                        icon = Icons.Rounded.ShoppingCart,
                        badgePolygon = MaterialShapes.SoftBurst,
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.large)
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
                        icon = Icons.Rounded.FlightTakeoff,
                        badgePolygon = MaterialShapes.Sunny,
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onNavigateTab("tours") }
                    )
                }
            }

            // Expressive Grouped Module List
            item {
                ExpressiveSectionHeader(title = "Family Modules", count = modules.size)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    modules.forEachIndexed { index, module ->
                        ModuleRowCard(
                            module = module,
                            shape = expressiveGroupedItemShape(index, modules.size),
                            onClick = { onNavigateTab(module.route) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ModuleRowCard(
    module: ModuleShortcut,
    shape: Shape,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveShapeIconBadge(
                icon = module.icon,
                polygon = module.polygon,
                containerColor = module.containerColor,
                contentColor = module.contentColor,
                size = 46.dp,
                iconSize = 22.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(6.dp)
                )
            }
        }
    }
}

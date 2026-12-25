package pg.dev.onestop.core.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.storage.SessionManager
import pg.dev.onestop.core.storage.SessionState
import pg.dev.onestop.core.storage.UserSession
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.feature.auth.AuthScreen
import pg.dev.onestop.feature.auth.AuthViewModel
import pg.dev.onestop.feature.dashboard.DashboardScreen
import pg.dev.onestop.feature.dashboard.DashboardViewModel
import pg.dev.onestop.feature.family.FamilyScreen
import pg.dev.onestop.feature.family.FamilyViewModel
import pg.dev.onestop.feature.finance.FinanceScreen
import pg.dev.onestop.feature.finance.FinanceViewModel
import pg.dev.onestop.feature.grocery.GroceryScreen
import pg.dev.onestop.feature.grocery.GroceryViewModel
import pg.dev.onestop.feature.health.HealthScreen
import pg.dev.onestop.feature.health.HealthViewModel
import pg.dev.onestop.feature.tours.ToursScreen
import pg.dev.onestop.feature.tours.ToursViewModel

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_TABS = listOf(
    BottomTab("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab("finance", "Finance", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    BottomTab("grocery", "Grocery", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    BottomTab("health", "Health", Icons.Rounded.MedicalServices, Icons.Outlined.MedicalServices),
    BottomTab("tours", "Tours", Icons.Rounded.FlightTakeoff, Icons.Outlined.FlightTakeoff)
)

@Composable
fun OneStopApp(
    api: OneStopApi,
    sessionManager: SessionManager
) {
    val sessionState by sessionManager.state.collectAsState()

    when (val state = sessionState) {
        SessionState.Loading -> LoadingView(label = "Opening OneStop…", showBrandLogo = true)
        SessionState.SignedOut -> {
            val authVm: AuthViewModel = viewModel(factory = AuthViewModel.Factory(api, sessionManager))
            AuthScreen(viewModel = authVm)
        }
        is SessionState.Authenticated -> {
            AuthenticatedShell(
                session = state.session,
                api = api,
                sessionManager = sessionManager
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    session: UserSession,
    api: OneStopApi,
    sessionManager: SessionManager
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = MAIN_TABS.any { it.route == currentRoute }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 0.dp
                ) {
                    MAIN_TABS.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = "home",
                enterTransition = {
                    fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220))
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(160))
                }
            ) {
                composable("home") {
                    val vm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(api))
                    DashboardScreen(
                        session = session,
                        viewModel = vm,
                        onOpenFamily = { navController.navigate("family") },
                        onNavigateTab = ::navigateToTab
                    )
                }
                composable("finance") {
                    val vm: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory(api))
                    FinanceScreen(
                        currencyCode = session.user.currencyCode,
                        viewModel = vm
                    )
                }
                composable("grocery") {
                    val vm: GroceryViewModel = viewModel(factory = GroceryViewModel.Factory(api))
                    GroceryScreen(viewModel = vm)
                }
                composable("health") {
                    val vm: HealthViewModel = viewModel(factory = HealthViewModel.Factory(api))
                    HealthScreen(viewModel = vm)
                }
                composable("tours") {
                    val vm: ToursViewModel = viewModel(factory = ToursViewModel.Factory(api))
                    ToursScreen(
                        currencyCode = session.user.currencyCode,
                        viewModel = vm
                    )
                }
                composable("family") {
                    val vm: FamilyViewModel = viewModel(factory = FamilyViewModel.Factory(api, sessionManager))
                    FamilyScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

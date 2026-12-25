package pg.dev.onestop.core.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
    val icon: ImageVector
)

private val MAIN_TABS = listOf(
    BottomTab("home", "Home", Icons.Default.Home),
    BottomTab("finance", "Finance", Icons.Default.AccountBalanceWallet),
    BottomTab("grocery", "Grocery", Icons.Default.ShoppingCart),
    BottomTab("health", "Health", Icons.Default.MedicalServices),
    BottomTab("tours", "Tours", Icons.Default.FlightTakeoff)
)

@Composable
fun OneStopApp(
    api: OneStopApi,
    sessionManager: SessionManager
) {
    val sessionState by sessionManager.state.collectAsState()

    when (val state = sessionState) {
        SessionState.Loading -> LoadingView()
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
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    MAIN_TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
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
                startDestination = "home"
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

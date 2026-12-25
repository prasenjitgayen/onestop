package pg.dev.onestop.feature.tours

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.TourExpensePayerInput
import pg.dev.onestop.core.network.TourParticipantDto
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.StatCard
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

private val JOURNEY_MODES = listOf("Car", "Train", "Flight", "Bus", "Bike", "Other")

private fun journeyIcon(mode: String): ImageVector = when (mode.lowercase()) {
    "car" -> Icons.Rounded.DirectionsCar
    "train" -> Icons.Rounded.Train
    "flight" -> Icons.Rounded.FlightTakeoff
    "bus" -> Icons.Rounded.DirectionsBus
    "bike" -> Icons.Rounded.TwoWheeler
    else -> Icons.Rounded.FlightTakeoff
}

@Composable
fun ToursScreen(
    currencyCode: String,
    viewModel: ToursViewModel
) {
    val state by viewModel.uiState.collectAsState()

    if (state.selectedTour != null) {
        TourDetailScreen(
            state = state,
            currency = currencyCode,
            viewModel = viewModel
        )
    } else {
        ToursListScreen(
            state = state,
            currency = currencyCode,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToursListScreen(
    state: ToursUiState,
    currency: String,
    viewModel: ToursViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        "Family Tours",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = viewModel::refreshTours,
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
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Create Tour") },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    ) { innerPadding ->
        if (state.isLoading && state.tours.isEmpty()) {
            LoadingView(Modifier.padding(innerPadding), label = "Loading tours…")
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.error != null) {
                item { ErrorBanner(message = state.error, onDismiss = viewModel::clearError) }
            }

            if (state.tours.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No family tours yet",
                        subtitle = "Tap Create Tour to plan a trip with destination, dates, mode of journey, and participants.",
                        icon = Icons.Rounded.FlightTakeoff,
                        polygon = MaterialShapes.Sunny
                    )
                }
            } else {
                item { ExpressiveSectionHeader(title = "Your Trips", count = state.tours.size) }
                itemsIndexed(state.tours, key = { _, t -> t.id }) { _, tour ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable { viewModel.openTour(tour.id) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                ExpressiveShapeIconBadge(
                                    icon = journeyIcon(tour.modeOfJourney),
                                    polygon = MaterialShapes.Sunny,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    size = 48.dp,
                                    iconSize = 22.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tour.title, style = MaterialTheme.typography.titleLargeEmphasized)
                                    Text(
                                        text = "${tour.destination} • ${tour.startDate} to ${tour.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteTour(tour.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete tour")
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ) {
                                        Text(
                                            text = tour.modeOfJourney,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = "${tour.participantCount} people",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = Formatters.formatMoney(tour.totalExpense, currency),
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateTourDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, dest, start, end, mode, participants, notes ->
                showCreateDialog = false
                viewModel.createTour(title, dest, start, end, mode, participants, notes)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TourDetailScreen(
    state: ToursUiState,
    currency: String,
    viewModel: ToursViewModel
) {
    val tour = state.selectedTour ?: return
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showAddParticipant by remember { mutableStateOf(false) }
    var showAddExpense by remember { mutableStateOf(false) }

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
                    Column {
                        Text(tour.title, style = MaterialTheme.typography.headlineMediumEmphasized)
                        Text(
                            text = "${tour.destination} • ${tour.modeOfJourney}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = viewModel::closeTourDetail,
                        modifier = Modifier.padding(start = 8.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to tours")
                    }
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = { showAddParticipant = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Add participant")
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )
        },
        floatingActionButton = {
            if (state.participants.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddExpense = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Add Expense") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.error != null) {
                item { ErrorBanner(message = state.error, onDismiss = viewModel::clearError) }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard(
                        title = "Total Tour Spend",
                        value = Formatters.formatMoney(tour.totalExpense, currency),
                        subtitle = "${tour.startDate} → ${tour.endDate}",
                        icon = journeyIcon(tour.modeOfJourney),
                        badgePolygon = MaterialShapes.Sunny,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Per Person Share",
                        value = Formatters.formatMoney(state.settlement?.equalShare ?: 0.0, currency),
                        subtitle = "${state.participants.size} participants",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        icon = Icons.Rounded.Group,
                        badgePolygon = MaterialShapes.Clover4Leaf,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                ExpressiveSectionHeader(
                    title = "Participants",
                    count = state.participants.size,
                    trailing = {
                        TextButton(onClick = { showAddParticipant = true }) { Text("+ Add") }
                    }
                )
                Spacer(Modifier.height(6.dp))
                if (state.participants.isEmpty()) {
                    Text(
                        "Add participants first to record multi-payer expenses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.participants.forEach { p ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = p.participantName,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                ExpressiveSectionHeader(title = "Tour Expenses", count = state.expenses.size)
            }

            if (state.expenses.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No tour expenses yet",
                        subtitle = "Tap Add Expense to record an item paid by one or multiple participants.",
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        polygon = MaterialShapes.SoftBurst
                    )
                }
            } else {
                itemsIndexed(state.expenses, key = { _, e -> e.id }) { index, exp ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = expressiveGroupedItemShape(index, state.expenses.size),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.item, style = MaterialTheme.typography.titleMediumEmphasized)
                                    Text(
                                        text = listOfNotNull(exp.category, exp.expenseDate).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = Formatters.formatMoney(exp.totalAmount, currency),
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete tour expense")
                                }
                            }
                            if (exp.payers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    exp.payers.forEach { payer ->
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ) {
                                            Text(
                                                text = "${payer.participantName}: ${Formatters.formatMoney(payer.paidAmount, currency)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.settlement?.let { settle ->
                if (settle.balances.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Settlement Breakdown",
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                settle.balances.forEach { b ->
                                    val sign = if (b.netBalance >= 0) "+" else ""
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = b.participantName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            Text(
                                                text = "Paid ${Formatters.formatMoney(b.totalPaid, currency)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.78f)
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = if (b.netBalance >= 0) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.errorContainer
                                            },
                                            contentColor = if (b.netBalance >= 0) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            }
                                        ) {
                                            Text(
                                                text = "$sign${Formatters.formatMoney(b.netBalance, currency)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                if (settle.transfers.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.16f)
                                    )
                                    Text(
                                        "Suggested Transfers",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    settle.transfers.forEach { t ->
                                        Surface(
                                            shape = MaterialTheme.shapes.medium,
                                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(t.fromParticipantName, fontWeight = FontWeight.SemiBold)
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.ArrowForward,
                                                        contentDescription = "pays",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(t.toParticipantName, fontWeight = FontWeight.SemiBold)
                                                }
                                                Text(
                                                    text = Formatters.formatMoney(t.amount, currency),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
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

    if (showAddParticipant) {
        AddParticipantDialog(
            onDismiss = { showAddParticipant = false },
            onSubmit = { name ->
                showAddParticipant = false
                viewModel.addParticipant(name)
            }
        )
    }

    if (showAddExpense) {
        AddMultiPayerExpenseDialog(
            participants = state.participants,
            currency = currency,
            onDismiss = { showAddExpense = false },
            onSubmit = { item, total, cat, date, notes, payers ->
                showAddExpense = false
                viewModel.addExpense(item, total, cat, date, notes, payers)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CreateTourDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        title: String?,
        destination: String,
        startDate: String,
        endDate: String,
        mode: String,
        participants: List<String>,
        notes: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var endDate by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var mode by remember { mutableStateOf("Car") }
    var participantsCsv by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.FlightTakeoff,
                polygon = MaterialShapes.Sunny,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Create Tour", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination (e.g. Manali, Goa)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Trip Title (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start") },
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End") },
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Mode of Journey", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    JOURNEY_MODES.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            shape = CircleShape,
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = participantsCsv,
                    onValueChange = { participantsCsv = it },
                    label = { Text("Participants (comma-separated)") },
                    placeholder = { Text("e.g. Dad, Mom, Priya, Uncle Ravi") },
                    shape = ExpressiveInputShape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    shape = ExpressiveInputShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val names = participantsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onSubmit(title, destination, startDate, endDate, mode, names, notes)
                },
                enabled = destination.isNotBlank() && startDate.length == 10 && endDate.length == 10,
                shape = CircleShape
            ) { Text("Create Tour") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddParticipantDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.PersonAdd,
                polygon = MaterialShapes.Clover4Leaf,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Tour Participant", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Participant Name") },
                shape = ExpressiveInputShape,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name) },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddMultiPayerExpenseDialog(
    participants: List<TourParticipantDto>,
    currency: String,
    onDismiss: () -> Unit,
    onSubmit: (
        item: String,
        totalAmount: Double,
        category: String?,
        expenseDate: String,
        notes: String?,
        payers: List<TourExpensePayerInput>
    ) -> Unit
) {
    var item by remember { mutableStateOf("") }
    var totalStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var date by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var notes by remember { mutableStateOf("") }

    val selectedPayers = remember {
        mutableStateMapOf<String, String>().apply {
            participants.firstOrNull()?.let { put(it.id, "") }
        }
    }

    val totalAmount = totalStr.toDoubleOrNull() ?: 0.0
    val payerSum = selectedPayers.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
    val remaining = totalAmount - payerSum
    val validPayers = selectedPayers.isNotEmpty() &&
        selectedPayers.values.all { (it.toDoubleOrNull() ?: 0.0) > 0.0 } &&
        totalAmount > 0.0 &&
        abs(remaining) <= 0.01

    fun splitEqually() {
        val ids = selectedPayers.keys.toList()
        if (ids.isEmpty() || totalAmount <= 0.0) return
        val totalPaise = (totalAmount * 100.0).roundToLong()
        val base = totalPaise / ids.size
        val remainder = totalPaise - (base * ids.size)
        ids.forEachIndexed { idx, id ->
            val sharePaise = base + if (idx == 0) remainder else 0L
            val value = sharePaise / 100.0
            selectedPayers[id] = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.2f", value)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                polygon = MaterialShapes.SoftBurst,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Tour Expense", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = item,
                    onValueChange = { item = it },
                    label = { Text("Item (e.g. Hotel, Dinner, Fuel)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = totalStr,
                    onValueChange = { next ->
                        totalStr = next
                        if (selectedPayers.size == 1) {
                            val onlyId = selectedPayers.keys.first()
                            selectedPayers[onlyId] = next
                        }
                    },
                    label = { Text("Total Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date") },
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Paid By (1 or more)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FilledTonalButton(
                        onClick = { splitEqually() },
                        enabled = totalAmount > 0 && selectedPayers.isNotEmpty(),
                        shape = CircleShape
                    ) {
                        Text("Split Equally")
                    }
                }

                participants.forEach { p ->
                    val checked = selectedPayers.containsKey(p.id)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    val defaultFill = if (selectedPayers.isEmpty()) totalStr else ""
                                    selectedPayers[p.id] = defaultFill
                                } else {
                                    selectedPayers.remove(p.id)
                                }
                            }
                        )
                        Text(p.participantName, modifier = Modifier.weight(1f))
                        if (checked) {
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = selectedPayers[p.id].orEmpty(),
                                onValueChange = { selectedPayers[p.id] = it },
                                label = { Text("Paid") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = ExpressiveInputShape,
                                singleLine = true,
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }
                }

                val matched = abs(remaining) <= 0.01 && totalAmount > 0
                Surface(
                    shape = CircleShape,
                    color = if (matched) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (matched) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Text(
                        text = if (matched) {
                            "Payer total matches (${Formatters.formatMoney(payerSum, currency)})"
                        } else {
                            "Remaining: ${Formatters.formatMoney(remaining, currency)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    shape = ExpressiveInputShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val inputs = selectedPayers.map { entry ->
                        TourExpensePayerInput(
                            participantId = entry.key,
                            paidAmount = entry.value.toDouble()
                        )
                    }
                    onSubmit(item, totalAmount, category, date, notes, inputs)
                },
                enabled = item.isNotBlank() && date.length == 10 && validPayers,
                shape = CircleShape
            ) { Text("Save Expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

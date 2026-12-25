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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.TourExpensePayerInput
import pg.dev.onestop.core.network.TourParticipantDto
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.StatCard
import kotlin.math.abs
import kotlin.math.roundToLong

private val JOURNEY_MODES = listOf("Car", "Train", "Flight", "Bus", "Bike", "Other")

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToursListScreen(
    state: ToursUiState,
    currency: String,
    viewModel: ToursViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tour Expense Details", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = viewModel::refreshTours) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Create tour")
            }
        }
    ) { innerPadding ->
        if (state.isLoading && state.tours.isEmpty()) {
            LoadingView(Modifier.padding(innerPadding))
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
                        subtitle = "Tap + to create a tour with destination, dates, mode of journey, and participants.",
                        icon = Icons.Default.FlightTakeoff
                    )
                }
            } else {
                items(state.tours, key = { it.id }) { tour ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.openTour(tour.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tour.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${tour.destination}  •  ${tour.startDate} to ${tour.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AssistChip(onClick = {}, label = { Text(tour.modeOfJourney) })
                                IconButton(onClick = { viewModel.deleteTour(tour.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete tour")
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${tour.participantCount} participants",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Total: ${Formatters.formatMoney(tour.totalExpense, currency)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TourDetailScreen(
    state: ToursUiState,
    currency: String,
    viewModel: ToursViewModel
) {
    val tour = state.selectedTour ?: return
    var showAddParticipant by remember { mutableStateOf(false) }
    var showAddExpense by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(tour.title, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${tour.destination} • ${tour.modeOfJourney}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = viewModel::closeTourDetail) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to tours")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddParticipant = true }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add participant")
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.participants.isNotEmpty()) {
                FloatingActionButton(onClick = { showAddExpense = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add tour expense")
                }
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
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Per Person Share",
                        value = Formatters.formatMoney(state.settlement?.equalShare ?: 0.0, currency),
                        subtitle = "${state.participants.size} participants",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Participants", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { showAddParticipant = true }) { Text("+ Add") }
                }
                if (state.participants.isEmpty()) {
                    Text(
                        "Add participants first to record multi-payer expenses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.participants.forEach { p ->
                            AssistChip(onClick = {}, label = { Text(p.participantName) })
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Tour Expenses (${state.expenses.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (state.expenses.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No tour expenses yet",
                        subtitle = "Tap + to add an expense paid by one or multiple participants."
                    )
                }
            } else {
                items(state.expenses, key = { it.id }) { exp ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.item, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = listOfNotNull(exp.category, exp.expenseDate).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = Formatters.formatMoney(exp.totalAmount, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete tour expense")
                                }
                            }
                            if (exp.payers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Paid by: " + exp.payers.joinToString("  •  ") {
                                        "${it.participantName} (${Formatters.formatMoney(it.paidAmount, currency)})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Settlement Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                settle.balances.forEach { b ->
                                    val sign = if (b.netBalance >= 0) "+" else ""
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${b.participantName} (Paid ${Formatters.formatMoney(b.totalPaid, currency)})")
                                        Text(
                                            text = "$sign${Formatters.formatMoney(b.netBalance, currency)}",
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (b.netBalance >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                if (settle.transfers.isNotEmpty()) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Text("Suggested Transfers", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    settle.transfers.forEach { t ->
                                        Text(
                                            text = "• ${t.fromParticipantName} pays ${t.toParticipantName}: ${Formatters.formatMoney(t.amount, currency)}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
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

@OptIn(ExperimentalLayoutApi::class)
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
        title = { Text("Create Tour") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination (e.g. Manali, Goa)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Trip Title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End YYYY-MM-DD") },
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
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = participantsCsv,
                    onValueChange = { participantsCsv = it },
                    label = { Text("Participants (comma-separated)") },
                    placeholder = { Text("e.g. Dad, Mom, Priya, Uncle Ravi") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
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
                enabled = destination.isNotBlank() && startDate.length == 10 && endDate.length == 10
            ) { Text("Create Tour") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddParticipantDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tour Participant") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Participant Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSubmit(name) }, enabled = name.isNotBlank()) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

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

    // Map of participantId -> entered paid amount string; key presence means selected as payer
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
            selectedPayers[id] = if (value % 1.0 == 0.0) value.toLong().toString() else "%.2f".format(value)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tour Expense") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = item,
                    onValueChange = { item = it },
                    label = { Text("Item (e.g. Hotel, Dinner, Fuel)") },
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
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Paid By (select 1 or more)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedButton(onClick = { splitEqually() }, enabled = totalAmount > 0 && selectedPayers.isNotEmpty()) {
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
                                singleLine = true,
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }
                }

                Text(
                    text = if (abs(remaining) <= 0.01 && totalAmount > 0) {
                        "Payer total matches (${Formatters.formatMoney(payerSum, currency)})"
                    } else {
                        "Remaining to allocate: ${Formatters.formatMoney(remaining, currency)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (abs(remaining) <= 0.01 && totalAmount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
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
                enabled = item.isNotBlank() && date.length == 10 && validPayers
            ) { Text("Save Expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

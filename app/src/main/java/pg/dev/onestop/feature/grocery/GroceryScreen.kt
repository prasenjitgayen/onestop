package pg.dev.onestop.feature.grocery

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.GroceryRequirementDto
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.MonthSelectorBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryScreen(viewModel: GroceryViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Grocery List", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add grocery item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = GroceryTab.entries.indexOf(state.selectedTab)) {
                GroceryTab.entries.forEach { tab ->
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
                    onDismiss = viewModel::clearFeedback,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            if (state.infoMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(state.infoMessage!!, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = viewModel::clearFeedback) { Text("OK") }
                    }
                }
            }

            if (state.isLoading && state.requirements.isEmpty() && state.masterItems.isEmpty()) {
                LoadingView()
            } else {
                when (state.selectedTab) {
                    GroceryTab.REQUIREMENTS -> RequirementListTab(state, viewModel)
                    GroceryTab.MASTER -> MasterListTab(state, viewModel)
                }
            }
        }
    }

    if (showAddDialog) {
        if (state.selectedTab == GroceryTab.MASTER) {
            AddGroceryItemDialog(
                title = "Add to Master List",
                showNotes = false,
                onDismiss = { showAddDialog = false },
                onSubmit = { name, cat, qty, unit, _ ->
                    showAddDialog = false
                    viewModel.addMasterItem(name, cat, qty, unit)
                }
            )
        } else {
            AddGroceryItemDialog(
                title = "Add Requirement (${Formatters.formatMonthLabel(state.month)})",
                showNotes = true,
                onDismiss = { showAddDialog = false },
                onSubmit = { name, cat, qty, unit, notes ->
                    showAddDialog = false
                    viewModel.addCustomRequirement(name, cat, qty, unit, notes)
                }
            )
        }
    }
}

@Composable
private fun RequirementListTab(
    state: GroceryUiState,
    viewModel: GroceryViewModel
) {
    val pending = state.requirements.filter { it.status == "PENDING" }
    val done = state.requirements.filter { it.status == "DONE" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MonthSelectorBar(
                month = state.month,
                onPrevious = { viewModel.shiftMonth(-1) },
                onNext = { viewModel.shiftMonth(1) }
            )
        }

        if (state.requirements.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Grocery requirement list is empty",
                    subtitle = "Tap + to add an item, or pick items from the Master List tab."
                )
            }
        } else {
            item {
                Text(
                    text = "To Buy (${pending.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (pending.isEmpty()) {
                item {
                    Text(
                        text = "All items bought for this month!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                items(pending, key = { it.id }) { item ->
                    RequirementItemCard(
                        item = item,
                        onToggleDone = { viewModel.toggleDone(item) },
                        onDelete = { viewModel.deleteRequirement(item.id) }
                    )
                }
            }

            if (done.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Done (${done.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                items(done, key = { it.id }) { item ->
                    RequirementItemCard(
                        item = item,
                        onToggleDone = { viewModel.toggleDone(item) },
                        onDelete = { viewModel.deleteRequirement(item.id) }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun RequirementItemCard(
    item: GroceryRequirementDto,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
    val isDone = item.status == "DONE"
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.itemName} (${trimQty(item.quantity)} ${item.unit})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "Added by ${item.addedByName} • ${Formatters.formatTimestamp(item.addedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isDone && !item.doneByName.isNullOrBlank()) {
                    Text(
                        text = "Done by ${item.doneByName} • ${Formatters.formatTimestamp(item.doneAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete requirement")
            }
        }
    }
}

@Composable
private fun MasterListTab(
    state: GroceryUiState,
    viewModel: GroceryViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.masterItems.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Master Grocery List is empty",
                    subtitle = "Save regular family grocery items here for one-tap monthly reordering."
                )
            }
        } else {
            items(state.masterItems, key = { it.id }) { master ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(master.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${master.category} • Default: ${trimQty(master.defaultQuantity)} ${master.defaultUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.addRequirementFromMaster(master) }) {
                            Icon(
                                Icons.Default.AddShoppingCart,
                                contentDescription = "Add to requirement list",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { viewModel.deleteMasterItem(master.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete master item")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun AddGroceryItemDialog(
    title: String,
    showNotes: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (name: String, category: String, qty: Double, unit: String, notes: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var qty by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("kg") }
    var notes by remember { mutableStateOf("") }
    val parsedQty = qty.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name (e.g. Milk, Rice)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Grains, Dairy, Produce...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (kg, L, pcs)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showNotes) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, category, parsedQty ?: 1.0, unit, notes) },
                enabled = name.isNotBlank() && parsedQty != null && parsedQty > 0
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun trimQty(qty: Double): String =
    if (qty % 1.0 == 0.0) qty.toLong().toString() else qty.toString()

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.GroceryRequirementDto
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveConnectedToggleRow
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.ExpressiveWavyProgress
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.MonthSelectorBar
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GroceryScreen(viewModel: GroceryViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        "Monthly Grocery",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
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
                    Spacer(Modifier.width(8.dp))
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = {
                    Text(if (state.selectedTab == GroceryTab.MASTER) "Add Master Item" else "Add Item")
                },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ExpressiveConnectedToggleRow(
                options = GroceryTab.entries.map { it.label },
                selectedIndex = GroceryTab.entries.indexOf(state.selectedTab),
                onSelect = { idx -> viewModel.selectTab(GroceryTab.entries[idx]) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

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
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Text(
                            state.infoMessage!!,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = viewModel::clearFeedback) { Text("OK") }
                    }
                }
            }

            if (state.isLoading && state.requirements.isEmpty() && state.masterItems.isEmpty()) {
                LoadingView(label = "Loading grocery lists…")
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RequirementListTab(
    state: GroceryUiState,
    viewModel: GroceryViewModel
) {
    val pending = state.requirements.filter { it.status == "PENDING" }
    val done = state.requirements.filter { it.status == "DONE" }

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

        if (state.requirements.isNotEmpty()) {
            item {
                val ratio = done.size.toFloat() / state.requirements.size.toFloat()
                val pct = (ratio * 100f).roundToInt()
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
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
                                    icon = Icons.Rounded.ShoppingCart,
                                    polygon = MaterialShapes.SoftBurst,
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                    size = 40.dp,
                                    iconSize = 20.dp
                                )
                                Column {
                                    Text(
                                        text = "${done.size} of ${state.requirements.size} bought",
                                        style = MaterialTheme.typography.titleMediumEmphasized
                                    )
                                    Text(
                                        text = "${pending.size} remaining to buy",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        ExpressiveWavyProgress(
                            progress = ratio,
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f)
                        )
                    }
                }
            }
        }

        if (state.requirements.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Requirement list is empty",
                    subtitle = "Tap Add Item to add groceries, or pick staples from the Master List tab.",
                    icon = Icons.Rounded.ShoppingCart,
                    polygon = MaterialShapes.SoftBurst
                )
            }
        } else {
            item {
                ExpressiveSectionHeader(title = "To Buy", count = pending.size)
            }
            if (pending.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ExpressiveShapeIconBadge(
                                icon = Icons.Rounded.CheckCircle,
                                polygon = MaterialShapes.Clover4Leaf,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                size = 38.dp,
                                iconSize = 20.dp
                            )
                            Text(
                                text = "All grocery items bought for this month!",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(pending, key = { _, item -> item.id }) { index, item ->
                    RequirementItemCard(
                        item = item,
                        shape = expressiveGroupedItemShape(index, pending.size),
                        onToggleDone = { viewModel.toggleDone(item) },
                        onDelete = { viewModel.deleteRequirement(item.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            if (done.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    ExpressiveSectionHeader(title = "Done", count = done.size)
                }
                itemsIndexed(done, key = { _, item -> item.id }) { index, item ->
                    RequirementItemCard(
                        item = item,
                        shape = expressiveGroupedItemShape(index, done.size),
                        onToggleDone = { viewModel.toggleDone(item) },
                        onDelete = { viewModel.deleteRequirement(item.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RequirementItemCard(
    item: GroceryRequirementDto,
    shape: Shape,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDone = item.status == "DONE"
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = if (isDone) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.itemName,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = "${trimQty(item.quantity)} ${item.unit}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Added by ${item.addedByName} • ${Formatters.formatTimestamp(item.addedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isDone && !item.doneByName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "Done by ${item.doneByName} • ${Formatters.formatTimestamp(item.doneAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete requirement")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MasterListTab(
    state: GroceryUiState,
    viewModel: GroceryViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.masterItems.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Master Grocery List is empty",
                    subtitle = "Save regular family grocery items here for one-tap monthly reordering.",
                    icon = Icons.Rounded.ShoppingBasket,
                    polygon = MaterialShapes.Cookie9Sided
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Family Master List", count = state.masterItems.size) }
            itemsIndexed(state.masterItems, key = { _, m -> m.id }) { index, master ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.masterItems.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(master.name, style = MaterialTheme.typography.titleMediumEmphasized)
                            Spacer(Modifier.height(3.dp))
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
                                        text = master.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "Default ${trimQty(master.defaultQuantity)} ${master.defaultUnit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = { viewModel.addRequirementFromMaster(master) },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(Icons.Rounded.AddShoppingCart, contentDescription = "Add to requirement list")
                        }
                        IconButton(onClick = { viewModel.deleteMasterItem(master.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete master item")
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
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.ShoppingCart,
                polygon = MaterialShapes.SoftBurst,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text(title, style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name (e.g. Milk, Rice)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Grains, Dairy, Produce...)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (kg, L, pcs)") },
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showNotes) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        shape = ExpressiveInputShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, category, parsedQty ?: 1.0, unit, notes) },
                enabled = name.isNotBlank() && parsedQty != null && parsedQty > 0,
                shape = CircleShape
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun trimQty(qty: Double): String =
    if (qty % 1.0 == 0.0) qty.toLong().toString() else qty.toString()

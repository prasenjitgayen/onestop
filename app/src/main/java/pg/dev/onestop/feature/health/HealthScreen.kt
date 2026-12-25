package pg.dev.onestop.feature.health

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveConnectedToggleRow
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.StatCard
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HealthScreen(viewModel: HealthViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showAddEntryDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        "Health & Fever",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = { showAddProfileDialog = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Add family member health profile")
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalIconButton(
                        onClick = viewModel::refreshProfiles,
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
            if (state.selectedProfile != null) {
                ExtendedFloatingActionButton(
                    onClick = { showAddEntryDialog = true },
                    icon = {
                        Icon(
                            if (state.selectedTab == HealthTab.FEVER) Icons.Rounded.DeviceThermostat else Icons.Rounded.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(if (state.selectedTab == HealthTab.FEVER) "Log Fever" else "Log Vitals")
                    },
                    containerColor = if (state.selectedTab == HealthTab.FEVER) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (state.selectedTab == HealthTab.FEVER) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.error != null) {
                ErrorBanner(
                    message = state.error!!,
                    onDismiss = viewModel::clearError,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (state.isLoading && state.profiles.isEmpty()) {
                LoadingView(label = "Loading health records…")
                return@Column
            }

            // Expressive family member profile strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(state.profiles, key = { it.id }) { profile ->
                    val selected = state.selectedProfile?.id == profile.id
                    FilledTonalToggleButton(
                        checked = selected,
                        onCheckedChange = { if (it) viewModel.selectProfile(profile.id) },
                        icon = { Icon(Icons.Rounded.Person, contentDescription = null) }
                    ) {
                        val rel = profile.relation?.let { " ($it)" } ?: ""
                        Text("${profile.memberName}$rel")
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = { showAddProfileDialog = true },
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Member")
                    }
                }
            }

            ExpressiveConnectedToggleRow(
                options = HealthTab.entries.map { it.label },
                selectedIndex = HealthTab.entries.indexOf(state.selectedTab),
                onSelect = { idx -> viewModel.selectTab(HealthTab.entries[idx]) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            val profile = state.selectedProfile
            if (profile == null) {
                EmptyStateView(
                    title = "No health profiles yet",
                    subtitle = "Tap + Member to add family members, including kids and seniors.",
                    icon = Icons.Rounded.MedicalServices,
                    polygon = MaterialShapes.Flower,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                when (state.selectedTab) {
                    HealthTab.RECORDS -> HealthRecordsTab(state, viewModel)
                    HealthTab.FEVER -> FeverManagerTab(state, viewModel)
                }
            }
        }
    }

    if (showAddProfileDialog) {
        AddHealthProfileDialog(
            onDismiss = { showAddProfileDialog = false },
            onSubmit = { name, rel, dob, blood, allergies ->
                showAddProfileDialog = false
                viewModel.addProfile(name, rel, dob, blood, allergies)
            }
        )
    }

    if (showAddEntryDialog && state.selectedProfile != null) {
        if (state.selectedTab == HealthTab.RECORDS) {
            AddMeasurementDialog(
                memberName = state.selectedProfile!!.memberName,
                onDismiss = { showAddEntryDialog = false },
                onSubmit = { h, w, notes ->
                    showAddEntryDialog = false
                    viewModel.addMeasurement(h, w, notes)
                }
            )
        } else {
            AddFeverLogDialog(
                memberName = state.selectedProfile!!.memberName,
                onDismiss = { showAddEntryDialog = false },
                onSubmit = { temp, unit, med, dose, symptoms, notes ->
                    showAddEntryDialog = false
                    viewModel.addFeverLog(temp, unit, med, dose, symptoms, notes)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HealthRecordsTab(
    state: HealthUiState,
    viewModel: HealthViewModel
) {
    val profile = state.selectedProfile ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Weight",
                    value = profile.latestWeightKg?.let { "$it kg" } ?: "--",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Height",
                    value = profile.latestHeightCm?.let { "$it cm" } ?: "--",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "BMI",
                    value = profile.latestBmi?.toString() ?: "--",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val meta = listOfNotNull(
            profile.bloodGroup?.let { "Blood $it" },
            profile.dateOfBirth?.let { "DOB $it" },
            profile.allergies?.let { "Allergies: $it" }
        )
        if (meta.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    meta.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (state.measurements.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No height or weight logs",
                    subtitle = "Tap Log Vitals to track ${profile.memberName}'s weight, height, and BMI.",
                    icon = Icons.Rounded.MonitorWeight,
                    polygon = MaterialShapes.Cookie9Sided
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Vital History", count = state.measurements.size) }
            itemsIndexed(state.measurements, key = { _, m -> m.id }) { index, m ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.measurements.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.Favorite,
                            polygon = MaterialShapes.Clover4Leaf,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            size = 42.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val parts = buildList {
                                m.weightKg?.let { add("$it kg") }
                                m.heightCm?.let { add("$it cm") }
                                m.bmi?.let { add("BMI $it") }
                            }
                            Text(
                                text = parts.joinToString("  •  "),
                                style = MaterialTheme.typography.titleMediumEmphasized
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${Formatters.formatTimestamp(m.recordedAt)} • By ${m.recordedByName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!m.notes.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(m.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { viewModel.deleteMeasurement(m.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete measurement")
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
private fun FeverManagerTab(
    state: HealthUiState,
    viewModel: HealthViewModel
) {
    val profile = state.selectedProfile ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.feverLogs.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No fever logs for ${profile.memberName}",
                    subtitle = "Tap Log Fever to record temperature, medicine given, dosage, and timestamp.",
                    icon = Icons.Rounded.DeviceThermostat,
                    polygon = MaterialShapes.Flower
                )
            }
        } else {
            item { ExpressiveSectionHeader(title = "Fever Timeline", count = state.feverLogs.size) }
            itemsIndexed(state.feverLogs, key = { _, log -> log.id }) { index, log ->
                val isHighFever = (log.temperatureUnit == "F" && log.temperature >= 100.4) ||
                    (log.temperatureUnit == "C" && log.temperature >= 38.0)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = expressiveGroupedItemShape(index, state.feverLogs.size),
                    color = if (isHighFever) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.DeviceThermostat,
                            polygon = if (isHighFever) MaterialShapes.SoftBurst else MaterialShapes.Cookie9Sided,
                            containerColor = if (isHighFever) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isHighFever) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimaryContainer,
                            size = 46.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${log.temperature}°${log.temperatureUnit}",
                                    style = MaterialTheme.typography.headlineSmallEmphasized,
                                    color = if (isHighFever) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                                )
                                if (isHighFever) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ) {
                                        Text(
                                            text = "Elevated",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (!log.medicineGiven.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                val dose = log.dosage?.let { " • $it" } ?: ""
                                Surface(
                                    shape = CircleShape,
                                    color = if (isHighFever) {
                                        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = if (isHighFever) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Medication, contentDescription = null)
                                        Text(
                                            text = "${log.medicineGiven}$dose",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            if (!log.symptoms.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Symptoms: ${log.symptoms}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isHighFever) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${Formatters.formatTimestamp(log.recordedAt)} • Logged by ${log.recordedByName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isHighFever) {
                                    MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(onClick = { viewModel.deleteFeverLog(log.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete fever log",
                                tint = if (isHighFever) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun AddHealthProfileDialog(
    onDismiss: () -> Unit,
    onSubmit: (name: String, relation: String?, dob: String?, blood: String?, allergies: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.PersonAdd,
                polygon = MaterialShapes.Flower,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Health Profile", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Member Name") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relation (Son, Daughter, Mother...)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth YYYY-MM-DD (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = blood,
                    onValueChange = { blood = it },
                    label = { Text("Blood Group (e.g. O+, B+)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies (optional)") },
                    shape = ExpressiveInputShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, relation, dob, blood, allergies) },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) { Text("Add Profile") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddMeasurementDialog(
    memberName: String,
    onDismiss: () -> Unit,
    onSubmit: (heightCm: Double?, weightKg: Double?, notes: String?) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val w = weight.toDoubleOrNull()?.takeIf { it > 0 }
    val h = height.toDoubleOrNull()?.takeIf { it > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.MonitorWeight,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Log Vitals — $memberName", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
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
                onClick = { onSubmit(h, w, notes) },
                enabled = h != null || w != null,
                shape = CircleShape
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddFeverLogDialog(
    memberName: String,
    onDismiss: () -> Unit,
    onSubmit: (temp: Double, unit: String, med: String?, dose: String?, symptoms: String?, notes: String?) -> Unit
) {
    var temp by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("F") }
    var medicine by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val parsedTemp = temp.toDoubleOrNull()
    val validTemp = parsedTemp != null && if (unit == "F") parsedTemp in 90.0..112.0 else parsedTemp in 32.0..45.0

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.DeviceThermostat,
                polygon = MaterialShapes.SoftBurst,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Fever Log — $memberName", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val units = listOf("F" to "°F", "C" to "°C")
                ExpressiveConnectedToggleRow(
                    options = listOf("Fahrenheit (°F)", "Celsius (°C)"),
                    selectedIndex = if (unit == "F") 0 else 1,
                    onSelect = { idx -> unit = units[idx].first }
                )
                OutlinedTextField(
                    value = temp,
                    onValueChange = { temp = it },
                    label = { Text("Temperature (°$unit)") },
                    placeholder = { Text(if (unit == "F") "e.g. 101.2" else "e.g. 38.4") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medicine,
                    onValueChange = { medicine = it },
                    label = { Text("Medicine Given (e.g. Paracetamol)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g. 500mg / 5ml)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = symptoms,
                    onValueChange = { symptoms = it },
                    label = { Text("Symptoms (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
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
                onClick = { onSubmit(parsedTemp ?: 0.0, unit, medicine, dosage, symptoms, notes) },
                enabled = validTemp,
                shape = CircleShape
            ) { Text("Log Fever") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

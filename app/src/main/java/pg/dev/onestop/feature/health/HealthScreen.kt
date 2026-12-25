package pg.dev.onestop.feature.health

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(viewModel: HealthViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showAddEntryDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Health & Fever", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showAddProfileDialog = true }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add family member health profile")
                    }
                    IconButton(onClick = viewModel::refreshProfiles) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.selectedProfile != null) {
                FloatingActionButton(onClick = { showAddEntryDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add health or fever entry")
                }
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
                LoadingView()
                return@Column
            }

            // Family member profile strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.profiles, key = { it.id }) { profile ->
                    FilterChip(
                        selected = state.selectedProfile?.id == profile.id,
                        onClick = { viewModel.selectProfile(profile.id) },
                        label = {
                            val rel = profile.relation?.let { " ($it)" } ?: ""
                            Text("${profile.memberName}$rel")
                        }
                    )
                }
                item {
                    AssistChip(
                        onClick = { showAddProfileDialog = true },
                        label = { Text("+ Member") }
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = HealthTab.entries.indexOf(state.selectedTab)) {
                HealthTab.entries.forEach { tab ->
                    Tab(
                        selected = state.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = { Text(tab.label) }
                    )
                }
            }

            val profile = state.selectedProfile
            if (profile == null) {
                EmptyStateView(
                    title = "No health profiles yet",
                    subtitle = "Tap + Member to add family members (including kids and seniors)."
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
            profile.bloodGroup?.let { "Blood: $it" },
            profile.dateOfBirth?.let { "DOB: $it" },
            profile.allergies?.let { "Allergies: $it" }
        )
        if (meta.isNotEmpty()) {
            item {
                Text(
                    text = meta.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.measurements.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No height/weight entries",
                    subtitle = "Tap + to log ${profile.memberName}'s weight and height."
                )
            }
        } else {
            items(state.measurements, key = { it.id }) { m ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val parts = buildList {
                                m.weightKg?.let { add("Weight: $it kg") }
                                m.heightCm?.let { add("Height: $it cm") }
                                m.bmi?.let { add("BMI: $it") }
                            }
                            Text(
                                text = parts.joinToString("  •  "),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${Formatters.formatTimestamp(m.recordedAt)} • By ${m.recordedByName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!m.notes.isNullOrBlank()) {
                                Text(m.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { viewModel.deleteMeasurement(m.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete measurement")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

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
                    subtitle = "Tap + to record temperature, medicine given, dosage, and timestamp."
                )
            }
        } else {
            items(state.feverLogs, key = { it.id }) { log ->
                val isHighFever = (log.temperatureUnit == "F" && log.temperature >= 100.4) ||
                    (log.temperatureUnit == "C" && log.temperature >= 38.0)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isHighFever) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.temperature}°${log.temperatureUnit}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isHighFever) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                            )
                            if (!log.medicineGiven.isNullOrBlank()) {
                                val dose = log.dosage?.let { " ($it)" } ?: ""
                                Text(
                                    text = "Medicine: ${log.medicineGiven}$dose",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (!log.symptoms.isNullOrBlank()) {
                                Text(
                                    text = "Symptoms: ${log.symptoms}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = "${Formatters.formatTimestamp(log.recordedAt)} • Logged by ${log.recordedByName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.deleteFeverLog(log.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete fever log")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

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
        title = { Text("Add Family Health Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Member Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relation (Son, Daughter, Mother...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth YYYY-MM-DD (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = blood,
                    onValueChange = { blood = it },
                    label = { Text("Blood Group (e.g. O+, B+)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, relation, dob, blood, allergies) },
                enabled = name.isNotBlank()
            ) { Text("Add Profile") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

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
        title = { Text("Log Vitals — $memberName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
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
                onClick = { onSubmit(h, w, notes) },
                enabled = h != null || w != null
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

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
        title = { Text("Fever Log — $memberName") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("F" to "Fahrenheit (°F)", "C" to "Celsius (°C)").forEachIndexed { idx, pair ->
                        SegmentedButton(
                            selected = unit == pair.first,
                            onClick = { unit = pair.first },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                        ) { Text(pair.second) }
                    }
                }
                OutlinedTextField(
                    value = temp,
                    onValueChange = { temp = it },
                    label = { Text("Temperature (°$unit)") },
                    placeholder = { Text(if (unit == "F") "e.g. 101.2" else "e.g. 38.4") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medicine,
                    onValueChange = { medicine = it },
                    label = { Text("Medicine Given (e.g. Paracetamol)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g. 500mg / 5ml)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = symptoms,
                    onValueChange = { symptoms = it },
                    label = { Text("Symptoms (optional)") },
                    singleLine = true,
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
                onClick = { onSubmit(parsedTemp ?: 0.0, unit, medicine, dosage, symptoms, notes) },
                enabled = validTemp
            ) { Text("Log Fever") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

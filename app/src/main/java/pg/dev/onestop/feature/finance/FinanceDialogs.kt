package pg.dev.onestop.feature.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.CreateExpenseRequest
import pg.dev.onestop.core.network.CreateInsuranceRequest
import pg.dev.onestop.core.network.CreateInvestmentRequest
import pg.dev.onestop.core.network.CreateLoanRequest
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.Formatters

val INVESTMENT_TYPES = listOf(
    "FD" to "FD",
    "MUTUAL_FUND" to "Mutual Fund",
    "STOCKS" to "Stocks",
    "PPF" to "PPF",
    "GOLD" to "Gold",
    "NPS" to "NPS",
    "REAL_ESTATE" to "Real Estate",
    "BONDS" to "Bonds",
    "OTHER" to "Other"
)

private val PREMIUM_FREQUENCIES = listOf("YEARLY", "HALF_YEARLY", "QUARTERLY", "MONTHLY", "ONE_TIME")
private val SIP_FREQUENCIES = listOf("MONTHLY", "WEEKLY", "QUARTERLY", "YEARLY")

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddBudgetDialog(
    month: String,
    onDismiss: () -> Unit,
    onSubmit: (category: String, amount: Double, notes: String?) -> Unit
) {
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val parsed = amount.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.AccountBalanceWallet,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = {
            Text(
                "Set Budget (${Formatters.formatMonthLabel(month)})",
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Groceries, Utilities)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Planned Amount") },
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
                onClick = { onSubmit(category, parsed ?: 0.0, notes) },
                enabled = category.isNotBlank() && parsed != null && parsed >= 0,
                shape = CircleShape
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSubmit: (CreateExpenseRequest) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Groceries") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var paymentMode by remember { mutableStateOf("UPI") }
    var notes by remember { mutableStateOf("") }
    val parsedAmount = amount.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                polygon = MaterialShapes.SoftBurst,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Expense", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Description") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paymentMode,
                    onValueChange = { paymentMode = it },
                    label = { Text("Payment Mode (UPI, Card, Cash)") },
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
                onClick = {
                    onSubmit(
                        CreateExpenseRequest(
                            category = category.trim(),
                            title = title.trim(),
                            amount = parsedAmount ?: 0.0,
                            expenseDate = date.trim(),
                            paymentMode = paymentMode.trim().ifBlank { null },
                            notes = notes.trim().ifBlank { null }
                        )
                    )
                },
                enabled = title.isNotBlank() && category.isNotBlank() && parsedAmount != null && parsedAmount >= 0 && date.length == 10,
                shape = CircleShape
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddLoanDialog(
    onDismiss: () -> Unit,
    onSubmit: (CreateLoanRequest) -> Unit
) {
    var lender by remember { mutableStateOf("") }
    var loanType by remember { mutableStateOf("Home Loan") }
    var emi by remember { mutableStateOf("") }
    var currentDue by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("") }
    var principal by remember { mutableStateOf("") }
    var emiDay by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val parsedEmi = emi.toDoubleOrNull()
    val parsedDue = currentDue.toDoubleOrNull()
    val parsedRate = interestRate.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.AccountBalance,
                polygon = MaterialShapes.Clover4Leaf,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Loan Information", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = lender,
                    onValueChange = { lender = it },
                    label = { Text("Lender (e.g. HDFC Bank)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = loanType,
                    onValueChange = { loanType = it },
                    label = { Text("Loan Type (Home, Car, Personal)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emi,
                    onValueChange = { emi = it },
                    label = { Text("Monthly EMI") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currentDue,
                    onValueChange = { currentDue = it },
                    label = { Text("Current Due Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = interestRate,
                    onValueChange = { interestRate = it },
                    label = { Text("Interest Rate (% p.a.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = principal,
                    onValueChange = { principal = it },
                    label = { Text("Original Principal (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emiDay,
                    onValueChange = { emiDay = it },
                    label = { Text("EMI Due Day (1-31, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                onClick = {
                    onSubmit(
                        CreateLoanRequest(
                            lender = lender.trim(),
                            loanType = loanType.trim().ifBlank { null },
                            principalAmount = principal.toDoubleOrNull(),
                            emiAmount = parsedEmi ?: 0.0,
                            currentDue = parsedDue ?: 0.0,
                            interestRate = parsedRate ?: 0.0,
                            emiDueDay = emiDay.toIntOrNull()?.takeIf { it in 1..31 },
                            notes = notes.trim().ifBlank { null }
                        )
                    )
                },
                enabled = lender.isNotBlank() && parsedEmi != null && parsedDue != null && parsedRate != null,
                shape = CircleShape
            ) { Text("Save Loan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddInsuranceDialog(
    onDismiss: () -> Unit,
    onSubmit: (CreateInsuranceRequest) -> Unit
) {
    var provider by remember { mutableStateOf("") }
    var policyName by remember { mutableStateOf("") }
    var policyNumber by remember { mutableStateOf("") }
    var policyType by remember { mutableStateOf("Health") }
    var insuredMember by remember { mutableStateOf("") }
    var renewalDate by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var premium by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("YEARLY") }
    var coverage by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val parsedPremium = premium.toDoubleOrNull()
    val parsedCoverage = coverage.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.HealthAndSafety,
                polygon = MaterialShapes.Flower,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Insurance Policy", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Provider (e.g. LIC, HDFC Ergo)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = policyName,
                    onValueChange = { policyName = it },
                    label = { Text("Policy Name") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = renewalDate,
                    onValueChange = { renewalDate = it },
                    label = { Text("Renewal Date (YYYY-MM-DD)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = premium,
                    onValueChange = { premium = it },
                    label = { Text("Premium Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Premium Frequency", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PREMIUM_FREQUENCIES.forEach { freq ->
                        FilterChip(
                            selected = frequency == freq,
                            onClick = { frequency = freq },
                            shape = CircleShape,
                            label = { Text(freq.replace("_", " ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = coverage,
                    onValueChange = { coverage = it },
                    label = { Text("Coverage Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = policyNumber,
                    onValueChange = { policyNumber = it },
                    label = { Text("Policy Number (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = policyType,
                    onValueChange = { policyType = it },
                    label = { Text("Type (Health, Term, Vehicle)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = insuredMember,
                    onValueChange = { insuredMember = it },
                    label = { Text("Insured Member(s) (optional)") },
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
                onClick = {
                    onSubmit(
                        CreateInsuranceRequest(
                            provider = provider.trim(),
                            policyName = policyName.trim(),
                            policyNumber = policyNumber.trim().ifBlank { null },
                            policyType = policyType.trim().ifBlank { null },
                            insuredMemberName = insuredMember.trim().ifBlank { null },
                            renewalDate = renewalDate.trim(),
                            premiumAmount = parsedPremium ?: 0.0,
                            premiumFrequency = frequency,
                            coverageAmount = parsedCoverage ?: 0.0,
                            notes = notes.trim().ifBlank { null }
                        )
                    )
                },
                enabled = provider.isNotBlank() && policyName.isNotBlank() &&
                    renewalDate.length == 10 && parsedPremium != null && parsedCoverage != null,
                shape = CircleShape
            ) { Text("Save Policy") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddInvestmentDialog(
    onDismiss: () -> Unit,
    onSubmit: (CreateInvestmentRequest) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("MUTUAL_FUND") }
    var institution by remember { mutableStateOf("") }
    var folio by remember { mutableStateOf("") }
    var investedAmount by remember { mutableStateOf("") }
    var currentValue by remember { mutableStateOf("") }
    var returnRate by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var maturityDate by remember { mutableStateOf("") }
    var isSip by remember { mutableStateOf(false) }
    var sipAmount by remember { mutableStateOf("") }
    var sipFrequency by remember { mutableStateOf("MONTHLY") }
    var ownerName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val parsedInvested = investedAmount.toDoubleOrNull()
    val parsedSip = sipAmount.toDoubleOrNull()
    val sipValid = !isSip || (parsedSip != null && parsedSip >= 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                polygon = MaterialShapes.Sunny,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Add Investment", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Investment Name") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Investment Type", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    INVESTMENT_TYPES.forEach { (code, label) ->
                        FilterChip(
                            selected = type == code,
                            onClick = { type = code },
                            shape = CircleShape,
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = investedAmount,
                    onValueChange = { investedAmount = it },
                    label = { Text("Invested Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currentValue,
                    onValueChange = { currentValue = it },
                    label = { Text("Current Value (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = returnRate,
                    onValueChange = { returnRate = it },
                    label = { Text("Expected Return Rate % (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = institution,
                    onValueChange = { institution = it },
                    label = { Text("Institution / Platform (e.g. SBI, Groww)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = folio,
                    onValueChange = { folio = it },
                    label = { Text("Account / Folio No. (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date YYYY-MM-DD (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maturityDate,
                    onValueChange = { maturityDate = it },
                    label = { Text("Maturity / Renewal YYYY-MM-DD (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recurring SIP / Contribution", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isSip, onCheckedChange = { isSip = it })
                }
                if (isSip) {
                    OutlinedTextField(
                        value = sipAmount,
                        onValueChange = { sipAmount = it },
                        label = { Text("SIP / Recurring Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SIP_FREQUENCIES.forEach { freq ->
                            FilterChip(
                                selected = sipFrequency == freq,
                                onClick = { sipFrequency = freq },
                                shape = CircleShape,
                                label = { Text(freq) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Owner / Family Member (optional)") },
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
                onClick = {
                    onSubmit(
                        CreateInvestmentRequest(
                            name = name.trim(),
                            investmentType = type,
                            institution = institution.trim().ifBlank { null },
                            accountOrFolioNo = folio.trim().ifBlank { null },
                            investedAmount = parsedInvested ?: 0.0,
                            currentValue = currentValue.toDoubleOrNull(),
                            expectedReturnRate = returnRate.toDoubleOrNull(),
                            startDate = startDate.trim().takeIf { it.length == 10 },
                            maturityDate = maturityDate.trim().takeIf { it.length == 10 },
                            isSip = isSip,
                            sipAmount = if (isSip) parsedSip else null,
                            sipFrequency = if (isSip) sipFrequency else null,
                            ownerName = ownerName.trim().ifBlank { null },
                            notes = notes.trim().ifBlank { null }
                        )
                    )
                },
                enabled = name.isNotBlank() && parsedInvested != null && parsedInvested >= 0 && sipValid,
                shape = CircleShape
            ) { Text("Save Investment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

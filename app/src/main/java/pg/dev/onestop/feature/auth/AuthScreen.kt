package pg.dev.onestop.feature.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveConnectedToggleRow
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val state by viewModel.uiState.collectAsState()

    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var familyName by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var currencyCode by rememberSaveable { mutableStateOf("INR") }

    Scaffold(containerColor = MaterialTheme.colorScheme.surface) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.Home,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 86.dp,
                iconSize = 40.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "OneStop",
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Private Family Hub for Finance, Grocery, Health & Tours",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(26.dp))

            val modes = listOf(
                AuthMode.LOGIN to "Sign In",
                AuthMode.CREATE_FAMILY to "New Family",
                AuthMode.JOIN_FAMILY to "Join Invite"
            )
            val selectedIndex = modes.indexOfFirst { it.first == state.mode }.coerceAtLeast(0)
            ExpressiveConnectedToggleRow(
                options = modes.map { it.second },
                selectedIndex = selectedIndex,
                onSelect = { idx -> viewModel.setMode(modes[idx].first) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (state.error != null) {
                ErrorBanner(
                    message = state.error!!,
                    onDismiss = viewModel::clearError
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = when (state.mode) {
                            AuthMode.LOGIN -> "Welcome back"
                            AuthMode.CREATE_FAMILY -> "Start your family space"
                            AuthMode.JOIN_FAMILY -> "Accept family invite"
                        },
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    when (state.mode) {
                        AuthMode.CREATE_FAMILY -> {
                            OutlinedTextField(
                                value = familyName,
                                onValueChange = { familyName = it },
                                label = { Text("Family Name (e.g. Sharma Family)") },
                                leadingIcon = { Icon(Icons.Rounded.Home, null) },
                                shape = ExpressiveInputShape,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Your Full Name") },
                                leadingIcon = { Icon(Icons.Rounded.Person, null) },
                                shape = ExpressiveInputShape,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AuthMode.JOIN_FAMILY -> {
                            OutlinedTextField(
                                value = inviteCode,
                                onValueChange = { inviteCode = it.uppercase() },
                                label = { Text("6-Character Invite Code") },
                                leadingIcon = { Icon(Icons.Rounded.VpnKey, null) },
                                shape = ExpressiveInputShape,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Your Full Name") },
                                leadingIcon = { Icon(Icons.Rounded.Person, null) },
                                shape = ExpressiveInputShape,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AuthMode.LOGIN -> Unit
                    }

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("+919876543210 or 10 digits") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password or MPIN") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = ExpressiveInputShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.mode == AuthMode.CREATE_FAMILY) {
                        OutlinedTextField(
                            value = currencyCode,
                            onValueChange = { currencyCode = it.uppercase().take(5) },
                            label = { Text("Currency Code (INR, USD, EUR...)") },
                            leadingIcon = { Icon(Icons.Rounded.CurrencyExchange, null) },
                            shape = ExpressiveInputShape,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            when (state.mode) {
                                AuthMode.LOGIN -> viewModel.login(mobile, password)
                                AuthMode.CREATE_FAMILY -> viewModel.registerFamily(
                                    familyName, fullName, mobile, password, currencyCode
                                )
                                AuthMode.JOIN_FAMILY -> viewModel.registerInvited(
                                    mobile, inviteCode, fullName, password
                                )
                            }
                        },
                        enabled = !state.isLoading,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        if (state.isLoading) {
                            LoadingIndicator(
                                modifier = Modifier.size(28.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = when (state.mode) {
                                    AuthMode.LOGIN -> "Sign In"
                                    AuthMode.CREATE_FAMILY -> "Create Family Account"
                                    AuthMode.JOIN_FAMILY -> "Join Family"
                                },
                                style = MaterialTheme.typography.titleMediumEmphasized
                            )
                        }
                    }
                }
            }
        }
    }
}

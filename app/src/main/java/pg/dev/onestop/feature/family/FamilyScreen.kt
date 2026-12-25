package pg.dev.onestop.feature.family

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import pg.dev.onestop.core.network.FamilyInviteDto
import pg.dev.onestop.core.network.FamilyMemberDto
import pg.dev.onestop.core.ui.components.ConfirmDialog
import pg.dev.onestop.core.ui.components.EmptyStateView
import pg.dev.onestop.core.ui.components.ErrorBanner
import pg.dev.onestop.core.ui.components.ExpressiveInputShape
import pg.dev.onestop.core.ui.components.ExpressiveSectionHeader
import pg.dev.onestop.core.ui.components.ExpressiveShapeBadge
import pg.dev.onestop.core.ui.components.ExpressiveShapeIconBadge
import pg.dev.onestop.core.ui.components.Formatters
import pg.dev.onestop.core.ui.components.LoadingView
import pg.dev.onestop.core.ui.components.expressiveGroupedItemShape

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FamilyScreen(
    viewModel: FamilyViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showInviteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var memberToRemove by remember { mutableStateOf<FamilyMemberDto?>(null) }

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
                    Text(
                        text = state.family?.name ?: "Family & Security",
                        style = MaterialTheme.typography.headlineMediumEmphasized
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = { showPasswordDialog = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = "Change Password")
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalIconButton(
                        onClick = { viewModel.logout(false) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out")
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )
        },
        floatingActionButton = {
            if (viewModel.isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = { showInviteDialog = true },
                    icon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null) },
                    text = { Text("Invite Member") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { innerPadding ->
        if (state.isLoading && state.members.isEmpty()) {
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
                item {
                    ErrorBanner(message = state.error!!, onDismiss = viewModel::dismissFeedback)
                }
            }

            if (state.message != null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Text(
                                text = state.message!!,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::dismissFeedback) { Text("OK") }
                        }
                    }
                }
            }

            item {
                ExpressiveSectionHeader(
                    title = "Family Members",
                    count = state.members.count { it.isActive }
                )
            }

            itemsIndexed(state.members, key = { _, m -> m.id }) { index, member ->
                val shape = expressiveGroupedItemShape(index, state.members.size)
                val initial = member.fullName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExpressiveShapeBadge(
                            polygon = if (member.role == "ADMIN") MaterialShapes.Cookie9Sided else MaterialShapes.Clover4Leaf,
                            containerColor = if (member.role == "ADMIN") {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = if (member.role == "ADMIN") {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            size = 46.dp
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMediumEmphasized
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.titleMediumEmphasized
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        !member.isActive -> MaterialTheme.colorScheme.errorContainer
                                        member.role == "ADMIN" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = when {
                                        !member.isActive -> MaterialTheme.colorScheme.onErrorContainer
                                        member.role == "ADMIN" -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            !member.isActive -> "Removed"
                                            member.role == "ADMIN" -> "Creator"
                                            else -> "Member"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = member.mobileNumber,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (viewModel.isAdmin && member.isActive && member.id != viewModel.currentUserId) {
                            FilledTonalIconButton(
                                onClick = { memberToRemove = member },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove member")
                            }
                        }
                    }
                }
            }

            if (viewModel.isAdmin) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    ExpressiveSectionHeader(
                        title = "Mobile Number Invites",
                        count = state.invites.size
                    )
                }

                if (state.invites.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No invites sent yet",
                            subtitle = "Tap Invite Member to generate a 6-character code for a family member's mobile number.",
                            icon = Icons.Rounded.PersonAdd,
                            polygon = MaterialShapes.Clover4Leaf
                        )
                    }
                } else {
                    itemsIndexed(state.invites, key = { _, inv -> inv.id }) { index, invite ->
                        InviteCard(
                            invite = invite,
                            shape = expressiveGroupedItemShape(index, state.invites.size),
                            familyName = state.family?.name ?: "OneStop Family",
                            onShare = {
                                val text = "You're invited to join ${state.family?.name ?: "our family"} on OneStop!\n" +
                                    "Mobile: ${invite.mobileNumber}\nInvite Code: ${invite.inviteCode}"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, text)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Family Invite"))
                            },
                            onRevoke = { viewModel.revokeInvite(invite.id) }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { viewModel.logout(allDevices = true) },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out From All Devices", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(84.dp))
            }
        }
    }

    if (showInviteDialog) {
        InviteMemberDialog(
            onDismiss = { showInviteDialog = false },
            onSubmit = { mobile, name ->
                showInviteDialog = false
                viewModel.inviteMember(mobile, name)
            }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onSubmit = { cur, next ->
                showPasswordDialog = false
                viewModel.changePassword(cur, next)
            }
        )
    }

    memberToRemove?.let { member ->
        ConfirmDialog(
            title = "Remove ${member.fullName}?",
            message = "They will immediately lose access to family records on all devices.",
            confirmLabel = "Remove",
            onConfirm = {
                viewModel.removeMember(member.id)
                memberToRemove = null
            },
            onDismiss = { memberToRemove = null }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InviteCard(
    invite: FamilyInviteDto,
    shape: Shape,
    familyName: String,
    onShare: () -> Unit,
    onRevoke: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invite.inviteeName?.ifBlank { null } ?: invite.mobileNumber,
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                    Text(
                        text = invite.mobileNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (invite.status == "PENDING") {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (invite.status == "PENDING") {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ) {
                    Text(
                        text = invite.status,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = "Code: ${invite.inviteCode}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                if (invite.status == "PENDING") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilledTonalButton(onClick = onShare) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share invite for $familyName")
                            Spacer(Modifier.width(6.dp))
                            Text("Share")
                        }
                        TextButton(onClick = onRevoke) {
                            Text("Revoke", color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    Text(
                        text = Formatters.formatTimestamp(invite.acceptedAt ?: invite.expiresAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InviteMemberDialog(
    onDismiss: () -> Unit,
    onSubmit: (mobile: String, name: String) -> Unit
) {
    var mobile by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.PersonAdd,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Invite Family Member", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Only invited mobile numbers can register and edit your family's records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number") },
                    placeholder = { Text("+919876543210 or 10 digits") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Member Name (optional)") },
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(mobile, name) },
                enabled = mobile.trim().length >= 8
            ) { Text("Generate Invite") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (current: String, next: String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.Key,
                polygon = MaterialShapes.Clover4Leaf,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 48.dp,
                iconSize = 24.dp
            )
        },
        title = { Text("Change Password / MPIN", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it },
                    label = { Text("New Password (min 4 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = ExpressiveInputShape,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(current, next) },
                enabled = current.length >= 4 && next.length >= 4
            ) { Text("Update") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

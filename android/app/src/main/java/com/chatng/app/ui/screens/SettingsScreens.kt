package com.chatng.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatng.app.data.model.NotificationSettings
import com.chatng.app.data.model.PrivacySettings
import com.chatng.app.data.model.UserProfile
import com.chatng.app.data.model.UserSummary
import com.chatng.app.ui.components.ChatNgLogo
import com.chatng.app.ui.components.PrimaryPillButton
import com.chatng.app.ui.theme.ChatNgBlue
import com.chatng.app.ui.theme.ChatNgRed
import com.chatng.app.ui.theme.ChatNgTheme

// Screen 15: Settings
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    user: UserProfile?,
    isDarkMode: Boolean,
    serverUrl: String,
    serverCheckResult: String?,
    blockedUsers: List<UserSummary>,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAbout: () -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onTestServerConnection: (String) -> Unit,
    onClearServerCheck: () -> Unit,
    onLoadBlockedUsers: () -> Unit,
    onUnblockUser: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var showPhoneDialog by remember { mutableStateOf(false) }
    var showBlockedDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf(user?.phone.orEmpty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionHeader("Account")
            SettingsCard {
                SettingsNavRow(Icons.Outlined.Person, "Update Profile") { showPhoneDialog = true }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(Icons.Outlined.LightMode, "Light Mode", !isDarkMode) {
                    onToggleDarkMode(!it)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(Icons.Outlined.DarkMode, "Dark Mode", isDarkMode) {
                    onToggleDarkMode(it)
                }
            }

            SettingsSectionHeader("Privacy & Security")
            SettingsCard {
                SettingsNavRow(Icons.Outlined.Lock, "Account Privacy", onClick = onOpenPrivacySettings)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsNavRow(Icons.Outlined.Block, "Blocked Users") {
                    onLoadBlockedUsers()
                    showBlockedDialog = true
                }
            }

            SettingsSectionHeader("App Settings")
            SettingsCard {
                SettingsNavRow(Icons.Outlined.Phone, "Change Phone Number") { showPhoneDialog = true }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsNavRow(Icons.Outlined.Notifications, "Notifications", onClick = onOpenNotifications)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsNavRow(Icons.Outlined.Dns, "Server URL ($serverUrl)") {
                    onClearServerCheck()
                    showServerDialog = true
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsNavRow(Icons.Outlined.Info, "About ChatNG", onClick = onOpenAbout)
            }

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Log Out", color = ChatNgRed, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showPhoneDialog && user != null) {
        AlertDialog(
            onDismissRequest = { showPhoneDialog = false },
            title = { Text("Update Phone Number") },
            text = {
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    placeholder = { Text("+234 ...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(user.name, user.username, user.bio, phoneInput)
                    showPhoneDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showPhoneDialog = false }) { Text("Cancel") } }
        )
    }

    if (showServerDialog) {
        ServerUrlDialog(
            currentUrl = serverUrl,
            checkResult = serverCheckResult,
            onTest = onTestServerConnection,
            onSave = {
                onUpdateServerUrl(it)
                showServerDialog = false
            },
            onDismiss = { showServerDialog = false }
        )
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            title = { Text("Blocked Users") },
            text = {
                if (blockedUsers.isEmpty()) {
                    Text("No blocked users.")
                } else {
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(blockedUsers, key = { it._id }) { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(b.name, fontWeight = FontWeight.Medium)
                                TextButton(onClick = { onUnblockUser(b._id) }) { Text("Unblock") }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBlockedDialog = false }) { Text("Done") } }
        )
    }
}

// Screen 16: Privacy Settings
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    settings: PrivacySettings,
    onBack: () -> Unit,
    onUpdate: (PrivacySettings) -> Unit
) {
    val cycleVisibility = { current: String ->
        when (current) {
            "everyone" -> "friends"
            "friends" -> "nobody"
            else -> "everyone"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Privacy Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SettingsCard {
                PrivacyValueRow("Who can see my profile?", settings.profileVisibility.replaceFirstChar { it.uppercase() }) {
                    onUpdate(settings.copy(profileVisibility = cycleVisibility(settings.profileVisibility)))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                PrivacyValueRow("Last Seen", settings.lastSeen.replaceFirstChar { it.uppercase() }) {
                    onUpdate(settings.copy(lastSeen = cycleVisibility(settings.lastSeen)))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Online Status", settings.showOnlineStatus) {
                    onUpdate(settings.copy(showOnlineStatus = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Read Receipts", settings.readReceipts) {
                    onUpdate(settings.copy(readReceipts = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                PrivacyValueRow("Who can contact me?", settings.whoCanContact.replaceFirstChar { it.uppercase() }) {
                    val next = if (settings.whoCanContact == "everyone") "friends" else "everyone"
                    onUpdate(settings.copy(whoCanContact = next))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                PrivacyValueRow("Who can add me?", settings.whoCanAddMe.replaceFirstChar { it.uppercase() }) {
                    onUpdate(settings.copy(whoCanAddMe = cycleVisibility(settings.whoCanAddMe)))
                }
            }
        }
    }
}

// Screen 17: Notifications
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    settings: NotificationSettings,
    onBack: () -> Unit,
    onUpdate: (NotificationSettings) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Notifications", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SettingsCard {
                SettingsToggleRow(null, "Message Notifications", settings.messageNotifications) {
                    onUpdate(settings.copy(messageNotifications = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Friend Requests", settings.friendRequests) {
                    onUpdate(settings.copy(friendRequests = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Group Notifications", settings.groupNotifications) {
                    onUpdate(settings.copy(groupNotifications = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Story Notifications", settings.storyNotifications) {
                    onUpdate(settings.copy(storyNotifications = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                PrivacyValueRow("Notification Sound", settings.sound) {
                    val next = when (settings.sound) {
                        "Default" -> "Chime"
                        "Chime" -> "Silent"
                        else -> "Default"
                    }
                    onUpdate(settings.copy(sound = next))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                SettingsToggleRow(null, "Vibrate", settings.vibrate) {
                    onUpdate(settings.copy(vibrate = it))
                }
            }
        }
    }
}

// Screen 18: About ChatNG
@Composable
fun AboutChatNgScreen(onClose: () -> Unit) {
    var legalDialog by remember { mutableStateOf<String?>(null) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.weight(0.7f))

            ChatNgLogo(size = 96.dp)
            Spacer(modifier = Modifier.height(18.dp))
            Text("ChatNG", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Connect. Chat. Share.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text("Version 1.0.0", fontSize = 14.sp, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(28.dp))

            TextButton(onClick = { legalDialog = "Terms of Service" }) {
                Text("Terms of Service", color = ChatNgBlue, fontSize = 15.sp)
            }
            TextButton(onClick = { legalDialog = "Privacy Policy" }) {
                Text("Privacy Policy", color = ChatNgBlue, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryPillButton(
                text = "OK",
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (legalDialog != null) {
        AlertDialog(
            onDismissRequest = { legalDialog = null },
            title = { Text(legalDialog!!) },
            text = { Text("ChatNG respects your privacy and keeps your conversations secure.") },
            confirmButton = { TextButton(onClick = { legalDialog = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsNavRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ChatNgBlue)
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PrivacyValueRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector?,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = ChatNgBlue)
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ChatNgBlue
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AboutPreview() {
    ChatNgTheme { AboutChatNgScreen {} }
}

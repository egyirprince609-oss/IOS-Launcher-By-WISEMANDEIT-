package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppThemeMode
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.SettingToggleRow
import com.example.ui.navigation.Routes

@Composable
fun SettingsScreen(
    viewModel: ExperienceViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val perms by viewModel.permissions.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Settings",
            subtitle = "General, privacy, storage, billing & support"
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeading("General Appearance") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Text("Theme Mode", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Smooth Animations", "Enable motion transitions across engines", prefs.animationsEnabled, viewModel::setAnimationsEnabled, Icons.Rounded.Palette)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Active Edition: ${PresetCatalog.findEdition(prefs.activeEditionId).name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item { SectionHeading("Engine Settings") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    SettingsNavRow("Notification Settings", "Listener: ${if (perms.notificationListenerGranted) "Granted" else "Not granted"}", Icons.Rounded.NotificationsActive) { onNavigate(Routes.NOTIFICATION_POPUP) }
                    SettingsNavRow("Per-App Privacy Rules", "Customize previews & banners per app", Icons.Rounded.Security) { onNavigate(Routes.PER_APP_NOTIFICATIONS) }
                    SettingsNavRow("Navigation & Home Indicator", "Gesture pill size, contrast & system link", Icons.Rounded.TouchApp) { onNavigate(Routes.HOME_INDICATOR) }
                    SettingsNavRow("Storage & Backup Schedule", "SAF folder backups & WorkManager schedule", Icons.Rounded.Storage) { onNavigate(Routes.CLOUD_BACKUP) }
                    SettingsNavRow("Premium & Membership", "Current tier: ${prefs.entitlementTier.label}", Icons.Rounded.WorkspacePremium) { onNavigate(Routes.PREMIUM) }
                }
            }

            item { SectionHeading("Privacy & Security") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    SettingsNavRow("Permissions Dashboard", "${perms.coreGrantedCount}/${perms.coreTotalCount} core granted", Icons.Rounded.Security) { onNavigate(Routes.PERMISSIONS) }
                    SettingsNavRow("Privacy Policy", "On-device processing disclosures", Icons.Rounded.Description) { onNavigate(Routes.PRIVACY_POLICY) }
                    SettingsNavRow("Delete All Local App Data", "Clears Room history & DataStore settings", Icons.Rounded.DeleteForever) { showDeleteConfirm = true }
                }
            }

            item { SectionHeading("Help & About") }
            item {
                GlassCard(cornerRadius = 22.dp) {
                    SettingsNavRow("Help & Support Center", "Guides for permissions, themes & storage", Icons.Rounded.HelpCenter) { onNavigate(Routes.HELP_CENTER) }
                    SettingsNavRow("Terms & Conditions", "Usage terms & trademark disclaimer", Icons.Rounded.Description) { onNavigate(Routes.TERMS) }
                    Spacer(Modifier.height(8.dp))
                    Text("iOS Experience Engine • Version 1.0.0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Independent Android customization engine — not affiliated with Apple Inc.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Local App Data?") },
            text = { Text("This clears all stored notification history, per-app rules, launcher folders, backup logs, transaction request logs, and resets preferences to defaults.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllLocalData()
                        showDeleteConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_delete_local_data")
                ) {
                    Text("Delete Everything", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
    }
}

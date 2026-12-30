package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SettingToggleRow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val perms by viewModel.permissions.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var previewPreset by remember(prefs.centerPresetId) {
        mutableStateOf(PresetCatalog.findNotificationCenter(prefs.centerPresetId))
    }
    val expandedGroups = remember { mutableStateMapOf<String, Boolean>() }
    val timeFormat = remember { SimpleDateFormat("h:mm a • MMM d", Locale.getDefault()) }

    val activeStyle = previewPreset
    val isPreviewUnlocked = viewModel.isUnlocked(activeStyle.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(activeStyle.surfaceAltColor.copy(alpha = prefs.centerTransparency))
    ) {
        ScreenTopHeader(
            title = "Notification Center",
            subtitle = "${notifications.size} stored alerts • ${activeStyle.name}",
            onBack = onBack,
            trailing = {
                if (notifications.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAllNotifications() },
                        modifier = Modifier.testTag("nc_clear_all")
                    ) {
                        Icon(
                            Icons.Rounded.ClearAll,
                            contentDescription = "Clear all notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Inbox") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("15 Styles") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Customize") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(prefs.centerSpacingDp.dp)
                ) {
                    item {
                        DisclosureNoticeCard(
                            "Android apps cannot replace the system notification shade. Open this custom center anytime via the app, launcher shortcuts, or by adding our Quick Settings Tile."
                        )
                    }

                    if (!perms.notificationListenerGranted) {
                        item {
                            GlassCard(cornerRadius = 22.dp) {
                                Text("Notification Access Required", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Grant Notification Access so real alerts from your device populate this inbox on-device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        runCatching { context.startActivity(viewModel.permissionManager.notificationListenerSettingsIntent()) }
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Grant Notification Access")
                                }
                            }
                        }
                    }

                    if (notifications.isEmpty()) {
                        item {
                            GlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text("No Active Notifications", style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Incoming alerts captured on-device will appear grouped here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (prefs.centerGroupByApp) {
                        val grouped = notifications.groupBy { it.packageName }
                        grouped.forEach { (pkg, groupItems) ->
                            val first = groupItems.first()
                            val expanded = expandedGroups[pkg] ?: (groupItems.size <= 2)
                            item(key = "group_$pkg") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(activeStyle.cornerDp.dp))
                                        .border(1.dp, activeStyle.borderColor, RoundedCornerShape(activeStyle.cornerDp.dp)),
                                    shape = RoundedCornerShape(activeStyle.cornerDp.dp),
                                    color = activeStyle.surfaceColor.copy(alpha = prefs.centerTransparency)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { expandedGroups[pkg] = !expanded },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${first.appName} (${groupItems.size})",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = activeStyle.textColor
                                                )
                                                Text(
                                                    text = timeFormat.format(Date(first.postTime)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = activeStyle.textColor.copy(alpha = 0.65f)
                                                )
                                            }
                                            Icon(
                                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                contentDescription = "Expand group",
                                                tint = activeStyle.textColor
                                            )
                                            IconButton(onClick = { viewModel.dismissNotificationGroup(pkg) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss group", tint = activeStyle.textColor, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        AnimatedVisibility(visible = expanded) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                                groupItems.forEach { n ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(activeStyle.surfaceAltColor.copy(alpha = 0.6f))
                                                            .clickable { viewModel.launchApp(n.packageName) }
                                                            .padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(n.title, style = MaterialTheme.typography.labelLarge, color = activeStyle.textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            if (n.text.isNotBlank() && prefs.popupShowPreviews) {
                                                                Text(n.text, style = MaterialTheme.typography.bodySmall, color = activeStyle.textColor.copy(alpha = 0.8f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                            }
                                                        }
                                                        IconButton(onClick = { viewModel.dismissNotification(n.key) }) {
                                                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss alert", tint = activeStyle.textColor.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(notifications, key = { it.key }) { n ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(activeStyle.cornerDp.dp))
                                    .clickable { viewModel.launchApp(n.packageName) }
                                    .border(1.dp, activeStyle.borderColor, RoundedCornerShape(activeStyle.cornerDp.dp)),
                                shape = RoundedCornerShape(activeStyle.cornerDp.dp),
                                color = activeStyle.surfaceColor.copy(alpha = prefs.centerTransparency)
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${n.appName} • ${timeFormat.format(Date(n.postTime))}", style = MaterialTheme.typography.labelSmall, color = activeStyle.accentColor)
                                        Text(n.title, style = MaterialTheme.typography.titleMedium, color = activeStyle.textColor)
                                        if (n.text.isNotBlank() && prefs.popupShowPreviews) {
                                            Text(n.text, style = MaterialTheme.typography.bodySmall, color = activeStyle.textColor.copy(alpha = 0.82f), maxLines = 2)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.dismissNotification(n.key) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss alert", tint = activeStyle.textColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Preview: ${previewPreset.name}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    if (isPreviewUnlocked) {
                                        viewModel.setCenterPreset(previewPreset)
                                        viewModel.showMessage("${previewPreset.name} applied.")
                                    } else onOpenStore()
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (!isPreviewUnlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unlock")
                                } else {
                                    Text("Save")
                                }
                            }
                        }
                    }
                    items(PresetCatalog.notificationCenterStyles.chunked(2).size) { idx ->
                        val pair = PresetCatalog.notificationCenterStyles.chunked(2)[idx]
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { preset ->
                                PresetGridCard(
                                    preset = preset,
                                    selected = previewPreset.id == preset.id,
                                    isUnlocked = viewModel.isUnlocked(preset.tier),
                                    onPreview = { previewPreset = preset },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            SettingToggleRow("Group by Application", "Collapse multiple alerts from the same app", prefs.centerGroupByApp, viewModel::setCenterGroupByApp)
                            Spacer(Modifier.height(10.dp))
                            Text("Background Opacity: ${(prefs.centerTransparency * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.centerTransparency, onValueChange = viewModel::setCenterTransparency, valueRange = 0.35f..1.0f)

                            Text("Blur Intensity: ${(prefs.centerBlurIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.centerBlurIntensity, onValueChange = viewModel::setCenterBlur, valueRange = 0f..1f)

                            Text("Card Spacing: ${prefs.centerSpacingDp} dp", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.centerSpacingDp.toFloat(), onValueChange = { viewModel.setCenterSpacing(it.toInt()) }, valueRange = 4f..22f)

                            Text("History Retention: ${prefs.historyRetentionDays} days", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.historyRetentionDays.toFloat(), onValueChange = { viewModel.setHistoryRetentionDays(it.toInt()) }, valueRange = 1f..30f)

                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.clearAllNotifications() },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Clear Stored Notification List")
                            }
                        }
                    }
                }
            }
        }
    }
}

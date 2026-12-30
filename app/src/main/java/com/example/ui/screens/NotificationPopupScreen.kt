package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BannerPosition
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import com.example.ui.components.SettingToggleRow
import com.example.ui.components.StatusPill
import com.example.ui.components.TierBadge

@Composable
fun NotificationPopupScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenPerApp: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val perms by viewModel.permissions.collectAsStateWithLifecycle()

    var previewPreset by remember(prefs.popupPresetId) {
        mutableStateOf(PresetCatalog.findNotificationPopup(prefs.popupPresetId))
    }

    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshPermissions()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val isPreviewUnlocked = viewModel.isUnlocked(previewPreset.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Notification Pop-up",
            subtitle = "15 distinct presets • 5 free, 10 premium",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Permission summary
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live Engine Status", style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            label = if (perms.notificationListenerGranted && perms.overlayGranted) "ACTIVE" else "SETUP NEEDED",
                            granted = perms.notificationListenerGranted && perms.overlayGranted
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Notification Access", style = MaterialTheme.typography.bodySmall)
                        StatusPill(if (perms.notificationListenerGranted) "GRANTED" else "NOT GRANTED", perms.notificationListenerGranted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Display Over Other Apps", style = MaterialTheme.typography.bodySmall)
                        StatusPill(if (perms.overlayGranted) "GRANTED" else "NOT GRANTED", perms.overlayGranted)
                    }
                    if (!perms.notificationListenerGranted || !perms.overlayGranted) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!perms.notificationListenerGranted) {
                                OutlinedButton(onClick = {
                                    runCatching { context.startActivity(viewModel.permissionManager.notificationListenerSettingsIntent()) }
                                }) { Text("Grant Listener") }
                            }
                            if (!perms.overlayGranted) {
                                OutlinedButton(onClick = {
                                    runCatching { context.startActivity(viewModel.permissionManager.overlaySettingsIntent()) }
                                }) { Text("Grant Overlay") }
                            }
                        }
                    }
                }
            }

            // Interactive Live Banner Preview
            item {
                SectionHeading("Interactive Style Preview")
                Spacer(Modifier.height(6.dp))
                val shape = RoundedCornerShape(previewPreset.cornerDp.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .border(1.4.dp, previewPreset.borderColor, shape),
                    shape = shape,
                    color = previewPreset.surfaceColor,
                    tonalElevation = previewPreset.shadowDp.dp
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(previewPreset.surfaceColor, previewPreset.surfaceAltColor)
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewPreset.accentColor.copy(alpha = 0.25f))
                                .border(1.dp, previewPreset.accentColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = previewPreset.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = previewPreset.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = previewPreset.textColor
                                )
                                Text(
                                    text = "PREVIEW • NOW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = previewPreset.textColor.copy(alpha = 0.65f)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (prefs.popupShowPreviews) {
                                    "${previewPreset.layoutVariant} layout • ${previewPreset.subtitle}"
                                } else {
                                    "Message preview hidden for privacy."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = previewPreset.textColor.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (isPreviewUnlocked) {
                                viewModel.setPopupPreset(previewPreset)
                                viewModel.showMessage("${previewPreset.name} saved as active banner style.")
                            } else {
                                onOpenStore()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("popup_apply_preset"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (!isPreviewUnlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unlock in Store")
                        } else {
                            Text(if (prefs.popupPresetId == previewPreset.id) "Active Style" else "Apply Style")
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.previewFloatingOverlay(previewPreset) },
                        modifier = Modifier.height(48.dp).testTag("popup_test_overlay"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Overlay Test")
                    }
                }
                if (!isPreviewUnlocked && previewPreset.premiumReason.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TierBadge(previewPreset.tier)
                        Text(previewPreset.premiumReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Customization Controls
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Text("Banner Customization", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Enable Pop-up Banners", "Show styled floating banners for incoming alerts", prefs.popupEnabled, viewModel::setPopupEnabled)
                    SettingToggleRow("Show Message Previews", "Hide sensitive body text when turned off", prefs.popupShowPreviews, viewModel::setPopupShowPreviews)
                    SettingToggleRow("Group Repeat Alerts", "Keep alerts organized per originating app", prefs.popupGroupEnabled, viewModel::setPopupGroupEnabled)
                    SettingToggleRow("Haptic Feedback", "Subtle pulse when a floating banner appears", prefs.popupHapticsEnabled, viewModel::setPopupHapticsEnabled)
                    SettingToggleRow("Banner Sound Preference", "Respect Android channel sound settings", prefs.popupSoundEnabled, viewModel::setPopupSoundEnabled)

                    Spacer(Modifier.height(8.dp))
                    Text("Banner Position", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BannerPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = prefs.popupPosition == pos,
                                onClick = { viewModel.setPopupPosition(pos) },
                                label = { Text(pos.label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Auto-dismiss Duration: ${prefs.popupDurationSec}s", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = prefs.popupDurationSec.toFloat(),
                        onValueChange = { viewModel.setPopupDurationSec(it.toInt()) },
                        valueRange = 2f..10f,
                        steps = 7
                    )

                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onOpenPerApp,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_per_app_rules"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Per-App Display & Privacy Rules")
                    }
                }
            }

            item {
                DisclosureNoticeCard(
                    "Real incoming notifications come exclusively from Android's NotificationListenerService when granted. The preview card above demonstrates styling only — original system notifications are never silently suppressed."
                )
            }

            // 15 Appearance Presets (5 Free + 10 Premium)
            item { SectionHeading("15 Appearance Formats (5 Free • 10 Premium)") }
            items(PresetCatalog.notificationPopupStyles.chunked(2).size) { rowIdx ->
                val pair = PresetCatalog.notificationPopupStyles.chunked(2)[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
}

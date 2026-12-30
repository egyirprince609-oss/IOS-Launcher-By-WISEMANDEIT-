package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldOk
import kotlinx.coroutines.delay

private data class PermissionStepInfo(
    val title: String,
    val badge: String,
    val icon: ImageVector,
    val purpose: String,
    val unavailableIfDenied: String,
    val privacyNote: String,
    val buttonLabel: String,
    val isOptional: Boolean
)

@Composable
fun PermissionWizardScreen(
    viewModel: ExperienceViewModel,
    isFromSettings: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()

    val steps = remember {
        listOf(
            PermissionStepInfo(
                title = "Notification Access",
                badge = "Stage 1 of 5",
                icon = Icons.Rounded.NotificationsActive,
                purpose = "Allows iOS Experience Engine to receive incoming notification events from other Android apps so you can style them in our pop-up banners and Notification Center.",
                unavailableIfDenied = "Real-time notification banners and live Notification Center history will remain inactive.",
                privacyNote = "All notifications are processed strictly on-device. Original system notifications are never silently suppressed.",
                buttonLabel = "Grant Notification Access",
                isOptional = false
            ),
            PermissionStepInfo(
                title = "Display Over Other Apps",
                badge = "Stage 2 of 5",
                icon = Icons.Rounded.PictureInPictureAlt,
                purpose = "Enables supported floating notification banner overlays above active apps using Android's SYSTEM_ALERT_WINDOW setting.",
                unavailableIfDenied = "Floating pop-up banners over other apps will be paused (in-app previews still work).",
                privacyNote = "Overlays appear briefly only when notifications arrive and dismiss on tap or timeout.",
                buttonLabel = "Grant Overlay Access",
                isOptional = false
            ),
            PermissionStepInfo(
                title = "Usage Access",
                badge = "Stage 3 of 5",
                icon = Icons.Rounded.Layers,
                purpose = "Allows UsageStatsManager to list recently used launchable apps for the iOS-inspired App Switcher.",
                unavailableIfDenied = "The App Switcher cannot display real recently used apps from Android.",
                privacyNote = "Usage history can be sensitive. Data is read on-device only and never uploaded or used to force-stop apps.",
                buttonLabel = "Grant Usage Access",
                isOptional = false
            ),
            PermissionStepInfo(
                title = "Notification Posting",
                badge = "Stage 4 of 5",
                icon = Icons.Rounded.Notifications,
                purpose = "Requests POST_NOTIFICATIONS on Android 13+ so the app can post optional quick-entry alerts and backup status notifications.",
                unavailableIfDenied = "Status notifications and quick-entry alerts will be hidden.",
                privacyNote = "You can toggle individual notification channels anytime in Android settings.",
                buttonLabel = "Allow Notifications",
                isOptional = false
            ),
            PermissionStepInfo(
                title = "Optional Accessibility Note",
                badge = "Stage 5 of 5",
                icon = Icons.Rounded.AccessibilityNew,
                purpose = "iOS Experience Engine intentionally avoids requesting AccessibilityService permissions unless strictly required. No undisclosed background accessibility actions are used.",
                unavailableIfDenied = "Everything supported by standard Android APIs continues to work safely without Accessibility access.",
                privacyNote = "You remain fully in control — proceed directly to the dashboard whenever ready.",
                buttonLabel = "Continue to Dashboard",
                isOptional = true
            )
        )
    }

    var currentStep by remember { mutableIntStateOf(0) }

    val postNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshPermissions()
    }

    // Recheck real Android permissions whenever the user returns from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isCurrentGranted = when (currentStep) {
        0 -> permissions.notificationListenerGranted
        1 -> permissions.overlayGranted
        2 -> permissions.usageAccessGranted
        3 -> permissions.postNotificationsGranted
        else -> true
    }

    // Automatically advance when the user grants a real permission and returns
    LaunchedEffect(currentStep, permissions) {
        val grantedNow = when (currentStep) {
            0 -> permissions.notificationListenerGranted
            1 -> permissions.overlayGranted
            2 -> permissions.usageAccessGranted
            3 -> permissions.postNotificationsGranted
            else -> false
        }
        if (grantedNow && currentStep < 4 && !isFromSettings) {
            delay(650L)
            currentStep++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        ScreenTopHeader(
            title = "Permission Setup",
            subtitle = "${permissions.coreGrantedCount}/${permissions.coreTotalCount} core permissions verified",
            onBack = if (isFromSettings) onBack else null
        )

        LinearProgressIndicator(
            progress = { (currentStep + 1) / steps.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compact overview row for all 4 real permissions
            GlassCard(cornerRadius = 20.dp) {
                Text("Live Authorization Status", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                PermissionMiniRow("Notification Access", permissions.notificationListenerGranted) { currentStep = 0 }
                PermissionMiniRow("Display Over Apps", permissions.overlayGranted) { currentStep = 1 }
                PermissionMiniRow("Usage Access", permissions.usageAccessGranted) { currentStep = 2 }
                PermissionMiniRow("Post Notifications", permissions.postNotificationsGranted) { currentStep = 3 }
            }

            val step = steps[currentStep]
            AnimatedContent(targetState = currentStep, label = "perm_step") { index ->
                val info = steps[index]
                val granted = when (index) {
                    0 -> permissions.notificationListenerGranted
                    1 -> permissions.overlayGranted
                    2 -> permissions.usageAccessGranted
                    3 -> permissions.postNotificationsGranted
                    else -> true
                }
                GlassCard(cornerRadius = 26.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = info.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (index < 4) {
                            StatusPill(
                                label = if (granted) "GRANTED" else "NOT GRANTED",
                                granted = granted
                            )
                        } else {
                            StatusPill(label = "POLICY COMPLIANT", granted = true)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (granted) EmeraldOk.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (granted && index < 4) Icons.Rounded.CheckCircle else info.icon,
                                contentDescription = null,
                                tint = if (granted && index < 4) EmeraldOk else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(info.title, style = MaterialTheme.typography.headlineMedium)
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(info.purpose, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(Modifier.height(12.dp))
                    DisclosureNoticeCard(text = info.privacyNote)

                    if (!granted && index < 4) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "If skipped: ${info.unavailableIfDenied}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    if (index == 4) {
                        Button(
                            onClick = {
                                viewModel.completePermissionWizard()
                                onComplete()
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("perm_finish_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Finish & Open Dashboard")
                        }
                    } else {
                        Button(
                            onClick = {
                                when (index) {
                                    0 -> runCatching { context.startActivity(viewModel.permissionManager.notificationListenerSettingsIntent()) }
                                    1 -> runCatching { context.startActivity(viewModel.permissionManager.overlaySettingsIntent()) }
                                    2 -> runCatching { context.startActivity(viewModel.permissionManager.usageAccessSettingsIntent()) }
                                    3 -> {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.refreshPermissions()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("perm_grant_$index"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(if (granted) "Re-open Settings" else info.buttonLabel)
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.refreshPermissions() },
                                modifier = Modifier.testTag("perm_recheck_$index")
                            ) {
                                Text("Try Again / Recheck")
                            }
                            TextButton(
                                onClick = {
                                    if (currentStep < steps.lastIndex) currentStep++
                                    else {
                                        viewModel.completePermissionWizard()
                                        onComplete()
                                    }
                                },
                                modifier = Modifier.testTag("perm_skip_$index")
                            ) {
                                Text(if (granted) "Next" else "Skip for Now")
                            }
                        }
                    }
                }
            }

            if (currentStep > 0) {
                TextButton(
                    onClick = { currentStep-- },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Previous Step")
                }
            }
        }
    }
}

@Composable
private fun PermissionMiniRow(
    label: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onClick) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        StatusPill(label = if (granted) "GRANTED" else "OFF", granted = granted)
    }
}

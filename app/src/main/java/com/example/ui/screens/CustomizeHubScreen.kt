package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.navigation.Routes

@Composable
fun CustomizeHubScreen(
    viewModel: ExperienceViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Customize Studio",
            subtitle = "15 visual presets per engine • 5 free, 10 premium"
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CustomizeRow(
                    title = "Experience Editions",
                    subtitle = "Active: ${PresetCatalog.findEdition(prefs.activeEditionId).name}",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = Color(0xFFD6B98C),
                    testTag = "hub_editions",
                    onClick = { onNavigate(Routes.EDITIONS) }
                )
            }
            item {
                CustomizeRow(
                    title = "Notification Pop-up Engine",
                    subtitle = "Style: ${PresetCatalog.findNotificationPopup(prefs.popupPresetId).name}",
                    icon = Icons.Rounded.NotificationsActive,
                    accent = Color(0xFF38BDF8),
                    testTag = "hub_popup",
                    onClick = { onNavigate(Routes.NOTIFICATION_POPUP) }
                )
            }
            item {
                CustomizeRow(
                    title = "Custom Notification Center",
                    subtitle = "Style: ${PresetCatalog.findNotificationCenter(prefs.centerPresetId).name}",
                    icon = Icons.Rounded.Notifications,
                    accent = Color(0xFF818CF8),
                    testTag = "hub_center",
                    onClick = { onNavigate(Routes.NOTIFICATION_CENTER) }
                )
            }
            item {
                CustomizeRow(
                    title = "Home Indicator",
                    subtitle = "Style: ${PresetCatalog.findHomeIndicator(prefs.indicatorPresetId).name}",
                    icon = Icons.Rounded.TouchApp,
                    accent = Color(0xFF34D399),
                    testTag = "hub_indicator",
                    onClick = { onNavigate(Routes.HOME_INDICATOR) }
                )
            }
            item {
                CustomizeRow(
                    title = "App Switcher",
                    subtitle = "Style: ${PresetCatalog.findAppSwitcher(prefs.switcherPresetId).name}",
                    icon = Icons.Rounded.Layers,
                    accent = Color(0xFF22D3EE),
                    testTag = "hub_switcher",
                    onClick = { onNavigate(Routes.APP_SWITCHER) }
                )
            }
            item {
                CustomizeRow(
                    title = "Home Screen & Launcher",
                    subtitle = "Theme: ${PresetCatalog.findHomeTheme(prefs.homeThemeId).name}",
                    icon = Icons.Rounded.Home,
                    accent = Color(0xFFFBBF24),
                    testTag = "hub_homescreen",
                    onClick = { onNavigate(Routes.HOME_SCREEN_CUSTOMIZER) }
                )
            }
        }
    }
}

@Composable
private fun CustomizeRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(
        cornerRadius = 22.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(10.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

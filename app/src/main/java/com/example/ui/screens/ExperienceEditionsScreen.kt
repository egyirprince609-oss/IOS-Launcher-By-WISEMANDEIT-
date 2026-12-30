package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.TierBadge

@Composable
fun ExperienceEditionsScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenStore: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Experience Editions",
            subtitle = "15 complete design profiles • 5 free, 10 premium",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DisclosureNoticeCard(
                    "Each Edition is an independent Android customization profile combining real presets for Pop-ups, Notification Center, Home Indicator, App Switcher, Launcher & Storage. They do not install proprietary hardware or firmware."
                )
            }

            items(PresetCatalog.experienceEditions, key = { it.id }) { edition ->
                val active = prefs.activeEditionId == edition.id
                val unlocked = viewModel.isUnlocked(edition.tier)
                val accent = Color(edition.accentHex)
                val shape = RoundedCornerShape(24.dp)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edition_${edition.id}"),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = if (active) BorderStroke(2.dp, accent) else BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(102.dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        ) {
                            AsyncImage(
                                model = edition.wallpaperRes,
                                contentDescription = edition.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(edition.secondaryHex).copy(alpha = 0.88f), accent.copy(alpha = 0.35f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        edition.eraLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    TierBadge(edition.tier)
                                }
                                Text(edition.name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(edition.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Bundles: ${PresetCatalog.findNotificationPopup(edition.notificationPresetId).name} • ${PresetCatalog.findAppSwitcher(edition.switcherPresetId).name} • ${PresetCatalog.findHomeIndicator(edition.indicatorPresetId).name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                if (unlocked) {
                                    Button(
                                        onClick = { viewModel.applyEdition(edition) },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        if (active) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Active Profile")
                                        } else {
                                            Text("Apply Full Profile")
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onOpenStore,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Unlock (${edition.tier.label})")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit
) {
    var showFeaturesSheet by remember { mutableStateOf(false) }
    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_splash_hero_1798601313929) else null
    val previewIcon = if (LocalInspectionMode.current) painterResource(R.drawable.app_icon_mark_1798601313705) else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_splash_hero_1798601313929,
            contentDescription = "Welcome ambient artwork",
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x99070D1B),
                            Color(0xCC070D1B),
                            Color(0xF5070D1B)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.app_icon_mark_1798601313705,
                        contentDescription = "App logo",
                        placeholder = previewIcon,
                        error = previewIcon,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                    )
                    Column {
                        Text(
                            text = "INDEPENDENT ANDROID ENGINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "iOS Experience Engine",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(36.dp))

                Text(
                    text = "Welcome to\niOS Experience Engine.",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Experience a beautifully redesigned Android interface inspired by modern iOS design. Personalize notifications, navigation, application history, appearance and storage management.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(24.dp))

                GlassCard(
                    tintColor = Color(0x99132238),
                    borderColor = Color(0x38FFFFFF)
                ) {
                    FeatureBullet(Icons.Rounded.NotificationsActive, "Floating notification banners & custom Notification Center")
                    Spacer(Modifier.height(12.dp))
                    FeatureBullet(Icons.Rounded.Layers, "Recent-apps switcher via real UsageStatsManager access")
                    Spacer(Modifier.height(12.dp))
                    FeatureBullet(Icons.Rounded.Palette, "15 styles per engine (5 free, 10 premium) & 15 editions")
                    Spacer(Modifier.height(12.dp))
                    FeatureBullet(Icons.Rounded.CloudDone, "Real SAF storage analyzer & optional scheduled backups")
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Independent Android customization app — not affiliated with, endorsed by, or representing Apple Inc.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.56f)
                )
            }

            Column(modifier = Modifier.padding(top = 24.dp)) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("welcome_get_started"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Get Started", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showFeaturesSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("welcome_view_features"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("View Features", color = Color.White)
                }

                Spacer(Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(
                        onClick = onOpenPrivacy,
                        modifier = Modifier.testTag("welcome_privacy")
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White.copy(alpha = 0.78f))
                        Spacer(Modifier.size(6.dp))
                        Text("Privacy Information", color = Color.White.copy(alpha = 0.8f))
                    }
                    TextButton(
                        onClick = onOpenTerms,
                        modifier = Modifier.testTag("welcome_terms")
                    ) {
                        Text("Terms & Conditions", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    if (showFeaturesSheet) {
        ModalBottomSheet(onDismissRequest = { showFeaturesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Included Experience Engines", style = MaterialTheme.typography.headlineMedium)
                FeatureBullet(Icons.Rounded.NotificationsActive, "Notification Pop-up Engine — 15 glass & blur presets with real NotificationListenerService support.")
                FeatureBullet(Icons.Rounded.AutoAwesome, "Custom Notification Center — accessible via app, shortcut, and Quick Settings Tile.")
                FeatureBullet(Icons.Rounded.TouchApp, "Home Indicator — in-app interactive pill with haptic gestures, width/height & opacity controls.")
                FeatureBullet(Icons.Rounded.Layers, "App Switcher — UsageStatsManager recent-apps view with 5 layout architectures & 15 styles.")
                FeatureBullet(Icons.Rounded.Palette, "Optional Launcher — selectable via Android's official default Home role.")
                FeatureBullet(Icons.Rounded.CloudDone, "Smart Storage Manager — real StatFs capacity, SAF folder analysis, SHA-256 duplicates, safe delete.")
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        showFeaturesSheet = false
                        onGetStarted()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Continue to Permission Setup")
                }
            }
        }
    }
}

@Composable
private fun FeatureBullet(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp).padding(top = 1.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

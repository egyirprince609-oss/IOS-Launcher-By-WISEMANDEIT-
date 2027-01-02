package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.SocialPlatform
import com.example.ui.AfriPostViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.navigation.Routes
import com.example.ui.theme.AfriCyan
import com.example.ui.theme.AfriEmerald
import com.example.ui.theme.AfriGold

@Composable
fun HomeDashboardScreen(
    viewModel: AfriPostViewModel,
    onNavigate: (String) -> Unit
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val leads by viewModel.leads.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()

    val totalViews = metrics.sumOf { it.views }
    val totalLikes = metrics.sumOf { it.likes }
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_studio_hero_1798859009152) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // Editorial Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_studio_hero_1798859009152,
                    contentDescription = "AfriPost Studio hero banner",
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x440A1020), Color(0xAA0A1020), Color(0xEE0A1020))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = "${accounts.size} LINKED",
                            granted = accounts.isNotEmpty()
                        )
                        Text(
                            text = "AFRIPOST STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = AfriGold
                        )
                    }
                    Column {
                        Text(
                            text = "Create Once.\nShare Everywhere.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Design, edit videos, post to FB • TikTok • WhatsApp • X, track views & find African clients.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Quick KPI Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, onClick = { onNavigate(Routes.ANALYTICS) }) {
                    Text("Tracked Views", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text("$totalViews", style = MaterialTheme.typography.headlineMedium, color = AfriGold)
                    Text("$totalLikes likes • ${posts.size} posts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, onClick = { onNavigate(Routes.AFRICA_LEADS) }) {
                    Text("Africa Leads", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text("${leads.size}", style = MaterialTheme.typography.headlineMedium, color = AfriEmerald)
                    Text("${projects.size} studio drafts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Primary CTA
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onNavigate(Routes.POST) },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("home_new_post"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("New Multi-Post")
                }
                Button(
                    onClick = { onNavigate(Routes.STUDIO) },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("home_open_studio"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Studio")
                }
            }
        }

        // Module Tiles
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeading("Creative & Growth Suite")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeTile("Creator Studio", "Photo lab, design & video", Icons.Rounded.AutoAwesome, AfriGold, Modifier.weight(1f)) { onNavigate(Routes.STUDIO) }
                    HomeTile("Post & Connect", "FB, TikTok, WA, X & more", Icons.Rounded.Send, AfriCyan, Modifier.weight(1f)) { onNavigate(Routes.POST) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeTile("Video Analytics", "Views, likes & retweets", Icons.Rounded.BarChart, Color(0xFF818CF8), Modifier.weight(1f)) { onNavigate(Routes.ANALYTICS) }
                    HomeTile("Africa Leads", "Video & website search", Icons.Rounded.Public, AfriEmerald, Modifier.weight(1f)) { onNavigate(Routes.AFRICA_LEADS) }
                }
                HomeTile("Settings, Desktop Mode & MoMo Billing", "Responsive layouts & merchant verification", Icons.Rounded.Settings, Color(0xFFFB7185), Modifier.fillMaxWidth()) { onNavigate(Routes.SETTINGS) }
            }
        }

        // Installed Social Platforms Strip
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SectionHeading("Detected Social Apps", trailing = "Manage", onTrailingClick = { onNavigate(Routes.POST) })
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(SocialPlatform.FACEBOOK, SocialPlatform.TIKTOK, SocialPlatform.WHATSAPP, SocialPlatform.TWITTER_X).forEach { platform ->
                        val installed = viewModel.socialBridge.isInstalled(platform)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.socialBridge.openPlatformWebOrApp(platform) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(0.9.dp, if (installed) platform.accentColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(platform.shortName, style = MaterialTheme.typography.titleMedium, color = platform.accentColor)
                                Text(
                                    if (installed) "Ready" else "Web",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier.clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

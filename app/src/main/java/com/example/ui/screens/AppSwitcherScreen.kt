package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PresetCatalog
import com.example.data.model.StylePreset
import com.example.data.model.SwitcherLayout
import com.example.system.RecentAppUsageItem
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppSwitcherScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val perms by viewModel.permissions.collectAsStateWithLifecycle()
    val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var previewPreset by remember(prefs.switcherPresetId) {
        mutableStateOf(PresetCatalog.findAppSwitcher(prefs.switcherPresetId))
    }

    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
                viewModel.refreshRecentApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val filtered = remember(recentApps, searchQuery) {
        if (searchQuery.isBlank()) recentApps else recentApps.filter {
            it.appName.contains(searchQuery, ignoreCase = true)
        }
    }
    val layout = runCatching { SwitcherLayout.valueOf(previewPreset.layoutVariant) }
        .getOrDefault(SwitcherLayout.HORIZONTAL_CARDS)
    val isUnlocked = viewModel.isUnlocked(previewPreset.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "App Switcher",
            subtitle = "${layout.label} • ${previewPreset.name}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { viewModel.refreshRecentApps() },
                    modifier = Modifier.testTag("switcher_refresh")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh recent apps")
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Recent Apps") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("15 Styles") })
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DisclosureNoticeCard(
                    "Powered by real UsageStatsManager records. Android restricts private task snapshots and third-party apps cannot replace system Recents or force-stop background apps."
                )

                if (!perms.usageAccessGranted) {
                    GlassCard(cornerRadius = 22.dp) {
                        Text("Usage Access Required", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Grant Usage Access so real recently used launchable apps appear here with timestamps.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                runCatching { context.startActivity(viewModel.permissionManager.usageAccessSettingsIntent()) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("switcher_grant_usage")
                        ) {
                            Text("Grant Usage Access")
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search recent apps") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("switcher_search")
                    )

                    if (filtered.isEmpty()) {
                        GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(10.dp))
                                Text("No Recent Apps Found", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Use a few apps and tap Refresh to inspect real usage history.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        when (layout) {
                            SwitcherLayout.HORIZONTAL_CARDS, SwitcherLayout.EXPANDED_FOCUS -> {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(vertical = 12.dp)
                                ) {
                                    items(filtered, key = { it.packageName }) { item ->
                                        RecentAppCard(
                                            item = item,
                                            preset = previewPreset,
                                            modifier = Modifier
                                                .width(if (layout == SwitcherLayout.EXPANDED_FOCUS) 260.dp else 210.dp)
                                                .height(if (layout == SwitcherLayout.EXPANDED_FOCUS) 360.dp else 290.dp),
                                            onOpen = { viewModel.launchApp(item.packageName) }
                                        )
                                    }
                                }
                            }
                            SwitcherLayout.LAYERED_DECK -> {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy((-38).dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                                ) {
                                    itemsIndexed(filtered, key = { _, it -> it.packageName }) { idx, item ->
                                        RecentAppCard(
                                            item = item,
                                            preset = previewPreset,
                                            modifier = Modifier
                                                .width(225.dp)
                                                .height(320.dp)
                                                .offset(y = ((idx % 3) * 10).dp),
                                            onOpen = { viewModel.launchApp(item.packageName) }
                                        )
                                    }
                                }
                            }
                            SwitcherLayout.COMPACT_GRID -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 100.dp)
                                ) {
                                    items(filtered.chunked(2).size) { rowIdx ->
                                        val pair = filtered.chunked(2)[rowIdx]
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            pair.forEach { item ->
                                                RecentAppCard(
                                                    item = item,
                                                    preset = previewPreset,
                                                    modifier = Modifier.weight(1f).height(148.dp),
                                                    onOpen = { viewModel.launchApp(item.packageName) }
                                                )
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            SwitcherLayout.VERTICAL_STACK -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 100.dp)
                                ) {
                                    items(filtered, key = { it.packageName }) { item ->
                                        RecentAppCard(
                                            item = item,
                                            preset = previewPreset,
                                            modifier = Modifier.fillMaxWidth().height(110.dp),
                                            onOpen = { viewModel.launchApp(item.packageName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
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
                                if (isUnlocked) {
                                    viewModel.setSwitcherPreset(previewPreset)
                                    viewModel.showMessage("${previewPreset.name} applied.")
                                } else onOpenStore()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (!isUnlocked) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Unlock")
                            } else Text("Save")
                        }
                    }
                }
                items(PresetCatalog.appSwitcherStyles.chunked(2).size) { idx ->
                    val pair = PresetCatalog.appSwitcherStyles.chunked(2)[idx]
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
    }
}

@Composable
private fun RecentAppCard(
    item: RecentAppUsageItem,
    preset: StylePreset,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit
) {
    val timeText = remember(item.lastTimeUsed) {
        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date(item.lastTimeUsed))
    }
    val bmp = remember(item.packageName) { drawableToImageBitmap(item.icon) }
    val shape = RoundedCornerShape(preset.cornerDp.dp)

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onOpen)
            .border(1.1.dp, preset.borderColor, shape),
        shape = shape,
        color = preset.surfaceColor,
        tonalElevation = preset.shadowDp.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(preset.surfaceColor, preset.surfaceAltColor)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = item.appName,
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(preset.accentColor.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = preset.accentColor)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.appName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = preset.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = preset.textColor.copy(alpha = 0.65f),
                        maxLines = 1
                    )
                }
            }
            Text(
                text = "Tap to open",
                style = MaterialTheme.typography.labelSmall,
                color = preset.accentColor
            )
        }
    }
}

private fun drawableToImageBitmap(drawable: Drawable?): ImageBitmap? {
    drawable ?: return null
    return runCatching {
        val w = drawable.intrinsicWidth.coerceIn(48, 128)
        val h = drawable.intrinsicHeight.coerceIn(48, 128)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()
}

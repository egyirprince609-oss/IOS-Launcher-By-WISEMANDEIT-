package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ExperienceHomeActivity
import com.example.R
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PresetGridCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SettingToggleRow
import com.example.ui.components.StatusPill

@Composable
fun HomeScreenCustomizerScreen(
    viewModel: ExperienceViewModel,
    onBack: () -> Unit,
    onOpenStore: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val perms by viewModel.permissions.collectAsStateWithLifecycle()
    val folders by viewModel.launcherFolders.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var newFolderName by remember { mutableStateOf("") }
    var previewTheme by remember(prefs.homeThemeId) {
        mutableStateOf(PresetCatalog.findHomeTheme(prefs.homeThemeId))
    }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissions()
    }

    // Zero-permission Android Photo Picker for custom wallpaper selection
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setSelectedWallpaperUri(uri.toString())
            viewModel.showMessage("Custom wallpaper updated.")
        }
    }

    val isUnlocked = viewModel.isUnlocked(previewTheme.tier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Home Screen & Launcher",
            subtitle = "Optional default Home role • 15 themes",
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Launcher") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Folders & Wallpapers") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("15 Themes") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Default Home Status", style = MaterialTheme.typography.titleMedium)
                                StatusPill(
                                    label = if (perms.defaultHomeGranted) "ACTIVE HOME" else "OPTIONAL",
                                    granted = perms.defaultHomeGranted
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Keep your existing launcher anytime, or request Android's official default Home role to use our iOS-inspired home screen with dock, folders, and app drawer.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        val intent = viewModel.permissionManager.requestHomeRoleIntent()
                                        if (intent != null) {
                                            runCatching { homeRoleLauncher.launch(intent) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("request_home_role"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(if (perms.defaultHomeGranted) "Home Active" else "Set Default Home")
                                }
                                OutlinedButton(
                                    onClick = {
                                        context.startActivity(Intent(context, ExperienceHomeActivity::class.java))
                                    },
                                    modifier = Modifier.height(48.dp).testTag("preview_launcher_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Preview")
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Grid & Dock Layout", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Text("Grid Columns: ${prefs.homeGridColumns}", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.homeGridColumns.toFloat(), onValueChange = { viewModel.setHomeGridColumns(it.toInt()) }, valueRange = 3f..5f, steps = 1)

                            Text("Icon Size: ${prefs.homeIconSizeDp} dp", style = MaterialTheme.typography.labelLarge)
                            Slider(value = prefs.homeIconSizeDp.toFloat(), onValueChange = { viewModel.setHomeIconSize(it.toInt()) }, valueRange = 44f..72f)

                            SettingToggleRow("Show App Labels", "Display names under home screen icons", prefs.homeShowLabels, viewModel::setHomeShowLabels)
                        }
                    }

                    item {
                        DisclosureNoticeCard(
                            "The launcher never silently replaces your device Home screen. You can switch back anytime inside Android Default Apps settings."
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Wallpapers", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                WallpaperOption("splash", R.drawable.img_splash_hero_1798601313929, "Glass Sky", prefs.selectedBuiltInWallpaper == "splash" && prefs.selectedWallpaperUri.isBlank(), Modifier.weight(1f)) {
                                    viewModel.setSelectedBuiltInWallpaper("splash")
                                }
                                WallpaperOption("aurora", R.drawable.img_wallpaper_aurora_1798601325821, "Aurora", prefs.selectedBuiltInWallpaper == "aurora" && prefs.selectedWallpaperUri.isBlank(), Modifier.weight(1f)) {
                                    viewModel.setSelectedBuiltInWallpaper("aurora")
                                }
                                WallpaperOption("titanium", R.drawable.img_wallpaper_titanium_1798601328229, "Titanium", prefs.selectedBuiltInWallpaper == "titanium" && prefs.selectedWallpaperUri.isBlank(), Modifier.weight(1f)) {
                                    viewModel.setSelectedBuiltInWallpaper("titanium")
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_wallpaper_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Choose Photo Wallpaper (Zero Permission)")
                            }
                        }
                    }

                    item {
                        GlassCard(cornerRadius = 22.dp) {
                            Text("Custom Folders", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newFolderName,
                                    onValueChange = { newFolderName = it },
                                    label = { Text("Folder name (e.g. Social)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (newFolderName.isNotBlank()) {
                                            viewModel.createLauncherFolder(newFolderName, emptyList())
                                            newFolderName = ""
                                        }
                                    },
                                    modifier = Modifier.height(52.dp).testTag("create_folder_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Create folder")
                                }
                            }
                            if (folders.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                folders.forEach { folder ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(folder.name, style = MaterialTheme.typography.bodyLarge)
                                        IconButton(onClick = { viewModel.deleteLauncherFolder(folder.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete folder")
                                        }
                                    }
                                }
                            }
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
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Preview: ${previewTheme.name}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    if (isUnlocked) {
                                        viewModel.setHomeTheme(previewTheme)
                                        viewModel.showMessage("${previewTheme.name} applied.")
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
                    items(PresetCatalog.homeScreenThemes.chunked(2).size) { idx ->
                        val pair = PresetCatalog.homeScreenThemes.chunked(2)[idx]
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { preset ->
                                PresetGridCard(
                                    preset = preset,
                                    selected = previewTheme.id == preset.id,
                                    isUnlocked = viewModel.isUnlocked(preset.tier),
                                    onPreview = { previewTheme = preset },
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
}

@Composable
private fun WallpaperOption(
    key: String,
    resId: Int,
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_$key"),
        shape = RoundedCornerShape(16.dp),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = resId,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(92.dp)
            )
            Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(vertical = 6.dp))
        }
    }
}

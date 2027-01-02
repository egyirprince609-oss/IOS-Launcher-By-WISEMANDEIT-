package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AppLayoutMode
import com.example.ui.AfriPostViewModel
import com.example.ui.navigation.Routes
import com.example.ui.screens.AfricaLeadFinderScreen
import com.example.ui.screens.AnalyticsDashboardScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MultiPostScreen
import com.example.ui.screens.SettingsBillingScreen
import com.example.ui.theme.AfriPostTheme

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem(Routes.STUDIO, "Studio", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavTabItem(Routes.POST, "Post", Icons.Rounded.Send, Icons.Outlined.Send),
    NavTabItem(Routes.ANALYTICS, "Stats", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    NavTabItem(Routes.AFRICA_LEADS, "Africa", Icons.Rounded.Public, Icons.Outlined.Public),
    NavTabItem(Routes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AfriPostViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()

            AfriPostTheme(darkTheme = settings.darkTheme) {
                val navController = rememberNavController()
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route ?: Routes.HOME
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(statusMessage) {
                    statusMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        vm.clearMessage()
                    }
                }

                fun go(route: String) {
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useDesktopRail = when (settings.layoutMode) {
                        AppLayoutMode.DESKTOP -> true
                        AppLayoutMode.PHONE -> false
                        AppLayoutMode.AUTO -> maxWidth >= 600.dp
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .padding(bottom = if (useDesktopRail) 16.dp else 80.dp)
                            )
                        },
                        bottomBar = {
                            if (!useDesktopRail) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(26.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.95f),
                                        tonalElevation = 8.dp,
                                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceAround,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = currentRoute == item.route
                                                val tint = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                                Column(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                            else Color.Transparent
                                                        )
                                                        .clickable { go(item.route) }
                                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                                        .testTag("nav_${item.route}"),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.label,
                                                        tint = tint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(item.label, style = MaterialTheme.typography.labelSmall, color = tint)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        ) {
                            if (useDesktopRail) {
                                NavigationRail(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .statusBarsPadding()
                                        .navigationBarsPadding(),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { go(item.route) },
                                            icon = {
                                                Icon(
                                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label) }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                NavHost(navController = navController, startDestination = Routes.HOME) {
                                    composable(Routes.HOME) {
                                        HomeDashboardScreen(viewModel = vm, onNavigate = ::go)
                                    }
                                    composable(Routes.STUDIO) {
                                        CreatorStudioScreen(
                                            viewModel = vm,
                                            onGoToPost = { go(Routes.POST) }
                                        )
                                    }
                                    composable(Routes.POST) {
                                        MultiPostScreen(viewModel = vm)
                                    }
                                    composable(Routes.ANALYTICS) {
                                        AnalyticsDashboardScreen(viewModel = vm)
                                    }
                                    composable(Routes.AFRICA_LEADS) {
                                        AfricaLeadFinderScreen(
                                            viewModel = vm,
                                            onPitchInComposer = { pitch ->
                                                vm.updateComposerDraft(pitch, "", "TEXT")
                                                go(Routes.POST)
                                            }
                                        )
                                    }
                                    composable(Routes.SETTINGS) {
                                        SettingsBillingScreen(viewModel = vm)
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

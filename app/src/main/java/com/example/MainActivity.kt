package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PresetCatalog
import com.example.ui.ExperienceViewModel
import com.example.ui.navigation.Routes
import com.example.ui.screens.AppSwitcherScreen
import com.example.ui.screens.CloudBackupScreen
import com.example.ui.screens.CustomizeHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExperienceEditionsScreen
import com.example.ui.screens.HelpCenterScreen
import com.example.ui.screens.HomeIndicatorScreen
import com.example.ui.screens.HomeScreenCustomizerScreen
import com.example.ui.screens.NotificationCenterScreen
import com.example.ui.screens.NotificationPopupScreen
import com.example.ui.screens.PerAppNotificationsScreen
import com.example.ui.screens.PermissionWizardScreen
import com.example.ui.screens.PremiumStoreScreen
import com.example.ui.screens.PricingResearchScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StorageManagerScreen
import com.example.ui.screens.TermsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(Routes.CUSTOMIZE, "Customize", Icons.Rounded.Palette, Icons.Outlined.Palette),
    BottomTab(Routes.STORAGE, "Storage", Icons.Rounded.Storage, Icons.Outlined.Storage),
    BottomTab(Routes.PREMIUM, "Premium", Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {

    private val deepLinkActionState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkActionState.value = intent?.action

        setContent {
            val vm: ExperienceViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
            val activeEdition = PresetCatalog.findEdition(prefs.activeEditionId)

            MyApplicationTheme(
                themeMode = prefs.themeMode,
                accentOverride = Color(activeEdition.accentHex)
            ) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(statusMessage) {
                    statusMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        vm.clearStatusMessage()
                    }
                }

                // Handle launcher shortcut / Quick Settings Tile deep links
                val deepAction = deepLinkActionState.value
                LaunchedEffect(deepAction, currentRoute) {
                    if (deepAction != null && currentRoute != null && currentRoute != Routes.SPLASH) {
                        when (deepAction) {
                            "com.aistudio.iosexperience.OPEN_NOTIFICATION_CENTER" -> navController.navigate(Routes.NOTIFICATION_CENTER)
                            "com.aistudio.iosexperience.OPEN_APP_SWITCHER" -> navController.navigate(Routes.APP_SWITCHER)
                            "com.aistudio.iosexperience.OPEN_STORAGE" -> navController.navigate(Routes.STORAGE)
                        }
                        deepLinkActionState.value = null
                    }
                }

                val showBottomBar = currentRoute in Routes.bottomTabRoutes
                val indicatorPreset = PresetCatalog.findHomeIndicator(prefs.indicatorPresetId)

                fun navigateTab(route: String) {
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (showBottomBar) 82.dp else 16.dp)
                        )
                    },
                    bottomBar = {
                        AnimatedVisibility(
                            visible = showBottomBar,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                                    tonalElevation = 8.dp,
                                    border = androidx.compose.foundation.BorderStroke(
                                        0.9.dp,
                                        MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        bottomTabs.forEach { tab ->
                                            val selected = currentRoute == tab.route
                                            val tint = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                            Column(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { navigateTab(tab.route) }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                                    .testTag("tab_${tab.route}"),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label,
                                                    tint = tint,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = tint
                                                )
                                            }
                                        }
                                    }
                                }

                                // Optional in-app Home Indicator pill
                                if (prefs.indicatorEnabled) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp, bottom = 6.dp)
                                            .width(prefs.indicatorWidthDp.dp)
                                            .height(prefs.indicatorHeightDp.dp)
                                            .alpha(prefs.indicatorOpacity)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(indicatorPreset.surfaceColor, indicatorPreset.surfaceAltColor)
                                                )
                                            )
                                            .border(0.4.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    onFinished = {
                                        val next = when {
                                            !prefs.onboardingCompleted -> Routes.WELCOME
                                            !prefs.permissionWizardCompleted -> Routes.PERMISSIONS
                                            else -> Routes.HOME
                                        }
                                        navController.navigate(next) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Routes.WELCOME) {
                                WelcomeScreen(
                                    onGetStarted = {
                                        vm.completeOnboarding()
                                        navController.navigate(Routes.PERMISSIONS) {
                                            popUpTo(Routes.WELCOME) { inclusive = true }
                                        }
                                    },
                                    onOpenPrivacy = { navController.navigate(Routes.PRIVACY_POLICY) },
                                    onOpenTerms = { navController.navigate(Routes.TERMS) }
                                )
                            }
                            composable(Routes.PERMISSIONS) {
                                PermissionWizardScreen(
                                    viewModel = vm,
                                    isFromSettings = prefs.permissionWizardCompleted,
                                    onBack = { navController.popBackStack() },
                                    onComplete = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            // Main bottom tabs
                            composable(Routes.HOME) {
                                DashboardScreen(
                                    viewModel = vm,
                                    onNavigate = { route ->
                                        if (route in Routes.bottomTabRoutes) navigateTab(route)
                                        else navController.navigate(route)
                                    }
                                )
                            }
                            composable(Routes.CUSTOMIZE) {
                                CustomizeHubScreen(
                                    viewModel = vm,
                                    onNavigate = { route -> navController.navigate(route) }
                                )
                            }
                            composable(Routes.STORAGE) {
                                StorageManagerScreen(
                                    viewModel = vm,
                                    onOpenBackup = { navController.navigate(Routes.CLOUD_BACKUP) },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.PREMIUM) {
                                PremiumStoreScreen(
                                    viewModel = vm,
                                    onOpenPricingResearch = { navController.navigate(Routes.PRICING_RESEARCH) },
                                    onOpenEditions = { navController.navigate(Routes.EDITIONS) }
                                )
                            }
                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    viewModel = vm,
                                    onNavigate = { route ->
                                        if (route in Routes.bottomTabRoutes) navigateTab(route)
                                        else navController.navigate(route)
                                    }
                                )
                            }

                            // Sub-features
                            composable(Routes.NOTIFICATION_POPUP) {
                                NotificationPopupScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenPerApp = { navController.navigate(Routes.PER_APP_NOTIFICATIONS) },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.PER_APP_NOTIFICATIONS) {
                                PerAppNotificationsScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.NOTIFICATION_CENTER) {
                                NotificationCenterScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.HOME_INDICATOR) {
                                HomeIndicatorScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenHome = { navigateTab(Routes.HOME) },
                                    onOpenSwitcher = { navController.navigate(Routes.APP_SWITCHER) },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.APP_SWITCHER) {
                                AppSwitcherScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.HOME_SCREEN_CUSTOMIZER) {
                                HomeScreenCustomizerScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.EDITIONS) {
                                ExperienceEditionsScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.CLOUD_BACKUP) {
                                CloudBackupScreen(
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() },
                                    onOpenStore = { navigateTab(Routes.PREMIUM) }
                                )
                            }
                            composable(Routes.HELP_CENTER) {
                                HelpCenterScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.PRIVACY_POLICY) {
                                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.TERMS) {
                                TermsScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.PRICING_RESEARCH) {
                                PricingResearchScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinkActionState.value = intent.action
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.data.local.ThemeMode
import com.example.ui.components.BrandCatalogSheet
import com.example.ui.components.CravingRescueDialog
import com.example.ui.components.LogCigaretteSheet
import com.example.ui.components.SavingsGoalDialog
import com.example.ui.components.UpdateStatusDialog
import com.example.ui.localization.BengaliStrings
import com.example.ui.localization.EnglishStrings
import com.example.ui.localization.LocalAppStrings
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.HealthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.theme.QuitSmokeTheme
import com.example.ui.viewmodel.QuitSmokeViewModel

private enum class QuitSmokeTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    HEALTH(Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_health"),
    ANALYTICS(Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_analytics"),
    SETTINGS(Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {

    private val viewModel: QuitSmokeViewModel by viewModels {
        val app = application as QuitSmokeApp
        QuitSmokeViewModel.Factory(
            application = app,
            repository = app.container.repository,
            appUpdater = app.container.appUpdater
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuitSmokeRoot(viewModel = viewModel)
        }
    }
}

@Composable
private fun QuitSmokeRoot(viewModel: QuitSmokeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val slipTrigger by viewModel.slipAnimationTrigger.collectAsStateWithLifecycle()
    val celebrationTrigger by viewModel.celebrationTrigger.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val isSystemDark = isSystemInDarkTheme()
    val useDark = when (uiState.prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemDark
    }
    val strings = if (uiState.prefs.language == AppLanguage.BN) BengaliStrings else EnglishStrings

    QuitSmokeTheme(
        darkTheme = useDark,
        isBengali = strings.isBengali
    ) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            val colors = LocalQuitSmokeColors.current
            val context = LocalContext.current
            val snackbarHostState = remember { SnackbarHostState() }

            var currentTab by rememberSaveable { mutableStateOf(QuitSmokeTab.HOME) }
            var showLogSheet by remember { mutableStateOf(false) }
            var showRescueDialog by remember { mutableStateOf(false) }
            var showBrandSheet by remember { mutableStateOf(false) }
            var showGoalDialog by remember { mutableStateOf(false) }

            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                uri?.let { viewModel.exportBackupToUri(context, it) }
            }

            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.importBackupFromUri(context, it) }
            }

            LaunchedEffect(statusMessage) {
                statusMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusMessage()
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = colors.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = colors.border, thickness = 1.dp)
                        NavigationBar(
                            containerColor = colors.card,
                            tonalElevation = 0.dp
                        ) {
                            QuitSmokeTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val label = when (tab) {
                                    QuitSmokeTab.HOME -> strings.navHome
                                    QuitSmokeTab.HEALTH -> strings.navHealth
                                    QuitSmokeTab.ANALYTICS -> strings.navAnalytics
                                    QuitSmokeTab.SETTINGS -> strings.navSettings
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.emerald,
                                        selectedTextColor = colors.emerald,
                                        indicatorColor = colors.emeraldSoft,
                                        unselectedIconColor = colors.muted,
                                        unselectedTextColor = colors.muted
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            (slideInHorizontally { if (forward) it / 8 else -it / 8 } + fadeIn()) togetherWith
                                (slideOutHorizontally { if (forward) -it / 8 else it / 8 } + fadeOut())
                        },
                        label = "tab_transition"
                    ) { tab ->
                        when (tab) {
                            QuitSmokeTab.HOME -> HomeScreen(
                                uiState = uiState,
                                slipTrigger = slipTrigger,
                                celebrationTrigger = celebrationTrigger,
                                onOpenLogSheet = { showLogSheet = true },
                                onOpenCravingRescue = { showRescueDialog = true },
                                onGentleReset = { viewModel.gentleResetStreak() },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onEditGoal = { showGoalDialog = true },
                                onOpenBrands = { showBrandSheet = true }
                            )
                            QuitSmokeTab.HEALTH -> HealthScreen(
                                uiState = uiState,
                                onToggleBookmark = { viewModel.toggleBookmark(it) }
                            )
                            QuitSmokeTab.ANALYTICS -> AnalyticsScreen(
                                uiState = uiState,
                                onDeleteLog = { viewModel.deleteLog(it) }
                            )
                            QuitSmokeTab.SETTINGS -> SettingsScreen(
                                uiState = uiState,
                                onSelectTheme = { viewModel.updateThemeMode(it) },
                                onSelectLanguage = { viewModel.updateLanguage(it) },
                                onUpdateBaselineSticks = { viewModel.updateBaselineSticks(it) },
                                onToggleHaptics = { viewModel.updateHapticsEnabled(it) },
                                onToggleReminders = { viewModel.updateRemindersEnabled(context, it) },
                                onOpenBrandCatalog = { showBrandSheet = true },
                                onExportJson = { exportLauncher.launch("quitsmoke-backup.json") },
                                onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                onCheckForUpdates = { viewModel.checkForUpdatesManual() }
                            )
                        }
                    }
                }
            }

            if (showLogSheet) {
                LogCigaretteSheet(
                    brands = uiState.brands,
                    defaultBrand = uiState.defaultBrand,
                    hapticsEnabled = uiState.prefs.hapticsEnabled,
                    onDismiss = { showLogSheet = false },
                    onConfirmLog = { brand, qty ->
                        viewModel.logCigarettes(brand, qty)
                        showLogSheet = false
                    }
                )
            }

            if (showRescueDialog) {
                CravingRescueDialog(
                    hapticsEnabled = uiState.prefs.hapticsEnabled,
                    onDismiss = { showRescueDialog = false },
                    onDefeated = {
                        viewModel.recordCravingDefeated()
                        showRescueDialog = false
                    }
                )
            }

            if (showBrandSheet) {
                BrandCatalogSheet(
                    brands = uiState.brands,
                    defaultBrandId = uiState.defaultBrand?.id ?: 0L,
                    onDismiss = { showBrandSheet = false },
                    onSelectDefault = { viewModel.selectDefaultBrand(it) },
                    onUpdatePrice = { brand, price -> viewModel.updateBrandPrice(brand, price) },
                    onAddCustom = { name, variant, price, packSize, tier ->
                        viewModel.addCustomBrand(name, variant, price, packSize, tier)
                    },
                    onDeleteCustom = { viewModel.deleteBrand(it) }
                )
            }

            if (showGoalDialog) {
                SavingsGoalDialog(
                    currentTitle = uiState.prefs.goalTitle,
                    currentTargetBdt = uiState.prefs.goalTargetBdt,
                    onDismiss = { showGoalDialog = false },
                    onSave = { title, target -> viewModel.updateGoal(title, target) }
                )
            }

            UpdateStatusDialog(
                state = updateState,
                onStartDownload = { viewModel.startUpdateDownload(it) },
                onOpenInstallPermission = { viewModel.openUnknownSourcesSettings() },
                onRetryInstall = { viewModel.retryInstallIfPermitted() },
                onDismiss = { viewModel.dismissUpdateDialog() }
            )
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.remote.configureAppCheck
import com.example.i18n.AppStrings
import com.example.i18n.stringsFor
import com.example.ui.MainViewModel
import com.example.ui.StartupState
import com.example.ui.components.PremiumCard
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AppLockScreen
import com.example.security.CrashReport
import com.example.security.StartupCrashGuard
import com.example.ui.screens.BackupExportScreen
import com.example.ui.screens.CalendarAnalyticsScreen
import com.example.ui.screens.CrashReportScreen
import com.example.ui.screens.DiaryRamadanScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QadaScreen
import com.example.ui.screens.QiblaTasbihScreen
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import com.example.ui.theme.SalahTrackTheme

object SalahRoutes {
    const val HOME = "home"
    const val PRAYER = "prayer"
    const val CALENDAR = "calendar"
    const val AI = "ai"
    const val PROFILE = "profile"
    const val LIBRARY = "library"
    const val QADA = "qada"
    const val DIARY_RAMADAN = "diary_ramadan"
    const val BACKUP_EXPORT = "backup_export"
    const val QIBLA_TASBIH = "qibla_tasbih"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val initialCrashReport = StartupCrashGuard.getPendingCrashReport(this)

        setContent {
            var pendingCrashReport by remember { mutableStateOf<CrashReport?>(initialCrashReport) }

            val activeCrash = pendingCrashReport
            if (activeCrash != null) {
                CrashReportScreen(
                    report = activeCrash,
                    onRetryNormalLaunch = {
                        StartupCrashGuard.acknowledgeCrashReport(this@MainActivity)
                        pendingCrashReport = null
                    },
                    onResetLocalDataAndRetry = {
                        StartupCrashGuard.wipeLocalDatabaseFilesDirectly(this@MainActivity)
                        StartupCrashGuard.clearCrashState(this@MainActivity)
                        pendingCrashReport = null
                    },
                    onClearAndDismiss = {
                        StartupCrashGuard.clearCrashState(this@MainActivity)
                        pendingCrashReport = null
                    }
                )
            } else {
                // App Check MUST be configured before Firebase.ai / Firestore calls or ViewModel creation
                remember {
                    runCatching {
                        configureAppCheck(this@MainActivity, intent)
                    }.onFailure { err ->
                        android.util.Log.w("MainActivity", "AppCheck setup skipped: ${err.message}")
                    }
                    true
                }
                val viewModel: MainViewModel = viewModel()
                SalahTrackRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SalahTrackRoot(viewModel: MainViewModel) {
    val startupState by viewModel.startupState.collectAsStateWithLifecycle()
    val recoveredFromPreviousCrash by viewModel.recoveredFromPreviousCrash.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val dailyMotivation by viewModel.dailyMotivation.collectAsStateWithLifecycle()
    val weeklyInsight by viewModel.weeklyInsight.collectAsStateWithLifecycle()
    val statusFeedback by viewModel.statusFeedback.collectAsStateWithLifecycle()
    val isBusyCloud by viewModel.isBusyCloud.collectAsStateWithLifecycle()
    val isAladhanSyncing by viewModel.isAladhanSyncing.collectAsStateWithLifecycle()
    val isDetectingLocation by viewModel.isDetectingLocation.collectAsStateWithLifecycle()
    val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUserFlow.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.reconcileAutoQadaNow()
    }

    val language = AppLanguage.fromNameOrDefault(state.profile.language)
    val themeMode = ThemeMode.fromNameOrDefault(state.profile.themeMode)
    val strings = stringsFor(language)

    SalahTrackTheme(
        themeMode = themeMode,
        isBengali = language == AppLanguage.BN,
        fontScale = state.profile.fontScale
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val launch = startupState) {
                is StartupState.Error -> {
                    StartupRecoveryScreen(
                        error = launch,
                        strings = strings,
                        onRetry = viewModel::retryStartup,
                        onResetLocalData = viewModel::resetCorruptedLocalStorageAndRetry
                    )
                }
                StartupState.Loading -> {
                    StartupSkeletonLoading()
                }
                StartupState.Ready -> if (!state.isReady) {
                    StartupSkeletonLoading()
                } else if (!state.profile.onboardingCompleted) {
                    OnboardingWizardScreen(
                        onComplete = { name, cityPreset, lang, calcMethod, asrMethod, notifEnabled ->
                            viewModel.completeOnboarding(
                                name = name,
                                cityPreset = cityPreset,
                                language = lang,
                                calcMethod = calcMethod,
                                asrMethod = asrMethod,
                                notificationsEnabled = notifEnabled
                            )
                        }
                    )
                } else {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: SalahRoutes.HOME
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(statusFeedback) {
                    val msg = statusFeedback
                    if (!msg.isNullOrBlank()) {
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearFeedback()
                    }
                }

                val topLevelItems = listOf(
                    NavDestinationItem(SalahRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                    NavDestinationItem(SalahRoutes.CALENDAR, strings.navHistory, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
                    NavDestinationItem(SalahRoutes.QADA, strings.navQada, Icons.Filled.History, Icons.Outlined.History, "nav_qada"),
                    NavDestinationItem(SalahRoutes.AI, strings.navAi, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
                    NavDestinationItem(SalahRoutes.PROFILE, strings.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_profile")
                )
                val showTopLevelNav = currentRoute in topLevelItems.map { it.route }

                fun navigateTopLevel(route: String) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                if (showTopLevelNav && !useRail) {
                                    FloatingSalahBottomBar(
                                        items = topLevelItems,
                                        currentRoute = currentRoute,
                                        onSelect = ::navigateTopLevel
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (recoveredFromPreviousCrash) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.xs),
                                        shape = SalahRadius.inner
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = SalahSpacing.md, vertical = SalahSpacing.sm),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                                        ) {
                                            Icon(
                                                Icons.Default.WarningAmber,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = strings.startupPreviousCrashBanner,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = viewModel::dismissCrashRecoveryBanner) {
                                                Text(strings.dismissAction)
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                if (showTopLevelNav && useRail) {
                                    NavigationRail(
                                        containerColor = SalahTheme.colors.surfaceLevel1,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        topLevelItems.forEach { item ->
                                            val selected = currentRoute == item.route
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { navigateTopLevel(item.route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = item.label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier.testTag(item.testTag)
                                            )
                                        }
                                    }
                                }

                                NavHost(
                                    navController = navController,
                                    startDestination = SalahRoutes.HOME,
                                    enterTransition = {
                                        fadeIn(animationSpec = tween(220)) +
                                            slideInHorizontally(animationSpec = tween(220)) { it / 16 }
                                    },
                                    exitTransition = {
                                        fadeOut(animationSpec = tween(180)) +
                                            slideOutHorizontally(animationSpec = tween(180)) { -it / 24 }
                                    },
                                    popEnterTransition = {
                                        fadeIn(animationSpec = tween(220)) +
                                            slideInHorizontally(animationSpec = tween(220)) { -it / 16 }
                                    },
                                    popExitTransition = {
                                        fadeOut(animationSpec = tween(180)) +
                                            slideOutHorizontally(animationSpec = tween(180)) { it / 16 }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    composable(SalahRoutes.HOME) {
                                        HomeScreen(
                                            state = state,
                                            strings = strings,
                                            dailyMotivation = dailyMotivation,
                                            onOneTapConfirm = viewModel::oneTapConfirmPrayer,
                                            onSavePrayerDetail = { dateKey, waqt, status, mode, timing, fard, sBefore, sAfter, nafl, witr, inJamaat, checklistJson, howPrayedNote, note ->
                                                viewModel.saveDetailedPrayerRecord(
                                                    dateKey = dateKey,
                                                    waqt = waqt,
                                                    status = status,
                                                    fardRakat = fard,
                                                    sunnahBefore = sBefore,
                                                    sunnahAfter = sAfter,
                                                    naflRakat = nafl,
                                                    witrRakat = witr,
                                                    inJamaat = inJamaat,
                                                    completionTimeMillis = System.currentTimeMillis(),
                                                    note = note,
                                                    prayerMode = mode,
                                                    prayerTiming = timing,
                                                    sunnahChecklistJson = checklistJson,
                                                    howPrayedNote = howPrayedNote
                                                )
                                            },
                                            onDeletePrayerRecord = viewModel::deletePrayerRecord,
                                            onUndoLastPrayer = viewModel::undoLastPrayerChange,
                                            onRefreshMotivation = viewModel::fetchDailyMotivation,
                                            onNavigateToLibrary = { navController.navigate(SalahRoutes.LIBRARY) },
                                            onNavigateToQada = { navigateTopLevel(SalahRoutes.QADA) },
                                            onNavigateToDiaryRamadan = { navController.navigate(SalahRoutes.DIARY_RAMADAN) },
                                            onNavigateToBackupExport = { navController.navigate(SalahRoutes.BACKUP_EXPORT) },
                                            onNavigateToAi = { navigateTopLevel(SalahRoutes.AI) },
                                            onNavigateToPrayerAmal = { navController.navigate(SalahRoutes.PRAYER) },
                                            onNavigateToQiblaTasbih = { navController.navigate(SalahRoutes.QIBLA_TASBIH) },
                                            onNavigateToProfile = { navigateTopLevel(SalahRoutes.PROFILE) }
                                        )
                                    }

                                    composable(SalahRoutes.PRAYER) {
                                        PrayerScreen(
                                            state = state,
                                            strings = strings,
                                            isDetectingLocation = isDetectingLocation,
                                            isAladhanSyncing = isAladhanSyncing,
                                            onDetectLocation = viewModel::detectGpsLocation,
                                            onSelectCity = viewModel::selectCityPreset,
                                            onUpdatePrayerSettings = viewModel::updatePrayerSettings,
                                            onUpdateNotificationSetting = viewModel::updateNotificationSetting,
                                            onToggleAladhanSync = { enabled ->
                                                viewModel.updateProfilePreferences(aladhanSyncEnabled = enabled)
                                            },
                                            onSyncAladhanNow = { viewModel.syncAladhanToday(silent = false) },
                                            onIncrementAmal = viewModel::incrementAmal,
                                            onToggleAmalComplete = viewModel::toggleAmalComplete,
                                            onToggleAmalActive = viewModel::toggleAmalTargetActive,
                                            onUpdateAmalTargetValue = viewModel::updateAmalTargetValue,
                                            onAddCustomAmal = viewModel::addCustomAmal,
                                            onDeleteCustomAmal = viewModel::deleteCustomAmal,
                                            onSavePrayerDetail = { dateKey, waqt, status, mode, timing, fard, sBefore, sAfter, nafl, witr, inJamaat, checklistJson, howPrayedNote, note ->
                                                viewModel.saveDetailedPrayerRecord(
                                                    dateKey = dateKey,
                                                    waqt = waqt,
                                                    status = status,
                                                    fardRakat = fard,
                                                    sunnahBefore = sBefore,
                                                    sunnahAfter = sAfter,
                                                    naflRakat = nafl,
                                                    witrRakat = witr,
                                                    inJamaat = inJamaat,
                                                    completionTimeMillis = System.currentTimeMillis(),
                                                    note = note,
                                                    prayerMode = mode,
                                                    prayerTiming = timing,
                                                    sunnahChecklistJson = checklistJson,
                                                    howPrayedNote = howPrayedNote
                                                )
                                            },
                                            onDeletePrayerRecord = viewModel::deletePrayerRecord,
                                            onUpdateRakatTemplate = viewModel::updateRakatTemplate,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(SalahRoutes.CALENDAR) {
                                        CalendarAnalyticsScreen(
                                            state = state,
                                            strings = strings,
                                            onSavePrayerDetail = { dateKey, waqt, status, mode, timing, fard, sBefore, sAfter, nafl, witr, inJamaat, checklistJson, howPrayedNote, note ->
                                                viewModel.saveDetailedPrayerRecord(
                                                    dateKey = dateKey,
                                                    waqt = waqt,
                                                    status = status,
                                                    fardRakat = fard,
                                                    sunnahBefore = sBefore,
                                                    sunnahAfter = sAfter,
                                                    naflRakat = nafl,
                                                    witrRakat = witr,
                                                    inJamaat = inJamaat,
                                                    completionTimeMillis = System.currentTimeMillis(),
                                                    note = note,
                                                    prayerMode = mode,
                                                    prayerTiming = timing,
                                                    sunnahChecklistJson = checklistJson,
                                                    howPrayedNote = howPrayedNote
                                                )
                                            },
                                            onDeletePrayerRecord = viewModel::deletePrayerRecord,
                                            onUndoLastPrayer = viewModel::undoLastPrayerChange
                                        )
                                    }

                                    composable(SalahRoutes.AI) {
                                        AiAssistantScreen(
                                            state = state,
                                            aiState = aiState,
                                            weeklyInsight = weeklyInsight,
                                            strings = strings,
                                            onSendMessage = viewModel::sendAiMessage,
                                            onConfirmAgentPlan = viewModel::confirmAgentPlan,
                                            onToggleShareStats = { share ->
                                                viewModel.updateProfilePreferences(shareAnalyticsWithAi = share)
                                            },
                                            onUpdateActionModeDefault = { actionDefault ->
                                                viewModel.updateProfilePreferences(aiActionModeDefault = actionDefault)
                                            },
                                            onSelectModelTier = { tier ->
                                                viewModel.updateProfilePreferences(aiModelTier = tier)
                                            },
                                            onGenerateWeeklyInsight = viewModel::fetchWeeklyAiInsight,
                                            onUndoLastPrayer = viewModel::undoLastPrayerChange,
                                            onDeleteMessage = viewModel::deleteAiMessage,
                                            onClearHistory = viewModel::clearAiChatHistory,
                                            onShowFeedback = viewModel::showFeedback
                                        )
                                    }

                                    composable(SalahRoutes.PROFILE) {
                                        ProfileScreen(
                                            state = state,
                                            strings = strings,
                                            signedInEmail = currentUser?.email,
                                            onUpdateProfile = { name, lang, theme, scale, shareAi, autoBak, ramadan ->
                                                viewModel.updateProfilePreferences(
                                                    displayName = name,
                                                    language = lang,
                                                    themeMode = theme,
                                                    fontScale = scale,
                                                    shareAnalyticsWithAi = shareAi,
                                                    autoBackupEnabled = autoBak,
                                                    ramadanModeEnabled = ramadan
                                                )
                                            },
                                            onUpdateSecuritySettings = viewModel::updateSecuritySettings,
                                            onNavigateToBackupExport = { navController.navigate(SalahRoutes.BACKUP_EXPORT) },
                                            onNavigateToQada = { navigateTopLevel(SalahRoutes.QADA) },
                                            onNavigateToLibrary = { navController.navigate(SalahRoutes.LIBRARY) },
                                            onNavigateToDiaryRamadan = { navController.navigate(SalahRoutes.DIARY_RAMADAN) },
                                            onNavigateToQiblaTasbih = { navController.navigate(SalahRoutes.QIBLA_TASBIH) },
                                            onNavigateToPrayerAmal = { navController.navigate(SalahRoutes.PRAYER) },
                                            onClearLocalData = viewModel::clearLocalData
                                        )
                                    }

                                    composable(SalahRoutes.LIBRARY) {
                                        LibraryScreen(
                                            language = language,
                                            strings = strings,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(SalahRoutes.QADA) {
                                        QadaScreen(
                                            state = state,
                                            strings = strings,
                                            onUpdateQadaPlan = viewModel::updateQadaPlan,
                                            onLogQada = { waqt, count -> viewModel.logQadaPrayed(waqt, count) },
                                            onCompleteDebtItem = viewModel::completeQadaDebtItem,
                                            onAddBulkQada = viewModel::addBulkQada,
                                            onApplyPubertyEstimate = viewModel::applyPubertyQadaEstimate,
                                            onUpdateDailyGoal = { goal ->
                                                viewModel.updateProfilePreferences(qadaDailyGoal = goal)
                                            },
                                            onAddExcusedPeriod = viewModel::addExcusedPeriod,
                                            onDeleteExcusedPeriod = viewModel::deleteExcusedPeriod,
                                            onUndoLastPrayer = viewModel::undoLastPrayerChange,
                                            onBack = null
                                        )
                                    }

                                    composable(SalahRoutes.DIARY_RAMADAN) {
                                        DiaryRamadanScreen(
                                            state = state,
                                            strings = strings,
                                            onSaveDiary = viewModel::saveDiaryEntry,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(SalahRoutes.BACKUP_EXPORT) {
                                        BackupExportScreen(
                                            state = state,
                                            strings = strings,
                                            currentUser = currentUser,
                                            isBusyCloud = isBusyCloud,
                                            onAutoBackupToggle = { enabled ->
                                                viewModel.updateProfilePreferences(autoBackupEnabled = enabled)
                                            },
                                            onBackupNow = viewModel::backupNow,
                                            onRestoreNow = viewModel::restoreFromCloud,
                                            onDeleteCloudData = viewModel::deleteCloudBackupData,
                                            onExportPdf = viewModel::exportPdfReport,
                                            onExportCsv = viewModel::exportCsvReport,
                                            onExportJson = viewModel::exportJsonBackup,
                                            onImportBackup = viewModel::importBackupFromUri,
                                            onShowFeedback = viewModel::showFeedback,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(SalahRoutes.QIBLA_TASBIH) {
                                        QiblaTasbihScreen(
                                            state = state,
                                            strings = strings,
                                            onIncrementTasbih = viewModel::incrementTasbih,
                                            onUpdateTasbihTarget = viewModel::updateTasbihTarget,
                                            onResetTasbih = viewModel::resetTasbih,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }

                    if (state.profile.appLockEnabled && !isAppUnlocked) {
                        AppLockScreen(
                            useBiometricLock = state.profile.useBiometricLock,
                            strings = strings,
                            onUnlocked = viewModel::unlockApp
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
private fun StartupSkeletonLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(SalahSpacing.lg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
        ) {
            ShimmerSkeletonCard(height = 176.dp)
            ShimmerSkeletonCard(height = 110.dp)
            ShimmerSkeletonCard(height = 152.dp)
            ShimmerSkeletonCard(height = 128.dp)
        }
    }
}

@Composable
private fun StartupRecoveryScreen(
    error: StartupState.Error,
    strings: AppStrings,
    onRetry: () -> Unit,
    onResetLocalData: () -> Unit
) {
    val extended = SalahTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(SalahSpacing.xl),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = strings.startupErrorTitle,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text(
                text = strings.startupErrorTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = strings.startupErrorSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PremiumCard(
                containerColor = extended.surfaceLevel2,
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
            ) {
                Text(
                    text = strings.startupErrorDetailsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = onRetry,
                shape = SalahRadius.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("startup_retry_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(strings.retryAction)
            }

            OutlinedButton(
                onClick = onResetLocalData,
                shape = SalahRadius.pill,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("startup_reset_button")
            ) {
                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(strings.startupResetLocalBtn)
            }
        }
    }
}

@Composable
private fun FloatingSalahBottomBar(
    items: List<NavDestinationItem>,
    currentRoute: String,
    onSelect: (String) -> Unit
) {
    val extended = SalahTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = extended.surfaceLevel1.copy(alpha = 0.94f),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, extended.cardBorder),
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(220),
                        label = "nav_pill_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(220),
                        label = "nav_item_fg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_icon_scale"
                    )

                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(SalahRadius.pill)
                            .background(pillColor)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                onClick = { onSelect(item.route) }
                            )
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag(item.testTag)
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

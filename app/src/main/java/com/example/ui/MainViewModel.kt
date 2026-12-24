package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DatabaseSeeder
import com.example.data.local.SalahTrackDao
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AiAgentMode
import com.example.data.model.AiChatHistoryEntity
import com.example.data.model.AiModelTier
import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AsrMethod
import com.example.data.model.BackupMetadataEntity
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.ConflictResolutionMode
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.ExcuseType
import com.example.data.model.ExcusedPeriodEntity
import com.example.data.model.NotificationSettingsEntity
import com.example.data.model.PrayerAuditLogEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.QadaDebtItemEntity
import com.example.data.model.QadaItemSource
import com.example.data.model.QadaItemStatus
import com.example.data.model.QadaLogEntity
import com.example.data.model.QadaRecordEntity
import com.example.data.model.RakatTemplateEntity
import com.example.data.model.TasbihStateEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt
import com.example.data.remote.AladhanApiClient
import com.example.data.remote.CloudBackupRepository
import com.example.data.remote.GeminiAiRepository
import com.example.data.remote.GoogleAuthManager
import com.example.domain.AgentToolCall
import com.example.domain.AnalyticsCalculator
import com.example.domain.AnalyticsOverview
import com.example.domain.DailyProgressSummary
import com.example.domain.HijriCalendarHelper
import com.example.domain.HijriDate
import com.example.domain.LocationHelper
import com.example.domain.NextPrayerInfo
import com.example.domain.PrayerAction
import com.example.domain.PrayerStatusStateMachine
import com.example.domain.PrayerTimeEngine
import com.example.domain.ProposedAgentPlan
import com.example.domain.PubertyQadaEstimate
import com.example.export.ReportExporter
import com.example.notifications.AutoQadaJobService
import com.example.notifications.PrayerNotificationHelper
import com.example.security.AppLockManager
import com.example.security.StartupCrashGuard
import com.example.widget.PrayerWidgetProvider
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface StartupState {
    data object Loading : StartupState
    data object Ready : StartupState
    data class Error(val message: String, val stackSummary: String = "") : StartupState
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class SalahTrackUiState(
    val isReady: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(),
    val prayerSettings: PrayerSettingsEntity = PrayerSettingsEntity(),
    val todayDateKey: String = PrayerTimeEngine.dateKeyFor(System.currentTimeMillis(), "Asia/Dhaka"),
    val hijriDate: HijriDate = HijriCalendarHelper.fromMillis(System.currentTimeMillis(), "Asia/Dhaka"),
    val todaySchedule: PrayerScheduleEntity? = null,
    val tomorrowSchedule: PrayerScheduleEntity? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val todayRecords: List<DailyPrayerRecordEntity> = emptyList(),
    val allPrayerRecords: List<DailyPrayerRecordEntity> = emptyList(),
    val todaySummary: DailyProgressSummary = DailyProgressSummary(
        dateKey = "",
        fardPrayedCount = 0,
        fardCompletionPercent = 0,
        fardRakatPrayed = 0,
        jamaatCount = 0,
        individualCount = 0,
        qadaCount = 0,
        sunnahAndNaflRakat = 0,
        witrRakat = 0
    ),
    val rakatTemplates: List<RakatTemplateEntity> = emptyList(),
    val amalTargets: List<AmalTargetEntity> = emptyList(),
    val todayAmalRecords: List<AmalRecordEntity> = emptyList(),
    val allAmalRecords: List<AmalRecordEntity> = emptyList(),
    val qadaRecords: List<QadaRecordEntity> = emptyList(),
    val qadaLogs: List<QadaLogEntity> = emptyList(),
    val qadaDebtItems: List<QadaDebtItemEntity> = emptyList(),
    val prayerAuditLogs: List<PrayerAuditLogEntity> = emptyList(),
    val excusedPeriods: List<ExcusedPeriodEntity> = emptyList(),
    val tasbihStates: List<TasbihStateEntity> = emptyList(),
    val canUndoPrayer: Boolean = false,
    val notificationSettings: List<NotificationSettingsEntity> = emptyList(),
    val diaryEntries: List<DiaryEntryEntity> = emptyList(),
    val chatHistory: List<AiChatHistoryEntity> = emptyList(),
    val backupHistory: List<BackupMetadataEntity> = emptyList(),
    val analytics: AnalyticsOverview? = null
)

class MainViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    @Volatile
    private var activeDao: SalahTrackDao? = null
    private val aiRepository = GeminiAiRepository()
    @Volatile
    private var backupRepoCache: CloudBackupRepository? = null

    private fun requireDao(): SalahTrackDao {
        return activeDao ?: SalahTrackDatabase.getInstance(appContext).salahTrackDao().also {
            activeDao = it
        }
    }

    private fun getBackupRepository(): CloudBackupRepository {
        return backupRepoCache ?: CloudBackupRepository(appContext, requireDao()).also {
            backupRepoCache = it
        }
    }

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Loading)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    private val _recoveredFromPreviousCrash = MutableStateFlow(false)
    val recoveredFromPreviousCrash: StateFlow<Boolean> = _recoveredFromPreviousCrash.asStateFlow()

    private val _dbSession = MutableStateFlow(0)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _dailyMotivation = MutableStateFlow<String?>(null)
    val dailyMotivation: StateFlow<String?> = _dailyMotivation.asStateFlow()

    private val _weeklyInsight = MutableStateFlow<String?>(null)
    val weeklyInsight: StateFlow<String?> = _weeklyInsight.asStateFlow()

    private val _statusFeedback = MutableStateFlow<String?>(null)
    val statusFeedback: StateFlow<String?> = _statusFeedback.asStateFlow()

    private val _isBusyCloud = MutableStateFlow(false)
    val isBusyCloud: StateFlow<Boolean> = _isBusyCloud.asStateFlow()

    private val _isAladhanSyncing = MutableStateFlow(false)
    val isAladhanSyncing: StateFlow<Boolean> = _isAladhanSyncing.asStateFlow()

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    private val _isAppUnlocked = MutableStateFlow(true)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    val currentUserFlow = GoogleAuthManager.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoogleAuthManager.currentUserOrNull())

    private val _isSeeded = MutableStateFlow(false)
    private var lastCheckedDateKey: String = ""

    init {
        initializeApp()
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                if (_startupState.value != StartupState.Ready) continue
                runCatching {
                    val tz = uiState.value.prayerSettings.timezoneId
                    val key = PrayerTimeEngine.dateKeyFor(now, tz)
                    if (lastCheckedDateKey.isNotBlank() && key != lastCheckedDateKey) {
                        lastCheckedDateKey = key
                        recalculateAndScheduleInternal()
                        AutoQadaJobService.reconcileExpiredPrayers(appContext)
                    } else if (lastCheckedDateKey.isBlank()) {
                        lastCheckedDateKey = key
                    }
                }.onFailure { err ->
                    if (err is CancellationException) throw err
                    Log.w("MainViewModel", "Clock tick error: ${err.message}")
                }
            }
        }
    }

    fun retryStartup() {
        StartupCrashGuard.clearCrashState(appContext)
        initializeApp()
    }

    fun resetCorruptedLocalStorageAndRetry() {
        viewModelScope.launch {
            _startupState.value = StartupState.Loading
            _isSeeded.value = false
            _dbSession.value = 0
            activeDao = null
            backupRepoCache = null
            withContext(Dispatchers.IO) {
                SalahTrackDatabase.resetDatabaseFiles(appContext)
                runCatching { AppLockManager.clearPin(appContext) }
                StartupCrashGuard.clearCrashState(appContext)
            }
            initializeApp()
        }
    }

    fun dismissCrashRecoveryBanner() {
        _recoveredFromPreviousCrash.value = false
    }

    private fun initializeApp() {
        viewModelScope.launch {
            _startupState.value = StartupState.Loading
            val loopReport = withContext(Dispatchers.IO) {
                StartupCrashGuard.getPendingCrashLoopReport(appContext)
            }
            if (loopReport != null && loopReport.consecutiveCount >= 3) {
                _startupState.value = StartupState.Error(
                    message = loopReport.message,
                    stackSummary = loopReport.stackSummary
                )
                return@launch
            } else if (loopReport != null) {
                _recoveredFromPreviousCrash.value = true
            }

            try {
                val seededProfile = withContext(Dispatchers.IO) {
                    val db = SalahTrackDatabase.getInstance(appContext)
                    val localDao = db.salahTrackDao()
                    DatabaseSeeder.ensureDefaults(localDao)
                    activeDao = localDao
                    localDao.getUserProfileOnce()
                }
                val hasPin = withContext(Dispatchers.IO) {
                    runCatching { AppLockManager.hasPinConfigured(appContext) }.getOrDefault(false)
                }
                if (seededProfile?.appLockEnabled == true && hasPin) {
                    _isAppUnlocked.value = false
                }
                _isSeeded.value = true
                _dbSession.value += 1
                _startupState.value = StartupState.Ready
                StartupCrashGuard.markLaunchHealthy(appContext)

                // Secondary startup tasks run isolated so none can crash the launch
                withContext(Dispatchers.IO) {
                    runCatching { AutoQadaJobService.schedulePeriodic(appContext) }
                        .onFailure { Log.w("MainViewModel", "Periodic job schedule skipped", it) }
                    runCatching { recalculateAndScheduleInternal() }
                        .onFailure { Log.w("MainViewModel", "Initial schedule skipped", it) }
                    if (seededProfile?.aladhanSyncEnabled == true) {
                        runCatching { syncAladhanToday(silent = true) }
                            .onFailure { Log.w("MainViewModel", "Initial Aladhan sync skipped", it) }
                    }
                    runCatching { AutoQadaJobService.reconcileExpiredPrayers(appContext) }
                        .onFailure { Log.w("MainViewModel", "Initial Auto-Qada skipped", it) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Startup initialization failed", e)
                _startupState.value = StartupState.Error(
                    message = e.localizedMessage ?: e::class.java.simpleName,
                    stackSummary = e.stackTraceToString().lines().take(10).joinToString("\n")
                )
            }
        }
    }

    private fun buildUiStateFlow(localDao: SalahTrackDao): Flow<SalahTrackUiState> {
        val coreDataFlow = combine(
            localDao.observeUserProfile(),
            localDao.observePrayerSettings(),
            localDao.observeAllPrayerRecords(),
            localDao.observeRakatTemplates(),
            localDao.observeAmalTargets()
        ) { profile, settings, allPrayers, templates, amalTargets ->
            CoreBundle(profile, settings, allPrayers, templates, amalTargets)
        }

        val secondaryDataFlow = combine(
            localDao.observeAllAmalRecords(),
            localDao.observeQadaRecords(),
            localDao.observeQadaLogs(),
            localDao.observeNotificationSettings(),
            localDao.observeAllDiaryEntries()
        ) { allAmals, qadas, qadaLogs, notifSettings, diaries ->
            SecondaryBundle(allAmals, qadas, qadaLogs, notifSettings, diaries)
        }

        val extendedDataFlow = combine(
            localDao.observeQadaDebtItems(),
            localDao.observePrayerAuditLogs(),
            localDao.observeExcusedPeriods(),
            localDao.observeTasbihStates()
        ) { debtItems, auditLogs, excused, tasbih ->
            ExtendedBundle(debtItems, auditLogs, excused, tasbih)
        }

        val auxDataFlow = combine(
            localDao.observeAiChatHistory(),
            localDao.observeBackupMetadata(),
            _nowMillis,
            _isSeeded
        ) { chat, backups, now, seeded ->
            AuxBundle(chat, backups, now, seeded)
        }

        return combine(
            coreDataFlow,
            secondaryDataFlow,
            extendedDataFlow,
            auxDataFlow
        ) { core, sec, ext, aux ->
            val profile = core.profile ?: UserProfileEntity()
            val settings = core.settings ?: PrayerSettingsEntity()
            val now = aux.nowMillis
            val todayKey = PrayerTimeEngine.dateKeyFor(now, settings.timezoneId)
            val tomorrowKey = PrayerTimeEngine.dateKeyFor(now + 86_400_000L, settings.timezoneId)

            val todaySchedule = PrayerTimeEngine.calculateForDate(todayKey, settings)
            val tomorrowSchedule = PrayerTimeEngine.calculateForDate(tomorrowKey, settings)
            val next = PrayerTimeEngine.nextPrayer(now, todaySchedule, tomorrowSchedule)
            val hijri = HijriCalendarHelper.fromMillis(now, settings.timezoneId)

            val todayPrayers = core.allPrayers.filter { it.dateKey == todayKey }
            val todaySummary = AnalyticsCalculator.calculateDailySummary(todayKey, todayPrayers)
            val todayAmals = sec.allAmals.filter { it.dateKey == todayKey }
            val totalQadaDone = sec.qadas.sumOf { it.completedCount }
            val analytics = AnalyticsCalculator.buildOverview(
                todayDateKey = todayKey,
                timezoneId = settings.timezoneId,
                allRecords = core.allPrayers,
                amalTargets = core.amalTargets,
                amalRecords = sec.allAmals,
                totalQadaCompleted = totalQadaDone
            )

            SalahTrackUiState(
                isReady = aux.isSeeded && core.profile != null,
                profile = profile,
                prayerSettings = settings,
                todayDateKey = todayKey,
                hijriDate = hijri,
                todaySchedule = todaySchedule,
                tomorrowSchedule = tomorrowSchedule,
                nextPrayer = next,
                nowMillis = now,
                todayRecords = todayPrayers,
                allPrayerRecords = core.allPrayers,
                todaySummary = todaySummary,
                rakatTemplates = core.templates,
                amalTargets = core.amalTargets,
                todayAmalRecords = todayAmals,
                allAmalRecords = sec.allAmals,
                qadaRecords = sec.qadas,
                qadaLogs = sec.qadaLogs,
                qadaDebtItems = ext.debtItems,
                prayerAuditLogs = ext.auditLogs,
                excusedPeriods = ext.excusedPeriods,
                tasbihStates = ext.tasbihStates,
                canUndoPrayer = ext.auditLogs.isNotEmpty(),
                notificationSettings = sec.notifSettings,
                diaryEntries = sec.diaries,
                chatHistory = aux.chat,
                backupHistory = aux.backups,
                analytics = analytics
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SalahTrackUiState> = _dbSession
        .flatMapLatest { session ->
            val currentDao = activeDao
            if (session <= 0 || currentDao == null) {
                flowOf(SalahTrackUiState())
            } else {
                buildUiStateFlow(currentDao)
            }
        }
        .catch { err ->
            Log.e("MainViewModel", "Error in uiState stream", err)
            _startupState.value = StartupState.Error(
                message = err.localizedMessage ?: "Failed to read local data",
                stackSummary = err.stackTraceToString().lines().take(10).joinToString("\n")
            )
            emit(SalahTrackUiState())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SalahTrackUiState()
        )

    private val dao: SalahTrackDao
        get() = requireDao()

    fun clearFeedback() {
        _statusFeedback.value = null
    }

    fun showFeedback(msg: String) {
        _statusFeedback.value = msg
    }

    fun reconcileAutoQadaNow() {
        if (_startupState.value != StartupState.Ready || !_isSeeded.value) return
        viewModelScope.launch {
            AutoQadaJobService.reconcileExpiredPrayers(appContext)
        }
    }

    fun unlockApp() {
        _isAppUnlocked.value = true
    }

    fun lockAppIfEnabled() {
        if (uiState.value.profile.appLockEnabled && AppLockManager.hasPinConfigured(appContext)) {
            _isAppUnlocked.value = false
        }
    }

    // --- Onboarding & Profile ---
    fun completeOnboarding(
        name: String,
        cityPreset: CityPreset?,
        language: AppLanguage,
        calcMethod: CalculationMethod,
        asrMethod: AsrMethod,
        notificationsEnabled: Boolean
    ) {
        viewModelScope.launch {
            val current = dao.getUserProfileOnce() ?: UserProfileEntity()
            val currentSettings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
            val updatedSettings = currentSettings.copy(
                cityName = cityPreset?.nameEn ?: currentSettings.cityName,
                countryName = cityPreset?.countryEn ?: currentSettings.countryName,
                latitude = cityPreset?.latitude ?: currentSettings.latitude,
                longitude = cityPreset?.longitude ?: currentSettings.longitude,
                timezoneId = cityPreset?.timezoneId ?: currentSettings.timezoneId,
                calculationMethod = calcMethod.name,
                asrMethod = asrMethod.name,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertPrayerSettings(updatedSettings)
            val todayKey = PrayerTimeEngine.dateKeyFor(System.currentTimeMillis(), updatedSettings.timezoneId)
            dao.upsertUserProfile(
                current.copy(
                    displayName = name.trim().ifBlank { current.displayName },
                    city = updatedSettings.cityName,
                    country = updatedSettings.countryName,
                    timezoneId = updatedSettings.timezoneId,
                    language = language.name,
                    trackingStartDateKey = current.trackingStartDateKey.ifBlank { todayKey },
                    onboardingCompleted = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
            Waqt.fardEntries.forEach { w ->
                val curNotif = dao.getNotificationSettingsOnce().firstOrNull { it.waqt == w.name }
                    ?: NotificationSettingsEntity(waqt = w.name)
                dao.upsertNotificationSetting(curNotif.copy(enabled = notificationsEnabled))
            }
            recalculateAndScheduleInternal()
            PrayerWidgetProvider.refreshAll(appContext)
        }
    }

    fun updateProfilePreferences(
        displayName: String? = null,
        language: AppLanguage? = null,
        themeMode: ThemeMode? = null,
        fontScale: Float? = null,
        shareAnalyticsWithAi: Boolean? = null,
        autoBackupEnabled: Boolean? = null,
        ramadanModeEnabled: Boolean? = null,
        aladhanSyncEnabled: Boolean? = null,
        aiActionModeDefault: Boolean? = null,
        aiModelTier: AiModelTier? = null,
        qadaDailyGoal: Int? = null
    ) {
        viewModelScope.launch {
            val cur = dao.getUserProfileOnce() ?: UserProfileEntity()
            dao.upsertUserProfile(
                cur.copy(
                    displayName = displayName?.trim()?.takeIf { it.isNotBlank() } ?: cur.displayName,
                    language = language?.name ?: cur.language,
                    themeMode = themeMode?.name ?: cur.themeMode,
                    fontScale = fontScale?.coerceIn(0.85f, 1.35f) ?: cur.fontScale,
                    shareAnalyticsWithAi = shareAnalyticsWithAi ?: cur.shareAnalyticsWithAi,
                    autoBackupEnabled = autoBackupEnabled ?: cur.autoBackupEnabled,
                    ramadanModeEnabled = ramadanModeEnabled ?: cur.ramadanModeEnabled,
                    aladhanSyncEnabled = aladhanSyncEnabled ?: cur.aladhanSyncEnabled,
                    aiActionModeDefault = aiActionModeDefault ?: cur.aiActionModeDefault,
                    aiModelTier = aiModelTier?.name ?: cur.aiModelTier,
                    qadaDailyGoal = qadaDailyGoal?.coerceIn(1, 50) ?: cur.qadaDailyGoal,
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (language != null) {
                recalculateAndScheduleInternal()
                PrayerWidgetProvider.refreshAll(appContext)
            }
            if (aladhanSyncEnabled == true) {
                syncAladhanToday(silent = true)
            }
            triggerAutoBackupIfEnabled()
        }
    }

    fun updateSecuritySettings(
        appLockEnabled: Boolean,
        useBiometricLock: Boolean,
        newPin: String? = null
    ) {
        viewModelScope.launch {
            if (!newPin.isNullOrBlank()) {
                AppLockManager.savePin(appContext, newPin)
            } else if (!appLockEnabled) {
                AppLockManager.clearPin(appContext)
            }
            val cur = dao.getUserProfileOnce() ?: UserProfileEntity()
            dao.upsertUserProfile(
                cur.copy(
                    appLockEnabled = appLockEnabled,
                    useBiometricLock = appLockEnabled && useBiometricLock,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _statusFeedback.value = "Security settings saved"
        }
    }

    // --- One-Tap, State Machine & Undo ---
    fun oneTapConfirmPrayer(waqt: Waqt, inJamaat: Boolean) {
        viewModelScope.launch {
            val state = uiState.value
            val dateKey = state.todayDateKey
            val existing = dao.getPrayerRecordOnce(dateKey, waqt.name)
            val template = state.rakatTemplates.firstOrNull { it.waqt == waqt.name }
                ?: RakatTemplateEntity(
                    waqt.name,
                    waqt.defaultFard,
                    waqt.defaultSunnahBefore,
                    waqt.defaultSunnahAfter,
                    waqt.defaultWitr
                )
            val mode = if (inJamaat) PrayerMode.JAMAAT else PrayerMode.ALONE
            val outcome = PrayerStatusStateMachine.transition(
                dateKey = dateKey,
                waqt = waqt,
                existing = existing,
                action = PrayerAction.MarkPrayed(
                    mode = mode,
                    timing = PrayerTiming.ON_TIME,
                    fardRakat = existing?.fardRakat?.takeIf { it > 0 } ?: template.fardRakat,
                    sunnahBefore = existing?.sunnahBefore ?: if (template.trackSunnahBefore) template.sunnahBefore else 0,
                    sunnahAfter = existing?.sunnahAfter ?: if (template.trackSunnahAfter) template.sunnahAfter else 0,
                    naflRakat = existing?.naflRakat ?: 0,
                    witrRakat = existing?.witrRakat ?: if (waqt == Waqt.WITR || template.trackWitr) template.witrRakat else 0,
                    note = existing?.note ?: ""
                )
            )
            val r = outcome.updatedRecord
            dao.upsertPrayerWithRakats(
                dateKey = r.dateKey,
                waqt = waqt,
                status = PrayerStatus.fromNameOrDefault(r.status),
                fardRakat = r.fardRakat,
                sunnahBefore = r.sunnahBefore,
                sunnahAfter = r.sunnahAfter,
                naflRakat = r.naflRakat,
                witrRakat = r.witrRakat,
                inJamaat = r.inJamaat,
                completionTimeMillis = r.completionTimeMillis,
                note = r.note,
                prayerMode = r.prayerMode,
                prayerTiming = r.prayerTiming,
                sunnahChecklistJson = r.sunnahChecklistJson,
                howPrayedNote = r.howPrayedNote,
                auditSource = "MANUAL",
                auditReason = "Quick mark ${mode.name}"
            )
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun saveDetailedPrayerRecord(
        dateKey: String,
        waqt: Waqt,
        status: PrayerStatus,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        completionTimeMillis: Long?,
        note: String,
        prayerMode: PrayerMode = if (inJamaat) PrayerMode.JAMAAT else PrayerMode.ALONE,
        prayerTiming: PrayerTiming = if (status == PrayerStatus.QADA) PrayerTiming.LATE else PrayerTiming.ON_TIME,
        sunnahChecklistJson: String = "",
        howPrayedNote: String = ""
    ) {
        viewModelScope.launch {
            val effectiveJamaat = prayerMode == PrayerMode.JAMAAT || inJamaat || status == PrayerStatus.JAMAAT
            val effectiveMode = if (effectiveJamaat) PrayerMode.JAMAAT else prayerMode
            val effectiveFard = if (status.isAnyCompleted && waqt.isFard) fardRakat.coerceAtLeast(0) else 0
            val effectiveWitr = if (status.isAnyCompleted) witrRakat.coerceAtLeast(0) else 0

            dao.upsertPrayerWithRakats(
                dateKey = dateKey,
                waqt = waqt,
                status = status,
                fardRakat = effectiveFard,
                sunnahBefore = sunnahBefore.coerceAtLeast(0),
                sunnahAfter = sunnahAfter.coerceAtLeast(0),
                naflRakat = naflRakat.coerceAtLeast(0),
                witrRakat = effectiveWitr,
                inJamaat = effectiveJamaat,
                completionTimeMillis = if (status.isAnyCompleted) (completionTimeMillis ?: System.currentTimeMillis()) else null,
                note = note.trim(),
                prayerMode = effectiveMode.name,
                prayerTiming = prayerTiming.name,
                sunnahChecklistJson = sunnahChecklistJson,
                howPrayedNote = howPrayedNote.trim(),
                originalDateKey = if (status == PrayerStatus.QADA || status == PrayerStatus.QADA_AUTO) dateKey else "",
                qadaCompletedAtMillis = if (status == PrayerStatus.QADA) System.currentTimeMillis() else null,
                auditSource = "MANUAL",
                auditReason = "Detailed update ${status.name}"
            )
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun undoLastPrayerChange() {
        viewModelScope.launch {
            val latest = dao.getLatestAuditLogOnce() ?: return@launch
            val waqt = Waqt.fromNameOrNull(latest.waqt) ?: return@launch
            val prev = PrayerStatusStateMachine.restoreSnapshot(latest.previousSnapshotJson)
            if (prev == null) {
                val cur = dao.getPrayerRecordOnce(latest.dateKey, latest.waqt)
                if (cur != null) {
                    dao.deletePrayerRecordById(cur.id)
                }
            } else {
                dao.upsertPrayerWithRakats(
                    dateKey = prev.dateKey,
                    waqt = waqt,
                    status = PrayerStatus.fromNameOrDefault(prev.status),
                    fardRakat = prev.fardRakat,
                    sunnahBefore = prev.sunnahBefore,
                    sunnahAfter = prev.sunnahAfter,
                    naflRakat = prev.naflRakat,
                    witrRakat = prev.witrRakat,
                    inJamaat = prev.inJamaat,
                    completionTimeMillis = prev.completionTimeMillis,
                    note = prev.note,
                    prayerMode = prev.prayerMode,
                    prayerTiming = prev.prayerTiming,
                    sunnahChecklistJson = prev.sunnahChecklistJson,
                    howPrayedNote = prev.howPrayedNote,
                    originalDateKey = prev.originalDateKey,
                    qadaCompletedAtMillis = prev.qadaCompletedAtMillis,
                    auditSource = "UNDO",
                    auditReason = "Undo audit #${latest.id}"
                )
            }
            dao.deleteAuditLogById(latest.id)
            PrayerWidgetProvider.refreshAll(appContext)
            _statusFeedback.value = "Undid change for ${waqt.name} (${latest.dateKey})"
        }
    }

    fun deletePrayerRecord(recordId: Long) {
        viewModelScope.launch {
            dao.deletePrayerRecordById(recordId)
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun updateRakatTemplate(template: RakatTemplateEntity) {
        viewModelScope.launch {
            dao.upsertRakatTemplate(template.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    // --- Location, Aladhan Sync & Prayer Time Settings ---
    fun detectGpsLocation() {
        viewModelScope.launch {
            _isDetectingLocation.value = true
            val result = LocationHelper.detectCurrentLocation(appContext)
            _isDetectingLocation.value = false
            result.onSuccess { loc ->
                val cur = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
                dao.upsertPrayerSettings(
                    cur.copy(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        cityName = loc.cityName,
                        countryName = loc.countryName,
                        timezoneId = loc.timezoneId,
                        useGpsLocation = true,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
                dao.upsertUserProfile(
                    profile.copy(
                        city = loc.cityName,
                        country = loc.countryName,
                        timezoneId = loc.timezoneId,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                recalculateAndScheduleInternal()
                PrayerWidgetProvider.refreshAll(appContext)
                _statusFeedback.value = "Location updated: ${loc.cityName}"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "GPS detection failed."
            }
        }
    }

    fun selectCityPreset(preset: CityPreset) {
        viewModelScope.launch {
            val cur = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
            dao.upsertPrayerSettings(
                cur.copy(
                    latitude = preset.latitude,
                    longitude = preset.longitude,
                    cityName = preset.nameEn,
                    countryName = preset.countryEn,
                    timezoneId = preset.timezoneId,
                    useGpsLocation = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
            val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
            dao.upsertUserProfile(
                profile.copy(
                    city = preset.nameEn,
                    country = preset.countryEn,
                    timezoneId = preset.timezoneId,
                    updatedAt = System.currentTimeMillis()
                )
            )
            recalculateAndScheduleInternal()
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun updatePrayerSettings(updated: PrayerSettingsEntity) {
        viewModelScope.launch {
            dao.upsertPrayerSettings(updated.copy(updatedAt = System.currentTimeMillis()))
            recalculateAndScheduleInternal()
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun updateNotificationSetting(setting: NotificationSettingsEntity) {
        viewModelScope.launch {
            dao.upsertNotificationSetting(setting.copy(updatedAt = System.currentTimeMillis()))
            recalculateAndScheduleInternal()
        }
    }

    fun syncAladhanToday(silent: Boolean = false) {
        viewModelScope.launch {
            _isAladhanSyncing.value = true
            val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
            val todayKey = PrayerTimeEngine.dateKeyFor(System.currentTimeMillis(), settings.timezoneId)
            val res = AladhanApiClient.fetchScheduleForDate(todayKey, settings)
            _isAladhanSyncing.value = false
            res.onSuccess { sched ->
                dao.upsertSchedule(sched)
                val tomorrowKey = PrayerTimeEngine.dateKeyFor(System.currentTimeMillis() + 86_400_000L, settings.timezoneId)
                val tomorrowSched = PrayerTimeEngine.calculateForDate(tomorrowKey, settings)
                val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
                val lang = AppLanguage.fromNameOrDefault(profile.language)
                PrayerNotificationHelper.scheduleAllForTodayAndTomorrow(
                    context = appContext,
                    todaySchedule = sched,
                    tomorrowSchedule = tomorrowSched,
                    settings = dao.getNotificationSettingsOnce(),
                    language = lang
                )
                PrayerWidgetProvider.refreshAll(appContext)
                if (!silent) _statusFeedback.value = "Aladhan prayer timings synced"
            }.onFailure { err ->
                if (!silent) _statusFeedback.value = "Offline fallback active (${err.localizedMessage ?: "No network"})"
            }
        }
    }

    private suspend fun recalculateAndScheduleInternal() {
        val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
        val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
        val lang = AppLanguage.fromNameOrDefault(profile.language)
        val now = System.currentTimeMillis()
        val todayKey = PrayerTimeEngine.dateKeyFor(now, settings.timezoneId)
        val tomorrowKey = PrayerTimeEngine.dateKeyFor(now + 86_400_000L, settings.timezoneId)
        val todaySchedule = PrayerTimeEngine.calculateForDate(todayKey, settings)
        val tomorrowSchedule = PrayerTimeEngine.calculateForDate(tomorrowKey, settings)
        dao.upsertSchedule(todaySchedule)
        dao.upsertSchedule(tomorrowSchedule)
        val notifSettings = dao.getNotificationSettingsOnce()
        PrayerNotificationHelper.scheduleAllForTodayAndTomorrow(
            context = appContext,
            todaySchedule = todaySchedule,
            tomorrowSchedule = tomorrowSchedule,
            settings = notifSettings,
            language = lang
        )
    }

    // --- Daily Amal Tracker ---
    fun incrementAmal(target: AmalTargetEntity, delta: Int) {
        viewModelScope.launch {
            val dateKey = uiState.value.todayDateKey
            val existing = dao.getAmalRecordOnce(dateKey, target.id)
            val newCount = ((existing?.completedCount ?: 0) + delta).coerceAtLeast(0)
            val completed = newCount >= target.dailyTarget
            dao.upsertAmalRecord(
                AmalRecordEntity(
                    id = existing?.id ?: 0L,
                    dateKey = dateKey,
                    targetId = target.id,
                    completedCount = newCount,
                    targetCount = target.dailyTarget,
                    completed = completed,
                    note = existing?.note ?: "",
                    updatedAt = System.currentTimeMillis()
                )
            )
            triggerAutoBackupIfEnabled()
        }
    }

    fun toggleAmalComplete(target: AmalTargetEntity) {
        viewModelScope.launch {
            val dateKey = uiState.value.todayDateKey
            val existing = dao.getAmalRecordOnce(dateKey, target.id)
            val currentlyDone = existing?.completed == true
            val newCount = if (currentlyDone) 0 else target.dailyTarget
            dao.upsertAmalRecord(
                AmalRecordEntity(
                    id = existing?.id ?: 0L,
                    dateKey = dateKey,
                    targetId = target.id,
                    completedCount = newCount,
                    targetCount = target.dailyTarget,
                    completed = !currentlyDone,
                    note = existing?.note ?: "",
                    updatedAt = System.currentTimeMillis()
                )
            )
            triggerAutoBackupIfEnabled()
        }
    }

    fun toggleAmalTargetActive(target: AmalTargetEntity, active: Boolean) {
        viewModelScope.launch {
            dao.upsertAmalTarget(target.copy(active = active, updatedAt = System.currentTimeMillis()))
            triggerAutoBackupIfEnabled()
        }
    }

    fun updateAmalTargetValue(target: AmalTargetEntity, newDailyTarget: Int) {
        viewModelScope.launch {
            dao.upsertAmalTarget(target.copy(dailyTarget = newDailyTarget.coerceIn(1, 100000), updatedAt = System.currentTimeMillis()))
            triggerAutoBackupIfEnabled()
        }
    }

    fun addCustomAmal(title: String, dailyTarget: Int, unit: String) {
        viewModelScope.launch {
            val clean = title.trim()
            if (clean.isBlank()) return@launch
            val id = "custom_${UUID.randomUUID().toString().take(8)}"
            dao.upsertAmalTarget(
                AmalTargetEntity(
                    id = id,
                    titleEn = clean,
                    titleBn = clean,
                    category = "CUSTOM",
                    dailyTarget = dailyTarget.coerceIn(1, 100000),
                    unitEn = unit.trim().ifBlank { "times" },
                    unitBn = unit.trim().ifBlank { "বার" },
                    active = true,
                    custom = true,
                    sortOrder = 100,
                    updatedAt = System.currentTimeMillis()
                )
            )
            triggerAutoBackupIfEnabled()
        }
    }

    fun deleteCustomAmal(targetId: String) {
        viewModelScope.launch {
            dao.deleteCustomAmalTarget(targetId)
        }
    }

    // --- Smart Qada & Excused Periods Management ---
    fun updateQadaPlan(waqt: Waqt, remainingCount: Int, dailyPlanTarget: Int, note: String) {
        viewModelScope.launch {
            val existing = dao.getQadaRecordsOnce().firstOrNull { it.waqt == waqt.name }
                ?: QadaRecordEntity(waqt = waqt.name)
            dao.upsertQadaRecord(
                existing.copy(
                    remainingCount = remainingCount.coerceAtLeast(0),
                    dailyPlanTarget = dailyPlanTarget.coerceIn(0, 100),
                    note = note.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            triggerAutoBackupIfEnabled()
        }
    }

    fun logQadaPrayed(waqt: Waqt, count: Int = 1, note: String = "") {
        viewModelScope.launch {
            val state = uiState.value
            dao.logQadaCompleted(state.todayDateKey, waqt, count, note)
            // Also settle oldest pending itemized debt for that waqt if any exists
            val pending = state.qadaDebtItems
                .filter { it.waqt == waqt.name && it.status == QadaItemStatus.PENDING.name }
                .sortedBy { it.originalDateKey }
                .take(count)
            val now = System.currentTimeMillis()
            pending.forEach { item ->
                dao.updateQadaDebtItem(
                    item.copy(
                        status = QadaItemStatus.COMPLETED.name,
                        qadaMode = PrayerMode.ALONE.name,
                        completedAtMillis = now
                    )
                )
                val dayRec = dao.getPrayerRecordOnce(item.originalDateKey, item.waqt)
                if (dayRec != null && dayRec.status == PrayerStatus.QADA_AUTO.name) {
                    dao.upsertPrayerWithRakats(
                        dateKey = item.originalDateKey,
                        waqt = waqt,
                        status = PrayerStatus.QADA,
                        fardRakat = waqt.defaultFard,
                        sunnahBefore = 0,
                        sunnahAfter = 0,
                        naflRakat = 0,
                        witrRakat = if (waqt == Waqt.WITR) waqt.defaultWitr else 0,
                        inJamaat = false,
                        completionTimeMillis = now,
                        note = note,
                        prayerMode = PrayerMode.ALONE.name,
                        prayerTiming = PrayerTiming.LATE.name,
                        originalDateKey = item.originalDateKey,
                        qadaCompletedAtMillis = now,
                        auditSource = "MANUAL",
                        auditReason = "Settled Qada debt"
                    )
                }
            }
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun completeQadaDebtItem(item: QadaDebtItemEntity, mode: PrayerMode) {
        viewModelScope.launch {
            val waqt = Waqt.fromNameOrNull(item.waqt) ?: return@launch
            val now = System.currentTimeMillis()
            val todayKey = uiState.value.todayDateKey
            dao.updateQadaDebtItem(
                item.copy(
                    status = QadaItemStatus.COMPLETED.name,
                    qadaMode = mode.name,
                    completedAtMillis = now
                )
            )
            dao.logQadaCompleted(todayKey, waqt, 1, "${item.originalDateKey} (${mode.name})")
            val dayRec = dao.getPrayerRecordOnce(item.originalDateKey, item.waqt)
            if (dayRec != null && dayRec.status == PrayerStatus.QADA_AUTO.name) {
                dao.upsertPrayerWithRakats(
                    dateKey = item.originalDateKey,
                    waqt = waqt,
                    status = PrayerStatus.QADA,
                    fardRakat = waqt.defaultFard,
                    sunnahBefore = 0,
                    sunnahAfter = 0,
                    naflRakat = 0,
                    witrRakat = if (waqt == Waqt.WITR) waqt.defaultWitr else 0,
                    inJamaat = mode == PrayerMode.JAMAAT,
                    completionTimeMillis = now,
                    note = item.note,
                    prayerMode = mode.name,
                    prayerTiming = PrayerTiming.LATE.name,
                    originalDateKey = item.originalDateKey,
                    qadaCompletedAtMillis = now,
                    auditSource = "MANUAL",
                    auditReason = "Made up Qada from ${item.originalDateKey}"
                )
            }
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
        }
    }

    fun addBulkQada(waqt: Waqt, count: Int, note: String = "") {
        val safeCount = count.coerceIn(1, 50000)
        viewModelScope.launch {
            dao.incrementQadaRemaining(waqt, safeCount)
            if (safeCount <= 10) {
                val todayKey = uiState.value.todayDateKey
                repeat(safeCount) {
                    dao.insertQadaDebtItem(
                        QadaDebtItemEntity(
                            originalDateKey = todayKey,
                            waqt = waqt.name,
                            source = QadaItemSource.BULK_ESTIMATED.name,
                            status = QadaItemStatus.PENDING.name,
                            note = note.trim()
                        )
                    )
                }
            }
            _statusFeedback.value = "Added $safeCount ${waqt.name} Qada"
            triggerAutoBackupIfEnabled()
        }
    }

    fun applyPubertyQadaEstimate(estimate: PubertyQadaEstimate) {
        viewModelScope.launch {
            estimate.perWaqtCount.forEach { (waqt, count) ->
                if (count > 0) {
                    dao.incrementQadaRemaining(waqt, count)
                }
            }
            _statusFeedback.value = "Added ${estimate.totalPrayers} estimated Qada prayers"
            triggerAutoBackupIfEnabled()
        }
    }

    fun addExcusedPeriod(startDateKey: String, endDateKey: String, type: ExcuseType, note: String) {
        viewModelScope.launch {
            val cleanStart = startDateKey.trim()
            val cleanEnd = endDateKey.trim()
            if (cleanStart.length != 10 || cleanEnd.length != 10 || cleanStart > cleanEnd) {
                _statusFeedback.value = "Invalid date range (use YYYY-MM-DD)"
                return@launch
            }
            dao.upsertExcusedPeriod(
                ExcusedPeriodEntity(
                    startDateKey = cleanStart,
                    endDateKey = cleanEnd,
                    type = type.name,
                    note = note.trim(),
                    isActive = true
                )
            )
            // Mark any existing NOT_PRAYED or QADA_AUTO records in the excused range as NOT_APPLICABLE
            val tz = PrayerTimeEngine.safeTimeZone(uiState.value.prayerSettings.timezoneId)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = tz
            }
            val startD = runCatching { sdf.parse(cleanStart) }.getOrNull()
            val endD = runCatching { sdf.parse(cleanEnd) }.getOrNull()
            if (startD != null && endD != null) {
                val cal = Calendar.getInstance(tz).apply { time = startD }
                var guard = 0
                while (!cal.time.after(endD) && guard < 120) {
                    val dk = sdf.format(cal.time)
                    for (w in Waqt.entries) {
                        val existing = dao.getPrayerRecordOnce(dk, w.name)
                        val st = existing?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
                        if (st == PrayerStatus.NOT_PRAYED || st == PrayerStatus.QADA_AUTO) {
                            dao.upsertPrayerWithRakats(
                                dateKey = dk,
                                waqt = w,
                                status = PrayerStatus.NOT_APPLICABLE,
                                fardRakat = 0,
                                sunnahBefore = 0,
                                sunnahAfter = 0,
                                naflRakat = 0,
                                witrRakat = 0,
                                inJamaat = false,
                                completionTimeMillis = null,
                                note = type.name,
                                howPrayedNote = type.name,
                                auditSource = "MANUAL",
                                auditReason = "Excused (${type.name})"
                            )
                        }
                    }
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    guard++
                }
            }
            PrayerWidgetProvider.refreshAll(appContext)
            _statusFeedback.value = "Excused period saved"
            triggerAutoBackupIfEnabled()
        }
    }

    fun deleteExcusedPeriod(id: Long) {
        viewModelScope.launch {
            dao.deleteExcusedPeriodById(id)
        }
    }

    // --- Tasbih ---
    fun incrementTasbih(state: TasbihStateEntity) {
        viewModelScope.launch {
            val nextCount = if (state.count + 1 > state.target) 1 else state.count + 1
            dao.upsertTasbihState(
                state.copy(
                    count = nextCount,
                    totalLifetime = state.totalLifetime + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateTasbihTarget(state: TasbihStateEntity, newTarget: Int) {
        viewModelScope.launch {
            dao.upsertTasbihState(
                state.copy(
                    target = newTarget.coerceIn(1, 10000),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetTasbih(state: TasbihStateEntity) {
        viewModelScope.launch {
            dao.upsertTasbihState(
                state.copy(
                    count = 0,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Diary & Ramadan ---
    fun saveDiaryEntry(
        dateKey: String,
        goodDeed: String,
        improvementGoal: String,
        lessonLearned: String,
        ramadanFasted: Boolean,
        taraweehRakat: Int,
        quranJuz: Int
    ) {
        viewModelScope.launch {
            val existing = dao.getDiaryEntryOnce(dateKey)
            dao.upsertDiaryEntry(
                DiaryEntryEntity(
                    id = existing?.id ?: 0L,
                    dateKey = dateKey,
                    goodDeed = goodDeed.trim(),
                    improvementGoal = improvementGoal.trim(),
                    lessonLearned = lessonLearned.trim(),
                    ramadanFasted = ramadanFasted,
                    taraweehRakat = taraweehRakat.coerceIn(0, 40),
                    quranJuz = quranJuz.coerceIn(0, 30),
                    updatedAt = System.currentTimeMillis()
                )
            )
            _statusFeedback.value = "Saved"
            triggerAutoBackupIfEnabled()
        }
    }

    // --- Gemini AI Agent + Chat + Weekly Insight ---
    fun sendAiMessage(
        userText: String,
        agentMode: AiAgentMode = AiAgentMode.AGENT
    ) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            dao.insertAiChatMessage(AiChatHistoryEntity(role = "USER", message = trimmed))
            _aiState.value = AiUiState.Loading

            try {
                val state = uiState.value
                val lang = AppLanguage.fromNameOrDefault(state.profile.language)
                val tier = AiModelTier.entries.firstOrNull { it.name == state.profile.aiModelTier }
                    ?: AiModelTier.BALANCED

                val proposedPlan = if (agentMode == AiAgentMode.AGENT) {
                    aiRepository.detectAgentTools(trimmed, preferredTier = tier)
                } else null

                val contextSummary = if (state.profile.shareAnalyticsWithAi) {
                    buildUserStatsPromptContext(state)
                } else {
                    "User disabled sharing personal worship stats with AI. Do not guess personal statistics."
                }

                val actionNote = if (proposedPlan != null && proposedPlan.tools.isNotEmpty()) {
                    "\n[System note: Parsed ${proposedPlan.tools.size} action tool(s): ${proposedPlan.toJsonString()}. A confirmation card will appear below your reply—explain what will happen gently and invite the user to tap Confirm.]"
                } else ""

                val recentHistory = state.chatHistory.takeLast(10).map { msg ->
                    content(if (msg.role == "USER") "user" else "model") {
                        text(msg.message)
                    }
                }

                val enrichedPrompt = """
                    Mode: ${agentMode.name}
                    User Language Preference: ${if (lang == AppLanguage.BN) "Bengali" else "English"}
                    Today Date: ${state.todayDateKey} (${state.hijriDate.formatted(lang == AppLanguage.BN)})
                    $contextSummary
                    $actionNote

                    User Question/Command: $trimmed
                """.trimIndent()

                val reply = aiRepository.streamChatResponse(
                    history = recentHistory,
                    userPromptWithContext = enrichedPrompt,
                    preferredTier = tier,
                    onPartialText = { partial ->
                        _aiState.value = AiUiState.Streaming(partial)
                    }
                )

                dao.insertAiChatMessage(
                    AiChatHistoryEntity(
                        role = "ASSISTANT",
                        message = reply,
                        proposedActionJson = proposedPlan?.toJsonString()
                    )
                )
                _aiState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "AI chat timed out", e)
                _aiState.value = AiUiState.Error("Request timed out. Please check your internet connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "AI chat error", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI Assistant error occurred.")
            }
        }
    }

    fun confirmAgentPlan(chatMessageId: Long, plan: ProposedAgentPlan) {
        viewModelScope.launch {
            val state = uiState.value
            val tz = PrayerTimeEngine.safeTimeZone(state.prayerSettings.timezoneId)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = tz
            }

            fun resolveDateKey(offsetDays: Int): String {
                val cal = Calendar.getInstance(tz).apply {
                    time = runCatching { sdf.parse(state.todayDateKey) }.getOrNull() ?: Date()
                    add(Calendar.DAY_OF_YEAR, offsetDays)
                }
                return sdf.format(cal.time)
            }

            var appliedCount = 0
            for (tool in plan.tools) {
                when (tool) {
                    is AgentToolCall.MarkPrayer -> {
                        val dk = resolveDateKey(tool.dateOffsetDays)
                        val tmpl = state.rakatTemplates.firstOrNull { it.waqt == tool.waqt.name }
                            ?: RakatTemplateEntity(
                                tool.waqt.name,
                                tool.waqt.defaultFard,
                                tool.waqt.defaultSunnahBefore,
                                tool.waqt.defaultSunnahAfter,
                                tool.waqt.defaultWitr
                            )
                        val st = if (tool.mode == PrayerMode.JAMAAT) PrayerStatus.JAMAAT else PrayerStatus.INDIVIDUAL
                        dao.upsertPrayerWithRakats(
                            dateKey = dk,
                            waqt = tool.waqt,
                            status = st,
                            fardRakat = tmpl.fardRakat,
                            sunnahBefore = if (tmpl.trackSunnahBefore) tmpl.sunnahBefore else 0,
                            sunnahAfter = if (tmpl.trackSunnahAfter) tmpl.sunnahAfter else 0,
                            naflRakat = 0,
                            witrRakat = if (tool.waqt == Waqt.WITR || tmpl.trackWitr) tmpl.witrRakat else 0,
                            inJamaat = tool.mode == PrayerMode.JAMAAT,
                            completionTimeMillis = System.currentTimeMillis(),
                            note = tool.note.ifBlank { "Confirmed via Salah AI Agent" },
                            prayerMode = tool.mode.name,
                            prayerTiming = PrayerTiming.ON_TIME.name,
                            auditSource = "AI_AGENT",
                            auditReason = "AI batch mark_prayer"
                        )
                        appliedCount++
                    }
                    is AgentToolCall.CompleteQaza -> {
                        dao.logQadaCompleted(state.todayDateKey, tool.waqt, tool.count, "AI Agent (${tool.mode.name})")
                        appliedCount++
                    }
                    is AgentToolCall.AddQaza -> {
                        dao.incrementQadaRemaining(tool.waqt, tool.count)
                        appliedCount++
                    }
                    is AgentToolCall.ToggleAmal -> {
                        val q = tool.titleQuery.lowercase()
                        val match = state.amalTargets.firstOrNull { t ->
                            t.titleEn.lowercase().contains(q) ||
                                t.titleBn.lowercase().contains(q) ||
                                t.id.lowercase().contains(q)
                        }
                        if (match != null) {
                            val existing = dao.getAmalRecordOnce(state.todayDateKey, match.id)
                            val nextVal = ((existing?.completedCount ?: 0) + tool.count).coerceAtLeast(1)
                            dao.upsertAmalRecord(
                                AmalRecordEntity(
                                    id = existing?.id ?: 0L,
                                    dateKey = state.todayDateKey,
                                    targetId = match.id,
                                    completedCount = nextVal,
                                    targetCount = match.dailyTarget,
                                    completed = nextVal >= match.dailyTarget,
                                    note = existing?.note ?: "",
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        } else {
                            val id = "custom_${UUID.randomUUID().toString().take(8)}"
                            dao.upsertAmalTarget(
                                AmalTargetEntity(
                                    id = id,
                                    titleEn = tool.titleQuery,
                                    titleBn = tool.titleQuery,
                                    category = "CUSTOM",
                                    dailyTarget = tool.count.coerceAtLeast(1),
                                    unitEn = "times",
                                    unitBn = "বার",
                                    active = true,
                                    custom = true
                                )
                            )
                            dao.upsertAmalRecord(
                                AmalRecordEntity(
                                    dateKey = state.todayDateKey,
                                    targetId = id,
                                    completedCount = tool.count,
                                    targetCount = tool.count,
                                    completed = true
                                )
                            )
                        }
                        appliedCount++
                    }
                    is AgentToolCall.AddCustomAmal -> {
                        val id = "custom_${UUID.randomUUID().toString().take(8)}"
                        dao.upsertAmalTarget(
                            AmalTargetEntity(
                                id = id,
                                titleEn = tool.title,
                                titleBn = tool.title,
                                category = "CUSTOM",
                                dailyTarget = tool.dailyTarget,
                                unitEn = tool.unit,
                                unitBn = tool.unit,
                                active = true,
                                custom = true
                            )
                        )
                        appliedCount++
                    }
                    is AgentToolCall.AddNote -> {
                        val dk = resolveDateKey(tool.dateOffsetDays)
                        if (tool.waqt != null) {
                            val existing = dao.getPrayerRecordOnce(dk, tool.waqt.name)
                            if (existing != null) {
                                dao.insertOrReplacePrayerRecord(
                                    existing.copy(
                                        note = listOf(existing.note, tool.note).filter { it.isNotBlank() }.joinToString(" | "),
                                        updatedAt = System.currentTimeMillis()
                                    )
                                )
                            }
                        } else {
                            val diary = dao.getDiaryEntryOnce(dk)
                            dao.upsertDiaryEntry(
                                (diary ?: DiaryEntryEntity(dateKey = dk)).copy(
                                    lessonLearned = listOf(diary?.lessonLearned.orEmpty(), tool.note).filter { it.isNotBlank() }.joinToString(" | "),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                        appliedCount++
                    }
                    is AgentToolCall.GetSummary -> Unit
                }
            }
            dao.markAiActionApplied(chatMessageId)
            PrayerWidgetProvider.refreshAll(appContext)
            triggerAutoBackupIfEnabled()
            _statusFeedback.value = "Applied $appliedCount action(s)"
        }
    }

    fun deleteAiMessage(id: Long) {
        viewModelScope.launch { dao.deleteAiChatMessage(id) }
    }

    fun clearAiChatHistory() {
        viewModelScope.launch {
            dao.clearAiChatHistory()
            _aiState.value = AiUiState.Idle
        }
    }

    fun fetchDailyMotivation() {
        viewModelScope.launch {
            try {
                val state = uiState.value
                val lang = AppLanguage.fromNameOrDefault(state.profile.language)
                val tier = AiModelTier.entries.firstOrNull { it.name == state.profile.aiModelTier }
                    ?: AiModelTier.BALANCED
                val summary = if (state.profile.shareAnalyticsWithAi) {
                    "Today: ${state.todaySummary.fardPrayedCount}/5 Fard, Current streak: ${state.analytics?.streaks?.currentStreakDays ?: 0} days."
                } else {
                    "General Islamic motivation."
                }
                _dailyMotivation.value = aiRepository.generateDailyMotivation(lang, summary, tier)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("MainViewModel", "Daily motivation error: ${e.message}")
            }
        }
    }

    fun fetchWeeklyAiInsight() {
        viewModelScope.launch {
            try {
                val state = uiState.value
                val lang = AppLanguage.fromNameOrDefault(state.profile.language)
                val tier = AiModelTier.entries.firstOrNull { it.name == state.profile.aiModelTier }
                    ?: AiModelTier.BALANCED
                val ctx = buildUserStatsPromptContext(state)
                _weeklyInsight.value = aiRepository.generateWeeklyGentleInsight(lang, ctx, tier)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusFeedback.value = e.localizedMessage ?: "Unable to load weekly insight."
            }
        }
    }

    private fun buildUserStatsPromptContext(state: SalahTrackUiState): String {
        val ov = state.analytics
        val tz = PrayerTimeEngine.safeTimeZone(state.prayerSettings.timezoneId)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = tz
        }
        val calYest = Calendar.getInstance(tz).apply {
            time = runCatching { sdf.parse(state.todayDateKey) }.getOrNull() ?: Date()
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayKey = sdf.format(calYest.time)
        val yesterdaySummary = AnalyticsCalculator.calculateDailySummary(yesterdayKey, state.allPrayerRecords)
        val weeklyTotalPrayed = ov?.weeklyPoints?.sumOf { it.fardCompleted } ?: 0
        val pendingQada = state.qadaRecords.sumOf { it.remainingCount }
        val avgFardRakatPerDay = if (ov != null) {
            val last7Recs = state.allPrayerRecords.filter { rec ->
                ov.weeklyPoints.any { it.dateKey == rec.dateKey } && PrayerStatus.fromNameOrDefault(rec.status).isPrayedAsFard
            }
            String.format(Locale.US, "%.1f", last7Recs.sumOf { it.fardRakat } / 7.0)
        } else "0.0"

        return """
            [VERIFIED USER WORSHIP DATA - DO NOT FABRICATE BEYOND THIS]
            Today (${state.todayDateKey}): ${state.todaySummary.fardPrayedCount}/5 Fard prayed, ${state.todaySummary.fardRakatPrayed} Fard rakat, Jamaat: ${state.todaySummary.jamaatCount}, Witr done: ${state.todaySummary.witrCompleted}, Sunnah/Nafl: ${state.todaySummary.sunnahAndNaflRakat} rakat.
            Yesterday ($yesterdayKey): ${yesterdaySummary.fardPrayedCount}/5 Fard prayed, ${yesterdaySummary.fardRakatPrayed} Fard rakat, Jamaat: ${yesterdaySummary.jamaatCount}.
            Last 7 Days Fard Prayers: $weeklyTotalPrayed / 35. Avg Fard Rakat/day: $avgFardRakatPerDay.
            This Month Completion: ${ov?.monthlyCompletionRate ?: 0}% (${ov?.monthlyFardPrayers ?: 0} Fard prayers, Jamaat rate: ${ov?.jamaatPercentage ?: 0}%).
            Previous Month Completion: ${ov?.previousMonthCompletionRate ?: 0}%.
            Pending Qada Backlog: $pendingQada prayers.
            Most Consistent Waqt (30d): ${ov?.mostConsistentWaqt?.name ?: "None yet"}.
            Most Missed Waqt (30d): ${ov?.mostMissedWaqt?.name ?: "N/A"}.
            Current Streak: ${ov?.streaks?.currentStreakDays ?: 0} days (Best: ${ov?.streaks?.personalBestDays ?: 0} days).
            Today's Daily Amal Completion: ${ov?.amalCompletionRateToday ?: 0}%.
        """.trimIndent()
    }

    // --- Cloud Backup, Restore, JSON/CSV Import & Export ---
    private fun triggerAutoBackupIfEnabled() {
        viewModelScope.launch {
            runCatching {
                val profile = dao.getUserProfileOnce()
                if (profile?.autoBackupEnabled == true && GoogleAuthManager.currentUserOrNull() != null) {
                    getBackupRepository().backupAllToCloud("AUTOMATIC")
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                Log.w("MainViewModel", "Auto-backup skipped: ${err.message}")
            }
        }
    }

    fun backupNow() {
        viewModelScope.launch {
            _isBusyCloud.value = true
            val res = runCatching {
                getBackupRepository().backupAllToCloud("MANUAL")
            }.getOrElse { Result.failure(it) }
            _isBusyCloud.value = false
            res.onSuccess { summary ->
                _statusFeedback.value = "Backup complete (${summary.recordCount} items)"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Cloud backup failed."
            }
        }
    }

    fun restoreFromCloud(mode: ConflictResolutionMode) {
        viewModelScope.launch {
            _isBusyCloud.value = true
            val res = runCatching {
                getBackupRepository().restoreFromCloud(mode)
            }.getOrElse { Result.failure(it) }
            _isBusyCloud.value = false
            res.onSuccess { summary ->
                recalculateAndScheduleInternal()
                PrayerWidgetProvider.refreshAll(appContext)
                _statusFeedback.value = "Restored ${summary.recordCount} items"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Restore failed."
            }
        }
    }

    fun deleteCloudBackupData() {
        viewModelScope.launch {
            _isBusyCloud.value = true
            val res = runCatching {
                getBackupRepository().deleteAllCloudData()
            }.getOrElse { Result.failure(it) }
            _isBusyCloud.value = false
            res.onSuccess {
                _statusFeedback.value = "Cloud backup deleted"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Failed to delete cloud data."
            }
        }
    }

    fun clearLocalData() {
        viewModelScope.launch {
            dao.clearAllUserTrackingData()
            PrayerWidgetProvider.refreshAll(appContext)
            _statusFeedback.value = "Local tracking data cleared"
        }
    }

    fun exportCsvReport(onReady: (Uri) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val res = ReportExporter.exportCsv(
                appContext,
                state.allPrayerRecords,
                state.allAmalRecords,
                state.amalTargets,
                state.qadaRecords
            )
            res.onSuccess(onReady).onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "CSV export failed."
            }
        }
    }

    fun exportPdfReport(onReady: (Uri) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val res = ReportExporter.exportPdf(
                appContext,
                state.profile,
                state.allPrayerRecords,
                state.qadaRecords
            )
            res.onSuccess(onReady).onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "PDF export failed."
            }
        }
    }

    fun exportJsonBackup(onReady: (Uri) -> Unit) {
        viewModelScope.launch {
            val state = uiState.value
            val res = ReportExporter.exportJson(
                context = appContext,
                profile = state.profile,
                prayers = state.allPrayerRecords,
                amals = state.allAmalRecords,
                qadas = state.qadaRecords,
                diaries = state.diaryEntries,
                excusedPeriods = state.excusedPeriods
            )
            res.onSuccess { uri ->
                dao.insertBackupMetadata(
                    BackupMetadataEntity(
                        accountEmail = GoogleAuthManager.currentUserOrNull()?.email ?: "Local",
                        status = "SUCCESS",
                        backupType = "JSON_EXPORT",
                        recordCount = state.allPrayerRecords.size + state.qadaRecords.size + state.diaryEntries.size
                    )
                )
                onReady(uri)
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "JSON export failed."
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Cannot read selected file")
                val payload = ReportExporter.parseImportedBackup(raw).getOrThrow()
                payload.prayers.forEach { p ->
                    val w = Waqt.fromNameOrNull(p.waqt) ?: return@forEach
                    dao.upsertPrayerWithRakats(
                        dateKey = p.dateKey,
                        waqt = w,
                        status = PrayerStatus.fromNameOrDefault(p.status),
                        fardRakat = p.fardRakat,
                        sunnahBefore = p.sunnahBefore,
                        sunnahAfter = p.sunnahAfter,
                        naflRakat = p.naflRakat,
                        witrRakat = p.witrRakat,
                        inJamaat = p.inJamaat,
                        completionTimeMillis = p.completionTimeMillis,
                        note = p.note,
                        prayerMode = p.prayerMode,
                        prayerTiming = p.prayerTiming,
                        howPrayedNote = p.howPrayedNote,
                        originalDateKey = p.originalDateKey,
                        auditSource = "IMPORT",
                        auditReason = "Backup file import"
                    )
                }
                payload.qadas.forEach { dao.upsertQadaRecord(it) }
                payload.diaries.forEach { dao.upsertDiaryEntry(it) }
                val total = payload.prayers.size + payload.qadas.size + payload.diaries.size
                dao.insertBackupMetadata(
                    BackupMetadataEntity(
                        accountEmail = "Local File",
                        status = "SUCCESS",
                        backupType = "JSON_IMPORT",
                        recordCount = total
                    )
                )
                PrayerWidgetProvider.refreshAll(appContext)
                _statusFeedback.value = "Imported $total record(s)"
            }.onFailure { err ->
                _statusFeedback.value = "Import failed: ${err.localizedMessage ?: "Invalid format"}"
            }
        }
    }
}

private data class CoreBundle(
    val profile: UserProfileEntity?,
    val settings: PrayerSettingsEntity?,
    val allPrayers: List<DailyPrayerRecordEntity>,
    val templates: List<RakatTemplateEntity>,
    val amalTargets: List<AmalTargetEntity>
)

private data class SecondaryBundle(
    val allAmals: List<AmalRecordEntity>,
    val qadas: List<QadaRecordEntity>,
    val qadaLogs: List<QadaLogEntity>,
    val notifSettings: List<NotificationSettingsEntity>,
    val diaries: List<DiaryEntryEntity>
)

private data class ExtendedBundle(
    val debtItems: List<QadaDebtItemEntity>,
    val auditLogs: List<PrayerAuditLogEntity>,
    val excusedPeriods: List<ExcusedPeriodEntity>,
    val tasbihStates: List<TasbihStateEntity>
)

private data class AuxBundle(
    val chat: List<AiChatHistoryEntity>,
    val backups: List<BackupMetadataEntity>,
    val nowMillis: Long,
    val isSeeded: Boolean
)

package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AmalTargetEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityDirectory
import com.example.data.model.CityPreset
import com.example.data.model.HighLatitudeMethod
import com.example.data.model.NotificationSettingsEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.RakatTemplateEntity
import com.example.data.model.Waqt
import com.example.domain.PrayerTimeEngine
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.notifications.PrayerNotificationHelper
import com.example.ui.SalahTrackUiState
import com.example.ui.components.EmptyState
import com.example.ui.components.PrayerDetailBottomSheet
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    isDetectingLocation: Boolean,
    isAladhanSyncing: Boolean = false,
    onDetectLocation: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onUpdatePrayerSettings: (PrayerSettingsEntity) -> Unit,
    onUpdateNotificationSetting: (NotificationSettingsEntity) -> Unit,
    onToggleAladhanSync: (Boolean) -> Unit = {},
    onSyncAladhanNow: () -> Unit = {},
    onIncrementAmal: (AmalTargetEntity, Int) -> Unit,
    onToggleAmalComplete: (AmalTargetEntity) -> Unit,
    onToggleAmalActive: (AmalTargetEntity, Boolean) -> Unit,
    onUpdateAmalTargetValue: (AmalTargetEntity, Int) -> Unit,
    onAddCustomAmal: (String, Int, String) -> Unit,
    onDeleteCustomAmal: (String) -> Unit,
    onSavePrayerDetail: (
        dateKey: String,
        waqt: Waqt,
        status: PrayerStatus,
        mode: PrayerMode,
        timing: PrayerTiming,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        sunnahChecklistJson: String,
        howPrayedNote: String,
        note: String
    ) -> Unit,
    onDeletePrayerRecord: (Long) -> Unit,
    onUpdateRakatTemplate: (RakatTemplateEntity) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.todayTimetableTitle.substringBefore(" "), strings.dailyAmalNav, strings.rakatUnit)
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                windowInsets = WindowInsets(0.dp),
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = SalahTheme.colors.surfaceLevel1.copy(alpha = 0.94f)
                ),
                title = {
                    Text(
                        text = strings.navPrayer,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("prayer_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.cancel)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                SegmentedPillTabs(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTagPrefix = "prayer_tab",
                    modifier = Modifier.padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm)
                )

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "prayer_screen_tabs"
                ) { tabIdx ->
                    when (tabIdx) {
                        0 -> PrayerTimesAndAlertsTab(
                            state = state,
                            strings = strings,
                            isBn = isBn,
                            isDetectingLocation = isDetectingLocation,
                            isAladhanSyncing = isAladhanSyncing,
                            onDetectLocation = onDetectLocation,
                            onSelectCity = onSelectCity,
                            onUpdatePrayerSettings = onUpdatePrayerSettings,
                            onUpdateNotificationSetting = onUpdateNotificationSetting,
                            onToggleAladhanSync = onToggleAladhanSync,
                            onSyncAladhanNow = onSyncAladhanNow
                        )
                        1 -> DailyAmalTab(
                            state = state,
                            strings = strings,
                            isBn = isBn,
                            onIncrementAmal = onIncrementAmal,
                            onToggleAmalComplete = onToggleAmalComplete,
                            onToggleAmalActive = onToggleAmalActive,
                            onUpdateAmalTargetValue = onUpdateAmalTargetValue,
                            onAddCustomAmal = onAddCustomAmal,
                            onDeleteCustomAmal = onDeleteCustomAmal
                        )
                        else -> ManualEntryAndTemplatesTab(
                            state = state,
                            strings = strings,
                            isBn = isBn,
                            onSavePrayerDetail = onSavePrayerDetail,
                            onDeletePrayerRecord = onDeletePrayerRecord,
                            onUpdateRakatTemplate = onUpdateRakatTemplate
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrayerTimesAndAlertsTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    isDetectingLocation: Boolean,
    isAladhanSyncing: Boolean,
    onDetectLocation: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onUpdatePrayerSettings: (PrayerSettingsEntity) -> Unit,
    onUpdateNotificationSetting: (NotificationSettingsEntity) -> Unit,
    onToggleAladhanSync: (Boolean) -> Unit,
    onSyncAladhanNow: () -> Unit
) {
    val context = LocalContext.current
    val extended = SalahTheme.colors
    var showCalcSettings by remember { mutableStateOf(false) }
    var showLatLngDialog by remember { mutableStateOf(false) }
    var editingNotifSetting by remember { mutableStateOf<NotificationSettingsEntity?>(null) }
    var hasNotifPerm by remember { mutableStateOf(PrayerNotificationHelper.hasNotificationPermission(context)) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onDetectLocation()
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val schedule = state.todaySchedule
    val settings = state.prayerSettings
    val method = CalculationMethod.fromNameOrDefault(settings.calculationMethod)
    val asr = AsrMethod.fromNameOrDefault(settings.asrMethod)
    val qibla = PrayerTimeEngine.calculateQiblaBearing(settings.latitude, settings.longitude).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
    ) {
        // Location & Method Header Card
        item {
            PremiumCard(modifier = Modifier.animateContentSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${settings.cityName}, ${settings.countryName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBn) method.displayNameBn else method.displayNameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${strings.asrMethod}: ${if (asr == AsrMethod.HANAFI) strings.hanafi else strings.shafi} • ${settings.timezoneId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val updatedStr = localizeDigits(
                            SimpleDateFormat("hh:mm a, dd MMM", Locale.US).format(Date(settings.updatedAt)),
                            isBn
                        )
                        Text(
                            text = "${strings.lastUpdatedLabel}: $updatedStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showCalcSettings = !showCalcSettings },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_calc_settings")
                    ) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = strings.calculationMethod,
                            tint = if (showCalcSettings) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(SalahSpacing.md))

                Row(horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                    PrimaryButton(
                        text = strings.locationDetect,
                        icon = if (isDetectingLocation) null else Icons.Default.MyLocation,
                        enabled = !isDetectingLocation,
                        onClick = {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gps_detect_button")
                    )
                    SecondaryButton(
                        text = strings.coordinatesLabel,
                        onClick = { showLatLngDialog = true },
                        modifier = Modifier.testTag("manual_latlng_button")
                    )
                }

                if (isDetectingLocation) {
                    Spacer(Modifier.height(SalahSpacing.sm))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(strings.locationDetect, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(Modifier.height(SalahSpacing.md))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CityDirectory.presets.forEach { preset ->
                        FilterChip(
                            selected = settings.cityName == preset.nameEn,
                            onClick = { onSelectCity(preset) },
                            shape = SalahRadius.pill,
                            label = { Text(if (isBn) preset.nameBn else preset.nameEn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Expandable Calculation Settings
        if (showCalcSettings) {
            item {
                PremiumCard(containerColor = extended.surfaceLevel2) {
                    Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                        Text(strings.calculationMethod, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CalculationMethod.entries.forEach { m ->
                                FilterChip(
                                    selected = method == m,
                                    onClick = { onUpdatePrayerSettings(settings.copy(calculationMethod = m.name)) },
                                    shape = SalahRadius.pill,
                                    label = { Text(if (isBn) m.displayNameBn else m.displayNameEn, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        HorizontalDivider(color = extended.cardBorder)
                        Text(strings.asrMethod, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = asr == AsrMethod.HANAFI,
                                onClick = { onUpdatePrayerSettings(settings.copy(asrMethod = AsrMethod.HANAFI.name)) },
                                shape = SalahRadius.pill,
                                label = { Text(strings.hanafi) }
                            )
                            FilterChip(
                                selected = asr == AsrMethod.SHAFI,
                                onClick = { onUpdatePrayerSettings(settings.copy(asrMethod = AsrMethod.SHAFI.name)) },
                                shape = SalahRadius.pill,
                                label = { Text(strings.shafi) }
                            )
                        }

                        HorizontalDivider(color = extended.cardBorder)
                        Text(strings.highLatitudeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HighLatitudeMethod.entries.forEach { hl ->
                                FilterChip(
                                    selected = HighLatitudeMethod.fromNameOrDefault(settings.highLatitudeMethod) == hl,
                                    onClick = { onUpdatePrayerSettings(settings.copy(highLatitudeMethod = hl.name)) },
                                    shape = SalahRadius.pill,
                                    label = { Text(if (isBn) hl.labelBn else hl.labelEn, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        HorizontalDivider(color = extended.cardBorder)
                        Text(strings.manualAdjustmentLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        MinuteAdjustRow(strings.globalLabel, settings.globalAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(globalAdjustmentMin = it))
                        }
                        MinuteAdjustRow(strings.fajr, settings.fajrAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(fajrAdjustmentMin = it))
                        }
                        MinuteAdjustRow(strings.dhuhr, settings.dhuhrAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(dhuhrAdjustmentMin = it))
                        }
                        MinuteAdjustRow(strings.asr, settings.asrAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(asrAdjustmentMin = it))
                        }
                        MinuteAdjustRow(strings.maghrib, settings.maghribAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(maghribAdjustmentMin = it))
                        }
                        MinuteAdjustRow(strings.isha, settings.ishaAdjustmentMin, isBn, strings.minutesShort) {
                            onUpdatePrayerSettings(settings.copy(ishaAdjustmentMin = it))
                        }
                    }
                }
            }
        }

        // Daily Timetable Card (highlights current/next Waqt)
        if (schedule != null) {
            item {
                PremiumCard {
                    SectionHeader(
                        title = strings.todayTimetableTitle,
                        trailing = {
                            Surface(
                                color = extended.goldSoftContainer,
                                shape = SalahRadius.pill,
                                border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Explore,
                                        contentDescription = strings.qiblaDirection,
                                        modifier = Modifier.size(14.dp),
                                        tint = extended.goldHighlight
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${strings.qiblaDirection} ${qibla.localized(isBn)}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    )
                    Spacer(Modifier.height(SalahSpacing.md))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScheduleRow(strings.sehriEnd, localizeDigits(PrayerTimeEngine.formatTime(schedule.fajrMillis, settings.timezoneId), isBn))
                        ScheduleRow(strings.fajr, localizeDigits(PrayerTimeEngine.formatTime(schedule.fajrMillis, settings.timezoneId), isBn), highlighted = state.nextPrayer?.waqt == Waqt.FAJR)
                        ScheduleRow(strings.sunrise, localizeDigits(PrayerTimeEngine.formatTime(schedule.sunriseMillis, settings.timezoneId), isBn))
                        ScheduleRow(strings.dhuhr, localizeDigits(PrayerTimeEngine.formatTime(schedule.dhuhrMillis, settings.timezoneId), isBn), highlighted = state.nextPrayer?.waqt == Waqt.DHUHR)
                        ScheduleRow(strings.asr, localizeDigits(PrayerTimeEngine.formatTime(schedule.asrMillis, settings.timezoneId), isBn), highlighted = state.nextPrayer?.waqt == Waqt.ASR)
                        ScheduleRow("${strings.maghrib} / ${strings.iftar}", localizeDigits(PrayerTimeEngine.formatTime(schedule.maghribMillis, settings.timezoneId), isBn), highlighted = state.nextPrayer?.waqt == Waqt.MAGHRIB)
                        ScheduleRow(strings.isha, localizeDigits(PrayerTimeEngine.formatTime(schedule.ishaMillis, settings.timezoneId), isBn), highlighted = state.nextPrayer?.waqt == Waqt.ISHA)
                    }
                }
            }
        }

        // Aladhan Online Sync Card
        item {
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(strings.aladhanSyncTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(strings.aladhanSyncToggle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = state.profile.aladhanSyncEnabled,
                        onCheckedChange = onToggleAladhanSync,
                        modifier = Modifier.testTag("aladhan_sync_switch")
                    )
                }
                Spacer(Modifier.height(SalahSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = extended.surfaceLevel2,
                        shape = SalahRadius.pill,
                        border = BorderStroke(1.dp, extended.cardBorder)
                    ) {
                        Text(
                            text = strings.aladhanCachedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    SecondaryButton(
                        text = strings.aladhanSyncNow,
                        icon = if (isAladhanSyncing) null else Icons.Default.CloudSync,
                        enabled = !isAladhanSyncing,
                        onClick = onSyncAladhanNow,
                        modifier = Modifier.testTag("aladhan_sync_now_button")
                    )
                }
            }
        }

        // Smart Notification Controls
        item {
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                        TextButton(onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text(strings.allowPermissionLabel)
                        }
                    }
                }

                Spacer(Modifier.height(SalahSpacing.sm))
                val notifByWaqt = state.notificationSettings.associateBy { it.waqt }
                Waqt.fardEntries.forEachIndexed { idx, waqt ->
                    val cfg = notifByWaqt[waqt.name] ?: NotificationSettingsEntity(waqt = waqt.name)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SalahRadius.inner)
                            .clickable { editingNotifSetting = cfg }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.waqtName(waqt), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = localizeDigits(
                                    buildString {
                                        if (cfg.preReminderEnabled) append("-${cfg.preReminderMinutes}${strings.minutesShort} ")
                                        if (cfg.atTimeEnabled) append("• Start ")
                                        if (cfg.postTrackingReminderEnabled) append("• +${cfg.postTrackingDelayMinutes}${strings.minutesShort} ")
                                        if (cfg.silentMode) append("• ${strings.silentNotifLabel}") else append("• ${cfg.soundTone}")
                                    },
                                    isBn
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = cfg.enabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onUpdateNotificationSetting(cfg.copy(enabled = enabled))
                            }
                        )
                    }
                    if (idx < Waqt.fardEntries.lastIndex) {
                        HorizontalDivider(color = extended.cardBorder)
                    }
                }
            }
            Spacer(Modifier.height(SalahSpacing.md))
        }
    }

    if (showLatLngDialog) {
        var latText by remember { mutableStateOf(settings.latitude.toString()) }
        var lngText by remember { mutableStateOf(settings.longitude.toString()) }
        var cityText by remember { mutableStateOf(settings.cityName) }
        var tzText by remember { mutableStateOf(settings.timezoneId) }

        AlertDialog(
            onDismissRequest = { showLatLngDialog = false },
            title = { Text(strings.customLocationTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cityText, onValueChange = { cityText = it }, label = { Text(strings.cityInputLabel) }, singleLine = true)
                    OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text(strings.latInputLabel) }, singleLine = true)
                    OutlinedTextField(value = lngText, onValueChange = { lngText = it }, label = { Text(strings.lngInputLabel) }, singleLine = true)
                    OutlinedTextField(value = tzText, onValueChange = { tzText = it }, label = { Text(strings.tzInputLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lat = latText.toDoubleOrNull()?.coerceIn(-90.0, 90.0) ?: settings.latitude
                    val lng = lngText.toDoubleOrNull()?.coerceIn(-180.0, 180.0) ?: settings.longitude
                    val tz = TimeZone.getTimeZone(tzText.trim().ifBlank { settings.timezoneId }).id
                    onUpdatePrayerSettings(
                        settings.copy(
                            latitude = lat,
                            longitude = lng,
                            cityName = cityText.trim().ifBlank { settings.cityName },
                            timezoneId = tz,
                            useGpsLocation = false
                        )
                    )
                    showLatLngDialog = false
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLatLngDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    editingNotifSetting?.let { cfg ->
        var preEnabled by remember { mutableStateOf(cfg.preReminderEnabled) }
        var preMin by remember { mutableIntStateOf(cfg.preReminderMinutes) }
        var atTime by remember { mutableStateOf(cfg.atTimeEnabled) }
        var postEnabled by remember { mutableStateOf(cfg.postTrackingReminderEnabled) }
        var postMin by remember { mutableIntStateOf(cfg.postTrackingDelayMinutes) }
        var silent by remember { mutableStateOf(cfg.silentMode) }
        var tone by remember { mutableStateOf(cfg.soundTone) }
        val waqt = Waqt.fromNameOrNull(cfg.waqt) ?: Waqt.FAJR

        AlertDialog(
            onDismissRequest = { editingNotifSetting = null },
            title = { Text("${strings.waqtName(waqt)} — ${strings.notificationsTitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${strings.preReminderLabel} (${preMin.localized(isBn)} ${strings.minutesShort})")
                        Switch(checked = preEnabled, onCheckedChange = { preEnabled = it })
                    }
                    if (preEnabled) {
                        Slider(value = preMin.toFloat(), onValueChange = { preMin = it.roundToInt() }, valueRange = 5f..45f)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.atStartTimeLabel)
                        Switch(checked = atTime, onCheckedChange = { atTime = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${strings.postReminderLabel} (${postMin.localized(isBn)} ${strings.minutesShort})")
                        Switch(checked = postEnabled, onCheckedChange = { postEnabled = it })
                    }
                    if (postEnabled) {
                        Slider(value = postMin.toFloat(), onValueChange = { postMin = it.roundToInt() }, valueRange = 10f..90f)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.silentNotifLabel)
                        Switch(checked = silent, onCheckedChange = { silent = it })
                    }
                    if (!silent) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("DEFAULT", "SOFT_CHIME", "ADHAN_ALERT").forEach { t ->
                                FilterChip(
                                    selected = tone == t,
                                    onClick = { tone = t },
                                    shape = SalahRadius.pill,
                                    label = { Text(t.replace("_", " "), style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateNotificationSetting(
                        cfg.copy(
                            preReminderEnabled = preEnabled,
                            preReminderMinutes = preMin,
                            atTimeEnabled = atTime,
                            postTrackingReminderEnabled = postEnabled,
                            postTrackingDelayMinutes = postMin,
                            silentMode = silent,
                            soundTone = tone
                        )
                    )
                    editingNotifSetting = null
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNotifSetting = null }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun ScheduleRow(label: String, timeText: String, highlighted: Boolean = false) {
    val extended = SalahTheme.colors
    Surface(
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else extended.surfaceLevel2,
        shape = SalahRadius.inner,
        border = if (highlighted) BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.6f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SalahSpacing.md, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MinuteAdjustRow(label: String, minutes: Int, isBn: Boolean, unit: String, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onChange((minutes - 1).coerceAtLeast(-60)) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = localizeDigits("${if (minutes >= 0) "+" else ""}$minutes $unit", isBn),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { onChange((minutes + 1).coerceAtMost(60)) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label")
            }
        }
    }
}

@Composable
private fun DailyAmalTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    onIncrementAmal: (AmalTargetEntity, Int) -> Unit,
    onToggleAmalComplete: (AmalTargetEntity) -> Unit,
    onToggleAmalActive: (AmalTargetEntity, Boolean) -> Unit,
    onUpdateAmalTargetValue: (AmalTargetEntity, Int) -> Unit,
    onAddCustomAmal: (String, Int, String) -> Unit,
    onDeleteCustomAmal: (String) -> Unit
) {
    val extended = SalahTheme.colors
    val haptics = LocalHapticFeedback.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<AmalTargetEntity?>(null) }

    val recordMap = state.todayAmalRecords.associateBy { it.targetId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
    ) {
        item {
            SectionHeader(
                title = strings.dailyAmalTitle,
                subtitle = strings.dailyAmalSubtitle,
                trailing = {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = SalahRadius.pill,
                        modifier = Modifier.testTag("add_custom_amal_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addLabel)
                    }
                }
            )
        }

        if (state.amalTargets.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.SelfImprovement,
                    title = strings.dailyAmalTitle,
                    subtitle = strings.dailyAmalSubtitle,
                    actionLabel = strings.addCustomAmalTitle,
                    onAction = { showAddDialog = true }
                )
            }
        } else {
            items(state.amalTargets, key = { it.id }) { target ->
                val rec = recordMap[target.id]
                val count = rec?.completedCount ?: 0
                val progress = (count.toFloat() / target.dailyTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                val isDone = rec?.completed == true || count >= target.dailyTarget

                PremiumCard(
                    containerColor = if (target.active) extended.surfaceLevel1 else extended.surfaceLevel2.copy(alpha = 0.65f),
                    borderColor = if (isDone && target.active) extended.statusDone.copy(alpha = 0.45f) else extended.cardBorder,
                    shape = SalahRadius.inner,
                    contentPadding = PaddingValues(SalahSpacing.md),
                    modifier = Modifier.animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(SalahRadius.inner)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleAmalComplete(target)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) extended.statusDone else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(SalahSpacing.md))
                            Column {
                                Text(
                                    text = if (isBn) target.titleBn else target.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${count.localized(isBn)} / ${target.dailyTarget.localized(isBn)} ${if (isBn) target.unitBn else target.unitEn} (${(progress * 100).toInt().localized(isBn)}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDone) extended.statusDone else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { editingTarget = target },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                            }
                            Switch(
                                checked = target.active,
                                onCheckedChange = { onToggleAmalActive(target, it) }
                            )
                        }
                    }

                    if (target.active) {
                        Spacer(Modifier.height(SalahSpacing.sm))
                        LinearProgressIndicator(
                            progress = { progress },
                            trackColor = extended.surfaceLevel3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(SalahRadius.pill)
                        )
                        Spacer(Modifier.height(SalahSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onIncrementAmal(target, -1)
                                },
                                shape = SalahRadius.pill,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(localizeDigits("-1", isBn))
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onIncrementAmal(target, 1)
                                },
                                shape = SalahRadius.pill,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(localizeDigits("+1", isBn))
                            }
                            if (target.dailyTarget >= 20) {
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onIncrementAmal(target, 10)
                                    },
                                    shape = SalahRadius.pill,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(localizeDigits("+10", isBn))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var targetNum by remember { mutableStateOf("10") }
        var unit by remember { mutableStateOf(if (isBn) "বার" else "times") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addCustomAmalTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.amalNameLabel) }, singleLine = true)
                    OutlinedTextField(value = targetNum, onValueChange = { targetNum = it }, label = { Text(strings.dailyTargetLabel) }, singleLine = true)
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text(strings.amalUnitLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddCustomAmal(title, targetNum.toIntOrNull() ?: 1, unit)
                    showAddDialog = false
                }) {
                    Text(strings.addLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    editingTarget?.let { target ->
        var newTargetText by remember { mutableStateOf(target.dailyTarget.toString()) }
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            title = { Text(if (isBn) target.titleBn else target.titleEn) },
            text = {
                OutlinedTextField(
                    value = newTargetText,
                    onValueChange = { newTargetText = it },
                    label = { Text(strings.dailyTargetLabel) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateAmalTargetValue(target, newTargetText.toIntOrNull() ?: target.dailyTarget)
                    editingTarget = null
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                Row {
                    if (target.custom) {
                        TextButton(onClick = {
                            onDeleteCustomAmal(target.id)
                            editingTarget = null
                        }) {
                            Text(strings.delete, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { editingTarget = null }) { Text(strings.cancel) }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManualEntryAndTemplatesTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    onSavePrayerDetail: (
        dateKey: String,
        waqt: Waqt,
        status: PrayerStatus,
        mode: PrayerMode,
        timing: PrayerTiming,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        sunnahChecklistJson: String,
        howPrayedNote: String,
        note: String
    ) -> Unit,
    onDeletePrayerRecord: (Long) -> Unit,
    onUpdateRakatTemplate: (RakatTemplateEntity) -> Unit
) {
    val extended = SalahTheme.colors
    val tz = TimeZone.getTimeZone(state.prayerSettings.timezoneId)
    val sdf = remember(tz) { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz } }
    val recentDateKeys = remember(state.todayDateKey) {
        val base = Calendar.getInstance(tz).apply { time = sdf.parse(state.todayDateKey) ?: Date() }
        (0..13).map { offset ->
            val c = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            sdf.format(c.time)
        }
    }

    var selectedDateKey by remember { mutableStateOf(state.todayDateKey) }
    var editingPair by remember { mutableStateOf<Pair<String, Waqt>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
    ) {
        item {
            PremiumCard {
                SectionHeader(title = strings.addManualEntry, subtitle = strings.manualEntryDesc)
                Spacer(Modifier.height(SalahSpacing.md))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentDateKeys.take(7).forEach { dk ->
                        FilterChip(
                            selected = selectedDateKey == dk,
                            onClick = { selectedDateKey = dk },
                            shape = SalahRadius.pill,
                            label = {
                                Text(
                                    if (dk == state.todayDateKey) strings.todayLabel else localizeDigits(dk.takeLast(5), isBn)
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(SalahSpacing.md))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Waqt.entries.forEach { w ->
                        Button(
                            onClick = { editingPair = selectedDateKey to w },
                            shape = SalahRadius.pill,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(strings.waqtName(w))
                        }
                    }
                }
            }
        }

        item {
            PremiumCard {
                SectionHeader(title = strings.rakatTemplatesTitle)
                Spacer(Modifier.height(SalahSpacing.md))
                state.rakatTemplates.sortedBy { Waqt.fromNameOrNull(it.waqt)?.orderIndex ?: 0 }.forEachIndexed { idx, tmpl ->
                    val waqt = Waqt.fromNameOrNull(tmpl.waqt) ?: return@forEachIndexed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.waqtName(waqt), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${strings.fard}: ${tmpl.fardRakat.localized(isBn)} • ${strings.sunnahBefore}: ${tmpl.sunnahBefore.localized(isBn)} • ${strings.sunnahAfter}: ${tmpl.sunnahAfter.localized(isBn)}" +
                                    if (waqt == Waqt.ISHA) " • ${strings.witr}: ${tmpl.witrRakat.localized(isBn)}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (waqt == Waqt.ISHA) {
                            OutlinedButton(
                                onClick = {
                                    val nextWitr = if (tmpl.witrRakat == 3) 1 else 3
                                    onUpdateRakatTemplate(tmpl.copy(witrRakat = nextWitr))
                                },
                                shape = SalahRadius.pill,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("${strings.witr}: ${tmpl.witrRakat.localized(isBn)}", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    onUpdateRakatTemplate(tmpl.copy(trackSunnahBefore = !tmpl.trackSunnahBefore))
                                },
                                shape = SalahRadius.pill,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (tmpl.trackSunnahBefore) strings.sunnahTrackingOn else strings.sunnahTrackingOff,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    if (idx < state.rakatTemplates.lastIndex) {
                        HorizontalDivider(color = extended.cardBorder)
                    }
                }
            }
        }

        item {
            SectionHeader(title = strings.recentPrayerHistory)
        }

        if (state.allPrayerRecords.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.History,
                    title = strings.emptyHistoryTitle,
                    subtitle = strings.emptyHistorySubtitle
                )
            }
        } else {
            items(state.allPrayerRecords.take(35), key = { it.id }) { rec ->
                val waqt = Waqt.fromNameOrNull(rec.waqt) ?: Waqt.FAJR
                val st = PrayerStatus.fromNameOrDefault(rec.status)
                PremiumCard(
                    shape = SalahRadius.inner,
                    contentPadding = PaddingValues(SalahSpacing.md),
                    onClick = { editingPair = rec.dateKey to waqt }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${localizeDigits(rec.dateKey, isBn)} • ${strings.waqtName(waqt)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.fard}: ${rec.fardRakat.localized(isBn)} • ${strings.sunnahBefore.substringBefore(" ")}: ${(rec.sunnahBefore + rec.sunnahAfter).localized(isBn)} • ${strings.nafl}: ${rec.naflRakat.localized(isBn)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (rec.note.isNotBlank()) {
                                Text(rec.note, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(st, strings.statusName(st))
                            IconButton(
                                onClick = { onDeletePrayerRecord(rec.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    editingPair?.let { (dk, waqt) ->
        val existing = state.allPrayerRecords.firstOrNull { it.dateKey == dk && it.waqt == waqt.name }
        val template = state.rakatTemplates.firstOrNull { it.waqt == waqt.name }
        PrayerDetailBottomSheet(
            dateKey = dk,
            waqt = waqt,
            existingRecord = existing,
            template = template,
            strings = strings,
            onDismiss = { editingPair = null },
            onSave = { status, fard, sb, sa, nafl, witr, jamaat, note ->
                onSavePrayerDetail(
                    dk,
                    waqt,
                    status,
                    if (jamaat) PrayerMode.JAMAAT else PrayerMode.ALONE,
                    if (status == PrayerStatus.QADA || status == PrayerStatus.QADA_AUTO) PrayerTiming.LATE else PrayerTiming.ON_TIME,
                    fard,
                    sb,
                    sa,
                    nafl,
                    witr,
                    jamaat,
                    "",
                    "",
                    note
                )
                editingPair = null
            },
            onSaveExtended = { status, mode, timing, fard, sb, sa, nafl, witr, jamaat, checklist, howPrayed, note ->
                onSavePrayerDetail(
                    dk,
                    waqt,
                    status,
                    mode,
                    timing,
                    fard,
                    sb,
                    sa,
                    nafl,
                    witr,
                    jamaat,
                    checklist,
                    howPrayed,
                    note
                )
                editingPair = null
            },
            onDelete = { id ->
                onDeletePrayerRecord(id)
                editingPair = null
            }
        )
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.Waqt
import com.example.domain.PrayerTimeEngine
import com.example.i18n.AppStrings
import com.example.ui.SalahTrackUiState
import com.example.ui.components.PrayerDetailBottomSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

private val Bg = Color(0xFF041526)
private val CardBg = Color(0xFF122B3A)
private val CardBorder = Color(0x26FFFFFF)
private val AccentGreen = Color(0xFF35F0A0)
private val Gold = Color(0xFFFFC928)
private val Muted = Color(0xFFB4C2D6)
private val TrackRing = Color(0xFF1D3550)

@Composable
private fun T(
    s: String,
    size: Int,
    color: Color = Color.White,
    bold: Boolean = false,
    align: TextAlign = TextAlign.Start,
    modifier: Modifier = Modifier
) = Text(
    text = s,
    modifier = modifier,
    color = color,
    fontSize = size.sp,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    textAlign = align,
    lineHeight = (size * 1.25f).sp,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis
)

private fun Modifier.glass(
    r: Int = 18,
    color: Color = CardBg,
    border: Color = CardBorder
) = clip(RoundedCornerShape(r.dp))
    .background(color)
    .border(1.dp, border, RoundedCornerShape(r.dp))

@Composable
fun HomeScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    dailyMotivation: String?,
    onOneTapConfirm: (Waqt, Boolean) -> Unit,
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
    onUndoLastPrayer: () -> Unit,
    onRefreshMotivation: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToQada: () -> Unit,
    onNavigateToDiaryRamadan: () -> Unit,
    onNavigateToBackupExport: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToPrayerAmal: () -> Unit,
    onNavigateToQiblaTasbih: () -> Unit,
    onNavigateToProfile: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    var editingWaqt by remember { mutableStateOf<Waqt?>(null) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var preferJamaatDefault by remember { mutableStateOf(true) }

    val tz = TimeZone.getTimeZone(state.prayerSettings.timezoneId)
    val dateFormatted = remember(state.nowMillis, state.prayerSettings.timezoneId) {
        SimpleDateFormat("dd MMM, yyyy", Locale.US).apply { timeZone = tz }.format(Date(state.nowMillis))
    }

    val next = state.nextPrayer
    val nextName = next?.waqt?.let { waqtDisplayName(it) } ?: "--"
    val nextTime = next?.let { PrayerTimeEngine.formatTime(it.timeMillis, state.prayerSettings.timezoneId) } ?: "--:--"
    val nextRemaining = next?.let { PrayerTimeEngine.formatCountdown(it.remainingMillis, isBengali = false) } ?: "--"

    val recordsByWaqt = state.todayRecords.associateBy { it.waqt }
    val schedule = state.todaySchedule
    val doneCount = state.todaySummary.fardPrayedCount.coerceIn(0, 5)
    val streakDays = state.analytics?.streaks?.currentStreakDays ?: 0
    val totalPrayers = remember(state.allPrayerRecords) {
        state.allPrayerRecords.count { rec ->
            rec.waqt != Waqt.WITR.name && PrayerStatus.fromNameOrDefault(rec.status).isPrayedAsFard
        }
    }
    val hasActiveNotifications = remember(state.notificationSettings) {
        state.notificationSettings.any { it.enabled }
    }

    val density = LocalDensity.current
    val scale = (LocalConfiguration.current.screenWidthDp / 427f).coerceIn(0.75f, 1.35f)

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalDensity provides Density(density.density * scale, 1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderSection(
                    userName = state.profile.displayName,
                    hasNotificationDot = hasActiveNotifications,
                    onNotificationsClick = onNavigateToPrayerAmal,
                    onSettingsClick = onNavigateToProfile
                )

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NextPrayerCard(
                        name = nextName,
                        time = nextTime,
                        remaining = nextRemaining,
                        onViewTime = onNavigateToPrayerAmal
                    )

                    StatsSection(
                        done = doneCount,
                        totalDaily = 5,
                        streak = streakDays,
                        totalPrayers = totalPrayers
                    )

                    ScheduleSection(
                        schedule = schedule,
                        timezoneId = state.prayerSettings.timezoneId,
                        recordsByWaqt = recordsByWaqt,
                        nextWaqt = next?.waqt,
                        dateFormatted = dateFormatted,
                        onStatusTap = { waqt, isDone ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (isDone) {
                                editingWaqt = waqt
                            } else {
                                onOneTapConfirm(waqt, preferJamaatDefault)
                            }
                        },
                        onRowClick = { waqt -> editingWaqt = waqt }
                    )

                    ShortcutsSection(
                        onQiblaClick = onNavigateToQiblaTasbih,
                        onDuaClick = onNavigateToLibrary,
                        onTasbihClick = onNavigateToQiblaTasbih,
                        onToolsClick = { showToolsSheet = true }
                    )

                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = showToolsSheet,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { showToolsSheet = false }
            )
        }

        AnimatedVisibility(
            visible = showToolsSheet,
            enter = slideInVertically(tween(220)) { it },
            exit = slideOutVertically(tween(180)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = Color(0xFF0A1D30),
                contentColor = Color.White,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .background(Muted.copy(alpha = 0.4f), CircleShape)
                    )
                    IslamicToolsSheetContent(
                        state = state,
                        preferJamaatDefault = preferJamaatDefault,
                        onToggleJamaatDefault = { preferJamaatDefault = it },
                        onUndoLastPrayer = {
                            onUndoLastPrayer()
                            showToolsSheet = false
                        },
                        onOpenQada = {
                            showToolsSheet = false
                            onNavigateToQada()
                        },
                        onOpenDiaryRamadan = {
                            showToolsSheet = false
                            onNavigateToDiaryRamadan()
                        },
                        onOpenAi = {
                            showToolsSheet = false
                            onNavigateToAi()
                        },
                        onOpenPrayerAmal = {
                            showToolsSheet = false
                            onNavigateToPrayerAmal()
                        },
                        onOpenBackupExport = {
                            showToolsSheet = false
                            onNavigateToBackupExport()
                        }
                    )
                }
            }
        }
    }

    editingWaqt?.let { waqt ->
        val existing = state.todayRecords.firstOrNull { it.waqt == waqt.name }
        val template = state.rakatTemplates.firstOrNull { it.waqt == waqt.name }
        PrayerDetailBottomSheet(
            dateKey = state.todayDateKey,
            waqt = waqt,
            existingRecord = existing,
            template = template,
            strings = strings,
            onDismiss = { editingWaqt = null },
            onSave = { _, _, _, _, _, _, _, _ -> },
            onSaveExtended = { status, mode, timing, fard, sBefore, sAfter, nafl, witr, inJamaat, checklistJson, howPrayed, note ->
                onSavePrayerDetail(
                    state.todayDateKey,
                    waqt,
                    status,
                    mode,
                    timing,
                    fard,
                    sBefore,
                    sAfter,
                    nafl,
                    witr,
                    inJamaat,
                    checklistJson,
                    howPrayed,
                    note
                )
                editingWaqt = null
            },
            onDelete = { id ->
                onDeletePrayerRecord(id)
                editingWaqt = null
            }
        )
    }
}

@Composable
private fun HeaderSection(
    userName: String,
    hasNotificationDot: Boolean,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(232.dp)
    ) {
        // Blended Mosque & Crescent Sky Artwork on the right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(width = 236.dp, height = 165.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.mosque_header),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(0f to Bg, 0.42f to Color.Transparent))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(0f to Bg, 0.30f to Color.Transparent, 0.86f to Color.Transparent, 1f to Bg))
            )
        }

        // Top Bar: Logo + SANA AI Track + Notification & Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 18.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = "SANA AI Track",
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    T("SANA ", 20, bold = true)
                    T("AI", 20, AccentGreen, bold = true)
                    T(" Track", 20, bold = true)
                }
                T("Pray • Track • Live Better", 12, Muted)
            }

            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(37.dp)
                    .glass(12)
                    .clickable(onClick = onNotificationsClick)
                    .testTag("hero_notifications_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
                if (hasNotificationDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(7.dp)
                            .size(7.dp)
                            .background(Color(0xFFEF4444), CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(37.dp)
                    .glass(12)
                    .clickable(onClick = onSettingsClick)
                    .testTag("hero_settings_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Greeting + User Name + Short Dua + Ornate Divider
        Column(
            modifier = Modifier.padding(start = 22.dp, top = 86.dp, end = 140.dp)
        ) {
            T("Assalamu Alaikum", 15)
            Row(verticalAlignment = Alignment.CenterVertically) {
                T(
                    s = userName,
                    size = 24,
                    bold = true,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "May Allah accept your prayers\nand guide you always.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontStyle = FontStyle.Italic
            )
            Row(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(172.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, AccentGreen.copy(alpha = 0.65f)))
                        )
                )
                Icon(
                    imageVector = Icons.Filled.Mosque,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(14.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(listOf(AccentGreen.copy(alpha = 0.65f), Color.Transparent))
                        )
                )
            }
        }
    }
}

@Composable
private fun NextPrayerCard(
    name: String,
    time: String,
    remaining: String,
    onViewTime: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .glass(20)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Mosque,
            contentDescription = null,
            tint = AccentGreen,
            modifier = Modifier.size(48.dp)
        )
        Column(
            modifier = Modifier
                .padding(start = 20.dp)
                .weight(1f)
        ) {
            T("Next Prayer", 12, Muted)
            T(name, 22, bold = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                T("$time  •  ", 12, Muted)
                T(remaining, 12, AccentGreen, bold = true)
            }
        }
        Row(
            modifier = Modifier
                .glass(20)
                .clickable(onClick = onViewTime)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("hero_view_schedule_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            T("View Time ", 12, bold = true)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = AccentGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun StatsSection(
    done: Int,
    totalDaily: Int,
    streak: Int,
    totalPrayers: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Current Streak
        Column(
            modifier = Modifier
                .size(width = 112.dp, height = 115.dp)
                .glass(16),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = AccentGreen,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(4.dp))
            T("Current Streak", 11, Muted, align = TextAlign.Center)
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("$streak Days ", 16, bold = true)
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            T("Keep going!", 10, AccentGreen, align = TextAlign.Center)
        }

        // Center: Circular Progress Ring
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val stroke = Stroke(9.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = TrackRing,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                if (done > 0) {
                    drawArc(
                        color = AccentGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * done / totalDaily.coerceAtLeast(1),
                        useCenter = false,
                        style = stroke
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Mosque,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.height(2.dp))
                T("$done / $totalDaily", 22, bold = true, align = TextAlign.Center)
                T("Today’s\nPrayers", 11, Muted, align = TextAlign.Center)
            }
        }

        // Right: Total Prayers
        Column(
            modifier = Modifier
                .size(width = 112.dp, height = 115.dp)
                .glass(16),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(4.dp))
            T("Total Prayers", 11, Muted, align = TextAlign.Center)
            T("$totalPrayers", 17, bold = true, align = TextAlign.Center)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
                T("Alhamdulillah!", 10, AccentGreen)
            }
        }
    }
}

@Composable
private fun ScheduleSection(
    schedule: com.example.data.model.PrayerScheduleEntity?,
    timezoneId: String,
    recordsByWaqt: Map<String, DailyPrayerRecordEntity>,
    nextWaqt: Waqt?,
    dateFormatted: String,
    onStatusTap: (Waqt, Boolean) -> Unit,
    onRowClick: (Waqt) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(18)
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.VolunteerActivism,
                contentDescription = null,
                tint = Color(0xFF93C5FD),
                modifier = Modifier.size(18.dp)
            )
            T("  Today’s Prayer Schedule", 13, bold = true)
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .glass(9)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(5.dp))
                T(dateFormatted, 11)
            }
        }

        Spacer(Modifier.height(8.dp))

        Waqt.fardEntries.forEach { waqt ->
            val record = recordsByWaqt[waqt.name]
            val status = record?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
            val isDone = status.isAnyCompleted
            val isCurrentPending = (waqt == nextWaqt) && !isDone

            val timeMillis = schedule?.let { PrayerTimeEngine.timeForWaqt(it, waqt) } ?: 0L
            val timeLabel = if (timeMillis > 0L) PrayerTimeEngine.formatTime(timeMillis, timezoneId) else "--:--"

            val (waqtIcon, waqtIconTint) = when (waqt) {
                Waqt.FAJR -> Icons.Outlined.WbTwilight to Color(0xFFFBBF24)
                Waqt.DHUHR -> Icons.Filled.WbSunny to Gold
                Waqt.ASR -> Icons.Filled.WbCloudy to Color(0xFFFDE047)
                Waqt.MAGHRIB -> Icons.Filled.WbTwilight to Color(0xFFFB923C)
                Waqt.ISHA -> Icons.Filled.NightsStay to Color(0xFF60A5FA)
                Waqt.WITR -> Icons.Filled.NightsStay to Color(0xFFA78BFA)
            }

            val statusColor by animateColorAsState(
                targetValue = when {
                    status == PrayerStatus.QADA -> Gold
                    isDone -> AccentGreen
                    status == PrayerStatus.QADA_AUTO -> Color(0xFFF87171)
                    isCurrentPending -> Gold
                    else -> Muted
                },
                animationSpec = tween(200),
                label = "status_color"
            )

            val pillLabel = when {
                status == PrayerStatus.QADA -> "Qada"
                isDone -> "Done"
                status == PrayerStatus.QADA_AUTO -> "Missed"
                else -> "Pending"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .then(
                        if (isCurrentPending) {
                            Modifier.glass(14, AccentGreen.copy(alpha = 0.12f), AccentGreen)
                        } else {
                            Modifier.clip(RoundedCornerShape(14.dp))
                        }
                    )
                    .clickable { onRowClick(waqt) }
                    .padding(horizontal = 10.dp)
                    .testTag("prayer_card_${waqt.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = waqtIcon,
                    contentDescription = null,
                    tint = waqtIconTint,
                    modifier = Modifier.size(20.dp)
                )
                T(
                    s = waqtDisplayName(waqt),
                    size = 14,
                    bold = isCurrentPending,
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .weight(1f)
                )
                T(
                    s = timeLabel,
                    size = 14,
                    modifier = Modifier.width(80.dp)
                )
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .width(78.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f))
                        .clickable { onStatusTap(waqt, isDone) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag(
                            if (isDone) "update_prayer_${waqt.name.lowercase()}"
                            else "confirm_prayer_${waqt.name.lowercase()}"
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = when {
                            isDone -> Icons.Filled.CheckCircle
                            status == PrayerStatus.QADA_AUTO -> Icons.Filled.WarningAmber
                            else -> Icons.Outlined.Circle
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    T(pillLabel, 11, statusColor, bold = true)
                }
            }
        }
    }
}

@Composable
private fun ShortcutsSection(
    onQiblaClick: () -> Unit,
    onDuaClick: () -> Unit,
    onTasbihClick: () -> Unit,
    onToolsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShortcutTile(
            title = "Qibla\nDirection",
            bgColor = Color(0xFF10294D),
            iconTint = Color(0xFF60A5FA),
            onClick = onQiblaClick,
            modifier = Modifier
                .weight(1f)
                .testTag("hero_qibla_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Explore,
                contentDescription = "Qibla Direction",
                tint = Color(0xFF60A5FA),
                modifier = Modifier.size(28.dp)
            )
        }

        ShortcutTile(
            title = "Dua\nCollection",
            bgColor = Color(0xFF2A1C50),
            iconTint = Color(0xFFC084FC),
            onClick = onDuaClick,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_library")
        ) {
            Icon(
                imageVector = Icons.Filled.VolunteerActivism,
                contentDescription = "Dua Collection",
                tint = Color(0xFFC084FC),
                modifier = Modifier.size(28.dp)
            )
        }

        ShortcutTile(
            title = "Tasbih\nCounter",
            bgColor = Color(0xFF0E3733),
            iconTint = AccentGreen,
            onClick = onTasbihClick,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_qibla_tasbih")
        ) {
            TasbihVectorIcon(
                color = AccentGreen,
                modifier = Modifier.size(28.dp)
            )
        }

        ShortcutTile(
            title = "Islamic\nTools",
            bgColor = Color(0xFF3A321F),
            iconTint = Gold,
            onClick = onToolsClick,
            modifier = Modifier
                .weight(1f)
                .testTag("islamic_tools_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Mosque,
                contentDescription = "Islamic Tools",
                tint = Gold,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    bgColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .height(82.dp)
            .glass(16, bgColor, iconTint.copy(alpha = 0.25f))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        iconContent()
        Spacer(Modifier.height(6.dp))
        T(title, 11, bold = true, align = TextAlign.Center)
    }
}

@Composable
private fun TasbihVectorIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.36f
        val beadCount = 10
        for (i in 0 until beadCount) {
            val angle = (2.0 * Math.PI * i) / beadCount
            val bx = cx + (r * cos(angle)).toFloat()
            val by = cy + (r * sin(angle)).toFloat()
            drawCircle(
                color = color,
                radius = 2.4.dp.toPx(),
                center = Offset(bx, by)
            )
        }
        drawCircle(
            color = color.copy(alpha = 0.5f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
private fun IslamicToolsSheetContent(
    state: SalahTrackUiState,
    preferJamaatDefault: Boolean,
    onToggleJamaatDefault: (Boolean) -> Unit,
    onUndoLastPrayer: () -> Unit,
    onOpenQada: () -> Unit,
    onOpenDiaryRamadan: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenPrayerAmal: () -> Unit,
    onOpenBackupExport: () -> Unit
) {
    val pendingQada = remember(state.qadaRecords) {
        state.qadaRecords.sumOf { it.remainingCount }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        T("Islamic Tools & Features", 18, bold = true)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            T("1-Tap Confirm Mode", 13, Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (preferJamaatDefault) AccentGreen.copy(alpha = 0.18f) else CardBg,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (preferJamaatDefault) AccentGreen else CardBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onToggleJamaatDefault(true) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Groups, null, tint = if (preferJamaatDefault) AccentGreen else Muted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        T("Jamaat", 12, if (preferJamaatDefault) AccentGreen else Muted, bold = preferJamaatDefault)
                    }
                }
                Surface(
                    color = if (!preferJamaatDefault) AccentGreen.copy(alpha = 0.18f) else CardBg,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (!preferJamaatDefault) AccentGreen else CardBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onToggleJamaatDefault(false) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Person, null, tint = if (!preferJamaatDefault) AccentGreen else Muted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        T("Alone", 12, if (!preferJamaatDefault) AccentGreen else Muted, bold = !preferJamaatDefault)
                    }
                }
            }
        }

        HorizontalDivider(color = CardBorder)

        if (state.canUndoPrayer) {
            ToolSheetRow(
                icon = Icons.AutoMirrored.Filled.Undo,
                tint = Gold,
                title = "Undo Last Prayer Change",
                subtitle = "Revert your most recent status update",
                onClick = onUndoLastPrayer,
                modifier = Modifier.testTag("home_undo_button")
            )
        }

        ToolSheetRow(
            icon = Icons.Filled.History,
            tint = Gold,
            title = "Qada Manager",
            subtitle = "$pendingQada pending Qada prayers",
            onClick = onOpenQada,
            modifier = Modifier.testTag("quick_qada")
        )
        ToolSheetRow(
            icon = Icons.Filled.NightsStay,
            tint = Color(0xFF93C5FD),
            title = "Diary & Ramadan",
            subtitle = "Daily reflections, Taraweeh & Sehri/Iftar",
            onClick = onOpenDiaryRamadan,
            modifier = Modifier.testTag("quick_ramadan")
        )
        ToolSheetRow(
            icon = Icons.Filled.AutoAwesome,
            tint = AccentGreen,
            title = "Salah AI Assistant",
            subtitle = "Ask questions or log prayers via AI",
            onClick = onOpenAi,
            modifier = Modifier.testTag("home_open_ai_button")
        )
        ToolSheetRow(
            icon = Icons.Filled.Schedule,
            tint = Color(0xFFC084FC),
            title = "Prayer Times & Daily Amal",
            subtitle = "Full schedule, Witr, Amal targets & notifications",
            onClick = onOpenPrayerAmal
        )
        ToolSheetRow(
            icon = Icons.Filled.CloudDone,
            tint = AccentGreen,
            title = "Backup & Export",
            subtitle = "Cloud sync, PDF, CSV & JSON backup",
            onClick = onOpenBackupExport,
            modifier = Modifier.testTag("quick_backup")
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ToolSheetRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(14)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
        Column(
            modifier = Modifier
                .padding(start = 14.dp)
                .weight(1f)
        ) {
            T(title, 14, bold = true)
            T(subtitle, 11, Muted)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun waqtDisplayName(waqt: Waqt): String = when (waqt) {
    Waqt.FAJR -> "Fajr"
    Waqt.DHUHR -> "Dhuhr"
    Waqt.ASR -> "Asr"
    Waqt.MAGHRIB -> "Maghrib"
    Waqt.ISHA -> "Isha"
    Waqt.WITR -> "Witr"
}

package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.Waqt
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeEngine
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.IslamicArchDivider
import com.example.ui.components.IslamicProgressRing
import com.example.ui.components.NamazBrandLogo
import com.example.ui.components.PrayerDetailBottomSheet
import com.example.ui.components.PremiumCard
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkyMosqueHeroCard
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class)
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
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors
    val haptics = LocalHapticFeedback.current
    var editingWaqt by remember { mutableStateOf<Waqt?>(null) }
    var preferJamaatDefault by remember { mutableStateOf(true) }

    val tz = TimeZone.getTimeZone(state.prayerSettings.timezoneId)
    val shortDateFormatted = remember(state.nowMillis, state.prayerSettings.timezoneId, isBn) {
        val raw = SimpleDateFormat("dd MMM, yyyy", Locale.US).apply { timeZone = tz }.format(Date(state.nowMillis))
        localizeDigits(raw, isBn)
    }

    val next = state.nextPrayer
    val qibla = remember(state.prayerSettings.latitude, state.prayerSettings.longitude) {
        PrayerTimeEngine.calculateQiblaBearing(
            state.prayerSettings.latitude,
            state.prayerSettings.longitude
        ).toInt()
    }

    val recordsByWaqt = state.todayRecords.associateBy { it.waqt }
    val schedule = state.todaySchedule
    val dayPhase = PrayerTimeEngine.computeDayPhase(state.nowMillis, schedule)
    val specialDays = remember(state.hijriDate, state.todayDateKey) {
        HijriCalendarHelper.specialDaysFor(state.hijriDate, state.nowMillis, state.prayerSettings.timezoneId)
    }
    val hasActiveNotifications = remember(state.notificationSettings) {
        state.notificationSettings.any { it.enabled }
    }
    val totalPrayedAllTime = remember(state.allPrayerRecords) {
        state.allPrayerRecords.count { rec ->
            rec.waqt != Waqt.WITR.name && PrayerStatus.fromNameOrDefault(rec.status).isPrayedAsFard
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = SalahSpacing.lg,
                vertical = SalahSpacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
        ) {
            // 1. Atmospheric Brand Header + Personalized Greeting + Next Prayer Hero
            item {
                SkyMosqueHeroCard(
                    dayPhase = dayPhase,
                    contentPadding = PaddingValues(SalahSpacing.lg)
                ) {
                    // Brand Top Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            NamazBrandLogo(size = 40.dp)
                            Column {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.appTagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFB6C7D9),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeroIconActionButton(
                                icon = Icons.Default.NotificationsNone,
                                contentDescription = strings.notificationsTitle,
                                showBadgeDot = hasActiveNotifications,
                                onClick = onNavigateToPrayerAmal,
                                modifier = Modifier.testTag("hero_notifications_button")
                            )
                            HeroIconActionButton(
                                icon = Icons.Default.Settings,
                                contentDescription = strings.settings,
                                showBadgeDot = false,
                                onClick = onNavigateToProfile,
                                modifier = Modifier.testTag("hero_settings_button")
                            )
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.lg))

                    // Greeting & User Name
                    Text(
                        text = strings.greetingSalam,
                        style = MaterialTheme.typography.labelLarge,
                        color = extended.goldHighlight,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.profile.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.greetingDuaSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 2
                    )

                    Spacer(Modifier.height(SalahSpacing.sm))

                    // Metadata Pills: Location + Hijri Date + Special Day
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = SalahRadius.pill,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .clip(SalahRadius.pill)
                                .clickable(onClick = onNavigateToPrayerAmal)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = strings.selectCity,
                                    tint = EmeraldVibrant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = state.prayerSettings.cityName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = SalahRadius.pill,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .clip(SalahRadius.pill)
                                .clickable(onClick = onNavigateToQiblaTasbih)
                                .testTag("hero_qibla_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Explore,
                                    contentDescription = strings.qiblaDirection,
                                    tint = extended.goldHighlight,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${qibla.localized(isBn)}° ${strings.qiblaDirection}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.10f),
                            shape = SalahRadius.pill,
                            border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = localizeDigits(state.hijriDate.formatted(isBn), isBn),
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.goldHighlight,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        specialDays.firstOrNull()?.let { special ->
                            Surface(
                                color = extended.goldHighlight.copy(alpha = 0.18f),
                                shape = SalahRadius.pill,
                                border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (isBn) special.titleBn else special.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.sm))
                    IslamicArchDivider(color = EmeraldVibrant.copy(alpha = 0.65f))
                    Spacer(Modifier.height(SalahSpacing.sm))

                    // Glassmorphic Next Prayer Card inside Hero
                    Surface(
                        color = Color(0xFF0B1C2D).copy(alpha = 0.72f),
                        shape = SalahRadius.inner,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = SalahSpacing.md, vertical = SalahSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Stylized Mosque Icon Container
                            Surface(
                                color = EmeraldVibrant.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldVibrant.copy(alpha = 0.30f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    MosqueMiniEmblem(
                                        color = EmeraldVibrant,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.nextPrayer,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFAAB8CC)
                                )
                                Text(
                                    text = if (next != null) strings.waqtName(next.waqt) else "--",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = Color(0xFFAAB8CC),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (next != null) {
                                            localizeDigits(
                                                PrayerTimeEngine.formatTime(next.timeMillis, state.prayerSettings.timezoneId),
                                                isBn
                                            )
                                        } else "--:--",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.90f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (next != null) {
                                        Text(
                                            text = "• ${localizeDigits(PrayerTimeEngine.formatCountdown(next.remainingMillis, isBn), isBn)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldVibrant,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.10f),
                                shape = SalahRadius.pill,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .clip(SalahRadius.pill)
                                    .clickable(onClick = onNavigateToPrayerAmal)
                                    .testTag("hero_view_schedule_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.viewScheduleAction,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Recent Prayer Undo Banner (when applicable)
            val latestAudit = state.prayerAuditLogs.firstOrNull()
            if (state.canUndoPrayer && latestAudit != null) {
                item {
                    val auditWaqt = Waqt.fromNameOrNull(latestAudit.waqt)
                    PremiumCard(
                        containerColor = extended.surfaceLevel2,
                        borderColor = extended.goldHighlight.copy(alpha = 0.4f),
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(horizontal = SalahSpacing.md, vertical = SalahSpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.recentChangeUndoLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${auditWaqt?.let { strings.waqtName(it) } ?: latestAudit.waqt} • ${localizeDigits(latestAudit.dateKey, isBn)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = onUndoLastPrayer,
                                modifier = Modifier.testTag("home_undo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undoAction, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.undoAction, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Daily Progress Ring + Streak & Total Prayers Trio
            item {
                val summary = state.todaySummary
                val streak = state.analytics?.streaks
                val amalRate = state.analytics?.amalCompletionRateToday ?: 0
                val activeTargets = state.amalTargets.filter { it.active }
                val completedAmals = activeTargets.count { target ->
                    val rec = state.todayAmalRecords.firstOrNull { it.targetId == target.id }
                    rec != null && (rec.completed || rec.completedCount >= target.dailyTarget)
                }

                Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Current Streak Card
                        HighlightMetricCard(
                            icon = Icons.Default.LocalFireDepartment,
                            iconTint = extended.statusDone,
                            title = strings.currentStreakLabel,
                            value = "${(streak?.currentStreakDays ?: 0).localized(isBn)} ${strings.daysUnit}",
                            subtitle = strings.keepGoingLabel,
                            subtitleColor = extended.statusDone,
                            modifier = Modifier.weight(1f)
                        )

                        // Center: Glowing Circular Progress Ring
                        IslamicProgressRing(
                            progress = summary.fardPrayedCount / 5f,
                            centerTitle = "${summary.fardPrayedCount.localized(isBn)} / ${5.localized(isBn)}",
                            centerSubtitle = strings.fardPrayersCountLabel,
                            size = 136.dp,
                            strokeWidth = 10.dp,
                            showTopMosqueEmblem = true
                        )

                        // Right: Total Prayers Card
                        HighlightMetricCard(
                            icon = Icons.Default.Star,
                            iconTint = extended.goldHighlight,
                            title = strings.totalPrayersLabel,
                            value = totalPrayedAllTime.localized(isBn),
                            subtitle = strings.alhamdulillahLabel,
                            subtitleColor = extended.statusDone,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Compact Rakat & Daily Amal Strip
                    PremiumCard(
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(horizontal = SalahSpacing.md, vertical = SalahSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniBreakdownPill(
                                label = strings.fard,
                                value = "${summary.fardRakatPrayed.localized(isBn)}/${summary.totalScheduledFardRakat.localized(isBn)}"
                            )
                            MiniBreakdownPill(
                                label = strings.jamaatCount,
                                value = summary.jamaatCount.localized(isBn)
                            )
                            MiniBreakdownPill(
                                label = strings.sunnahNaflRakat,
                                value = "${summary.sunnahAndNaflRakat.localized(isBn)}+${summary.witrRakat.localized(isBn)}"
                            )
                            MiniBreakdownPill(
                                label = strings.personalBest,
                                value = "${(streak?.personalBestDays ?: 0).localized(isBn)}d"
                            )
                        }

                        Spacer(Modifier.height(SalahSpacing.sm))
                        HorizontalDivider(color = extended.cardBorder.copy(alpha = 0.6f))
                        Spacer(Modifier.height(SalahSpacing.sm))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SalahRadius.inner)
                                .clickable(onClick = onNavigateToPrayerAmal),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dailyAmalSummary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${completedAmals.localized(isBn)}/${activeTargets.size.localized(isBn)} (${amalRate.localized(isBn)}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = strings.dailyAmalSummary,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { amalRate / 100f },
                            trackColor = extended.surfaceLevel3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(SalahRadius.pill)
                        )
                    }
                }
            }

            // 4. Unified Today's Prayer Schedule Card
            item {
                PremiumCard(
                    shape = SalahRadius.card,
                    contentPadding = PaddingValues(SalahSpacing.md),
                    modifier = Modifier.animateContentSize()
                ) {
                    // Schedule Header: Title + Date Pill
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
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.todaysPrayerScheduleTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = extended.surfaceLevel2,
                            shape = SalahRadius.pill,
                            border = BorderStroke(1.dp, extended.cardBorder)
                        ) {
                            Text(
                                text = shortDateFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.sm))

                    // Compact 1-tap mode selector (Jamaat vs Alone)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.tapToMarkDone,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModeTogglePill(
                                label = strings.jamaatCount,
                                icon = Icons.Default.Groups,
                                selected = preferJamaatDefault,
                                onClick = { preferJamaatDefault = true }
                            )
                            ModeTogglePill(
                                label = strings.individualCount,
                                icon = Icons.Default.Person,
                                selected = !preferJamaatDefault,
                                onClick = { preferJamaatDefault = false }
                            )
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.md))

                    // 5 Fard Prayers + Witr
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Waqt.entries.forEach { waqt ->
                            if (waqt == Waqt.WITR) {
                                HorizontalDivider(
                                    color = extended.cardBorder.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            val record = recordsByWaqt[waqt.name]
                            val timeMillis = schedule?.let { PrayerTimeEngine.timeForWaqt(it, waqt) } ?: 0L
                            val timeLabel = if (timeMillis > 0L) {
                                localizeDigits(
                                    PrayerTimeEngine.formatTime(timeMillis, state.prayerSettings.timezoneId),
                                    isBn
                                )
                            } else "--:--"

                            SchedulePrayerRow(
                                waqt = waqt,
                                timeLabel = timeLabel,
                                record = record,
                                isNext = next?.waqt == waqt,
                                strings = strings,
                                isBn = isBn,
                                onOneTapConfirm = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOneTapConfirm(waqt, preferJamaatDefault)
                                },
                                onOpenDetail = { editingWaqt = waqt }
                            )
                        }
                    }
                }
            }

            // 5. Islamic Tools Bento Row (4 Primary Tiles + Compact Secondary Links)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                    ) {
                        BentoToolTile(
                            title = strings.qiblaDirection,
                            subtitle = "${qibla.localized(isBn)}°",
                            icon = Icons.Default.Explore,
                            accentColor = Color(0xFF38BDF8),
                            onClick = onNavigateToQiblaTasbih,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_qibla")
                        )
                        BentoToolTile(
                            title = strings.duaCollectionLabel,
                            subtitle = null,
                            icon = Icons.Default.Book,
                            accentColor = Color(0xFFA78BFA),
                            onClick = onNavigateToLibrary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_library")
                        )
                        BentoToolTile(
                            title = strings.tasbihCounterLabel,
                            subtitle = null,
                            icon = Icons.Default.AutoAwesome,
                            accentColor = Color(0xFF34D399),
                            onClick = onNavigateToQiblaTasbih,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_qibla_tasbih")
                        )
                        BentoToolTile(
                            title = strings.diaryAndRamadan,
                            subtitle = null,
                            icon = Icons.Default.NightsStay,
                            accentColor = extended.goldHighlight,
                            onClick = onNavigateToDiaryRamadan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_ramadan")
                        )
                    }

                    // Secondary Utility Chips (Qada & Backup)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                    ) {
                        CompactUtilityPill(
                            title = strings.qadaManager,
                            icon = Icons.Default.History,
                            onClick = onNavigateToQada,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_qada")
                        )
                        CompactUtilityPill(
                            title = strings.backupAndExport,
                            icon = Icons.Default.CloudDone,
                            onClick = onNavigateToBackupExport,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_backup")
                        )
                    }
                }
            }

            // 6. Weekly Consistency Mini Chart
            item {
                val weekly = state.analytics?.weeklyPoints.orEmpty()
                PremiumCard {
                    SectionHeader(title = strings.weeklyProgress)
                    Spacer(Modifier.height(SalahSpacing.md))
                    if (weekly.isEmpty()) {
                        Text(
                            text = strings.noRecordLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val completedColor = extended.statusDone
                        val trackColor = extended.surfaceLevel2
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                        ) {
                            val count = weekly.size
                            val slot = size.width / count
                            val barW = slot * 0.42f
                            weekly.forEachIndexed { idx, pt ->
                                val x = idx * slot + (slot - barW) / 2f
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                    cornerRadius = CornerRadius(18f, 18f)
                                )
                                val h = size.height * (pt.percentage / 100f)
                                if (h > 0f) {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = if (pt.fardCompleted >= 5) {
                                                listOf(completedColor, primaryColor)
                                            } else {
                                                listOf(primaryColor.copy(alpha = 0.85f), primaryColor)
                                            }
                                        ),
                                        topLeft = Offset(x, size.height - h),
                                        size = Size(barW, h),
                                        cornerRadius = CornerRadius(18f, 18f)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(SalahSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            weekly.forEach { pt ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${pt.fardCompleted.localized(isBn)}/${5.localized(isBn)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = localizeDigits(pt.shortLabel, isBn),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Daily Reflection & AI Assistant Entry
            item {
                PremiumCard(
                    containerColor = extended.paperCard,
                    borderColor = extended.goldHighlight.copy(alpha = 0.30f),
                    modifier = Modifier.animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                        ) {
                            Surface(
                                color = extended.goldSoftContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.FormatQuote,
                                        contentDescription = null,
                                        tint = extended.goldHighlight,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.aiInsight,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = onRefreshMotivation,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = strings.inspireMoreLabel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.inspireMoreLabel)
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.xs))
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = AmiriArabicFamily,
                        fontSize = 19.sp,
                        lineHeight = 30.sp,
                        color = extended.goldHighlight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(SalahSpacing.xs))
                    Text(
                        text = dailyMotivation ?: strings.motivationFallback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(SalahSpacing.md))
                    SecondaryButton(
                        text = strings.aiAssistantTitle,
                        icon = Icons.Default.AutoAwesome,
                        onClick = onNavigateToAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_open_ai_button")
                    )
                }
                Spacer(Modifier.height(SalahSpacing.md))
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
private fun HeroIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    showBadgeDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            if (showBadgeDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(7.dp)
                        .background(EmeraldVibrant, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun MosqueMiniEmblem(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.90f)
            lineTo(w * 0.12f, h * 0.45f)
            lineTo(w * 0.18f, h * 0.30f)
            lineTo(w * 0.24f, h * 0.45f)
            lineTo(w * 0.24f, h * 0.65f)
            quadraticTo(w * 0.50f, h * 0.20f, w * 0.76f, h * 0.65f)
            lineTo(w * 0.76f, h * 0.45f)
            lineTo(w * 0.82f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.45f)
            lineTo(w * 0.88f, h * 0.90f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun HighlightMetricCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    PremiumCard(
        shape = SalahRadius.inner,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = iconTint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subtitleColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniBreakdownPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ModeTogglePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extended = SalahTheme.colors
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else extended.surfaceLevel2,
        shape = SalahRadius.pill,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else extended.cardBorder
        ),
        modifier = Modifier
            .clip(SalahRadius.pill)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SchedulePrayerRow(
    waqt: Waqt,
    timeLabel: String,
    record: DailyPrayerRecordEntity?,
    isNext: Boolean,
    strings: AppStrings,
    isBn: Boolean,
    onOneTapConfirm: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val extended = SalahTheme.colors
    val status = record?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
    val isCompleted = status.isAnyCompleted

    val (waqtIcon, waqtIconTint) = when (waqt) {
        Waqt.FAJR -> Icons.Outlined.WbTwilight to Color(0xFFFBBF24)
        Waqt.DHUHR -> Icons.Outlined.WbSunny to Color(0xFFF59E0B)
        Waqt.ASR -> Icons.Outlined.Brightness6 to Color(0xFFFCD34D)
        Waqt.MAGHRIB -> Icons.Outlined.WbTwilight to Color(0xFFFB923C)
        Waqt.ISHA -> Icons.Outlined.NightsStay to Color(0xFF60A5FA)
        Waqt.WITR -> Icons.Outlined.AutoAwesome to extended.statusNafl
    }

    val rowBg by animateColorAsState(
        targetValue = when {
            isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            isCompleted -> extended.statusDone.copy(alpha = 0.06f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "prayer_row_bg"
    )

    val rowBorder = when {
        isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        isCompleted -> extended.statusDone.copy(alpha = 0.20f)
        else -> Color.Transparent
    }

    Surface(
        color = rowBg,
        shape = SalahRadius.inner,
        border = if (rowBorder != Color.Transparent) BorderStroke(1.dp, rowBorder) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(SalahRadius.inner)
            .clickable(onClick = onOpenDetail)
            .testTag("prayer_card_${waqt.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Time-of-day Icon + Waqt Name + Rakat
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1.2f)
            ) {
                Icon(
                    imageVector = waqtIcon,
                    contentDescription = null,
                    tint = waqtIconTint,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = strings.waqtName(waqt),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (waqt.isFard) "${waqt.defaultFard.localized(isBn)} ${strings.fard}"
                        else "${waqt.defaultWitr.localized(isBn)} ${strings.witr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Center: Prayer Time
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(0.9f)
            )

            // Right: Status Action Pill
            Box(
                modifier = Modifier.weight(1.1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isCompleted) {
                    val pillColor = if (status == PrayerStatus.QADA) extended.statusQada else extended.statusDone
                    val label = when (status) {
                        PrayerStatus.JAMAAT -> strings.jamaatCount
                        PrayerStatus.QADA -> strings.statusQada
                        else -> strings.doneShortLabel
                    }
                    Surface(
                        color = pillColor.copy(alpha = 0.18f),
                        shape = SalahRadius.pill,
                        border = BorderStroke(1.dp, pillColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(SalahRadius.pill)
                            .clickable(onClick = onOpenDetail)
                            .testTag("update_prayer_${waqt.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = pillColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = pillColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    val pendingColor = when {
                        status == PrayerStatus.QADA_AUTO -> extended.statusMissed
                        isNext -> extended.goldHighlight
                        else -> extended.statusPending
                    }
                    val label = when (status) {
                        PrayerStatus.QADA_AUTO -> strings.statusQadaAuto
                        PrayerStatus.NOT_APPLICABLE -> strings.statusNotApplicable
                        else -> strings.statusNotPrayed
                    }
                    Surface(
                        color = if (isNext) extended.goldHighlight.copy(alpha = 0.14f) else extended.surfaceLevel2,
                        shape = SalahRadius.pill,
                        border = BorderStroke(1.dp, pendingColor.copy(alpha = if (isNext) 0.7f else 0.4f)),
                        modifier = Modifier
                            .clip(SalahRadius.pill)
                            .clickable(onClick = onOneTapConfirm)
                            .testTag("confirm_prayer_${waqt.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (status == PrayerStatus.QADA_AUTO) Icons.Default.WarningAmber else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = pendingColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNext) extended.goldHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoToolTile(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = SalahTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bento_scale"
    )

    Surface(
        color = extended.surfaceLevel1,
        shape = SalahRadius.inner,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(SalahRadius.inner)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CompactUtilityPill(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = SalahTheme.colors
    Surface(
        color = extended.surfaceLevel1,
        shape = SalahRadius.inner,
        border = BorderStroke(1.dp, extended.cardBorder),
        modifier = modifier
            .clip(SalahRadius.inner)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

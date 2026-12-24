package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.Waqt
import com.example.domain.AnalyticsCalculator
import com.example.domain.AutoQadaReconciler
import com.example.domain.HijriCalendarHelper
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.PremiumCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    dateKey: String,
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    onEditWaqt: (Waqt) -> Unit,
    onUndoLastPrayer: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extended = SalahTheme.colors
    val dateMillis = remember(dateKey, state.prayerSettings.timezoneId) {
        com.example.domain.PrayerTimeEngine.parseDateOrNull(dateKey, state.prayerSettings.timezoneId)?.time
            ?: state.nowMillis
    }
    val hijriLabel = remember(dateMillis, state.prayerSettings.timezoneId, isBn) {
        localizeDigits(HijriCalendarHelper.fromMillis(dateMillis, state.prayerSettings.timezoneId).formatted(isBn), isBn)
    }

    val dayRecords = remember(state.allPrayerRecords, dateKey) {
        state.allPrayerRecords.filter { it.dateKey == dateKey }
    }
    val recordMap = remember(dayRecords) { dayRecords.associateBy { it.waqt } }
    val templateMap = remember(state.rakatTemplates) { state.rakatTemplates.associateBy { it.waqt } }
    val daySummary = remember(dateKey, dayRecords) {
        AnalyticsCalculator.calculateDailySummary(dateKey, dayRecords)
    }
    val excused = remember(state.excusedPeriods, dateKey) {
        AutoQadaReconciler.isDateExcused(dateKey, state.excusedPeriods)
    }

    val dayAmalMap = remember(state.allAmalRecords, dateKey) {
        state.allAmalRecords.filter { it.dateKey == dateKey }.associateBy { it.targetId }
    }
    val activeTargets = remember(state.amalTargets) { state.amalTargets.filter { it.active } }
    val amalRate = remember(dateKey, state.amalTargets, state.allAmalRecords) {
        AnalyticsCalculator.calculateAmalRateForDate(dateKey, state.amalTargets, state.allAmalRecords)
    }
    val dayQadaLogs = remember(state.qadaLogs, dateKey) {
        state.qadaLogs.filter { it.dateKey == dateKey }
    }
    val dayAuditLogs = remember(state.prayerAuditLogs, dateKey) {
        state.prayerAuditLogs.filter { it.dateKey == dateKey }.take(10)
    }
    val dayDiary = remember(state.diaryEntries, dateKey) {
        state.diaryEntries.firstOrNull { it.dateKey == dateKey }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SalahRadius.sheet,
        containerColor = extended.surfaceLevel1,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SalahSpacing.xl, vertical = SalahSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.dayDetailTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${localizeDigits(dateKey, isBn)} • $hijriLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (state.canUndoPrayer && onUndoLastPrayer != null) {
                    TextButton(
                        onClick = onUndoLastPrayer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("day_detail_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undoAction, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.undoAction)
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancel)
                }
            }

            if (excused != null) {
                Surface(
                    color = extended.surfaceLevel2,
                    shape = SalahRadius.pill,
                    border = BorderStroke(1.dp, extended.cardBorder)
                ) {
                    Text(
                        text = strings.excusedBadgeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Overview Strip
            PremiumCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                shape = SalahRadius.inner,
                contentPadding = PaddingValues(SalahSpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DayMetricChip(
                        label = strings.fard,
                        value = "${daySummary.fardPrayedCount.localized(isBn)}/${5.localized(isBn)}"
                    )
                    DayMetricChip(
                        label = strings.jamaatCount,
                        value = daySummary.jamaatCount.localized(isBn)
                    )
                    DayMetricChip(
                        label = strings.sunnahNaflRakat,
                        value = "${(daySummary.sunnahAndNaflRakat + daySummary.witrRakat).localized(isBn)}"
                    )
                    DayMetricChip(
                        label = strings.dailyAmalNav,
                        value = "${amalRate.localized(isBn)}%"
                    )
                }
            }

            // 1. All 5 Fard Prayers + Witr with prayed vs template target & notes
            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                SectionHeader(title = strings.todaysPrayers)
                Waqt.entries.forEach { waqt ->
                    val rec = recordMap[waqt.name]
                    val tmpl = templateMap[waqt.name]
                    val st = rec?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
                    val timing = rec?.let { PrayerTiming.fromNameOrDefault(it.prayerTiming) }
                    val targetFard = tmpl?.fardRakat ?: waqt.defaultFard
                    val targetSunnah = ((if (tmpl?.trackSunnahBefore != false) (tmpl?.sunnahBefore ?: waqt.defaultSunnahBefore) else 0) +
                        (if (tmpl?.trackSunnahAfter != false) (tmpl?.sunnahAfter ?: waqt.defaultSunnahAfter) else 0))
                    val targetWitr = if (waqt == Waqt.ISHA || waqt == Waqt.WITR) (tmpl?.witrRakat ?: waqt.defaultWitr) else 0

                    val prayedFard = rec?.fardRakat ?: 0
                    val prayedSunnah = (rec?.sunnahBefore ?: 0) + (rec?.sunnahAfter ?: 0)
                    val prayedNafl = rec?.naflRakat ?: 0
                    val prayedWitr = rec?.witrRakat ?: 0

                    PremiumCard(
                        containerColor = extended.surfaceLevel2,
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md),
                        onClick = { onEditWaqt(waqt) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.waqtName(waqt),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusBadge(st, strings.statusName(st))
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = strings.edit,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = buildString {
                                if (waqt.isFard) {
                                    append("${strings.fard}: ${prayedFard.localized(isBn)}/${targetFard.localized(isBn)}")
                                    append("  •  ${strings.sunnahBefore.substringBefore(" ")}: ${prayedSunnah.localized(isBn)}/${targetSunnah.localized(isBn)}")
                                }
                                if (waqt == Waqt.ISHA || waqt == Waqt.WITR) {
                                    if (isNotEmpty()) append("  •  ")
                                    append("${strings.witr}: ${prayedWitr.localized(isBn)}/${targetWitr.localized(isBn)}")
                                }
                                if (prayedNafl > 0) {
                                    if (isNotEmpty()) append("  •  ")
                                    append("${strings.nafl}: ${prayedNafl.localized(isBn)}")
                                }
                                if (timing != null && st.isAnyCompleted) {
                                    if (isNotEmpty()) append("  •  ")
                                    append(if (timing == PrayerTiming.LATE) strings.timingLate else strings.timingOnTime)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!rec?.howPrayedNote.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = rec!!.howPrayedNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (!rec?.note.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${strings.notesLabel}: ${rec!!.note}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 2. Masnun & Daily Amal List
            if (activeTargets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                    SectionHeader(title = strings.masnunAmalLabel)
                    PremiumCard(
                        containerColor = extended.surfaceLevel2,
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        activeTargets.forEachIndexed { idx, target ->
                            val rec = dayAmalMap[target.id]
                            val count = rec?.completedCount ?: 0
                            val done = rec?.completed == true || count >= target.dailyTarget
                            val progress = (count.toFloat() / target.dailyTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (done) extended.statusDone else extended.statusPending,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isBn) target.titleBn else target.titleEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "${count.localized(isBn)}/${target.dailyTarget.localized(isBn)} ${if (isBn) target.unitBn else target.unitEn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (done) extended.statusDone else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    trackColor = extended.surfaceLevel3,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(SalahRadius.pill)
                                )
                            }
                            if (idx < activeTargets.lastIndex) {
                                HorizontalDivider(
                                    color = extended.cardBorder,
                                    modifier = Modifier.padding(vertical = SalahSpacing.sm)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Qada Logs on this date
            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                SectionHeader(title = strings.qadaLogsLabel)
                if (dayQadaLogs.isEmpty()) {
                    Text(
                        text = strings.emptyQadaLogs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    PremiumCard(
                        containerColor = extended.surfaceLevel2,
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        dayQadaLogs.forEach { log ->
                            val w = Waqt.fromNameOrNull(log.waqt) ?: Waqt.FAJR
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.History,
                                        contentDescription = null,
                                        tint = extended.statusQada,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(strings.waqtName(w), style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "+${log.countCompleted.localized(isBn)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extended.statusQada,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 4. Prayer Audit Logs for this date
            if (dayAuditLogs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                    SectionHeader(title = strings.auditLogTitle)
                    PremiumCard(
                        containerColor = extended.surfaceLevel2,
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        dayAuditLogs.forEachIndexed { idx, log ->
                            val w = Waqt.fromNameOrNull(log.waqt) ?: Waqt.FAJR
                            val prevSt = PrayerStatus.fromNameOrDefault(log.previousStatus)
                            val newSt = PrayerStatus.fromNameOrDefault(log.newStatus)
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    text = "${strings.waqtName(w)}: ${strings.statusName(prevSt)} → ${strings.statusName(newSt)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${log.source} • ${log.reason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (idx < dayAuditLogs.lastIndex) {
                                HorizontalDivider(color = extended.cardBorder)
                            }
                        }
                    }
                }
            }

            // 5. Diary & Ramadan entry for this date
            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                SectionHeader(title = strings.diarySectionLabel)
                if (dayDiary == null) {
                    Text(
                        text = strings.emptyDiaryHistory,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    PremiumCard(
                        containerColor = extended.paperCard,
                        borderColor = extended.goldHighlight.copy(alpha = 0.3f),
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.NightsStay,
                                    contentDescription = null,
                                    tint = extended.goldHighlight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.diarySectionLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (dayDiary.ramadanFasted || dayDiary.taraweehRakat > 0 || dayDiary.quranJuz > 0) {
                                Surface(
                                    color = extended.goldSoftContainer,
                                    shape = SalahRadius.pill,
                                    border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = buildString {
                                            if (dayDiary.ramadanFasted) append(strings.fastedBadge)
                                            if (dayDiary.taraweehRakat > 0) {
                                                if (isNotEmpty()) append(" • ")
                                                append("${strings.taraweehRakatLabel}: ${dayDiary.taraweehRakat.localized(isBn)}")
                                            }
                                            if (dayDiary.quranJuz > 0) {
                                                if (isNotEmpty()) append(" • ")
                                                append("${strings.quranJuzLabel}: ${dayDiary.quranJuz.localized(isBn)}")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        if (dayDiary.goodDeed.isNotBlank()) {
                            Spacer(Modifier.height(SalahSpacing.sm))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("${strings.goodDeedLabel}: ${dayDiary.goodDeed}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (dayDiary.improvementGoal.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("${strings.tomorrowGoalLabel}: ${dayDiary.improvementGoal}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (dayDiary.lessonLearned.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${strings.lessonLearnedLabel}: ${dayDiary.lessonLearned}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(SalahSpacing.lg))
        }
    }
}

@Composable
private fun DayMetricChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerMode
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
import com.example.ui.components.EmptyState
import com.example.ui.components.PrayerDetailBottomSheet
import com.example.ui.components.PremiumCard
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarAnalyticsScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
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
    onUndoLastPrayer: () -> Unit = {}
) {
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    var selectedTab by remember { mutableIntStateOf(0) }
    var fullDetailDateKey by remember { mutableStateOf<String?>(null) }
    var editingPair by remember { mutableStateOf<Pair<String, Waqt>?>(null) }

    val tabs = listOf(strings.calendarTab, strings.historyTab, strings.analyticsTab)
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
                        text = strings.navCalendar,
                        fontWeight = FontWeight.Bold
                    )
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
                    testTagPrefix = "calendar_tab",
                    modifier = Modifier.padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm)
                )

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "calendar_tabs"
                ) { tabIdx ->
                    when (tabIdx) {
                        0 -> CalendarMonthTab(
                            state = state,
                            strings = strings,
                            isBn = isBn,
                            onEditWaqt = { dk, w -> editingPair = dk to w },
                            onOpenDayDetail = { dk -> fullDetailDateKey = dk }
                        )
                        1 -> HistoryListTab(
                            state = state,
                            strings = strings,
                            isBn = isBn,
                            onOpenDayDetail = { dk -> fullDetailDateKey = dk }
                        )
                        else -> AnalyticsChartsTab(
                            state = state,
                            strings = strings,
                            isBn = isBn
                        )
                    }
                }
            }
        }
    }

    fullDetailDateKey?.let { dk ->
        DayDetailSheet(
            dateKey = dk,
            state = state,
            strings = strings,
            isBn = isBn,
            onEditWaqt = { waqt -> editingPair = dk to waqt },
            onUndoLastPrayer = onUndoLastPrayer,
            onDismiss = { fullDetailDateKey = null }
        )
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

@Composable
private fun CalendarMonthTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    onEditWaqt: (String, Waqt) -> Unit,
    onOpenDayDetail: (String) -> Unit
) {
    val extended = SalahTheme.colors
    val tz = TimeZone.getTimeZone(state.prayerSettings.timezoneId)
    val sdf = remember(tz) { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz } }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDateKey by remember { mutableStateOf(state.todayDateKey) }

    val monthCal = remember(state.todayDateKey, monthOffset) {
        Calendar.getInstance(tz).apply {
            time = sdf.parse(state.todayDateKey) ?: Date()
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }

    val monthTitle = remember(monthCal.timeInMillis, isBn) {
        val raw = SimpleDateFormat("MMMM yyyy", Locale.US).apply { timeZone = tz }.format(monthCal.time)
        localizeDigits(raw, isBn)
    }
    val monthPrefix = remember(monthCal.timeInMillis) {
        SimpleDateFormat("yyyy-MM", Locale.US).apply { timeZone = tz }.format(monthCal.time)
    }

    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 1
    val recordsByDate = remember(state.allPrayerRecords) {
        state.allPrayerRecords.groupBy { it.dateKey }
    }

    val selectedDayRecords = recordsByDate[selectedDateKey].orEmpty()
    val selectedSummary = AnalyticsCalculator.calculateDailySummary(selectedDateKey, selectedDayRecords)
    val selectedAmalRate = AnalyticsCalculator.calculateAmalRateForDate(
        selectedDateKey,
        state.amalTargets,
        state.allAmalRecords
    )

    val monthRecords = state.allPrayerRecords.filter { it.dateKey.startsWith(monthPrefix) && it.waqt != Waqt.WITR.name }
    val monthPrayedFard = monthRecords.count { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }
    val monthFardRakat = monthRecords.filter { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }.sumOf { it.fardRakat }
    val monthSunnahRakat = state.allPrayerRecords.filter { it.dateKey.startsWith(monthPrefix) }.sumOf { it.sunnahBefore + it.sunnahAfter }
    val monthNaflRakat = state.allPrayerRecords.filter { it.dateKey.startsWith(monthPrefix) }.sumOf { it.naflRakat }
    val monthJamaat = monthRecords.count { it.inJamaat && PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }
    val monthQada = monthRecords.count { it.status == PrayerStatus.QADA.name }

    val weekdayLabels = remember(isBn) {
        if (isBn) listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
        else listOf("S", "M", "T", "W", "T", "F", "S")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
    ) {
        // Monthly Calendar Grid
        item {
            PremiumCard(contentPadding = PaddingValues(SalahSpacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { monthOffset-- },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { monthOffset++ },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }

                Spacer(Modifier.height(SalahSpacing.sm))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    weekdayLabels.forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(SalahSpacing.sm))

                val totalCells = firstDayOfWeek + daysInMonth
                val rows = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (c in 0 until 7) {
                                val dayNum = r * 7 + c - firstDayOfWeek + 1
                                if (dayNum in 1..daysInMonth) {
                                    val dk = String.format(Locale.US, "%s-%02d", monthPrefix, dayNum)
                                    val dayRecs = recordsByDate[dk].orEmpty().filter { it.waqt != Waqt.WITR.name }
                                    val count = dayRecs.count {
                                        PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard
                                    }
                                    val hasQadaAuto = dayRecs.any { it.status == PrayerStatus.QADA_AUTO.name }
                                    val isExcused = AutoQadaReconciler.isDateExcused(dk, state.excusedPeriods) != null ||
                                        (dayRecs.isNotEmpty() && dayRecs.all { it.status == PrayerStatus.NOT_APPLICABLE.name })
                                    val isToday = dk == state.todayDateKey
                                    val isSelected = dk == selectedDateKey

                                    val cellBg = when {
                                        isExcused -> extended.surfaceLevel3.copy(alpha = 0.7f)
                                        count >= 5 -> extended.statusDone.copy(alpha = 0.22f)
                                        count in 1..4 -> extended.goldHighlight.copy(alpha = 0.22f)
                                        hasQadaAuto -> extended.statusMissed.copy(alpha = 0.18f)
                                        else -> extended.surfaceLevel2
                                    }
                                    val cellTextColor = when {
                                        isExcused -> MaterialTheme.colorScheme.onSurfaceVariant
                                        count >= 5 -> extended.statusDone
                                        count in 1..4 -> MaterialTheme.colorScheme.onSurface
                                        hasQadaAuto -> extended.statusMissed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }

                                    val borderColor = when {
                                        isToday -> extended.goldHighlight
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> Color.Transparent
                                    }
                                    val borderWidth = if (isToday || isSelected) 2.dp else 0.dp

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellBg)
                                            .then(
                                                if (borderWidth > 0.dp) {
                                                    Modifier.border(borderWidth, borderColor, RoundedCornerShape(12.dp))
                                                } else Modifier
                                            )
                                            .clickable { selectedDateKey = dk },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.localized(isBn),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isToday || isSelected || count >= 5) FontWeight.Bold else FontWeight.Medium,
                                            color = cellTextColor
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(SalahSpacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot(extended.statusDone, strings.allFivePrayed)
                    LegendDot(extended.goldHighlight, strings.partialPrayed)
                    LegendDot(extended.surfaceLevel2, strings.noRecordLabel)
                }
            }
        }

        // Selected Day Summary + Open Full Day Detail
        item {
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizeDigits(selectedDateKey, isBn),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedSummary.fardPrayedCount.localized(isBn)}/${5.localized(isBn)} ${strings.fard} • ${selectedSummary.fardRakatPrayed.localized(isBn)} ${strings.rakatUnit} • ${strings.jamaatCount}: ${selectedSummary.jamaatCount.localized(isBn)} • ${selectedAmalRate.localized(isBn)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(SalahSpacing.md))

                val map = selectedDayRecords.associateBy { it.waqt }
                Waqt.entries.forEach { w ->
                    val rec = map[w.name]
                    val st = rec?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SalahRadius.inner)
                            .clickable { onEditWaqt(selectedDateKey, w) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.waqtName(w),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (rec != null) {
                                val sunnahSum = (rec.sunnahBefore + rec.sunnahAfter).localized(isBn)
                                Text(
                                    text = "${strings.fard}: ${rec.fardRakat.localized(isBn)} • ${strings.sunnahBefore.substringBefore(" ")}: $sunnahSum • ${strings.nafl}: ${rec.naflRakat.localized(isBn)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(st, strings.statusName(st))
                    }
                }

                Spacer(Modifier.height(SalahSpacing.md))
                SecondaryButton(
                    text = strings.viewFullDayDetail,
                    icon = Icons.Default.OpenInNew,
                    onClick = { onOpenDayDetail(selectedDateKey) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_full_day_detail_button")
                )
            }
        }

        // Monthly Summary Card
        item {
            PremiumCard {
                SectionHeader(title = monthTitle)
                Spacer(Modifier.height(SalahSpacing.sm))
                SummaryRow(strings.totalFardPrayersLabel, "${monthPrayedFard.localized(isBn)} / ${(daysInMonth * 5).localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.totalFardRakatLabel, "${monthFardRakat.localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.totalSunnahRakatLabel, "${monthSunnahRakat.localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.totalNaflRakatLabel, "${monthNaflRakat.localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.jamaatCount, "${monthJamaat.localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.qadaCompletedLabel, "${monthQada.localized(isBn)}")
                Spacer(Modifier.height(4.dp))
                val avgPct = ((monthPrayedFard * 100.0) / (daysInMonth * 5.0)).toInt().coerceIn(0, 100)
                SummaryRow(strings.dailyAverageLabel, "${avgPct.localized(isBn)}%")
            }
            Spacer(Modifier.height(SalahSpacing.md))
        }
    }
}

@Composable
private fun HistoryListTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean,
    onOpenDayDetail: (String) -> Unit
) {
    val extended = SalahTheme.colors
    val tz = TimeZone.getTimeZone(state.prayerSettings.timezoneId)
    val sdf = remember(tz) { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz } }

    val dateKeys = remember(
        state.allPrayerRecords,
        state.diaryEntries,
        state.qadaLogs,
        state.todayDateKey
    ) {
        (state.allPrayerRecords.map { it.dateKey } +
            state.diaryEntries.map { it.dateKey } +
            state.qadaLogs.map { it.dateKey })
            .distinct()
            .sortedDescending()
    }

    val prayersByDate = remember(state.allPrayerRecords) {
        state.allPrayerRecords.groupBy { it.dateKey }
    }
    val diaryDates = remember(state.diaryEntries) {
        state.diaryEntries.map { it.dateKey }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
    ) {
        if (dateKeys.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.CalendarToday,
                    title = strings.emptyHistoryTitle,
                    subtitle = strings.emptyHistorySubtitle
                )
            }
        } else {
            items(dateKeys, key = { it }) { dk ->
                val dayPrayers = prayersByDate[dk].orEmpty()
                val summary = AnalyticsCalculator.calculateDailySummary(dk, dayPrayers)
                val amalRate = AnalyticsCalculator.calculateAmalRateForDate(
                    dk,
                    state.amalTargets,
                    state.allAmalRecords
                )
                val prayerMap = dayPrayers.associateBy { it.waqt }
                val hasDiary = dk in diaryDates
                val millis = remember(dk, state.prayerSettings.timezoneId) {
                    sdf.parse(dk)?.time ?: state.nowMillis
                }
                val hijri = remember(millis, state.prayerSettings.timezoneId, isBn) {
                    localizeDigits(HijriCalendarHelper.fromMillis(millis, state.prayerSettings.timezoneId).formatted(isBn), isBn)
                }

                val isExcusedDay = AutoQadaReconciler.isDateExcused(dk, state.excusedPeriods) != null ||
                    (dayPrayers.isNotEmpty() && dayPrayers.all { it.status == PrayerStatus.NOT_APPLICABLE.name })
                val dayCardBorder = when {
                    isExcusedDay -> extended.cardBorder
                    summary.fardPrayedCount >= 5 -> extended.statusDone.copy(alpha = 0.5f)
                    summary.qadaAutoCount > 0 -> extended.statusMissed.copy(alpha = 0.45f)
                    summary.fardPrayedCount in 1..4 -> extended.statusQada.copy(alpha = 0.4f)
                    else -> extended.cardBorder
                }

                PremiumCard(
                    onClick = { onOpenDayDetail(dk) },
                    borderColor = dayCardBorder,
                    shape = SalahRadius.inner,
                    contentPadding = PaddingValues(SalahSpacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizeDigits(dk, isBn),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hijri,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (hasDiary) {
                                Surface(
                                    color = extended.goldSoftContainer,
                                    shape = SalahRadius.pill
                                ) {
                                    Icon(
                                        Icons.Default.Book,
                                        contentDescription = strings.diarySectionLabel,
                                        tint = extended.goldHighlight,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(14.dp)
                                    )
                                }
                            }
                            if (isExcusedDay) {
                                Surface(
                                    color = extended.surfaceLevel2,
                                    shape = SalahRadius.pill
                                ) {
                                    Text(
                                        text = strings.excusedBadgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                val badgeBg = when {
                                    summary.fardPrayedCount >= 5 -> extended.statusDone.copy(alpha = 0.16f)
                                    summary.qadaAutoCount > 0 -> extended.statusMissed.copy(alpha = 0.15f)
                                    summary.fardPrayedCount in 1..4 -> extended.statusQada.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                }
                                val badgeFg = when {
                                    summary.fardPrayedCount >= 5 -> extended.statusDone
                                    summary.qadaAutoCount > 0 -> extended.statusMissed
                                    summary.fardPrayedCount in 1..4 -> extended.statusQada
                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                }
                                Surface(
                                    color = badgeBg,
                                    shape = SalahRadius.pill
                                ) {
                                    Text(
                                        text = "${summary.fardPrayedCount.localized(isBn)}/${5.localized(isBn)} ${strings.fard}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.sm))

                    // 5 Waqt + Witr status dots row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Waqt.entries.forEach { w ->
                                val st = prayerMap[w.name]?.let { PrayerStatus.fromNameOrDefault(it.status) }
                                    ?: PrayerStatus.NOT_PRAYED
                                val dotColor = when {
                                    st == PrayerStatus.JAMAAT -> extended.statusJamaat
                                    st.isPrayedAsFard -> extended.statusDone
                                    st == PrayerStatus.QADA -> extended.statusQada
                                    st == PrayerStatus.QADA_AUTO -> extended.statusMissed
                                    else -> extended.surfaceLevel3
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = strings.waqtName(w).take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${strings.sunnahNaflRakat}: ${(summary.sunnahAndNaflRakat + summary.witrRakat).localized(isBn)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${strings.dailyAmalNav}: ${amalRate.localized(isBn)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AnalyticsChartsTab(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean
) {
    val ov = state.analytics
    val extended = SalahTheme.colors
    var selectedWeeklyIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTrendIndex by remember { mutableStateOf<Int?>(null) }
    var selectedYearlyIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SalahSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
    ) {
        if (ov == null || state.allPrayerRecords.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.BarChart,
                    title = strings.emptyAnalyticsTitle,
                    subtitle = strings.emptyAnalyticsSubtitle
                )
            }
            return@LazyColumn
        }

        // Insights Summary Card
        item {
            PremiumCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = strings.worshipInsightsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(SalahSpacing.md))
                val delta = ov.monthlyCompletionRate - ov.previousMonthCompletionRate
                val deltaSign = if (delta >= 0) "+" else ""
                val deltaStr = localizeDigits("$deltaSign$delta%", isBn)
                SummaryRow(strings.mostConsistentWaqt, ov.mostConsistentWaqt?.let { strings.waqtName(it) } ?: "-")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.mostMissedWaqt, ov.mostMissedWaqt?.let { strings.waqtName(it) } ?: "-")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.jamaatRateLabel, "${ov.jamaatPercentage.localized(isBn)}%")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.monthOverMonth, "${ov.monthlyCompletionRate.localized(isBn)}% ($deltaStr)")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.bestWeekday, localizeDigits(ov.bestWeekdayLabel, isBn))
            }
        }

        // Gentle Non-Competitive Worship Milestones / Badges
        if (ov.badges.isNotEmpty()) {
            item {
                PremiumCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = extended.goldHighlight)
                        Text(
                            text = strings.badgesTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(SalahSpacing.md))
                    Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                        ov.badges.forEach { badge ->
                            Surface(
                                color = if (badge.unlocked) extended.goldSoftContainer else extended.surfaceLevel2,
                                shape = SalahRadius.inner,
                                border = BorderStroke(
                                    1.dp,
                                    if (badge.unlocked) extended.goldHighlight.copy(alpha = 0.45f) else extended.cardBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = SalahSpacing.md, vertical = SalahSpacing.sm),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (badge.unlocked) Icons.Default.Verified else Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = if (badge.unlocked) extended.goldHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (isBn) badge.titleBn else badge.titleEn,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isBn) badge.descBn else badge.descEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        color = extended.surfaceLevel1,
                                        shape = SalahRadius.pill
                                    ) {
                                        Text(
                                            text = localizeDigits(badge.progressLabel, isBn),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (badge.unlocked) extended.statusDone else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Interactive Weekly Prayer Completion Bar Chart
        item {
            PremiumCard(modifier = Modifier.animateContentSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.weeklyChartTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val pt = selectedWeeklyIndex?.let { ov.weeklyPoints.getOrNull(it) }
                    if (pt != null) {
                        ChartTooltipPill("${localizeDigits(pt.dateKey, isBn)} • ${pt.fardCompleted.localized(isBn)}/${5.localized(isBn)} (${pt.percentage.localized(isBn)}%)")
                    }
                }
                Text(
                    text = strings.tapChartHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(SalahSpacing.md))

                val primary = MaterialTheme.colorScheme.primary
                val doneColor = extended.statusDone
                val goldColor = extended.goldHighlight
                val track = extended.surfaceLevel2
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .pointerInput(ov.weeklyPoints) {
                            detectTapGestures { offset ->
                                val count = ov.weeklyPoints.size.coerceAtLeast(1)
                                val idx = ((offset.x / size.width) * count).toInt().coerceIn(0, count - 1)
                                selectedWeeklyIndex = if (selectedWeeklyIndex == idx) null else idx
                            }
                        }
                ) {
                    val slot = size.width / ov.weeklyPoints.size.coerceAtLeast(1)
                    val barW = slot * 0.48f
                    ov.weeklyPoints.forEachIndexed { idx, pt ->
                        val x = idx * slot + (slot - barW) / 2f
                        val isSelected = selectedWeeklyIndex == idx
                        drawRoundRect(track, Offset(x, 0f), Size(barW, size.height), CornerRadius(18f, 18f))
                        val h = size.height * (pt.percentage / 100f)
                        if (h > 0f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = if (isSelected) listOf(goldColor, primary)
                                    else listOf(doneColor, primary)
                                ),
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(18f, 18f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(SalahSpacing.sm))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    ov.weeklyPoints.forEachIndexed { idx, pt ->
                        val sel = selectedWeeklyIndex == idx
                        Text(
                            text = "${localizeDigits(pt.shortLabel, isBn)}\n${pt.percentage.localized(isBn)}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 2. Interactive 30-Day Consistency Trend
        item {
            PremiumCard(modifier = Modifier.animateContentSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.monthlyTrendTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val pt = selectedTrendIndex?.let { ov.monthlyPoints.getOrNull(it) }
                    if (pt != null) {
                        ChartTooltipPill("${localizeDigits(pt.dateKey.takeLast(5), isBn)} • ${pt.percentage.localized(isBn)}%")
                    }
                }
                Spacer(Modifier.height(SalahSpacing.md))

                val lineColor = extended.goldHighlight
                val gridColor = extended.cardBorder
                val fillTop = extended.goldHighlight.copy(alpha = 0.25f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .pointerInput(ov.monthlyPoints) {
                            detectTapGestures { offset ->
                                val count = ov.monthlyPoints.size.coerceAtLeast(1)
                                val idx = ((offset.x / size.width) * count).toInt().coerceIn(0, count - 1)
                                selectedTrendIndex = idx
                            }
                        }
                ) {
                    drawLine(gridColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1.dp.toPx())
                    if (ov.monthlyPoints.size >= 2) {
                        val stepX = size.width / (ov.monthlyPoints.size - 1)
                        val linePath = Path()
                        val fillPath = Path()
                        ov.monthlyPoints.forEachIndexed { i, pt ->
                            val x = i * stepX
                            val y = size.height - (size.height * (pt.percentage / 100f))
                            if (i == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, size.height)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            if (i == ov.monthlyPoints.lastIndex) {
                                fillPath.lineTo(x, size.height)
                                fillPath.close()
                            }
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(listOf(fillTop, Color.Transparent))
                        )
                        drawPath(linePath, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                        selectedTrendIndex?.let { sel ->
                            val pt = ov.monthlyPoints.getOrNull(sel)
                            if (pt != null) {
                                val sx = sel * stepX
                                val sy = size.height - (size.height * (pt.percentage / 100f))
                                drawCircle(lineColor, radius = 6.dp.toPx(), center = Offset(sx, sy))
                            }
                        }
                    }
                }
            }
        }

        // 3. Five Waqt Comparison
        item {
            PremiumCard {
                Text(
                    text = strings.waqtComparisonTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(SalahSpacing.md))
                Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)) {
                    ov.waqtStats.forEach { stat ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.waqtName(stat.waqt), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${stat.prayedCount.localized(isBn)}/${30.localized(isBn)} (${stat.percentage.localized(isBn)}%)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            LinearProgressIndicator(
                                progress = { stat.percentage / 100f },
                                trackColor = extended.surfaceLevel3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(SalahRadius.pill)
                            )
                        }
                    }
                }
            }
        }

        // 4. Jamaat vs Individual Donut Chart
        item {
            PremiumCard {
                Text(
                    text = strings.jamaatVsAloneTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(SalahSpacing.md))
                val totalJ = (ov.jamaatTotal + ov.individualTotal).coerceAtLeast(1)
                val jamaatSweep = (ov.jamaatTotal.toFloat() / totalJ) * 360f
                val jamaatColor = extended.statusJamaat
                val indivColor = extended.goldHighlight
                val emptyTrack = extended.surfaceLevel3
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SalahSpacing.xl)
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val stroke = 16.dp.toPx()
                        if (ov.jamaatTotal + ov.individualTotal == 0) {
                            drawArc(emptyTrack, 0f, 360f, false, style = Stroke(stroke))
                        } else {
                            drawArc(jamaatColor, -90f, jamaatSweep, false, style = Stroke(stroke, cap = StrokeCap.Butt))
                            drawArc(indivColor, -90f + jamaatSweep, 360f - jamaatSweep, false, style = Stroke(stroke, cap = StrokeCap.Butt))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                        LegendDot(jamaatColor, "${strings.jamaatCount}: ${ov.jamaatTotal.localized(isBn)}")
                        LegendDot(indivColor, "${strings.individualCount}: ${ov.individualTotal.localized(isBn)}")
                        Text(
                            text = "${strings.statusQada}: ${ov.qadaTotal.localized(isBn)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 5. Rakat Stats + Daily Amal Rate
        item {
            PremiumCard {
                Text(
                    text = strings.rakatStatsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(SalahSpacing.sm))
                SummaryRow(strings.fard, "${ov.monthlyFardRakat.localized(isBn)} ${strings.rakatUnit}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.sunnahBefore.substringBefore(" "), "${ov.monthlySunnahRakat.localized(isBn)} ${strings.rakatUnit}")
                Spacer(Modifier.height(4.dp))
                SummaryRow(strings.nafl, "${ov.monthlyNaflRakat.localized(isBn)} ${strings.rakatUnit}")
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = extended.cardBorder)
                Spacer(Modifier.height(6.dp))
                SummaryRow(strings.dailyAmalSummary, "${ov.amalCompletionRateToday.localized(isBn)}%")
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ov.amalCompletionRateToday / 100f },
                    trackColor = extended.surfaceLevel3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(SalahRadius.pill)
                )
            }
        }

        // 6. Interactive Yearly 12-Month Consistency Chart
        item {
            PremiumCard(modifier = Modifier.animateContentSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.yearlyChartTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val mPair = selectedYearlyIndex?.let { ov.yearlyMonthlyAverages.getOrNull(it) }
                    if (mPair != null) {
                        ChartTooltipPill("${mPair.first} • ${mPair.second.localized(isBn)}%")
                    }
                }
                Spacer(Modifier.height(SalahSpacing.md))
                val barColor = MaterialTheme.colorScheme.primary
                val goldColor = extended.goldHighlight
                val bgColor = extended.surfaceLevel2
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .pointerInput(ov.yearlyMonthlyAverages) {
                            detectTapGestures { offset ->
                                val idx = ((offset.x / size.width) * 12).toInt().coerceIn(0, 11)
                                selectedYearlyIndex = if (selectedYearlyIndex == idx) null else idx
                            }
                        }
                ) {
                    val slot = size.width / 12f
                    val barW = slot * 0.55f
                    ov.yearlyMonthlyAverages.forEachIndexed { i, (_, pct) ->
                        val x = i * slot + (slot - barW) / 2f
                        val isSel = selectedYearlyIndex == i
                        drawRoundRect(bgColor, Offset(x, 0f), Size(barW, size.height), CornerRadius(12f, 12f))
                        val h = size.height * (pct / 100f)
                        if (h > 0f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = if (isSel) listOf(goldColor, barColor) else listOf(barColor.copy(alpha = 0.85f), barColor)
                                ),
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(SalahSpacing.sm))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ov.yearlyMonthlyAverages.forEachIndexed { i, (m, _) ->
                        Text(
                            text = m.take(1),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selectedYearlyIndex == i) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedYearlyIndex == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(SalahSpacing.md))
        }
    }
}

@Composable
private fun ChartTooltipPill(text: String) {
    val extended = SalahTheme.colors
    Surface(
        color = extended.goldSoftContainer,
        shape = SalahRadius.pill,
        border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

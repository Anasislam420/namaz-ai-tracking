package com.example.domain

import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DailyProgressSummary(
    val dateKey: String,
    val fardPrayedCount: Int,
    val totalFardPrayers: Int = 5,
    val fardCompletionPercent: Int,
    val fardRakatPrayed: Int,
    val totalScheduledFardRakat: Int = 17,
    val jamaatCount: Int,
    val individualCount: Int,
    val qadaCount: Int,
    val qadaAutoCount: Int = 0,
    val sunnahAndNaflRakat: Int,
    val witrRakat: Int,
    val witrCompleted: Boolean = false
)

data class DayCompletionPoint(
    val dateKey: String,
    val shortLabel: String,
    val fardCompleted: Int,
    val percentage: Int
)

data class WaqtComparisonStat(
    val waqt: Waqt,
    val prayedCount: Int,
    val totalDays: Int,
    val percentage: Int
)

data class StreakSummary(
    val currentStreakDays: Int,
    val weeklyStreakCount: Int,
    val monthlyStreakCount: Int,
    val personalBestDays: Int
)

data class WorshipBadge(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class AnalyticsOverview(
    val weeklyPoints: List<DayCompletionPoint>,
    val monthlyPoints: List<DayCompletionPoint>,
    val yearlyMonthlyAverages: List<Pair<String, Int>>,
    val waqtStats: List<WaqtComparisonStat>,
    val mostConsistentWaqt: Waqt?,
    val mostMissedWaqt: Waqt?,
    val jamaatTotal: Int,
    val individualTotal: Int,
    val jamaatPercentage: Int,
    val qadaTotal: Int,
    val monthlyFardPrayers: Int,
    val monthlyFardRakat: Int,
    val monthlySunnahRakat: Int,
    val monthlyNaflRakat: Int,
    val monthlyCompletionRate: Int,
    val previousMonthCompletionRate: Int,
    val bestWeekdayLabel: String,
    val streaks: StreakSummary,
    val amalCompletionRateToday: Int,
    val badges: List<WorshipBadge>
)

object AnalyticsCalculator {

    fun calculateDailySummary(dateKey: String, records: List<DailyPrayerRecordEntity>): DailyProgressSummary {
        val dayRecords = records.filter { it.dateKey == dateKey }
        val fardDayRecords = dayRecords.filter { it.waqt != Waqt.WITR.name }
        val prayedFard = fardDayRecords.filter {
            PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard
        }
        val fardCount = prayedFard.size.coerceAtMost(5)
        val fardRakat = prayedFard.sumOf { it.fardRakat }
        val jamaat = prayedFard.count { it.inJamaat || it.status == PrayerStatus.JAMAAT.name }
        val individual = prayedFard.count { !it.inJamaat && it.status != PrayerStatus.JAMAAT.name }
        val qada = dayRecords.count { it.status == PrayerStatus.QADA.name }
        val qadaAuto = dayRecords.count { it.status == PrayerStatus.QADA_AUTO.name }
        val sunnahNafl = dayRecords.sumOf { it.sunnahBefore + it.sunnahAfter + it.naflRakat }
        val witrRec = dayRecords.firstOrNull { it.waqt == Waqt.WITR.name }
        val witrCompleted = witrRec != null && PrayerStatus.fromNameOrDefault(witrRec.status).isAnyCompleted
        val witr = dayRecords.sumOf { it.witrRakat }

        return DailyProgressSummary(
            dateKey = dateKey,
            fardPrayedCount = fardCount,
            fardCompletionPercent = (fardCount * 100) / 5,
            fardRakatPrayed = fardRakat,
            jamaatCount = jamaat,
            individualCount = individual,
            qadaCount = qada,
            qadaAutoCount = qadaAuto,
            sunnahAndNaflRakat = sunnahNafl,
            witrRakat = witr,
            witrCompleted = witrCompleted
        )
    }

    fun calculateAmalRateForDate(
        dateKey: String,
        targets: List<AmalTargetEntity>,
        records: List<AmalRecordEntity>
    ): Int {
        val activeTargets = targets.filter { it.active }
        if (activeTargets.isEmpty()) return 0
        val recordByTarget = records.filter { it.dateKey == dateKey }.associateBy { it.targetId }
        val completed = activeTargets.count { target ->
            val rec = recordByTarget[target.id]
            rec != null && (rec.completed || rec.completedCount >= target.dailyTarget)
        }
        return (completed * 100) / activeTargets.size
    }

    private fun safeParseDate(sdf: SimpleDateFormat, dateKey: String): Date? {
        if (dateKey.isBlank()) return null
        return runCatching { sdf.parse(dateKey.trim()) }.getOrNull()
    }

    fun buildOverview(
        todayDateKey: String,
        timezoneId: String,
        allRecords: List<DailyPrayerRecordEntity>,
        amalTargets: List<AmalTargetEntity>,
        amalRecords: List<AmalRecordEntity>,
        totalQadaCompleted: Int = 0
    ): AnalyticsOverview {
        val tz = PrayerTimeEngine.safeTimeZone(timezoneId)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = tz
        }
        val dayLabelFmt = SimpleDateFormat("EEE", Locale.US).apply { timeZone = tz }
        val monthShortFmt = SimpleDateFormat("MMM", Locale.US).apply { timeZone = tz }

        val todayCal = Calendar.getInstance(tz).apply {
            time = safeParseDate(sdf, todayDateKey) ?: Date()
        }

        val fardRecords = allRecords.filter { it.waqt != Waqt.WITR.name }
        val byDate = fardRecords.groupBy { it.dateKey }

        // Weekly (last 7 days)
        val weeklyPoints = (6 downTo 0).map { offset ->
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val dk = sdf.format(c.time)
            val summary = calculateDailySummary(dk, byDate[dk].orEmpty())
            DayCompletionPoint(
                dateKey = dk,
                shortLabel = dayLabelFmt.format(c.time),
                fardCompleted = summary.fardPrayedCount,
                percentage = summary.fardCompletionPercent
            )
        }

        // Monthly (last 30 days)
        val monthlyPoints = (29 downTo 0).map { offset ->
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val dk = sdf.format(c.time)
            val summary = calculateDailySummary(dk, byDate[dk].orEmpty())
            DayCompletionPoint(
                dateKey = dk,
                shortLabel = dk.takeLast(2),
                fardCompleted = summary.fardPrayedCount,
                percentage = summary.fardCompletionPercent
            )
        }

        // Current & Previous Calendar Month comparison
        val normalizedTodayKey = sdf.format(todayCal.time)
        val currentMonthPrefix = normalizedTodayKey.take(7)
        val prevCal = (todayCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val prevMonthPrefix = sdf.format(prevCal.time).take(7)

        val currentMonthRecords = fardRecords.filter { it.dateKey.startsWith(currentMonthPrefix) }
        val prevMonthRecords = fardRecords.filter { it.dateKey.startsWith(prevMonthPrefix) }

        val daysElapsedThisMonth = todayCal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        val daysInPrevMonth = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)

        val currentMonthFardPrayed = currentMonthRecords.count { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }
        val prevMonthFardPrayed = prevMonthRecords.count { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }

        val monthlyRate = ((currentMonthFardPrayed * 100.0) / (daysElapsedThisMonth * 5.0)).toInt().coerceIn(0, 100)
        val prevMonthRate = ((prevMonthFardPrayed * 100.0) / (daysInPrevMonth * 5.0)).toInt().coerceIn(0, 100)

        // Yearly monthly averages
        val currentYear = todayCal.get(Calendar.YEAR)
        val yearlyMonthlyAverages = (0..11).map { mIdx ->
            val calM = Calendar.getInstance(tz).apply {
                set(Calendar.YEAR, currentYear)
                set(Calendar.MONTH, mIdx)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val prefix = String.format(Locale.US, "%04d-%02d", currentYear, mIdx + 1)
            val recs = fardRecords.filter { it.dateKey.startsWith(prefix) }
            val daysInM = if (mIdx == todayCal.get(Calendar.MONTH)) daysElapsedThisMonth else calM.getActualMaximum(Calendar.DAY_OF_MONTH)
            val prayed = recs.count { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }
            val pct = if (mIdx > todayCal.get(Calendar.MONTH)) 0 else ((prayed * 100.0) / (daysInM * 5.0)).toInt().coerceIn(0, 100)
            monthShortFmt.format(calM.time) to pct
        }

        // Five Waqt comparison over last 30 days
        val last30Keys = monthlyPoints.map { it.dateKey }.toSet()
        val last30Records = fardRecords.filter { it.dateKey in last30Keys }
        val waqtStats = Waqt.fardEntries.map { waqt ->
            val count = last30Records.count {
                it.waqt == waqt.name && PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard
            }
            WaqtComparisonStat(
                waqt = waqt,
                prayedCount = count,
                totalDays = 30,
                percentage = (count * 100) / 30
            )
        }
        val mostConsistent = waqtStats.maxByOrNull { it.prayedCount }?.takeIf { it.prayedCount > 0 }?.waqt
        val mostMissed = waqtStats.minByOrNull { it.prayedCount }?.waqt

        // Jamaat vs Individual (last 30 days)
        val prayedLast30 = last30Records.filter { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }
        val jamaatTotal = prayedLast30.count { it.inJamaat || it.status == PrayerStatus.JAMAAT.name }
        val individualTotal = prayedLast30.size - jamaatTotal
        val jamaatPct = if (prayedLast30.isNotEmpty()) ((jamaatTotal * 100) / prayedLast30.size) else 0
        val qadaTotal = allRecords.count { it.status == PrayerStatus.QADA.name }

        // Weekday regularity
        val weekdayTotals = mutableMapOf<String, Int>()
        last30Records.filter { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }.forEach { rec ->
            val d = safeParseDate(sdf, rec.dateKey) ?: return@forEach
            val label = dayLabelFmt.format(d)
            weekdayTotals[label] = (weekdayTotals[label] ?: 0) + 1
        }
        val bestWeekday = weekdayTotals.maxByOrNull { it.value }?.key ?: "-"

        // Streaks
        val streaks = calculateStreaks(todayDateKey, sdf, byDate)

        // Gentle non-competitive milestone badges
        val fajr30 = waqtStats.firstOrNull { it.waqt == Waqt.FAJR }?.prayedCount ?: 0
        val sunnahTotalAll = allRecords.sumOf { it.sunnahBefore + it.sunnahAfter }
        val totalQadaEver = maxOf(qadaTotal, totalQadaCompleted)
        val badges = listOf(
            WorshipBadge(
                id = "streak_7",
                titleEn = "7-Day Steadfastness",
                titleBn = "৭ দিনের ধারাবাহিকতা",
                descEn = "Complete 5 Fard prayers for 7 consecutive days",
                descBn = "টানা ৭ দিন ৫ ওয়াক্ত ফরজ আদায়",
                unlocked = streaks.personalBestDays >= 7,
                progressLabel = "${minOf(streaks.personalBestDays, 7)}/7"
            ),
            WorshipBadge(
                id = "fajr_guardian",
                titleEn = "Fajr Guardian",
                titleBn = "ফজর প্রহরী",
                descEn = "Pray 15 Fajr prayers within 30 days",
                descBn = "৩০ দিনে কমপক্ষে ১৫ দিন ফজর আদায়",
                unlocked = fajr30 >= 15,
                progressLabel = "${minOf(fajr30, 15)}/15"
            ),
            WorshipBadge(
                id = "jamaat_companion",
                titleEn = "Jamaat Companion",
                titleBn = "জামাত সঙ্গী",
                descEn = "Pray 25 prayers in congregation",
                descBn = "২৫ ওয়াক্ত নামাজ জামাতে আদায়",
                unlocked = jamaatTotal >= 25,
                progressLabel = "${minOf(jamaatTotal, 25)}/25"
            ),
            WorshipBadge(
                id = "qada_conqueror",
                titleEn = "Qada Resolve",
                titleBn = "কাজা সংকল্প",
                descEn = "Make up 10 missed prayers",
                descBn = "১০টি কাজা নামাজ আদায় সম্পন্ন",
                unlocked = totalQadaEver >= 10,
                progressLabel = "${minOf(totalQadaEver, 10)}/10"
            ),
            WorshipBadge(
                id = "sunnah_lover",
                titleEn = "Sunnah Nurture",
                titleBn = "সুন্নাহ চর্চা",
                descEn = "Record 50 Sunnah rakat",
                descBn = "মোট ৫০ রাকাত সুন্নত আদায়",
                unlocked = sunnahTotalAll >= 50,
                progressLabel = "${minOf(sunnahTotalAll, 50)}/50"
            )
        )

        return AnalyticsOverview(
            weeklyPoints = weeklyPoints,
            monthlyPoints = monthlyPoints,
            yearlyMonthlyAverages = yearlyMonthlyAverages,
            waqtStats = waqtStats,
            mostConsistentWaqt = mostConsistent,
            mostMissedWaqt = mostMissed,
            jamaatTotal = jamaatTotal,
            individualTotal = individualTotal,
            jamaatPercentage = jamaatPct,
            qadaTotal = qadaTotal,
            monthlyFardPrayers = currentMonthFardPrayed,
            monthlyFardRakat = currentMonthRecords.filter { PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard }.sumOf { it.fardRakat },
            monthlySunnahRakat = currentMonthRecords.sumOf { it.sunnahBefore + it.sunnahAfter },
            monthlyNaflRakat = currentMonthRecords.sumOf { it.naflRakat },
            monthlyCompletionRate = monthlyRate,
            previousMonthCompletionRate = prevMonthRate,
            bestWeekdayLabel = bestWeekday,
            streaks = streaks,
            amalCompletionRateToday = calculateAmalRateForDate(todayDateKey, amalTargets, amalRecords),
            badges = badges
        )
    }

    private fun calculateStreaks(
        todayDateKey: String,
        sdf: SimpleDateFormat,
        byDate: Map<String, List<DailyPrayerRecordEntity>>
    ): StreakSummary {
        fun isFullDay(dk: String): Boolean {
            val recs = byDate[dk].orEmpty()
            return recs.count {
                it.waqt != Waqt.WITR.name && PrayerStatus.fromNameOrDefault(it.status).isPrayedAsFard
            } >= 5
        }

        val todayCal = Calendar.getInstance(sdf.timeZone).apply {
            time = safeParseDate(sdf, todayDateKey) ?: Date()
        }

        var currentStreak = 0
        val startOffset = if (isFullDay(todayDateKey)) 0 else 1
        for (offset in startOffset..365) {
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            if (isFullDay(sdf.format(c.time))) currentStreak++ else break
        }

        val weeklyFullDays = (0..6).count { offset ->
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            isFullDay(sdf.format(c.time))
        }

        val monthlyFullDays = (0..29).count { offset ->
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            isFullDay(sdf.format(c.time))
        }

        val fullDatesSorted = byDate.keys.filter { isFullDay(it) }.sorted()
        var best = 0
        var run = 0
        var prevDate: Date? = null
        for (dk in fullDatesSorted) {
            val d = safeParseDate(sdf, dk) ?: continue
            if (prevDate == null) {
                run = 1
            } else {
                val diffDays = ((d.time - prevDate.time) / 86_400_000L).toInt()
                run = if (diffDays == 1) run + 1 else 1
            }
            if (run > best) best = run
            prevDate = d
        }

        return StreakSummary(
            currentStreakDays = currentStreak,
            weeklyStreakCount = weeklyFullDays,
            monthlyStreakCount = monthlyFullDays,
            personalBestDays = maxOf(best, currentStreak)
        )
    }
}

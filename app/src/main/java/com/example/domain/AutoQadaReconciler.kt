package com.example.domain

import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.ExcusedPeriodEntity
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ExpiredWaqtCandidate(
    val dateKey: String,
    val waqt: Waqt,
    val expiredAtMillis: Long
)

data class PubertyQadaEstimate(
    val missedDays: Int,
    val perWaqtCount: Map<Waqt, Int>,
    val totalPrayers: Int
)

data class QadaFreeEstimate(
    val totalRemaining: Int,
    val dailyTarget: Int,
    val daysNeeded: Int,
    val estimatedCompletionDateKey: String,
    val hijriCompletionLabelBn: String,
    val hijriCompletionLabelEn: String
)

object AutoQadaReconciler {

    /**
     * Returns the exact epoch millis when [waqt] expires on [todaySchedule]'s day:
     * - FAJR -> Sunrise
     * - DHUHR -> Asr
     * - ASR -> Maghrib
     * - MAGHRIB -> Isha
     * - ISHA & WITR -> Next day's Fajr
     */
    fun expirationTimeForWaqt(
        waqt: Waqt,
        todaySchedule: PrayerScheduleEntity,
        nextDaySchedule: PrayerScheduleEntity
    ): Long = when (waqt) {
        Waqt.FAJR -> todaySchedule.sunriseMillis
        Waqt.DHUHR -> todaySchedule.asrMillis
        Waqt.ASR -> todaySchedule.maghribMillis
        Waqt.MAGHRIB -> todaySchedule.ishaMillis
        Waqt.ISHA, Waqt.WITR -> nextDaySchedule.fajrMillis
    }

    fun isDateExcused(dateKey: String, excusedPeriods: List<ExcusedPeriodEntity>): ExcusedPeriodEntity? {
        return excusedPeriods.firstOrNull { period ->
            period.isActive && dateKey >= period.startDateKey && dateKey <= period.endDateKey
        }
    }

    /**
     * Pure deterministic scanner across [trackingStartDateKey..todayDateKey] returning every Waqt
     * whose window expired before [nowMillis], is still unmarked (`NOT_PRAYED` or absent),
     * and does NOT fall within an active excused period (Travel/Illness/Menstrual).
     */
    fun findExpiredUnmarkedWaqts(
        nowMillis: Long,
        trackingStartDateKey: String,
        settings: PrayerSettingsEntity,
        existingRecords: List<DailyPrayerRecordEntity>,
        excusedPeriods: List<ExcusedPeriodEntity>,
        scheduleProvider: (String) -> PrayerScheduleEntity = { dk ->
            PrayerTimeEngine.calculateForDate(dk, settings)
        }
    ): List<ExpiredWaqtCandidate> {
        val tz = PrayerTimeEngine.safeTimeZone(settings.timezoneId)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = tz
        }
        val todayKey = PrayerTimeEngine.dateKeyFor(nowMillis, settings.timezoneId)

        val effectiveStart = if (trackingStartDateKey.isBlank() || trackingStartDateKey > todayKey) {
            todayKey
        } else {
            trackingStartDateKey
        }

        val startDate = runCatching { sdf.parse(effectiveStart.trim()) }.getOrNull() ?: return emptyList()
        val endDate = runCatching { sdf.parse(todayKey.trim()) }.getOrNull() ?: return emptyList()
        if (startDate.after(endDate)) return emptyList()

        // Cap lookback to 30 days to guard against corrupted old timestamps
        val cal = Calendar.getInstance(tz).apply { time = endDate; add(Calendar.DAY_OF_YEAR, -30) }
        val boundedStart = if (startDate.before(cal.time)) cal.time else startDate

        val recordMap = existingRecords.associateBy { "${it.dateKey}_${it.waqt}" }
        val results = mutableListOf<ExpiredWaqtCandidate>()

        val cursor = Calendar.getInstance(tz).apply { time = boundedStart }
        val scheduleCache = mutableMapOf<String, PrayerScheduleEntity>()
        fun getSchedule(dk: String): PrayerScheduleEntity =
            scheduleCache.getOrPut(dk) { scheduleProvider(dk) }

        while (!cursor.time.after(endDate)) {
            val dk = sdf.format(cursor.time)
            if (isDateExcused(dk, excusedPeriods) == null) {
                val nextCal = (cursor.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val nextDk = sdf.format(nextCal.time)
                val todaySched = getSchedule(dk)
                val nextSched = getSchedule(nextDk)

                for (waqt in Waqt.entries) {
                    val rec = recordMap["${dk}_${waqt.name}"]
                    val status = rec?.let { PrayerStatus.fromNameOrDefault(it.status) }
                        ?: PrayerStatus.NOT_PRAYED
                    if (status == PrayerStatus.NOT_PRAYED) {
                        val expiry = expirationTimeForWaqt(waqt, todaySched, nextSched)
                        if (nowMillis >= expiry) {
                            results += ExpiredWaqtCandidate(
                                dateKey = dk,
                                waqt = waqt,
                                expiredAtMillis = expiry
                            )
                        }
                    }
                }
            }
            cursor.add(Calendar.DAY_OF_YEAR, 1)
        }
        return results
    }

    /**
     * Computes Qada prayers owed since puberty ("বালেগ হওয়ার পর থেকে") based on user-entered
     * missed years, months, and estimated completion percentage already prayed.
     */
    fun calculatePubertyQadaEstimate(
        years: Int,
        months: Int,
        alreadyPrayedPercent: Int,
        includeWitr: Boolean = true
    ): PubertyQadaEstimate {
        val totalDaysRaw = (years.coerceIn(0, 80) * 365.25 + months.coerceIn(0, 11) * 30.4375).toInt()
        val unprayedFactor = (100 - alreadyPrayedPercent.coerceIn(0, 100)) / 100.0
        val missedDays = kotlin.math.round(totalDaysRaw * unprayedFactor).toInt().coerceAtLeast(0)
        val waqts = if (includeWitr) Waqt.entries else Waqt.fardEntries
        val perWaqt = waqts.associateWith { missedDays }
        return PubertyQadaEstimate(
            missedDays = missedDays,
            perWaqtCount = perWaqt,
            totalPrayers = missedDays * waqts.size
        )
    }

    fun calculateQadaFreeEstimate(
        totalRemaining: Int,
        dailyTarget: Int,
        todayDateKey: String,
        timezoneId: String
    ): QadaFreeEstimate {
        val safeTarget = dailyTarget.coerceAtLeast(1)
        val daysNeeded = if (totalRemaining <= 0) 0 else ((totalRemaining + safeTarget - 1) / safeTarget)
        val tz = PrayerTimeEngine.safeTimeZone(timezoneId)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = tz
        }
        val cal = Calendar.getInstance(tz).apply {
            time = runCatching { sdf.parse(todayDateKey.trim()) }.getOrNull() ?: Date()
            add(Calendar.DAY_OF_YEAR, daysNeeded)
        }
        val targetDateKey = sdf.format(cal.time)
        val hijri = HijriCalendarHelper.fromMillis(cal.timeInMillis, timezoneId)
        return QadaFreeEstimate(
            totalRemaining = totalRemaining,
            dailyTarget = dailyTarget,
            daysNeeded = daysNeeded,
            estimatedCompletionDateKey = targetDateKey,
            hijriCompletionLabelBn = hijri.formatted(true),
            hijriCompletionLabelEn = hijri.formatted(false)
        )
    }
}

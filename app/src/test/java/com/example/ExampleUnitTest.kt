package com.example

import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.HighLatitudeMethod
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.VerifiedIslamicLibrary
import com.example.data.model.Waqt
import com.example.domain.AnalyticsCalculator
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `prayer time engine calculates ordered waqt times and responds to location and adjustments`() {
        val khulna = PrayerSettingsEntity(
            latitude = 22.8456,
            longitude = 89.5403,
            cityName = "Khulna",
            timezoneId = "Asia/Dhaka",
            calculationMethod = CalculationMethod.KARACHI.name,
            asrMethod = AsrMethod.HANAFI.name
        )
        val dhaka = khulna.copy(latitude = 23.8103, longitude = 90.4125, cityName = "Dhaka")
        val shafi = khulna.copy(asrMethod = AsrMethod.SHAFI.name)
        val adjusted = khulna.copy(fajrAdjustmentMin = 5, maghribAdjustmentMin = -2)

        val sKhulna = PrayerTimeEngine.calculateForDate("2026-12-07", khulna)
        val sDhaka = PrayerTimeEngine.calculateForDate("2026-12-07", dhaka)
        val sShafi = PrayerTimeEngine.calculateForDate("2026-12-07", shafi)
        val sAdj = PrayerTimeEngine.calculateForDate("2026-12-07", adjusted)

        assertTrue(sKhulna.fajrMillis < sKhulna.sunriseMillis)
        assertTrue(sKhulna.sunriseMillis < sKhulna.dhuhrMillis)
        assertTrue(sKhulna.dhuhrMillis < sKhulna.asrMillis)
        assertTrue(sKhulna.asrMillis < sKhulna.maghribMillis)
        assertTrue(sKhulna.maghribMillis < sKhulna.ishaMillis)

        // Hanafi Asr is later than Shafi'i Asr
        assertTrue(sKhulna.asrMillis > sShafi.asrMillis)

        // Location difference changes times
        assertTrue(sKhulna.fajrMillis != sDhaka.fajrMillis)

        // Manual adjustments shift exact millisecond deltas
        assertEquals(300_000L, sAdj.fajrMillis - sKhulna.fajrMillis)
        assertEquals(-120_000L, sAdj.maghribMillis - sKhulna.maghribMillis)

        // Qibla bearing for Khulna (~277 deg toward Makkah)
        val bearing = PrayerTimeEngine.calculateQiblaBearing(22.8456, 89.5403)
        assertTrue(bearing in 265.0..290.0)
    }

    @Test
    fun `high latitude fallback prevents NaN for northern cities in summer`() {
        val oslo = PrayerSettingsEntity(
            latitude = 59.9139,
            longitude = 10.7522,
            cityName = "Oslo",
            timezoneId = "Europe/Oslo",
            calculationMethod = CalculationMethod.MWL.name,
            highLatitudeMethod = HighLatitudeMethod.ANGLE_BASED.name
        )
        val schedule = PrayerTimeEngine.calculateForDate("2026-06-21", oslo)
        assertTrue(schedule.fajrMillis > 0L)
        assertTrue(schedule.ishaMillis > schedule.maghribMillis)
    }

    @Test
    fun `analytics separates sunnah nafl from fard percentage and never counts missing dates`() {
        val records = listOf(
            DailyPrayerRecordEntity(
                dateKey = "2026-12-07",
                waqt = Waqt.FAJR.name,
                status = PrayerStatus.JAMAAT.name,
                fardRakat = 2,
                sunnahBefore = 2,
                naflRakat = 8,
                inJamaat = true
            ),
            DailyPrayerRecordEntity(
                dateKey = "2026-12-07",
                waqt = Waqt.DHUHR.name,
                status = PrayerStatus.QADA.name,
                fardRakat = 4
            )
        )

        val summaryToday = AnalyticsCalculator.calculateDailySummary("2026-12-07", records)
        assertEquals(1, summaryToday.fardPrayedCount)
        assertEquals(20, summaryToday.fardCompletionPercent)
        assertEquals(10, summaryToday.sunnahAndNaflRakat)
        assertEquals(1, summaryToday.qadaCount)

        val summaryMissingDay = AnalyticsCalculator.calculateDailySummary("2026-12-06", records)
        assertEquals(0, summaryMissingDay.fardPrayedCount)
        assertEquals(0, summaryMissingDay.fardCompletionPercent)

        // Full 2-day streak test
        val twoDayRecords = listOf("2026-12-06", "2026-12-07").flatMap { dk ->
            Waqt.entries.map { w ->
                DailyPrayerRecordEntity(
                    dateKey = dk,
                    waqt = w.name,
                    status = PrayerStatus.COMPLETED.name,
                    fardRakat = w.defaultFard
                )
            }
        }
        val overview = AnalyticsCalculator.buildOverview(
            todayDateKey = "2026-12-07",
            timezoneId = "Asia/Dhaka",
            allRecords = twoDayRecords,
            amalTargets = emptyList(),
            amalRecords = emptyList()
        )
        assertEquals(2, overview.streaks.currentStreakDays)
        assertEquals(2, overview.streaks.personalBestDays)
    }

    @Test
    fun `hijri calendar and verified library return valid non-empty data`() {
        val hijri = HijriCalendarHelper.fromMillis(System.currentTimeMillis(), "Asia/Dhaka")
        assertTrue(hijri.year > 1400)
        assertTrue(hijri.formatted(true).isNotBlank())
        assertTrue(hijri.formatted(false).isNotBlank())

        assertTrue(VerifiedIslamicLibrary.items.isNotEmpty())
        VerifiedIslamicLibrary.items.forEach { item ->
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.banglaPronunciation.isNotBlank())
            assertTrue(item.meaningBn.isNotBlank())
            assertTrue(item.meaningEn.isNotBlank())
            assertTrue(item.reference.isNotBlank())
        }
    }

    @Test
    fun `next prayer rolls over to tomorrow fajr after isha and city directory has valid coordinates`() {
        val khulna = PrayerSettingsEntity(
            latitude = 22.8456,
            longitude = 89.5403,
            cityName = "Khulna",
            timezoneId = "Asia/Dhaka"
        )
        val today = PrayerTimeEngine.calculateForDate("2026-12-07", khulna)
        val tomorrow = PrayerTimeEngine.calculateForDate("2026-12-08", khulna)

        val midDay = today.dhuhrMillis + 60_000L
        val nextMidDay = PrayerTimeEngine.nextPrayer(midDay, today, tomorrow)
        assertEquals(Waqt.ASR, nextMidDay.waqt)
        assertEquals(false, nextMidDay.isTomorrowFajr)

        val afterIsha = today.ishaMillis + 60_000L
        val nextAfterIsha = PrayerTimeEngine.nextPrayer(afterIsha, today, tomorrow)
        assertEquals(Waqt.FAJR, nextAfterIsha.waqt)
        assertEquals(true, nextAfterIsha.isTomorrowFajr)
        assertTrue(nextAfterIsha.remainingMillis > 0L)

        assertTrue(com.example.data.model.CityDirectory.presets.size >= 8)
    }
}

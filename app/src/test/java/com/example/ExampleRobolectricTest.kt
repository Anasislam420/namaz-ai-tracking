package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DatabaseSeeder
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt
import com.example.domain.AnalyticsCalculator
import com.example.domain.PrayerTimeEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches NAMAZ AI TRACKING`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NAMAZ AI TRACKING", appName)
    }

    @Test
    fun `seeder populates 12 default amal targets, 6 rakat templates, and 6 qada records`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SalahTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.salahTrackDao()
            DatabaseSeeder.ensureDefaults(dao)

            assertEquals(12, dao.getAmalTargetsOnce().size)
            assertEquals(6, dao.getRakatTemplatesOnce().size)
            assertEquals(6, dao.getQadaRecordsOnce().size)
            assertEquals(6, dao.getNotificationSettingsOnce().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `duplicate prevention updates existing dateKey and waqt instead of creating duplicates`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SalahTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.salahTrackDao()
            val dateKey = "2026-12-07"

            dao.upsertPrayerWithRakats(
                dateKey = dateKey,
                waqt = Waqt.FAJR,
                status = PrayerStatus.INDIVIDUAL,
                fardRakat = 2,
                sunnahBefore = 2,
                sunnahAfter = 0,
                naflRakat = 0,
                witrRakat = 0,
                inJamaat = false,
                completionTimeMillis = 1000L,
                note = "First"
            )
            dao.upsertPrayerWithRakats(
                dateKey = dateKey,
                waqt = Waqt.FAJR,
                status = PrayerStatus.JAMAAT,
                fardRakat = 2,
                sunnahBefore = 2,
                sunnahAfter = 0,
                naflRakat = 2,
                witrRakat = 0,
                inJamaat = true,
                completionTimeMillis = 2000L,
                note = "Updated"
            )

            val all = dao.getAllPrayerRecordsOnce()
            assertEquals(1, all.size)
            assertEquals(PrayerStatus.JAMAAT.name, all.first().status)
            assertEquals("Updated", all.first().note)
            assertEquals(2, all.first().naflRakat)
        } finally {
            db.close()
        }
    }

    @Test
    fun `persistence survives database close and reopen and supports edit and delete`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "persist_test_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()

        val db1 = Room.databaseBuilder(context, SalahTrackDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        try {
            val dao1 = db1.salahTrackDao()
            dao1.upsertPrayerWithRakats(
                dateKey = "2026-12-05",
                waqt = Waqt.DHUHR,
                status = PrayerStatus.JAMAAT,
                fardRakat = 4,
                sunnahBefore = 4,
                sunnahAfter = 2,
                naflRakat = 0,
                witrRakat = 0,
                inJamaat = true,
                completionTimeMillis = 5000L,
                note = "Persisted"
            )
        } finally {
            db1.close()
        }

        val db2 = Room.databaseBuilder(context, SalahTrackDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        try {
            val dao2 = db2.salahTrackDao()
            val loaded = dao2.getPrayerRecordOnce("2026-12-05", Waqt.DHUHR.name)
            assertNotNull(loaded)
            assertEquals(4, loaded!!.fardRakat)
            assertEquals("Persisted", loaded.note)

            dao2.deletePrayerRecordById(loaded.id)
            assertNull(dao2.getPrayerRecordOnce("2026-12-05", Waqt.DHUHR.name))
        } finally {
            db2.close()
            dbFile.delete()
        }
    }

    @Test
    fun `offline calculation responds to location change and manual time adjustment`() {
        val khulnaSettings = PrayerSettingsEntity(
            latitude = 22.8456,
            longitude = 89.5403,
            cityName = "Khulna",
            timezoneId = "Asia/Dhaka",
            calculationMethod = CalculationMethod.KARACHI.name,
            asrMethod = AsrMethod.HANAFI.name
        )
        val londonSettings = PrayerSettingsEntity(
            latitude = 51.5072,
            longitude = -0.1276,
            cityName = "London",
            timezoneId = "Europe/London",
            calculationMethod = CalculationMethod.MWL.name,
            asrMethod = AsrMethod.SHAFI.name
        )
        val adjustedKhulna = khulnaSettings.copy(fajrAdjustmentMin = 5)

        val sKhulna = PrayerTimeEngine.calculateForDate("2026-12-07", khulnaSettings)
        val sAdjusted = PrayerTimeEngine.calculateForDate("2026-12-07", adjustedKhulna)
        val sLondon = PrayerTimeEngine.calculateForDate("2026-12-07", londonSettings)

        assertEquals(300_000L, sAdjusted.fajrMillis - sKhulna.fajrMillis)
        assertTrue(sKhulna.fajrMillis < sKhulna.sunriseMillis)
        assertTrue(sKhulna.sunriseMillis < sKhulna.dhuhrMillis)
        assertTrue(sKhulna.dhuhrMillis < sKhulna.asrMillis)
        assertTrue(sKhulna.asrMillis < sKhulna.maghribMillis)
        assertTrue(sKhulna.maghribMillis < sKhulna.ishaMillis)
        assertTrue(sLondon.maghribMillis != sKhulna.maghribMillis)

        // Qibla from Khulna (~277 deg, WNW toward Makkah)
        val bearing = PrayerTimeEngine.calculateQiblaBearing(22.8456, 89.5403)
        assertTrue("Expected West-Northwest bearing around 277 deg, got $bearing", bearing in 265.0..290.0)
    }

    @Test
    fun `analytics excludes unrecorded dates and separates sunnah nafl from fard percentage`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SalahTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.salahTrackDao()
            // Log ONLY 1 Fard prayer (Fajr = 2 rakat) + 6 Nafl rakats
            dao.upsertPrayerWithRakats(
                dateKey = "2026-12-07",
                waqt = Waqt.FAJR,
                status = PrayerStatus.INDIVIDUAL,
                fardRakat = 2,
                sunnahBefore = 2,
                sunnahAfter = 0,
                naflRakat = 6,
                witrRakat = 0,
                inJamaat = false,
                completionTimeMillis = 1000L,
                note = ""
            )
            // Log Qada for Dhuhr — must NOT inflate today's on-time Fard completion count above 1/5
            dao.upsertPrayerWithRakats(
                dateKey = "2026-12-07",
                waqt = Waqt.DHUHR,
                status = PrayerStatus.QADA,
                fardRakat = 4,
                sunnahBefore = 0,
                sunnahAfter = 0,
                naflRakat = 0,
                witrRakat = 0,
                inJamaat = false,
                completionTimeMillis = 2000L,
                note = ""
            )

            val all = dao.getAllPrayerRecordsOnce()
            val summaryToday = AnalyticsCalculator.calculateDailySummary("2026-12-07", all)
            assertEquals(1, summaryToday.fardPrayedCount)
            assertEquals(20, summaryToday.fardCompletionPercent) // 1/5 = 20%, unaffected by 6 Nafl or 2 Sunnah
            assertEquals(8, summaryToday.sunnahAndNaflRakat)

            val summaryEmptyDay = AnalyticsCalculator.calculateDailySummary("2026-12-06", all)
            assertEquals(0, summaryEmptyDay.fardPrayedCount)
            assertEquals(0, summaryEmptyDay.fardCompletionPercent)
        } finally {
            db.close()
        }
    }
}

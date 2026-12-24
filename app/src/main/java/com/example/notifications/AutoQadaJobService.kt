package com.example.notifications

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt
import com.example.domain.AutoQadaReconciler
import com.example.domain.PrayerTimeEngine
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AutoQadaJobService : JobService() {

    override fun onStartJob(params: JobParameters?): Boolean {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                reconcileExpiredPrayers(applicationContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("AutoQadaJobService", "Job reconciliation failed", e)
            } finally {
                runCatching { jobFinished(params, false) }
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean = false

    companion object {
        private const val JOB_ID = 4401
        private val reconcileMutex = Mutex()

        fun schedulePeriodic(context: Context) {
            runCatching {
                val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
                val component = ComponentName(context, AutoQadaJobService::class.java)
                val info = JobInfo.Builder(JOB_ID, component)
                    .setPeriodic(60 * 60 * 1000L) // Hourly background reconciliation
                    .setPersisted(true)
                    .build()
                scheduler.schedule(info)
            }.onFailure { err ->
                android.util.Log.w("AutoQadaJobService", "schedulePeriodic failed: ${err.message}")
            }
        }

        suspend fun reconcileExpiredPrayers(context: Context): Int = reconcileMutex.withLock {
            return@withLock runCatching {
                val db = SalahTrackDatabase.getInstance(context)
                val dao = db.salahTrackDao()
                val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
                val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
                val now = System.currentTimeMillis()

                val startKey = if (profile.trackingStartDateKey.isBlank()) {
                    val createdKey = PrayerTimeEngine.dateKeyFor(profile.createdAt, settings.timezoneId)
                    dao.upsertUserProfile(profile.copy(trackingStartDateKey = createdKey))
                    createdKey
                } else {
                    profile.trackingStartDateKey
                }

                val existingRecords = dao.getAllPrayerRecordsOnce()
                val excusedPeriods = dao.getActiveExcusedPeriodsOnce()

                val expiredList = AutoQadaReconciler.findExpiredUnmarkedWaqts(
                    nowMillis = now,
                    trackingStartDateKey = startKey,
                    settings = settings,
                    existingRecords = existingRecords,
                    excusedPeriods = excusedPeriods
                )

                var changedCount = 0
                for (item in expiredList) {
                    dao.upsertPrayerWithRakats(
                        dateKey = item.dateKey,
                        waqt = item.waqt,
                        status = PrayerStatus.QADA_AUTO,
                        fardRakat = 0,
                        sunnahBefore = 0,
                        sunnahAfter = 0,
                        naflRakat = 0,
                        witrRakat = 0,
                        inJamaat = false,
                        completionTimeMillis = null,
                        note = "",
                        prayerMode = PrayerMode.ALONE.name,
                        prayerTiming = PrayerTiming.LATE.name,
                        originalDateKey = item.dateKey,
                        auditSource = "AUTO_QADA",
                        auditReason = "Auto-Qada after ${item.waqt.name} window expired",
                        updatedAt = now
                    )
                    changedCount++
                }
                if (changedCount > 0) {
                    PrayerWidgetProvider.refreshAll(context)
                }
                changedCount
            }.onFailure { err ->
                if (err is CancellationException) throw err
                android.util.Log.w("AutoQadaJobService", "reconcileExpiredPrayers failed", err)
            }.getOrDefault(0)
        }
    }
}

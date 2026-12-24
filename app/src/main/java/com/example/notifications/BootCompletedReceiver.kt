package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerSettingsEntity
import com.example.domain.PrayerTimeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AutoQadaJobService.schedulePeriodic(context)
                AutoQadaJobService.reconcileExpiredPrayers(context)

                val dao = SalahTrackDatabase.getInstance(context).salahTrackDao()
                val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
                val profile = dao.getUserProfileOnce()
                val lang = AppLanguage.fromNameOrDefault(profile?.language)
                val notifSettings = dao.getNotificationSettingsOnce()

                val now = System.currentTimeMillis()
                val todayKey = PrayerTimeEngine.dateKeyFor(now, settings.timezoneId)
                val tomorrowKey = PrayerTimeEngine.dateKeyFor(now + 86_400_000L, settings.timezoneId)
                val todaySchedule = PrayerTimeEngine.calculateForDate(todayKey, settings)
                val tomorrowSchedule = PrayerTimeEngine.calculateForDate(tomorrowKey, settings)

                PrayerNotificationHelper.scheduleAllForTodayAndTomorrow(
                    context = context,
                    todaySchedule = todaySchedule,
                    tomorrowSchedule = tomorrowSchedule,
                    settings = notifSettings,
                    language = lang
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}

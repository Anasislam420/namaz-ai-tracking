package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt
import com.example.domain.PrayerTimeEngine
import com.example.i18n.stringsFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                runCatching {
                    val views = buildRemoteViews(context)
                    appWidgetIds.forEach { id ->
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }.onFailure { err ->
                    android.util.Log.w("PrayerWidget", "onUpdate failed: ${err.message}")
                }
            } finally {
                runCatching { pendingResult.finish() }
            }
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val manager = AppWidgetManager.getInstance(context)
                    val component = ComponentName(context, PrayerWidgetProvider::class.java)
                    val ids = manager.getAppWidgetIds(component)
                    if (ids.isNotEmpty()) {
                        val views = buildRemoteViews(context)
                        ids.forEach { manager.updateAppWidget(it, views) }
                    }
                }.onFailure { err ->
                    android.util.Log.w("PrayerWidget", "refreshAll failed: ${err.message}")
                }
            }
        }

        private suspend fun buildRemoteViews(context: Context): RemoteViews {
            val dao = SalahTrackDatabase.getInstance(context).salahTrackDao()
            val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
            val profile = dao.getUserProfileOnce()
            val lang = AppLanguage.fromNameOrDefault(profile?.language)
            val strings = stringsFor(lang)
            val isBn = lang == AppLanguage.BN

            val now = System.currentTimeMillis()
            val todayKey = PrayerTimeEngine.dateKeyFor(now, settings.timezoneId)
            val tomorrowKey = PrayerTimeEngine.dateKeyFor(now + 86_400_000L, settings.timezoneId)
            val todaySchedule = PrayerTimeEngine.calculateForDate(todayKey, settings)
            val tomorrowSchedule = PrayerTimeEngine.calculateForDate(tomorrowKey, settings)
            val next = PrayerTimeEngine.nextPrayer(now, todaySchedule, tomorrowSchedule)

            val todayRecords = dao.observePrayerRecordsForDate(todayKey).firstOrNull().orEmpty()
            val recordByWaqt = todayRecords.associateBy { it.waqt }
            val prayedCount = Waqt.fardEntries.count { waqt ->
                val status = PrayerStatus.fromNameOrDefault(recordByWaqt[waqt.name]?.status)
                status.isPrayedAsFard
            }

            fun statusText(waqt: Waqt): String {
                val status = PrayerStatus.fromNameOrDefault(recordByWaqt[waqt.name]?.status)
                val icon = if (status.isPrayedAsFard) "✓" else "○"
                return "${strings.waqtName(waqt)} $icon"
            }

            val launchIntent = Intent(context, MainActivity::class.java)
            val pi = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            return RemoteViews(context.packageName, R.layout.widget_prayer).apply {
                setOnClickPendingIntent(R.id.widget_root, pi)
                setTextViewText(R.id.widget_progress, "$prayedCount/5 ${strings.fard}")
                setTextViewText(R.id.widget_next_prayer_label, strings.nextPrayer)
                setTextViewText(
                    R.id.widget_next_prayer_name,
                    "${strings.waqtName(next.waqt)} • ${PrayerTimeEngine.formatTime(next.timeMillis, settings.timezoneId)}"
                )
                setTextViewText(R.id.widget_countdown, PrayerTimeEngine.formatCountdown(next.remainingMillis, isBn))
                setTextViewText(R.id.widget_fajr_status, statusText(Waqt.FAJR))
                setTextViewText(R.id.widget_dhuhr_status, statusText(Waqt.DHUHR))
                setTextViewText(R.id.widget_asr_status, statusText(Waqt.ASR))
                setTextViewText(R.id.widget_maghrib_status, statusText(Waqt.MAGHRIB))
                setTextViewText(R.id.widget_isha_status, statusText(Waqt.ISHA))
            }
        }
    }
}

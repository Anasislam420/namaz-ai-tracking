package com.example.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.Waqt
import com.example.domain.PrayerTimeEngine
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == PrayerNotificationHelper.ACTION_QUICK_MARK_PRAYER) {
            val waqt = Waqt.fromNameOrNull(intent.getStringExtra(PrayerNotificationHelper.EXTRA_WAQT)) ?: return
            val inJamaat = intent.getBooleanExtra(PrayerNotificationHelper.EXTRA_IN_JAMAAT, false)
            val notifId = intent.getIntExtra(PrayerNotificationHelper.EXTRA_NOTIF_ID, -1)
            val rawDateKey = intent.getStringExtra(PrayerNotificationHelper.EXTRA_DATE_KEY)

            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = SalahTrackDatabase.getInstance(context).salahTrackDao()
                    val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
                    val now = System.currentTimeMillis()
                    val dateKey = rawDateKey?.takeIf { it.length == 10 }
                        ?: PrayerTimeEngine.dateKeyFor(now, settings.timezoneId)
                    val template = dao.getRakatTemplatesOnce().firstOrNull { it.waqt == waqt.name }
                    val status = if (inJamaat) PrayerStatus.JAMAAT else PrayerStatus.INDIVIDUAL
                    dao.upsertPrayerWithRakats(
                        dateKey = dateKey,
                        waqt = waqt,
                        status = status,
                        fardRakat = template?.fardRakat ?: waqt.defaultFard,
                        sunnahBefore = if (template?.trackSunnahBefore == true) template.sunnahBefore else 0,
                        sunnahAfter = if (template?.trackSunnahAfter == true) template.sunnahAfter else 0,
                        naflRakat = 0,
                        witrRakat = 0,
                        inJamaat = inJamaat,
                        completionTimeMillis = now,
                        note = "",
                        prayerMode = if (inJamaat) PrayerMode.JAMAAT.name else PrayerMode.ALONE.name,
                        prayerTiming = PrayerTiming.ON_TIME.name,
                        auditSource = "NOTIFICATION",
                        auditReason = "Marked directly from notification",
                        updatedAt = now
                    )
                    if (notifId >= 0) {
                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        nm.cancel(notifId)
                    }
                    PrayerWidgetProvider.refreshAll(context)
                } finally {
                    pending.finish()
                }
            }
            return
        }

        val waqt = Waqt.fromNameOrNull(intent.getStringExtra(PrayerNotificationHelper.EXTRA_WAQT)) ?: return
        val kind = intent.getStringExtra(PrayerNotificationHelper.EXTRA_KIND) ?: "AT_TIME"
        val silent = intent.getBooleanExtra(PrayerNotificationHelper.EXTRA_SILENT, false)
        val tone = intent.getStringExtra(PrayerNotificationHelper.EXTRA_TONE) ?: "DEFAULT"
        val lang = AppLanguage.fromNameOrDefault(intent.getStringExtra(PrayerNotificationHelper.EXTRA_LANG))
        val dateKey = intent.getStringExtra(PrayerNotificationHelper.EXTRA_DATE_KEY)
            ?: PrayerTimeEngine.dateKeyFor(System.currentTimeMillis(), "Asia/Dhaka")

        PrayerNotificationHelper.showNotification(
            context = context,
            waqt = waqt,
            kind = kind,
            silent = silent,
            tone = tone,
            language = lang,
            dateKey = dateKey
        )

        // Also run Auto-Qada check whenever a prayer alarm boundary fires
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AutoQadaJobService.reconcileExpiredPrayers(context)
            } finally {
                pending.finish()
            }
        }
    }
}

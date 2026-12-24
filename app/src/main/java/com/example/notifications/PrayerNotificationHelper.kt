package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.NotificationSettingsEntity
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.Waqt
import com.example.domain.PrayerTimeEngine
import com.example.i18n.stringsFor

object PrayerNotificationHelper {

    const val CHANNEL_DEFAULT = "salahtrack_prayer_default"
    const val CHANNEL_SILENT = "salahtrack_prayer_silent"
    const val CHANNEL_ALARM = "salahtrack_prayer_adhan"

    const val ACTION_SHOW_PRAYER_REMINDER = "com.example.action.SHOW_PRAYER_REMINDER"
    const val ACTION_QUICK_MARK_PRAYER = "com.example.action.QUICK_MARK_PRAYER"

    const val EXTRA_WAQT = "extra_waqt"
    const val EXTRA_KIND = "extra_kind" // PRE, AT_TIME, POST
    const val EXTRA_SILENT = "extra_silent"
    const val EXTRA_TONE = "extra_tone"
    const val EXTRA_LANG = "extra_lang"
    const val EXTRA_DATE_KEY = "extra_date_key"
    const val EXTRA_IN_JAMAAT = "extra_in_jamaat"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val defaultSound = runCatching {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }.getOrNull()
            val alarmSound = runCatching {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            }.getOrNull() ?: defaultSound

            val chDefault = NotificationChannel(
                CHANNEL_DEFAULT,
                context.getString(R.string.channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_prayer_desc)
                if (defaultSound != null) {
                    setSound(defaultSound, audioAttributes)
                }
                enableVibration(true)
            }

            val chAlarm = NotificationChannel(
                CHANNEL_ALARM,
                "Adhan Alert Tone",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Prominent sound alert when prayer time starts."
                if (alarmSound != null) {
                    setSound(alarmSound, audioAttributes)
                }
                enableVibration(true)
            }

            val chSilent = NotificationChannel(
                CHANNEL_SILENT,
                "Silent Prayer Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Silent reminders without notification sound."
                setSound(null, null)
                enableVibration(false)
            }

            manager.createNotificationChannel(chDefault)
            manager.createNotificationChannel(chAlarm)
            manager.createNotificationChannel(chSilent)
        }.onFailure { err ->
            android.util.Log.w("PrayerNotifHelper", "Channel setup skipped: ${err.message}")
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleAllForTodayAndTomorrow(
        context: Context,
        todaySchedule: PrayerScheduleEntity,
        tomorrowSchedule: PrayerScheduleEntity,
        settings: List<NotificationSettingsEntity>,
        language: AppLanguage
    ) {
        runCatching {
            ensureChannels(context)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val settingsMap = settings.associateBy { it.waqt }
            val now = System.currentTimeMillis()

            val schedules = listOf(0 to todaySchedule, 1 to tomorrowSchedule)
            for ((dayIdx, schedule) in schedules) {
                for (waqt in Waqt.fardEntries) {
                    val cfg = settingsMap[waqt.name] ?: NotificationSettingsEntity(waqt = waqt.name)
                    val baseTime = PrayerTimeEngine.timeForWaqt(schedule, waqt)

                    cancelAlarmsFor(alarmManager, context, dayIdx, waqt)

                    if (!cfg.enabled) continue

                    if (cfg.preReminderEnabled && cfg.preReminderMinutes > 0) {
                        val trigger = baseTime - cfg.preReminderMinutes * 60_000L
                        if (trigger > now) {
                            scheduleAlarm(alarmManager, context, dayIdx, waqt, schedule.dateKey, "PRE", trigger, cfg, language)
                        }
                    }
                    if (cfg.atTimeEnabled && baseTime > now) {
                        scheduleAlarm(alarmManager, context, dayIdx, waqt, schedule.dateKey, "AT_TIME", baseTime, cfg, language)
                    }
                    if (cfg.postTrackingReminderEnabled && cfg.postTrackingDelayMinutes > 0) {
                        val trigger = baseTime + cfg.postTrackingDelayMinutes * 60_000L
                        if (trigger > now) {
                            scheduleAlarm(alarmManager, context, dayIdx, waqt, schedule.dateKey, "POST", trigger, cfg, language)
                        }
                    }
                }
            }
        }.onFailure { err ->
            android.util.Log.w("PrayerNotifHelper", "Alarm scheduling skipped: ${err.message}")
        }
    }

    private fun requestCode(dayIdx: Int, waqt: Waqt, kind: String): Int {
        val kindCode = when (kind) {
            "PRE" -> 1
            "AT_TIME" -> 2
            else -> 3
        }
        return 1000 + dayIdx * 100 + waqt.orderIndex * 10 + kindCode
    }

    private fun cancelAlarmsFor(alarmManager: AlarmManager, context: Context, dayIdx: Int, waqt: Waqt) {
        listOf("PRE", "AT_TIME", "POST").forEach { kind ->
            runCatching {
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_SHOW_PRAYER_REMINDER
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    requestCode(dayIdx, waqt, kind),
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                }
            }
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        context: Context,
        dayIdx: Int,
        waqt: Waqt,
        dateKey: String,
        kind: String,
        triggerAtMillis: Long,
        cfg: NotificationSettingsEntity,
        language: AppLanguage
    ) {
        runCatching {
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_SHOW_PRAYER_REMINDER
                putExtra(EXTRA_WAQT, waqt.name)
                putExtra(EXTRA_KIND, kind)
                putExtra(EXTRA_SILENT, cfg.silentMode)
                putExtra(EXTRA_TONE, cfg.soundTone)
                putExtra(EXTRA_LANG, language.name)
                putExtra(EXTRA_DATE_KEY, dateKey)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode(dayIdx, waqt, kind),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }.onFailure { err ->
            android.util.Log.w("PrayerNotifHelper", "scheduleAlarm failed: ${err.message}")
        }
    }

    fun showNotification(
        context: Context,
        waqt: Waqt,
        kind: String,
        silent: Boolean,
        tone: String,
        language: AppLanguage,
        dateKey: String = PrayerTimeEngine.dateKeyFor(System.currentTimeMillis(), "Asia/Dhaka")
    ) {
        if (!hasNotificationPermission(context)) return
        runCatching {
            ensureChannels(context)

            val strings = stringsFor(language)
            val waqtLabel = strings.waqtName(waqt)
            val isBn = language == AppLanguage.BN

            val (title, body) = when (kind) {
                "PRE" -> if (isBn) {
                    "$waqtLabel এর সময় আসন্ন" to "প্রস্তুতি নিন: শীঘ্রই $waqtLabel এর ওয়াক্ত শুরু হবে।"
                } else {
                    "$waqtLabel Approaching" to "Prepare for $waqtLabel prayer starting soon."
                }
                "POST" -> if (isBn) {
                    "$waqtLabel নামাজ পড়েছেন?" to "ওয়াক্ত শেষ হওয়ার আগেই এক ট্যাপে চিহ্নিত করুন।"
                } else {
                    "Did you pray $waqtLabel?" to "Mark your prayer directly from this notification."
                }
                else -> if (isBn) {
                    "$waqtLabel এর ওয়াক্ত শুরু হয়েছে" to "এখন $waqtLabel নামাজের সময়। সময়মতো নামাজ আদায় করুন।"
                } else {
                    "Time for $waqtLabel" to "$waqtLabel prayer time has begun."
                }
            }

            val channelId = when {
                silent -> CHANNEL_SILENT
                tone == "ADHAN_ALERT" -> CHANNEL_ALARM
                else -> CHANNEL_DEFAULT
            }

            val notifId = 2000 + waqt.orderIndex * 10 + (kind.hashCode().and(0x7))

            val tapIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val tapPi = PendingIntent.getActivity(
                context,
                waqt.orderIndex,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alonePi = buildQuickActionPendingIntent(context, waqt, dateKey, inJamaat = false, notifId = notifId, code = notifId * 10 + 1)
            val jamaatPi = buildQuickActionPendingIntent(context, waqt, dateKey, inJamaat = true, notifId = notifId, code = notifId * 10 + 2)

            val aloneLabel = if (isBn) "পড়েছি (একাকী)" else "Prayed (Alone)"
            val jamaatLabel = if (isBn) "পড়েছি (জামাতে)" else "Prayed (Jamaat)"

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification_salah)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(if (silent) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(tapPi)
                .addAction(0, aloneLabel, alonePi)
                .addAction(0, jamaatLabel, jamaatPi)

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            manager.notify(notifId, builder.build())
        }.onFailure { err ->
            android.util.Log.w("PrayerNotifHelper", "showNotification failed: ${err.message}")
        }
    }

    private fun buildQuickActionPendingIntent(
        context: Context,
        waqt: Waqt,
        dateKey: String,
        inJamaat: Boolean,
        notifId: Int,
        code: Int
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_QUICK_MARK_PRAYER
            putExtra(EXTRA_WAQT, waqt.name)
            putExtra(EXTRA_DATE_KEY, dateKey)
            putExtra(EXTRA_IN_JAMAAT, inJamaat)
            putExtra(EXTRA_NOTIF_ID, notifId)
        }
        return PendingIntent.getBroadcast(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

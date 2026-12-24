package com.example.data.remote

import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object AladhanApiClient {

    suspend fun fetchScheduleForDate(
        dateKey: String,
        settings: PrayerSettingsEntity
    ): Result<PrayerScheduleEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val parts = dateKey.split("-")
            require(parts.size == 3) { "Invalid dateKey: $dateKey" }
            val formattedDate = "${parts[2]}-${parts[1]}-${parts[0]}"
            val method = CalculationMethod.fromNameOrDefault(settings.calculationMethod)
            val asr = AsrMethod.fromNameOrDefault(settings.asrMethod)

            val endpoint = "https://api.aladhan.com/v1/timings/$formattedDate" +
                "?latitude=${settings.latitude}&longitude=${settings.longitude}" +
                "&method=${method.aladhanId}&school=${asr.aladhanSchool}"

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Aladhan HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val root = JSONObject(body)
            val timings = root.getJSONObject("data").getJSONObject("timings")
            val tz = TimeZone.getTimeZone(settings.timezoneId)

            fun parseTimingMillis(field: String, adjMin: Int): Long {
                val raw = timings.getString(field).substringBefore(" ").trim()
                val hm = raw.split(":")
                val hh = hm.getOrNull(0)?.toIntOrNull() ?: 0
                val mm = hm.getOrNull(1)?.toIntOrNull() ?: 0
                val cal = Calendar.getInstance(tz).apply {
                    set(Calendar.YEAR, parts[0].toInt())
                    set(Calendar.MONTH, parts[1].toInt() - 1)
                    set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                    set(Calendar.HOUR_OF_DAY, hh)
                    set(Calendar.MINUTE, mm)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.MINUTE, settings.globalAdjustmentMin + adjMin)
                }
                return cal.timeInMillis
            }

            PrayerScheduleEntity(
                dateKey = dateKey,
                fajrMillis = parseTimingMillis("Fajr", settings.fajrAdjustmentMin),
                sunriseMillis = parseTimingMillis("Sunrise", 0),
                dhuhrMillis = parseTimingMillis("Dhuhr", settings.dhuhrAdjustmentMin),
                asrMillis = parseTimingMillis("Asr", settings.asrAdjustmentMin),
                maghribMillis = parseTimingMillis("Maghrib", settings.maghribAdjustmentMin),
                ishaMillis = parseTimingMillis("Isha", settings.ishaAdjustmentMin),
                calculationMethod = "ALADHAN_${method.name}",
                locationLabel = "${settings.cityName}, ${settings.countryName}",
                calculatedAt = System.currentTimeMillis()
            )
        }
    }
}

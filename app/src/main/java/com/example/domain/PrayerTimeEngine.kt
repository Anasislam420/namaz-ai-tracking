package com.example.domain

import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.HighLatitudeMethod
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.Waqt
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class NextPrayerInfo(
    val waqt: Waqt,
    val timeMillis: Long,
    val remainingMillis: Long,
    val isTomorrowFajr: Boolean
)

object PrayerTimeEngine {

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262

    fun safeTimeZone(timezoneId: String): TimeZone {
        val clean = timezoneId.trim()
        return if (clean.isBlank()) TimeZone.getTimeZone("Asia/Dhaka") else TimeZone.getTimeZone(clean)
    }

    fun parseDateOrNull(dateKey: String, timezoneId: String): Date? {
        if (dateKey.isBlank()) return null
        return runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = safeTimeZone(timezoneId)
            }.parse(dateKey.trim())
        }.getOrNull()
    }

    fun dateKeyFor(millis: Long, timezoneId: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = safeTimeZone(timezoneId)
        return sdf.format(Date(millis))
    }

    fun formatTime(millis: Long, timezoneId: String, use24Hour: Boolean = false): String {
        val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
        val sdf = SimpleDateFormat(pattern, Locale.US)
        sdf.timeZone = safeTimeZone(timezoneId)
        return sdf.format(Date(millis))
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LNG)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val dLambda = lambdaK - lambda
        val y = sin(dLambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(dLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculateForDate(dateKey: String, settings: PrayerSettingsEntity): PrayerScheduleEntity {
        val parts = dateKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 1
        val day = parts.getOrNull(2)?.toIntOrNull() ?: 1

        val tz = TimeZone.getTimeZone(settings.timezoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month, day) - settings.longitude / (15.0 * 24.0)

        val method = CalculationMethod.fromNameOrDefault(settings.calculationMethod)
        val asrMethod = AsrMethod.fromNameOrDefault(settings.asrMethod)
        val highLatMethod = HighLatitudeMethod.fromNameOrDefault(settings.highLatitudeMethod)

        val (decl, eqt) = sunPosition(jd + 0.5)
        val transitHours = 12.0 + tzOffsetHours - (settings.longitude / 15.0) - eqt

        val sunriseAngle = 0.833 // standard atmospheric refraction + sun radius
        val sunriseDiff = hourAngleHours(settings.latitude, decl, -sunriseAngle)
        var sunriseHours = transitHours - sunriseDiff
        var sunsetHours = transitHours + sunriseDiff

        // Dhuhr (slightly after solar noon by 1 minute safety)
        val dhuhrHours = transitHours + 1.0 / 60.0

        // Asr
        val asrFactor = asrMethod.shadowFactor.toDouble()
        val asrAngle = Math.toDegrees(atan(1.0 / (asrFactor + tan(Math.toRadians(kotlin.math.abs(settings.latitude - decl))))))
        val asrDiff = hourAngleHours(settings.latitude, decl, asrAngle)
        val asrHours = transitHours + asrDiff

        // Fajr
        val fajrDiff = hourAngleHours(settings.latitude, decl, -method.fajrAngle)
        var fajrHours = if (fajrDiff.isNaN()) Double.NaN else transitHours - fajrDiff

        // Isha
        var ishaHours = if (method.ishaIntervalMinutes != null) {
            sunsetHours + method.ishaIntervalMinutes / 60.0
        } else {
            val ishaDiff = hourAngleHours(settings.latitude, decl, -method.ishaAngle)
            if (ishaDiff.isNaN()) Double.NaN else transitHours + ishaDiff
        }

        // High latitude fallback / adjustment
        val nightDuration = (sunriseHours + 24.0) - sunsetHours
        if (highLatMethod != HighLatitudeMethod.NONE) {
            if (fajrHours.isNaN() || (sunriseHours - fajrHours) > nightPortion(highLatMethod, method.fajrAngle, nightDuration)) {
                val portion = nightPortion(highLatMethod, method.fajrAngle, nightDuration)
                if (fajrHours.isNaN() || settings.latitude > 45.0 || settings.latitude < -45.0) {
                    fajrHours = sunriseHours - portion
                }
            }
            if (method.ishaIntervalMinutes == null) {
                if (ishaHours.isNaN() || (ishaHours - sunsetHours) > nightPortion(highLatMethod, method.ishaAngle, nightDuration)) {
                    val portion = nightPortion(highLatMethod, method.ishaAngle, nightDuration)
                    if (ishaHours.isNaN() || settings.latitude > 45.0 || settings.latitude < -45.0) {
                        ishaHours = sunsetHours + portion
                    }
                }
            }
        }
        if (fajrHours.isNaN()) fajrHours = sunriseHours - 1.5
        if (ishaHours.isNaN()) ishaHours = sunsetHours + 1.5

        val midnightCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStartMillis = midnightCal.timeInMillis

        fun hoursToMillis(hours: Double, extraMinutes: Int): Long {
            val totalMinutes = Math.round(hours * 60.0).toInt() + settings.globalAdjustmentMin + extraMinutes
            return dayStartMillis + totalMinutes * 60_000L
        }

        return PrayerScheduleEntity(
            dateKey = dateKey,
            fajrMillis = hoursToMillis(fajrHours, settings.fajrAdjustmentMin),
            sunriseMillis = hoursToMillis(sunriseHours, 0),
            dhuhrMillis = hoursToMillis(dhuhrHours, settings.dhuhrAdjustmentMin),
            asrMillis = hoursToMillis(asrHours, settings.asrAdjustmentMin),
            maghribMillis = hoursToMillis(sunsetHours, settings.maghribAdjustmentMin),
            ishaMillis = hoursToMillis(ishaHours, settings.ishaAdjustmentMin),
            calculationMethod = method.name,
            locationLabel = "${settings.cityName}, ${settings.countryName}",
            calculatedAt = System.currentTimeMillis()
        )
    }

    fun timeForWaqt(schedule: PrayerScheduleEntity, waqt: Waqt): Long = when (waqt) {
        Waqt.FAJR -> schedule.fajrMillis
        Waqt.DHUHR -> schedule.dhuhrMillis
        Waqt.ASR -> schedule.asrMillis
        Waqt.MAGHRIB -> schedule.maghribMillis
        Waqt.ISHA, Waqt.WITR -> schedule.ishaMillis
    }

    fun computeDayPhase(nowMillis: Long, schedule: PrayerScheduleEntity?): com.example.data.model.DayPhase {
        if (schedule == null) return com.example.data.model.DayPhase.DAY
        val maghribWindowEnd = schedule.maghribMillis + ((schedule.ishaMillis - schedule.maghribMillis).coerceAtLeast(30 * 60_000L))
        return when {
            nowMillis in schedule.fajrMillis until schedule.sunriseMillis -> com.example.data.model.DayPhase.FAJR_DAWN
            nowMillis in schedule.sunriseMillis until schedule.maghribMillis -> com.example.data.model.DayPhase.DAY
            nowMillis in schedule.maghribMillis until maghribWindowEnd -> com.example.data.model.DayPhase.DUSK_MAGHRIB
            else -> com.example.data.model.DayPhase.NIGHT
        }
    }

    fun nextPrayer(nowMillis: Long, todaySchedule: PrayerScheduleEntity, tomorrowSchedule: PrayerScheduleEntity): NextPrayerInfo {
        val candidates = listOf(
            Waqt.FAJR to todaySchedule.fajrMillis,
            Waqt.DHUHR to todaySchedule.dhuhrMillis,
            Waqt.ASR to todaySchedule.asrMillis,
            Waqt.MAGHRIB to todaySchedule.maghribMillis,
            Waqt.ISHA to todaySchedule.ishaMillis
        )
        val nextToday = candidates.firstOrNull { it.second > nowMillis }
        return if (nextToday != null) {
            NextPrayerInfo(
                waqt = nextToday.first,
                timeMillis = nextToday.second,
                remainingMillis = (nextToday.second - nowMillis).coerceAtLeast(0L),
                isTomorrowFajr = false
            )
        } else {
            NextPrayerInfo(
                waqt = Waqt.FAJR,
                timeMillis = tomorrowSchedule.fajrMillis,
                remainingMillis = (tomorrowSchedule.fajrMillis - nowMillis).coerceAtLeast(0L),
                isTomorrowFajr = true
            )
        }
    }

    fun formatCountdown(remainingMillis: Long, isBengali: Boolean): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (isBengali) {
            String.format(Locale.US, "%02d ঘণ্টা %02d মি. %02d সে.", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02dh %02dm %02ds", hours, minutes, seconds)
        }
    }

    private fun nightPortion(method: HighLatitudeMethod, angle: Double, nightHours: Double): Double = when (method) {
        HighLatitudeMethod.MIDDLE_OF_NIGHT -> nightHours * 0.5
        HighLatitudeMethod.SEVENTH_OF_NIGHT -> nightHours / 7.0
        HighLatitudeMethod.ANGLE_BASED -> nightHours * (angle / 60.0)
        HighLatitudeMethod.NONE -> nightHours * 0.5
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d

        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to eqt
    }

    private fun hourAngleHours(latitude: Double, decl: Double, angleDeg: Double): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(decl)
        val angleRad = Math.toRadians(angleDeg)
        val cosH = (sin(angleRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        if (cosH < -1.0 || cosH > 1.0) return Double.NaN
        return Math.toDegrees(acos(cosH)) / 15.0
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}

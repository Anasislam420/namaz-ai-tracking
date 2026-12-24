package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameEn: String,
    val monthNameBn: String
) {
    val isRamadan: Boolean get() = month == 9

    fun formatted(isBengali: Boolean): String = if (isBengali) {
        "$day $monthNameBn, $year হিজরি"
    } else {
        "$day $monthNameEn $year AH"
    }
}

object HijriCalendarHelper {
    private val monthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val monthsBn = listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    fun fromMillis(millis: Long, timezoneId: String): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            timeInMillis = millis
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)

        // Kuwaiti / Civil Astronomical Hijri Conversion Algorithm
        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }
        var a = floor(y / 100.0).toInt()
        var b = 2 - a + floor(a / 4.0).toInt()
        if (y < 1583) b = 0
        if (y == 1582) {
            if (m > 10) b = -10
            if (m == 10) {
                b = 0
                if (day > 4) b = -10
            }
        }
        val jd = floor(365.25 * (y + 4716)).toInt() + floor(30.6001 * (m + 1)).toInt() + day + b - 1524
        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochAstro
        val cyc = floor(z / 10631.0).toInt()
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear).toInt()
        val iy = 30 * cyc + j
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5).toInt()
        if (im == 13) im = 12
        val id = (z - floor(29.5001 * im - 29.0)).toInt().coerceIn(1, 30)
        val monthIdx = (im - 1).coerceIn(0, 11)

        return HijriDate(
            day = id,
            month = im,
            year = iy,
            monthNameEn = monthsEn[monthIdx],
            monthNameBn = monthsBn[monthIdx]
        )
    }

    fun specialDaysFor(hijri: HijriDate, millis: Long, timezoneId: String): List<HijriSpecialDay> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            timeInMillis = millis
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val list = mutableListOf<HijriSpecialDay>()

        if (dow == Calendar.FRIDAY) {
            list += HijriSpecialDay("jumuah", "Jumu'ah Mubarak", "জুমুআহ মোবারক — সূরা কাহফ ও দরুদ পড়ুন")
        }
        if (dow == Calendar.MONDAY || dow == Calendar.THURSDAY) {
            list += HijriSpecialDay("sunnah_fast", "Sunnah Fasting Day", "নফল রোজার সুন্নাহ দিন (সোম/বৃহস্পতি)")
        }
        if (hijri.day in 13..15 && hijri.month != 9) {
            list += HijriSpecialDay("ayyam_bid", "Ayyam al-Bid (${hijri.day})", "আইয়ামে বীজ (${hijri.day}) — সুন্নাহ রোজার দিন")
        }
        when {
            hijri.month == 1 && hijri.day in 9..10 ->
                list += HijriSpecialDay("ashura", "Tasua / Ashura", "আশুরার বরকতময় দিন (৯-১০ মুহাররম)")
            hijri.month == 8 && hijri.day == 15 ->
                list += HijriSpecialDay("shaban_15", "Mid-Sha'ban", "শাবান মাসের মধ্যরাত — নফল ইবাদত ও তাওবা")
            hijri.month == 9 && hijri.day >= 21 && hijri.day % 2 == 1 ->
                list += HijriSpecialDay("qadr_night", "Odd Night of Last 10 Ramadan", "রমজানের শেষ দশকের বিজোড় রাত — শবে কদর অনুসন্ধান")
            hijri.month == 9 ->
                list += HijriSpecialDay("ramadan", "Blessed Month of Ramadan", "মাহে রমজান — সিয়াম ও কুরআনের মাস")
            hijri.month == 10 && hijri.day == 1 ->
                list += HijriSpecialDay("eid_fitr", "Eid al-Fitr", "ঈদুল ফিতর — তাকবীর ও শুকরিয়া")
            hijri.month == 12 && hijri.day == 9 ->
                list += HijriSpecialDay("arafah", "Day of Arafah", "আরাফার দিন — নফল রোজা ও বিশেষ দোয়া")
            hijri.month == 12 && hijri.day == 10 ->
                list += HijriSpecialDay("eid_adha", "Eid al-Adha", "ঈদুল আজহা")
        }
        return list
    }
}

data class HijriSpecialDay(
    val id: String,
    val titleEn: String,
    val titleBn: String
)

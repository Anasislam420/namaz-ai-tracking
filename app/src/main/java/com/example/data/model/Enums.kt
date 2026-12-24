package com.example.data.model

enum class Waqt(
    val orderIndex: Int,
    val defaultFard: Int,
    val defaultSunnahBefore: Int,
    val defaultSunnahAfter: Int,
    val defaultWitr: Int,
    val isFard: Boolean = true
) {
    FAJR(0, 2, 2, 0, 0, true),
    DHUHR(1, 4, 4, 2, 0, true),
    ASR(2, 4, 4, 0, 0, true),
    MAGHRIB(3, 3, 0, 2, 0, true),
    ISHA(4, 4, 4, 2, 0, true),
    WITR(5, 0, 0, 0, 3, false);

    val obligatoryRakat: Int
        get() = if (isFard) defaultFard else defaultWitr

    companion object {
        val fardEntries: List<Waqt>
            get() = entries.filter { it.isFard }

        fun fromNameOrNull(raw: String?): Waqt? =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

enum class PrayerStatus {
    NOT_PRAYED,
    COMPLETED,
    JAMAAT,
    INDIVIDUAL,
    QADA_AUTO,
    QADA,
    NOT_APPLICABLE;

    val isPrayedAsFard: Boolean
        get() = this == COMPLETED || this == JAMAAT || this == INDIVIDUAL

    val isAnyCompleted: Boolean
        get() = isPrayedAsFard || this == QADA

    val isQadaDebt: Boolean
        get() = this == QADA_AUTO

    companion object {
        fun fromNameOrDefault(raw: String?): PrayerStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_PRAYED
    }
}

enum class PrayerMode {
    ALONE,
    JAMAAT;

    companion object {
        fun fromNameOrDefault(raw: String?): PrayerMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ALONE
    }
}

enum class PrayerTiming {
    ON_TIME,
    LATE;

    companion object {
        fun fromNameOrDefault(raw: String?): PrayerTiming =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ON_TIME
    }
}

enum class AmalCadence {
    DAILY,
    WEEKLY;

    companion object {
        fun fromNameOrDefault(raw: String?): AmalCadence =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DAILY
    }
}

enum class ExcuseType {
    TRAVEL,
    ILLNESS,
    MENSTRUAL_PRIVATE;

    companion object {
        fun fromNameOrDefault(raw: String?): ExcuseType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TRAVEL
    }
}

enum class QadaItemStatus {
    PENDING,
    COMPLETED,
    EXCUSED;

    companion object {
        fun fromNameOrDefault(raw: String?): QadaItemStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class QadaItemSource {
    AUTO_EXPIRED,
    MANUAL_MISSED,
    BULK_ESTIMATED;

    companion object {
        fun fromNameOrDefault(raw: String?): QadaItemSource =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MANUAL_MISSED
    }
}

enum class AiAgentMode {
    AGENT,
    CHAT
}

enum class AiModelTier(val modelName: String) {
    BALANCED("gemini-4-hydrogen"),
    FAST("gemini-3.5-flash-lite")
}

enum class DayPhase {
    FAJR_DAWN,
    DAY,
    DUSK_MAGHRIB,
    NIGHT
}

enum class CalculationMethod(
    val displayNameEn: String,
    val displayNameBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null,
    val aladhanId: Int = 1
) {
    KARACHI(
        "Islamic Foundation BD / Karachi (18° / 18°)",
        "ইসলামিক ফাউন্ডেশন / করাচি (১৮° / ১৮°)",
        18.0,
        18.0,
        aladhanId = 1
    ),
    MWL(
        "Muslim World League (18° / 17°)",
        "মুসলিম ওয়ার্ল্ড লিগ (১৮° / ১৭°)",
        18.0,
        17.0,
        aladhanId = 3
    ),
    ISNA(
        "ISNA North America (15° / 15°)",
        "ইসনা উত্তর আমেরিকা (১৫° / ১৫°)",
        15.0,
        15.0,
        aladhanId = 2
    ),
    EGYPTIAN(
        "Egyptian General Authority (19.5° / 17.5°)",
        "মিশরীয় জেনারেল অথরিটি (১৯.৫° / ১৭.৫°)",
        19.5,
        17.5,
        aladhanId = 5
    ),
    UMM_AL_QURA(
        "Umm al-Qura, Makkah (18.5° / 90m)",
        "উম্মুল কুরা, মক্কা (১৮.৫° / ৯০ মি.)",
        18.5,
        0.0,
        90,
        aladhanId = 4
    );

    companion object {
        fun fromNameOrDefault(raw: String?): CalculationMethod =
            entries.firstOrNull { it.name == raw } ?: KARACHI
    }
}

enum class AsrMethod(val shadowFactor: Int, val aladhanSchool: Int) {
    HANAFI(2, 1),
    SHAFI(1, 0);

    companion object {
        fun fromNameOrDefault(raw: String?): AsrMethod =
            entries.firstOrNull { it.name == raw } ?: HANAFI
    }
}

enum class HighLatitudeMethod(val labelEn: String, val labelBn: String) {
    NONE("None", "প্রযোজ্য নয়"),
    MIDDLE_OF_NIGHT("Middle of Night", "রাতের মধ্যভাগ"),
    SEVENTH_OF_NIGHT("One-Seventh of Night", "রাতের এক-সপ্তমাংশ"),
    ANGLE_BASED("Angle-Based", "কৌণিক পদ্ধতি");

    companion object {
        fun fromNameOrDefault(raw: String?): HighLatitudeMethod =
            entries.firstOrNull { it.name == raw } ?: ANGLE_BASED
    }
}

enum class AppLanguage {
    BN,
    EN;

    companion object {
        fun fromNameOrDefault(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw } ?: BN
    }
}

enum class ThemeMode {
    LIGHT,
    DARK,
    EMERALD_CUSTOM,
    SYSTEM;

    companion object {
        fun fromNameOrDefault(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class ConflictResolutionMode {
    LATEST_WINS,
    CLOUD_OVERWRITES_LOCAL,
    MERGE_KEEP_LOCAL
}

data class CityPreset(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val countryEn: String,
    val countryBn: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
)

object CityDirectory {
    val presets: List<CityPreset> = listOf(
        CityPreset("khulna", "Khulna", "খুলনা", "Bangladesh", "বাংলাদেশ", 22.8456, 89.5403, "Asia/Dhaka"),
        CityPreset("dhaka", "Dhaka", "ঢাকা", "Bangladesh", "বাংলাদেশ", 23.8103, 90.4125, "Asia/Dhaka"),
        CityPreset("chattogram", "Chattogram", "চট্টগ্রাম", "Bangladesh", "বাংলাদেশ", 22.3569, 91.7832, "Asia/Dhaka"),
        CityPreset("rajshahi", "Rajshahi", "রাজশাহী", "Bangladesh", "বাংলাদেশ", 24.3745, 88.6042, "Asia/Dhaka"),
        CityPreset("sylhet", "Sylhet", "সিলেট", "Bangladesh", "বাংলাদেশ", 24.8949, 91.8687, "Asia/Dhaka"),
        CityPreset("barishal", "Barishal", "বরিশাল", "Bangladesh", "বাংলাদেশ", 22.7010, 90.3535, "Asia/Dhaka"),
        CityPreset("rangpur", "Rangpur", "রংপুর", "Bangladesh", "বাংলাদেশ", 25.7439, 89.2752, "Asia/Dhaka"),
        CityPreset("mymensingh", "Mymensingh", "ময়মনসিংহ", "Bangladesh", "বাংলাদেশ", 24.7471, 90.4203, "Asia/Dhaka"),
        CityPreset("makkah", "Makkah", "মক্কা", "Saudi Arabia", "সৌদি আরব", 21.4225, 39.8262, "Asia/Riyadh"),
        CityPreset("madinah", "Madinah", "মদিনা", "Saudi Arabia", "সৌদি আরব", 24.4672, 39.6112, "Asia/Riyadh"),
        CityPreset("london", "London", "লন্ডন", "United Kingdom", "যুক্তরাজ্য", 51.5072, -0.1276, "Europe/London"),
        CityPreset("new_york", "New York", "নিউ ইয়র্ক", "United States", "যুক্তরাষ্ট্র", 40.7128, -74.0060, "America/New_York"),
        CityPreset("kuala_lumpur", "Kuala Lumpur", "কুয়ালালামপুর", "Malaysia", "মালয়েশিয়া", 3.1390, 101.6869, "Asia/Kuala_Lumpur")
    )
}

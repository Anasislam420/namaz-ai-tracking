package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AiChatHistoryEntity
import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.BackupMetadataEntity
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.ExcusedPeriodEntity
import com.example.data.model.NotificationSettingsEntity
import com.example.data.model.PrayerAuditLogEntity
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.QadaDebtItemEntity
import com.example.data.model.QadaLogEntity
import com.example.data.model.QadaRecordEntity
import com.example.data.model.RakatRecordEntity
import com.example.data.model.RakatTemplateEntity
import com.example.data.model.TasbihStateEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt

@Database(
    entities = [
        UserProfileEntity::class,
        PrayerSettingsEntity::class,
        PrayerScheduleEntity::class,
        DailyPrayerRecordEntity::class,
        RakatRecordEntity::class,
        RakatTemplateEntity::class,
        AmalTargetEntity::class,
        AmalRecordEntity::class,
        QadaRecordEntity::class,
        QadaLogEntity::class,
        QadaDebtItemEntity::class,
        PrayerAuditLogEntity::class,
        ExcusedPeriodEntity::class,
        TasbihStateEntity::class,
        NotificationSettingsEntity::class,
        AiChatHistoryEntity::class,
        BackupMetadataEntity::class,
        DiaryEntryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SalahTrackDatabase : RoomDatabase() {
    abstract fun salahTrackDao(): SalahTrackDao

    companion object {
        @Volatile
        private var INSTANCE: SalahTrackDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN appLockEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN useBiometricLock INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aladhanSyncEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiActionModeDefault INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiModelTier TEXT NOT NULL DEFAULT 'BALANCED'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN qadaDailyGoal INTEGER NOT NULL DEFAULT 2")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN monthlyFardGoalPct INTEGER NOT NULL DEFAULT 90")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN trackingStartDateKey TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN prayerMode TEXT NOT NULL DEFAULT 'ALONE'")
                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN prayerTiming TEXT NOT NULL DEFAULT 'ON_TIME'")
                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN sunnahChecklistJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN howPrayedNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN originalDateKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE daily_prayer_records ADD COLUMN qadaCompletedAtMillis INTEGER")

                db.execSQL("ALTER TABLE amal_targets ADD COLUMN cadence TEXT NOT NULL DEFAULT 'DAILY'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS qada_debt_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        originalDateKey TEXT NOT NULL,
                        waqt TEXT NOT NULL,
                        source TEXT NOT NULL,
                        status TEXT NOT NULL,
                        qadaMode TEXT NOT NULL,
                        completedAtMillis INTEGER,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_qada_debt_items_originalDateKey_waqt ON qada_debt_items (originalDateKey, waqt)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS prayer_audit_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateKey TEXT NOT NULL,
                        waqt TEXT NOT NULL,
                        previousStatus TEXT NOT NULL,
                        newStatus TEXT NOT NULL,
                        previousSnapshotJson TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        source TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS excused_periods (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startDateKey TEXT NOT NULL,
                        endDateKey TEXT NOT NULL,
                        type TEXT NOT NULL,
                        note TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tasbih_state (
                        presetId TEXT PRIMARY KEY NOT NULL,
                        labelEn TEXT NOT NULL,
                        labelBn TEXT NOT NULL,
                        arabicText TEXT NOT NULL,
                        count INTEGER NOT NULL,
                        target INTEGER NOT NULL,
                        totalLifetime INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SalahTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SalahTrackDatabase::class.java,
                    "salahtrack_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun resetDatabaseFiles(context: Context) {
            synchronized(this) {
                runCatching { INSTANCE?.close() }
                INSTANCE = null
                val appCtx = context.applicationContext
                val dbFile = appCtx.getDatabasePath("salahtrack_db")
                listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
                    runCatching { java.io.File(dbFile.path + suffix).delete() }
                }
            }
        }
    }
}

object DatabaseSeeder {
    suspend fun ensureDefaults(dao: SalahTrackDao) {
        if (dao.getUserProfileOnce() == null) {
            dao.upsertUserProfile(UserProfileEntity())
        }
        if (dao.getPrayerSettingsOnce() == null) {
            dao.upsertPrayerSettings(PrayerSettingsEntity())
        }
        dao.insertRakatTemplatesIfMissing(
            listOf(
                RakatTemplateEntity(Waqt.FAJR.name, fardRakat = 2, sunnahBefore = 2, sunnahAfter = 0, witrRakat = 0, trackSunnahBefore = true, trackSunnahAfter = false, trackWitr = false),
                RakatTemplateEntity(Waqt.DHUHR.name, fardRakat = 4, sunnahBefore = 4, sunnahAfter = 2, witrRakat = 0, trackSunnahBefore = true, trackSunnahAfter = true, trackWitr = false),
                RakatTemplateEntity(Waqt.ASR.name, fardRakat = 4, sunnahBefore = 4, sunnahAfter = 0, witrRakat = 0, trackSunnahBefore = false, trackSunnahAfter = false, trackWitr = false),
                RakatTemplateEntity(Waqt.MAGHRIB.name, fardRakat = 3, sunnahBefore = 0, sunnahAfter = 2, witrRakat = 0, trackSunnahBefore = false, trackSunnahAfter = true, trackWitr = false),
                RakatTemplateEntity(Waqt.ISHA.name, fardRakat = 4, sunnahBefore = 4, sunnahAfter = 2, witrRakat = 0, trackSunnahBefore = false, trackSunnahAfter = true, trackWitr = false),
                RakatTemplateEntity(Waqt.WITR.name, fardRakat = 0, sunnahBefore = 0, sunnahAfter = 0, witrRakat = 3, trackSunnahBefore = false, trackSunnahAfter = false, trackWitr = true)
            )
        )
        dao.insertAmalTargetsIfMissing(
            listOf(
                AmalTargetEntity("quran_recitation", "Quran Recitation", "কুরআন তিলাওয়াত", "QURAN", 1, "pages", "পৃষ্ঠা", "DAILY", true, false, 1),
                AmalTargetEntity("quran_study", "Quran Study & Tafsir", "কুরআন অধ্যয়ন", "QURAN", 10, "mins", "মিনিট", "DAILY", true, false, 2),
                AmalTargetEntity("morning_evening_dhikr", "Morning & Evening Dhikr", "সকাল-সন্ধ্যার যিকির", "DHIKR", 2, "sessions", "বেলা", "DAILY", true, false, 3),
                AmalTargetEntity("istighfar", "Istighfar", "ইস্তিগফার", "DHIKR", 100, "times", "বার", "DAILY", true, false, 4),
                AmalTargetEntity("durood", "Durood Sharif", "দরুদ শরিফ", "DHIKR", 100, "times", "বার", "DAILY", true, false, 5),
                AmalTargetEntity("tahajjud", "Tahajjud Prayer", "তাহাজ্জুদ নামাজ", "NAFL", 2, "rakat", "রাকাত", "DAILY", false, false, 6),
                AmalTargetEntity("ishraq", "Ishraq Prayer", "ইশরাক নামাজ", "NAFL", 2, "rakat", "রাকাত", "DAILY", false, false, 7),
                AmalTargetEntity("chasht", "Chasht / Duha Prayer", "চাশত / দুহা", "NAFL", 2, "rakat", "রাকাত", "DAILY", false, false, 8),
                AmalTargetEntity("awwabin", "Awwabin Prayer", "আওয়াবিন নামাজ", "NAFL", 6, "rakat", "রাকাত", "DAILY", false, false, 9),
                AmalTargetEntity("nafl_fasting", "Nafl Fasting", "নফল রোজা", "FASTING", 1, "days", "দিন", "WEEKLY", false, false, 10),
                AmalTargetEntity("sadaqah", "Charity / Sadaqah", "দান-সদকা", "CHARITY", 1, "times", "বার", "DAILY", true, false, 11),
                AmalTargetEntity("islamic_book", "Islamic Book Study", "ইসলামিক বই অধ্যয়ন", "KNOWLEDGE", 15, "mins", "মিনিট", "DAILY", true, false, 12)
            )
        )
        dao.insertQadaRecordsIfMissing(
            Waqt.entries.map { QadaRecordEntity(waqt = it.name, remainingCount = 0, completedCount = 0, dailyPlanTarget = 1) }
        )
        dao.insertNotificationSettingsIfMissing(
            Waqt.entries.map { NotificationSettingsEntity(waqt = it.name) }
        )
        dao.insertTasbihStatesIfMissing(
            listOf(
                TasbihStateEntity("subhanallah", "SubhanAllah", "সুবহানাল্লাহ", "سُبْحَانَ اللَّهِ", 0, 33, 0),
                TasbihStateEntity("alhamdulillah", "Alhamdulillah", "আলহামদুলিল্লাহ", "الْحَمْدُ لِلَّهِ", 0, 33, 0),
                TasbihStateEntity("allahuakbar", "Allahu Akbar", "আল্লাহু আকবার", "اللَّهُ أَكْبَرُ", 0, 34, 0),
                TasbihStateEntity("astaghfirullah", "Astaghfirullah", "আস্তাগফিরুল্লাহ", "أَسْتَغْفِرُ اللَّهَ", 0, 100, 0),
                TasbihStateEntity("durood", "Durood Sharif", "দরুদ শরিফ", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", 0, 100, 0)
            )
        )
    }
}

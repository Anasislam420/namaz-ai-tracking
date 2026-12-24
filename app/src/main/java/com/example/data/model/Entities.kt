package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_user",
    val displayName: String = "Muslim Brother/Sister",
    val country: String = "Bangladesh",
    val city: String = "Khulna",
    val language: String = AppLanguage.BN.name,
    val timezoneId: String = "Asia/Dhaka",
    val themeMode: String = ThemeMode.SYSTEM.name,
    val fontScale: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val shareAnalyticsWithAi: Boolean = true,
    val autoBackupEnabled: Boolean = false,
    val ramadanModeEnabled: Boolean = false,
    val appLockEnabled: Boolean = false,
    val useBiometricLock: Boolean = false,
    val aladhanSyncEnabled: Boolean = false,
    val aiActionModeDefault: Boolean = true,
    val aiModelTier: String = AiModelTier.BALANCED.name,
    val qadaDailyGoal: Int = 2,
    val monthlyFardGoalPct: Int = 90,
    val trackingStartDateKey: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_settings")
data class PrayerSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val latitude: Double = 22.8456,
    val longitude: Double = 89.5403,
    val cityName: String = "Khulna",
    val countryName: String = "Bangladesh",
    val timezoneId: String = "Asia/Dhaka",
    val calculationMethod: String = CalculationMethod.KARACHI.name,
    val asrMethod: String = AsrMethod.HANAFI.name,
    val highLatitudeMethod: String = HighLatitudeMethod.ANGLE_BASED.name,
    val globalAdjustmentMin: Int = 0,
    val fajrAdjustmentMin: Int = 0,
    val dhuhrAdjustmentMin: Int = 0,
    val asrAdjustmentMin: Int = 0,
    val maghribAdjustmentMin: Int = 0,
    val ishaAdjustmentMin: Int = 0,
    val useGpsLocation: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "prayer_schedules",
    indices = [Index(value = ["dateKey"], unique = true)]
)
data class PrayerScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val calculationMethod: String,
    val locationLabel: String,
    val calculatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_prayer_records",
    indices = [Index(value = ["dateKey", "waqt"], unique = true)]
)
data class DailyPrayerRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val waqt: String,
    val status: String = PrayerStatus.NOT_PRAYED.name,
    val fardRakat: Int = 0,
    val sunnahBefore: Int = 0,
    val sunnahAfter: Int = 0,
    val naflRakat: Int = 0,
    val witrRakat: Int = 0,
    val inJamaat: Boolean = false,
    val completionTimeMillis: Long? = null,
    val note: String = "",
    val prayerMode: String = PrayerMode.ALONE.name,
    val prayerTiming: String = PrayerTiming.ON_TIME.name,
    val sunnahChecklistJson: String = "",
    val howPrayedNote: String = "",
    val originalDateKey: String = "",
    val qadaCompletedAtMillis: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "rakat_records",
    foreignKeys = [
        ForeignKey(
            entity = DailyPrayerRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["prayerRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["prayerRecordId"])]
)
data class RakatRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prayerRecordId: Long,
    val dateKey: String,
    val waqt: String,
    val category: String, // FARD, SUNNAH_BEFORE, SUNNAH_AFTER, WITR, NAFL
    val rakatCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rakat_templates")
data class RakatTemplateEntity(
    @PrimaryKey val waqt: String,
    val fardRakat: Int,
    val sunnahBefore: Int,
    val sunnahAfter: Int,
    val witrRakat: Int,
    val trackSunnahBefore: Boolean = true,
    val trackSunnahAfter: Boolean = true,
    val trackWitr: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "amal_targets")
data class AmalTargetEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleBn: String,
    val category: String = "WORSHIP",
    val dailyTarget: Int = 1,
    val unitEn: String = "times",
    val unitBn: String = "বার",
    val cadence: String = AmalCadence.DAILY.name,
    val active: Boolean = true,
    val custom: Boolean = false,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "amal_records",
    foreignKeys = [
        ForeignKey(
            entity = AmalTargetEntity::class,
            parentColumns = ["id"],
            childColumns = ["targetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["dateKey", "targetId"], unique = true), Index(value = ["targetId"])]
)
data class AmalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val targetId: String,
    val completedCount: Int = 0,
    val targetCount: Int = 1,
    val completed: Boolean = false,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qada_records")
data class QadaRecordEntity(
    @PrimaryKey val waqt: String,
    val remainingCount: Int = 0,
    val completedCount: Int = 0,
    val dailyPlanTarget: Int = 1,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qada_logs")
data class QadaLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val waqt: String,
    val countCompleted: Int = 1,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "qada_debt_items",
    indices = [Index(value = ["originalDateKey", "waqt"])]
)
data class QadaDebtItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalDateKey: String,
    val waqt: String,
    val source: String = QadaItemSource.AUTO_EXPIRED.name,
    val status: String = QadaItemStatus.PENDING.name,
    val qadaMode: String = PrayerMode.ALONE.name,
    val completedAtMillis: Long? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_audit_logs")
data class PrayerAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val waqt: String,
    val previousStatus: String,
    val newStatus: String,
    val previousSnapshotJson: String,
    val reason: String,
    val source: String, // MANUAL, AUTO_QADA, NOTIFICATION, AI_AGENT, UNDO
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "excused_periods")
data class ExcusedPeriodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDateKey: String,
    val endDateKey: String,
    val type: String = ExcuseType.TRAVEL.name,
    val note: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_state")
data class TasbihStateEntity(
    @PrimaryKey val presetId: String,
    val labelEn: String,
    val labelBn: String,
    val arabicText: String,
    val count: Int = 0,
    val target: Int = 33,
    val totalLifetime: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_settings")
data class NotificationSettingsEntity(
    @PrimaryKey val waqt: String,
    val enabled: Boolean = true,
    val preReminderMinutes: Int = 15,
    val preReminderEnabled: Boolean = true,
    val atTimeEnabled: Boolean = true,
    val postTrackingReminderEnabled: Boolean = true,
    val postTrackingDelayMinutes: Int = 35,
    val silentMode: Boolean = false,
    val soundTone: String = "DEFAULT", // DEFAULT, SOFT_CHIME, ADHAN_ALERT
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_chat_history")
data class AiChatHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // USER, ASSISTANT
    val message: String,
    val proposedActionJson: String? = null,
    val actionApplied: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "backup_metadata")
data class BackupMetadataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountEmail: String = "",
    val status: String, // SUCCESS, FAILED
    val backupType: String, // MANUAL, AUTOMATIC, RESTORE, JSON_EXPORT, JSON_IMPORT
    val recordCount: Int = 0,
    val errorMessage: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "diary_entries",
    indices = [Index(value = ["dateKey"], unique = true)]
)
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val goodDeed: String = "",
    val improvementGoal: String = "",
    val lessonLearned: String = "",
    val ramadanFasted: Boolean = false,
    val taraweehRakat: Int = 0,
    val quranJuz: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

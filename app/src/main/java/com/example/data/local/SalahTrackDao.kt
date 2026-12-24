package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.AiChatHistoryEntity
import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.BackupMetadataEntity
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.ExcusedPeriodEntity
import com.example.data.model.NotificationSettingsEntity
import com.example.data.model.PrayerAuditLogEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerScheduleEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.QadaDebtItemEntity
import com.example.data.model.QadaItemSource
import com.example.data.model.QadaItemStatus
import com.example.data.model.QadaLogEntity
import com.example.data.model.QadaRecordEntity
import com.example.data.model.RakatRecordEntity
import com.example.data.model.RakatTemplateEntity
import com.example.data.model.TasbihStateEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt
import com.example.domain.PrayerStatusStateMachine
import kotlinx.coroutines.flow.Flow

@Dao
interface SalahTrackDao {

    // UserProfile
    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // PrayerSettings
    @Query("SELECT * FROM prayer_settings WHERE id = 1 LIMIT 1")
    fun observePrayerSettings(): Flow<PrayerSettingsEntity?>

    @Query("SELECT * FROM prayer_settings WHERE id = 1 LIMIT 1")
    suspend fun getPrayerSettingsOnce(): PrayerSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerSettings(settings: PrayerSettingsEntity)

    // PrayerSchedule
    @Query("SELECT * FROM prayer_schedules WHERE dateKey = :dateKey LIMIT 1")
    fun observeScheduleForDate(dateKey: String): Flow<PrayerScheduleEntity?>

    @Query("SELECT * FROM prayer_schedules WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getScheduleForDateOnce(dateKey: String): PrayerScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: PrayerScheduleEntity)

    // DailyPrayerRecord
    @Query("SELECT * FROM daily_prayer_records WHERE dateKey = :dateKey")
    fun observePrayerRecordsForDate(dateKey: String): Flow<List<DailyPrayerRecordEntity>>

    @Query("SELECT * FROM daily_prayer_records ORDER BY dateKey DESC")
    fun observeAllPrayerRecords(): Flow<List<DailyPrayerRecordEntity>>

    @Query("SELECT * FROM daily_prayer_records WHERE dateKey >= :startDate AND dateKey <= :endDate ORDER BY dateKey ASC")
    fun observePrayerRecordsInRange(startDate: String, endDate: String): Flow<List<DailyPrayerRecordEntity>>

    @Query("SELECT * FROM daily_prayer_records ORDER BY dateKey DESC")
    suspend fun getAllPrayerRecordsOnce(): List<DailyPrayerRecordEntity>

    @Query("SELECT * FROM daily_prayer_records WHERE dateKey = :dateKey AND waqt = :waqt LIMIT 1")
    suspend fun getPrayerRecordOnce(dateKey: String, waqt: String): DailyPrayerRecordEntity?

    @Query("SELECT * FROM daily_prayer_records WHERE id = :id LIMIT 1")
    suspend fun getPrayerRecordByIdOnce(id: Long): DailyPrayerRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplacePrayerRecord(record: DailyPrayerRecordEntity): Long

    @Query("DELETE FROM daily_prayer_records WHERE id = :id")
    suspend fun deletePrayerRecordById(id: Long)

    // RakatRecord
    @Query("DELETE FROM rakat_records WHERE prayerRecordId = :prayerRecordId")
    suspend fun deleteRakatRecordsForPrayer(prayerRecordId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRakatRecords(records: List<RakatRecordEntity>)

    @Transaction
    suspend fun upsertPrayerWithRakats(
        dateKey: String,
        waqt: Waqt,
        status: PrayerStatus,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        completionTimeMillis: Long?,
        note: String,
        prayerMode: String = if (inJamaat) PrayerMode.JAMAAT.name else PrayerMode.ALONE.name,
        prayerTiming: String = PrayerTiming.ON_TIME.name,
        sunnahChecklistJson: String = "",
        howPrayedNote: String = "",
        originalDateKey: String = "",
        qadaCompletedAtMillis: Long? = null,
        auditSource: String = "MANUAL",
        auditReason: String = "",
        updatedAt: Long = System.currentTimeMillis()
    ): Long {
        val existing = getPrayerRecordOnce(dateKey, waqt.name)
        val prevSnapshot = PrayerStatusStateMachine.serializeSnapshot(existing)
        val prevStatus = existing?.status ?: PrayerStatus.NOT_PRAYED.name

        val entity = if (existing != null) {
            existing.copy(
                status = status.name,
                fardRakat = fardRakat,
                sunnahBefore = sunnahBefore,
                sunnahAfter = sunnahAfter,
                naflRakat = naflRakat,
                witrRakat = witrRakat,
                inJamaat = inJamaat,
                completionTimeMillis = completionTimeMillis,
                note = note,
                prayerMode = prayerMode,
                prayerTiming = prayerTiming,
                sunnahChecklistJson = sunnahChecklistJson.ifBlank { existing.sunnahChecklistJson },
                howPrayedNote = howPrayedNote.ifBlank { existing.howPrayedNote },
                originalDateKey = originalDateKey.ifBlank { existing.originalDateKey },
                qadaCompletedAtMillis = qadaCompletedAtMillis ?: existing.qadaCompletedAtMillis,
                updatedAt = updatedAt
            )
        } else {
            DailyPrayerRecordEntity(
                dateKey = dateKey,
                waqt = waqt.name,
                status = status.name,
                fardRakat = fardRakat,
                sunnahBefore = sunnahBefore,
                sunnahAfter = sunnahAfter,
                naflRakat = naflRakat,
                witrRakat = witrRakat,
                inJamaat = inJamaat,
                completionTimeMillis = completionTimeMillis,
                note = note,
                prayerMode = prayerMode,
                prayerTiming = prayerTiming,
                sunnahChecklistJson = sunnahChecklistJson,
                howPrayedNote = howPrayedNote,
                originalDateKey = originalDateKey,
                qadaCompletedAtMillis = qadaCompletedAtMillis,
                createdAt = updatedAt,
                updatedAt = updatedAt
            )
        }
        val rowId = insertOrReplacePrayerRecord(entity)
        val resolvedId = if (existing != null) existing.id else rowId
        deleteRakatRecordsForPrayer(resolvedId)
        val rakats = buildList {
            if (fardRakat > 0) add(RakatRecordEntity(prayerRecordId = resolvedId, dateKey = dateKey, waqt = waqt.name, category = "FARD", rakatCount = fardRakat, updatedAt = updatedAt))
            if (sunnahBefore > 0) add(RakatRecordEntity(prayerRecordId = resolvedId, dateKey = dateKey, waqt = waqt.name, category = "SUNNAH_BEFORE", rakatCount = sunnahBefore, updatedAt = updatedAt))
            if (sunnahAfter > 0) add(RakatRecordEntity(prayerRecordId = resolvedId, dateKey = dateKey, waqt = waqt.name, category = "SUNNAH_AFTER", rakatCount = sunnahAfter, updatedAt = updatedAt))
            if (witrRakat > 0) add(RakatRecordEntity(prayerRecordId = resolvedId, dateKey = dateKey, waqt = waqt.name, category = "WITR", rakatCount = witrRakat, updatedAt = updatedAt))
            if (naflRakat > 0) add(RakatRecordEntity(prayerRecordId = resolvedId, dateKey = dateKey, waqt = waqt.name, category = "NAFL", rakatCount = naflRakat, updatedAt = updatedAt))
        }
        if (rakats.isNotEmpty()) insertRakatRecords(rakats)

        if (auditSource != "UNDO") {
            insertAuditLog(
                PrayerAuditLogEntity(
                    dateKey = dateKey,
                    waqt = waqt.name,
                    previousStatus = prevStatus,
                    newStatus = status.name,
                    previousSnapshotJson = prevSnapshot,
                    reason = auditReason.ifBlank { "${prevStatus} -> ${status.name}" },
                    source = auditSource,
                    createdAt = updatedAt
                )
            )
        }

        // Sync itemized Qada debt if transitioning into/out of QADA_AUTO or QADA
        if (status == PrayerStatus.QADA_AUTO || status == PrayerStatus.NOT_PRAYED) {
            if (status == PrayerStatus.QADA_AUTO) {
                val existingDebt = getPendingQadaDebtItemOnce(dateKey, waqt.name)
                if (existingDebt == null) {
                    insertQadaDebtItem(
                        QadaDebtItemEntity(
                            originalDateKey = dateKey,
                            waqt = waqt.name,
                            source = if (auditSource == "AUTO_QADA") QadaItemSource.AUTO_EXPIRED.name else QadaItemSource.MANUAL_MISSED.name,
                            status = QadaItemStatus.PENDING.name,
                            note = note,
                            createdAt = updatedAt
                        )
                    )
                    incrementQadaRemaining(waqt, 1)
                }
            }
        } else if (status.isAnyCompleted || status == PrayerStatus.NOT_APPLICABLE) {
            val pendingDebt = getPendingQadaDebtItemOnce(dateKey, waqt.name)
            if (pendingDebt != null) {
                if (status == PrayerStatus.QADA) {
                    updateQadaDebtItem(
                        pendingDebt.copy(
                            status = QadaItemStatus.COMPLETED.name,
                            qadaMode = prayerMode,
                            completedAtMillis = qadaCompletedAtMillis ?: updatedAt
                        )
                    )
                    logQadaCompleted(dateKey, waqt, 1, note)
                } else {
                    updateQadaDebtItem(
                        pendingDebt.copy(
                            status = if (status == PrayerStatus.NOT_APPLICABLE) QadaItemStatus.EXCUSED.name else QadaItemStatus.COMPLETED.name,
                            completedAtMillis = updatedAt
                        )
                    )
                    decrementQadaRemainingOnly(waqt, 1)
                }
            }
        }
        return resolvedId
    }

    // Audit Log (Undo & Change History)
    @Query("SELECT * FROM prayer_audit_logs ORDER BY createdAt DESC LIMIT 100")
    fun observePrayerAuditLogs(): Flow<List<PrayerAuditLogEntity>>

    @Query("SELECT * FROM prayer_audit_logs ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestAuditLogOnce(): PrayerAuditLogEntity?

    @Insert
    suspend fun insertAuditLog(log: PrayerAuditLogEntity): Long

    @Query("DELETE FROM prayer_audit_logs WHERE id = :id")
    suspend fun deleteAuditLogById(id: Long)

    // RakatTemplate
    @Query("SELECT * FROM rakat_templates")
    fun observeRakatTemplates(): Flow<List<RakatTemplateEntity>>

    @Query("SELECT * FROM rakat_templates")
    suspend fun getRakatTemplatesOnce(): List<RakatTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRakatTemplate(template: RakatTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRakatTemplatesIfMissing(templates: List<RakatTemplateEntity>)

    // AmalTarget & AmalRecord
    @Query("SELECT * FROM amal_targets ORDER BY sortOrder ASC, titleEn ASC")
    fun observeAmalTargets(): Flow<List<AmalTargetEntity>>

    @Query("SELECT * FROM amal_targets")
    suspend fun getAmalTargetsOnce(): List<AmalTargetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAmalTarget(target: AmalTargetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAmalTargetsIfMissing(targets: List<AmalTargetEntity>)

    @Query("DELETE FROM amal_targets WHERE id = :targetId AND custom = 1")
    suspend fun deleteCustomAmalTarget(targetId: String)

    @Query("SELECT * FROM amal_records WHERE dateKey = :dateKey")
    fun observeAmalRecordsForDate(dateKey: String): Flow<List<AmalRecordEntity>>

    @Query("SELECT * FROM amal_records ORDER BY dateKey DESC")
    fun observeAllAmalRecords(): Flow<List<AmalRecordEntity>>

    @Query("SELECT * FROM amal_records")
    suspend fun getAllAmalRecordsOnce(): List<AmalRecordEntity>

    @Query("SELECT * FROM amal_records WHERE dateKey = :dateKey AND targetId = :targetId LIMIT 1")
    suspend fun getAmalRecordOnce(dateKey: String, targetId: String): AmalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAmalRecord(record: AmalRecordEntity)

    // Qada Aggregate & Itemized Debt
    @Query("SELECT * FROM qada_records")
    fun observeQadaRecords(): Flow<List<QadaRecordEntity>>

    @Query("SELECT * FROM qada_records")
    suspend fun getQadaRecordsOnce(): List<QadaRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQadaRecord(record: QadaRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQadaRecordsIfMissing(records: List<QadaRecordEntity>)

    @Query("SELECT * FROM qada_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeQadaLogs(): Flow<List<QadaLogEntity>>

    @Insert
    suspend fun insertQadaLog(log: QadaLogEntity)

    @Query("SELECT * FROM qada_debt_items ORDER BY originalDateKey DESC, createdAt DESC")
    fun observeQadaDebtItems(): Flow<List<QadaDebtItemEntity>>

    @Query("SELECT * FROM qada_debt_items WHERE originalDateKey = :dateKey AND waqt = :waqt AND status = 'PENDING' LIMIT 1")
    suspend fun getPendingQadaDebtItemOnce(dateKey: String, waqt: String): QadaDebtItemEntity?

    @Query("SELECT * FROM qada_debt_items WHERE id = :id LIMIT 1")
    suspend fun getQadaDebtItemByIdOnce(id: Long): QadaDebtItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQadaDebtItem(item: QadaDebtItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateQadaDebtItem(item: QadaDebtItemEntity)

    @Transaction
    suspend fun incrementQadaRemaining(waqt: Waqt, count: Int) {
        val current = getQadaRecordsOnce().firstOrNull { it.waqt == waqt.name }
            ?: QadaRecordEntity(waqt = waqt.name)
        upsertQadaRecord(
            current.copy(
                remainingCount = (current.remainingCount + count).coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    @Transaction
    suspend fun decrementQadaRemainingOnly(waqt: Waqt, count: Int) {
        val current = getQadaRecordsOnce().firstOrNull { it.waqt == waqt.name }
            ?: QadaRecordEntity(waqt = waqt.name)
        upsertQadaRecord(
            current.copy(
                remainingCount = (current.remainingCount - count).coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    @Transaction
    suspend fun logQadaCompleted(dateKey: String, waqt: Waqt, count: Int, note: String) {
        val current = getQadaRecordsOnce().firstOrNull { it.waqt == waqt.name }
            ?: QadaRecordEntity(waqt = waqt.name)
        val dec = count.coerceAtLeast(1)
        val newRemaining = (current.remainingCount - dec).coerceAtLeast(0)
        upsertQadaRecord(
            current.copy(
                remainingCount = newRemaining,
                completedCount = current.completedCount + dec,
                updatedAt = System.currentTimeMillis()
            )
        )
        insertQadaLog(QadaLogEntity(dateKey = dateKey, waqt = waqt.name, countCompleted = dec, note = note))
    }

    // Excused Periods (Travel / Illness / Private Menstrual)
    @Query("SELECT * FROM excused_periods ORDER BY startDateKey DESC")
    fun observeExcusedPeriods(): Flow<List<ExcusedPeriodEntity>>

    @Query("SELECT * FROM excused_periods WHERE isActive = 1")
    suspend fun getActiveExcusedPeriodsOnce(): List<ExcusedPeriodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExcusedPeriod(period: ExcusedPeriodEntity): Long

    @Query("DELETE FROM excused_periods WHERE id = :id")
    suspend fun deleteExcusedPeriodById(id: Long)

    // Tasbih
    @Query("SELECT * FROM tasbih_state ORDER BY presetId ASC")
    fun observeTasbihStates(): Flow<List<TasbihStateEntity>>

    @Query("SELECT * FROM tasbih_state")
    suspend fun getTasbihStatesOnce(): List<TasbihStateEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTasbihStatesIfMissing(states: List<TasbihStateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbihState(state: TasbihStateEntity)

    // NotificationSettings
    @Query("SELECT * FROM notification_settings")
    fun observeNotificationSettings(): Flow<List<NotificationSettingsEntity>>

    @Query("SELECT * FROM notification_settings")
    suspend fun getNotificationSettingsOnce(): List<NotificationSettingsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotificationSetting(setting: NotificationSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNotificationSettingsIfMissing(settings: List<NotificationSettingsEntity>)

    // AI Chat History
    @Query("SELECT * FROM ai_chat_history ORDER BY createdAt ASC")
    fun observeAiChatHistory(): Flow<List<AiChatHistoryEntity>>

    @Insert
    suspend fun insertAiChatMessage(message: AiChatHistoryEntity): Long

    @Query("UPDATE ai_chat_history SET actionApplied = 1 WHERE id = :id")
    suspend fun markAiActionApplied(id: Long)

    @Query("DELETE FROM ai_chat_history WHERE id = :id")
    suspend fun deleteAiChatMessage(id: Long)

    @Query("DELETE FROM ai_chat_history")
    suspend fun clearAiChatHistory()

    // Backup Metadata
    @Query("SELECT * FROM backup_metadata ORDER BY timestamp DESC LIMIT 20")
    fun observeBackupMetadata(): Flow<List<BackupMetadataEntity>>

    @Insert
    suspend fun insertBackupMetadata(meta: BackupMetadataEntity)

    // Diary & Ramadan
    @Query("SELECT * FROM diary_entries ORDER BY dateKey DESC")
    fun observeAllDiaryEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries")
    suspend fun getAllDiaryEntriesOnce(): List<DiaryEntryEntity>

    @Query("SELECT * FROM diary_entries WHERE dateKey = :dateKey LIMIT 1")
    fun observeDiaryEntryForDate(dateKey: String): Flow<DiaryEntryEntity?>

    @Query("SELECT * FROM diary_entries WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDiaryEntryOnce(dateKey: String): DiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiaryEntry(entry: DiaryEntryEntity)

    // Clear all user data
    @Transaction
    suspend fun clearAllUserTrackingData() {
        clearAiChatHistory()
        deleteAllPrayerRecords()
        deleteAllAmalRecords()
        deleteAllDiaryEntries()
        deleteAllQadaLogs()
        deleteAllQadaDebtItems()
        deleteAllPrayerAuditLogs()
        deleteAllExcusedPeriods()
        deleteAllQadaRecords()
        insertQadaRecordsIfMissing(
            Waqt.entries.map { QadaRecordEntity(waqt = it.name) }
        )
    }

    @Query("DELETE FROM daily_prayer_records")
    suspend fun deleteAllPrayerRecords()

    @Query("DELETE FROM amal_records")
    suspend fun deleteAllAmalRecords()

    @Query("DELETE FROM diary_entries")
    suspend fun deleteAllDiaryEntries()

    @Query("DELETE FROM qada_logs")
    suspend fun deleteAllQadaLogs()

    @Query("DELETE FROM qada_debt_items")
    suspend fun deleteAllQadaDebtItems()

    @Query("DELETE FROM prayer_audit_logs")
    suspend fun deleteAllPrayerAuditLogs()

    @Query("DELETE FROM excused_periods")
    suspend fun deleteAllExcusedPeriods()

    @Query("DELETE FROM qada_records")
    suspend fun deleteAllQadaRecords()
}

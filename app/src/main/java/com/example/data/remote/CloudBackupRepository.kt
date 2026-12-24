package com.example.data.remote

import android.content.Context
import android.os.Build
import com.example.R
import com.example.data.local.SalahTrackDao
import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AsrMethod
import com.example.data.model.BackupMetadataEntity
import com.example.data.model.CalculationMethod
import com.example.data.model.ConflictResolutionMode
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.QadaRecordEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class CloudBackupSummary(
    val recordCount: Int,
    val timestamp: Long,
    val accountEmail: String
)

class CloudBackupRepository(
    private val db: FirebaseFirestore?,
    private val dao: SalahTrackDao,
    private val auth: FirebaseAuth? = GoogleAuthManager.safeAuthOrNull()
) {
    constructor(context: Context, dao: SalahTrackDao) : this(
        db = runCatching {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        }.getOrNull(),
        dao = dao,
        auth = GoogleAuthManager.safeAuthOrNull()
    )

    private fun requireDb(): FirebaseFirestore {
        return db ?: throw IllegalStateException("Cloud backup service is unavailable right now.")
    }

    private fun requireUserId(): String {
        val firebaseAuth = auth ?: throw IllegalStateException("Authentication service is unavailable.")
        return firebaseAuth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google before accessing Cloud Backup.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(120).ifBlank { "item" }
    }

    suspend fun backupAllToCloud(backupType: String = "MANUAL"): Result<CloudBackupSummary> {
        val firestore = try {
            requireDb()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val email = auth?.currentUser?.email.orEmpty()
        var totalCount = 0

        return try {
            val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
            val settings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
            val prayers = dao.getAllPrayerRecordsOnce()
            val targets = dao.getAmalTargetsOnce()
            val amals = dao.getAllAmalRecordsOnce()
            val qadas = dao.getQadaRecordsOnce()
            val diaries = dao.getAllDiaryEntriesOnce()

            // 1. User Profile & Settings (/users/{uid})
            val userDocRef = firestore.collection("users").document(uid)
            val existingUserDoc = userDocRef.get().await()
            val nowMillis = System.currentTimeMillis()
            if (existingUserDoc.exists()) {
                userDocRef.update(
                    mapOf(
                        "displayName" to profile.displayName.take(100).ifBlank { "User" },
                        "country" to settings.countryName.take(100),
                        "city" to settings.cityName.take(100).ifBlank { "Khulna" },
                        "language" to AppLanguage.fromNameOrDefault(profile.language).name,
                        "timezoneId" to settings.timezoneId.take(100),
                        "calculationMethod" to CalculationMethod.fromNameOrDefault(settings.calculationMethod).name,
                        "asrMethod" to AsrMethod.fromNameOrDefault(settings.asrMethod).name,
                        "themeMode" to ThemeMode.fromNameOrDefault(profile.themeMode).name,
                        "fontScale" to profile.fontScale.toDouble().coerceIn(0.8, 1.6),
                        "latitude" to settings.latitude.coerceIn(-90.0, 90.0),
                        "longitude" to settings.longitude.coerceIn(-180.0, 180.0),
                        "autoBackup" to profile.autoBackupEnabled,
                        "lastBackupAt" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to profile.displayName.take(100).ifBlank { "User" },
                        "country" to settings.countryName.take(100),
                        "city" to settings.cityName.take(100).ifBlank { "Khulna" },
                        "language" to AppLanguage.fromNameOrDefault(profile.language).name,
                        "timezoneId" to settings.timezoneId.take(100),
                        "calculationMethod" to CalculationMethod.fromNameOrDefault(settings.calculationMethod).name,
                        "asrMethod" to AsrMethod.fromNameOrDefault(settings.asrMethod).name,
                        "themeMode" to ThemeMode.fromNameOrDefault(profile.themeMode).name,
                        "fontScale" to profile.fontScale.toDouble().coerceIn(0.8, 1.6),
                        "latitude" to settings.latitude.coerceIn(-90.0, 90.0),
                        "longitude" to settings.longitude.coerceIn(-180.0, 180.0),
                        "autoBackup" to profile.autoBackupEnabled,
                        "lastBackupAt" to nowMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            totalCount++

            // 2. Prayer Records (/users/{uid}/prayer_records/{id})
            val existingPrayerIds = userDocRef.collection("prayer_records").get().await().documents.map { it.id }.toSet()
            for (rec in prayers) {
                val docId = sanitizeId("${rec.dateKey}_${rec.waqt}")
                val docRef = userDocRef.collection("prayer_records").document(docId)
                val baseFields = mutableMapOf<String, Any>(
                    "dateKey" to rec.dateKey.take(10),
                    "waqt" to (Waqt.fromNameOrNull(rec.waqt)?.name ?: Waqt.FAJR.name),
                    "status" to PrayerStatus.fromNameOrDefault(rec.status).name,
                    "fardRakat" to rec.fardRakat.coerceIn(0, 20),
                    "sunnahBefore" to rec.sunnahBefore.coerceIn(0, 20),
                    "sunnahAfter" to rec.sunnahAfter.coerceIn(0, 20),
                    "naflRakat" to rec.naflRakat.coerceIn(0, 100),
                    "witrRakat" to rec.witrRakat.coerceIn(0, 20),
                    "inJamaat" to rec.inJamaat,
                    "note" to rec.note.take(1000),
                    "localUpdatedAt" to rec.updatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                rec.completionTimeMillis?.takeIf { it >= 0L }?.let {
                    baseFields["completionTimeMillis"] = it
                }
                if (docId in existingPrayerIds) {
                    docRef.update(baseFields).await()
                } else {
                    baseFields["userId"] = uid
                    baseFields["createdAt"] = FieldValue.serverTimestamp()
                    docRef.set(baseFields).await()
                }
                totalCount++
            }

            // 3. Amal Targets
            val existingTargetIds = userDocRef.collection("amal_targets").get().await().documents.map { it.id }.toSet()
            for (target in targets) {
                val docId = sanitizeId(target.id)
                val docRef = userDocRef.collection("amal_targets").document(docId)
                val fields = mutableMapOf<String, Any>(
                    "title" to target.titleEn.take(120).ifBlank { "Amal" },
                    "titleBn" to target.titleBn.take(120),
                    "category" to target.category.take(60),
                    "dailyTarget" to target.dailyTarget.coerceIn(1, 100000),
                    "unit" to target.unitEn.take(40).ifBlank { "times" },
                    "active" to target.active,
                    "custom" to target.custom,
                    "localUpdatedAt" to target.updatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (docId in existingTargetIds) {
                    docRef.update(fields).await()
                } else {
                    fields["userId"] = uid
                    fields["createdAt"] = FieldValue.serverTimestamp()
                    docRef.set(fields).await()
                }
                totalCount++
            }

            // 4. Amal Records
            val existingAmalIds = userDocRef.collection("amal_records").get().await().documents.map { it.id }.toSet()
            for (rec in amals) {
                val docId = sanitizeId("${rec.dateKey}_${rec.targetId}")
                val docRef = userDocRef.collection("amal_records").document(docId)
                val fields = mutableMapOf<String, Any>(
                    "dateKey" to rec.dateKey.take(10),
                    "targetId" to sanitizeId(rec.targetId),
                    "completedCount" to rec.completedCount.coerceIn(0, 100000),
                    "targetCount" to rec.targetCount.coerceIn(1, 100000),
                    "completed" to rec.completed,
                    "note" to rec.note.take(1000),
                    "localUpdatedAt" to rec.updatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (docId in existingAmalIds) {
                    docRef.update(fields).await()
                } else {
                    fields["userId"] = uid
                    fields["createdAt"] = FieldValue.serverTimestamp()
                    docRef.set(fields).await()
                }
                totalCount++
            }

            // 5. Qada Records
            val existingQadaIds = userDocRef.collection("qada_records").get().await().documents.map { it.id }.toSet()
            for (qada in qadas) {
                val docId = sanitizeId(qada.waqt)
                val docRef = userDocRef.collection("qada_records").document(docId)
                val fields = mutableMapOf<String, Any>(
                    "waqt" to (Waqt.fromNameOrNull(qada.waqt)?.name ?: Waqt.FAJR.name),
                    "remainingCount" to qada.remainingCount.coerceIn(0, 500000),
                    "completedCount" to qada.completedCount.coerceIn(0, 500000),
                    "dailyPlanTarget" to qada.dailyPlanTarget.coerceIn(0, 100),
                    "note" to qada.note.take(1000),
                    "localUpdatedAt" to qada.updatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (docId in existingQadaIds) {
                    docRef.update(fields).await()
                } else {
                    fields["userId"] = uid
                    fields["createdAt"] = FieldValue.serverTimestamp()
                    docRef.set(fields).await()
                }
                totalCount++
            }

            // 6. Diary Entries
            val existingDiaryIds = userDocRef.collection("diary_entries").get().await().documents.map { it.id }.toSet()
            for (entry in diaries) {
                val docId = sanitizeId(entry.dateKey)
                val docRef = userDocRef.collection("diary_entries").document(docId)
                val fields = mutableMapOf<String, Any>(
                    "dateKey" to entry.dateKey.take(10),
                    "goodDeed" to entry.goodDeed.take(2000),
                    "improvementGoal" to entry.improvementGoal.take(2000),
                    "lessonLearned" to entry.lessonLearned.take(2000),
                    "ramadanFasted" to entry.ramadanFasted,
                    "taraweehRakat" to entry.taraweehRakat.coerceIn(0, 40),
                    "quranJuz" to entry.quranJuz.coerceIn(0, 30),
                    "localUpdatedAt" to entry.updatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (docId in existingDiaryIds) {
                    docRef.update(fields).await()
                } else {
                    fields["userId"] = uid
                    fields["createdAt"] = FieldValue.serverTimestamp()
                    docRef.set(fields).await()
                }
                totalCount++
            }

            // 7. Backup Metadata
            val metaId = sanitizeId("backup_$nowMillis")
            userDocRef.collection("backup_metadata").document(metaId).set(
                mapOf(
                    "userId" to uid,
                    "deviceName" to "${Build.MANUFACTURER} ${Build.MODEL}".take(120).ifBlank { "Android Device" },
                    "recordCount" to totalCount,
                    "status" to "SUCCESS",
                    "backupType" to if (backupType == "AUTOMATIC") "AUTOMATIC" else "MANUAL",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            dao.insertBackupMetadata(
                BackupMetadataEntity(
                    accountEmail = email,
                    status = "SUCCESS",
                    backupType = backupType,
                    recordCount = totalCount,
                    timestamp = nowMillis
                )
            )
            Result.success(CloudBackupSummary(totalCount, nowMillis, email))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            dao.insertBackupMetadata(
                BackupMetadataEntity(
                    accountEmail = email,
                    status = "FAILED",
                    backupType = backupType,
                    recordCount = totalCount,
                    errorMessage = e.localizedMessage ?: "Backup failed"
                )
            )
            Result.failure(e)
        }
    }

    suspend fun restoreFromCloud(mode: ConflictResolutionMode): Result<CloudBackupSummary> {
        val firestore = try {
            requireDb()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val email = auth?.currentUser?.email.orEmpty()
        var restoredCount = 0

        return try {
            val userDocRef = firestore.collection("users").document(uid)
            val userSnap = userDocRef.get().await()
            if (userSnap.exists()) {
                val localProfile = dao.getUserProfileOnce() ?: UserProfileEntity()
                val localSettings = dao.getPrayerSettingsOnce() ?: PrayerSettingsEntity()
                val updatedProfile = localProfile.copy(
                    displayName = userSnap.getString("displayName") ?: localProfile.displayName,
                    language = userSnap.getString("language") ?: localProfile.language,
                    themeMode = userSnap.getString("themeMode") ?: localProfile.themeMode,
                    fontScale = (userSnap.getDouble("fontScale")?.toFloat() ?: localProfile.fontScale),
                    autoBackupEnabled = userSnap.getBoolean("autoBackup") ?: localProfile.autoBackupEnabled,
                    city = userSnap.getString("city") ?: localProfile.city,
                    country = userSnap.getString("country") ?: localProfile.country,
                    timezoneId = userSnap.getString("timezoneId") ?: localProfile.timezoneId,
                    onboardingCompleted = true,
                    updatedAt = System.currentTimeMillis()
                )
                val updatedSettings = localSettings.copy(
                    cityName = userSnap.getString("city") ?: localSettings.cityName,
                    countryName = userSnap.getString("country") ?: localSettings.countryName,
                    timezoneId = userSnap.getString("timezoneId") ?: localSettings.timezoneId,
                    calculationMethod = userSnap.getString("calculationMethod") ?: localSettings.calculationMethod,
                    asrMethod = userSnap.getString("asrMethod") ?: localSettings.asrMethod,
                    latitude = userSnap.getDouble("latitude") ?: localSettings.latitude,
                    longitude = userSnap.getDouble("longitude") ?: localSettings.longitude,
                    updatedAt = System.currentTimeMillis()
                )
                dao.upsertUserProfile(updatedProfile)
                dao.upsertPrayerSettings(updatedSettings)
                restoredCount++
            }

            // Restore Prayer Records with conflict resolution & duplicate prevention
            val cloudPrayers = userDocRef.collection("prayer_records").get().await().documents
            for (doc in cloudPrayers) {
                val dateKey = doc.getString("dateKey") ?: continue
                val waqt = Waqt.fromNameOrNull(doc.getString("waqt")) ?: continue
                val cloudUpdated = doc.getLong("localUpdatedAt") ?: 0L
                val existingLocal = dao.getPrayerRecordOnce(dateKey, waqt.name)
                if (shouldApplyCloud(existingLocal?.updatedAt, cloudUpdated, mode)) {
                    dao.upsertPrayerWithRakats(
                        dateKey = dateKey,
                        waqt = waqt,
                        status = PrayerStatus.fromNameOrDefault(doc.getString("status")),
                        fardRakat = (doc.getLong("fardRakat") ?: 0L).toInt(),
                        sunnahBefore = (doc.getLong("sunnahBefore") ?: 0L).toInt(),
                        sunnahAfter = (doc.getLong("sunnahAfter") ?: 0L).toInt(),
                        naflRakat = (doc.getLong("naflRakat") ?: 0L).toInt(),
                        witrRakat = (doc.getLong("witrRakat") ?: 0L).toInt(),
                        inJamaat = doc.getBoolean("inJamaat") ?: false,
                        completionTimeMillis = doc.getLong("completionTimeMillis"),
                        note = doc.getString("note") ?: "",
                        updatedAt = cloudUpdated.coerceAtLeast(System.currentTimeMillis())
                    )
                    restoredCount++
                }
            }

            // Restore Custom Amal Targets
            val cloudTargets = userDocRef.collection("amal_targets").get().await().documents
            val localTargetsById = dao.getAmalTargetsOnce().associateBy { it.id }
            for (doc in cloudTargets) {
                val existing = localTargetsById[doc.id]
                val cloudUpdated = doc.getLong("localUpdatedAt") ?: 0L
                if (shouldApplyCloud(existing?.updatedAt, cloudUpdated, mode)) {
                    dao.upsertAmalTarget(
                        AmalTargetEntity(
                            id = doc.id,
                            titleEn = doc.getString("title") ?: existing?.titleEn ?: "Amal",
                            titleBn = doc.getString("titleBn") ?: existing?.titleBn ?: (doc.getString("title") ?: "আমল"),
                            category = doc.getString("category") ?: existing?.category ?: "WORSHIP",
                            dailyTarget = (doc.getLong("dailyTarget") ?: 1L).toInt(),
                            unitEn = doc.getString("unit") ?: existing?.unitEn ?: "times",
                            unitBn = existing?.unitBn ?: (doc.getString("unit") ?: "বার"),
                            active = doc.getBoolean("active") ?: true,
                            custom = doc.getBoolean("custom") ?: false,
                            sortOrder = existing?.sortOrder ?: 50,
                            updatedAt = cloudUpdated
                        )
                    )
                    restoredCount++
                }
            }

            // Restore Amal Records
            val cloudAmals = userDocRef.collection("amal_records").get().await().documents
            for (doc in cloudAmals) {
                val dateKey = doc.getString("dateKey") ?: continue
                val targetId = doc.getString("targetId") ?: continue
                val cloudUpdated = doc.getLong("localUpdatedAt") ?: 0L
                val existingLocal = dao.getAmalRecordOnce(dateKey, targetId)
                if (shouldApplyCloud(existingLocal?.updatedAt, cloudUpdated, mode)) {
                    dao.upsertAmalRecord(
                        AmalRecordEntity(
                            id = existingLocal?.id ?: 0L,
                            dateKey = dateKey,
                            targetId = targetId,
                            completedCount = (doc.getLong("completedCount") ?: 0L).toInt(),
                            targetCount = (doc.getLong("targetCount") ?: 1L).toInt(),
                            completed = doc.getBoolean("completed") ?: false,
                            note = doc.getString("note") ?: "",
                            updatedAt = cloudUpdated
                        )
                    )
                    restoredCount++
                }
            }

            // Restore Qada Records
            val cloudQadas = userDocRef.collection("qada_records").get().await().documents
            val localQadaByWaqt = dao.getQadaRecordsOnce().associateBy { it.waqt }
            for (doc in cloudQadas) {
                val waqt = Waqt.fromNameOrNull(doc.getString("waqt")) ?: continue
                val cloudUpdated = doc.getLong("localUpdatedAt") ?: 0L
                val existingLocal = localQadaByWaqt[waqt.name]
                if (shouldApplyCloud(existingLocal?.updatedAt, cloudUpdated, mode)) {
                    dao.upsertQadaRecord(
                        QadaRecordEntity(
                            waqt = waqt.name,
                            remainingCount = (doc.getLong("remainingCount") ?: 0L).toInt(),
                            completedCount = (doc.getLong("completedCount") ?: 0L).toInt(),
                            dailyPlanTarget = (doc.getLong("dailyPlanTarget") ?: 1L).toInt(),
                            note = doc.getString("note") ?: "",
                            updatedAt = cloudUpdated
                        )
                    )
                    restoredCount++
                }
            }

            // Restore Diary Entries
            val cloudDiaries = userDocRef.collection("diary_entries").get().await().documents
            for (doc in cloudDiaries) {
                val dateKey = doc.getString("dateKey") ?: continue
                val cloudUpdated = doc.getLong("localUpdatedAt") ?: 0L
                val existingLocal = dao.getDiaryEntryOnce(dateKey)
                if (shouldApplyCloud(existingLocal?.updatedAt, cloudUpdated, mode)) {
                    dao.upsertDiaryEntry(
                        DiaryEntryEntity(
                            id = existingLocal?.id ?: 0L,
                            dateKey = dateKey,
                            goodDeed = doc.getString("goodDeed") ?: "",
                            improvementGoal = doc.getString("improvementGoal") ?: "",
                            lessonLearned = doc.getString("lessonLearned") ?: "",
                            ramadanFasted = doc.getBoolean("ramadanFasted") ?: false,
                            taraweehRakat = (doc.getLong("taraweehRakat") ?: 0L).toInt(),
                            quranJuz = (doc.getLong("quranJuz") ?: 0L).toInt(),
                            updatedAt = cloudUpdated
                        )
                    )
                    restoredCount++
                }
            }

            val nowMillis = System.currentTimeMillis()
            dao.insertBackupMetadata(
                BackupMetadataEntity(
                    accountEmail = email,
                    status = "SUCCESS",
                    backupType = "RESTORE",
                    recordCount = restoredCount,
                    timestamp = nowMillis
                )
            )
            Result.success(CloudBackupSummary(restoredCount, nowMillis, email))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
            dao.insertBackupMetadata(
                BackupMetadataEntity(
                    accountEmail = email,
                    status = "FAILED",
                    backupType = "RESTORE",
                    recordCount = restoredCount,
                    errorMessage = e.localizedMessage ?: "Restore failed"
                )
            )
            Result.failure(e)
        }
    }

    suspend fun deleteAllCloudData(): Result<Unit> {
        val firestore = try {
            requireDb()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            val userDocRef = firestore.collection("users").document(uid)
            val subcollections = listOf(
                "prayer_records",
                "amal_targets",
                "amal_records",
                "qada_records",
                "diary_entries",
                "backup_metadata"
            )
            for (sub in subcollections) {
                val docs = userDocRef.collection(sub).get().await().documents
                for (doc in docs) {
                    doc.reference.delete().await()
                }
            }
            userDocRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    private fun shouldApplyCloud(
        localUpdatedAt: Long?,
        cloudUpdatedAt: Long,
        mode: ConflictResolutionMode
    ): Boolean {
        if (localUpdatedAt == null) return true
        return when (mode) {
            ConflictResolutionMode.CLOUD_OVERWRITES_LOCAL -> true
            ConflictResolutionMode.MERGE_KEEP_LOCAL -> false
            ConflictResolutionMode.LATEST_WINS -> cloudUpdatedAt >= localUpdatedAt
        }
    }
}

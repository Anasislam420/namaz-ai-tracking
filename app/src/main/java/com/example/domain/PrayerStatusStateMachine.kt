package com.example.domain

import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.ExcuseType
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.Waqt

data class SunnahChecklistOption(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val rakat: Int,
    val category: String // SUNNAH_BEFORE, SUNNAH_AFTER, WITR, NAFL
)

object SunnahChecklistHelper {
    fun optionsFor(waqt: Waqt): List<SunnahChecklistOption> = when (waqt) {
        Waqt.FAJR -> listOf(
            SunnahChecklistOption("fajr_s_before_2", "2 Sunnah (Before Fard)", "২ রাকাত সুন্নতে মুয়াক্কাদাহ (ফরজের আগে)", 2, "SUNNAH_BEFORE")
        )
        Waqt.DHUHR -> listOf(
            SunnahChecklistOption("dhuhr_s_before_4", "4 Sunnah (Before Fard)", "৪ রাকাত সুন্নতে মুয়াক্কাদাহ (আগে)", 4, "SUNNAH_BEFORE"),
            SunnahChecklistOption("dhuhr_s_after_2", "2 Sunnah (After Fard)", "২ রাকাত সুন্নতে মুয়াক্কাদাহ (পরে)", 2, "SUNNAH_AFTER"),
            SunnahChecklistOption("dhuhr_nafl_2", "2 Nafl", "২ রাকাত নফল", 2, "NAFL")
        )
        Waqt.ASR -> listOf(
            SunnahChecklistOption("asr_s_before_4", "4 Sunnah (Before Fard)", "৪ রাকাত সুন্নতে গাইরে মুয়াক্কাদাহ", 4, "SUNNAH_BEFORE")
        )
        Waqt.MAGHRIB -> listOf(
            SunnahChecklistOption("maghrib_s_after_2", "2 Sunnah (After Fard)", "২ রাকাত সুন্নতে মুয়াক্কাদাহ", 2, "SUNNAH_AFTER"),
            SunnahChecklistOption("maghrib_nafl_2", "2 Nafl (Awwabin)", "২ রাকাত নফল (আওয়াবিন)", 2, "NAFL")
        )
        Waqt.ISHA -> listOf(
            SunnahChecklistOption("isha_s_before_4", "4 Sunnah (Before Fard)", "৪ রাকাত সুন্নত (আগে)", 4, "SUNNAH_BEFORE"),
            SunnahChecklistOption("isha_s_after_2", "2 Sunnah (After Fard)", "২ রাকাত সুন্নতে মুয়াক্কাদাহ (পরে)", 2, "SUNNAH_AFTER"),
            SunnahChecklistOption("isha_nafl_2", "2 Nafl", "২ রাকাত নফল", 2, "NAFL")
        )
        Waqt.WITR -> listOf(
            SunnahChecklistOption("witr_wajib_3", "3 Witr Wajib", "৩ রাকাত বিতর ওয়াজিব", 3, "WITR"),
            SunnahChecklistOption("tahajjud_2", "2 Nafl / Tahajjud", "২ রাকাত নফল / তাহাজ্জুদ", 2, "NAFL")
        )
    }

    fun parseCheckedKeys(json: String?): Set<String> {
        if (json.isNullOrBlank()) return emptySet()
        val arr = PureJson.parseArray(json) ?: return emptySet()
        return arr.mapNotNull { it as? String }.filter { it.isNotBlank() }.toSet()
    }

    fun encodeCheckedKeys(keys: Set<String>): String =
        PureJson.encodeValue(keys.sorted())
}

sealed interface PrayerAction {
    data class MarkPrayed(
        val mode: PrayerMode,
        val timing: PrayerTiming = PrayerTiming.ON_TIME,
        val fardRakat: Int? = null,
        val sunnahBefore: Int = 0,
        val sunnahAfter: Int = 0,
        val naflRakat: Int = 0,
        val witrRakat: Int = 0,
        val sunnahChecklistJson: String = "",
        val howPrayedNote: String = "",
        val note: String = ""
    ) : PrayerAction

    data object ExpireToAutoQada : PrayerAction

    data class MarkQadaCompleted(
        val mode: PrayerMode = PrayerMode.ALONE,
        val originalDateKey: String = "",
        val note: String = ""
    ) : PrayerAction

    data class MarkNotPrayed(
        val reason: String = ""
    ) : PrayerAction

    data class MarkExcused(
        val excuseType: ExcuseType
    ) : PrayerAction
}

data class TransitionOutcome(
    val updatedRecord: DailyPrayerRecordEntity,
    val changed: Boolean,
    val createdQadaDebt: Boolean,
    val settledQadaDebt: Boolean,
    val previousStatus: PrayerStatus
)

object PrayerStatusStateMachine {

    fun transition(
        dateKey: String,
        waqt: Waqt,
        existing: DailyPrayerRecordEntity?,
        action: PrayerAction,
        nowMillis: Long = System.currentTimeMillis()
    ): TransitionOutcome {
        val currentStatus = existing?.let { PrayerStatus.fromNameOrDefault(it.status) } ?: PrayerStatus.NOT_PRAYED
        val base = existing ?: DailyPrayerRecordEntity(
            dateKey = dateKey,
            waqt = waqt.name,
            status = PrayerStatus.NOT_PRAYED.name,
            createdAt = nowMillis,
            updatedAt = nowMillis
        )

        return when (action) {
            is PrayerAction.ExpireToAutoQada -> {
                if (currentStatus != PrayerStatus.NOT_PRAYED) {
                    TransitionOutcome(
                        updatedRecord = base,
                        changed = false,
                        createdQadaDebt = false,
                        settledQadaDebt = false,
                        previousStatus = currentStatus
                    )
                } else {
                    val updated = base.copy(
                        status = PrayerStatus.QADA_AUTO.name,
                        fardRakat = 0,
                        inJamaat = false,
                        originalDateKey = base.originalDateKey.ifBlank { dateKey },
                        completionTimeMillis = null,
                        updatedAt = nowMillis
                    )
                    TransitionOutcome(
                        updatedRecord = updated,
                        changed = true,
                        createdQadaDebt = true,
                        settledQadaDebt = false,
                        previousStatus = currentStatus
                    )
                }
            }

            is PrayerAction.MarkPrayed -> {
                val targetStatus = if (action.mode == PrayerMode.JAMAAT) {
                    PrayerStatus.JAMAAT
                } else {
                    PrayerStatus.INDIVIDUAL
                }
                val isSamePrayer = currentStatus == targetStatus &&
                    base.prayerMode == action.mode.name &&
                    base.prayerTiming == action.timing.name &&
                    action.note.isBlank() &&
                    action.howPrayedNote.isBlank()
                val fard = action.fardRakat ?: if (waqt.isFard) waqt.defaultFard else 0
                val witr = if (waqt == Waqt.WITR && action.witrRakat <= 0) waqt.defaultWitr else action.witrRakat
                val updated = base.copy(
                    status = targetStatus.name,
                    fardRakat = if (waqt.isFard) fard.coerceAtLeast(waqt.defaultFard) else 0,
                    sunnahBefore = action.sunnahBefore.coerceAtLeast(0),
                    sunnahAfter = action.sunnahAfter.coerceAtLeast(0),
                    naflRakat = action.naflRakat.coerceAtLeast(0),
                    witrRakat = witr.coerceAtLeast(0),
                    inJamaat = action.mode == PrayerMode.JAMAAT,
                    prayerMode = action.mode.name,
                    prayerTiming = action.timing.name,
                    sunnahChecklistJson = action.sunnahChecklistJson.ifBlank { base.sunnahChecklistJson },
                    howPrayedNote = action.howPrayedNote.ifBlank { base.howPrayedNote },
                    note = action.note.ifBlank { base.note },
                    completionTimeMillis = base.completionTimeMillis ?: nowMillis,
                    updatedAt = nowMillis
                )
                TransitionOutcome(
                    updatedRecord = updated,
                    changed = !isSamePrayer || existing == null,
                    createdQadaDebt = false,
                    settledQadaDebt = currentStatus == PrayerStatus.QADA_AUTO,
                    previousStatus = currentStatus
                )
            }

            is PrayerAction.MarkQadaCompleted -> {
                val orig = action.originalDateKey.ifBlank { base.originalDateKey.ifBlank { dateKey } }
                val updated = base.copy(
                    status = PrayerStatus.QADA.name,
                    fardRakat = if (waqt.isFard) waqt.defaultFard else 0,
                    witrRakat = if (waqt == Waqt.WITR) waqt.defaultWitr else base.witrRakat,
                    inJamaat = action.mode == PrayerMode.JAMAAT,
                    prayerMode = action.mode.name,
                    prayerTiming = PrayerTiming.LATE.name,
                    originalDateKey = orig,
                    qadaCompletedAtMillis = nowMillis,
                    completionTimeMillis = nowMillis,
                    note = action.note.ifBlank { base.note },
                    updatedAt = nowMillis
                )
                TransitionOutcome(
                    updatedRecord = updated,
                    changed = currentStatus != PrayerStatus.QADA || base.prayerMode != action.mode.name,
                    createdQadaDebt = false,
                    settledQadaDebt = currentStatus == PrayerStatus.QADA_AUTO || currentStatus == PrayerStatus.NOT_PRAYED,
                    previousStatus = currentStatus
                )
            }

            is PrayerAction.MarkNotPrayed -> {
                val updated = base.copy(
                    status = PrayerStatus.NOT_PRAYED.name,
                    fardRakat = 0,
                    sunnahBefore = 0,
                    sunnahAfter = 0,
                    naflRakat = 0,
                    witrRakat = 0,
                    inJamaat = false,
                    completionTimeMillis = null,
                    qadaCompletedAtMillis = null,
                    note = action.reason.ifBlank { base.note },
                    updatedAt = nowMillis
                )
                TransitionOutcome(
                    updatedRecord = updated,
                    changed = currentStatus != PrayerStatus.NOT_PRAYED || existing == null,
                    createdQadaDebt = false,
                    settledQadaDebt = false,
                    previousStatus = currentStatus
                )
            }

            is PrayerAction.MarkExcused -> {
                val updated = base.copy(
                    status = PrayerStatus.NOT_APPLICABLE.name,
                    fardRakat = 0,
                    sunnahBefore = 0,
                    sunnahAfter = 0,
                    naflRakat = 0,
                    witrRakat = 0,
                    inJamaat = false,
                    completionTimeMillis = null,
                    howPrayedNote = action.excuseType.name,
                    updatedAt = nowMillis
                )
                TransitionOutcome(
                    updatedRecord = updated,
                    changed = currentStatus != PrayerStatus.NOT_APPLICABLE || base.howPrayedNote != action.excuseType.name,
                    createdQadaDebt = false,
                    settledQadaDebt = currentStatus == PrayerStatus.QADA_AUTO,
                    previousStatus = currentStatus
                )
            }
        }
    }

    fun serializeSnapshot(record: DailyPrayerRecordEntity?): String {
        if (record == null) return ""
        val map = linkedMapOf<String, Any?>(
            "id" to record.id,
            "dateKey" to record.dateKey,
            "waqt" to record.waqt,
            "status" to record.status,
            "fardRakat" to record.fardRakat,
            "sunnahBefore" to record.sunnahBefore,
            "sunnahAfter" to record.sunnahAfter,
            "naflRakat" to record.naflRakat,
            "witrRakat" to record.witrRakat,
            "inJamaat" to record.inJamaat,
            "completionTimeMillis" to (record.completionTimeMillis ?: -1L),
            "note" to record.note,
            "prayerMode" to record.prayerMode,
            "prayerTiming" to record.prayerTiming,
            "sunnahChecklistJson" to record.sunnahChecklistJson,
            "howPrayedNote" to record.howPrayedNote,
            "originalDateKey" to record.originalDateKey,
            "qadaCompletedAtMillis" to (record.qadaCompletedAtMillis ?: -1L)
        )
        return PureJson.encodeValue(map)
    }

    fun restoreSnapshot(json: String): DailyPrayerRecordEntity? {
        if (json.isBlank()) return null
        val obj = PureJson.parseObject(json) ?: return null
        val dateKey = obj.str("dateKey")
        val waqt = obj.str("waqt")
        val status = obj.str("status")
        if (dateKey.isBlank() || waqt.isBlank() || status.isBlank()) return null
        val comp = obj.longVal("completionTimeMillis", -1L).takeIf { it >= 0L }
        val qadaComp = obj.longVal("qadaCompletedAtMillis", -1L).takeIf { it >= 0L }
        return DailyPrayerRecordEntity(
            id = obj.longVal("id", 0L),
            dateKey = dateKey,
            waqt = waqt,
            status = status,
            fardRakat = obj.intVal("fardRakat", 0),
            sunnahBefore = obj.intVal("sunnahBefore", 0),
            sunnahAfter = obj.intVal("sunnahAfter", 0),
            naflRakat = obj.intVal("naflRakat", 0),
            witrRakat = obj.intVal("witrRakat", 0),
            inJamaat = obj.boolVal("inJamaat", false),
            completionTimeMillis = comp,
            note = obj.str("note", ""),
            prayerMode = obj.str("prayerMode", PrayerMode.ALONE.name),
            prayerTiming = obj.str("prayerTiming", PrayerTiming.ON_TIME.name),
            sunnahChecklistJson = obj.str("sunnahChecklistJson", ""),
            howPrayedNote = obj.str("howPrayedNote", ""),
            originalDateKey = obj.str("originalDateKey", ""),
            qadaCompletedAtMillis = qadaComp,
            updatedAt = System.currentTimeMillis()
        )
    }
}

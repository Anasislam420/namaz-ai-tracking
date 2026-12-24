package com.example.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AmalRecordEntity
import com.example.data.model.AmalTargetEntity
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.ExcusedPeriodEntity
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.QadaRecordEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.Waqt
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ImportedBackupPayload(
    val prayers: List<DailyPrayerRecordEntity>,
    val qadas: List<QadaRecordEntity>,
    val diaries: List<DiaryEntryEntity>
)

object ReportExporter {

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportJson(
        context: Context,
        profile: UserProfileEntity,
        prayers: List<DailyPrayerRecordEntity>,
        amals: List<AmalRecordEntity>,
        qadas: List<QadaRecordEntity>,
        diaries: List<DiaryEntryEntity>,
        excusedPeriods: List<ExcusedPeriodEntity>
    ): Result<Uri> = runCatching {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(exportDir(context), "SalahTrack_Backup_$stamp.json")
        val root = JSONObject().apply {
            put("app", "SalahTrack AI")
            put("schemaVersion", 2)
            put("exportedAt", System.currentTimeMillis())
            put("profile", JSONObject().apply {
                put("displayName", profile.displayName)
                put("city", profile.city)
                put("language", profile.language)
            })
            put("prayers", JSONArray().apply {
                prayers.forEach { p ->
                    put(JSONObject().apply {
                        put("dateKey", p.dateKey)
                        put("waqt", p.waqt)
                        put("status", p.status)
                        put("fardRakat", p.fardRakat)
                        put("sunnahBefore", p.sunnahBefore)
                        put("sunnahAfter", p.sunnahAfter)
                        put("naflRakat", p.naflRakat)
                        put("witrRakat", p.witrRakat)
                        put("inJamaat", p.inJamaat)
                        put("prayerMode", p.prayerMode)
                        put("prayerTiming", p.prayerTiming)
                        put("note", p.note)
                        put("howPrayedNote", p.howPrayedNote)
                        put("originalDateKey", p.originalDateKey)
                    })
                }
            })
            put("qadas", JSONArray().apply {
                qadas.forEach { q ->
                    put(JSONObject().apply {
                        put("waqt", q.waqt)
                        put("remainingCount", q.remainingCount)
                        put("completedCount", q.completedCount)
                        put("dailyPlanTarget", q.dailyPlanTarget)
                        put("note", q.note)
                    })
                }
            })
            put("diaries", JSONArray().apply {
                diaries.forEach { d ->
                    put(JSONObject().apply {
                        put("dateKey", d.dateKey)
                        put("goodDeed", d.goodDeed)
                        put("improvementGoal", d.improvementGoal)
                        put("lessonLearned", d.lessonLearned)
                        put("ramadanFasted", d.ramadanFasted)
                        put("taraweehRakat", d.taraweehRakat)
                        put("quranJuz", d.quranJuz)
                    })
                }
            })
            put("amalsCount", amals.size)
            put("excusedCount", excusedPeriods.size)
        }
        file.writeText(root.toString(2), Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun parseImportedBackup(rawText: String): Result<ImportedBackupPayload> = runCatching {
        val trimmed = rawText.trim()
        require(trimmed.isNotEmpty()) { "Empty file" }
        if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            val prayersArr = root.optJSONArray("prayers") ?: JSONArray()
            val prayers = buildList {
                for (i in 0 until prayersArr.length()) {
                    val obj = prayersArr.getJSONObject(i)
                    val dateKey = obj.optString("dateKey")
                    val waqt = Waqt.fromNameOrNull(obj.optString("waqt")) ?: continue
                    if (dateKey.length != 10) continue
                    val inJamaat = obj.optBoolean("inJamaat", false)
                    add(
                        DailyPrayerRecordEntity(
                            dateKey = dateKey,
                            waqt = waqt.name,
                            status = PrayerStatus.fromNameOrDefault(obj.optString("status")).name,
                            fardRakat = obj.optInt("fardRakat", 0).coerceIn(0, 20),
                            sunnahBefore = obj.optInt("sunnahBefore", 0).coerceIn(0, 20),
                            sunnahAfter = obj.optInt("sunnahAfter", 0).coerceIn(0, 20),
                            naflRakat = obj.optInt("naflRakat", 0).coerceIn(0, 100),
                            witrRakat = obj.optInt("witrRakat", 0).coerceIn(0, 20),
                            inJamaat = inJamaat,
                            prayerMode = PrayerMode.fromNameOrDefault(obj.optString("prayerMode", if (inJamaat) "JAMAAT" else "ALONE")).name,
                            prayerTiming = PrayerTiming.fromNameOrDefault(obj.optString("prayerTiming", "ON_TIME")).name,
                            note = obj.optString("note", "").take(1000),
                            howPrayedNote = obj.optString("howPrayedNote", "").take(500),
                            originalDateKey = obj.optString("originalDateKey", "").take(10)
                        )
                    )
                }
            }
            val qadasArr = root.optJSONArray("qadas") ?: JSONArray()
            val qadas = buildList {
                for (i in 0 until qadasArr.length()) {
                    val obj = qadasArr.getJSONObject(i)
                    val waqt = Waqt.fromNameOrNull(obj.optString("waqt")) ?: continue
                    add(
                        QadaRecordEntity(
                            waqt = waqt.name,
                            remainingCount = obj.optInt("remainingCount", 0).coerceAtLeast(0),
                            completedCount = obj.optInt("completedCount", 0).coerceAtLeast(0),
                            dailyPlanTarget = obj.optInt("dailyPlanTarget", 1).coerceIn(0, 100),
                            note = obj.optString("note", "").take(500)
                        )
                    )
                }
            }
            val diariesArr = root.optJSONArray("diaries") ?: JSONArray()
            val diaries = buildList {
                for (i in 0 until diariesArr.length()) {
                    val obj = diariesArr.getJSONObject(i)
                    val dateKey = obj.optString("dateKey")
                    if (dateKey.length != 10) continue
                    add(
                        DiaryEntryEntity(
                            dateKey = dateKey,
                            goodDeed = obj.optString("goodDeed", "").take(1000),
                            improvementGoal = obj.optString("improvementGoal", "").take(1000),
                            lessonLearned = obj.optString("lessonLearned", "").take(1000),
                            ramadanFasted = obj.optBoolean("ramadanFasted", false),
                            taraweehRakat = obj.optInt("taraweehRakat", 0).coerceIn(0, 40),
                            quranJuz = obj.optInt("quranJuz", 0).coerceIn(0, 30)
                        )
                    )
                }
            }
            ImportedBackupPayload(prayers, qadas, diaries)
        } else {
            // CSV import (matches exportCsv format)
            val prayers = mutableListOf<DailyPrayerRecordEntity>()
            trimmed.lineSequence().drop(1).forEach { line ->
                val cols = parseCsvLine(line)
                if (cols.firstOrNull() == "PRAYER" && cols.size >= 10) {
                    val dateKey = cols[1].trim()
                    val waqt = Waqt.fromNameOrNull(cols[2].trim()) ?: return@forEach
                    val status = PrayerStatus.fromNameOrDefault(cols[3].trim())
                    val fard = cols[4].toIntOrNull() ?: 0
                    val sBefore = cols[5].toIntOrNull() ?: 0
                    val sAfter = cols[6].toIntOrNull() ?: 0
                    val witr = cols[7].toIntOrNull() ?: 0
                    val nafl = cols[8].toIntOrNull() ?: 0
                    val jamaat = cols[9].equals("true", ignoreCase = true)
                    val note = cols.getOrNull(10) ?: ""
                    if (dateKey.length == 10) {
                        prayers += DailyPrayerRecordEntity(
                            dateKey = dateKey,
                            waqt = waqt.name,
                            status = status.name,
                            fardRakat = fard.coerceIn(0, 20),
                            sunnahBefore = sBefore.coerceIn(0, 20),
                            sunnahAfter = sAfter.coerceIn(0, 20),
                            witrRakat = witr.coerceIn(0, 20),
                            naflRakat = nafl.coerceIn(0, 100),
                            inJamaat = jamaat,
                            prayerMode = if (jamaat) PrayerMode.JAMAAT.name else PrayerMode.ALONE.name,
                            note = note.take(1000)
                        )
                    }
                }
            }
            ImportedBackupPayload(prayers, emptyList(), emptyList())
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    cur.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result += cur.toString()
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        result += cur.toString()
        return result
    }

    fun exportCsv(
        context: Context,
        prayers: List<DailyPrayerRecordEntity>,
        amals: List<AmalRecordEntity>,
        targets: List<AmalTargetEntity>,
        qadas: List<QadaRecordEntity>
    ): Result<Uri> = runCatching {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(exportDir(context), "SalahTrack_Report_$stamp.csv")
        val targetMap = targets.associateBy { it.id }

        val sb = StringBuilder()
        sb.appendLine("SECTION,DATE,ITEM,STATUS_OR_COUNT,FARD_RAKAT,SUNNAH_BEFORE,SUNNAH_AFTER,WITR,NAFL,JAMAAT,NOTE")
        prayers.sortedByDescending { it.dateKey }.forEach { p ->
            val noteEscaped = p.note.replace("\"", "\"\"")
            sb.appendLine(
                "PRAYER,${p.dateKey},${p.waqt},${p.status},${p.fardRakat},${p.sunnahBefore},${p.sunnahAfter},${p.witrRakat},${p.naflRakat},${p.inJamaat},\"$noteEscaped\""
            )
        }
        amals.sortedByDescending { it.dateKey }.forEach { a ->
            val title = targetMap[a.targetId]?.titleEn ?: a.targetId
            sb.appendLine("AMAL,${a.dateKey},\"$title\",${a.completedCount}/${a.targetCount},0,0,0,0,0,false,\"${a.note.replace("\"", "\"\"")}\"")
        }
        qadas.forEach { q ->
            sb.appendLine("QADA,,${q.waqt},Remaining:${q.remainingCount}|Completed:${q.completedCount},0,0,0,0,0,false,\"\"")
        }

        file.writeText(sb.toString(), Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun exportPdf(
        context: Context,
        profile: UserProfileEntity,
        prayers: List<DailyPrayerRecordEntity>,
        qadas: List<QadaRecordEntity>
    ): Result<Uri> = runCatching {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(exportDir(context), "SalahTrack_Summary_$stamp.pdf")

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(6, 78, 59)
            textSize = 20f
            isFakeBoldText = true
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(10, 22, 40)
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(40, 48, 60)
            textSize = 11f
        }
        val accentPaint = Paint().apply {
            color = Color.rgb(201, 162, 39)
            strokeWidth = 2f
        }

        var y = 52f
        canvas.drawText("SalahTrack AI - Personal Worship Report", 40f, y, titlePaint)
        y += 14f
        canvas.drawLine(40f, y, 555f, y, accentPaint)
        y += 22f
        canvas.drawText("User: ${profile.displayName}  |  Location: ${profile.city}, ${profile.country}", 40f, y, bodyPaint)
        y += 18f
        canvas.drawText("Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}", 40f, y, bodyPaint)
        y += 28f

        canvas.drawText("Qada Summary", 40f, y, headerPaint)
        y += 18f
        qadas.forEach { q ->
            canvas.drawText("${q.waqt}: Remaining ${q.remainingCount}  |  Completed ${q.completedCount}", 48f, y, bodyPaint)
            y += 16f
        }

        y += 16f
        canvas.drawText("Recent Prayer Records (${prayers.size} total)", 40f, y, headerPaint)
        y += 18f

        for (rec in prayers.sortedByDescending { it.dateKey }.take(120)) {
            if (y > pageHeight - 50) {
                doc.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = doc.startPage(pageInfo)
                canvas = page.canvas
                y = 48f
            }
            val line = "${rec.dateKey}  |  ${rec.waqt}  |  ${rec.status}  |  Fard:${rec.fardRakat} Sunnah:${rec.sunnahBefore + rec.sunnahAfter} Jamaat:${if (rec.inJamaat) "Yes" else "No"}"
            canvas.drawText(line, 40f, y, bodyPaint)
            y += 16f
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}

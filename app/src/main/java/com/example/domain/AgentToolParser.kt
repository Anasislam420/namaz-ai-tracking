package com.example.domain

import com.example.data.model.PrayerMode
import com.example.data.model.Waqt

sealed interface AgentToolCall {
    data class MarkPrayer(
        val waqt: Waqt,
        val dateOffsetDays: Int = 0,
        val mode: PrayerMode = PrayerMode.ALONE,
        val note: String = ""
    ) : AgentToolCall

    data class CompleteQaza(
        val waqt: Waqt,
        val count: Int = 1,
        val mode: PrayerMode = PrayerMode.ALONE
    ) : AgentToolCall

    data class AddQaza(
        val waqt: Waqt,
        val count: Int = 1,
        val note: String = ""
    ) : AgentToolCall

    data class ToggleAmal(
        val titleQuery: String,
        val count: Int = 1
    ) : AgentToolCall

    data class AddCustomAmal(
        val title: String,
        val dailyTarget: Int = 1,
        val unit: String = "times"
    ) : AgentToolCall

    data class GetSummary(
        val scope: String = "TODAY" // TODAY, YESTERDAY, WEEKLY, MONTHLY
    ) : AgentToolCall

    data class AddNote(
        val waqt: Waqt? = null,
        val note: String,
        val dateOffsetDays: Int = 0
    ) : AgentToolCall
}

data class ProposedAgentPlan(
    val tools: List<AgentToolCall>,
    val legacyActionType: String = if (tools.isEmpty()) "NONE" else "BATCH_TOOLS"
) {
    fun hasMutatingTools(): Boolean = tools.any { it !is AgentToolCall.GetSummary }

    fun toJsonString(): String = AgentToolParser.encodePlan(this)

    companion object {
        fun fromJsonString(raw: String?): ProposedAgentPlan? = AgentToolParser.decodePlan(raw)
    }
}

object AgentToolParser {

    fun decodePlan(raw: String?): ProposedAgentPlan? {
        if (raw.isNullOrBlank()) return null
        val obj = PureJson.parseObject(raw) ?: return null

        // Backward compatibility with legacy single-action JSON if present in DB
        if (!obj.containsKey("tools") && obj.containsKey("actionType")) {
            val legacyType = obj.str("actionType", "NONE")
            if (legacyType == "NONE") return null
            val waqt = Waqt.fromNameOrNull(obj.str("waqt"))
            val tools = when (legacyType) {
                "LOG_PRAYER" -> if (waqt != null) {
                    listOf(
                        AgentToolCall.MarkPrayer(
                            waqt = waqt,
                            dateOffsetDays = obj.intVal("dateOffsetDays", 0).coerceIn(-7, 0),
                            mode = if (obj.boolVal("inJamaat", false)) PrayerMode.JAMAAT else PrayerMode.ALONE
                        )
                    )
                } else emptyList()
                "SHOW_YESTERDAY" -> listOf(AgentToolCall.GetSummary("YESTERDAY"))
                "SHOW_MONTHLY_REPORT" -> listOf(AgentToolCall.GetSummary("MONTHLY"))
                else -> emptyList()
            }
            return if (tools.isEmpty()) null else ProposedAgentPlan(tools)
        }

        val arr = obj["tools"] as? List<*> ?: return null
        val tools = mutableListOf<AgentToolCall>()
        for (rawItem in arr) {
            @Suppress("UNCHECKED_CAST")
            val item = rawItem as? Map<String, Any?> ?: continue
            val name = item.str("tool", "").lowercase()
            when (name) {
                "mark_prayer" -> {
                    val waqt = Waqt.fromNameOrNull(item.str("waqt")) ?: continue
                    val mode = if (item.boolVal("inJamaat", false) ||
                        item.str("mode").equals("JAMAAT", ignoreCase = true)
                    ) PrayerMode.JAMAAT else PrayerMode.ALONE
                    tools += AgentToolCall.MarkPrayer(
                        waqt = waqt,
                        dateOffsetDays = item.intVal("dateOffsetDays", 0).coerceIn(-30, 0),
                        mode = mode,
                        note = item.str("note", "")
                    )
                }
                "complete_qaza" -> {
                    val waqt = Waqt.fromNameOrNull(item.str("waqt")) ?: continue
                    val count = item.intVal("count", 1).coerceIn(1, 500)
                    val mode = PrayerMode.fromNameOrDefault(item.str("mode"))
                    tools += AgentToolCall.CompleteQaza(waqt = waqt, count = count, mode = mode)
                }
                "add_qaza" -> {
                    val waqt = Waqt.fromNameOrNull(item.str("waqt")) ?: continue
                    val count = item.intVal("count", 1).coerceIn(1, 10000)
                    tools += AgentToolCall.AddQaza(
                        waqt = waqt,
                        count = count,
                        note = item.str("note", "")
                    )
                }
                "toggle_amal" -> {
                    val q = item.str("title", "").ifBlank { item.str("targetId", "") }
                    if (q.isNotBlank()) {
                        tools += AgentToolCall.ToggleAmal(
                            titleQuery = q.trim(),
                            count = item.intVal("count", 1).coerceIn(1, 10000)
                        )
                    }
                }
                "add_custom_amal" -> {
                    val title = item.str("title", "").trim()
                    if (title.isNotBlank()) {
                        tools += AgentToolCall.AddCustomAmal(
                            title = title,
                            dailyTarget = item.intVal("count", 1).coerceIn(1, 10000),
                            unit = item.str("unit", "times").ifBlank { "times" }
                        )
                    }
                }
                "get_summary" -> {
                    val scope = item.str("scope", "TODAY").uppercase()
                    tools += AgentToolCall.GetSummary(scope)
                }
                "add_note" -> {
                    val note = item.str("note", "").trim()
                    if (note.isNotBlank()) {
                        tools += AgentToolCall.AddNote(
                            waqt = Waqt.fromNameOrNull(item.str("waqt")),
                            note = note,
                            dateOffsetDays = item.intVal("dateOffsetDays", 0).coerceIn(-30, 0)
                        )
                    }
                }
            }
        }
        return if (tools.isEmpty()) null else ProposedAgentPlan(tools)
    }

    fun encodePlan(plan: ProposedAgentPlan): String {
        val list = plan.tools.map { t ->
            when (t) {
                is AgentToolCall.MarkPrayer -> linkedMapOf<String, Any?>(
                    "tool" to "mark_prayer",
                    "waqt" to t.waqt.name,
                    "dateOffsetDays" to t.dateOffsetDays,
                    "mode" to t.mode.name,
                    "inJamaat" to (t.mode == PrayerMode.JAMAAT)
                ).apply { if (t.note.isNotBlank()) put("note", t.note) }
                is AgentToolCall.CompleteQaza -> linkedMapOf<String, Any?>(
                    "tool" to "complete_qaza",
                    "waqt" to t.waqt.name,
                    "count" to t.count,
                    "mode" to t.mode.name
                )
                is AgentToolCall.AddQaza -> linkedMapOf<String, Any?>(
                    "tool" to "add_qaza",
                    "waqt" to t.waqt.name,
                    "count" to t.count
                ).apply { if (t.note.isNotBlank()) put("note", t.note) }
                is AgentToolCall.ToggleAmal -> linkedMapOf<String, Any?>(
                    "tool" to "toggle_amal",
                    "title" to t.titleQuery,
                    "count" to t.count
                )
                is AgentToolCall.AddCustomAmal -> linkedMapOf<String, Any?>(
                    "tool" to "add_custom_amal",
                    "title" to t.title,
                    "count" to t.dailyTarget,
                    "unit" to t.unit
                )
                is AgentToolCall.GetSummary -> linkedMapOf<String, Any?>(
                    "tool" to "get_summary",
                    "scope" to t.scope
                )
                is AgentToolCall.AddNote -> linkedMapOf<String, Any?>(
                    "tool" to "add_note",
                    "note" to t.note,
                    "dateOffsetDays" to t.dateOffsetDays
                ).apply { if (t.waqt != null) put("waqt", t.waqt.name) }
            }
        }
        return PureJson.encodeValue(linkedMapOf("tools" to list))
    }
}

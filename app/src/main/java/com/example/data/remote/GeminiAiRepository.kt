package com.example.data.remote

import android.util.Log
import com.example.data.model.AiModelTier
import com.example.data.model.AppLanguage
import com.example.domain.AgentToolParser
import com.example.domain.ProposedAgentPlan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiAiRepository {

    private val systemPromptText = """
        You are Salah AI Assistant, a respectful, balanced, and accurate Islamic lifestyle companion inside the SalahTrack AI Android app.
        Guidelines you MUST follow strictly:
        1. Language: Respond naturally in the same language as the user (Bengali or English).
        2. Islamic Knowledge Accuracy:
           - Prioritize the Holy Quran and authentic Hadith (Sahih al-Bukhari, Sahih Muslim, Abu Dawud, Tirmidhi, etc.).
           - Cite Surah name & Ayah number or Hadith book & number ONLY when you are certain. NEVER fabricate or guess a reference.
           - If you are unsure about a reference or ruling, state that clearly.
           - On scholarly differences (ikhtilaf, e.g., Hanafi vs Shafi'i), mention the main respected viewpoints neutrally.
           - NEVER claim to be a Mufti or Islamic scholar. For complex jurisprudence or fatwas, advise consulting a qualified local scholar.
           - Never determine or calculate Qada obligations from user age on your own; encourage voluntary consistency.
        3. Prayer & Amal Data Analysis:
           - Only reference statistics explicitly provided in the user's real context block. Never invent missing days as prayed.
           - Keep encouragement uplifting, empathetic, and completely free of guilt-tripping.
        4. Agent Action Confirmation Policy:
           - When Action Mode prepares tool actions (marking prayer, logging Qada, toggling Amal, adding notes), tell the user a confirmation card is ready below your reply for their review—NEVER claim changes were already written without their tap.
    """.trimIndent()

    private fun createChatModel(tier: AiModelTier): GenerativeModel {
        val level = if (tier == AiModelTier.BALANCED) ThinkingLevel.LOW else ThinkingLevel.MINIMAL
        return Firebase.ai.generativeModel(
            modelName = tier.modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private val balancedChatModel by lazy { createChatModel(AiModelTier.BALANCED) }
    private val fastChatModel by lazy { createChatModel(AiModelTier.FAST) }

    private val batchToolSchema = Schema.obj(
        properties = mapOf(
            "tools" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "tool" to Schema.enumeration(
                            values = listOf(
                                "mark_prayer",
                                "complete_qaza",
                                "add_qaza",
                                "toggle_amal",
                                "add_custom_amal",
                                "get_summary",
                                "add_note"
                            ),
                            description = "Tool name to execute."
                        ),
                        "waqt" to Schema.string(
                            description = "FAJR, DHUHR, ASR, MAGHRIB, ISHA, or WITR when applicable",
                            nullable = true
                        ),
                        "dateOffsetDays" to Schema.integer(
                            description = "0 for today, -1 for yesterday, etc.",
                            nullable = true
                        ),
                        "mode" to Schema.string(
                            description = "ALONE or JAMAAT",
                            nullable = true
                        ),
                        "inJamaat" to Schema.boolean(
                            description = "True if prayed in congregation / Jamaat",
                            nullable = true
                        ),
                        "count" to Schema.integer(
                            description = "Numeric count for Qada or Amal target/progress",
                            nullable = true
                        ),
                        "title" to Schema.string(
                            description = "Amal title or keyword (e.g. Quran, Istighfar, Durood, Sadaqah)",
                            nullable = true
                        ),
                        "unit" to Schema.string(
                            description = "Unit for new custom Amal (e.g. pages, times, mins)",
                            nullable = true
                        ),
                        "scope" to Schema.string(
                            description = "TODAY, YESTERDAY, WEEKLY, or MONTHLY for get_summary",
                            nullable = true
                        ),
                        "note" to Schema.string(
                            description = "Optional personal note",
                            nullable = true
                        )
                    ),
                    optionalProperties = listOf(
                        "waqt",
                        "dateOffsetDays",
                        "mode",
                        "inJamaat",
                        "count",
                        "title",
                        "unit",
                        "scope",
                        "note"
                    )
                ),
                description = "List of parsed tools (empty if user is only asking a question)."
            )
        )
    )

    private fun createIntentModel(tier: AiModelTier): GenerativeModel {
        val level = if (tier == AiModelTier.BALANCED) ThinkingLevel.LOW else ThinkingLevel.MINIMAL
        return Firebase.ai.generativeModel(
            modelName = tier.modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = batchToolSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private val balancedIntentModel by lazy { createIntentModel(AiModelTier.BALANCED) }
    private val fastIntentModel by lazy { createIntentModel(AiModelTier.FAST) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        preferredTier: AiModelTier,
        balancedModel: GenerativeModel,
        fastModel: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        val primary = if (preferredTier == AiModelTier.FAST) fastModel else balancedModel
        val secondary = if (preferredTier == AiModelTier.FAST) balancedModel else fastModel
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Firebase AI unavailable or uninitialized: ${e.message}", e)
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; failing over to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(secondary) }
    }

    suspend fun detectAgentTools(
        userMessage: String,
        preferredTier: AiModelTier = AiModelTier.BALANCED
    ): ProposedAgentPlan? {
        return try {
            val prompt = """
                Parse one or MULTIPLE action tools from the user's message (Bengali or English).
                Supported tools:
                - mark_prayer(waqt: FAJR|DHUHR|ASR|MAGHRIB|ISHA|WITR, dateOffsetDays: 0|-1, mode: ALONE|JAMAAT, inJamaat: bool)
                - complete_qaza(waqt, count, mode)
                - add_qaza(waqt, count, note)
                - toggle_amal(title, count)
                - add_custom_amal(title, count, unit)
                - get_summary(scope: TODAY|YESTERDAY|WEEKLY|MONTHLY)
                - add_note(waqt?, note, dateOffsetDays)

                Example: "আজ ফজর ও যোহর জামাতে পড়েছি, ১টা আসর কাজা পড়েছি আর এস্তেগফার ১০০ বার করেছি"
                -> tools: mark_prayer(FAJR, JAMAAT), mark_prayer(DHUHR, JAMAAT), complete_qaza(ASR, 1), toggle_amal("Istighfar", 100).
                If this is purely a general Islamic question with no tracking/summary request, return {"tools": []}.
                User message: "$userMessage"
            """.trimIndent()

            val jsonStr = runWithFallback(preferredTier, balancedIntentModel, fastIntentModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            AgentToolParser.decodePlan(jsonStr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Batch tool detection skipped: ${e.message}")
            null
        }
    }

    suspend fun streamChatResponse(
        history: List<Content>,
        userPromptWithContext: String,
        preferredTier: AiModelTier = AiModelTier.BALANCED,
        onPartialText: (String) -> Unit
    ): String {
        val fullText = runWithFallback(preferredTier, balancedChatModel, fastChatModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userPromptWithContext).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }
        return fullText
    }

    suspend fun generateDailyMotivation(
        language: AppLanguage,
        contextSummary: String,
        preferredTier: AiModelTier = AiModelTier.BALANCED
    ): String {
        val prompt = if (language == AppLanguage.BN) {
            "বাংলায় ২-৩ বাক্যে একটি কোমল, উৎসাহমূলক ও ভারসাম্যপূর্ণ ইসলামিক বার্তা লিখুন (কোনো দোষারোপ ছাড়াই)। ব্যবহারকারীর তথ্য: $contextSummary"
        } else {
            "Write a warm, non-judgmental 2-3 sentence Islamic reflection on prayer consistency and spiritual calm. Context: $contextSummary"
        }
        val text = runWithFallback(preferredTier, balancedChatModel, fastChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (text.isBlank()) throw IllegalStateException("Empty motivation response.")
        return text
    }

    suspend fun generateWeeklyGentleInsight(
        language: AppLanguage,
        weeklyContext: String,
        preferredTier: AiModelTier = AiModelTier.BALANCED
    ): String {
        val prompt = if (language == AppLanguage.BN) {
            "নিচের সাপ্তাহিক ইবাদতের তথ্যের ভিত্তিতে বাংলায় ৩-৪ বাক্যে কোমল, উৎসাহমূলক ও বাস্তবসম্মত একটি সাপ্তাহিক বিশ্লেষণ লিখুন। কোনো গিল্ট-ট্রিপ করবেন না এবং ব্যবহারকারীকে ছোট একটি পরবর্তী পদক্ষেপ দিন:\n$weeklyContext"
        } else {
            "Based on the weekly worship summary below, write a compassionate, non-judgmental 3-4 sentence weekly reflection highlighting wins and one gentle practical next step:\n$weeklyContext"
        }
        val text = runWithFallback(preferredTier, balancedChatModel, fastChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (text.isBlank()) throw IllegalStateException("Empty weekly insight.")
        return text
    }
}

package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AiAgentMode
import com.example.data.model.AiChatHistoryEntity
import com.example.data.model.AiModelTier
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerMode
import com.example.domain.AgentToolCall
import com.example.domain.ProposedAgentPlan
import com.example.i18n.AppStrings
import com.example.i18n.localized
import com.example.ui.AiUiState
import com.example.ui.SalahTrackUiState
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    state: SalahTrackUiState,
    aiState: AiUiState,
    weeklyInsight: String?,
    strings: AppStrings,
    onSendMessage: (String, AiAgentMode) -> Unit,
    onConfirmAgentPlan: (Long, ProposedAgentPlan) -> Unit,
    onToggleShareStats: (Boolean) -> Unit,
    onUpdateActionModeDefault: (Boolean) -> Unit,
    onSelectModelTier: (AiModelTier) -> Unit,
    onGenerateWeeklyInsight: () -> Unit,
    onUndoLastPrayer: () -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onShowFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors

    var inputText by remember { mutableStateOf("") }
    var lastSentPrompt by remember { mutableStateOf<String?>(null) }
    var showPrivacyDetails by remember { mutableStateOf(false) }
    var isLoadingInsight by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val agentMode = if (state.profile.aiActionModeDefault) AiAgentMode.AGENT else AiAgentMode.CHAT
    val modelTier = AiModelTier.entries.firstOrNull { it.name == state.profile.aiModelTier } ?: AiModelTier.BALANCED

    LaunchedEffect(weeklyInsight) {
        if (!weeklyInsight.isNullOrBlank()) {
            isLoadingInsight = false
        }
    }

    // Speech recognizer for Bangla & English voice commands
    val speechRecognizer = remember {
        runCatching {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else null
        }.getOrNull()
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty().trim()
                if (spoken.isNotBlank()) {
                    inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty().trim()
                if (partial.isNotBlank()) {
                    inputText = partial
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startVoiceListening() {
        if (speechRecognizer == null) {
            onShowFeedback(strings.aiVoiceMicHint)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBn) "bn-BD" else "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching {
            isListening = true
            speechRecognizer.startListening(intent)
        }.onFailure {
            isListening = false
            onShowFeedback(strings.aiVoiceMicHint)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceListening()
        } else {
            onShowFeedback(strings.aiVoicePermissionRequired)
        }
    }

    val suggestions = remember(isBn) {
        if (isBn) {
            listOf(
                "আজ ফজর জামাতে পড়েছি এবং যোহর একাকী পড়েছি",
                "এই সপ্তাহে আমার নামাজের অবস্থা কেমন?",
                "১টি আসর কাজা আদায় করেছি এবং কুরআন তিলাওয়াত আমল মার্ক করো",
                "কোন ওয়াক্তে আমি বেশি অনিয়মিত?",
                "ওযুর ফরজ কয়টি ও কী কী?"
            )
        } else {
            listOf(
                "I prayed Fajr in Jamaat and Dhuhr alone today",
                "How is my prayer consistency this week?",
                "Mark 1 Asr Qada done and increment Quran recitation",
                "Which Waqt do I miss most?",
                "How to pray Witr prayer?"
            )
        }
    }

    LaunchedEffect(state.chatHistory.size, aiState) {
        if (state.chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(state.chatHistory.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Header with Mode Switcher, Model Tier Switcher, & Collapsible Privacy Settings
            Surface(
                color = extended.surfaceLevel1,
                border = BorderStroke(1.dp, extended.cardBorder),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.md)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.md),
                            modifier = Modifier
                                .weight(1f)
                                .clip(SalahRadius.inner)
                                .clickable { showPrivacyDetails = !showPrivacyDetails }
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = strings.aiAssistantTitle,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = strings.aiAssistantTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (agentMode == AiAgentMode.AGENT) strings.aiModeAction else strings.aiModeChat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = " • ${if (modelTier == AiModelTier.BALANCED) strings.aiModelBalanced else strings.aiModelFast}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = if (showPrivacyDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (state.chatHistory.isNotEmpty()) {
                            IconButton(
                                onClick = onClearHistory,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("ai_clear_history")
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = strings.aiClearHistory)
                            }
                        }
                    }

                    // Dual Mode + Model Tier Selector
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = agentMode == AiAgentMode.AGENT,
                            onClick = { onUpdateActionModeDefault(true) },
                            shape = SalahRadius.pill,
                            leadingIcon = { Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.aiModeAction, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("ai_mode_action_chip")
                        )
                        FilterChip(
                            selected = agentMode == AiAgentMode.CHAT,
                            onClick = { onUpdateActionModeDefault(false) },
                            shape = SalahRadius.pill,
                            label = { Text(strings.aiModeChat, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("ai_mode_chat_chip")
                        )
                        FilterChip(
                            selected = modelTier == AiModelTier.BALANCED,
                            onClick = { onSelectModelTier(AiModelTier.BALANCED) },
                            shape = SalahRadius.pill,
                            label = { Text(strings.aiModelBalanced, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("ai_tier_balanced_chip")
                        )
                        FilterChip(
                            selected = modelTier == AiModelTier.FAST,
                            onClick = { onSelectModelTier(AiModelTier.FAST) },
                            shape = SalahRadius.pill,
                            leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            label = { Text(strings.aiModelFast, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("ai_tier_fast_chip")
                        )
                    }

                    AnimatedVisibility(visible = showPrivacyDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                            Surface(
                                color = extended.goldSoftContainer,
                                shape = SalahRadius.inner
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(SalahSpacing.md),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = extended.goldHighlight)
                                    Text(strings.aiDisclaimer, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.aiShareStatsToggle,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = state.profile.shareAnalyticsWithAi,
                                    onCheckedChange = onToggleShareStats
                                )
                            }
                        }
                    }
                }
            }

            // Suggestion Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { chip ->
                    AssistChip(
                        onClick = {
                            lastSentPrompt = chip
                            onSendMessage(chip, agentMode)
                        },
                        shape = SalahRadius.pill,
                        label = { Text(chip, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Messages + Gentle Weekly AI Insight Card
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
            ) {
                item {
                    PremiumCard(
                        containerColor = extended.paperCard,
                        borderColor = extended.goldHighlight.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Insights, contentDescription = null, tint = extended.goldHighlight, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.aiWeeklyInsightTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = {
                                    isLoadingInsight = true
                                    onGenerateWeeklyInsight()
                                },
                                enabled = !isLoadingInsight,
                                modifier = Modifier.testTag("ai_weekly_insight_btn")
                            ) {
                                if (isLoadingInsight) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(strings.aiGenerateInsightBtn, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (!weeklyInsight.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = weeklyInsight,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (state.chatHistory.isEmpty() && aiState is AiUiState.Idle) {
                    item {
                        PremiumCard(containerColor = extended.surfaceLevel1, borderColor = extended.cardBorder) {
                            Text(
                                text = strings.aiWelcomeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.aiWelcomeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(state.chatHistory, key = { it.id }) { msg ->
                    ChatMessageBubble(
                        msg = msg,
                        isBn = isBn,
                        canUndoPrayer = state.canUndoPrayer,
                        strings = strings,
                        onConfirmPlan = onConfirmAgentPlan,
                        onUndoLastPrayer = onUndoLastPrayer,
                        onDelete = { onDeleteMessage(msg.id) }
                    )
                }

                when (aiState) {
                    is AiUiState.Loading -> {
                        item {
                            TypingDotsBubble(label = strings.aiThinking)
                        }
                    }
                    is AiUiState.Streaming -> {
                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                AiAvatarDot()
                                PremiumCard(
                                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
                                    contentPadding = PaddingValues(SalahSpacing.md),
                                    modifier = Modifier.widthIn(max = 520.dp)
                                ) {
                                    Text(text = aiState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    is AiUiState.Error -> {
                        item {
                            PremiumCard(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = aiState.message.ifBlank { strings.aiErrorDefault },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                val retryPrompt = lastSentPrompt
                                    ?: state.chatHistory.lastOrNull { it.role == "USER" }?.message
                                if (!retryPrompt.isNullOrBlank()) {
                                    Spacer(Modifier.height(SalahSpacing.sm))
                                    TextButton(onClick = { onSendMessage(retryPrompt, agentMode) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.retryAction)
                                    }
                                }
                            }
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }

            if (isListening) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = SalahRadius.pill,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(strings.aiVoiceListening, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Pill Input Bar with Voice Mic & Send
            Surface(
                color = extended.surfaceLevel1,
                border = BorderStroke(1.dp, extended.cardBorder),
                shape = SalahRadius.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = SalahSpacing.md, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text(strings.aiPlaceholder, maxLines = 1) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input"),
                        maxLines = 3
                    )

                    IconButton(
                        onClick = {
                            if (isListening) {
                                runCatching { speechRecognizer?.stopListening() }
                                isListening = false
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    startVoiceListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_voice_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = strings.aiVoiceMicHint,
                            tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    Surface(
                        color = if (inputText.isNotBlank() && aiState !is AiUiState.Loading) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            extended.surfaceLevel3
                        },
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank() && aiState !is AiUiState.Loading) {
                                    val text = inputText
                                    lastSentPrompt = text
                                    inputText = ""
                                    onSendMessage(text, agentMode)
                                }
                            },
                            enabled = inputText.isNotBlank() && aiState !is AiUiState.Loading,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_send_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = strings.aiSend,
                                tint = if (inputText.isNotBlank() && aiState !is AiUiState.Loading) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAvatarDot() {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun TypingDotsBubble(label: String) {
    val transition = rememberInfiniteTransition(label = "typing")
    val a1 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "dot1"
    )
    val a2 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 150), RepeatMode.Reverse), label = "dot2"
    )
    val a3 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 300), RepeatMode.Reverse), label = "dot3"
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AiAvatarDot()
        Surface(
            color = SalahTheme.colors.surfaceLevel1,
            shape = SalahRadius.pill,
            border = BorderStroke(1.dp, SalahTheme.colors.cardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(a1, a2, a3).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer { this.alpha = alpha }
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    msg: AiChatHistoryEntity,
    isBn: Boolean,
    canUndoPrayer: Boolean,
    strings: AppStrings,
    onConfirmPlan: (Long, ProposedAgentPlan) -> Unit,
    onUndoLastPrayer: () -> Unit,
    onDelete: () -> Unit
) {
    val isUser = msg.role == "USER"
    val extended = SalahTheme.colors
    val plan = remember(msg.proposedActionJson) { ProposedAgentPlan.fromJsonString(msg.proposedActionJson) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            AiAvatarDot()
            Spacer(Modifier.width(8.dp))
        }

        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else extended.surfaceLevel1,
            shape = RoundedCornerShape(
                topStart = if (isUser) 20.dp else 6.dp,
                topEnd = if (isUser) 6.dp else 20.dp,
                bottomEnd = 20.dp,
                bottomStart = 20.dp
            ),
            border = if (isUser) null else BorderStroke(1.dp, extended.cardBorder),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(SalahSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = msg.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = strings.delete,
                            tint = (if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (!isUser && plan != null && plan.hasMutatingTools()) {
                    val mutatingTools = remember(plan) { plan.tools.filter { it !is AgentToolCall.GetSummary } }
                    Surface(
                        color = extended.surfaceLevel2,
                        shape = SalahRadius.inner,
                        border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(SalahSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.PlaylistAddCheck, contentDescription = null, tint = extended.goldHighlight, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (mutatingTools.size > 1) strings.aiBatchConfirmTitle else strings.confirmActionTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            mutatingTools.forEach { tool ->
                                val summary = describeAgentTool(tool, strings, isBn)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("•", color = extended.goldHighlight, fontWeight = FontWeight.Bold)
                                    Text(summary, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            if (msg.actionApplied) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = extended.statusDone, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.aiSavedAction,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.statusDone,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (canUndoPrayer) {
                                        TextButton(
                                            onClick = onUndoLastPrayer,
                                            modifier = Modifier.testTag("ai_undo_last_action")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undoAction, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.undoAction, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SecondaryButton(
                                        text = strings.dismissAction,
                                        onClick = onDelete,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PrimaryButton(
                                        text = if (mutatingTools.size > 1) strings.aiConfirmAllBtn else strings.confirmActionYes,
                                        onClick = { onConfirmPlan(msg.id, plan) },
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("ai_confirm_prayer_action")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun describeAgentTool(tool: AgentToolCall, strings: AppStrings, isBn: Boolean): String {
    return when (tool) {
        is AgentToolCall.MarkPrayer -> {
            val modeText = if (tool.mode == PrayerMode.JAMAAT) strings.prayedInJamaat else strings.prayedIndividually
            val dayLabel = when (tool.dateOffsetDays) {
                0 -> strings.todayLabel
                -1 -> if (isBn) "গতকাল" else "Yesterday"
                else -> "${tool.dateOffsetDays}d"
            }
            "${strings.waqtName(tool.waqt)} • $modeText ($dayLabel)"
        }
        is AgentToolCall.CompleteQaza -> {
            val modeText = if (tool.mode == PrayerMode.JAMAAT) strings.prayedInJamaat else strings.prayedIndividually
            "${strings.qadaManager}: ${strings.waqtName(tool.waqt)} (${tool.count.localized(isBn)}) • $modeText"
        }
        is AgentToolCall.AddQaza -> {
            "${strings.qadaBulkAddTitle}: ${strings.waqtName(tool.waqt)} +${tool.count.localized(isBn)}"
        }
        is AgentToolCall.ToggleAmal -> {
            "${strings.dailyAmalNav}: ${tool.titleQuery} (+${tool.count.localized(isBn)})"
        }
        is AgentToolCall.AddCustomAmal -> {
            "${strings.addCustomAmalTitle}: ${tool.title} (${tool.dailyTarget.localized(isBn)} ${tool.unit})"
        }
        is AgentToolCall.AddNote -> {
            val target = tool.waqt?.let { strings.waqtName(it) } ?: strings.diarySectionLabel
            "$target: ${tool.note}"
        }
        is AgentToolCall.GetSummary -> tool.scope
    }
}

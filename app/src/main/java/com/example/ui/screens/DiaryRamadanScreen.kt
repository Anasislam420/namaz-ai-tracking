package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.domain.PrayerTimeEngine
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.EmptyState
import com.example.ui.components.HeroGradientCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.RakatStepperRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryRamadanScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    onSaveDiary: (
        dateKey: String,
        goodDeed: String,
        improvementGoal: String,
        lessonLearned: String,
        ramadanFasted: Boolean,
        taraweehRakat: Int,
        quranJuz: Int
    ) -> Unit,
    onBack: () -> Unit
) {
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors
    val todayEntry = remember(state.diaryEntries, state.todayDateKey) {
        state.diaryEntries.firstOrNull { it.dateKey == state.todayDateKey }
    }

    var goodDeed by remember(todayEntry) { mutableStateOf(todayEntry?.goodDeed ?: "") }
    var improvementGoal by remember(todayEntry) { mutableStateOf(todayEntry?.improvementGoal ?: "") }
    var lessonLearned by remember(todayEntry) { mutableStateOf(todayEntry?.lessonLearned ?: "") }
    var ramadanFasted by remember(todayEntry) { mutableStateOf(todayEntry?.ramadanFasted ?: false) }
    var taraweehRakat by remember(todayEntry) { mutableIntStateOf(todayEntry?.taraweehRakat ?: 0) }
    var quranJuz by remember(todayEntry) { mutableIntStateOf(todayEntry?.quranJuz ?: 0) }

    val sehriLabel = state.todaySchedule?.let {
        localizeDigits(PrayerTimeEngine.formatTime(it.fajrMillis, state.prayerSettings.timezoneId), isBn)
    } ?: "--:--"
    val iftarLabel = state.todaySchedule?.let {
        localizeDigits(PrayerTimeEngine.formatTime(it.maghribMillis, state.prayerSettings.timezoneId), isBn)
    } ?: "--:--"

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                windowInsets = WindowInsets(0.dp),
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = extended.surfaceLevel1.copy(alpha = 0.94f)
                ),
                title = { Text(strings.diaryAndRamadan, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("diary_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.cancel)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(SalahSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
            ) {
                // Ramadan Hero Card
                item {
                    HeroGradientCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = extended.goldHighlight)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.ramadanMode,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = localizeDigits(state.hijriDate.formatted(isBn), isBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.goldHighlight
                        )
                        Spacer(Modifier.height(SalahSpacing.lg))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(Modifier.height(SalahSpacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(strings.sehriEnd, style = MaterialTheme.typography.labelMedium, color = extended.goldHighlight)
                                Text(sehriLabel, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.iftar, style = MaterialTheme.typography.labelMedium, color = extended.goldHighlight)
                                Text(iftarLabel, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Fasting, Taraweeh & Quran Juz Tracker
                item {
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.fastedTodayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Switch(
                                checked = ramadanFasted,
                                onCheckedChange = { ramadanFasted = it },
                                modifier = Modifier.testTag("ramadan_fasting_switch")
                            )
                        }
                        Spacer(Modifier.height(SalahSpacing.sm))
                        RakatStepperRow(
                            label = strings.taraweehRakatLabel,
                            value = taraweehRakat,
                            onValueChange = { taraweehRakat = it },
                            maxValue = 20,
                            isBn = isBn
                        )
                        RakatStepperRow(
                            label = strings.quranJuzLabel,
                            value = quranJuz,
                            onValueChange = { quranJuz = it },
                            maxValue = 30,
                            isBn = isBn
                        )
                        Spacer(Modifier.height(SalahSpacing.sm))
                        LinearProgressIndicator(
                            progress = { (quranJuz / 30f).coerceIn(0f, 1f) },
                            trackColor = extended.surfaceLevel3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(SalahRadius.pill)
                        )
                    }
                }

                // Paper-Style Journal Diary Inputs
                item {
                    PremiumCard(
                        containerColor = extended.paperCard,
                        borderColor = extended.goldHighlight.copy(alpha = 0.35f)
                    ) {
                        SectionHeader(
                            title = strings.personalDiary,
                            subtitle = localizeDigits(state.todayDateKey, isBn)
                        )
                        Spacer(Modifier.height(SalahSpacing.md))
                        OutlinedTextField(
                            value = goodDeed,
                            onValueChange = { goodDeed = it },
                            label = { Text(strings.goodDeedLabel) },
                            shape = SalahRadius.inner,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(SalahSpacing.md))
                        OutlinedTextField(
                            value = improvementGoal,
                            onValueChange = { improvementGoal = it },
                            label = { Text(strings.tomorrowGoalLabel) },
                            shape = SalahRadius.inner,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(SalahSpacing.md))
                        OutlinedTextField(
                            value = lessonLearned,
                            onValueChange = { lessonLearned = it },
                            label = { Text(strings.lessonLearnedLabel) },
                            shape = SalahRadius.inner,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(SalahSpacing.lg))
                        PrimaryButton(
                            text = strings.save,
                            icon = Icons.Default.Save,
                            onClick = {
                                onSaveDiary(
                                    state.todayDateKey,
                                    goodDeed,
                                    improvementGoal,
                                    lessonLearned,
                                    ramadanFasted,
                                    taraweehRakat,
                                    quranJuz
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_diary_button")
                        )
                    }
                }

                item {
                    SectionHeader(title = strings.diarySectionLabel)
                }

                if (state.diaryEntries.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.NightsStay,
                            title = strings.diarySectionLabel,
                            subtitle = strings.emptyDiaryHistory
                        )
                    }
                } else {
                    items(state.diaryEntries, key = { it.dateKey }) { entry ->
                        PremiumCard(
                            containerColor = extended.surfaceLevel2,
                            shape = SalahRadius.inner,
                            contentPadding = PaddingValues(SalahSpacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = localizeDigits(entry.dateKey, isBn),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (entry.ramadanFasted || entry.taraweehRakat > 0 || entry.quranJuz > 0) {
                                    Surface(
                                        color = extended.goldSoftContainer,
                                        shape = SalahRadius.pill,
                                        border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.3f))
                                    ) {
                                        Text(
                                            text = buildString {
                                                if (entry.ramadanFasted) append(strings.fastedBadge)
                                                if (entry.taraweehRakat > 0) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("${strings.taraweehRakatLabel}: ${entry.taraweehRakat.localized(isBn)}")
                                                }
                                                if (entry.quranJuz > 0) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("${strings.quranJuzLabel}: ${entry.quranJuz.localized(isBn)}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (entry.goodDeed.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(entry.goodDeed, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (entry.lessonLearned.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    entry.lessonLearned,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

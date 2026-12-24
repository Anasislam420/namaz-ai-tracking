package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ExcuseType
import com.example.data.model.PrayerMode
import com.example.data.model.QadaDebtItemEntity
import com.example.data.model.QadaItemStatus
import com.example.data.model.QadaRecordEntity
import com.example.data.model.Waqt
import com.example.domain.AutoQadaReconciler
import com.example.domain.PubertyQadaEstimate
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.EmptyState
import com.example.ui.components.HeroGradientCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.RakatStepperRow
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QadaScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    onUpdateQadaPlan: (Waqt, Int, Int, String) -> Unit,
    onLogQada: (Waqt, Int) -> Unit,
    onCompleteDebtItem: (QadaDebtItemEntity, PrayerMode) -> Unit = { _, _ -> },
    onAddBulkQada: (Waqt, Int, String) -> Unit = { _, _, _ -> },
    onApplyPubertyEstimate: (PubertyQadaEstimate) -> Unit = {},
    onUpdateDailyGoal: (Int) -> Unit = {},
    onAddExcusedPeriod: (String, String, ExcuseType, String) -> Unit = { _, _, _, _ -> },
    onDeleteExcusedPeriod: (Long) -> Unit = {},
    onUndoLastPrayer: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors
    val haptics = LocalHapticFeedback.current
    val qadaByWaqt = state.qadaRecords.associateBy { it.waqt }
    val totalRemaining = state.qadaRecords.sumOf { it.remainingCount }
    val totalCompleted = state.qadaRecords.sumOf { it.completedCount }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val dailyGoal = state.profile.qadaDailyGoal.coerceAtLeast(1)
    val qadaFreeEstimate = remember(totalRemaining, dailyGoal, state.todayDateKey, state.prayerSettings.timezoneId) {
        AutoQadaReconciler.calculateQadaFreeEstimate(
            totalRemaining = totalRemaining,
            dailyTarget = dailyGoal,
            todayDateKey = state.todayDateKey,
            timezoneId = state.prayerSettings.timezoneId
        )
    }
    val pendingDebtItems = remember(state.qadaDebtItems) {
        state.qadaDebtItems
            .filter { it.status == QadaItemStatus.PENDING.name }
            .sortedByDescending { it.originalDateKey }
    }

    var editingQada by remember { mutableStateOf<QadaRecordEntity?>(null) }
    var showBulkAddDialog by remember { mutableStateOf(false) }
    var showPubertyDialog by remember { mutableStateOf(false) }
    var showExcusedDialog by remember { mutableStateOf(false) }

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
                title = { Text(strings.qadaManager, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qada_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.cancel)
                        }
                    }
                },
                actions = {
                    if (state.canUndoPrayer) {
                        TextButton(
                            onClick = onUndoLastPrayer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qada_undo_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                contentDescription = strings.undoAction,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.undoAction)
                        }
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
                verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
            ) {
                // Hero Summary + Qada-Free Completion Estimator
                item {
                    HeroGradientCard {
                        Text(
                            text = strings.qadaPlannerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.qadaSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(SalahSpacing.md))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(Modifier.height(SalahSpacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = totalRemaining.localized(isBn),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = extended.goldHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.remainingLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = totalCompleted.localized(isBn),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.completedLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(Modifier.height(SalahSpacing.md))
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = SalahRadius.inner,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(SalahSpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                            ) {
                                Icon(
                                    Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = extended.goldHighlight,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.qadaFreeDateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    if (totalRemaining <= 0) {
                                        Text(
                                            text = strings.qadaFreeAlready,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        val hijriTarget = if (isBn) {
                                            qadaFreeEstimate.hijriCompletionLabelBn
                                        } else {
                                            qadaFreeEstimate.hijriCompletionLabelEn
                                        }
                                        Text(
                                            text = "${localizeDigits(qadaFreeEstimate.estimatedCompletionDateKey, isBn)} • ${qadaFreeEstimate.daysNeeded.localized(isBn)} ${strings.daysUnit}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extended.goldHighlight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = localizeDigits(hijriTarget, isBn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Planner Daily Goal + Bulk & Puberty Calculators
                item {
                    PremiumCard {
                        RakatStepperRow(
                            label = strings.dailyTargetInput,
                            value = dailyGoal,
                            onValueChange = onUpdateDailyGoal,
                            maxValue = 30,
                            isBn = isBn
                        )
                        Spacer(Modifier.height(SalahSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                        ) {
                            SecondaryButton(
                                text = strings.qadaBulkAddTitle,
                                icon = Icons.Default.Add,
                                onClick = { showBulkAddDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qada_bulk_add_button")
                            )
                            PrimaryButton(
                                text = strings.qadaPubertyCalcTitle,
                                icon = Icons.Default.Calculate,
                                onClick = { showPubertyDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qada_puberty_calc_button")
                            )
                        }
                    }
                }

                // Itemized Pending Auto/Manual Qada List
                if (pendingDebtItems.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = strings.qadaItemizedTitle,
                            trailing = {
                                Surface(
                                    color = extended.statusQada.copy(alpha = 0.14f),
                                    shape = SalahRadius.pill
                                ) {
                                    Text(
                                        text = pendingDebtItems.size.localized(isBn),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = extended.statusQada,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        )
                    }

                    items(pendingDebtItems.take(25), key = { "debt_${it.id}" }) { debt ->
                        val waqt = Waqt.fromNameOrNull(debt.waqt) ?: Waqt.FAJR
                        PremiumCard(
                            containerColor = extended.surfaceLevel1,
                            borderColor = extended.statusQada.copy(alpha = 0.35f),
                            shape = SalahRadius.inner,
                            contentPadding = PaddingValues(SalahSpacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.waqtName(waqt),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${strings.qadaOriginalDateLabel}: ${localizeDigits(debt.originalDateKey, isBn)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (debt.note.isNotBlank()) {
                                        Text(
                                            text = debt.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onCompleteDebtItem(debt, PrayerMode.ALONE)
                                        },
                                        shape = SalahRadius.pill,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("qada_item_alone_${debt.id}")
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.individualCount, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onCompleteDebtItem(debt, PrayerMode.JAMAAT)
                                        },
                                        shape = SalahRadius.pill,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("qada_item_jamaat_${debt.id}")
                                    ) {
                                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.jamaatCount, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // Per-Waqt Qada Summary Cards
                item {
                    SectionHeader(title = strings.qadaManager)
                }

                items(Waqt.entries, key = { it.name }) { waqt ->
                    val record = qadaByWaqt[waqt.name] ?: QadaRecordEntity(waqt = waqt.name)
                    val totalKnown = (record.remainingCount + record.completedCount).coerceAtLeast(1)
                    val ratio = (record.completedCount.toFloat() / totalKnown.toFloat()).coerceIn(0f, 1f)

                    PremiumCard(
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.lg),
                        modifier = Modifier.animateContentSize()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.waqtName(waqt),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.remainingLabel}: ${record.remainingCount.localized(isBn)} • ${strings.completedLabel}: ${record.completedCount.localized(isBn)} • ${strings.targetLabel}: ${record.dailyPlanTarget.localized(isBn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { editingQada = record },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("qada_edit_${waqt.name.lowercase()}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = strings.edit)
                                }
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onLogQada(waqt, 1)
                                    },
                                    shape = SalahRadius.pill,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("qada_log_${waqt.name.lowercase()}")
                                ) {
                                    Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.logOneCompleted)
                                }
                            }
                        }

                        Spacer(Modifier.height(SalahSpacing.sm))
                        LinearProgressIndicator(
                            progress = { ratio },
                            trackColor = extended.surfaceLevel3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(SalahRadius.pill)
                        )
                    }
                }

                // Travel / Illness / Private Menstrual Excused Periods Card
                item {
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = strings.excusedPeriodsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { showExcusedDialog = true },
                                shape = SalahRadius.pill,
                                modifier = Modifier.testTag("qada_add_excused_button")
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.addLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (state.excusedPeriods.isNotEmpty()) {
                            Spacer(Modifier.height(SalahSpacing.sm))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.excusedPeriods.forEach { period ->
                                    val type = ExcuseType.fromNameOrDefault(period.type)
                                    val typeLabel = when (type) {
                                        ExcuseType.TRAVEL -> strings.excuseTravel
                                        ExcuseType.ILLNESS -> strings.excuseIllness
                                        ExcuseType.MENSTRUAL_PRIVATE -> strings.excuseMenstrualPrivate
                                    }
                                    Surface(
                                        color = extended.surfaceLevel2,
                                        shape = SalahRadius.inner,
                                        border = BorderStroke(1.dp, extended.cardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = SalahSpacing.md, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = typeLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${localizeDigits(period.startDateKey, isBn)} → ${localizeDigits(period.endDateKey, isBn)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (period.note.isNotBlank()) {
                                                    Text(
                                                        text = period.note,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onDeleteExcusedPeriod(period.id) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("delete_excused_${period.id}")
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = strings.delete,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Qada Completion History
                item {
                    SectionHeader(title = strings.qadaLogsLabel)
                }

                if (state.qadaLogs.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.History,
                            title = strings.qadaLogsLabel,
                            subtitle = strings.emptyQadaLogs
                        )
                    }
                } else {
                    items(state.qadaLogs.take(15), key = { it.id }) { log ->
                        val w = Waqt.fromNameOrNull(log.waqt) ?: Waqt.FAJR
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.waqtName(w)} (+${log.countCompleted.localized(isBn)})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (log.note.isNotBlank()) {
                                        Text(
                                            text = log.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    color = extended.surfaceLevel1,
                                    shape = SalahRadius.pill,
                                    border = BorderStroke(1.dp, extended.cardBorder)
                                ) {
                                    Text(
                                        text = localizeDigits(log.dateKey, isBn),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Single Waqt Plan Dialog
    editingQada?.let { rec ->
        val waqt = Waqt.fromNameOrNull(rec.waqt) ?: Waqt.FAJR
        var remText by remember(rec) { mutableStateOf(rec.remainingCount.toString()) }
        var dailyPlan by remember(rec) { mutableIntStateOf(rec.dailyPlanTarget) }
        var noteText by remember(rec) { mutableStateOf(rec.note) }

        AlertDialog(
            onDismissRequest = { editingQada = null },
            title = { Text("${strings.waqtName(waqt)} — ${strings.qadaManager}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = remText,
                        onValueChange = { remText = it.filter(Char::isDigit) },
                        label = { Text(strings.remainingQadaInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    RakatStepperRow(
                        label = strings.dailyTargetInput,
                        value = dailyPlan,
                        onValueChange = { dailyPlan = it },
                        maxValue = 25,
                        isBn = isBn
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(strings.manualNoteHint) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateQadaPlan(
                            waqt,
                            remText.toIntOrNull() ?: rec.remainingCount,
                            dailyPlan,
                            noteText
                        )
                        editingQada = null
                    },
                    modifier = Modifier.testTag("save_qada_plan_button")
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingQada = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Bulk Add Qada Dialog
    if (showBulkAddDialog) {
        var selectedWaqt by remember { mutableStateOf(Waqt.FAJR) }
        var countText by remember { mutableStateOf("5") }
        var noteText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showBulkAddDialog = false },
            title = { Text(strings.qadaBulkAddTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Waqt.entries.forEach { w ->
                            FilterChip(
                                selected = selectedWaqt == w,
                                onClick = { selectedWaqt = w },
                                shape = SalahRadius.pill,
                                label = { Text(strings.waqtName(w)) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter(Char::isDigit) },
                        label = { Text(strings.remainingQadaInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(strings.manualNoteHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cnt = (countText.toIntOrNull() ?: 0).coerceAtLeast(1)
                        onAddBulkQada(selectedWaqt, cnt, noteText)
                        showBulkAddDialog = false
                    },
                    modifier = Modifier.testTag("confirm_bulk_qada_button")
                ) {
                    Text(strings.addLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkAddDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Since Puberty Qada Estimator Dialog
    if (showPubertyDialog) {
        var yearsText by remember { mutableStateOf("1") }
        var monthsText by remember { mutableStateOf("0") }
        var pctText by remember { mutableStateOf("20") }
        var preview by remember { mutableStateOf<PubertyQadaEstimate?>(null) }

        AlertDialog(
            onDismissRequest = { showPubertyDialog = false },
            title = { Text(strings.qadaPubertyCalcTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = yearsText,
                        onValueChange = { yearsText = it.filter(Char::isDigit) },
                        label = { Text(strings.pubertyYearsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monthsText,
                        onValueChange = { monthsText = it.filter(Char::isDigit) },
                        label = { Text(strings.pubertyMonthsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pctText,
                        onValueChange = { pctText = it.filter(Char::isDigit) },
                        label = { Text(strings.pubertyAlreadyPctLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            preview = AutoQadaReconciler.calculatePubertyQadaEstimate(
                                years = yearsText.toIntOrNull() ?: 0,
                                months = monthsText.toIntOrNull() ?: 0,
                                alreadyPrayedPercent = pctText.toIntOrNull() ?: 0,
                                includeWitr = true
                            )
                        },
                        shape = SalahRadius.pill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.pubertyCalculateBtn)
                    }
                    preview?.let { est ->
                        Surface(
                            color = extended.goldSoftContainer,
                            shape = SalahRadius.inner,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(SalahSpacing.md)) {
                                Text(
                                    text = "${est.missedDays.localized(isBn)} ${strings.daysUnit} • ${est.totalPrayers.localized(isBn)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val est = preview ?: AutoQadaReconciler.calculatePubertyQadaEstimate(
                            years = yearsText.toIntOrNull() ?: 0,
                            months = monthsText.toIntOrNull() ?: 0,
                            alreadyPrayedPercent = pctText.toIntOrNull() ?: 0,
                            includeWitr = true
                        )
                        onApplyPubertyEstimate(est)
                        showPubertyDialog = false
                    },
                    modifier = Modifier.testTag("apply_puberty_qada_button")
                ) {
                    Text(strings.pubertyApplyBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPubertyDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Add Excused Period Dialog
    if (showExcusedDialog) {
        var selectedType by remember { mutableStateOf(ExcuseType.TRAVEL) }
        var startDate by remember { mutableStateOf(state.todayDateKey) }
        var endDate by remember { mutableStateOf(state.todayDateKey) }
        var noteText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showExcusedDialog = false },
            title = { Text(strings.excusedPeriodsTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            ExcuseType.TRAVEL to strings.excuseTravel,
                            ExcuseType.ILLNESS to strings.excuseIllness,
                            ExcuseType.MENSTRUAL_PRIVATE to strings.excuseMenstrualPrivate
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                shape = SalahRadius.pill,
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text(strings.excuseStartDate) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text(strings.excuseEndDate) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(strings.manualNoteHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddExcusedPeriod(startDate, endDate, selectedType, noteText)
                        showExcusedDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_excused_button")
                ) {
                    Text(strings.excuseAddBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExcusedDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

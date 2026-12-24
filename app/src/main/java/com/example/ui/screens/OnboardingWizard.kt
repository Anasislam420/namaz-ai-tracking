package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityDirectory
import com.example.data.model.CityPreset
import com.example.i18n.localized
import com.example.i18n.stringsFor
import com.example.ui.components.HeroGradientCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    onComplete: (
        name: String,
        cityPreset: CityPreset?,
        language: AppLanguage,
        calcMethod: CalculationMethod,
        asrMethod: AsrMethod,
        notificationsEnabled: Boolean
    ) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(AppLanguage.BN) }
    var name by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf(CityDirectory.presets.first()) }
    var calcMethod by remember { mutableStateOf(CalculationMethod.KARACHI) }
    var asrMethod by remember { mutableStateOf(AsrMethod.HANAFI) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    val strings = stringsFor(language)
    val isBn = language == AppLanguage.BN
    val extended = SalahTheme.colors
    val totalSteps = 4

    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (currentStep + 1) / totalSteps.toFloat(),
        animationSpec = tween(320),
        label = "onboarding_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(SalahSpacing.xl),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = extended.goldSoftContainer,
                        shape = SalahRadius.pill,
                        border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "${strings.stepLabel} ${(currentStep + 1).localized(isBn)}/${totalSteps.localized(isBn)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    trackColor = extended.surfaceLevel3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(SalahRadius.pill)
                )
            }

            // Step Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = SalahSpacing.lg)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { dir * it / 8 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -dir * it / 8 })
                    },
                    label = "onboarding_step_content"
                ) { step ->
                    when (step) {
                        0 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
                                HeroGradientCard {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 22.sp,
                                        color = extended.goldHighlight,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(Modifier.height(SalahSpacing.md))
                                    Text(
                                        text = strings.greetingSalam,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = extended.goldHighlight
                                    )
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.onboardingTagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }

                                PremiumCard {
                                    Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(SalahSpacing.sm))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FilterChip(
                                            selected = language == AppLanguage.BN,
                                            onClick = { language = AppLanguage.BN },
                                            shape = SalahRadius.pill,
                                            label = { Text("বাংলা (Bengali)") },
                                            modifier = Modifier.testTag("onboarding_lang_bn")
                                        )
                                        FilterChip(
                                            selected = language == AppLanguage.EN,
                                            onClick = { language = AppLanguage.EN },
                                            shape = SalahRadius.pill,
                                            label = { Text("English") },
                                            modifier = Modifier.testTag("onboarding_lang_en")
                                        )
                                    }
                                    Spacer(Modifier.height(SalahSpacing.md))
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = { Text(strings.displayNameInput) },
                                        placeholder = { Text(strings.onboardingNameHint) },
                                        shape = SalahRadius.inner,
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_name_input")
                                    )
                                }
                            }
                        }

                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
                                OnboardingHeroBadge(
                                    icon = Icons.Default.LocationOn,
                                    title = strings.selectCity,
                                    subtitle = strings.onboardingCityDesc
                                )
                                PremiumCard {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CityDirectory.presets.take(10).forEach { preset ->
                                            FilterChip(
                                                selected = selectedCity.id == preset.id,
                                                onClick = { selectedCity = preset },
                                                shape = SalahRadius.pill,
                                                label = { Text(if (isBn) preset.nameBn else preset.nameEn) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
                                OnboardingHeroBadge(
                                    icon = Icons.Default.Calculate,
                                    title = strings.calculationMethod,
                                    subtitle = strings.onboardingCalcDesc
                                )
                                PremiumCard {
                                    Text(strings.calculationMethod, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(SalahSpacing.sm))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CalculationMethod.entries.forEach { method ->
                                            FilterChip(
                                                selected = calcMethod == method,
                                                onClick = { calcMethod = method },
                                                shape = SalahRadius.pill,
                                                label = { Text(if (isBn) method.displayNameBn else method.displayNameEn) }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(SalahSpacing.lg))
                                    Text(strings.asrMethod, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(SalahSpacing.sm))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FilterChip(
                                            selected = asrMethod == AsrMethod.HANAFI,
                                            onClick = { asrMethod = AsrMethod.HANAFI },
                                            shape = SalahRadius.pill,
                                            label = { Text(strings.hanafi) }
                                        )
                                        FilterChip(
                                            selected = asrMethod == AsrMethod.SHAFI,
                                            onClick = { asrMethod = AsrMethod.SHAFI },
                                            shape = SalahRadius.pill,
                                            label = { Text(strings.shafi) }
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
                                OnboardingHeroBadge(
                                    icon = Icons.Default.NotificationsActive,
                                    title = strings.notificationsTitle,
                                    subtitle = strings.onboardingNotifDesc
                                )
                                PremiumCard(onClick = { notificationsEnabled = !notificationsEnabled }) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = strings.onboardingNotifDesc,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                                    }
                                }

                                PremiumCard(containerColor = extended.paperCard, borderColor = extended.goldHighlight.copy(alpha = 0.3f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Mosque, contentDescription = null, tint = extended.goldHighlight)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = name.ifBlank { strings.onboardingDefaultName },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(SalahSpacing.sm))
                                    Text(
                                        text = "${if (isBn) selectedCity.nameBn else selectedCity.nameEn} • ${if (asrMethod == AsrMethod.HANAFI) strings.hanafi else strings.shafi}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Navigation Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SalahSpacing.md)
            ) {
                if (currentStep > 0) {
                    SecondaryButton(
                        text = strings.stepBack,
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = { currentStep-- },
                        modifier = Modifier.weight(0.9f)
                    )
                }
                if (currentStep < totalSteps - 1) {
                    PrimaryButton(
                        text = strings.stepNext,
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = { currentStep++ },
                        modifier = Modifier.weight(1.3f)
                    )
                } else {
                    PrimaryButton(
                        text = strings.getStartedLabel,
                        icon = Icons.Default.Check,
                        onClick = {
                            onComplete(
                                name.ifBlank { strings.onboardingDefaultName },
                                selectedCity,
                                language,
                                calcMethod,
                                asrMethod,
                                notificationsEnabled
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("onboarding_start_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeroBadge(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val extended = SalahTheme.colors
    HeroGradientCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.md)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
                border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.45f)),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = extended.goldHighlight,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

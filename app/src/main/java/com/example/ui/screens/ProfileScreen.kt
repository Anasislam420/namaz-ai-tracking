package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.i18n.AppStrings
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    signedInEmail: String?,
    onUpdateProfile: (
        displayName: String?,
        language: AppLanguage?,
        themeMode: ThemeMode?,
        fontScale: Float?,
        shareAnalyticsWithAi: Boolean?,
        autoBackupEnabled: Boolean?,
        ramadanModeEnabled: Boolean?
    ) -> Unit,
    onUpdateSecuritySettings: (
        appLockEnabled: Boolean,
        useBiometric: Boolean,
        newPin: String?
    ) -> Unit = { _, _, _ -> },
    onNavigateToBackupExport: () -> Unit,
    onNavigateToQada: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToDiaryRamadan: () -> Unit,
    onNavigateToQiblaTasbih: () -> Unit = {},
    onNavigateToPrayerAmal: () -> Unit = {},
    onClearLocalData: () -> Unit
) {
    val currentLang = AppLanguage.fromNameOrDefault(state.profile.language)
    val isBn = currentLang == AppLanguage.BN
    val currentTheme = ThemeMode.fromNameOrDefault(state.profile.themeMode)
    val extended = SalahTheme.colors

    var nameInput by remember(state.profile.displayName) { mutableStateOf(state.profile.displayName) }
    var fontScale by remember(state.profile.fontScale) { mutableFloatStateOf(state.profile.fontScale) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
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
                title = {
                    Text(
                        text = strings.settings,
                        fontWeight = FontWeight.Bold
                    )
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
                // Personal Profile Card
                item {
                    PremiumCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.personalProfileTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(SalahSpacing.md))
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(strings.displayNameInput) },
                            shape = SalahRadius.inner,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input")
                        )
                        Spacer(Modifier.height(SalahSpacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${state.prayerSettings.cityName}, ${state.prayerSettings.countryName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryButton(
                                text = strings.save,
                                icon = Icons.Default.Save,
                                onClick = {
                                    onUpdateProfile(nameInput, null, null, null, null, null, null)
                                },
                                modifier = Modifier.testTag("profile_save_name_button")
                            )
                        }
                        if (!signedInEmail.isNullOrBlank()) {
                            Spacer(Modifier.height(SalahSpacing.sm))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = SalahRadius.pill
                            ) {
                                Text(
                                    text = "${strings.connectedAccountLabel}: $signedInEmail",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Language, Theme & Font Scale with Live Preview Card
                item {
                    PremiumCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.themeLabel} & ${strings.languageLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(SalahSpacing.md))

                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(SalahSpacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = currentLang == AppLanguage.BN,
                                onClick = { onUpdateProfile(null, AppLanguage.BN, null, null, null, null, null) },
                                shape = SalahRadius.pill,
                                label = { Text("বাংলা (Bangla)") },
                                modifier = Modifier.testTag("lang_chip_bn")
                            )
                            FilterChip(
                                selected = currentLang == AppLanguage.EN,
                                onClick = { onUpdateProfile(null, AppLanguage.EN, null, null, null, null, null) },
                                shape = SalahRadius.pill,
                                label = { Text("English") },
                                modifier = Modifier.testTag("lang_chip_en")
                            )
                        }

                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(vertical = SalahSpacing.md))

                        Text(strings.themeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(SalahSpacing.sm))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val themeOptions = listOf(
                                ThemeMode.SYSTEM to strings.themeSystem,
                                ThemeMode.LIGHT to strings.themeLight,
                                ThemeMode.DARK to strings.themeDark,
                                ThemeMode.EMERALD_CUSTOM to strings.themeRoyalEmerald
                            )
                            themeOptions.forEach { (mode, label) ->
                                FilterChip(
                                    selected = currentTheme == mode,
                                    onClick = { onUpdateProfile(null, null, mode, null, null, null, null) },
                                    shape = SalahRadius.pill,
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                                )
                            }
                        }

                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(vertical = SalahSpacing.md))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.fontSizeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${(fontScale * 100).roundToInt().localized(isBn)}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = fontScale,
                            onValueChange = { fontScale = it },
                            onValueChangeFinished = {
                                onUpdateProfile(null, null, null, fontScale, null, null, null)
                            },
                            valueRange = 0.85f..1.35f,
                            steps = 4,
                            modifier = Modifier.testTag("profile_font_slider")
                        )

                        // Live Preview Card
                        Surface(
                            color = extended.paperCard,
                            shape = SalahRadius.inner,
                            border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(SalahSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = strings.livePreviewLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.goldHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = (18f * fontScale).sp,
                                    lineHeight = (28f * fontScale).sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = strings.livePreviewSampleText,
                                    fontSize = (14f * fontScale).sp,
                                    lineHeight = (21f * fontScale).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(vertical = SalahSpacing.md))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.ramadanMode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = strings.ramadanModeSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.ramadanModeEnabled,
                                onCheckedChange = { onUpdateProfile(null, null, null, null, null, null, it) },
                                modifier = Modifier.testTag("profile_ramadan_switch")
                            )
                        }
                    }
                }

                // App Lock (PIN & Biometric) Card
                item {
                    PremiumCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.appLockTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(SalahSpacing.md))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrimaryButton(
                                text = strings.appLockSetPin,
                                onClick = {
                                    pinInput = ""
                                    showPinDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_set_pin_btn")
                            )
                            if (state.profile.appLockEnabled) {
                                OutlinedButton(
                                    onClick = { onUpdateSecuritySettings(false, false, null) },
                                    shape = SalahRadius.pill,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_disable_lock_btn")
                                ) {
                                    Text(strings.appLockDisable, maxLines = 1)
                                }
                            }
                        }

                        if (state.profile.appLockEnabled) {
                            HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(vertical = SalahSpacing.md))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.appLockBiometricToggle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = state.profile.useBiometricLock,
                                    onCheckedChange = { enabled ->
                                        onUpdateSecuritySettings(true, enabled, null)
                                    },
                                    modifier = Modifier.testTag("profile_biometric_switch")
                                )
                            }
                        }
                    }
                }

                // Worship & Cloud Modules
                item {
                    PremiumCard(contentPadding = PaddingValues(SalahSpacing.sm)) {
                        ProfileNavRow(
                            icon = Icons.Default.Explore,
                            title = strings.qiblaTasbihTitle,
                            subtitle = "${strings.qiblaLiveTitle} • ${strings.tasbihTitle}",
                            testTag = "profile_nav_qibla_tasbih",
                            onClick = onNavigateToQiblaTasbih
                        )
                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(horizontal = SalahSpacing.md))
                        ProfileNavRow(
                            icon = Icons.Default.AccessTime,
                            title = strings.navPrayer,
                            subtitle = "${strings.todayTimetableTitle} • ${strings.dailyAmalNav}",
                            testTag = "profile_nav_prayer_amal",
                            onClick = onNavigateToPrayerAmal
                        )
                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(horizontal = SalahSpacing.md))
                        ProfileNavRow(
                            icon = Icons.Default.CloudDone,
                            title = strings.backupAndExport,
                            subtitle = strings.backupNavSubtitle,
                            testTag = "profile_nav_backup",
                            onClick = onNavigateToBackupExport
                        )
                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(horizontal = SalahSpacing.md))
                        ProfileNavRow(
                            icon = Icons.Default.History,
                            title = strings.qadaManager,
                            subtitle = strings.qadaNavSubtitle,
                            testTag = "profile_nav_qada",
                            onClick = onNavigateToQada
                        )
                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(horizontal = SalahSpacing.md))
                        ProfileNavRow(
                            icon = Icons.Default.Book,
                            title = strings.islamicLibrary,
                            subtitle = strings.libraryNavSubtitle,
                            testTag = "profile_nav_library",
                            onClick = onNavigateToLibrary
                        )
                        HorizontalDivider(color = extended.cardBorder, modifier = Modifier.padding(horizontal = SalahSpacing.md))
                        ProfileNavRow(
                            icon = Icons.Default.NightsStay,
                            title = strings.diaryAndRamadan,
                            subtitle = strings.diaryNavSubtitle,
                            testTag = "profile_nav_diary",
                            onClick = onNavigateToDiaryRamadan
                        )
                    }
                }

                // Danger Zone
                item {
                    PremiumCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.clearLocalTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = strings.clearLocalSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(SalahSpacing.sm))
                            Button(
                                onClick = { showClearDialog = true },
                                shape = SalahRadius.pill,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.testTag("profile_clear_local_button")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.delete)
                            }
                        }
                    }
                    Spacer(Modifier.height(SalahSpacing.md))
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(strings.appLockSetPin) },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text(strings.appLockPinPrompt) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_setup_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length == 4) {
                            showPinDialog = false
                            onUpdateSecuritySettings(true, state.profile.useBiometricLock, pinInput)
                        }
                    },
                    enabled = pinInput.length == 4,
                    modifier = Modifier.testTag("confirm_set_pin_btn")
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.clearLocalConfirmTitle) },
            text = { Text(strings.clearLocalConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_clear_local_data")
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        shape = SalahRadius.inner,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        contentPadding = PaddingValues(horizontal = SalahSpacing.md, vertical = SalahSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.md)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = SalahRadius.chip,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

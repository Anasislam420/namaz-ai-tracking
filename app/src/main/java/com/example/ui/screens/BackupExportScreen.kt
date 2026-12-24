package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.AppLanguage
import com.example.data.model.ConflictResolutionMode
import com.example.data.remote.GoogleAuthManager
import com.example.i18n.AppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.EmptyState
import com.example.ui.components.HeroGradientCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BackupExportScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    currentUser: FirebaseUser?,
    isBusyCloud: Boolean,
    onAutoBackupToggle: (Boolean) -> Unit,
    onBackupNow: () -> Unit,
    onRestoreNow: (ConflictResolutionMode) -> Unit,
    onDeleteCloudData: () -> Unit,
    onExportPdf: ((Uri) -> Unit) -> Unit,
    onExportCsv: ((Uri) -> Unit) -> Unit,
    onExportJson: ((Uri) -> Unit) -> Unit = {},
    onImportBackup: (Uri) -> Unit = {},
    onShowFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors

    var conflictMode by remember { mutableStateOf(ConflictResolutionMode.LATEST_WINS) }
    var showDeleteCloudConfirm by remember { mutableStateOf(false) }

    val importPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportBackup(uri)
        }
    }

    LaunchedEffect(Unit) {
        GoogleAuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope
        )
    }

    fun shareExportedFile(uri: Uri, mimeType: String, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, title))
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val latestBackup = state.backupHistory.firstOrNull()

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
                title = { Text(strings.backupAndExport, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("backup_back_button")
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
                // Last Backup Status Card
                item {
                    HeroGradientCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = extended.goldHighlight)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.lastBackupLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(SalahSpacing.sm))
                        if (latestBackup == null) {
                            Text(
                                text = strings.noBackupYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        } else {
                            val formattedTime = localizeDigits(
                                SimpleDateFormat("yyyy-MM-dd • HH:mm", Locale.US).format(Date(latestBackup.timestamp)),
                                isBn
                            )
                            Text(
                                text = "${latestBackup.backupType} • ${latestBackup.status}",
                                style = MaterialTheme.typography.titleLarge,
                                color = extended.goldHighlight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$formattedTime • ${latestBackup.recordCount.localized(isBn)} ${strings.recordsUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Google Account Connection Card
                item {
                    PremiumCard {
                        SectionHeader(title = strings.cloudSyncTitle)
                        Spacer(Modifier.height(SalahSpacing.sm))
                        if (currentUser == null) {
                            Text(
                                text = strings.signInBenefitText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(SalahSpacing.md))
                            PrimaryButton(
                                text = strings.googleSignIn,
                                icon = Icons.AutoMirrored.Filled.Login,
                                onClick = {
                                    GoogleAuthManager.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = { onShowFeedback(strings.signedInSuccess) },
                                        onAuthError = { err -> onShowFeedback(err) }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("google_sign_in_button")
                            )
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = SalahRadius.pill
                            ) {
                                Text(
                                    text = "${currentUser.displayName ?: strings.connectedAccountLabel} • ${currentUser.email.orEmpty()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(Modifier.height(SalahSpacing.md))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.autoBackupLabel, style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = state.profile.autoBackupEnabled,
                                    onCheckedChange = onAutoBackupToggle,
                                    modifier = Modifier.testTag("auto_backup_switch")
                                )
                            }
                            Spacer(Modifier.height(SalahSpacing.md))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                            ) {
                                PrimaryButton(
                                    text = strings.backupNow,
                                    icon = if (isBusyCloud) null else Icons.Default.Backup,
                                    enabled = !isBusyCloud,
                                    onClick = onBackupNow,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backup_now_button")
                                )
                                SecondaryButton(
                                    text = strings.googleSignOut,
                                    icon = Icons.AutoMirrored.Filled.Logout,
                                    onClick = {
                                        GoogleAuthManager.signOut(credentialManager, scope) {
                                            onShowFeedback(strings.signedOutSuccess)
                                        }
                                    },
                                    modifier = Modifier.testTag("google_sign_out_button")
                                )
                            }
                            if (isBusyCloud) {
                                Spacer(Modifier.height(SalahSpacing.sm))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(strings.backupNow, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Restore & Conflict Resolution
                if (currentUser != null) {
                    item {
                        PremiumCard {
                            SectionHeader(title = strings.restoreConflictTitle)
                            Spacer(Modifier.height(SalahSpacing.sm))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val modes = listOf(
                                    ConflictResolutionMode.LATEST_WINS to strings.conflictLatestWins,
                                    ConflictResolutionMode.CLOUD_OVERWRITES_LOCAL to strings.conflictOverwriteLocal,
                                    ConflictResolutionMode.MERGE_KEEP_LOCAL to strings.conflictKeepLocal
                                )
                                modes.forEach { (mode, label) ->
                                    FilterChip(
                                        selected = conflictMode == mode,
                                        onClick = { conflictMode = mode },
                                        shape = SalahRadius.pill,
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(SalahSpacing.md))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                            ) {
                                PrimaryButton(
                                    text = strings.restoreNow,
                                    icon = Icons.Default.CloudDownload,
                                    enabled = !isBusyCloud,
                                    onClick = { onRestoreNow(conflictMode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("restore_now_button")
                                )
                                SecondaryButton(
                                    text = strings.deleteCloudLabel,
                                    icon = Icons.Default.DeleteSweep,
                                    enabled = !isBusyCloud,
                                    contentColor = MaterialTheme.colorScheme.error,
                                    onClick = { showDeleteCloudConfirm = true },
                                    modifier = Modifier.testTag("delete_cloud_button")
                                )
                            }
                        }
                    }
                }

                // Local PDF, CSV, JSON Export & Backup Import
                item {
                    PremiumCard {
                        SectionHeader(title = strings.offlineExportTitle)
                        Spacer(Modifier.height(SalahSpacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                        ) {
                            SecondaryButton(
                                text = strings.exportPdf,
                                icon = Icons.Default.PictureAsPdf,
                                onClick = {
                                    onExportPdf { uri ->
                                        shareExportedFile(uri, "application/pdf", strings.exportPdf)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_pdf_button")
                            )
                            SecondaryButton(
                                text = strings.exportCsv,
                                icon = Icons.Default.TableChart,
                                onClick = {
                                    onExportCsv { uri ->
                                        shareExportedFile(uri, "text/csv", strings.exportCsv)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_csv_button")
                            )
                        }
                        Spacer(Modifier.height(SalahSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SalahSpacing.sm)
                        ) {
                            SecondaryButton(
                                text = strings.exportJson,
                                icon = Icons.Default.Code,
                                onClick = {
                                    onExportJson { uri ->
                                        shareExportedFile(uri, "application/json", strings.exportJson)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_json_button")
                            )
                            PrimaryButton(
                                text = strings.importBackupBtn,
                                icon = Icons.Default.FileUpload,
                                onClick = {
                                    importPickerLauncher.launch(
                                        arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*")
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_backup_button")
                            )
                        }
                    }
                }

                // Backup History
                item {
                    SectionHeader(title = strings.backupHistoryTitle)
                }

                if (state.backupHistory.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Backup,
                            title = strings.emptyBackupTitle,
                            subtitle = strings.emptyBackupSubtitle
                        )
                    }
                } else {
                    items(state.backupHistory.take(12), key = { it.id }) { item ->
                        val dateStr = remember(item.timestamp, isBn) {
                            localizeDigits(
                                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(item.timestamp)),
                                isBn
                            )
                        }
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
                                    text = "${item.backupType} • ${item.status}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = extended.surfaceLevel1,
                                    shape = SalahRadius.pill,
                                    border = BorderStroke(1.dp, extended.cardBorder)
                                ) {
                                    Text(
                                        text = "${item.recordCount.localized(isBn)} ${strings.recordsUnit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider(
                                color = extended.cardBorder,
                                modifier = Modifier.padding(vertical = SalahSpacing.sm)
                            )
                            Text(
                                text = "$dateStr • ${item.accountEmail.ifBlank { "Local" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.errorMessage.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteCloudConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteCloudConfirm = false },
            title = { Text(strings.deleteCloudConfirmTitle) },
            text = { Text(strings.deleteCloudConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteCloudConfirm = false
                        onDeleteCloudData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_cloud_button")
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCloudConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

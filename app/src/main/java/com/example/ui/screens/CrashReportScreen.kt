package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.CrashReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Standalone Crash Report & Minimal Diagnostic Screen.
 * Intentionally has ZERO dependencies on Room, Firebase, DI, ViewModel,
 * custom .ttf fonts, or AppStrings so it can never fail during recovery.
 */
@Composable
fun CrashReportScreen(
    report: CrashReport,
    onRetryNormalLaunch: () -> Unit,
    onResetLocalDataAndRetry: () -> Unit,
    onClearAndDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showMinimalMode by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0A141E),
            contentColor = Color(0xFFF1F5F9)
        ) {
            if (showMinimalMode) {
                MinimalStartupDiagnosticView(
                    onBackToReport = { showMinimalMode = false },
                    onContinueFullApp = onRetryNormalLaunch
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = Color(0xFF7F1D1D),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = "Crash Report",
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Crash Report / ক্র্যাশ রিপোর্ট",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Safe Recovery Mode (No Room / Firebase / DI loaded)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // Exit Reason Card (Android 11+ ApplicationExitInfo)
                    Surface(
                        color = Color(0xFF132234),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Exit Reason / বন্ধ হওয়ার কারণ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBBF24)
                            )
                            SelectionContainer {
                                Text(
                                    text = report.exitReasonSummary.ifBlank {
                                        "Uncaught fatal error recorded (Count: ${report.consecutiveCount})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    // Error & Stack Trace Card
                    Surface(
                        color = Color(0xFF132234),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Error & Stack Trace",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF87171)
                            )
                            SelectionContainer {
                                Text(
                                    text = report.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                            Surface(
                                color = Color(0xFF060C12),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = report.fullReportText.ifBlank { report.stackSummary },
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = Color(0xFFCBD5E1),
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .testTag("crash_stack_trace_text")
                                    )
                                }
                            }
                        }
                    }

                    // Copy & Share Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyTextToClipboard(context, report.fullReportText.ifBlank { report.message })
                                Toast.makeText(context, "Crash report copied", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE2E8F0)),
                            border = BorderStroke(1.dp, Color(0xFF475569)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crash_copy_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy / কপি")
                        }

                        OutlinedButton(
                            onClick = {
                                shareTextReport(context, report.fullReportText.ifBlank { report.message })
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE2E8F0)),
                            border = BorderStroke(1.dp, Color(0xFF475569)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crash_share_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share / শেয়ার")
                        }
                    }

                    // Primary Actions
                    Button(
                        onClick = onRetryNormalLaunch,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color(0xFF041C14)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("crash_retry_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Retry Normal Launch / আবার চালু করুন", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showMinimalMode = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF34D399)),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("crash_minimal_mode_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Minimal Safe Mode (App started OK)")
                    }

                    OutlinedButton(
                        onClick = onResetLocalDataAndRetry,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF87171)),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("crash_reset_data_button")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Reset Local DB & Retry")
                    }

                    TextButton(
                        onClick = onClearAndDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("crash_clear_button")
                    ) {
                        Text("Clear Crash Log / লগ মুছুন", color = Color(0xFF94A3B8))
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalStartupDiagnosticView(
    onBackToReport: () -> Unit,
    onContinueFullApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stepResults by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = Color(0xFF064E3B),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFF10B981)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "OK",
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "App started OK",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.testTag("minimal_app_started_ok")
                    )
                    Text(
                        text = "Minimal UI active without Firebase, Room, Notifications, or Widget.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }
        }

        Text(
            text = "Module-by-Module Startup Check",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        fun runStage(name: String, block: suspend () -> String) {
            scope.launch {
                val result = runCatching { block() }.getOrElse { err ->
                    "FAILED: ${err::class.java.simpleName}: ${err.message}"
                }
                stepResults = stepResults + (name to result)
            }
        }

        DiagnosticModuleButton("1. Test Resources & AppStrings", stepResults["strings"]) {
            runStage("strings") {
                val bn = com.example.i18n.stringsFor(com.example.data.model.AppLanguage.BN).appName
                val en = com.example.i18n.stringsFor(com.example.data.model.AppLanguage.EN).appName
                "OK ($bn / $en)"
            }
        }
        DiagnosticModuleButton("2. Test Firebase & AppCheck", stepResults["firebase"]) {
            runStage("firebase") {
                com.example.data.remote.configureAppCheck(context, null)
                val apps = com.google.firebase.FirebaseApp.getApps(context).size
                "OK (FirebaseApps=$apps)"
            }
        }
        DiagnosticModuleButton("3. Test Room Database & Seed", stepResults["room"]) {
            runStage("room") {
                withContext(Dispatchers.IO) {
                    val dao = com.example.data.local.SalahTrackDatabase.getInstance(context).salahTrackDao()
                    com.example.data.local.DatabaseSeeder.ensureDefaults(dao)
                    val p = dao.getUserProfileOnce()
                    "OK (profile=${p?.id})"
                }
            }
        }
        DiagnosticModuleButton("4. Test Notifications & JobScheduler", stepResults["notif"]) {
            runStage("notif") {
                com.example.notifications.PrayerNotificationHelper.ensureChannels(context)
                com.example.notifications.AutoQadaJobService.schedulePeriodic(context)
                "OK"
            }
        }
        DiagnosticModuleButton("5. Test Widget Provider", stepResults["widget"]) {
            runStage("widget") {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(
                    ComponentName(context, com.example.widget.PrayerWidgetProvider::class.java)
                )
                "OK (widgetCount=${ids.size})"
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onContinueFullApp,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("minimal_launch_full_app_button")
        ) {
            Text("Launch Full App")
        }
        OutlinedButton(
            onClick = onBackToReport,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text("Back to Crash Report")
        }
    }
}

@Composable
private fun DiagnosticModuleButton(
    label: String,
    status: String?,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFF132234),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF334155)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onClick) {
                    Text("Run", color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                }
            }
            if (!status.isNullOrBlank()) {
                Text(
                    text = status,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = if (status.startsWith("FAILED")) Color(0xFFF87171) else Color(0xFF34D399)
                )
            }
        }
    }
}

private fun copyTextToClipboard(context: Context, text: String) {
    runCatching {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cb.setPrimaryClip(ClipData.newPlainText("SalahTrack Crash Report", text))
    }
}

private fun shareTextReport(context: Context, text: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "SalahTrack AI Crash Report")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Crash Report"))
    }
}

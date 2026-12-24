package com.example.security

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrashReport(
    val message: String,
    val stackSummary: String,
    val fullReportText: String,
    val exitReasonSummary: String,
    val exitTraceText: String,
    val timestampMillis: Long,
    val consecutiveCount: Int,
    val hasFatalPending: Boolean
)

data class ExitReasonSnapshot(
    val reasonCode: Int,
    val reasonLabel: String,
    val description: String,
    val status: Int,
    val importance: Int,
    val timestampMillis: Long,
    val traceSnippet: String,
    val isFatal: Boolean
)

object StartupCrashGuard {
    private const val TAG = "StartupCrashGuard"
    private const val PREFS_NAME = "salahtrack_crash_guard"
    private const val CRASH_FILE_NAME = "last_crash_report.txt"
    private const val EXIT_INFO_FILE_NAME = "last_exit_info.txt"

    private const val KEY_MSG = "last_crash_msg"
    private const val KEY_STACK = "last_crash_stack"
    private const val KEY_TIME = "last_crash_time"
    private const val KEY_COUNT = "consecutive_count"
    private const val KEY_PENDING_REPORT = "pending_crash_report"
    private const val KEY_HEALTHY_LAUNCH = "healthy_launch_completed"
    private const val KEY_EXIT_REASON = "last_exit_reason"
    private const val KEY_EXIT_TIME = "last_exit_time"
    private const val KEY_EXIT_FATAL_PENDING = "last_exit_fatal_pending"
    private const val KEY_ACK_EXIT_TIME = "acknowledged_exit_time"

    private const val LOOP_WINDOW_MS = 120_000L
    private const val MAX_TRACE_BYTES = 16_384

    @Volatile
    private var installed = false

    /**
     * Must be called from Application.attachBaseContext(base) right after super.attachBaseContext(base)
     * so ContentProviders (FirebaseInitProvider, InitializationProvider) and Application.onCreate()
     * are all covered by the UncaughtExceptionHandler.
     */
    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val safeCtx = context.applicationContext ?: context
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    recordCrash(safeCtx, thread.name, throwable)
                }
                if (previousHandler != null && previousHandler !== Thread.getDefaultUncaughtExceptionHandler()) {
                    previousHandler.uncaughtException(thread, throwable)
                } else {
                    android.os.Process.killProcess(android.os.Process.myPid())
                    kotlin.system.exitProcess(10)
                }
            }
            installed = true
        }
    }

    fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        Log.e(TAG, "Uncaught exception on thread=$threadName", throwable)
        val now = System.currentTimeMillis()
        val msg = "${throwable::class.java.name}: ${throwable.message ?: "Unknown error"}"
        val fullStack = throwable.stackTraceToString()
        val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(Date(now))
        val deviceHeader = buildString {
            appendLine("=== SalahTrack AI Crash Report ===")
            appendLine("Time: $formattedTime ($now)")
            appendLine("App: ${BuildConfig.APPLICATION_ID} v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) debug=${BuildConfig.DEBUG}")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("ABIs: ${Build.SUPPORTED_ABIS.joinToString(", ")}")
            appendLine("Thread: $threadName")
            appendLine("Error: $msg")
            appendLine("--- Stack Trace ---")
            append(fullStack)
        }

        runCatching {
            File(context.filesDir, CRASH_FILE_NAME).writeText(deviceHeader, Charsets.UTF_8)
        }

        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prevTime = prefs.getLong(KEY_TIME, 0L)
            val prevHealthy = prefs.getBoolean(KEY_HEALTHY_LAUNCH, true)
            val prevCount = prefs.getInt(KEY_COUNT, 0)
            val nextCount = if (!prevHealthy && (now - prevTime) <= LOOP_WINDOW_MS) {
                prevCount + 1
            } else {
                1
            }
            prefs.edit()
                .putString(KEY_MSG, msg.take(800))
                .putString(KEY_STACK, fullStack.take(12_000))
                .putLong(KEY_TIME, now)
                .putInt(KEY_COUNT, nextCount)
                .putBoolean(KEY_PENDING_REPORT, true)
                .putBoolean(KEY_HEALTHY_LAUNCH, false)
                .commit()
        }
    }

    /**
     * Reads Android 11+ (API 30+) ApplicationExitInfo to diagnose previous crashes,
     * native crashes, ANRs, or initialization failures that occurred before Java handler ran.
     */
    fun captureHistoricalExitReasons(context: Context): ExitReasonSnapshot? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return null
            val reasons = am.getHistoricalProcessExitReasons(context.packageName, 0, 5)
            val latest = reasons.firstOrNull() ?: return null
            val reasonLabel = exitReasonName(latest.reason)
            val isFatal = latest.reason in setOf(
                ApplicationExitInfo.REASON_CRASH,
                ApplicationExitInfo.REASON_CRASH_NATIVE,
                ApplicationExitInfo.REASON_ANR,
                ApplicationExitInfo.REASON_INITIALIZATION_FAILURE,
                ApplicationExitInfo.REASON_PERMISSION_CHANGE
            )
            val traceSnippet = runCatching {
                latest.traceInputStream?.use { stream ->
                    val bytes = ByteArray(MAX_TRACE_BYTES)
                    val read = stream.read(bytes)
                    if (read > 0) String(bytes, 0, read, Charsets.UTF_8) else ""
                }.orEmpty()
            }.getOrDefault("")

            val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US)
                .format(Date(latest.timestamp))
            val summary = buildString {
                append("Reason: $reasonLabel (${latest.reason})")
                append(" | Status: ${latest.status}")
                append(" | Time: $formattedTime")
                if (!latest.description.isNullOrBlank()) {
                    append("\nDescription: ${latest.description}")
                }
            }

            runCatching {
                val exitDump = buildString {
                    appendLine("=== ApplicationExitInfo ===")
                    appendLine(summary)
                    appendLine("Process: ${latest.processName} (pid=${latest.pid}, importance=${latest.importance})")
                    if (traceSnippet.isNotBlank()) {
                        appendLine("--- System Exit Trace ---")
                        appendLine(traceSnippet)
                    }
                }
                File(context.filesDir, EXIT_INFO_FILE_NAME).writeText(exitDump, Charsets.UTF_8)
            }

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val acknowledgedTime = prefs.getLong(KEY_ACK_EXIT_TIME, 0L)
            val isUnacknowledgedFatal = isFatal && latest.timestamp > acknowledgedTime
            prefs.edit()
                .putString(KEY_EXIT_REASON, summary.take(1_500))
                .putLong(KEY_EXIT_TIME, latest.timestamp)
                .putBoolean(KEY_EXIT_FATAL_PENDING, isUnacknowledgedFatal)
                .commit()

            ExitReasonSnapshot(
                reasonCode = latest.reason,
                reasonLabel = reasonLabel,
                description = latest.description.orEmpty(),
                status = latest.status,
                importance = latest.importance,
                timestampMillis = latest.timestamp,
                traceSnippet = traceSnippet,
                isFatal = isFatal
            )
        }.getOrNull()
    }

    private fun exitReasonName(reason: Int): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "UNKNOWN($reason)"
        return when (reason) {
            ApplicationExitInfo.REASON_UNKNOWN -> "REASON_UNKNOWN"
            ApplicationExitInfo.REASON_EXIT_SELF -> "REASON_EXIT_SELF"
            ApplicationExitInfo.REASON_SIGNALED -> "REASON_SIGNALED"
            ApplicationExitInfo.REASON_LOW_MEMORY -> "REASON_LOW_MEMORY"
            ApplicationExitInfo.REASON_CRASH -> "REASON_CRASH"
            ApplicationExitInfo.REASON_CRASH_NATIVE -> "REASON_CRASH_NATIVE"
            ApplicationExitInfo.REASON_ANR -> "REASON_ANR"
            ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "REASON_INITIALIZATION_FAILURE"
            ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "REASON_PERMISSION_CHANGE"
            ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "REASON_EXCESSIVE_RESOURCE_USAGE"
            ApplicationExitInfo.REASON_USER_REQUESTED -> "REASON_USER_REQUESTED"
            ApplicationExitInfo.REASON_USER_STOPPED -> "REASON_USER_STOPPED"
            ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "REASON_DEPENDENCY_DIED"
            ApplicationExitInfo.REASON_OTHER -> "REASON_OTHER"
            else -> "REASON_CODE_$reason"
        }
    }

    fun markLaunchStarted(context: Context) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_HEALTHY_LAUNCH, false)
                .commit()
        }
    }

    fun markLaunchHealthy(context: Context) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_COUNT, 0)
                .putBoolean(KEY_HEALTHY_LAUNCH, true)
                .apply()
        }
    }

    /**
     * Returns a CrashReport immediately after ANY fatal crash or unacknowledged Android 11+ fatal exit
     * so MainActivity can render the standalone zero-dependency Crash Report screen BEFORE ViewModel/Room/Firebase.
     */
    fun getPendingCrashReport(context: Context): CrashReport? {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val pendingJavaCrash = prefs.getBoolean(KEY_PENDING_REPORT, false)
            val pendingExitFatal = prefs.getBoolean(KEY_EXIT_FATAL_PENDING, false)
            val crashFile = File(context.filesDir, CRASH_FILE_NAME)
            val exitFile = File(context.filesDir, EXIT_INFO_FILE_NAME)

            if (!pendingJavaCrash && !pendingExitFatal) {
                return null
            }

            val fileText = runCatching {
                if (crashFile.exists()) crashFile.readText(Charsets.UTF_8) else ""
            }.getOrDefault("")
            val exitTrace = runCatching {
                if (exitFile.exists()) exitFile.readText(Charsets.UTF_8) else ""
            }.getOrDefault("")

            val msg = prefs.getString(KEY_MSG, null)
                ?: if (pendingExitFatal) "Previous process terminated abnormally (ApplicationExitInfo)" else "Unexpected startup crash"
            val stack = prefs.getString(KEY_STACK, null).orEmpty().ifBlank { fileText }
            val exitReason = prefs.getString(KEY_EXIT_REASON, null).orEmpty()
            val time = maxOf(prefs.getLong(KEY_TIME, 0L), prefs.getLong(KEY_EXIT_TIME, 0L))
            val count = prefs.getInt(KEY_COUNT, if (pendingExitFatal) 1 else 0)

            val combinedFull = buildString {
                if (fileText.isNotBlank()) {
                    appendLine(fileText)
                } else {
                    appendLine("Error: $msg")
                    if (stack.isNotBlank()) appendLine(stack)
                }
                if (exitTrace.isNotBlank()) {
                    appendLine()
                    appendLine(exitTrace)
                }
            }.trim()

            CrashReport(
                message = msg,
                stackSummary = stack,
                fullReportText = combinedFull,
                exitReasonSummary = exitReason,
                exitTraceText = exitTrace,
                timestampMillis = time,
                consecutiveCount = count,
                hasFatalPending = true
            )
        }.getOrNull()
    }

    /**
     * Kept for MainViewModel banner check after user chooses "Retry Normal Launch".
     */
    fun getPendingCrashLoopReport(context: Context): CrashReport? {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val count = prefs.getInt(KEY_COUNT, 0)
            val time = prefs.getLong(KEY_TIME, 0L)
            val msg = prefs.getString(KEY_MSG, null) ?: return null
            if (count >= 2 && (System.currentTimeMillis() - time) <= LOOP_WINDOW_MS * 5) {
                CrashReport(
                    message = msg,
                    stackSummary = prefs.getString(KEY_STACK, "") ?: "",
                    fullReportText = File(context.filesDir, CRASH_FILE_NAME).takeIf { it.exists() }
                        ?.readText(Charsets.UTF_8).orEmpty(),
                    exitReasonSummary = prefs.getString(KEY_EXIT_REASON, "") ?: "",
                    exitTraceText = "",
                    timestampMillis = time,
                    consecutiveCount = count,
                    hasFatalPending = prefs.getBoolean(KEY_PENDING_REPORT, false)
                )
            } else null
        }.getOrNull()
    }

    fun acknowledgeCrashReport(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val exitTime = prefs.getLong(KEY_EXIT_TIME, 0L)
            prefs.edit()
                .putBoolean(KEY_PENDING_REPORT, false)
                .putBoolean(KEY_EXIT_FATAL_PENDING, false)
                .putLong(KEY_ACK_EXIT_TIME, maxOf(exitTime, System.currentTimeMillis()))
                .putInt(KEY_COUNT, 0)
                .commit()
        }
    }

    fun clearCrashState(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val exitTime = prefs.getLong(KEY_EXIT_TIME, 0L)
            prefs.edit()
                .clear()
                .putLong(KEY_ACK_EXIT_TIME, maxOf(exitTime, System.currentTimeMillis()))
                .commit()
            File(context.filesDir, CRASH_FILE_NAME).delete()
            File(context.filesDir, EXIT_INFO_FILE_NAME).delete()
        }
    }

    /**
     * Lightweight storage reset that does NOT touch RoomDatabase classes, safe for recovery UI.
     */
    fun wipeLocalDatabaseFilesDirectly(context: Context) {
        runCatching {
            val dbFile = context.getDatabasePath("salahtrack_db")
            listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
                runCatching { File(dbFile.path + suffix).delete() }
            }
            File(context.filesDir, "salahtrack_secure.bin").delete()
        }
    }
}

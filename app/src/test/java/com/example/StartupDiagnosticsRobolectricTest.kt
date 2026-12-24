package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SalahTrackDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.UserProfileEntity
import com.example.notifications.AutoQadaJobService
import com.example.notifications.PrayerNotificationHelper
import com.example.security.StartupCrashGuard
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupDiagnosticsRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `application and main activity cold start reaches onboarding and all main screens without crash`() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Expected SalahTrackApplication, got ${app::class.java.name}",
            app is SalahTrackApplication
        )

        composeRule.waitForIdle()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("onboarding_lang_bn").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify onboarding UI renders without crashing
        if (composeRule.onAllNodesWithTag("onboarding_lang_bn").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_lang_en").performClick()
            composeRule.waitForIdle()
        }

        // Seed completed profile and verify HomeScreen + all navigation tabs render cleanly
        runBlocking {
            val dao = SalahTrackDatabase.getInstance(app).salahTrackDao()
            val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
            dao.upsertUserProfile(profile.copy(onboardingCompleted = true, language = AppLanguage.EN.name))
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        listOf("nav_calendar", "nav_library", "nav_profile", "nav_home").forEach { tag ->
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }

        // Check secondary destinations from Home
        composeRule.onNodeWithTag("hero_qibla_button").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quick_library").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        listOf("quick_ramadan", "quick_backup").forEach { toolTag ->
            composeRule.onNodeWithTag("islamic_tools_button").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodesWithTag(toolTag).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag(toolTag).performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            composeRule.waitForIdle()
        }
    }

    @Test
    fun `crash guard persists stacktrace to file reads ApplicationExitInfo and recovers cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        StartupCrashGuard.clearCrashState(app)
        assertNull(StartupCrashGuard.getPendingCrashReport(app))

        val simulated = RuntimeException("Simulated early crash")
        StartupCrashGuard.recordCrash(app, "main", simulated)

        val crashFile = File(app.filesDir, "last_crash_report.txt")
        assertTrue("Crash file should exist on disk", crashFile.exists())
        val diskText = crashFile.readText()
        assertTrue(diskText.contains("Simulated early crash"))

        val pending = StartupCrashGuard.getPendingCrashReport(app)
        assertNotNull(pending)
        assertTrue(pending!!.message.contains("Simulated early crash"))

        // Verify Android 11+ ApplicationExitInfo reader runs safely without throwing
        StartupCrashGuard.captureHistoricalExitReasons(app)

        StartupCrashGuard.acknowledgeCrashReport(app)
        assertNull(StartupCrashGuard.getPendingCrashReport(app))
    }

    @Test
    fun `module isolation checks notifications jobscheduler widget and room work without crash`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PrayerNotificationHelper.ensureChannels(context)
        AutoQadaJobService.schedulePeriodic(context)
        PrayerWidgetProvider.refreshAll(context)
        val db = SalahTrackDatabase.getInstance(context)
        assertNotNull(db.salahTrackDao())
    }
}

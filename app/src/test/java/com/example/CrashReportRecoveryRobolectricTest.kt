package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.security.StartupCrashGuard
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CrashReportRecoveryRobolectricTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @After
    fun tearDown() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        StartupCrashGuard.clearCrashState(app)
    }

    @Test
    fun `pending crash opens zero-dependency CrashReportScreen then Minimal Safe Mode then recovers`() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        StartupCrashGuard.clearCrashState(app)
        StartupCrashGuard.recordCrash(app, "main", IllegalStateException("Test early fatal crash"))

        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitForIdle()
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            composeRule.onNodeWithTag("crash_stack_trace_text")
                .assertExists()
                .assertTextContains("Test early fatal crash", substring = true)

            composeRule.onNodeWithTag("crash_copy_button").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("crash_share_button").performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithTag("crash_minimal_mode_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("minimal_app_started_ok").assertIsDisplayed()

            composeRule.onNodeWithTag("minimal_launch_full_app_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodesWithTag("onboarding_lang_bn").fetchSemanticsNodes().isNotEmpty() ||
                    composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty()
            }
        }
    }
}

package com.example

import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.PrayerSettingsEntity
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt
import com.example.domain.AgentToolParser
import com.example.domain.AnalyticsCalculator
import com.example.domain.AutoQadaReconciler
import com.example.domain.PrayerAction
import com.example.domain.PrayerStatusStateMachine
import com.example.domain.PrayerTimeEngine
import com.example.domain.ProposedAgentPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerStateMachineTest {

    @Test
    fun `analytics and reconciler safely handle malformed or corrupt date keys and timezones`() {
        val corruptRecords = listOf(
            DailyPrayerRecordEntity(dateKey = "bad", waqt = Waqt.FAJR.name, status = PrayerStatus.COMPLETED.name),
            DailyPrayerRecordEntity(dateKey = "", waqt = "INVALID_WAQT", status = "CORRUPT_STATUS"),
            DailyPrayerRecordEntity(dateKey = "2026-13-45", waqt = Waqt.DHUHR.name, status = PrayerStatus.JAMAAT.name)
        )

        val overview = AnalyticsCalculator.buildOverview(
            todayDateKey = "not-a-date",
            timezoneId = "",
            allRecords = corruptRecords,
            amalTargets = emptyList(),
            amalRecords = emptyList()
        )
        assertTrue(overview.weeklyPoints.size == 7)

        val settings = PrayerSettingsEntity(timezoneId = "Invalid/Zone")
        val expired = AutoQadaReconciler.findExpiredUnmarkedWaqts(
            nowMillis = System.currentTimeMillis(),
            trackingStartDateKey = "corrupt-date",
            settings = settings,
            existingRecords = corruptRecords,
            excusedPeriods = emptyList()
        )
        assertTrue(expired.all { it.dateKey.length == 10 })

        val estimate = AutoQadaReconciler.calculateQadaFreeEstimate(
            totalRemaining = 5,
            dailyTarget = 0,
            todayDateKey = "bad",
            timezoneId = ""
        )
        assertEquals(5, estimate.daysNeeded)
        assertNull(PrayerTimeEngine.parseDateOrNull("bad-date", ""))
    }

    @Test
    fun `agent parser and state machine recover cleanly from corrupt json`() {
        assertNull(ProposedAgentPlan.fromJsonString("{corrupt_json"))
        assertNull(AgentToolParser.decodePlan("{not-valid"))
        assertNull(PrayerStatusStateMachine.restoreSnapshot("bad_snapshot"))

        val outcome = PrayerStatusStateMachine.transition(
            dateKey = "2026-12-08",
            waqt = Waqt.FAJR,
            existing = null,
            action = PrayerAction.MarkPrayed(mode = com.example.data.model.PrayerMode.ALONE)
        )
        assertEquals(PrayerStatus.INDIVIDUAL.name, outcome.updatedRecord.status)
    }
}

package com.noop.ui

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.noop.R
import com.noop.analytics.HrZones
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h720dp")
class LiveWorkoutHeartRateTest {
    @get:Rule val compose = createComposeRule()
    private val zones = HrZones.zones(maxHR = 200.0)

    @Test fun freshEvidenceControlsWorkoutBpmAndZone() {
        assertEquals(WorkoutLiveHeartRate(145, 3), liveWorkoutHeartRate(true, 145, 147, zones))
        assertEquals(WorkoutLiveHeartRate(null, null), liveWorkoutHeartRate(true, 145, null, zones))
        assertEquals(WorkoutLiveHeartRate(null, null), liveWorkoutHeartRate(true, 145, 221, zones))
        assertEquals(WorkoutLiveHeartRate(130, 2), liveWorkoutHeartRate(true, null, 130, zones))
        assertEquals(WorkoutLiveHeartRate(90, 0), liveWorkoutHeartRate(true, 90, 90, zones))
        assertEquals(WorkoutLiveHeartRate(145, 3), liveWorkoutHeartRate(false, 145, null, zones))
        assertEquals(WorkoutLiveHeartRate(null, null), liveWorkoutHeartRate(false, null, null, zones))
    }

    @Test fun workoutReadoutNeverLabelsMissingDataAsBelowZoneOne() {
        val fresh = mutableStateOf<Int?>(145)
        val app = RuntimeEnvironment.getApplication()
        val absent = app.getString(R.string.live_signal_no_fresh_hr)
        compose.setContent {
            val reading = liveWorkoutHeartRate(true, 145, fresh.value, zones)
            Column {
                LiveWorkoutHeroHeartRate(bpm = reading.bpm, zone = reading.zone)
                LiveWorkoutZoneRail(zone = reading.zone, zoneSet = zones)
            }
        }
        compose.onNodeWithText("145").assertIsDisplayed()
        compose.onNodeWithText("Zone 3 · Aerobic").assertIsDisplayed()
        compose.runOnIdle { fresh.value = null }
        compose.onNodeWithText("—").assertIsDisplayed()
        compose.onNodeWithText(absent).assertIsDisplayed()
        compose.onNodeWithText("Below Zone 1").assertDoesNotExist()
        compose.onNodeWithText("145").assertDoesNotExist()
        compose.runOnIdle { fresh.value = 145 }
        compose.onNodeWithText("Zone 3 · Aerobic").assertIsDisplayed()
        compose.onNodeWithText(absent).assertDoesNotExist()
    }
}

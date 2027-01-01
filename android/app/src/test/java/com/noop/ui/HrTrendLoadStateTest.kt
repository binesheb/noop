package com.noop.ui

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.noop.analytics.DayCycleMode
import com.noop.data.HrBucket
import com.noop.data.SleepSession
import com.noop.data.WorkoutRow
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS")
class HrTrendLoadStateTest {
    @get:Rule val compose = createComposeRule()

    @Test fun dayChangesIsolateHistoryMarkersAndLateReads() {
        var today by mutableStateOf(LocalDate.of(2027, 1, 1))
        var selectedDay by mutableStateOf(today)
        var cycle by mutableStateOf(DayCycleMode.SLEEP_ONSET)
        var refresh by mutableStateOf(0)
        lateinit var current: HrTrendLoadState
        val sample = HrBucket(100L, 72.0, 68.0, 78.0)
        val sleep = SleepSession("my-whoop", 1L, 99L)
        val workout = WorkoutRow("my-whoop", 101L, 120L, "walking", "synthetic")
        compose.setContent {
            val state = rememberHrTrendLoadState(selectedDay, today, cycle)
            SideEffect { current = state }
            Text("${state.buckets?.size ?: "loading"}:${state.sleep != null}:${state.workouts.size}:$refresh")
        }
        compose.onNodeWithText("loading:false:0:0").assertExists()
        lateinit var previous: HrTrendLoadState
        compose.runOnIdle {
            previous = current
            previous.buckets = listOf(sample)
            previous.sleep = sleep
            previous.workouts = listOf(workout)
        }
        compose.onNodeWithText("1:true:1:0").assertExists()
        compose.runOnIdle { refresh++ }
        compose.onNodeWithText("1:true:1:1").assertExists()
        compose.runOnIdle {
            assertSame(previous, current)
            selectedDay = today.minusDays(1)
        }
        compose.onNodeWithText("loading:false:0:1").assertExists()
        compose.runOnIdle {
            assertNotSame(previous, current)
            assertNull(current.buckets)
            assertNull(current.sleep)
            assertEquals(emptyList<WorkoutRow>(), current.workouts)
            // A late callback to the original state cannot update the new day.
            previous.buckets = listOf(sample, sample)
            previous.sleep = sleep
            previous.workouts = listOf(workout)
        }
        compose.onNodeWithText("loading:false:0:1").assertExists()
        compose.runOnIdle { current.buckets = emptyList() }
        compose.onNodeWithText("0:false:0:1").assertExists()
        compose.runOnIdle { cycle = DayCycleMode.MIDNIGHT }
        compose.onNodeWithText("loading:false:0:1").assertExists()
        compose.runOnIdle { current.buckets = listOf(sample) }
        compose.onNodeWithText("1:false:0:1").assertExists()
        compose.runOnIdle { today = today.plusDays(1) }
        compose.onNodeWithText("loading:false:0:1").assertExists()
    }
}

package com.noop.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS")
class ProfileHeartbeatDiscTest {
    @get:Rule val compose = createComposeRule()

    @Test fun profileReportsLiveStateOnlyWhenFreshAndStillOpensSettings() {
        var heartbeatBpm by mutableStateOf<Int?>(null)
        var clicks = 0
        compose.setContent { ProfileHeartbeatDisc(heartbeatBpm, onClick = { clicks++ }) }
        val profile = compose.onNodeWithContentDescription("Profile and settings")
        profile.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)).performClick()
        compose.runOnIdle { heartbeatBpm = 75 }
        profile.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Live HR")).performClick()
        compose.runOnIdle { heartbeatBpm = 82 }
        profile.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Live HR"))
        compose.runOnIdle { heartbeatBpm = null }
        profile.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)).performClick()
        compose.runOnIdle { assertEquals(3, clicks) }
    }
}

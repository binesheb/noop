package com.noop.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.noop.NoopApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Keep the real Sleep arrangement footer available while the list scrolls on a short display. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h420dp")
class SleepArrangeShortHeightTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun resetAndDoneRemainReachableWhileCardsScroll() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        var saved: Pair<List<SleepSection>, List<SleepSection>>? = null
        compose.setContent {
            SleepArrangeSheet(
                initialOrder = SleepSection.defaultOrder,
                initialHidden = listOf(SleepSection.SLEEP_MARKS),
                onDismiss = {},
                onSave = { order, hidden -> saved = order to hidden },
            )
        }

        compose.onNodeWithText("Reset").assertIsDisplayed()
        compose.onNodeWithText("Done").assertIsDisplayed()
        compose.onNodeWithContentDescription("Show Sleep marks").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Hide Stages").performScrollTo().performClick()
        compose.onNodeWithText("Reset").assertIsDisplayed().performClick()
        compose.onNodeWithText("Done").assertIsDisplayed()
        compose.onNodeWithText("Nothing hidden").assertExists()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle { assertEquals(SleepSection.defaultOrder to emptyList<SleepSection>(), saved) }
    }
}
